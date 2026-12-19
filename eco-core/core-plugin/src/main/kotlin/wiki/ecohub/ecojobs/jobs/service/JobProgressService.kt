package wiki.ecohub.ecojobs.jobs.service

import wiki.ecohub.ecojobs.api.job.Job as JobApi
import wiki.ecohub.ecojobs.api.progress.JobProgressManager
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** Players' levels, XP and pay in jobs, for the API. A job that is no longer loaded reads as locked. */
class JobProgressService(
    private val jobs: JobService,
    private val store: JobStore,
    private val progress: ProgressService,
    private val money: MoneyService
) : JobProgressManager {
    override fun getLevel(player: OfflinePlayer, job: JobApi): Int =
        jobs.loaded(job)?.let { store.level(player, it.keys) } ?: 0

    override fun getXp(player: OfflinePlayer, job: JobApi): Double =
        jobs.loaded(job)?.let { store.xpOf(player, it.keys) } ?: 0.0

    override fun getRequiredXp(player: OfflinePlayer, job: JobApi): Double =
        jobs.loaded(job)?.let { it.progression.curve.xpToReach(store.level(player, it.keys) + 1) }
            ?: Double.POSITIVE_INFINITY

    override fun getProgress(player: OfflinePlayer, job: JobApi): Double =
        jobs.loaded(job)?.let { progress.progress(player, it) } ?: 0.0

    override fun getTotalLevel(player: OfflinePlayer): Int = jobs.getJobs().sumOf { store.level(player, it.keys) }

    override fun giveXp(player: Player, job: JobApi, xp: Double, withMultipliers: Boolean) {
        jobs.loaded(job)?.let { progress.giveXp(player, it, xp, withMultipliers) }
    }

    override fun giveMoney(player: Player, job: JobApi, amount: Double): Boolean =
        jobs.loaded(job)?.let { money.giveMoney(player, it, amount) } == true

    override fun reset(player: OfflinePlayer, job: JobApi) {
        jobs.loaded(job)?.let { progress.reset(player, it) }
    }
}
