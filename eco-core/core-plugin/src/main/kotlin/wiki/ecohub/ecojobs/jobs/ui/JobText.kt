package wiki.ecohub.ecojobs.jobs.ui

import wiki.ecohub.ecojobs.core.text.replaceEach
import wiki.ecohub.ecojobs.jobs.integration.JobSettings
import wiki.ecohub.ecojobs.jobs.service.Job
import wiki.ecohub.ecojobs.jobs.service.JobStore
import wiki.ecohub.ecojobs.jobs.service.LeaderboardService
import wiki.ecohub.ecojobs.jobs.service.ProgressService
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.modules.progression.placeholder.ProgressionPlaceholders
import wiki.ecohub.modules.progression.placeholder.formatXpToReach
import wiki.ecohub.ui.text.formatEco

/** Fills a job's placeholders into lore and messages. */
class JobText(
    private val plugin: EcoPlugin,
    private val store: JobStore,
    private val progress: ProgressService,
    private val leaderboards: LeaderboardService,
    private val settings: JobSettings
) {
    /**
     * [lore] with [job]'s placeholders for [player], at [forceLevel] or the player's level. Lines
     * holding a list placeholder (`%effects%`, `%rewards%`, ...) become that list, indented by the
     * line's spaces.
     */
    fun inject(lore: List<String>, player: Player, job: Job, forceLevel: Int? = null): List<String> {
        val currentLevel = store.level(player, job.keys)
        val level = forceLevel ?: currentLevel

        return lore
            .map { line ->
                ProgressionPlaceholders.inject(
                    text = line.replaceEach(
                        "%percentage_progress%" to progress.percentage(player, job).toNiceString(),
                        "%current_xp%" to store.xpOf(player, job.keys).toNiceString(),
                        "%required_xp%" to job.progression.curve.formatXpToReach(currentLevel + 1, plugin),
                        "%description%" to job.description,
                        "%job%" to job.name,
                        "%join_price%" to job.rules.joinPrice.getDisplay(player),
                        "%leave_price%" to job.rules.leavePrice.getDisplay(player),
                        "%rank%" to (leaderboards.getPosition(player, job)?.toString() ?: settings.emptyPosition)
                    ),
                    type = "level",
                    value = level
                )
            }
            .flatMap { expand(it, job, level) }
            .formatEco(player)
    }

    private fun expand(line: String, job: Job, level: Int): List<String> {
        val lore = job.display.lore
        val lines = when {
            line.contains("%effects%") -> lore.effects(level)
            line.contains("%rewards%") -> lore.rewards(level)
            line.contains("%level_up_messages%") -> lore.levelUpMessages(level)
            line.contains("%leave_lore%") -> lore.leave(level)
            line.contains("%join_lore%") -> lore.join(level)
            else -> return listOf(line)
        }
        val indent = " ".repeat(line.count { it == ' ' })

        return lines.map { indent + it }
    }
}
