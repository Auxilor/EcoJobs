package wiki.ecohub.ecojobs.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

internal fun CommandBuilder<CommandSender>.joinCommand(services: CommandServices) = playerSubcommand(
    name = "join",
    permission = "ecojobs.command.join"
) {
    val membership = services.membership

    executes {
        val id = argument(0, "needs-job")
        val job = services.jobs.getJob(id)?.takeIf { membership.hasJob(sender, it) } ?: fail("invalid-job")

        if (membership.isActive(sender, job)) {
            fail("job-already-joined")
        }

        if (!membership.canJoin(sender, job)) {
            fail("cannot-join-job")
        }

        membership.join(sender, job)

        if (membership.isActive(sender, job)) {
            replyWithoutPlaceholders("joined-job", "job" to job.name)
        }
    }

    completes {
        if (args.size == 1) {
            services.jobs.getJobs().filter { membership.hasJob(sender, it) }.map { it.id }
        } else {
            emptyList()
        }
    }
}
