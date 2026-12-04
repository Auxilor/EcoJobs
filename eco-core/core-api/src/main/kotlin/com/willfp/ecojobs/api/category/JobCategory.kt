package com.willfp.ecojobs.api.category

interface JobCategory {
    val id: String

    /** The display name, formatted. */
    val name: String

    /** How many jobs in this category a player can have active, before permissions. */
    val limit: Int

    /** The command that opens this category's menu; null when it has none. */
    val commandName: String?
}
