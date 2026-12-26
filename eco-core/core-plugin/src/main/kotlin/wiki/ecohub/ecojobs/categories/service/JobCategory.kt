package wiki.ecohub.ecojobs.categories.service

import wiki.ecohub.ecojobs.api.category.JobCategory as JobCategoryApi
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.KRegistrable
import java.util.Objects

/** One loaded job category config. */
class JobCategory(
    override val id: String,
    override val name: String,
    override val limit: Int,
    override val commandName: String?,
    /** Keys that replace the matching keys of config.yml's `gui` section in this category's menu. */
    val guiOverrides: Config?
) : JobCategoryApi, KRegistrable {
    override fun equals(other: Any?): Boolean = other is JobCategory && this.id == other.id

    override fun hashCode(): Int = Objects.hash(this.id)
}
