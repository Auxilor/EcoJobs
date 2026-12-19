package wiki.ecohub.ecojobs.jobs.ui

import wiki.ecohub.ecojobs.jobs.service.MembershipService
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.ui.text.formatEco
import java.time.Duration

/** The jobs menu's player info icon: the player's head and their active jobs. */
class PlayerInfoIcon(
    private val membership: MembershipService,
    private val text: JobText
) {
    private val baseItems = EcoCache.builder<String, ItemStack>()
        .expireAfterWrite(Duration.ofSeconds(30))
        .build()

    /** The icon for the jobs in [categoryId], or with no category when null. */
    fun icon(gui: Config, categoryId: String?, player: Player): ItemStack {
        val name = gui.getString("player-info.name")
            .replace(oldValue = "%player%", newValue = player.displayName)
            .formatEco(player, true)
        val active = membership.activeIn(player, categoryId)

        val lore = if (active.isEmpty()) {
            gui.getStrings("player-info.no-jobs")
        } else {
            gui.getStrings("player-info.has-jobs").flatMap { line ->
                if (line == "%jobs%") {
                    active.flatMap { job -> text.inject(gui.getStrings("player-info.job-line"), player, job) }
                } else {
                    listOf(line)
                }
            }
        }.formatEco(player, true)

        val item = gui.getString("player-info.item").replace(oldValue = "%player%", newValue = player.name)

        return ItemStackBuilder(baseItems.get(item) { Items.lookup(it).getItem() }.clone())
            .setDisplayName(name)
            .addLoreLines(lore)
            .build()
    }
}
