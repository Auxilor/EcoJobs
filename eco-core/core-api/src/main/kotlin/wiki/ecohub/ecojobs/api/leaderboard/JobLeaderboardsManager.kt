package wiki.ecohub.ecojobs.api.leaderboard

import wiki.ecohub.ecojobs.api.job.Job
import org.bukkit.OfflinePlayer

/** Each job's level leaderboard, refreshed on a schedule by eco. */
interface JobLeaderboardsManager {
    /** `leaderboard.enabled`; while off, positions and top players are null. */
    fun isEnabled(): Boolean

    /** [player]'s place on [job]'s leaderboard, from 1; null when unranked. */
    fun getPosition(player: OfflinePlayer, job: Job): Int?

    /** Who holds [position] on [job]'s leaderboard, from 1; null when nobody does. */
    fun getTop(job: Job, position: Int): OfflinePlayer?

    /** How many players have [job] active. */
    fun getTotalPlayers(job: Job): Int
}
