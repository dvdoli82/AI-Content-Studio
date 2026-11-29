package com.example.alfababy.data

import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ProgressStoreTest {
    private val prefs = FakePrefs()
    private var now = LocalDate.of(2026, 11, 29)
    private fun store() = ProgressStore(prefs) { now }

    @Test fun persistsAndReloads() {
        val s = store()
        s.addStar(); s.addStar(); s.markLearned('b')
        val reloaded = store()
        assertEquals(2, reloaded.totalStars)
        assertEquals(setOf('B'), reloaded.learned)
        assertEquals(DayRecord(2, setOf('B')), reloaded.record(now))
    }

    @Test fun streakCountsConsecutiveDays() {
        val s = store()
        now = LocalDate.of(2026, 11, 26); s.addStar()
        now = LocalDate.of(2026, 11, 27); s.markLearned('A')
        now = LocalDate.of(2026, 11, 28); s.addStar()
        now = LocalDate.of(2026, 11, 29)
        assertEquals(3, s.streak()) // hoje ainda não brincou: conta até ontem
        s.addStar()
        assertEquals(4, s.streak())
        now = LocalDate.of(2026, 12, 2)
        assertEquals(0, s.streak())
    }

    @Test fun resetClearsEverything() {
        val s = store(); s.addStar(); s.markLearned('Z'); s.reset()
        val r = store()
        assertEquals(0, r.totalStars); assertTrue(r.learned.isEmpty()); assertTrue(r.days.isEmpty())
    }
}

/** SharedPreferences em memória para testes JVM. */
private class FakePrefs : SharedPreferences {
    val map = mutableMapOf<String, Any?>()
    override fun getAll(): Map<String, *> = map
    override fun getString(k: String, d: String?) = map[k] as String? ?: d
    override fun getStringSet(k: String, d: Set<String>?) = @Suppress("UNCHECKED_CAST") (map[k] as Set<String>? ?: d)
    override fun getInt(k: String, d: Int) = map[k] as Int? ?: d
    override fun getLong(k: String, d: Long) = map[k] as Long? ?: d
    override fun getFloat(k: String, d: Float) = map[k] as Float? ?: d
    override fun getBoolean(k: String, d: Boolean) = map[k] as Boolean? ?: d
    override fun contains(k: String) = k in map
    override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
        val ops = mutableListOf<() -> Unit>()
        override fun putString(k: String, v: String?) = apply { ops += { map[k] = v } }
        override fun putStringSet(k: String, v: Set<String>?) = apply { ops += { map[k] = v } }
        override fun putInt(k: String, v: Int) = apply { ops += { map[k] = v } }
        override fun putLong(k: String, v: Long) = apply { ops += { map[k] = v } }
        override fun putFloat(k: String, v: Float) = apply { ops += { map[k] = v } }
        override fun putBoolean(k: String, v: Boolean) = apply { ops += { map[k] = v } }
        override fun remove(k: String) = apply { ops += { map.remove(k) } }
        override fun clear() = apply { ops += { map.clear() } }
        override fun commit(): Boolean { ops.forEach { it() }; return true }
        override fun apply() { commit() }
    }
}
