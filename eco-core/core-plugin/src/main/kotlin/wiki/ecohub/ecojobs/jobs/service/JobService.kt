package wiki.ecohub.ecojobs.jobs.service

import wiki.ecohub.ecojobs.api.job.Job as JobApi
import wiki.ecohub.ecojobs.api.job.JobsManager
import wiki.ecohub.ecojobs.core.registry.ConfigDrivenRegistry

/** The loaded jobs. */
class JobService(private val registry: ConfigDrivenRegistry<Job>) : JobsManager {
    override fun getJobs(): List<Job> = registry.all().toList()

    override fun getJob(id: String): Job? = registry.find(id)

    /** The loaded job behind an API [job]; null once a reload removed it. */
    fun loaded(job: JobApi): Job? = registry.find(job.id)

    /** Every job ID, sorted. */
    fun ids(): Collection<String> = registry.ids()
}
