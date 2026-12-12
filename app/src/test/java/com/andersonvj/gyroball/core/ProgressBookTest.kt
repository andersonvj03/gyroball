package com.andersonvj.gyroball.core

import com.andersonvj.gyroball.core.progress.KeyValueStore
import com.andersonvj.gyroball.core.progress.ProgressBook
import com.andersonvj.gyroball.core.progress.StarRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressBookTest {
    private class MemoryStore : KeyValueStore {
        val map = HashMap<String, Any>()
        override fun getInt(key: String, default: Int) = map[key] as? Int ?: default
        override fun getLong(key: String, default: Long) = map[key] as? Long ?: default
        override fun getFloat(key: String, default: Float) = map[key] as? Float ?: default
        override fun getBoolean(key: String, default: Boolean) = map[key] as? Boolean ?: default
        override fun edit(block: KeyValueStore.Editor.() -> Unit) {
            object : KeyValueStore.Editor {
                override fun putInt(key: String, value: Int) { map[key] = value }
                override fun putLong(key: String, value: Long) { map[key] = value }
                override fun putFloat(key: String, value: Float) { map[key] = value }
                override fun putBoolean(key: String, value: Boolean) { map[key] = value }
                override fun clear() = map.clear()
            }.block()
        }
    }

    @Test
    fun starThresholds() {
        assertEquals(3, StarRules.starsFor(10f, 10f))
        assertEquals(2, StarRules.starsFor(15f, 10f))
        assertEquals(2, StarRules.starsFor(18f, 10f))
        assertEquals(1, StarRules.starsFor(18.5f, 10f))
    }

    @Test
    fun completingUnlocksNextAndKeepsBest() {
        val book = ProgressBook(MemoryStore())
        assertEquals(1, book.load().unlocked)
        val first = book.complete(1, 20_000, 10f)
        assertEquals(1, first.stars)
        assertFalse(first.newRecord) // first clear is not a "record"
        assertEquals(2, book.load().unlocked)

        val better = book.complete(1, 9_000, 10f)
        assertEquals(3, better.stars)
        assertTrue(better.newRecord)

        book.complete(1, 30_000, 10f) // worse run must not overwrite
        val p = book.load()
        assertEquals(3, p.starsOf(1))
        assertEquals(9_000L, p.bestOf(1))
        assertEquals(2, p.unlocked)
    }

    @Test
    fun replayingOldLevelDoesNotLowerUnlock() {
        val book = ProgressBook(MemoryStore())
        for (n in 1..5) book.complete(n, 5_000, 10f)
        book.complete(2, 5_000, 10f)
        assertEquals(6, book.load().unlocked)
    }

    @Test
    fun lastLevelCapsUnlockAndResetClears() {
        val book = ProgressBook(MemoryStore())
        book.complete(100, 5_000, 10f)
        assertEquals(100, book.load().unlocked)
        book.reset()
        assertEquals(1, book.load().unlocked)
        assertEquals(0, book.load().totalStars)
    }

    @Test
    fun rerateUpgradesButNeverLowersStars() {
        val book = ProgressBook(MemoryStore())
        book.complete(1, 20_000, 10f) // 1 star with par 10
        book.complete(2, 5_000, 10f) // 3 stars
        book.rerateStars { 15f } // looser par: 20 s <= 15 * 1.8 -> 2 stars
        assertEquals(2, book.load().starsOf(1))
        book.rerateStars { 1f } // stricter par must not remove stars
        assertEquals(2, book.load().starsOf(1))
        assertEquals(3, book.load().starsOf(2))
    }
}
