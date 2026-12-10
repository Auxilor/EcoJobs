package com.willfp.ecojobs.jobs.integration

import com.willfp.ecojobs.api.event.PlayerJobLeaveEvent
import com.willfp.ecojobs.jobs.service.JobService
import com.willfp.ecojobs.jobs.service.ProgressService
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener

/** Resets a job with `reset-on-quit` when a player leaves it. */
class ResetOnLeaveListener(
    private val jobs: JobService,
    private val progress: ProgressService,
    private val settings: JobSettings
) : Listener {
    @EventHandler(ignoreCancelled = true)
    fun onJobLeave(event: PlayerJobLeaveEvent) {
        val job = jobs.loaded(event.job) ?: return

        if (job.resetsOnQuit) {
            progress.reset(event.player, job, settings.resetOnQuitRelocks)
        }
    }
}
