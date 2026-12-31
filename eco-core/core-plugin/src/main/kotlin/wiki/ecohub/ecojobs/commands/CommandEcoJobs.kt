package wiki.ecohub.ecojobs.commands

import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.ecoJobsCommand(services: CommandServices) =
    command(name = "ecojobs", permission = "ecojobs.command.ecojobs") {
        reloadSubcommand(
            "ecojobs.command.reload",
            "count" to { services.jobs.getJobs().size }
        )
        unlockCommand(services)
        giveXPCommand(services)
        resetCommand(services)
    }
