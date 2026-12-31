package wiki.ecohub.ecojobs.effectssystem

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import wiki.ecohub.ecojobs.api.event.PlayerJobLeaveEvent
import wiki.ecohub.ecojobs.jobs.service.Job
import wiki.ecohub.ecojobs.jobs.service.JobService
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class TriggerLeaveJob(
    private val jobs: JobService,
    private val levelOf: (Player, Job) -> Int
) : Trigger("leave_job") {
    override val description = "Fires when the player leaves a job."

    override val categories = setOf("player")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.EVENT,
        TriggerParameter.VALUE
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.VALUE to "The player's level in the job they left"
    )

    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerJobLeaveEvent) {
        val player = event.player as? Player ?: return
        val job = jobs.loaded(event.job) ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                event = event,
                value = levelOf(player, job).toDouble()
            )
        )
    }
}
