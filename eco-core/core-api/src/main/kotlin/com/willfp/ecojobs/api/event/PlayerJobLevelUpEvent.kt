package com.willfp.ecojobs.api.event

import com.willfp.ecojobs.api.job.Job
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player reached [level] in a job. Fired once for every level crossed. */
open class PlayerJobLevelUpEvent(
    who: Player,
    override val job: Job,
    val level: Int
) : PlayerEvent(who), JobEvent {
    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
