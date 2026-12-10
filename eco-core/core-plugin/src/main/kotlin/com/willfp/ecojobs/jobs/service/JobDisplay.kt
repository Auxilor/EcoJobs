package com.willfp.ecojobs.jobs.service

import com.willfp.ecojobs.jobs.integration.JobLore
import org.bukkit.inventory.ItemStack

/** How a job is shown. */
class JobDisplay(
    val title: String?,
    val description: String,
    val icon: ItemStack,
    val lore: JobLore
)
