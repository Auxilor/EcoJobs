package com.willfp.ecojobs.api.event

import com.willfp.ecojobs.api.job.Job
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired after a player's level and XP in a job go back to the start. Asynchronous when fired off a
 * server thread, as Bukkit requires.
 */
@Suppress("F010")
class PlayerJobResetEvent(
    val player: OfflinePlayer,
    override val job: Job
) : Event(!Bukkit.isPrimaryThread()), JobEvent {
    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
