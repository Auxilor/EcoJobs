package wiki.ecohub.ecojobs.core.api

import wiki.ecohub.ecojobs.api.EcoJobsApi
import wiki.ecohub.ecojobs.api.category.JobCategoriesManager
import wiki.ecohub.ecojobs.api.job.JobsManager
import wiki.ecohub.ecojobs.api.leaderboard.JobLeaderboardsManager
import wiki.ecohub.ecojobs.api.membership.JobMembershipManager
import wiki.ecohub.ecojobs.api.menu.JobMenusManager
import wiki.ecohub.ecojobs.api.progress.JobProgressManager

/** The API, as registered with the services manager. */
class EcoJobsServices(
    override val jobs: JobsManager,
    override val categories: JobCategoriesManager,
    override val membership: JobMembershipManager,
    override val progress: JobProgressManager,
    override val leaderboards: JobLeaderboardsManager,
    override val menus: JobMenusManager
) : EcoJobsApi
