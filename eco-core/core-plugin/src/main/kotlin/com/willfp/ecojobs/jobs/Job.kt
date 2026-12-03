package com.willfp.ecojobs.jobs

import com.willfp.ecojobs.api.canJoinJob
import com.willfp.ecojobs.api.getActiveJobs
import com.willfp.ecojobs.api.getJobLevel
import com.willfp.ecojobs.api.getJobLimit
import com.willfp.ecojobs.api.getJobProgress
import com.willfp.ecojobs.api.getJobXP
import com.willfp.ecojobs.api.getJobXPRequired
import com.willfp.ecojobs.api.giveJobExperience
import com.willfp.ecojobs.api.hasJobActive
import com.willfp.ecojobs.plugin
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.core.price.PriceEconomy
import wiki.ecohub.core.registry.Registrable
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.math.evaluateExpression
import wiki.ecohub.modules.leaderboards.Leaderboard
import wiki.ecohub.modules.leaderboards.Leaderboards
import wiki.ecohub.modules.leaderboards.registerStandardPlaceholders
import wiki.ecohub.modules.progression.LevelCurve
import wiki.ecohub.modules.progression.LevelCurves
import wiki.ecohub.modules.progression.LevelInjectable
import wiki.ecohub.modules.progression.ProgressionPlaceholders
import wiki.ecohub.rules.chain.NormalExecutorFactory
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.counter.Counters
import wiki.ecohub.rules.effect.EffectList
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.ui.placeholder.RegistrablePlaceholder
import wiki.ecohub.ui.placeholder.placeholderContext
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerStaticPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder
import wiki.ecohub.ui.text.formatEco
import java.util.Objects
import java.util.concurrent.ConcurrentHashMap

