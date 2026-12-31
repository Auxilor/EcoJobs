package wiki.ecohub.ecojobs.api.event

import wiki.ecohub.ecojobs.api.job.Job
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player reached [level] in a job. Fired once for every level crossed. */
open class PlayerJobLevelUpEvent(
    who: Player,
    override val job: Job,
    /** The level reached. */
    val level: Int
) : PlayerEvent(who), JobEvent {
    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list. */
    companion object {
        /** The handlers listening for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
