package com.willfp.ecojobs.categories.integration

import com.willfp.ecojobs.categories.service.JobCategory
import com.willfp.ecojobs.core.error.LoadContext
import com.willfp.ecojobs.core.registry.ConfigLoader
import wiki.ecohub.config.Config

class CategoryLoader : ConfigLoader<JobCategory> {
    override fun load(id: String, config: Config, context: LoadContext): JobCategory = JobCategory(
        id = id,
        name = config.getFormattedString("name"),
        limit = config.getInt("limit"),
        commandName = config.getStringOrNull("command"),
        guiOverrides = config.getSubsectionOrNull("gui")
    )
}
