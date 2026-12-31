package wiki.ecohub.ecojobs.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

internal fun CommandBuilder<CommandSender>.leaveCommand(services: CommandServices) = playerSubcommand(
    name = "leave",
    permission = "ecojobs.command.leave"
) {
    val membership = services.membership

    executes {
        val id = argument(0, "needs-job")

        if (membership.active(sender).isEmpty()) {
            fail("no-job")
        }

        val job = services.jobs.getJob(id)?.takeIf { membership.hasJob(sender, it) } ?: fail("invalid-job")

        if (!membership.isActive(sender, job)) {
            fail("not-in-job")
        }

        membership.leave(sender, job)

        if (membership.isActive(sender, job)) {
            reply("cant-leave-job", "job" to job.name)
        } else {
            reply("left-job", "job" to job.name)
        }
    }

    completes {
        if (args.size == 1) {
            membership.active(sender).map { it.id }
        } else {
            emptyList()
        }
    }
}
