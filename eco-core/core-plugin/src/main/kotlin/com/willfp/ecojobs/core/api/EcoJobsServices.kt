package com.willfp.ecojobs.core.api

import com.willfp.ecojobs.api.EcoJobsApi
import com.willfp.ecojobs.api.category.JobCategoriesManager
import com.willfp.ecojobs.api.job.JobsManager
import com.willfp.ecojobs.api.leaderboard.JobLeaderboardsManager
import com.willfp.ecojobs.api.membership.JobMembershipManager
import com.willfp.ecojobs.api.menu.JobMenusManager
import com.willfp.ecojobs.api.progress.JobProgressManager

/** The API, as registered with the services manager. */
class EcoJobsServices(
    override val jobs: JobsManager,
    override val categories: JobCategoriesManager,
    override val membership: JobMembershipManager,
    override val progress: JobProgressManager,
    override val leaderboards: JobLeaderboardsManager,
    override val menus: JobMenusManager
) : EcoJobsApi
