package com.willfp.ecojobs.api

import com.willfp.ecojobs.api.job.JobsManager
import org.bukkit.Bukkit

interface EcoJobsApi {
    /** Every job. */
    val jobs: JobsManager

    companion object {
        @JvmStatic
        fun get(): EcoJobsApi =
            Bukkit.getServicesManager().load(EcoJobsApi::class.java) ?: error("EcoJobs is not enabled")
    }
}
