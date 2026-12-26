package wiki.ecohub.ecojobs.commands

import wiki.ecohub.ecojobs.jobs.service.Job
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.data.playerbase.forEachSavedPlayerOwned
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.runOwned

internal fun CommandBuilder<CommandSender>.resetCommand(services: CommandServices) = subcommand(
    name = "reset",
    permission = "ecojobs.command.reset"
) {
    executes {
        val playerName = argument(0, "needs-player")
        val jobName = argument(1, "needs-job")
        val allPlayers = playerName.equals("all", ignoreCase = true)
        val allJobs = jobName.equals("all", ignoreCase = true)

        when {
            allPlayers && allJobs -> {
                resetAllPlayers(
                    services,
                    services.jobs.getJobs(),
                    plugin.langYml.getMessage("reset-all-players-all-jobs")
                )
            }

            allPlayers -> {
                val job = services.jobs.getJob(jobName) ?: fail("invalid-job")
                resetAllPlayers(
                    services,
                    listOf(job),
                    plugin.langYml.getMessage("reset-all-players").replace(oldValue = "%job%", newValue = job.name)
                )
            }

            else -> {
                resetPlayer(services, Bukkit.getPlayer(playerName) ?: fail("invalid-player"), jobName, allJobs)
            }
        }
    }

    completes {
        when (args.size) {
            1 -> listOf("all") + playerNames()
            2 -> listOf("all") + services.jobs.ids()
            else -> emptyList()
        }
    }
}

private fun CommandContext<CommandSender>.resetPlayer(
    services: CommandServices,
    player: Player,
    jobName: String,
    allJobs: Boolean
) {
    if (allJobs) {
        player.runOwned(plugin) {
            resetJobs(services, player, services.jobs.getJobs())
            reply("reset-all-jobs", "player" to PlayerUtils.getSavedDisplayName(player))
        }
        return
    }

    val job = services.jobs.getJob(jobName) ?: fail("invalid-job")

    if (!services.membership.hasJob(player, job)) {
        fail("doesnt-have-job")
    }

    player.runOwned(plugin) {
        services.membership.forceLeave(player, job)
        services.progress.reset(player, job)

        replyWithoutPlaceholders(
            "reset-xp",
            "player" to PlayerUtils.getSavedDisplayName(player),
            "job" to job.name
        )
    }
}

private fun CommandContext<CommandSender>.resetAllPlayers(
    services: CommandServices,
    jobs: Collection<Job>,
    message: String
) {
    forEachSavedPlayerOwned(
        plugin,
        "Failed to reset jobs for every player",
        then = { sender.sendMessage(message) }
    ) { player -> resetJobs(services, player, jobs) }
}

private fun resetJobs(services: CommandServices, player: OfflinePlayer, jobs: Collection<Job>) {
    for (job in jobs) {
        if (services.membership.hasJob(player, job)) {
            services.membership.forceLeave(player, job)
            services.progress.reset(player, job)
        }
    }
}
