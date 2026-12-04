package com.willfp.ecojobs.api.job

interface JobsManager {
    /** Every job, sorted by ID. */
    fun getJobs(): List<Job>

    fun getJob(id: String): Job?
}
