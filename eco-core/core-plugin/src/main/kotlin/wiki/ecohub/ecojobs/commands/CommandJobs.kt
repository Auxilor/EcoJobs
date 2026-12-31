package wiki.ecohub.ecojobs.commands

import org.bukkit.entity.Player
import wiki.ecohub.core.command.command
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Any sender can run `top`; the GUI and the other subcommands need a player.
 */
internal fun EcoPlugin.jobsCommand(services: CommandServices) =
    command(name = "jobs", permission = "ecojobs.command.jobs") {
        joinCommand(services)
        leaveCommand(services)
        topCommand(services)

        executes {
            val player = sender as? Player ?: fail("not-player")
            val job = args.firstOrNull()?.let { services.jobs.getJob(it.lowercase()) ?: fail("invalid-job") }

            if (job == null) {
                services.navigation.openJobs(player)
            } else {
                if (!services.membership.hasJob(player, job)) {
                    fail("dont-have-job")
                }

                services.navigation.openLevels(player, job)
            }
        }

        completes {
            val player = sender as? Player

            if (player == null || args.size != 1) {
                emptyList()
            } else {
                services.jobs.getJobs().filter { services.membership.hasJob(player, it) }.map { it.id }
            }
        }
    }
