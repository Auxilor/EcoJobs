package wiki.ecohub.ecojobs

import wiki.ecohub.ecojobs.api.event.PlayerJobJoinEvent
import wiki.ecohub.ecojobs.api.event.PlayerJobLeaveEvent
import wiki.ecohub.ecojobs.api.event.PlayerJobUnlockEvent
import wiki.ecohub.ecojobs.jobs.service.Job
import wiki.ecohub.ecojobs.jobs.service.MembershipService
import io.mockk.mockk
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MembershipServiceTest {
    private val player = mockk<Player>()
    private val miner = job("miner")
    private val farmer = job("farmer")
    private val builder = job("builder", categoryId = "craft")
    private val fake = FakeStore()

    private fun membership(events: RecordingEvents = RecordingEvents(), limit: Int = 1) = MembershipService(
        jobs = jobServiceOf(miner, farmer, builder),
        store = fake.store,
        events = events,
        limitOf = { _, _ -> limit }
    )

    private fun unlock(vararg jobs: Job) {
        jobs.forEach { fake.levels[it.keys] = 1 }
    }

    @Test
    fun `unlocked means level 1 or more`() {
        assertFalse(membership().hasJob(player, miner))
        unlock(miner)
        assertTrue(membership().hasJob(player, miner))
    }

    @Test
    fun `active skips removed jobs`() {
        fake.activeIds = listOf("miner", "removed")

        assertEquals(listOf(miner), membership().active(player))
    }

    @Test
    fun `active filters by category`() {
        fake.activeIds = listOf("miner", "builder")

        assertEquals(listOf(miner), membership().activeIn(player, null))
        assertEquals(listOf(builder), membership().activeIn(player, "craft"))
    }

    @Test
    fun `unlocked jobs sort by level`() {
        fake.levels[miner.keys] = 2
        fake.levels[farmer.keys] = 5

        assertEquals(listOf(farmer, miner), membership().unlockedIn(player, null))
    }

    @Test
    fun `join needs unlocked and limit`() {
        val membership = membership()

        assertFalse(membership.canJoin(player, miner))
        unlock(miner, farmer)
        assertTrue(membership.canJoin(player, miner))
        membership.join(player, miner)
        assertFalse(membership.canJoin(player, miner))
        assertFalse(membership.canJoin(player, farmer))
    }

    @Test
    fun `join fires and saves`() {
        val events = RecordingEvents()

        membership(events).join(player, miner)

        assertEquals(listOf("miner"), fake.activeIds)
        assertEquals(1, events.fired.count { it is PlayerJobJoinEvent })
    }

    @Test
    fun `cancelled join saves nothing`() {
        membership(RecordingEvents { it is PlayerJobJoinEvent }).join(player, miner)

        assertTrue(fake.activeIds.isEmpty())
    }

    @Test
    fun `joining twice fires once`() {
        val events = RecordingEvents()
        val membership = membership(events)

        membership.join(player, miner)
        membership.join(player, miner)

        assertEquals(1, events.fired.size)
    }

    @Test
    fun `leave fires and saves`() {
        val events = RecordingEvents()
        fake.activeIds = listOf("miner", "farmer")

        membership(events).leave(player, miner)

        assertEquals(listOf("farmer"), fake.activeIds)
        assertEquals(1, events.fired.count { it is PlayerJobLeaveEvent })
    }

    @Test
    fun `leaving unjoined fires nothing`() {
        val events = RecordingEvents()

        membership(events).leave(player, miner)

        assertTrue(events.fired.isEmpty())
    }

    @Test
    fun `cancelled leave keeps the job`() {
        fake.activeIds = listOf("miner")

        membership(RecordingEvents { it is PlayerJobLeaveEvent }).leave(player, miner)

        assertEquals(listOf("miner"), fake.activeIds)
    }

    @Test
    fun `force leave fires nothing`() {
        val events = RecordingEvents()
        fake.activeIds = listOf("miner")

        membership(events).forceLeave(player, miner)

        assertTrue(fake.activeIds.isEmpty())
        assertTrue(events.fired.isEmpty())
    }

    @Test
    fun `limit comes from the resolver`() {
        assertEquals(3, membership(limit = 3).limit(player, "craft"))
    }

    @Test
    fun `unlock fires and saves level 1`() {
        val events = RecordingEvents()

        assertTrue(membership(events).unlock(player, miner))
        assertEquals(1, fake.levels[miner.keys])
        assertEquals(1, events.fired.count { it is PlayerJobUnlockEvent })
    }

    @Test
    fun `unlocking twice is refused`() {
        val events = RecordingEvents()
        unlock(miner)

        assertFalse(membership(events).unlock(player, miner))
        assertTrue(events.fired.isEmpty())
    }

    @Test
    fun `cancelled unlock stays locked`() {
        assertFalse(membership(RecordingEvents { it is PlayerJobUnlockEvent }).unlock(player, miner))
        assertEquals(null, fake.levels[miner.keys])
    }
}
