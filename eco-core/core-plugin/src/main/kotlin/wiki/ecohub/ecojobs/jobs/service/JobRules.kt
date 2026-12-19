package wiki.ecohub.ecojobs.jobs.service

import wiki.ecohub.core.price.ConfiguredPrice

/** Who can join a job, what joining and leaving cost, and what leaving does. */
class JobRules(
    val isUnlockedByDefault: Boolean,
    val resetsOnQuit: Boolean,
    val categoryId: String?,
    val joinPrice: ConfiguredPrice,
    val leavePrice: ConfiguredPrice
)
