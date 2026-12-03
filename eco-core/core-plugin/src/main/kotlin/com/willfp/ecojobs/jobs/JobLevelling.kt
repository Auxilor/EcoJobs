package com.willfp.ecojobs.jobs

import com.willfp.ecojobs.api.event.PlayerJobExpGainEvent
import com.willfp.ecojobs.api.event.PlayerJobLevelUpEvent
import com.willfp.ecojobs.api.getJobLevel
import com.willfp.ecojobs.api.giveJobExperience
import com.willfp.ecojobs.plugin
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.LevelledKind
import wiki.ecohub.modules.progression.XpMultipliers

/**
 * EcoJobs's jobs as a levelled kind: `has_job_level`, `level_up_job`, `gain_job_xp`,
 * `give_job_xp` and `job_xp_multiplier`.
 */
internal object JobLevelling : LevelledKind<Job>(
    name = "job",
    plural = "jobs",
    levelUpEvent = PlayerJobLevelUpEvent::class.java,
    xpGainEvent = PlayerJobExpGainEvent::class.java
) {
    override fun get(id: String): Job? = Jobs.getByID(id)

    override fun all(): Collection<Job> = Jobs.values()

    override fun levelOf(player: Player, levelled: Job): Int = player.getJobLevel(levelled)

    override fun giveXp(player: Player, levelled: Job, amount: Double) = player.giveJobExperience(levelled, amount)
}

/** This player's job XP multiplier from permissions. */
val Player.jobExperienceMultiplier: Double
    get() = XpMultipliers.multiplierOf(this, plugin)
