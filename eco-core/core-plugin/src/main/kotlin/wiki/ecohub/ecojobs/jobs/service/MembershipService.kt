package wiki.ecohub.ecojobs.jobs.service

import wiki.ecohub.ecojobs.api.event.PlayerJobJoinEvent
import wiki.ecohub.ecojobs.api.event.PlayerJobLeaveEvent
import wiki.ecohub.ecojobs.api.event.PlayerJobUnlockEvent
import wiki.ecohub.ecojobs.core.event.EventDispatcher
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/**
 * Which jobs players have unlocked and joined, and joining and leaving them. A category ID of null
 * means the jobs with no category.
 */
class MembershipService(
    private val jobs: JobService,
    private val store: JobStore,
    private val events: EventDispatcher,
    private val limitOf: (Player, String?) -> Int
) {
    /** If [job] is unlocked: level 1 or above. */
    fun hasJob(player: OfflinePlayer, job: Job): Boolean = store.level(player, job.keys) > 0

    fun isActive(player: OfflinePlayer, job: Job): Boolean = job in active(player)

    /** The jobs [player] has joined that still exist. */
    fun active(player: OfflinePlayer): List<Job> = store.activeIds(player).mapNotNull(jobs::getJob)

    fun activeIn(player: OfflinePlayer, categoryId: String?): List<Job> =
        active(player).filter { it.categoryId == categoryId }

    /** Unlocked jobs in [categoryId], highest level first. */
    fun unlockedIn(player: OfflinePlayer, categoryId: String?): List<Job> = jobs.getJobs()
        .sortedByDescending { store.level(player, it.keys) }
        .filter { hasJob(player, it) && it.categoryId == categoryId }

    /** How many jobs in [categoryId] [player] can have active, from config and permissions. */
    fun limit(player: Player, categoryId: String?): Int = limitOf(player, categoryId)

    /** If [player] has [job] unlocked, is not in it, and is under the limit of its category. */
    fun canJoin(player: Player, job: Job): Boolean =
        activeIn(player, job.categoryId).size < limit(player, job.categoryId) &&
            !isActive(player, job) &&
            hasJob(player, job)

    /** Joins [job] unless already in it, firing [PlayerJobJoinEvent]. */
    fun join(player: OfflinePlayer, job: Job) {
        if (!isActive(player, job) && events.dispatch(PlayerJobJoinEvent(player, job))) {
            store.setActiveIds(player, (active(player) + job).map { it.id })
        }
    }

    /** Leaves [job] if in it, firing [PlayerJobLeaveEvent]. */
    fun leave(player: OfflinePlayer, job: Job) {
        if (isActive(player, job) && events.dispatch(PlayerJobLeaveEvent(player, job))) {
            forceLeave(player, job)
        }
    }

    /** Unlocks [job] at level 1 unless already unlocked, firing [PlayerJobUnlockEvent]. */
    fun unlock(player: OfflinePlayer, job: Job): Boolean {
        if (hasJob(player, job) || !events.dispatch(PlayerJobUnlockEvent(player, job))) {
            return false
        }

        store.setLevel(player, job.keys, 1)

        return true
    }

    /** Leaves [job] with no event and no checks. */
    fun forceLeave(player: OfflinePlayer, job: Job) {
        store.setActiveIds(player, (active(player) - job).map { it.id })
    }
}
