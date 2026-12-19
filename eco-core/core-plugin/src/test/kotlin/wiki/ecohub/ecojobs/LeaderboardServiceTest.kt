package wiki.ecohub.ecojobs

import wiki.ecohub.ecojobs.jobs.service.LeaderboardService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboard
import wiki.ecohub.modules.leaderboards.leaderboard.LeaderboardEntry
import wiki.ecohub.modules.leaderboards.playerbase.PlayerbaseTally
import java.util.UUID

class LeaderboardServiceTest {
    private val miner = job("miner")
    private val uuid = UUID.randomUUID()
    private val player = mockk<Player> { every { uniqueId } returns uuid }

    @Test
    fun `no boards ranks nothing`() {
        val leaderboards = LeaderboardService { true }

        assertNull(leaderboards.boardOf(miner))
        assertNull(leaderboards.getPosition(player, miner))
        assertEquals(0, leaderboards.getTotalPlayers(miner))
    }

    @Test
    fun `boards are read by job`() {
        val board = mockk<Leaderboard> { every { getPosition(uuid) } returns 3 }
        val tally = mockk<PlayerbaseTally> { every { getCount("miner") } returns 7 }
        val leaderboards = LeaderboardService { true }

        leaderboards.replace(mapOf("miner" to board), tally)

        assertSame(board, leaderboards.boardOf(miner))
        assertEquals(3, leaderboards.getPosition(player, miner))
        assertEquals(7, leaderboards.getTotalPlayers(miner))
    }

    @Test
    fun `top reads the board entry`() {
        val top = mockk<OfflinePlayer>()
        val entry = mockk<LeaderboardEntry> { every { player } returns top }
        val board = mockk<Leaderboard> {
            every { getTop(1) } returns entry
            every { getTop(2) } returns null
        }
        val leaderboards = LeaderboardService { true }

        leaderboards.replace(mapOf("miner" to board), mockk())

        assertSame(top, leaderboards.getTop(miner, 1))
        assertNull(leaderboards.getTop(miner, 2))
        assertNull(leaderboards.getTop(job("farmer"), 1))
    }

    @Test
    fun `enabled reads the setting`() {
        assertFalse(LeaderboardService { false }.isEnabled())
    }
}
