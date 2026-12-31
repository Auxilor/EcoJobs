package wiki.ecohub.ecojobs.api.event

import wiki.ecohub.ecojobs.api.job.Job
import org.bukkit.OfflinePlayer
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired after a player's level and XP in a job go back to the start. Asynchronous when fired off a
 * server thread, as Bukkit requires.
 */
class PlayerJobResetEvent(
    /** The player. */
    val player: OfflinePlayer,
    override val job: Job,
    /** Whether the event is fired off a server thread. */
    isAsync: Boolean
) : Event(isAsync), JobEvent {
    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list. */
    companion object {
        /** The handlers listening for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
