package wiki.ecohub.ecojobs

import wiki.ecohub.ecojobs.api.job.Job as JobApi
import wiki.ecohub.ecojobs.jobs.service.JobMembershipService
import wiki.ecohub.ecojobs.jobs.service.MembershipService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class JobMembershipServiceTest {
    private val player = mockk<Player>()
    private val miner = job("miner")
    private val builder = job("builder", categoryId = "craft")
    private val removed = mockk<JobApi> { every { id } returns "removed" }
    private val fake = FakeStore()
    private val events = RecordingEvents()
    private val jobs = jobServiceOf(miner, builder)
    private val api = JobMembershipService(jobs, MembershipService(jobs, fake.store, events) { _, _ -> 2 })

    @Test
    fun `join and leave report result`() {
        fake.levels[miner.keys] = 1

        assertTrue(api.canJoin(player, miner))
        assertTrue(api.join(player, miner))
        assertTrue(api.isActive(player, miner))
        assertEquals(listOf(miner), api.getActiveJobs(player))
        assertTrue(api.leave(player, miner))
        assertFalse(api.isActive(player, miner))
    }

    @Test
    fun `categories filter the lists`() {
        fake.levels[builder.keys] = 3
        fake.activeIds = listOf("miner", "builder")

        assertEquals(listOf(builder), api.getActiveJobs(player, "craft"))
        assertEquals(listOf(builder), api.getUnlockedJobs(player, "craft"))
        assertEquals(2, api.getLimit(player, "craft"))
    }

    @Test
    fun `unlock uses the service`() {
        assertTrue(api.unlock(player, miner))
        assertTrue(api.hasJob(player, miner))
    }

    @Test
    fun `unloaded jobs are never held`() {
        assertFalse(api.hasJob(player, removed))
        assertFalse(api.isActive(player, removed))
        assertFalse(api.canJoin(player, removed))
        assertFalse(api.join(player, removed))
        assertTrue(api.leave(player, removed))
        assertFalse(api.unlock(player, removed))
        assertTrue(events.fired.isEmpty())
    }
}
