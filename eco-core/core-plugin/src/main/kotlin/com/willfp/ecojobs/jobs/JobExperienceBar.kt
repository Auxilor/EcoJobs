package com.willfp.ecojobs.jobs

import com.willfp.eco.core.experience.ExperienceBarDisplay
import com.willfp.eco.core.experience.LevelExperienceBar
import com.willfp.eco.core.experience.LevelExperienceSource
import com.willfp.ecojobs.api.event.PlayerJobExpGainEvent
import com.willfp.ecojobs.api.getJobLevel
import com.willfp.ecojobs.api.getJobProgress
import com.willfp.ecojobs.api.hasJobActive
import com.willfp.ecojobs.plugin
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener

object JobExperienceBar : Listener {
    private val bar = LevelExperienceBar(plugin, JobExperienceSource)

    internal fun reload() = bar.reload()

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: PlayerJobExpGainEvent) {
        val player = event.player

        plugin.scheduler.on(player).run { bar.onGain(player, event.job.id) }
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
