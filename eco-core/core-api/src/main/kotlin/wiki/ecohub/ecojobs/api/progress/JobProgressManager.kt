package wiki.ecohub.ecojobs.api.progress

import wiki.ecohub.ecojobs.api.job.Job
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** Players' levels, XP and pay in jobs. */
interface JobProgressManager {
    /** 0 while locked. */
    fun getLevel(player: OfflinePlayer, job: Job): Int

    /** The XP towards the next level. */
    fun getXp(player: OfflinePlayer, job: Job): Double

    /** The XP the next level needs; infinite at the max level. */
    fun getRequiredXp(player: OfflinePlayer, job: Job): Double

    /** Progress to the next level, from 0 to 1. */
    fun getProgress(player: OfflinePlayer, job: Job): Double

    /** Every job's level added up. */
    fun getTotalLevel(player: OfflinePlayer): Int

    /**
     * Gives XP in a job the player has joined, as `/ecojobs givexp` does: with their XP multiplier
     * unless [withMultipliers] is false. Fires the XP gain and level up events.
     */
    fun giveXp(player: Player, job: Job, xp: Double, withMultipliers: Boolean = true)

    /**
     * Pays [amount] for a job the player has joined, firing the money gain event first.
     *
     * @return False when nothing was paid.
     */
    fun giveMoney(player: Player, job: Job, amount: Double): Boolean

    /**
     * Level and XP back to the start, as `/ecojobs reset` does. A job not unlocked by default locks
     * again. Fires the reset event.
     */
    fun reset(player: OfflinePlayer, job: Job)
}
