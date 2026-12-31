package wiki.ecohub.ecojobs.jobs.service

import wiki.ecohub.core.platform.isTickThread
import wiki.ecohub.ecojobs.api.event.PlayerJobResetEvent
import wiki.ecohub.ecojobs.core.event.EventDispatcher
import wiki.ecohub.ecojobs.jobs.model.isGrantableAmount
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.curve.LevelProgression
import wiki.ecohub.modules.progression.curve.StopReason
import java.util.concurrent.ConcurrentHashMap
import java.util.logging.Logger

/** Players' XP and levels in jobs: gaining XP, levelling up and resetting. */
class ProgressService(
    private val store: JobStore,
    private val membership: MembershipService,
    private val events: EventDispatcher,
    private val multiplierOf: (Player) -> Double,
    private val logger: Logger,
    private val onGain: (Player, Job) -> Unit = { _, _ -> }
) {
    private val warnedInactiveJobs = ConcurrentHashMap.newKeySet<String>()

    /** Progress to the next level, from 0 to 1. */
    fun progress(player: OfflinePlayer, job: Job): Double {
        val level = store.level(player, job.keys)

        return LevelProgression.progressFraction(
            currentXp = store.xpOf(player, job.keys),
            required = job.progression.curve.xpToReach(level + 1),
            atMaxLevel = level >= job.maxLevel
        )
    }

    /** Progress to the next level, from 0 to 100. */
    fun percentage(player: OfflinePlayer, job: Job): Double = progress(player, job) * PERCENT

    /**
     * Gives XP in a job the player has joined, with their XP multiplier unless [withMultipliers] is
     * false, firing the XP gain event first.
     */
    fun giveXp(player: Player, job: Job, experience: Double, withMultipliers: Boolean = true) {
        val amount = if (withMultipliers) experience * multiplierOf(player) else experience

        if (!membership.isActive(player, job)) {
            warnInactive(job)
        } else if (isGrantable(amount, job)) {
            val event = JobXpGainEvent(player, job, amount, !withMultipliers)

            if (events.dispatch(event)) {
                giveExactXp(player, job, event.amount)
            }
        }
    }

    /** Gives exactly this much XP in a job the player has joined, with no XP gain event. */
    fun giveExactXp(player: Player, job: Job, experience: Double) {
        if (!membership.isActive(player, job) || !isGrantable(experience, job)) {
            return
        }

        val startLevel = store.level(player, job.keys)
        val change = LevelProgression.progress(
            curve = job.progression.curve,
            currentLevel = startLevel,
            currentXp = store.xpOf(player, job.keys),
            amount = experience
        )

        if (change.stopReason == StopReason.INVALID_REQUIREMENT) {
            job.progression.brokenLevelWarnings.warnOnce(startLevel + 1)
        }

        store.setXp(player, job.keys, change.newXp)
        onGain(player, job)

        change.levelsGained?.let { gained ->
            store.setLevel(player, job.keys, change.newLevel)

            for (level in gained) {
                events.dispatch(JobLevelUpEvent(player, job, level))
            }
        }
    }

    /**
     * Level and XP back to the start, then fires [PlayerJobResetEvent]. With [relock], a job not
     * unlocked by default locks again.
     */
    fun reset(player: OfflinePlayer, job: Job, relock: Boolean = true) {
        store.setLevel(player, job.keys, if (relock && !job.isUnlockedByDefault) 0 else 1)
        store.setXp(player, job.keys, 0.0)
        events.dispatch(PlayerJobResetEvent(player, job, isAsync = !Bukkit.getServer().isTickThread()))
    }

    private fun warnInactive(job: Job) {
        if (warnedInactiveJobs.add(job.id)) {
            logger.warning("Gave no xp in job ${job.id} to a player who has not joined it")
        }
    }

    private fun isGrantable(amount: Double, job: Job): Boolean {
        val grantable = isGrantableAmount(amount)

        if (!grantable) {
            logger.warning("Refused a non-positive xp grant of $amount for job ${job.id}")
        }

        return grantable
    }
}

private const val PERCENT = 100.0
