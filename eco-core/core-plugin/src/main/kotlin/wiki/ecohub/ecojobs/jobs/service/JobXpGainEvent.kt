package wiki.ecohub.ecojobs.jobs.service

import wiki.ecohub.ecojobs.api.event.PlayerJobExpGainEvent
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.level.XpGainEvent

/** [PlayerJobExpGainEvent] as the progression module's XP gain event, for the job levelled kind. */
class JobXpGainEvent(
    player: Player,
    override val levelled: Job,
    amount: Double,
    isMultiply: Boolean
) : PlayerJobExpGainEvent(player, levelled, amount, isMultiply), XpGainEvent<Job> {
    override var xp: Double
        get() = amount
        set(value) {
            amount = value
        }
}
