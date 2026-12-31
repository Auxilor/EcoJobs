package wiki.ecohub.ecojobs.jobs.ui

import wiki.ecohub.ecojobs.api.menu.JobMenusManager
import wiki.ecohub.ecojobs.jobs.service.Job
import wiki.ecohub.ecojobs.jobs.service.JobStore
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.progression.menu.ConfiguredLevelComponent
import wiki.ecohub.modules.progression.menu.levelMenu
import wiki.ecohub.ui.text.formatEco

/** Each job's level menu. Rebuilt on reload. */
class JobLevelMenus(
    private val plugin: EcoPlugin,
    private val store: JobStore,
    private val text: JobText,
    private val navigation: JobMenusManager
) {
    @Volatile
    private var menus = emptyMap<String, Menu>()

    fun rebuild(jobs: List<Job>) {
        menus = jobs.associate { it.id to build(it) }
    }

    fun open(player: Player, job: Job) {
        menus[job.id]?.open(player)
    }

    private fun build(job: Job): Menu = levelMenu(
        plugin.configYml,
        (job.title ?: plugin.configYml.getString("level-gui.title"))
            .replace(oldValue = "%job%", newValue = job.name)
            .formatEco(),
        ConfiguredLevelComponent(
            plugin.configYml,
            job.maxLevel,
            "job" to job.name,
            levelOf = { store.level(it, job.keys) }
        ) { lines, player, level -> text.inject(lines, player, job, forceLevel = level) }
    ) { navigation.openJobs(it) }
}
