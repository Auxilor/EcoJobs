package wiki.ecohub.ecojobs.jobs.integration

import wiki.ecohub.config.Config
import wiki.ecohub.modules.progression.placeholder.LevelPlaceholders
import wiki.ecohub.modules.progression.placeholder.getStringsForLevel
import java.util.concurrent.ConcurrentHashMap

/** A job's per-level lore lists, with its level placeholders filled in. */
class JobLore(private val config: Config) {
    private val levelPlaceholders = LevelPlaceholders(config)
    private val effects = ConcurrentHashMap<Int, List<String>>()
    private val rewards = ConcurrentHashMap<Int, List<String>>()
    private val levelUpMessages = ConcurrentHashMap<Int, List<String>>()

    fun effects(level: Int): List<String> = effects.computeIfAbsent(level) { forLevel("effects-description", it) }

    fun rewards(level: Int): List<String> = rewards.computeIfAbsent(level) { forLevel("rewards-description", it) }

    fun levelUpMessages(level: Int): List<String> =
        levelUpMessages.computeIfAbsent(level) { forLevel("level-up-messages", it) }

    fun join(level: Int): List<String> = config.getStrings("join-lore").map { levelPlaceholders.format(it, level) }

    fun leave(level: Int): List<String> = config.getStrings("leave-lore").map { levelPlaceholders.format(it, level) }

    private fun forLevel(path: String, level: Int): List<String> =
        config.getStringsForLevel(path, level).map { levelPlaceholders.format(it, level) }
}
