package wiki.ecohub.ecojobs.api.job

/** Every loaded job. */
interface JobsManager {
    /** Every job, sorted by ID. */
    fun getJobs(): List<Job>

    /** The job with [id], or null when there is none. */
    fun getJob(id: String): Job?
}
