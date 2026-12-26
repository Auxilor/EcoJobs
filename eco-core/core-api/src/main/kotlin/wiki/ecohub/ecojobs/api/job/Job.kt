package wiki.ecohub.ecojobs.api.job

/** A job, loaded from a file in the `jobs` folder. */
interface Job {
    /** The ID, taken from the file name. */
    val id: String

    /** The display name, formatted. */
    val name: String

    /** The description, formatted. */
    val description: String

    /** The title of this job's menus, or null for the config.yml titles. */
    val title: String?

    /** If players start at level 1 instead of locked at level 0. */
    val isUnlockedByDefault: Boolean

    /** If leaving this job resets its level and XP. */
    val resetsOnQuit: Boolean

    /** The ID of the category this job is in; null when it has none. */
    val categoryId: String?

    /** The highest level. */
    val maxLevel: Int
}
