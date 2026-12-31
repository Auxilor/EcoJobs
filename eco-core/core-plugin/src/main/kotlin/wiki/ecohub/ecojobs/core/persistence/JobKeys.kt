package wiki.ecohub.ecojobs.core.persistence

import wiki.ecohub.data.PersistentDataKey

/** What a player has in one job. */
class JobKeys(
    val level: PersistentDataKey<Int>,
    val xp: PersistentDataKey<Double>
)
