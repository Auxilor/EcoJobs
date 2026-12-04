package com.willfp.ecojobs

import com.willfp.ecojobs.api.category.JobCategoriesManager
import com.willfp.ecojobs.api.leaderboard.JobLeaderboardsManager
import com.willfp.ecojobs.api.membership.JobMembershipManager
import com.willfp.ecojobs.api.menu.JobMenusManager
import com.willfp.ecojobs.api.progress.JobProgressManager
import com.willfp.ecojobs.categories.service.CategoryService
import com.willfp.ecojobs.categories.service.JobCategory
import com.willfp.ecojobs.core.api.EcoJobsServices
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class EcoJobsServicesTest {
    @Test
    fun `every manager is exposed`() {
        val jobs = jobServiceOf(job("miner"))
        val categories = mockk<JobCategoriesManager>()
        val membership = mockk<JobMembershipManager>()
        val progress = mockk<JobProgressManager>()
        val leaderboards = mockk<JobLeaderboardsManager>()
        val menus = mockk<JobMenusManager>()

        val api = EcoJobsServices(jobs, categories, membership, progress, leaderboards, menus)

        assertSame(jobs, api.jobs)
        assertSame(categories, api.categories)
        assertSame(membership, api.membership)
        assertSame(progress, api.progress)
        assertSame(leaderboards, api.leaderboards)
        assertSame(menus, api.menus)
    }

    @Test
    fun `jobs are found by id`() {
        val miner = job("miner")
        val jobs = jobServiceOf(miner)

        assertEquals(listOf(miner), jobs.getJobs())
        assertSame(miner, jobs.getJob("miner"))
        assertNull(jobs.getJob("farmer"))
    }

    @Test
    fun `categories are found by id`() {
        val crafting = JobCategory(
            id = "crafting",
            name = "Crafting",
            limit = 2,
            commandName = null,
            guiOverrides = null
        )
        val categories = CategoryService(registryOf(crafting))

        assertEquals(listOf(crafting), categories.getCategories())
        assertSame(crafting, categories.getCategory("crafting"))
        assertNull(categories.getCategory("mining"))
    }
}
