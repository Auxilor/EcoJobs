package wiki.ecohub.ecojobs.jobs.service

import wiki.ecohub.ecojobs.api.event.PlayerJobLevelUpEvent
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.level.LevelUpEvent

/** [PlayerJobLevelUpEvent] as the progression module's level-up event, for the job levelled kind. */
class JobLevelUpEvent(
    player: Player,
    override val levelled: Job,
    level: Int
) : PlayerJobLevelUpEvent(player, levelled, level), LevelUpEvent<Job> {
    override val newLevel: Int
        get() = level
}
