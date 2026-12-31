package wiki.ecohub.ecojobs.categories.integration

import wiki.ecohub.ecojobs.categories.service.JobCategory
import org.bukkit.entity.Player
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.command.playerCommand
import wiki.ecohub.core.plugin.EcoPlugin

/** The command each category with a `command` key registers to open its menu. */
class CategoryCommands(
    private val plugin: EcoPlugin,
    private val open: (Player, JobCategory) -> Unit
) {
    @Volatile
    private var commands = emptyList<EcoCommand>()

    /** Unregisters the old commands, then registers one for each of [categories] that has one. */
    fun register(categories: List<JobCategory>) {
        unregisterAll()

        commands = categories.mapNotNull { category ->
            category.commandName?.let { name ->
                plugin.playerCommand(name = name, permission = "ecojobs.command.jobs") {
                    executes {
                        open(sender, category)
                    }
                }
            }
        }.onEach { it.register() }
    }

    fun unregisterAll() {
        commands.forEach { it.unregister() }
        commands = emptyList()
    }
}
