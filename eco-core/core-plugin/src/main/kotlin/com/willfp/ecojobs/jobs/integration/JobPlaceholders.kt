package com.willfp.ecojobs.jobs.integration

import com.willfp.ecojobs.categories.service.CategoryService
import com.willfp.ecojobs.core.placeholders.PlaceholderSource
import com.willfp.ecojobs.jobs.service.Job
import com.willfp.ecojobs.jobs.service.JobService
import com.willfp.ecojobs.jobs.service.JobStore
import com.willfp.ecojobs.jobs.service.LeaderboardService
import com.willfp.ecojobs.jobs.service.MembershipService
import com.willfp.ecojobs.jobs.service.ProgressService
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.modules.progression.placeholder.formatXpToReach
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerDynamicPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder
import java.util.regex.Pattern

/** `%ecojobs_*%` for each job, and the limits and totals across jobs. */
class JobPlaceholders(
    private val jobs: JobService,
    private val categories: CategoryService,
    private val store: JobStore,
    private val membership: MembershipService,
    private val progress: ProgressService,
    private val leaderboards: LeaderboardService
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> =
        jobs.getJobs().flatMap { placeholdersFor(plugin, it) } + totalPlaceholders(plugin)

    private fun placeholdersFor(plugin: EcoPlugin, job: Job): List<Placeholder> {
        val id = job.id

        return listOf(
            PlayerPlaceholder(plugin, "${id}_percentage_progress") { player ->
                progress.percentage(player, job).toNiceString()
            },
            PlayerPlaceholder(plugin, id) { player -> store.level(player, job.keys).toString() },
            PlayerPlaceholder(plugin, "${id}_current_xp") { player ->
                NumberUtils.format(store.xpOf(player, job.keys))
            },
            PlayerPlaceholder(plugin, "${id}_required_xp") { player ->
                job.progression.curve.formatXpToReach(store.level(player, job.keys) + 1, plugin)
            },
            PlayerlessPlaceholder(plugin, "${id}_name") { job.name },
            PlayerPlaceholder(plugin, "${id}_level") { player -> store.level(player, job.keys).toString() },
            PlayerPlaceholder(plugin, "${id}_active") { player -> membership.isActive(player, job).toString() },
            PlayerPlaceholder(plugin, "${id}_total_players") { leaderboards.getTotalPlayers(job).toString() }
        )
    }

    private fun totalPlaceholders(plugin: EcoPlugin): List<Placeholder> = listOf(
        PlayerPlaceholder(plugin, "limit") { player -> membership.limit(player, null).toString() },
        PlayerPlaceholder(plugin, "in_jobs") { player -> membership.activeIn(player, null).size.toString() },
        PlayerDynamicPlaceholder(plugin, LIMIT_PATTERN) { args, player ->
            categories.getCategory(args.removePrefix("limit_"))?.let { membership.limit(player, it.id).toString() }
        },
        PlayerDynamicPlaceholder(plugin, IN_JOBS_PATTERN) { args, player ->
            categories.getCategory(args.removePrefix("in_jobs_"))?.let {
                membership.activeIn(player, it.id).size.toString()
            }
        },
        PlayerPlaceholder(plugin, "total_job_level") { player ->
            jobs.getJobs().sumOf { store.level(player, it.keys) }.toString()
        }
    )

    private companion object {
        val LIMIT_PATTERN: Pattern = Pattern.compile("limit_.+")
        val IN_JOBS_PATTERN: Pattern = Pattern.compile("in_jobs_.+")
    }
}