class Job(
    val id: String,
    val config: Config
) : Registrable {

    val name = config.getFormattedString("name")

    val title = config.getFormattedStringOrNull("title")

    val description = config.getFormattedString("description")

    val isUnlockedByDefault = config.getBool("unlocked-by-default")

    val resetsOnQuit = config.getBool("reset-on-quit")

    val category: JobCategory?
        get() = JobCategories.getByID(config.getStringOrNull("category"))

    val joinPrice = ConfiguredPrice.create(config.getSubsection("join-price")) ?: ConfiguredPrice(
        PriceEconomy(config.getDouble("join-price")), ""
    )

    val leavePrice = ConfiguredPrice.create(config.getSubsection("leave-price")) ?: ConfiguredPrice(
        PriceEconomy(config.getDouble("leave-price")), ""
    )

    val levelKey: PersistentDataKey<Int> = PersistentDataKey(
        plugin.namespacedKeyFactory.create("${id}_level"),
        PersistentDataKeyType.INT,
        if (isUnlockedByDefault) 1 else 0
    )

    val xpKey: PersistentDataKey<Double> = PersistentDataKey(
        plugin.namespacedKeyFactory.create("${id}_xp"), PersistentDataKeyType.DOUBLE, 0.0
    )

    private val parsedCurve = LevelCurves.parse(
        config.getStringOrNull("xp-formula"),
        config.getDoublesOrNull("level-xp-requirements"),
        config.getIntOrNull("max-level"),
        startLevel = 0,
        // The `listOf(0) + ...` padding this replaces is preserved, not removed. joinJob adds
        // the job to the player's active list without setting a level, so a joined player
        // sits at level 0 and relies on the free 0 -> 1 transition. Dropping it would break
        // the join flow for every job that is not unlocked by default. The auto-unlock defect
        // it enabled is fixed by the ownership guard in EcoJobsAPI.kt instead.
        freeFirstLevel = true
    ) { expression, level ->
        evaluateExpression(expression, placeholderContext(injectable = LevelInjectable(level - 1)))
    }

    val curve: LevelCurve = parsedCurve.curve

    val maxLevel: Int
        get() = curve.maxLevel

    private val warnedBrokenCurveLevels = ConcurrentHashMap.newKeySet<Int>()

    /**
     * Log a broken-curve warning once per level, rather than on every XP gain that hits it.
     */
    fun warnBrokenCurveOnce(level: Int) {
        if (warnedBrokenCurveLevels.add(level)) {
            plugin.logger.warning("Job $id: xp requirement for level $level is not usable - progression stopped there")
        }
    }

    val levelGUI = JobLevelGUI(this)

    val leaveGUI = JobLeaveGUI(this)

    private val baseItem: ItemStack = Items.lookup(config.getString("icon")).getItem()

    private val effects: EffectList
    private val conditions: ConditionList

    private val levels = EcoCache.builder<Int, JobLevel>().build()
    private val effectsDescription = EcoCache.builder<Int, List<String>>().build()
    private val rewardsDescription = EcoCache.builder<Int, List<String>>().build()
    private val levelUpMessages = EcoCache.builder<Int, List<String>>().build()

    private val levelPlaceholders = config.getSubsections("level-placeholders").map { sub ->
        LevelPlaceholder(
            sub.getString("id")
        ) {
            evaluateExpression(
                sub.getString("value").replace("%level%", it.toString())
            ).toNiceString()
        }
    }

    private val jobXpGains = config.getSubsections("xp-gain-methods").mapNotNull {
        Counters.compile(it, ViolationContext(plugin, "Job $id"))
    }

    private val placeholders: List<RegistrablePlaceholder>

    init {
        // Logged once at load, not per XP gain: a broken curve recurs on every grant.
        for (problem in parsedCurve.problems) {
            plugin.logger.warning("Job $id: ${problem.path} - ${problem.message}")
        }

        config.injectPlaceholders(
            PlayerStaticPlaceholder(
                "level"
            ) { p ->
                p.getJobLevel(this).toString()
            })

        effects = Effects.compile(
            config.getSubsections("effects"),
            ViolationContext(plugin, "Job $id")
        )

        conditions = Conditions.compile(
            config.getSubsections("conditions"),
            ViolationContext(plugin, "Job $id")
        )

        placeholders = listOf(
            PlayerPlaceholder(
                plugin, "${id}_percentage_progress"
            ) {
                (it.getJobProgress(this) * 100).toNiceString()
            },

            PlayerPlaceholder(
                plugin, id
            ) {
                it.getJobLevel(this).toString()
            },

            PlayerPlaceholder(
                plugin, "${id}_current_xp"
            ) {
                NumberUtils.format(it.getJobXP(this))
            },

            PlayerPlaceholder(
                plugin, "${id}_required_xp"
            ) {
                it.getJobXPRequired(this)
            },

            PlayerlessPlaceholder(
                plugin, "${id}_name"
            ) {
                this.name
            },

            PlayerPlaceholder(
                plugin, "${id}_level"
            ) {
                it.getJobLevel(this).toString()
            },

            PlayerPlaceholder(
                plugin, "${id}_active"
            ) {
                it.hasJobActive(this).toString()
            },

            PlayerPlaceholder(
                plugin, "${id}_total_players"
            ) {
                // Backed by the plugin-wide tally, refreshed on eco's leaderboard cycle, rather
                // than by scanning the entire playerbase on every read.
                (Jobs.tally?.getCount(id) ?: 0).toString()
            }
        ).onEach { it.register() }
    }

    val levelUpEffects = Effects.compileChain(
        config.getSubsections("level-up-effects"),
        NormalExecutorFactory.create(),
        ViolationContext(plugin, "Job $id level-up-effects")
    )

    val joinEffects = Effects.compileChain(
        config.getSubsections("join-effects"),
        NormalExecutorFactory.create(),
        ViolationContext(plugin, "Job $id join-effects")
    )

    val leaveEffects = Effects.compileChain(
        config.getSubsections("leave-effects"),
        NormalExecutorFactory.create(),
        ViolationContext(plugin, "Job $id leave-effects")
    )

    /**
     * The leaderboard ranking players by their level in this job, or null if leaderboards are
     * disabled in the config.
     */
    @Volatile
    var leaderboard: Leaderboard? = null
        private set

    /**
     * Register the leaderboard and its placeholders.
     *
     * Called from [com.willfp.ecojobs.EcoJobsPlugin.handleReload] rather than from the
     * constructor: config categories are loaded before handleReload runs, so registering here
     * would be undone by the Leaderboards.unregisterAll that happens there.
     */
    internal fun registerLeaderboard() {
        // Nothing at all is registered when disabled -- no leaderboard, and no placeholders. The
        // stub rank placeholder is deliberately gone: every plugin now leaves its placeholders
        // unregistered when its leaderboard is off, rather than three of them disagreeing.
        if (!plugin.configYml.getBool("leaderboard.enabled")) {
            leaderboard = null
            return
        }

        // Ranked by the level key directly: eco reads every ranked key on the server in one
        // batched query and updates the values in memory as they are written, neither of which it
        // can do through an opaque provider. Players at or below the key's default have not
        // joined or levelled the job and are left unranked.
        val board = Leaderboards.ofKey(plugin, "${id}_leaderboard", levelKey)

        leaderboard = board

        board.registerStandardPlaceholders(
            plugin,
            "${id}_leaderboard",
            plugin.langYml.getString("top.empty-position").formatEco()
        ) {
            it.toInt().toString()
        }
    }

    override fun onRegister() {
        val accumulator = JobLevelling.xpAccumulator(
            plugin,
            afkConfigKey = "jobs.prevent-levelling-while-afk",
            ignoreCreative = true,
            canGain = { player -> player.hasJobActive(this) }
        ) { player, xp -> player.giveJobExperience(this, xp) }

        jobXpGains.forEach { it.bind(accumulator) }
    }

    override fun onRemove() {
        jobXpGains.forEach { it.unbind() }
        placeholders.forEach { it.unregister() }
    }

    fun getLevel(level: Int): JobLevel = levels.get(level) {
        JobLevel(this, it, effects, conditions)
    }

    private fun getLevelUpMessages(level: Int, whitespace: Int = 0): List<String> = levelUpMessages.get(level) {
        var highestConfiguredLevel = 1
        for (messagesLevel in this.config.getSubsection("level-up-messages").getKeys(false).map { it.toInt() }) {
            if (messagesLevel > level) {
                continue
            }

            if (messagesLevel > highestConfiguredLevel) {
                highestConfiguredLevel = messagesLevel
            }
        }

        this.config.getStrings("level-up-messages.$highestConfiguredLevel").map {
            levelPlaceholders.format(it, level)
        }.map {
            " ".repeat(whitespace) + it
        }
    }

    private fun getEffectsDescription(level: Int, whitespace: Int = 0): List<String> = effectsDescription.get(level) {
        var highestConfiguredLevel = 1
        for (messagesLevel in this.config.getSubsection("effects-description").getKeys(false).map { it.toInt() }) {
            if (messagesLevel > level) {
                continue
            }

            if (messagesLevel > highestConfiguredLevel) {
                highestConfiguredLevel = messagesLevel
            }
        }

        this.config.getStrings("effects-description.$highestConfiguredLevel").map {
            levelPlaceholders.format(it, level)
        }.map {
            " ".repeat(whitespace) + it
        }
    }

    private fun getRewardsDescription(level: Int, whitespace: Int = 0): List<String> = rewardsDescription.get(level) {
        var highestConfiguredLevel = 1
        for (messagesLevel in this.config.getSubsection("rewards-description").getKeys(false).map { it.toInt() }) {
            if (messagesLevel > level) {
                continue
            }

            if (messagesLevel > highestConfiguredLevel) {
                highestConfiguredLevel = messagesLevel
            }
        }

        this.config.getStrings("rewards-description.$highestConfiguredLevel").map {
            levelPlaceholders.format(it, level)
        }.map {
            " ".repeat(whitespace) + it
        }
    }

    private fun getLeaveLore(level: Int, whitespace: Int = 0): List<String> = this.config.getStrings("leave-lore").map {
        levelPlaceholders.format(it, level)
    }.map {
        " ".repeat(whitespace) + it
    }

    private fun getJoinLore(level: Int, whitespace: Int = 0): List<String> = this.config.getStrings("join-lore").map {
        levelPlaceholders.format(it, level)
    }.map {
        " ".repeat(whitespace) + it
    }

    fun injectPlaceholdersInto(lore: List<String>, player: Player, forceLevel: Int? = null): List<String> {
        val withPlaceholders = lore.map { line ->
            val level = forceLevel ?: player.getJobLevel(this)

            val result = line
                .replace("%percentage_progress%", (player.getJobProgress(this) * 100).toNiceString())
                .replace("%current_xp%", player.getJobXP(this).toNiceString())
                .replace("%required_xp%", this.getFormattedExpForLevel(player.getJobLevel(this) + 1))
                .replace("%description%", this.description).replace("%job%", this.name)
                .replace("%join_price%", this.joinPrice.getDisplay(player))
                .replace("%leave_price%", this.leavePrice.getDisplay(player))
                .replace(
                    "%rank%",
                    leaderboard?.getPosition(player.uniqueId)?.toString()
                        ?: plugin.langYml.getString("top.empty-position").formatEco()
                )

            // %level%, %level_numeral%, %previous_level%, %previous_level_numeral% and the
            // %level_N% / %level_N_numeral% offsets, resolved by the shared helper in eco so a
            // lore line and an effect chain can never disagree about what %level_2% means.
            ProgressionPlaceholders.inject(result, "level", level)
        }.toMutableList()

        val processed = mutableListOf<List<String>>()

        for (s in withPlaceholders) {
            val whitespace = s.length - s.replace(" ", "").length

            processed.add(
                if (s.contains("%effects%")) {
                    getEffectsDescription(forceLevel ?: player.getJobLevel(this), whitespace)
                } else if (s.contains("%rewards%")) {
                    getRewardsDescription(forceLevel ?: player.getJobLevel(this), whitespace)
                } else if (s.contains("%level_up_messages%")) {
                    getLevelUpMessages(forceLevel ?: player.getJobLevel(this), whitespace)
                } else if (s.contains("%leave_lore%")) {
                    getLeaveLore(forceLevel ?: player.getJobLevel(this), whitespace)
                } else if (s.contains("%join_lore%")) {
                    getJoinLore(forceLevel ?: player.getJobLevel(this), whitespace)
                } else {
                    listOf(s)
                }
            )
        }

        return processed.flatten().formatEco(player)
    }

    fun getIcon(player: Player): ItemStack {
        val base = baseItem.clone()

        val level = player.getJobLevel(this)

        return ItemStackBuilder(base).setDisplayName(
            plugin.configYml.getFormattedString("gui.job-icon.name").replace("%level%", level.toString())
                .replace("%level_numeral%", NumberUtils.toNumeral(level)).replace("%job%", this.name)
        ).addLoreLines {
            injectPlaceholdersInto(
                plugin.configYml.getStrings("gui.job-icon.lore"), player
            ) + if (player.hasJobActive(this)) {
                plugin.configYml.getStrings("gui.job-icon.active-lore")
            } else if (player.canJoinJob(this)) {
                plugin.configYml.getStrings("gui.job-icon.join-lore")
            } else if (player.getActiveJobs(category).size == player.getJobLimit(category)) {
                plugin.configYml.getStrings("gui.job-icon.too-many-jobs-lore")
            } else {
                emptyList()
            }
        }.build()
    }

    fun getJobInfoIcon(player: Player): ItemStack {
        val base = baseItem.clone()
        return ItemStackBuilder(base).setDisplayName(
            plugin.configYml.getFormattedString("gui.job-info.active.name")
                .replace("%level%", player.getJobLevel(this).toString())
                .replace("%level_numeral%", NumberUtils.toNumeral(player.getJobLevel(this))).replace("%job%", this.name)
        ).addLoreLines {
            injectPlaceholdersInto(plugin.configYml.getStrings("gui.job-info.active.lore"), player)
        }.build()
    }

    /**
     * Get the XP required to reach [level].
     *
     * Semantic change from the previous implementation: [level] == 1 now returns
     * POSITIVE_INFINITY rather than 0.0, because the free 0 -> 1 transition is handled by
     * [LevelCurve.freeLevel] via LevelProgression.progress rather than being priced as zero.
     * Every other level is unchanged.
     */
    fun getExpForLevel(level: Int): Double = curve.xpToReach(level)

    fun getFormattedExpForLevel(level: Int): String {
        val required = getExpForLevel(level)
        return if (required.isInfinite()) {
            plugin.langYml.getFormattedString("infinity")
        } else {
            required.toNiceString()
        }
    }


    override fun getID(): String {
        return this.id
    }

    override fun equals(other: Any?): Boolean {
        if (other !is Job) {
            return false
        }

        return this.id == other.id
    }

    override fun hashCode(): Int {
        return Objects.hash(this.id)
    }
}

private class LevelPlaceholder(
    val id: String, private val function: (Int) -> String
) {
    operator fun invoke(level: Int) = function(level)
}

private fun Collection<LevelPlaceholder>.format(string: String, level: Int): String {
    var process = string
    for (placeholder in this) {
        process = process.replace("%${placeholder.id}%", placeholder(level))
    }
    return process
}

fun OfflinePlayer.getJobLevelObject(job: Job): JobLevel = job.getLevel(this.getJobLevel(job))
