package wiki.ecohub.ecojobs.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.modules.leaderboards.command.TopListing
import wiki.ecohub.modules.leaderboards.command.topSubcommand

/**
 * `top <job> [page]` shows one job's level leaderboard.
 */
internal fun CommandBuilder<CommandSender>.topCommand(services: CommandServices) {
    topSubcommand(
        permission = "ecojobs.command.top",
        invalidKey = "invalid-job",
        ids = { services.jobs.ids().toList() },
        listing = { id ->
            services.jobs.getJob(id)?.let { job ->
                TopListing(services.leaderboards.boardOf(job)) { entry ->
                    mapOf("level" to entry.value.toInt().toString())
                }
            }
        },
        invalidPageKey = "invalid-page",
        enabled = { services.leaderboards.isEnabled() }
    )
}
