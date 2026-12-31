package wiki.ecohub.ecojobs.jobs.service

import wiki.ecohub.ecojobs.api.job.Job as JobApi
import wiki.ecohub.ecojobs.api.membership.JobMembershipManager
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** Which jobs players have unlocked and joined, for the API. A job that is no longer loaded is never held. */
class JobMembershipService(
    private val jobs: JobService,
    private val membership: MembershipService
) : JobMembershipManager {
    override fun hasJob(player: OfflinePlayer, job: JobApi): Boolean =
        jobs.loaded(job)?.let { membership.hasJob(player, it) } == true

    override fun isActive(player: OfflinePlayer, job: JobApi): Boolean =
        jobs.loaded(job)?.let { membership.isActive(player, it) } == true

    override fun getActiveJobs(player: OfflinePlayer): List<JobApi> = membership.active(player)

    override fun getActiveJobs(player: OfflinePlayer, categoryId: String?): List<JobApi> =
        membership.activeIn(player, categoryId)

    override fun getUnlockedJobs(player: OfflinePlayer, categoryId: String?): List<JobApi> =
        membership.unlockedIn(player, categoryId)

    override fun getLimit(player: Player, categoryId: String?): Int = membership.limit(player, categoryId)

    override fun canJoin(player: Player, job: JobApi): Boolean =
        jobs.loaded(job)?.let { membership.canJoin(player, it) } == true

    override fun join(player: OfflinePlayer, job: JobApi): Boolean {
        val loaded = jobs.loaded(job) ?: return false

        membership.join(player, loaded)

        return membership.isActive(player, loaded)
    }

    override fun leave(player: OfflinePlayer, job: JobApi): Boolean {
        val loaded = jobs.loaded(job) ?: return true

        membership.leave(player, loaded)

        return !membership.isActive(player, loaded)
    }

    override fun unlock(player: OfflinePlayer, job: JobApi): Boolean =
        jobs.loaded(job)?.let { membership.unlock(player, it) } == true
}
