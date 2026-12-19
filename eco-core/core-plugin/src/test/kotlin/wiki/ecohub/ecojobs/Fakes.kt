package wiki.ecohub.ecojobs

import wiki.ecohub.ecojobs.core.event.EventDispatcher
import wiki.ecohub.ecojobs.core.persistence.JobKeys
import wiki.ecohub.ecojobs.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecojobs.jobs.service.Job
import wiki.ecohub.ecojobs.jobs.service.JobDisplay
import wiki.ecohub.ecojobs.jobs.service.JobEffects
import wiki.ecohub.ecojobs.jobs.service.JobProgression
import wiki.ecohub.ecojobs.jobs.service.JobRules
import wiki.ecohub.ecojobs.jobs.service.JobService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.modules.progression.placeholder.BrokenLevelWarnings
import wiki.ecohub.modules.progression.curve.LevelCurve
import java.util.concurrent.CopyOnWriteArrayList
import java.util.logging.Logger

fun job(
    id: String = "miner",
    categoryId: String? = null,
    unlockedByDefault: Boolean = true,
    requirements: List<Double> = listOf(10.0, 20.0)
): Job = Job(
    id = id,
    name = id.replaceFirstChar { it.uppercase() },
    display = JobDisplay(title = null, description = "Mine things", icon = mockk(), lore = mockk()),
    rules = JobRules(
        isUnlockedByDefault = unlockedByDefault,
        resetsOnQuit = false,
        categoryId = categoryId,
        joinPrice = mockk(),
        leavePrice = mockk()
    ),
    progression = JobProgression(
        curve = LevelCurve.Requirements(requirements, startLevel = 0, freeFirstLevel = true),
        brokenLevelWarnings = BrokenLevelWarnings(Logger.getAnonymousLogger()) { "broken $it" },
        xpGainMethods = emptyList(),
        keys = JobKeys(mockk(), mockk()),
        holderKey = { mockk() }
    ),
    effects = JobEffects(mockk(), mockk(), null, null, null)
)

/** Records every event and cancels those [cancel] picks. */
class RecordingEvents(private val cancel: (Event) -> Boolean = { false }) : EventDispatcher {
    val fired = CopyOnWriteArrayList<Event>()

    override fun dispatch(event: Event): Boolean {
        fired += event

        if (cancel(event) && event is Cancellable) {
            event.isCancelled = true
        }

        return event !is Cancellable || !event.isCancelled
    }
}

/** A registry mock holding [values], found by ID. */
fun <T : KRegistrable> registryOf(vararg values: T): ConfigDrivenRegistry<T> = mockk {
    every { all() } returns values.toList()
    every { find(any()) } answers { values.firstOrNull { value -> value.id == firstArg<String>() } }
    every { ids() } returns values.map { it.id }
}

fun jobServiceOf(vararg jobs: Job): JobService = JobService(registryOf(*jobs))
