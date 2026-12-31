package wiki.ecohub.ecojobs

import wiki.ecohub.ecojobs.jobs.model.JobArea
import wiki.ecohub.ecojobs.jobs.model.countActiveJobs
import wiki.ecohub.ecojobs.jobs.model.isGrantableAmount
import wiki.ecohub.ecojobs.jobs.model.mergeLegacyActiveJob
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.UUID

class JobModelTest {
    @Test
    fun `only positive amounts grant`() {
        assertTrue(isGrantableAmount(0.5))
        assertFalse(isGrantableAmount(0.0))
        assertFalse(isGrantableAmount(-3.0))
        assertFalse(isGrantableAmount(Double.NaN))
        assertFalse(isGrantableAmount(Double.POSITIVE_INFINITY))
    }

    @Test
    fun `no legacy job merges nothing`() {
        assertNull(mergeLegacyActiveJob(listOf("miner"), ""))
    }

    @Test
    fun `legacy job is folded in once`() {
        assertEquals(listOf("miner", "farmer"), mergeLegacyActiveJob(listOf("miner"), "farmer"))
        assertEquals(listOf("miner"), mergeLegacyActiveJob(listOf("miner"), "miner"))
    }

    @Test
    fun `counts fall back to legacy`() {
        val first = UUID.randomUUID()
        val second = UUID.randomUUID()
        val third = UUID.randomUUID()

        val counts = countActiveJobs(
            players = listOf(first, second, third),
            active = mapOf(first to listOf("miner", "miner", "farmer"), second to emptyList()),
            legacy = mapOf(second to "miner", third to "")
        )

        assertEquals(mapOf("miner" to 2, "farmer" to 1), counts)
    }

    @Test
    fun `area slots run row by row`() {
        val area = JobArea(topLeftRow = 2, topLeftColumn = 2, bottomRightRow = 3, bottomRightColumn = 3)

        assertEquals(listOf(2 to 2, 2 to 3, 3 to 2, 3 to 3), area.slots)
    }

    @Test
    fun `area pages round up`() {
        val area = JobArea(topLeftRow = 1, topLeftColumn = 1, bottomRightRow = 1, bottomRightColumn = 4)

        assertEquals(0, area.pages(0))
        assertEquals(1, area.pages(4))
        assertEquals(2, area.pages(5))
    }

    @Test
    fun `job index counts from page 1`() {
        val area = JobArea(topLeftRow = 1, topLeftColumn = 1, bottomRightRow = 1, bottomRightColumn = 4)

        assertEquals(2, area.jobIndex(page = 1, index = 2))
        assertEquals(6, area.jobIndex(page = 2, index = 2))
    }
}
