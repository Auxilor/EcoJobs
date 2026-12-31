package wiki.ecohub.ecojobs.jobs.integration

import wiki.ecohub.ecojobs.api.event.PlayerJobJoinEvent
import wiki.ecohub.ecojobs.api.event.PlayerJobLeaveEvent
import wiki.ecohub.ecojobs.jobs.service.JobService
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import wiki.ecohub.game.entity.toDispatcher

/** Charges the join and leave prices and runs the join and leave effects. */
class PriceListener(private val jobs: JobService) : Listener {
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    fun onJoin(event: PlayerJobJoinEvent) {
        val player = event.player as? Player ?: return
        val job = jobs.loaded(event.job) ?: return

        if (!job.rules.joinPrice.canAfford(player)) {
            event.isCancelled = true
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onJoinComplete(event: PlayerJobJoinEvent) {
        val player = event.player as? Player ?: return
        val job = jobs.loaded(event.job) ?: return

        job.rules.joinPrice.pay(player)
        job.effects.join?.trigger(player.toDispatcher())
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    fun onLeave(event: PlayerJobLeaveEvent) {
        val player = event.player as? Player ?: return
        val job = jobs.loaded(event.job) ?: return

        if (!job.rules.leavePrice.canAfford(player)) {
            event.isCancelled = true
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onLeaveComplete(event: PlayerJobLeaveEvent) {
        val player = event.player as? Player ?: return
        val job = jobs.loaded(event.job) ?: return

        job.rules.leavePrice.pay(player)
        job.effects.leave?.trigger(player.toDispatcher())
    }
}
