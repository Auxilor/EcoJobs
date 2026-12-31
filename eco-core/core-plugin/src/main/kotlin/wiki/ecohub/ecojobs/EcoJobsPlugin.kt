package wiki.ecohub.ecojobs

import org.bukkit.entity.Player
import org.bukkit.event.Listener
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ecojobs.api.EcoJobsApi
import wiki.ecohub.ecojobs.api.menu.JobMenusManager
import wiki.ecohub.ecojobs.categories.integration.CategoryCommands
import wiki.ecohub.ecojobs.categories.integration.CategoryLoader
import wiki.ecohub.ecojobs.categories.service.CategoryService
import wiki.ecohub.ecojobs.categories.service.JobCategory
import wiki.ecohub.ecojobs.commands.CommandServices
import wiki.ecohub.ecojobs.commands.ecoJobsCommand
import wiki.ecohub.ecojobs.commands.jobsCommand
import wiki.ecohub.ecojobs.core.api.EcoJobsServices
import wiki.ecohub.ecojobs.core.error.LoadReport
import wiki.ecohub.ecojobs.core.event.BukkitEventDispatcher
import wiki.ecohub.ecojobs.core.persistence.JobDataKeys
import wiki.ecohub.ecojobs.core.placeholders.PlaceholderRegistrar
import wiki.ecohub.ecojobs.core.registry.CategoryOptions
import wiki.ecohub.ecojobs.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecojobs.effectssystem.EffectsSystemRegistrations
import wiki.ecohub.ecojobs.jobs.integration.JobHolders
import wiki.ecohub.ecojobs.jobs.integration.JobLevelling
import wiki.ecohub.ecojobs.jobs.integration.JobLimits
import wiki.ecohub.ecojobs.jobs.integration.JobLoader
import wiki.ecohub.ecojobs.jobs.integration.JobPlaceholders
import wiki.ecohub.ecojobs.jobs.integration.JobSettings
import wiki.ecohub.ecojobs.jobs.integration.LeaderboardRegistrar
import wiki.ecohub.ecojobs.jobs.integration.PriceListener
import wiki.ecohub.ecojobs.jobs.integration.ResetOnLeaveListener
import wiki.ecohub.ecojobs.jobs.service.Job
import wiki.ecohub.ecojobs.jobs.service.JobMembershipService
import wiki.ecohub.ecojobs.jobs.service.JobProgressService
import wiki.ecohub.ecojobs.jobs.service.JobService
import wiki.ecohub.ecojobs.jobs.service.JobStore
import wiki.ecohub.ecojobs.jobs.service.LeaderboardService
import wiki.ecohub.ecojobs.jobs.service.MembershipService
import wiki.ecohub.ecojobs.jobs.service.MoneyService
import wiki.ecohub.ecojobs.jobs.service.ProgressService
import wiki.ecohub.ecojobs.jobs.service.XpBindingService
import wiki.ecohub.ecojobs.jobs.ui.JobExperienceBar
import wiki.ecohub.ecojobs.jobs.ui.JobIcons
import wiki.ecohub.ecojobs.jobs.ui.JobLeaveMenus
import wiki.ecohub.ecojobs.jobs.ui.JobLevelMenus
import wiki.ecohub.ecojobs.jobs.ui.JobText
import wiki.ecohub.ecojobs.jobs.ui.JobsMenus
import wiki.ecohub.ecojobs.jobs.ui.PlayerInfoIcon
import wiki.ecohub.modules.progression.xp.XpMultipliers
import wiki.ecohub.provider.economy.ExternalEconomyService
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.rules.holder.registerSpecificHolderProvider
import wiki.ecohub.ecojobs.api.category.JobCategory as JobCategoryApi
import wiki.ecohub.ecojobs.api.job.Job as JobApi

/** Composition root: wiring only. */
class EcoJobsPlugin : EcoPlugin() {
    private val report = LoadReport().apply { quiet = true }
    private val keys = JobDataKeys(this)
    private val settings = JobSettings(this)
    private val store = JobStore(keys)

    private val categoryRegistry = ConfigDrivenRegistry<JobCategory>(
        id = "category",
        directory = "categories",
        displayName = "categories",
        loader = CategoryLoader(),
        report = report,
        options = CategoryOptions(onBeforeReload = ::unregisterCategoryCommands)
    )
    private val jobCategories = CategoryService(categoryRegistry)

    private val jobRegistry = ConfigDrivenRegistry<Job>(
        id = "job",
        directory = "jobs",
        displayName = "jobs",
        loader = JobLoader(this, keys, store, jobCategories),
        report = report,
        options = CategoryOptions(onBeforeReload = ::unbindXp)
    )

