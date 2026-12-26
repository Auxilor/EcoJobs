package wiki.ecohub.ecojobs.api.event

import wiki.ecohub.ecojobs.api.job.Job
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
    /** The XP to give. */
    var amount: Double,
    /** True when [amount] skipped the XP multipliers. */
    val isMultiply: Boolean
) : PlayerEvent(who), Cancellable, JobEvent {
    private var cancelled = false

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun isCancelled(): Boolean = cancelled

    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list. */
    companion object {
        /** The handlers listening for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
