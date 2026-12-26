package wiki.ecohub.ecojobs

import wiki.ecohub.ecojobs.api.event.PlayerJobResetEvent
import wiki.ecohub.ecojobs.api.job.Job as JobApi
import wiki.ecohub.ecojobs.jobs.service.JobProgressService
import wiki.ecohub.ecojobs.jobs.service.MembershipService
import wiki.ecohub.ecojobs.jobs.service.MoneyService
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
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.logging.Logger

class JobProgressServiceTest {
    private val player = mockk<Player>()
    private val miner = job("miner")
    private val farmer = job("farmer")
    private val removed = mockk<JobApi> { every { id } returns "removed" }
    private val fake = FakeStore().apply {
        activeIds = listOf("miner")
        levels[miner.keys] = 1
        levels[farmer.keys] = 2
    }
    private val events = RecordingEvents()
    private val jobs = jobServiceOf(miner, farmer)
    private val membership = MembershipService(jobs, fake.store, events) { _, _ -> 1 }
    private val api = JobProgressService(
        jobs = jobs,
        store = fake.store,
        progress = ProgressService(fake.store, membership, events, { 2.0 }, Logger.getAnonymousLogger()),
        money = MoneyService(membership, events) { _, _ -> true }
    )

    @BeforeEach
    fun mainThread() {
        mockkStatic(Bukkit::class)
        every { Bukkit.getServer() } returns mockk { every { isPrimaryThread } returns true }
    }

    @AfterEach
    fun release() {
        unmockkStatic(Bukkit::class)
    }

    @Test
    fun `levels and xp are read`() {
        fake.xp[miner.keys] = 5.0

        assertEquals(1, api.getLevel(player, miner))
        assertEquals(5.0, api.getXp(player, miner))
        assertEquals(10.0, api.getRequiredXp(player, miner))
        assertEquals(0.5, api.getProgress(player, miner))
        assertEquals(3, api.getTotalLevel(player))
    }

    @Test
    fun `xp uses the multiplier`() {
        api.giveXp(player, miner, 2.0)
        assertEquals(4.0, fake.xp[miner.keys])

        api.giveXp(player, miner, 2.0, withMultipliers = false)
        assertEquals(6.0, fake.xp[miner.keys])
    }

    @Test
    fun `money and reset use services`() {
        assertTrue(api.giveMoney(player, miner, 1.0))

        api.reset(player, miner)

        assertEquals(1, events.fired.count { it is PlayerJobResetEvent })
    }

    @Test
    fun `unloaded jobs read as locked`() {
        assertEquals(0, api.getLevel(player, removed))
        assertEquals(0.0, api.getXp(player, removed))
        assertEquals(Double.POSITIVE_INFINITY, api.getRequiredXp(player, removed))
        assertEquals(0.0, api.getProgress(player, removed))
        assertFalse(api.giveMoney(player, removed, 1.0))

        api.giveXp(player, removed, 1.0)
        api.reset(player, removed)

        assertTrue(events.fired.isEmpty())
    }
}
