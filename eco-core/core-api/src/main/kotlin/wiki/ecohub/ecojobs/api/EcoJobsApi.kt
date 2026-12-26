package wiki.ecohub.ecojobs.api

import wiki.ecohub.ecojobs.api.category.JobCategoriesManager
import wiki.ecohub.ecojobs.api.job.JobsManager
import wiki.ecohub.ecojobs.api.leaderboard.JobLeaderboardsManager
import wiki.ecohub.ecojobs.api.membership.JobMembershipManager
import wiki.ecohub.ecojobs.api.menu.JobMenusManager
import wiki.ecohub.ecojobs.api.progress.JobProgressManager
import org.bukkit.Bukkit

/** The EcoJobs API, registered with Bukkit's services manager while EcoJobs is enabled. */
interface EcoJobsApi {
    /** Every job. */
    val jobs: JobsManager

    /** Every job category. */
    val categories: JobCategoriesManager

    /** Which jobs players have unlocked and joined: `/jobs join`, `/jobs leave` and `/ecojobs unlock`. */
    val membership: JobMembershipManager

    /** Players' levels, XP and pay in jobs: `/ecojobs givexp` and `/ecojobs reset`. */
    val progress: JobProgressManager

    /** Each job's level leaderboard: `/jobs top`. */
    val leaderboards: JobLeaderboardsManager

    /** Opening the job menus: `/jobs` and each category's command. */
    val menus: JobMenusManager

    /** Looks up the registered API. */
    companion object {
        /**
         * Gets the API from Bukkit's services manager.
         *
         * @return The API.
         * @throws IllegalStateException When EcoJobs is not enabled.
         */
        @JvmStatic
        fun get(): EcoJobsApi =
            Bukkit.getServicesManager().load(EcoJobsApi::class.java) ?: error("EcoJobs is not enabled")
    }
}
