package wiki.ecohub.ecojobs.jobs.integration

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.text.formatEco

/** The config.yml and lang.yml values the jobs slice reads. */
class JobSettings(private val plugin: EcoPlugin) {
    /** `jobs.limit`: how many jobs with no category a player can have active. */
    val jobLimit: Double
        get() = plugin.configYml.getDouble("jobs.limit")

    /** `jobs.reset-on-quit-relocks`. */
    val resetOnQuitRelocks: Boolean
        get() = plugin.configYml.getBool("jobs.reset-on-quit-relocks")

    /** `leaderboard.enabled`. */
    val leaderboardsEnabled: Boolean
        get() = plugin.configYml.getBool("leaderboard.enabled")

    /** The text shown for an empty or unranked leaderboard place. */
    val emptyPosition: String
        get() = plugin.langYml.getString("top.empty-position").formatEco()
}
