package com.willfp.ecojobs

import com.willfp.ecojobs.jobs.service.LeaderboardService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import wiki.ecohub.modules.leaderboards.Leaderboard
import wiki.ecohub.modules.leaderboards.PlayerbaseTally
import java.util.UUID

class LeaderboardServiceTest {
    private val miner = job("miner")
    private val uuid = UUID.randomUUID()
    private val player = mockk<Player> { every { uniqueId } returns uuid }

    @Test
    fun `no boards ranks nothing`() {
        val leaderboards = LeaderboardService { true }

        assertNull(leaderboards.boardOf(miner))
        assertNull(leaderboards.position(player, miner))
        assertEquals(0, leaderboards.totalPlayers(miner))
    }

    @Test
    fun `boards are read by job`() {
        val board = mockk<Leaderboard> { every { getPosition(uuid) } returns 3 }
        val tally = mockk<PlayerbaseTally> { every { getCount("miner") } returns 7 }
        val leaderboards = LeaderboardService { true }

        leaderboards.replace(mapOf("miner" to board), tally)

        assertSame(board, leaderboards.boardOf(miner))
        assertEquals(3, leaderboards.position(player, miner))
        assertEquals(7, leaderboards.totalPlayers(miner))
    }

    @Test
    fun `enabled reads the setting`() {
        assertFalse(LeaderboardService { false }.isEnabled())
    }
}
