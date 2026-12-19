package wiki.ecohub.ecojobs.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.runOwned

private val xpCompletions = listOf("10", "100", "1000", "10000")

private const val AMOUNT_ARGS = 3

internal fun CommandBuilder<CommandSender>.giveXPCommand(services: CommandServices) = subcommand(
    name = "givexp",
    permission = "ecojobs.command.givexp"
) {
    executes {
        val player = player(0, "needs-player")
        val jobId = argument(1, "needs-job")
        val amountArg = argument(2, "needs-amount")

        val job = services.jobs.getJob(jobId) ?: fail("invalid-job")

        if (!services.membership.hasJob(player, job)) {
            fail("doesnt-have-job")
        }

        if (!services.membership.isActive(player, job)) {
            fail("player-not-in-job")
        }

        val amount = amountArg.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: fail("invalid-amount")

        player.runOwned(plugin) {
            services.progress.giveExactXp(player, job, amount)

            replyWithoutPlaceholders(
                "gave-xp",
                "player" to PlayerUtils.getSavedDisplayName(player),
                "xp" to amount.toNiceString(),
                "job" to job.name
            )
        }
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> services.jobs.ids().toList()
            AMOUNT_ARGS -> xpCompletions
            else -> emptyList()
        }
    }
}
