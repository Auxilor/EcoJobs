package com.willfp.ecojobs.commands

import com.willfp.ecojobs.EcoJobsPlugin
import com.willfp.ecojobs.jobs.Jobs
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand

internal fun EcoJobsPlugin.ecoJobsCommand() = command(name = "ecojobs", permission = "ecojobs.command.ecojobs") {
    reloadSubcommand(
        "ecojobs.command.reload",
        "count" to { Jobs.values().size }
    )
    unlockCommand()
    giveXPCommand()
    resetCommand()
}
