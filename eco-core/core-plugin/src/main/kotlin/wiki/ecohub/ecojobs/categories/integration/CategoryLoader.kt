package wiki.ecohub.ecojobs.categories.integration

import wiki.ecohub.ecojobs.categories.service.JobCategory
import wiki.ecohub.ecojobs.core.error.LoadContext
import wiki.ecohub.ecojobs.core.registry.ConfigLoader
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
