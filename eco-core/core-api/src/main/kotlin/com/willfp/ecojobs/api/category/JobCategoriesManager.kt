package com.willfp.ecojobs.api.category

interface JobCategoriesManager {
    fun getCategories(): List<JobCategory>

    fun getCategory(id: String): JobCategory?
}
