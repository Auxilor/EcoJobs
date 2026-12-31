package wiki.ecohub.ecojobs.jobs.model

import kotlin.math.ceil

/** The rectangle of menu slots jobs are listed in, filled row by row. */
data class JobArea(
    val topLeftRow: Int,
    val topLeftColumn: Int,
    val bottomRightRow: Int,
    val bottomRightColumn: Int
) {
    /** Every slot as (row, column), row by row. */
    val slots: List<Pair<Int, Int>> = (topLeftRow..bottomRightRow).flatMap { row ->
        (topLeftColumn..bottomRightColumn).map { column -> row to column }
    }

    /** The pages needed to list [jobCount] jobs. */
    fun pages(jobCount: Int): Int = ceil(jobCount.toDouble() / slots.size).toInt()

    /** The index into the job list shown at slot [index] of [page], from page 1. */
    fun jobIndex(page: Int, index: Int): Int = (page - 1) * slots.size + index
}
