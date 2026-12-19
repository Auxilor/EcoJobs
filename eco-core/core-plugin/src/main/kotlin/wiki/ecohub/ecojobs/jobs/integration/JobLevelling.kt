package wiki.ecohub.ecojobs.jobs.integration

import wiki.ecohub.ecojobs.jobs.service.Job
import wiki.ecohub.ecojobs.jobs.service.JobLevelUpEvent
import wiki.ecohub.ecojobs.jobs.service.JobService
import wiki.ecohub.ecojobs.jobs.service.JobStore
import wiki.ecohub.ecojobs.jobs.service.JobXpGainEvent
import wiki.ecohub.ecojobs.jobs.service.ProgressService
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.progression.level.LevelledKind
import wiki.ecohub.rules.counter.Accumulator

/**
 * Jobs as a levelled kind: `has_job_level`, `level_up_job`, `gain_job_xp`, `give_job_xp` and
 * `job_xp_multiplier`.
 */
class JobLevelling(
    private val jobs: JobService,
    private val store: JobStore,
    private val progress: ProgressService
) : LevelledKind<Job>(
    name = "job",
    plural = "jobs",
    levelUpEvent = JobLevelUpEvent::class.java,
    xpGainEvent = JobXpGainEvent::class.java
) {
    override fun get(id: String): Job? = jobs.getJob(id)

    override fun all(): Collection<Job> = jobs.getJobs()

    override fun levelOf(player: Player, levelled: Job): Int = store.level(player, levelled.keys)

    override fun giveXp(player: Player, levelled: Job, amount: Double) {
        progress.giveXp(player, levelled, amount)
    }

    /** Gives [job] the XP from its XP gain methods, for players who [can gain][canGain] it. */
    fun accumulatorFor(plugin: EcoPlugin, job: Job, canGain: (Player) -> Boolean): Accumulator = xpAccumulator(
        plugin,
        afkConfigKey = "jobs.prevent-levelling-while-afk",
        ignoreCreative = true,
        canGain = canGain
    ) { player, xp -> giveXp(player, job, xp) }
}
