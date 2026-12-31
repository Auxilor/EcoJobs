package wiki.ecohub.ecojobs.commands

import wiki.ecohub.ecojobs.jobs.service.JobService
import wiki.ecohub.ecojobs.jobs.service.LeaderboardService
import wiki.ecohub.ecojobs.jobs.service.MembershipService
import wiki.ecohub.ecojobs.jobs.service.ProgressService
import wiki.ecohub.ecojobs.api.menu.JobMenusManager

/** What the commands read and change. */
class CommandServices(
    val jobs: JobService,
    val membership: MembershipService,
    val progress: ProgressService,
    val leaderboards: LeaderboardService,
    val navigation: JobMenusManager
)
