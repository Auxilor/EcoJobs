package wiki.ecohub.ecojobs

import wiki.ecohub.ecojobs.api.event.PlayerJobExpGainEvent
import wiki.ecohub.ecojobs.api.event.PlayerJobLevelUpEvent
import wiki.ecohub.ecojobs.api.event.PlayerJobResetEvent
import wiki.ecohub.ecojobs.jobs.service.Job
import wiki.ecohub.ecojobs.jobs.service.MembershipService
import wiki.ecohub.ecojobs.jobs.service.ProgressService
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
import java.util.logging.Logger

class ProgressServiceTest {
    private val player = mockk<Player>()
    private val miner = job("miner")
    private val fake = FakeStore().apply {
        activeIds = listOf("miner")
        levels[miner.keys] = 1
    }

    @BeforeEach
    fun mainThread() {
        mockkStatic(Bukkit::class)
        every { Bukkit.getServer() } returns mockk { every { isPrimaryThread } returns true }
    }

    @AfterEach
    fun release() {
        unmockkStatic(Bukkit::class)
    }

    private fun progress(events: RecordingEvents = RecordingEvents(), multiplier: Double = 1.0) = ProgressService(
        store = fake.store,
        membership = MembershipService(jobServiceOf(miner), fake.store, events) { _, _ -> 1 },
        events = events,
        multiplierOf = { multiplier },
        logger = Logger.getAnonymousLogger()
    )

    private fun level(job: Job = miner): Int = fake.levels[job.keys] ?: 0

    @Test
    fun `xp is multiplied and fired`() {
        val events = RecordingEvents()

        progress(events, multiplier = 2.0).giveXp(player, miner, 3.0)

        val event = events.fired.filterIsInstance<PlayerJobExpGainEvent>().single()
        assertEquals(6.0, event.amount)
        assertFalse(event.isMultiply)
        assertEquals(6.0, fake.xp[miner.keys])
    }

    @Test
    fun `unmultiplied xp is marked`() {
        val events = RecordingEvents()

        progress(events, multiplier = 2.0).giveXp(player, miner, 3.0, withMultipliers = false)

        val event = events.fired.filterIsInstance<PlayerJobExpGainEvent>().single()
        assertEquals(3.0, event.amount)
        assertTrue(event.isMultiply)
    }

    @Test
    fun `cancelled xp is not given`() {
        progress(RecordingEvents { it is PlayerJobExpGainEvent }).giveXp(player, miner, 3.0)

        assertEquals(null, fake.xp[miner.keys])
    }

    @Test
    fun `xp needs the job active`() {
        val events = RecordingEvents()
        fake.activeIds = emptyList()

        progress(events).giveXp(player, miner, 3.0)

        assertTrue(events.fired.isEmpty())
    }

    @Test
    fun `non-positive xp is refused`() {
        val events = RecordingEvents()

        progress(events).giveXp(player, miner, -5.0)
        progress(events).giveExactXp(player, miner, 0.0)

        assertTrue(events.fired.isEmpty())
        assertEquals(1, level())
    }

    @Test
    fun `each level crossed fires once`() {
        val events = RecordingEvents()

        progress(events).giveExactXp(player, miner, 35.0)

        assertEquals(3, level())
        assertEquals(listOf(2, 3), events.fired.filterIsInstance<PlayerJobLevelUpEvent>().map { it.level })
    }

    @Test
    fun `progress is a fraction`() {
        fake.xp[miner.keys] = 5.0

        assertEquals(0.5, progress().progress(player, miner))
        assertEquals(50.0, progress().percentage(player, miner))
    }

    @Test
    fun `reset relocks locked jobs`() {
        val locked = job("locked", unlockedByDefault = false)
        fake.levels[locked.keys] = 4
        fake.xp[locked.keys] = 2.0

        progress().reset(player, locked)

        assertEquals(0, level(locked))
        assertEquals(0.0, fake.xp[locked.keys])
    }

    @Test
    fun `reset without relock keeps 1`() {
        val locked = job("locked", unlockedByDefault = false)
        fake.levels[locked.keys] = 4

        progress().reset(player, locked, relock = false)

        assertEquals(1, level(locked))
    }

    @Test
    fun `reset fires after saving`() {
        val events = RecordingEvents()
        fake.levels[miner.keys] = 4

        progress(events).reset(player, miner)

        assertEquals(1, level())
        assertSame(miner, events.fired.filterIsInstance<PlayerJobResetEvent>().single().job)
    }
}
