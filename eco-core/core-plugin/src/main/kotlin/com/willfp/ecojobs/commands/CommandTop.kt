package com.willfp.ecojobs.commands

import com.willfp.ecojobs.jobs.Jobs
import com.willfp.ecojobs.plugin
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.modules.leaderboards.TopListing
import wiki.ecohub.modules.leaderboards.topSubcommand

/**
 * `top <job> [page]` shows one job's level leaderboard.
 */
internal fun CommandBuilder<CommandSender>.topCommand() {
    topSubcommand(
        permission = "ecojobs.command.top",
        invalidKey = "invalid-job",
        ids = { Jobs.values().map { it.id } },
        listing = { id ->
            Jobs.getByID(id)?.let { job ->
                TopListing(job.leaderboard) { entry -> mapOf("level" to entry.value.toInt().toString()) }
            }
        },
        invalidPageKey = "invalid-page",
        enabled = { plugin.configYml.getBool("leaderboard.enabled") }
    )
}
