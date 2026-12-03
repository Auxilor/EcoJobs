package com.willfp.ecojobs.api.event

import com.willfp.ecojobs.jobs.Job
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import wiki.ecohub.modules.progression.XpGainEvent

class PlayerJobExpGainEvent(
    who: Player,
    override val job: Job,
    var amount: Double,
    val isMultiply: Boolean
) : PlayerEvent(who), Cancellable, JobEvent, XpGainEvent<Job> {
    override val levelled: Job
        get() = job

    override var xp: Double
        get() = amount
        set(value) {
            amount = value
        }

    private var cancelled = false

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun isCancelled(): Boolean {
        return cancelled
    }

    override fun getHandlers(): HandlerList {
        return handlerList
    }

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
