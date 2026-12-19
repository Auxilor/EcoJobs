package wiki.ecohub.ecojobs.jobs.service

import wiki.ecohub.ecojobs.api.job.Job as JobApi
import wiki.ecohub.ecojobs.core.persistence.JobKeys
import wiki.ecohub.core.registry.KRegistrable
import java.util.Objects
import java.util.concurrent.ConcurrentHashMap

/** One loaded job config. */
class Job(
    override val id: String,
    override val name: String,
    val display: JobDisplay,
    val rules: JobRules,
    val progression: JobProgression,
    val effects: JobEffects
) : JobApi, KRegistrable {
    private val levels = ConcurrentHashMap<Int, JobLevel>()

    override val description: String
        get() = display.description

    override val title: String?
        get() = display.title

    override val isUnlockedByDefault: Boolean
        get() = rules.isUnlockedByDefault

    override val resetsOnQuit: Boolean
        get() = rules.resetsOnQuit

    override val categoryId: String?
        get() = rules.categoryId

    override val maxLevel: Int
        get() = progression.curve.maxLevel

    val keys: JobKeys
        get() = progression.keys

    /** The effects holder for [level] of this job. */
    fun getLevel(level: Int): JobLevel = levels.computeIfAbsent(level) {
        JobLevel(this, it, effects.effects, effects.conditions, progression.holderKey(it))
    }

    override fun equals(other: Any?): Boolean = other is Job && this.id == other.id

    override fun hashCode(): Int = Objects.hash(this.id)
}
