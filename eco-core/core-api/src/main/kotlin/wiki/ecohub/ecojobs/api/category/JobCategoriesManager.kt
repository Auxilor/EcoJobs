package wiki.ecohub.ecojobs.api.category

/** Every loaded job category. */
interface JobCategoriesManager {
    /** Every category. */
    fun getCategories(): List<JobCategory>

    /** The category with [id], or null when there is none. */
    fun getCategory(id: String): JobCategory?
}
