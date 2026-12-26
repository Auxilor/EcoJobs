package wiki.ecohub.ecojobs

import wiki.ecohub.ecojobs.core.persistence.JobKeys
import wiki.ecohub.ecojobs.jobs.service.JobStore
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import java.util.concurrent.ConcurrentHashMap

/** A [JobStore] mock that keeps one player's active jobs, levels and XP in memory. */
class FakeStore {
    var activeIds: List<String> = emptyList()
    val levels = ConcurrentHashMap<JobKeys, Int>()
    val xp = ConcurrentHashMap<JobKeys, Double>()

    val store: JobStore = mockk {
        val idsSlot = slot<List<String>>()
        val keysSlot = slot<JobKeys>()
        val levelSlot = slot<Int>()
        val xpSlot = slot<Double>()

        every { activeIds(any()) } answers { activeIds }
        every { setActiveIds(any(), capture(idsSlot)) } answers { activeIds = idsSlot.captured }
        every { level(any(), capture(keysSlot)) } answers { levels[keysSlot.captured] ?: 0 }
        every { setLevel(any(), capture(keysSlot), capture(levelSlot)) } answers {
            levels[keysSlot.captured] = levelSlot.captured
        }
        every { xpOf(any(), capture(keysSlot)) } answers { xp[keysSlot.captured] ?: 0.0 }
        every { setXp(any(), capture(keysSlot), capture(xpSlot)) } answers { xp[keysSlot.captured] = xpSlot.captured }
    }
}
