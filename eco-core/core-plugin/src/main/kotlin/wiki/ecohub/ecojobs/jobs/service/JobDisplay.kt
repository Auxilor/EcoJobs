package wiki.ecohub.ecojobs.jobs.service

import wiki.ecohub.ecojobs.jobs.integration.JobLore
import org.bukkit.inventory.ItemStack

/** How a job is shown. */
class JobDisplay(
    val title: String?,
    val description: String,
    val icon: ItemStack,
    val lore: JobLore
)
