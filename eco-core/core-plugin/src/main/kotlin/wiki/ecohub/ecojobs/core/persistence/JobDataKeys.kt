package wiki.ecohub.ecojobs.core.persistence

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType

/** Every persistent data key the plugin writes, created in one place. */
class JobDataKeys(private val plugin: EcoPlugin) {
    /** The IDs of the jobs a player has joined. */
    val activeJobs: PersistentDataKey<List<String>> = PersistentDataKey(
        plugin.namespacedKeyFactory.create("active_jobs"),
        PersistentDataKeyType.STRING_LIST,
        emptyList()
    )

    /** The single active job of 1.x.x, moved into [activeJobs] when read. */
    val legacyActiveJob: PersistentDataKey<String> = PersistentDataKey(
        plugin.namespacedKeyFactory.create("active_job"),
        PersistentDataKeyType.STRING,
        ""
    )

    /** The level and XP keys of the job with [id]; locked jobs start at level 0. */
    fun forJob(id: String, unlockedByDefault: Boolean) = JobKeys(
        level = PersistentDataKey(
            plugin.namespacedKeyFactory.create("${id}_level"),
            PersistentDataKeyType.INT,
            if (unlockedByDefault) 1 else 0
        ),
        xp = PersistentDataKey(plugin.namespacedKeyFactory.create("${id}_xp"), PersistentDataKeyType.DOUBLE, 0.0)
    )
}
