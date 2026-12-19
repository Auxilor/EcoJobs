package wiki.ecohub.ecojobs.jobs.model

import java.util.UUID

/**
 * The active job IDs with the 1.x.x single active job folded in, or null when there is no legacy
 * job to fold in.
 */
fun mergeLegacyActiveJob(active: List<String>, legacy: String): List<String>? =
    if (legacy.isBlank()) null else (active + legacy).distinct()

/**
 * How many of [players] have each job active, by job ID. A player with no active job list falls
 * back to their unmigrated legacy job.
 */
fun countActiveJobs(
    players: Collection<UUID>,
    active: Map<UUID, List<String>>,
    legacy: Map<UUID, String>
): Map<String, Int> {
    val counts = HashMap<String, Int>()

    for (player in players) {
        val ids = active[player]?.takeIf { it.isNotEmpty() }
            ?: legacy[player]?.takeIf { it.isNotBlank() }?.let { listOf(it) }
            ?: continue

        for (id in ids.distinct()) {
            counts.merge(id, 1, Int::plus)
        }
    }

    return counts
}
