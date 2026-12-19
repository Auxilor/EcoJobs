package wiki.ecohub.ecojobs.jobs.integration

import wiki.ecohub.ecojobs.jobs.service.JobStore
import wiki.ecohub.ecojobs.jobs.service.MembershipService
import org.bukkit.World
import org.bukkit.entity.Player
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.SimpleProvidedHolder

/** The effects holders a player gets: the current level of each job they have joined. */
class JobHolders(
    private val membership: MembershipService,
    private val store: JobStore,
    private val disabledIn: (World) -> Boolean
) {
    fun holders(player: Player): List<ProvidedHolder> = if (disabledIn(player.world)) {
        emptyList()
    } else {
        membership.active(player).map { SimpleProvidedHolder(it.getLevel(store.level(player, it.keys))) }
    }
}
