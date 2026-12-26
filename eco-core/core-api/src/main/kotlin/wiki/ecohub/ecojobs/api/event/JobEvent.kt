package wiki.ecohub.ecojobs.api.event

import wiki.ecohub.ecojobs.api.job.Job

/** An event about one job. */
interface JobEvent {
    /** The job. */
    val job: Job
}
