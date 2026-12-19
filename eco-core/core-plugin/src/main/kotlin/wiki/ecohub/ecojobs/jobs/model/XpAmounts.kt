package wiki.ecohub.ecojobs.jobs.model

/**
 * If [amount] can be granted as job XP or money: finite and above zero.
 *
 * Not `abs()`: that turned a misconfigured negative expression into a silent gain.
 */
fun isGrantableAmount(amount: Double): Boolean = amount.isFinite() && amount > 0.0