    private val jobs = JobService(jobRegistry)
    private val membership = MembershipService(
        jobs = jobs,
        store = store,
        events = BukkitEventDispatcher,
        limitOf = JobLimits(settings, jobCategories)::limit
    )
    private val progress = ProgressService(
        store = store,
        membership = membership,
        events = BukkitEventDispatcher,
        multiplierOf = { XpMultipliers.multiplierOf(it, this) },
        logger = logger,
        onGain = ::showJobXp
    )
    private val experienceBar = JobExperienceBar(this, jobs, membership, store, progress)
    private val money = MoneyService(membership, BukkitEventDispatcher) { player, amount ->
        ExternalEconomyService.giveMoney(player, amount.toBigDecimal())
    }
    private val leaderboards = LeaderboardService { settings.leaderboardsEnabled }
    private val levelling = JobLevelling(jobs, store, progress)
    private val xpBindings = XpBindingService { job ->
        levelling.accumulatorFor(this, job) { membership.isActive(it, job) }
    }

    private val text = JobText(this, store, progress, leaderboards, settings)
    private val navigation = Navigation()
    private val jobsMenus = JobsMenus(
        plugin = this,
        membership = membership,
        icons = JobIcons(this, store, membership, text),
        playerInfo = PlayerInfoIcon(membership, text),
        navigation = navigation
    )
    private val levelMenus = JobLevelMenus(this, store, text, navigation)
    private val leaveMenus = JobLeaveMenus(this, membership, text, navigation)
    private val categoryCommands = CategoryCommands(this, navigation::openCategory)

    private val commandServices = CommandServices(jobs, membership, progress, leaderboards, navigation)

    private val placeholderRegistrar = PlaceholderRegistrar(this)
    private val leaderboardRegistrar = LeaderboardRegistrar(this, jobs, store, leaderboards, settings)

    override fun loadConfigCategories(): List<NativeConfigCategory> = listOf(
        categoryRegistry,
        jobRegistry
    )

    override fun handleEnable() {
        EffectsSystemRegistrations(this, levelling, text, jobs, membership, money).register()

        registerSpecificHolderProvider<Player>(JobHolders(membership, store, ::isDisabledIn)::holders)

        leaderboardRegistrar.registerTopPlaceholders()

        server.servicesManager.register(
            EcoJobsApi::class.java,
            EcoJobsServices(
                jobs = jobs,
                categories = jobCategories,
                membership = JobMembershipService(jobs, membership),
                progress = JobProgressService(jobs, store, progress, money),
                leaderboards = leaderboards,
                menus = navigation
            ),
            this,
            ServicePriority.Normal
        )
    }

    override fun handleReload() {
        leaderboardRegistrar.register()
        xpBindings.bind(jobs.getJobs())
        categoryCommands.register(jobCategories.getCategories())
        jobsMenus.rebuild(jobCategories.getCategories())
        levelMenus.rebuild(jobs.getJobs())
        leaveMenus.rebuild(jobs.getJobs())
        experienceBar.reload()
        placeholderRegistrar.registerAll(
            listOf(JobPlaceholders(jobs, jobCategories, store, membership, progress, leaderboards))
        )

        if (!report.quiet) {
            logger.info(report.summary())
        }
        report.reset()
    }

    override fun handleAfterLoad() {
        report.quiet = false
    }

    override fun loadPluginCommands(): List<EcoCommand> = listOf(
        ecoJobsCommand(commandServices),
        jobsCommand(commandServices)
    )

    override fun loadListeners(): List<Listener> = listOf(
        ResetOnLeaveListener(jobs, progress, settings),
        PriceListener(jobs)
    )

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SingleLine("total_jobs") { jobRegistry.all().size },
        EcoMetricsChart.SingleLine("job_limit") { configYml.getInt("jobs.limit") },
        EcoMetricsChart.SimplePie("leaderboard_enabled") {
            if (configYml.getBool("leaderboard.enabled")) "enabled" else "disabled"
        },
        EcoMetricsChart.SimplePie("prevent_afk_levelling") {
            if (configYml.getBool("jobs.prevent-levelling-while-afk")) "enabled" else "disabled"
        }
    )

    private fun unregisterCategoryCommands() {
        categoryCommands.unregisterAll()
    }

    private fun unbindXp() {
        xpBindings.unbindAll()
    }

    private fun showJobXp(player: Player, job: Job) {
        experienceBar.onGain(player, job)
    }

    private inner class Navigation : JobMenusManager {
        override fun openJobs(player: Player) {
            jobsMenus.open(player)
        }

        override fun openCategory(player: Player, category: JobCategoryApi) {
            jobCategories.getCategory(category.id)?.let { jobsMenus.open(player, it) }
        }

        override fun openLevels(player: Player, job: JobApi) {
            jobs.loaded(job)?.let { levelMenus.open(player, it) }
        }

        override fun openLeave(player: Player, job: JobApi) {
            jobs.loaded(job)?.let { leaveMenus.open(player, it) }
        }
    }
}
