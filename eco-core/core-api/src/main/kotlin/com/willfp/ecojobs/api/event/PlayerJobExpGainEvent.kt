package com.willfp.ecojobs.api.event

import com.willfp.ecojobs.api.job.Job
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/**
 * A player is about to gain XP in a job. Listeners may change [amount] or cancel the gain.
 * [isMultiply] is true when the amount skipped the XP multipliers.
 */
open class PlayerJobExpGainEvent(
    who: Player,
    override val job: Job,
    var amount: Double,
    val isMultiply: Boolean
) : PlayerEvent(who), Cancellable, JobEvent {
    private var cancelled = false

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun isCancelled(): Boolean = cancelled

    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
