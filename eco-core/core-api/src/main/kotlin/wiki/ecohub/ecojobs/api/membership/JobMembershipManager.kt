package wiki.ecohub.ecojobs.api.membership

import wiki.ecohub.ecojobs.api.job.Job
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** Which jobs players have unlocked and joined. A category ID of null means the jobs with no category. */
interface JobMembershipManager {
    /** If [job] is unlocked: level 1 or above. */
    fun hasJob(player: OfflinePlayer, job: Job): Boolean

    /** If [player] has joined [job]. */
    fun isActive(player: OfflinePlayer, job: Job): Boolean

    /** Every job [player] has joined. */
    fun getActiveJobs(player: OfflinePlayer): List<Job>

    /** The jobs [player] has joined in [categoryId]. */
    fun getActiveJobs(player: OfflinePlayer, categoryId: String?): List<Job>

    /** The jobs [player] has unlocked in [categoryId], highest level first. */
    fun getUnlockedJobs(player: OfflinePlayer, categoryId: String?): List<Job>

    /** How many jobs in [categoryId] [player] can have active, from config and permissions. */
    fun getLimit(player: Player, categoryId: String?): Int

    /** If [player] has [job] unlocked, is not in it, and is under the limit of its category. */
    fun canJoin(player: Player, job: Job): Boolean

    /**
     * Joins [job] as `/jobs join` does, without the unlock and limit checks. Fires the join event.
     *
     * @return If the player is in the job afterwards.
     */
    fun join(player: OfflinePlayer, job: Job): Boolean

    /**
     * Leaves [job] as `/jobs leave` does. Fires the leave event.
     *
     * @return If the player is out of the job afterwards.
     */
    fun leave(player: OfflinePlayer, job: Job): Boolean

    /**
     * Unlocks [job] at level 1 as `/ecojobs unlock` does. Fires the unlock event.
     *
     * @return False when the job was already unlocked or the unlock was cancelled.
     */
    fun unlock(player: OfflinePlayer, job: Job): Boolean
}
