package com.willfp.ecojobs.api.event

import com.willfp.ecojobs.api.job.Job

/** An event about one job. */
interface JobEvent {
    val job: Job
}
