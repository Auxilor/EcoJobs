package wiki.ecohub.ecojobs.categories.service

import wiki.ecohub.ecojobs.api.category.JobCategoriesManager
import wiki.ecohub.ecojobs.core.registry.ConfigDrivenRegistry

/** The loaded job categories. */
class CategoryService(private val registry: ConfigDrivenRegistry<JobCategory>) : JobCategoriesManager {
    override fun getCategories(): List<JobCategory> = registry.all().toList()

    override fun getCategory(id: String): JobCategory? = registry.find(id)

    /** Every category ID, sorted. */
    fun ids(): Collection<String> = registry.ids()
}
