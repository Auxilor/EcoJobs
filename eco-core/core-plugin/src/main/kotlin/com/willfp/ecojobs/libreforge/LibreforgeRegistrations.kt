package com.willfp.ecojobs.libreforge

import com.willfp.ecojobs.jobs.integration.JobLevelling
import com.willfp.ecojobs.jobs.service.JobService
import com.willfp.ecojobs.jobs.service.MembershipService
import com.willfp.ecojobs.jobs.service.MoneyService
import com.willfp.ecojobs.jobs.ui.JobText
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.Triggers

/** Every libreforge node EcoJobs adds. */
class LibreforgeRegistrations(
    private val plugin: EcoPlugin,
    private val levelling: JobLevelling,
    private val text: JobText,
    private val jobs: JobService,
    private val membership: MembershipService,
    private val money: MoneyService
) {
    fun register() {
        Conditions.register(ConditionHasActiveJob(membership))
        Effects.register(EffectJobMoneyMultiplier(jobs))
        Effects.register(EffectGiveJobMoney(jobs, money))

        levelling.register(plugin)
        levelling.announceLevelUps(plugin, { it.effects.levelUp }) { lines, player, job, level ->
            text.inject(lines, player, job, forceLevel = level)
        }

        Triggers.register(TriggerJoinJob(jobs, levelling::levelOf))
        Triggers.register(TriggerLeaveJob(jobs, levelling::levelOf))
        Filters.register(FilterJob)
    }
}
