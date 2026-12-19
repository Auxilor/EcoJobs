package wiki.ecohub.ecojobs

import wiki.ecohub.ecojobs.api.event.PlayerJobExpGainEvent
import wiki.ecohub.ecojobs.api.event.PlayerJobJoinEvent
import wiki.ecohub.ecojobs.api.event.PlayerJobLeaveEvent
import wiki.ecohub.ecojobs.api.event.PlayerJobLevelUpEvent
import wiki.ecohub.ecojobs.api.event.PlayerJobMoneyGainEvent
import wiki.ecohub.ecojobs.api.event.PlayerJobResetEvent
import wiki.ecohub.ecojobs.api.event.PlayerJobUnlockEvent
import wiki.ecohub.ecojobs.jobs.service.JobLevelUpEvent
import wiki.ecohub.ecojobs.jobs.service.JobXpGainEvent
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@Suppress("F010")
class ApiEventsTest {
    private val player = mockk<Player>()
    private val miner = job("miner")

    @BeforeEach
    fun mainThread() {
        mockkStatic(Bukkit::class)
        every { Bukkit.isPrimaryThread() } returns true
    }

    @AfterEach
    fun release() {
        unmockkStatic(Bukkit::class)
    }

    @Test
    fun `xp gain carries the flag`() {
        val event = PlayerJobExpGainEvent(player, miner, 2.0, true)

        event.amount = 5.0

        assertEquals(5.0, event.amount)
        assertTrue(event.isMultiply)
        assertSame(miner, event.job)
    }

    @Test
    fun `join and leave are cancellable`() {
        val join = PlayerJobJoinEvent(player, miner)
        val leave = PlayerJobLeaveEvent(player, miner)

        join.isCancelled = true

        assertTrue(join.isCancelled)
        assertFalse(leave.isCancelled)
    }

    @Test
    fun `money gain amount can change`() {
        val event = PlayerJobMoneyGainEvent(player, miner, 1.0)

        event.amount = 4.0

        assertEquals(4.0, event.amount)
    }

    @Test
    fun `plugin events share handlers`() {
        assertSame(PlayerJobLevelUpEvent.handlerList, JobLevelUpEvent(player, miner, 2).handlers)
        assertSame(PlayerJobExpGainEvent.handlerList, JobXpGainEvent(player, miner, 1.0, false).handlers)
    }

    @Test
    fun `xp writes through to amount`() {
        val event = JobXpGainEvent(player, miner, 1.0, false)

        event.xp = 9.0

        assertEquals(9.0, event.amount)
        assertEquals(2, JobLevelUpEvent(player, miner, 2).newLevel)
    }

    @Test
    fun `unlock is cancellable`() {
        val event = PlayerJobUnlockEvent(player, miner)

        event.isCancelled = true

        assertTrue(event.isCancelled)
        assertSame(PlayerJobUnlockEvent.handlerList, event.handlers)
    }

    @Test
    fun `reset is sync on main thread`() {
        val event = PlayerJobResetEvent(player, miner)

        assertFalse(event.isAsynchronous)
        assertSame(miner, event.job)
        assertSame(PlayerJobResetEvent.handlerList, event.handlers)
    }

    @Test
    fun `reset is async off it`() {
        every { Bukkit.isPrimaryThread() } returns false

        assertTrue(PlayerJobResetEvent(player, miner).isAsynchronous)
    }
}
