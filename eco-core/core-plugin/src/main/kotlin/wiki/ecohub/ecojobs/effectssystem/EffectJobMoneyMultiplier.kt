package wiki.ecohub.ecojobs.effectssystem

import org.bukkit.event.EventHandler
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.arguments
import wiki.ecohub.ecojobs.api.event.PlayerJobMoneyGainEvent
import wiki.ecohub.ecojobs.jobs.service.Job
import wiki.ecohub.ecojobs.jobs.service.JobService
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.MultiMultiplierEffect

class EffectJobMoneyMultiplier(
    private val jobs: JobService
) : MultiMultiplierEffect<Job>("job_money_multiplier") {
    override val description = "Multiplies money earned for one or all EcoJobs jobs while the holder is active."

    override val categories = setOf("economy")

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the multiplier!",
            description = "The money multiplier. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        optional(
            name = "jobs",
            description = "List of job names to apply the multiplier to. If omitted, applies to all jobs.",
            type = ArgType.STRING_LIST
        )
    }

    override val key = "jobs"

    override fun getElement(key: String) = jobs.getJob(key)

    override fun getAllElements() = jobs.getJobs()

    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerJobMoneyGainEvent) {
        val job = jobs.loaded(event.job) ?: return

        event.amount *= getMultiplier(event.player.toDispatcher(), job)
    }
}
