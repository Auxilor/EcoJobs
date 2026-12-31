package wiki.ecohub.ecojobs.jobs.service

import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.effect.EffectList

/** The effects a job gives while active, and the chains run on level-up, join and leave. */
class JobEffects(
    val effects: EffectList,
    val conditions: ConditionList,
    val levelUp: Chain?,
    val join: Chain?,
    val leave: Chain?
)
