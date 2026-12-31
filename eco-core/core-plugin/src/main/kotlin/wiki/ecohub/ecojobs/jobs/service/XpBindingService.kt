package wiki.ecohub.ecojobs.jobs.service

import wiki.ecohub.rules.counter.Accumulator
import wiki.ecohub.rules.counter.Counter

/** Binds each job's XP gain methods, so the triggers they listen for give XP. */
class XpBindingService(private val accumulatorFor: (Job) -> Accumulator) {
    @Volatile
    private var bound = emptyList<Counter>()

    /** Unbinds what was bound before, then binds [jobs]' XP gain methods. */
    fun bind(jobs: List<Job>) {
        unbindAll()

        bound = jobs.flatMap { job ->
            val accumulator = accumulatorFor(job)
            job.progression.xpGainMethods.onEach { it.bind(accumulator) }
        }
    }

    fun unbindAll() {
        bound.forEach(Counter::unbind)
        bound = emptyList()
    }
}
