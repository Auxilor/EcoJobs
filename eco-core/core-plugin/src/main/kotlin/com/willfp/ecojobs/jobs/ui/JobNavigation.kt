package com.willfp.ecojobs.jobs.ui

import com.willfp.ecojobs.categories.service.JobCategory
import com.willfp.ecojobs.jobs.service.Job
import org.bukkit.entity.Player

/** Moving between the job menus, so each menu can open the others without holding them. */
interface JobNavigation {
    /** The jobs menu for jobs with no category. */
    fun openJobs(player: Player)

    /** The jobs menu for [category]. */
    fun openCategory(player: Player, category: JobCategory)

    /** [job]'s level menu. */
    fun openLevels(player: Player, job: Job)

    /** [job]'s leave confirmation menu. */
    fun openLeave(player: Player, job: Job)
}
