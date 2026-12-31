package wiki.ecohub.ecojobs.api.event

import wiki.ecohub.ecojobs.api.job.Job
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player is about to be paid for a job. Listeners may change [amount] or cancel the payment. */
class PlayerJobMoneyGainEvent(
    who: Player,
    override val job: Job,
    /** The money to pay. */
    var amount: Double
) : PlayerEvent(who), Cancellable, JobEvent {
    private var cancelled = false

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun isCancelled() = cancelled

    override fun getHandlers() = handlerList

    /** Holds the handler list. */
    companion object {
        /** The handlers listening for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
