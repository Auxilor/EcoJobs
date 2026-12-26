package wiki.ecohub.ecojobs.jobs.service

import wiki.ecohub.ecojobs.core.persistence.JobDataKeys
import wiki.ecohub.ecojobs.core.persistence.JobKeys
import wiki.ecohub.ecojobs.jobs.model.countActiveJobs
import wiki.ecohub.ecojobs.jobs.model.mergeLegacyActiveJob
import org.bukkit.OfflinePlayer
import wiki.ecohub.core.Eco
import wiki.ecohub.game.entity.player.profile
import java.util.UUID

/** Reads and writes players' active jobs, levels and XP. */
class JobStore(private val keys: JobDataKeys) {
    /** The IDs of the jobs [player] has joined, moving a 1.x.x active job into the list first. */
    fun activeIds(player: OfflinePlayer): List<String> {
        val profile = player.profile

        mergeLegacyActiveJob(profile.read(keys.activeJobs), profile.read(keys.legacyActiveJob))?.let { merged ->
            profile.write(keys.activeJobs, merged)
            profile.write(keys.legacyActiveJob, "")
        }

        return profile.read(keys.activeJobs)
    }

    fun setActiveIds(player: OfflinePlayer, ids: List<String>) {
        player.profile.write(keys.activeJobs, ids)
    }

    fun level(player: OfflinePlayer, jobKeys: JobKeys): Int = player.profile.read(jobKeys.level)

    fun setLevel(player: OfflinePlayer, jobKeys: JobKeys, level: Int) {
        player.profile.write(jobKeys.level, level)
    }

    fun xpOf(player: OfflinePlayer, jobKeys: JobKeys): Double = player.profile.read(jobKeys.xp)

    fun setXp(player: OfflinePlayer, jobKeys: JobKeys, xp: Double) {
        player.profile.write(jobKeys.xp, xp)
    }

    /**
     * How many of [players] have each job active, in one bulk read. Reads the keys directly: the
     * legacy move in [activeIds] would write two profiles per unmigrated player on every refresh.
     */
    fun countActive(players: Set<UUID>): Map<String, Int> = countActiveJobs(
        players,
        Eco.get().readAllProfileValues(players, keys.activeJobs),
        Eco.get().readAllProfileValues(players, keys.legacyActiveJob)
    )
}
