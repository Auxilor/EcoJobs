package com.willfp.ecojobs.core.api

import com.willfp.ecojobs.api.EcoJobsApi
import com.willfp.ecojobs.api.job.JobsManager

/** The API, as registered with the services manager. */
class EcoJobsServices(
    override val jobs: JobsManager
) : EcoJobsApi
