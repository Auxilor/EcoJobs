package wiki.ecohub.ecojobs.jobs.ui

import wiki.ecohub.ecojobs.core.text.replaceEach
import wiki.ecohub.ecojobs.jobs.service.Job
import wiki.ecohub.ecojobs.jobs.service.JobStore
import wiki.ecohub.ecojobs.jobs.service.MembershipService
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.math.NumberUtils

/** A job's icon in the jobs menu, with its state for the viewing player. */
class JobIcons(
    private val plugin: EcoPlugin,
    private val store: JobStore,
    private val membership: MembershipService,
    private val text: JobText
) {
    fun icon(player: Player, job: Job): ItemStack {
        val level = store.level(player, job.keys)

        return ItemStackBuilder(job.display.icon.clone()).setDisplayName(
            plugin.configYml.getFormattedString("gui.job-icon.name").replaceEach(
                "%level%" to level.toString(),
                "%level_numeral%" to NumberUtils.toNumeral(level),
                "%job%" to job.name
            )
        ).addLoreLines {
            text.inject(plugin.configYml.getStrings("gui.job-icon.lore"), player, job) + stateLore(player, job)
        }.build()
    }

    private fun stateLore(player: Player, job: Job): List<String> = when {
        membership.isActive(player, job) -> plugin.configYml.getStrings("gui.job-icon.active-lore")
        membership.canJoin(player, job) -> plugin.configYml.getStrings("gui.job-icon.join-lore")
        membership.activeIn(player, job.categoryId).size == membership.limit(player, job.categoryId) ->
            plugin.configYml.getStrings("gui.job-icon.too-many-jobs-lore")
        else -> emptyList()
    }
}
