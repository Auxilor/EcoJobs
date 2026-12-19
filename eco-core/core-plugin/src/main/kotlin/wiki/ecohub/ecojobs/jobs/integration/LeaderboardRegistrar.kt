package wiki.ecohub.ecojobs.jobs.integration

import wiki.ecohub.ecojobs.jobs.service.Job
import wiki.ecohub.ecojobs.jobs.service.JobService
import wiki.ecohub.ecojobs.jobs.service.JobStore
import wiki.ecohub.ecojobs.jobs.service.LeaderboardService
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboard
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboards
import wiki.ecohub.modules.leaderboards.placeholder.registerCategoryTopPlaceholders
import wiki.ecohub.modules.leaderboards.placeholder.registerStandardPlaceholders

/**
 * Registers each job's level leaderboard and the active jobs tally, after unregistering the old
 * ones. With `leaderboard.enabled` off, no leaderboard and none of its placeholders exist.
 */
class LeaderboardRegistrar(
    private val plugin: EcoPlugin,
    private val jobs: JobService,
    private val store: JobStore,
    private val leaderboards: LeaderboardService,
    private val settings: JobSettings
) {
    fun register() {
        Leaderboards.unregisterAll(plugin)

        val boards = if (settings.leaderboardsEnabled) {
            jobs.getJobs().associate { it.id to jobLeaderboard(it) }
        } else {
            emptyMap()
        }

        leaderboards.replace(boards, Leaderboards.registerTally(plugin, "active_jobs") { store.countActive(it) })
    }

    /** `%ecojobs_top_<job>_<n>_<level|amount>%`, which resolve the job when read. */
    fun registerTopPlaceholders() {
        registerCategoryTopPlaceholders(plugin, settings.emptyPosition, listOf("level", "amount")) { id ->
            jobs.getJob(id)?.let(leaderboards::boardOf)
        }
    }

    private fun jobLeaderboard(job: Job): Leaderboard =
        Leaderboards.ofKey(plugin, "${job.id}_leaderboard", job.keys.level).apply {
            registerStandardPlaceholders(
                plugin = plugin,
                prefix = "${job.id}_leaderboard",
                emptyText = settings.emptyPosition
            ) { it.toInt().toString() }
        }
}
