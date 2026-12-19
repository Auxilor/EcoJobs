package wiki.ecohub.ecojobs

import wiki.ecohub.ecojobs.api.event.PlayerJobMoneyGainEvent
import wiki.ecohub.ecojobs.core.event.EventDispatcher
import wiki.ecohub.ecojobs.jobs.service.MembershipService
import wiki.ecohub.ecojobs.jobs.service.MoneyService
import io.mockk.mockk
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.concurrent.CopyOnWriteArrayList

class MoneyServiceTest {
    private val player = mockk<Player>()
    private val miner = job("miner")
    private val fake = FakeStore().apply { activeIds = listOf("miner") }
    private val deposits = CopyOnWriteArrayList<Double>()

    private fun money(events: RecordingEvents = RecordingEvents(), accepts: Boolean = true) = MoneyService(
        membership = MembershipService(jobServiceOf(miner), fake.store, events) { _, _ -> 1 },
        events = events
    ) { _, amount ->
        deposits += amount
        accepts
    }

    @Test
    fun `money is fired then deposited`() {
        val events = RecordingEvents()

        assertTrue(money(events).giveMoney(player, miner, 4.0))
        assertEquals(1, events.fired.count { it is PlayerJobMoneyGainEvent })
        assertEquals(listOf(4.0), deposits)
    }

    @Test
    fun `listeners change the amount`() {
        val events = EventDispatcher { event ->
            (event as? PlayerJobMoneyGainEvent)?.let { it.amount *= 3 }
            true
        }

        MoneyService(
            membership = MembershipService(jobServiceOf(miner), fake.store, events) { _, _ -> 1 },
            events = events
        ) { _, amount ->
            deposits += amount
            true
        }.giveMoney(player, miner, 2.0)

        assertEquals(listOf(6.0), deposits)
    }

    @Test
    fun `money needs the job active`() {
        fake.activeIds = emptyList()

        assertFalse(money().giveMoney(player, miner, 4.0))
        assertTrue(deposits.isEmpty())
    }

    @Test
    fun `cancelled money is not paid`() {
        assertFalse(money(RecordingEvents { it is PlayerJobMoneyGainEvent }).giveMoney(player, miner, 4.0))
        assertTrue(deposits.isEmpty())
    }

    @Test
    fun `non-positive money is not paid`() {
        assertFalse(money().giveMoney(player, miner, 0.0))
        assertTrue(deposits.isEmpty())
    }

    @Test
    fun `refused deposit is false`() {
        assertFalse(money(accepts = false).giveMoney(player, miner, 4.0))
    }
}
