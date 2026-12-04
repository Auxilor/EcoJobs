package com.willfp.ecojobs.commands

import com.willfp.ecojobs.jobs.service.JobService
import com.willfp.ecojobs.jobs.service.JobStore
import com.willfp.ecojobs.jobs.service.LeaderboardService
import com.willfp.ecojobs.jobs.service.MembershipService
import com.willfp.ecojobs.jobs.service.ProgressService
import com.willfp.ecojobs.jobs.ui.JobNavigation

/** What the commands read and change. */
class CommandServices(
    val jobs: JobService,
    val membership: MembershipService,
    val progress: ProgressService,
    val store: JobStore,
    val leaderboards: LeaderboardService,
    val navigation: JobNavigation
)
