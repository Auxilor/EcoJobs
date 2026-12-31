package wiki.ecohub.ecojobs.jobs.integration

import wiki.ecohub.ecojobs.categories.service.CategoryService
import org.bukkit.entity.Player
import wiki.ecohub.core.platform.highestNumericalPermission

/** Job limits: the configured limit, raised by `ecojobs.limit.<n>` permissions. */
class JobLimits(
    private val settings: JobSettings,
    private val categories: CategoryService
) {
    /** The limit for [categoryId], or for jobs with no category when null or unknown. */
    fun limit(player: Player, categoryId: String?): Int {
        val category = categoryId?.let(categories::getCategory)
            ?: return player.highestNumericalPermission("ecojobs.limit", settings.jobLimit).toInt()

        return player.highestNumericalPermission("ecojobs.limit.${category.id}", category.limit.toDouble()).toInt()
    }
}
