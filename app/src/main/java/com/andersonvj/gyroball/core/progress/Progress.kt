package com.andersonvj.gyroball.core.progress

import com.andersonvj.gyroball.core.level.LevelSpec

/** Minimal key-value storage so progress rules can be unit tested without Android. */
interface KeyValueStore {
    fun getInt(key: String, default: Int): Int
    fun getLong(key: String, default: Long): Long
    fun getFloat(key: String, default: Float): Float
    fun getBoolean(key: String, default: Boolean): Boolean
    fun edit(block: Editor.() -> Unit)
    interface Editor {
        fun putInt(key: String, value: Int)
        fun putLong(key: String, value: Long)
        fun putFloat(key: String, value: Float)
        fun putBoolean(key: String, value: Boolean)
        fun clear()
    }
}

object StarRules {
    const val TWO_STAR_FACTOR = 1.8f

    fun starsFor(timeSeconds: Float, parSeconds: Float): Int = when {
        timeSeconds <= parSeconds -> 3
        timeSeconds <= parSeconds * TWO_STAR_FACTOR -> 2
        else -> 1
    }
}

/** Immutable snapshot of the player's progress. */
data class ProgressSnapshot(
    val unlocked: Int,
    val stars: IntArray,
    val bestMs: LongArray,
) {
    val totalStars: Int get() = stars.sum()
    fun starsOf(level: Int) = stars[level - 1]
    fun bestOf(level: Int): Long? = bestMs[level - 1].takeIf { it > 0 }
    fun isUnlocked(level: Int) = level <= unlocked
    fun isCompleted(level: Int) = stars[level - 1] > 0

    override fun equals(other: Any?) = other is ProgressSnapshot && unlocked == other.unlocked &&
        stars.contentEquals(other.stars) && bestMs.contentEquals(other.bestMs)

    override fun hashCode() = 31 * (31 * unlocked + stars.contentHashCode()) + bestMs.contentHashCode()
}

data class CompletionResult(
    val stars: Int,
    val timeMs: Long,
    val newRecord: Boolean,
    val previousBestMs: Long?,
)

/** Progress rules: unlocking, stars and best times. Persists through a [KeyValueStore]. */
class ProgressBook(private val store: KeyValueStore) {

    fun load(): ProgressSnapshot = ProgressSnapshot(
        unlocked = store.getInt(KEY_UNLOCKED, 1).coerceIn(1, LevelSpec.LEVEL_COUNT),
        stars = IntArray(LevelSpec.LEVEL_COUNT) { store.getInt(starsKey(it + 1), 0) },
        bestMs = LongArray(LevelSpec.LEVEL_COUNT) { store.getLong(bestKey(it + 1), 0L) },
    )

    fun complete(level: Int, timeMs: Long, parSeconds: Float): CompletionResult {
        val stars = StarRules.starsFor(timeMs / 1000f, parSeconds)
        val prevStars = store.getInt(starsKey(level), 0)
        val prevBest = store.getLong(bestKey(level), 0L).takeIf { it > 0 }
        val newRecord = prevBest == null || timeMs < prevBest
        val unlocked = store.getInt(KEY_UNLOCKED, 1)
        store.edit {
            if (stars > prevStars) putInt(starsKey(level), stars)
            if (newRecord) putLong(bestKey(level), timeMs)
            val next = (level + 1).coerceAtMost(LevelSpec.LEVEL_COUNT)
            if (next > unlocked) putInt(KEY_UNLOCKED, next)
        }
        return CompletionResult(stars, timeMs, newRecord && prevBest != null, prevBest)
    }

    /**
     * Re-rates completed levels from their best time when the star rules change.
     * Stars never go down. [parOf] returns the par seconds of a level.
     */
    fun rerateStars(parOf: (Int) -> Float) {
        val upgrades = (1..LevelSpec.LEVEL_COUNT).mapNotNull { n ->
            val best = store.getLong(bestKey(n), 0L)
            if (best <= 0) return@mapNotNull null
            val stars = StarRules.starsFor(best / 1000f, parOf(n))
            if (stars > store.getInt(starsKey(n), 0)) n to stars else null
        }
        if (upgrades.isNotEmpty()) store.edit { upgrades.forEach { (n, s) -> putInt(starsKey(n), s) } }
    }

    fun reset() = store.edit {
        for (n in 1..LevelSpec.LEVEL_COUNT) {
            putInt(starsKey(n), 0)
            putLong(bestKey(n), 0L)
        }
        putInt(KEY_UNLOCKED, 1)
    }

    companion object {
        private const val KEY_UNLOCKED = "unlocked"
        private fun starsKey(n: Int) = "stars_$n"
        private fun bestKey(n: Int) = "best_$n"
    }
}
