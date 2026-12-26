package wiki.ecohub.ecojobs.api.menu

import wiki.ecohub.ecojobs.api.category.JobCategory
import wiki.ecohub.ecojobs.api.job.Job
import org.bukkit.entity.Player

/** Opens the job menus for players. */
interface JobMenusManager {
    /** The jobs menu for jobs with no category, as `/jobs` opens. */
    fun openJobs(player: Player)

    /** The jobs menu for [category], as its command opens. */
    fun openCategory(player: Player, category: JobCategory)

    /** [job]'s level menu. */
    fun openLevels(player: Player, job: Job)

    /** [job]'s leave confirmation menu. */
    fun openLeave(player: Player, job: Job)
}
