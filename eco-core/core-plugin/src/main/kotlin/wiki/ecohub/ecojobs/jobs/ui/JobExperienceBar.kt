package wiki.ecohub.ecojobs.jobs.ui

import wiki.ecohub.ecojobs.jobs.service.Job
import wiki.ecohub.ecojobs.jobs.service.JobService
import wiki.ecohub.ecojobs.jobs.service.JobStore
import wiki.ecohub.ecojobs.jobs.service.MembershipService
import wiki.ecohub.ecojobs.jobs.service.ProgressService
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.display.experiencebar.ExperienceBarDisplay
import wiki.ecohub.ui.display.experiencebar.LevelExperienceBar
import wiki.ecohub.ui.display.experiencebar.LevelExperienceSource

/** Job progress and level on the vanilla experience bar, from config.yml's `exp-bar`. */
class JobExperienceBar(
    private val plugin: EcoPlugin,
    private val jobs: JobService,
    private val membership: MembershipService,
    private val store: JobStore,
    private val progress: ProgressService
) : LevelExperienceSource {
    private val bar = LevelExperienceBar(plugin, this)

    override val fixedKey: String
        get() = "job"

    override val isLastRemembered: Boolean
        get() = true

    /** Reads `exp-bar` again. */
    fun reload() {
        bar.reload()
    }

    /** Shows [job] after [player] gained XP in it. */
    fun onGain(player: Player, job: Job) {
        plugin.scheduler.onEntity(player).run { bar.onGain(player, job.id) }
    }

    override fun exists(id: String): Boolean = jobs.getJob(id) != null

    override fun display(player: Player, id: String): ExperienceBarDisplay? {
        val job = jobs.getJob(id)
            ?.takeIf { membership.isActive(player, it) && !plugin.isDisabledIn(player.world) }
            ?: return null

        return ExperienceBarDisplay.create(progress.progress(player, job).toFloat(), store.level(player, job.keys))
    }
}
