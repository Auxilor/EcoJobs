package com.willfp.ecojobs.api.event

import com.willfp.ecojobs.api.job.Job
import org.bukkit.OfflinePlayer
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/** A player is about to join a job. Cancelling keeps them out of it. */
class PlayerJobJoinEvent(
    val player: OfflinePlayer,
    override val job: Job
) : Event(), Cancellable, JobEvent {
    private var cancelled = false

    override fun isCancelled() = this.cancelled

    override fun setCancelled(cancelled: Boolean) {
        this.cancelled = cancelled
    }

    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
