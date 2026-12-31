package wiki.ecohub.ecojobs.api.event

import wiki.ecohub.ecojobs.api.job.Job
import org.bukkit.OfflinePlayer
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/** A player is about to join a job. Cancelling keeps them out of it. */
class PlayerJobJoinEvent(
    /** The player. */
    val player: OfflinePlayer,
    override val job: Job
) : Event(), Cancellable, JobEvent {
    private var cancelled = false

    override fun isCancelled() = this.cancelled

    override fun setCancelled(cancelled: Boolean) {
        this.cancelled = cancelled
    }

    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list. */
    companion object {
        /** The handlers listening for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
