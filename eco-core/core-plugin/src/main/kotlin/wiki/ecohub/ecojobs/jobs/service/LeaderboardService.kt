package wiki.ecohub.ecojobs.jobs.service

import wiki.ecohub.ecojobs.api.job.Job as JobApi
import wiki.ecohub.ecojobs.api.leaderboard.JobLeaderboardsManager
import org.bukkit.OfflinePlayer
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboard
import wiki.ecohub.modules.leaderboards.playerbase.PlayerbaseTally

/**
 * Each job's level leaderboard and the tally of players in each job. Swapped whole on reload and
 * read from every region on Folia.
 */
class LeaderboardService(private val enabled: () -> Boolean) : JobLeaderboardsManager {
    @Volatile
    private var boards = emptyMap<String, Leaderboard>()

    @Volatile
    private var tally: PlayerbaseTally? = null

    fun replace(boards: Map<String, Leaderboard>, tally: PlayerbaseTally) {
        this.boards = boards
        this.tally = tally
    }

    override fun isEnabled(): Boolean = enabled()

    /** [job]'s leaderboard; null while leaderboards are disabled. */
    fun boardOf(job: JobApi): Leaderboard? = boards[job.id]

    override fun getPosition(player: OfflinePlayer, job: JobApi): Int? = boardOf(job)?.getPosition(player.uniqueId)

    override fun getTop(job: JobApi, position: Int): OfflinePlayer? = boardOf(job)?.getTop(position)?.player

    /** Refreshed on eco's leaderboard cycle. */
    override fun getTotalPlayers(job: JobApi): Int = tally?.getCount(job.id) ?: 0
}
