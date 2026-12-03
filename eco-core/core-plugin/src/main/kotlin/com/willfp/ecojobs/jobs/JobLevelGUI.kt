package com.willfp.ecojobs.jobs

import com.willfp.ecojobs.api.getJobLevel
import com.willfp.ecojobs.plugin
import org.bukkit.entity.Player
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.progression.ConfiguredLevelComponent
import wiki.ecohub.modules.progression.levelMenu
import wiki.ecohub.ui.text.formatEco

class JobLevelGUI(
    private val job: Job
) {
    private val menu: Menu = levelMenu(
        plugin.configYml,
        (job.title ?: plugin.configYml.getString("level-gui.title")).replace("%job%", job.name).formatEco(),
        ConfiguredLevelComponent(
            plugin.configYml,
            job.maxLevel,
            "job" to job.name,
            levelOf = { it.getJobLevel(job) }
        ) { lines, player, level -> job.injectPlaceholdersInto(lines, player, forceLevel = level) }
    ) { JobsGUI.open(it) }

    fun open(player: Player) {
        menu.open(player)
    }
}
