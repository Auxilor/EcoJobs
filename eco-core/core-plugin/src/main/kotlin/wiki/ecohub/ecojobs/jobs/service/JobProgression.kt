package wiki.ecohub.ecojobs.jobs.service

import wiki.ecohub.ecojobs.core.persistence.JobKeys
import org.bukkit.NamespacedKey
import wiki.ecohub.modules.progression.placeholder.BrokenLevelWarnings
import wiki.ecohub.modules.progression.curve.LevelCurve
import wiki.ecohub.rules.counter.Counter

/** How a job levels: its XP curve, the counters that give XP, and where progress is saved. */
class JobProgression(
    val curve: LevelCurve,
    val brokenLevelWarnings: BrokenLevelWarnings,
    val xpGainMethods: List<Counter>,
    val keys: JobKeys,
    val holderKey: (Int) -> NamespacedKey
)
