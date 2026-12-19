package wiki.ecohub.ecojobs.jobs.ui

import wiki.ecohub.ecojobs.api.menu.JobMenusManager
import wiki.ecohub.ecojobs.jobs.service.Job
import wiki.ecohub.ecojobs.jobs.service.MembershipService
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.getSlotLocations
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.helper.onLeftClick
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.ui.text.formatEco

/** Each job's leave confirmation menu. Rebuilt on reload. */
class JobLeaveMenus(
    private val plugin: EcoPlugin,
    private val membership: MembershipService,
    private val text: JobText,
    private val navigation: JobMenusManager
) {
    @Volatile
    private var menus = emptyMap<String, Menu>()

    fun rebuild(jobs: List<Job>) {
        menus = jobs.associate { it.id to build(it) }
    }

    fun open(player: Player, job: Job) {
        menus[job.id]?.open(player)
    }

    private fun build(job: Job): Menu = menu(plugin.configYml.getGUIRows("leave-gui")) {
        setTitle(
            (job.title ?: plugin.configYml.getString("leave-gui.title"))
                .replace(oldValue = "%job%", newValue = job.name)
                .formatEco()
        )

        setMask(plugin.configYml, "leave-gui")

        for (location in plugin.configYml.getSlotLocations("leave-gui.cancel")) {
            setSlot(
                row = location.row,
                column = location.column,
                slot = slot({ player, _ -> button("leave-gui.cancel", player, job) }) {
                    onLeftClick { player, _, _, _ ->
                        navigation.openJobs(player)
                    }
                }
            )
        }

        for (location in plugin.configYml.getSlotLocations("leave-gui.confirm")) {
            setSlot(
                row = location.row,
                column = location.column,
                slot = slot({ player, _ -> button("leave-gui.confirm", player, job) }) {
                    onLeftClick { player, _, _, _ ->
                        confirm(player, job)
                    }
                }
            )
        }
    }

    private fun button(path: String, player: Player, job: Job): ItemStack =
        ItemStackBuilder(Items.lookup(plugin.configYml.getString("$path.item")))
            .setDisplayName(plugin.configYml.getString("$path.name").replace(oldValue = "%job%", newValue = job.name))
            .addLoreLines(text.inject(plugin.configYml.getStrings("$path.lore"), player, job))
            .build()

    private fun confirm(player: Player, job: Job) {
        membership.leave(player, job)

        val key = if (membership.isActive(player, job)) "cant-leave-job" else "left-job"
        player.sendMessage(plugin.langYml.getMessage(key).replace(oldValue = "%job%", newValue = job.name))

        navigation.openJobs(player)
    }
}
