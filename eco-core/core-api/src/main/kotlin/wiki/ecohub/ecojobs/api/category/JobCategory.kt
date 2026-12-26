package wiki.ecohub.ecojobs.api.category

/** A job category, loaded from a file in the `categories` folder. */
interface JobCategory {
    /** The ID, taken from the file name. */
    val id: String

    /** The display name, formatted. */
    val name: String

    /** How many jobs in this category a player can have active, before permissions. */
    val limit: Int

    /** The command that opens this category's menu; null when it has none. */
    val commandName: String?
}
