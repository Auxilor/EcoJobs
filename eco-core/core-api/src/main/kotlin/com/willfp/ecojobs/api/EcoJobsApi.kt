package com.willfp.ecojobs.api

import com.willfp.ecojobs.api.category.JobCategoriesManager
import com.willfp.ecojobs.api.job.JobsManager
import com.willfp.ecojobs.api.leaderboard.JobLeaderboardsManager
import com.willfp.ecojobs.api.membership.JobMembershipManager
import com.willfp.ecojobs.api.menu.JobMenusManager
import com.willfp.ecojobs.api.progress.JobProgressManager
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
