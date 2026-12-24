package com.willfp.ecojobs.jobs

import com.willfp.eco.core.experience.ExperienceBarDisplay
import com.willfp.eco.core.experience.LevelExperienceBar
import com.willfp.eco.core.experience.LevelExperienceSource
import com.willfp.ecojobs.api.getJobLevel
import com.willfp.ecojobs.api.getJobProgress
import com.willfp.ecojobs.api.hasJobActive
import com.willfp.ecojobs.plugin
import org.bukkit.entity.Player

internal object JobExperienceBar {
    private val bar = LevelExperienceBar(plugin, JobExperienceSource)

    fun reload() = bar.reload()

    fun onGain(player: Player, job: Job) {
        plugin.scheduler.on(player).run { bar.onGain(player, job.id) }
    }
}

private object JobExperienceSource : LevelExperienceSource {
    override val fixedKey = "job"

    override val remembersLast = true

    override fun exists(id: String) = Jobs.getByID(id) != null

    override fun display(player: Player, id: String): ExperienceBarDisplay? {
        val job = Jobs.getByID(id)
            ?.takeIf { player.hasJobActive(it) && !plugin.isDisabledIn(player.world) }
            ?: return null

        return ExperienceBarDisplay(player.getJobProgress(job).toFloat(), player.getJobLevel(job))
    }
}
