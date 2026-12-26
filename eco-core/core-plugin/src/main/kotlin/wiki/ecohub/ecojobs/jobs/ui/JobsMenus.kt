package wiki.ecohub.ecojobs.jobs.ui

import wiki.ecohub.ecojobs.api.menu.JobMenusManager
import wiki.ecohub.ecojobs.categories.service.JobCategory
import wiki.ecohub.ecojobs.jobs.model.JobArea
import wiki.ecohub.ecojobs.jobs.service.Job
import wiki.ecohub.ecojobs.jobs.service.MembershipService
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.modules.menus.helper.addCustomSlots
import wiki.ecohub.modules.menus.helper.addPageChanger
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.component.closeButton
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.getSlotLocations
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.helper.onClick
import wiki.ecohub.modules.menus.page.PageChanger
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.ui.text.formatEco

/** The jobs menu for jobs with no category, and one for each category. Rebuilt on reload. */
class JobsMenus(
    private val plugin: EcoPlugin,
    private val membership: MembershipService,
    private val icons: JobIcons,
    private val playerInfo: PlayerInfoIcon,
    private val navigation: JobMenusManager
) {
    @Volatile
    private var main: Menu? = null

    @Volatile
    private var byCategory = emptyMap<String, Menu>()

    fun rebuild(categories: List<JobCategory>) {
        main = build(null)
        byCategory = categories.associate { it.id to build(it) }
    }

    fun open(player: Player) {
        main?.open(player)
    }

    fun open(player: Player, category: JobCategory) {
        byCategory[category.id]?.open(player)
    }

    private fun build(category: JobCategory?): Menu {
        val gui = guiWithOverrides(category)
        val area = JobArea(
            topLeftRow = gui.getInt("job-area.top-left.row"),
            topLeftColumn = gui.getInt("job-area.top-left.column"),
            bottomRightRow = gui.getInt("job-area.bottom-right.row"),
            bottomRightColumn = gui.getInt("job-area.bottom-right.column")
        )
        val leaveClick = leaveClick(gui)
        val openClick = if (leaveClick == ClickType.LEFT) ClickType.RIGHT else ClickType.LEFT
        val pageChangeSound = PlayableSound.create(gui.getSubsection("page-change-sound"))
        val categoryId = category?.id

        return menu(gui.getGUIRows()) {
            setTitle(gui.getString("title").formatEco())
            setMask(gui)

            if (gui.getBoolOrNull("player-info.enabled") != false) {
                for (location in gui.getSlotLocations("player-info")) {
                    setSlot(
                        row = location.row,
                        column = location.column,
                        slot = slot(provider = { player, _ -> playerInfo.icon(gui, categoryId, player) })
                    )
                }
            }

            for ((index, position) in area.slots.withIndex()) {
                val (row, column) = position
                val jobAt = { player: Player, menu: Menu ->
                    membership.unlockedIn(player, categoryId).getOrNull(area.jobIndex(menu.getPage(player), index))
                }

                setSlot(row, column, slot({ player, menu ->
                    jobAt(player, menu)?.let { icons.icon(player, it) } ?: ItemStack(Material.AIR)
                }) {
                    onClick(openClick) { player, _, _, menu ->
                        jobAt(player, menu)?.let { openJob(gui, player, it) }
                    }

                    onClick(leaveClick) { player, _, _, menu ->
                        jobAt(player, menu)?.let { openLeave(gui, player, it) }
                    }
                })
            }

            addPageChanger(gui, "prev-page", PageChanger.Direction.BACKWARDS, pageChangeSound)
            addPageChanger(gui, "next-page", PageChanger.Direction.FORWARDS, pageChangeSound)

            maxPages { player -> area.pages(membership.unlockedIn(player, categoryId).size) }

            addComponent(closeButton(gui.getSubsection("close")))

            addCustomSlots(gui, "")
        }
    }

    private fun guiWithOverrides(category: JobCategory?): Config {
        val gui = plugin.configYml.getSubsection("gui").clone()
        val overrides = category?.guiOverrides ?: return gui

        for (key in overrides.getKeys(false)) {
            gui[key] = overrides[key]
        }

        return gui
    }

    private fun leaveClick(gui: Config): ClickType {
        val name = gui.getString("job-icon.leave-click").uppercase().replace(oldValue = "-", newValue = "_")

        return ClickType.entries.firstOrNull { it.name == name } ?: ClickType.RIGHT
    }

    private fun openJob(gui: Config, player: Player, job: Job) {
        when {
            membership.isActive(player, job) -> {
                navigation.openLevels(player, job)
            }
            membership.canJoin(player, job) -> {
                membership.join(player, job)

                if (membership.isActive(player, job)) {
                    player.sendMessage(
                        plugin.langYml.getMessage("joined-job").replace(oldValue = "%job%", newValue = job.name)
                    )
                }
            }
            else -> {
                player.sendMessage(plugin.langYml.getMessage("cannot-join-job"))
                return
            }
        }

        PlayableSound.create(gui.getSubsection("job-icon.click"))?.playTo(player)
    }

    private fun openLeave(gui: Config, player: Player, job: Job) {
        if (membership.isActive(player, job)) {
            navigation.openLeave(player, job)
            PlayableSound.create(gui.getSubsection("job-icon.click"))?.playTo(player)
        }
    }
}
