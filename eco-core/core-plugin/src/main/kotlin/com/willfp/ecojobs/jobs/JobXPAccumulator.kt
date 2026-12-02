package com.willfp.ecojobs.jobs

import com.willfp.ecojobs.api.giveJobExperience
import com.willfp.ecojobs.api.hasJobActive
import com.willfp.ecojobs.plugin
import org.bukkit.GameMode
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.XpMultipliers
import wiki.ecohub.provider.protection.ExternalAFKService
import wiki.ecohub.rules.counter.Accumulator

class JobXPAccumulator(
    private val job: Job
) : Accumulator {
    override fun accept(player: Player, count: Double) {
        if (plugin.isDisabledIn(player.world)) {
            return
        }

        if (!player.hasJobActive(job)) {
            return
        }

        if (plugin.configYml.getBool("jobs.prevent-levelling-while-afk") && ExternalAFKService.isAfk(player)) {
            return
        }

        if (player.gameMode == GameMode.CREATIVE || player.gameMode == GameMode.SPECTATOR) {
            return
        }

        player.giveJobExperience(job, count)
    }
}

/** This player's job XP multiplier from permissions. */
val Player.jobExperienceMultiplier: Double
    get() = XpMultipliers.multiplierOf(this, plugin)
