package wiki.ecohub.ecojobs.jobs.integration

import wiki.ecohub.ecojobs.categories.service.CategoryService
import wiki.ecohub.ecojobs.core.error.LoadContext
import wiki.ecohub.ecojobs.core.persistence.JobDataKeys
import wiki.ecohub.ecojobs.core.persistence.JobKeys
import wiki.ecohub.ecojobs.core.registry.ConfigLoader
import wiki.ecohub.ecojobs.jobs.service.Job
import wiki.ecohub.ecojobs.jobs.service.JobDisplay
import wiki.ecohub.ecojobs.jobs.service.JobEffects
import wiki.ecohub.ecojobs.jobs.service.JobProgression
import wiki.ecohub.ecojobs.jobs.service.JobRules
import wiki.ecohub.ecojobs.jobs.service.JobStore
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.core.price.PriceEconomy
import wiki.ecohub.game.item.Items
import wiki.ecohub.math.evaluateExpression
import wiki.ecohub.modules.progression.placeholder.BrokenLevelWarnings
import wiki.ecohub.modules.progression.curve.LevelCurves
import wiki.ecohub.modules.progression.level.LevelInjectable
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.chain.NormalExecutorFactory
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.counter.Counters
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.ui.placeholder.placeholderContext
import wiki.ecohub.ui.placeholder.type.PlayerStaticPlaceholder

class JobLoader(
    private val plugin: EcoPlugin,
    private val keys: JobDataKeys,
    private val store: JobStore,
    private val categories: CategoryService
) : ConfigLoader<Job> {
    override fun load(id: String, config: Config, context: LoadContext): Job {
        val unlockedByDefault = config.getBool("unlocked-by-default")
        val jobKeys = keys.forJob(id, unlockedByDefault)
        val name = config.getFormattedString("name")
        val display = JobDisplay(
            title = config.getFormattedStringOrNull("title"),
            description = config.getFormattedString("description"),
            icon = Items.lookup(config.getString("icon")).getItem(),
            lore = JobLore(config)
        )
        val rules = JobRules(
            isUnlockedByDefault = unlockedByDefault,
            resetsOnQuit = config.getBool("reset-on-quit"),
            categoryId = category(config, context),
            joinPrice = price(config, "join-price"),
            leavePrice = price(config, "leave-price")
        )
        val progression = progression(id, config, jobKeys, context)

        config.injectPlaceholders(
            PlayerStaticPlaceholder("level") { player -> store.level(player, jobKeys).toString() }
        )

        return Job(id, name, display, rules, progression, effects(config, context.violationContext))
    }

    private fun category(config: Config, context: LoadContext): String? {
        val id = config.getStringOrNull("category") ?: return null

        return id.takeIf { categories.getCategory(it) != null }
            ?: context.unknown(param = "category", value = id, known = categories.ids())
    }

    private fun price(config: Config, path: String): ConfiguredPrice =
        ConfiguredPrice.create(config.getSubsection(path)) ?: ConfiguredPrice(PriceEconomy(config.getDouble(path)), "")

    private fun progression(id: String, config: Config, jobKeys: JobKeys, context: LoadContext): JobProgression {
        val parsed = LevelCurves.parse(
            config.getStringOrNull("xp-formula"),
            config.getDoublesOrNull("level-xp-requirements"),
            config.getIntOrNull("max-level"),
            startLevel = 0,
            freeFirstLevel = true
        ) { expression, level ->
            evaluateExpression(expression, placeholderContext(injectable = LevelInjectable(level - 1)))
        }

        for (problem in parsed.problems) {
            context.violation(param = problem.path, message = problem.message)
        }

        return JobProgression(
            curve = parsed.curve,
            brokenLevelWarnings = BrokenLevelWarnings(plugin.logger) { level ->
                "Job $id: xp requirement for level $level is not usable - progression stopped there"
            },
            xpGainMethods = config.getSubsections("xp-gain-methods").mapNotNull {
                Counters.compile(it, context.violationContext.with("xp-gain-methods"))
            },
            keys = jobKeys,
            holderKey = { level -> plugin.createNamespacedKey("${id}_$level") }
        )
    }

    private fun effects(config: Config, context: ViolationContext) = JobEffects(
        effects = Effects.compile(config.getSubsections("effects"), context),
        conditions = Conditions.compile(config.getSubsections("conditions"), context),
        levelUp = chain(config, "level-up-effects", context),
        join = chain(config, "join-effects", context),
        leave = chain(config, "leave-effects", context)
    )

    private fun chain(config: Config, path: String, context: ViolationContext): Chain? =
        Effects.compileChain(config.getSubsections(path), NormalExecutorFactory.create(), context.with(path))
}
