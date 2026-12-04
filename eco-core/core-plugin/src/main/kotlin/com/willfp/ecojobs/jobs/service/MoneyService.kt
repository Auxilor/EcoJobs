package com.willfp.ecojobs.jobs.service

import com.willfp.ecojobs.api.event.PlayerJobMoneyGainEvent
import com.willfp.ecojobs.core.event.EventDispatcher
import com.willfp.ecojobs.jobs.model.isGrantableAmount
import org.bukkit.entity.Player

/** Paying players for jobs they have joined. */
class MoneyService(
    private val membership: MembershipService,
    private val events: EventDispatcher,
    private val deposit: (Player, Double) -> Boolean
) {
    /**
     * Pays [amount] for [job], firing [PlayerJobMoneyGainEvent] so multipliers can change it.
     *
     * @return False when nothing was paid: not in the job, cancelled, not a positive amount after
     * listeners, or refused by the economy.
     */
    fun giveMoney(player: Player, job: Job, amount: Double): Boolean {
        if (!membership.isActive(player, job)) {
            return false
        }

        val event = PlayerJobMoneyGainEvent(player, job, amount)

        return events.dispatch(event) && isGrantableAmount(event.amount) && deposit(player, event.amount)
    }
}
