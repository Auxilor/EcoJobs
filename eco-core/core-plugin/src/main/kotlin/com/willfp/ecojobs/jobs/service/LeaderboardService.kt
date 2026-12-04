package com.willfp.ecojobs.jobs.service

import com.willfp.ecojobs.api.job.Job as JobApi
import org.bukkit.OfflinePlayer
import wiki.ecohub.modules.leaderboards.Leaderboard
import wiki.ecohub.modules.leaderboards.PlayerbaseTally

/**
 * Each job's level leaderboard and the tally of players in each job. Swapped whole on reload and
 * read from every region on Folia.
 */
class LeaderboardService(private val enabled: () -> Boolean) {
    @Volatile
    private var boards = emptyMap<String, Leaderboard>()

    @Volatile
    private var tally: PlayerbaseTally? = null

    fun replace(boards: Map<String, Leaderboard>, tally: PlayerbaseTally) {
        this.boards = boards
        this.tally = tally
    }

    /** `leaderboard.enabled`. */
    fun isEnabled(): Boolean = enabled()

    /** [job]'s leaderboard; null while leaderboards are disabled. */
    fun boardOf(job: JobApi): Leaderboard? = boards[job.id]

    /** [player]'s place on [job]'s leaderboard, from 1; null when unranked. */
    fun position(player: OfflinePlayer, job: JobApi): Int? = boardOf(job)?.getPosition(player.uniqueId)

    /** How many players have [job] active, refreshed on eco's leaderboard cycle. */
    fun totalPlayers(job: JobApi): Int = tally?.getCount(job.id) ?: 0
}
