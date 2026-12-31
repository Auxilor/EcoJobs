package wiki.ecohub.ecojobs.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.player.findKnownPlayer
import wiki.ecohub.game.entity.player.runOwnedIfOnline

internal fun CommandBuilder<CommandSender>.unlockCommand(services: CommandServices) = subcommand(
    name = "unlock",
    permission = "ecojobs.command.unlock"
) {
    executes {
        val playerName = argument(0, "needs-player")
        val jobId = argument(1, "needs-job")

        val player = findKnownPlayer(playerName) ?: fail("invalid-player")

        val job = services.jobs.getJob(jobId) ?: fail("invalid-job")

        if (services.membership.hasJob(player, job)) {
            fail("already-has-job")
        }

        player.runOwnedIfOnline(plugin) {
            if (services.membership.unlock(player, job)) {
                replyWithoutPlaceholders(
                    "unlocked-job",
                    "player" to PlayerUtils.getSavedDisplayName(player),
                    "job" to job.name
                )
            }
        }
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> services.jobs.ids().toList()
            else -> emptyList()
        }
    }
}
