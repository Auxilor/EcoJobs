package wiki.ecohub.ecojobs.jobs.integration

import wiki.ecohub.ecojobs.api.event.PlayerJobLeaveEvent
import wiki.ecohub.ecojobs.jobs.service.JobService
import wiki.ecohub.ecojobs.jobs.service.ProgressService
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener

/** Resets a job with `reset-on-quit` when a player leaves it. */
class ResetOnLeaveListener(
    private val jobs: JobService,
    private val progress: ProgressService,
    private val settings: JobSettings
) : Listener {
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onJobLeave(event: PlayerJobLeaveEvent) {
        val job = jobs.loaded(event.job) ?: return

        if (job.resetsOnQuit) {
            progress.reset(event.player, job, settings.resetOnQuitRelocks)
        }
    }
}
