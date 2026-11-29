package com.example.alfababy.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate

/** O que a criança fez num dia (aparece no calendário). */
data class DayRecord(val stars: Int = 0, val letters: Set<Char> = emptySet()) {
    val active: Boolean get() = stars > 0 || letters.isNotEmpty()
}

/**
 * Progresso salvo no aparelho: estrelinhas, letras aprendidas e o histórico por dia.
 * Os campos são estado do Compose, então a tela se atualiza sozinha.
 */
class ProgressStore(private val prefs: SharedPreferences, private val clock: () -> LocalDate = { LocalDate.now() }) {

    constructor(context: Context) : this(context.getSharedPreferences("alfababy_progress", Context.MODE_PRIVATE))

    var totalStars by mutableIntStateOf(prefs.getInt(KEY_TOTAL, 0))
        private set
    var learned by mutableStateOf(decode(prefs.getString(KEY_LEARNED, "") ?: ""))
        private set
    var days by mutableStateOf(loadDays())
        private set
    var soundOn by mutableStateOf(prefs.getBoolean(KEY_SOUND, true))
        private set

    fun today(): LocalDate = clock()

    fun record(date: LocalDate): DayRecord = days[date] ?: DayRecord()

    fun addStar() {
        val d = today()
        totalStars += 1
        days = days + (d to record(d).copy(stars = record(d).stars + 1))
        save()
    }

    fun markLearned(c: Char) {
        val u = c.uppercaseChar()
        val d = today()
        learned = learned + u
        days = days + (d to record(d).copy(letters = record(d).letters + u))
        save()
    }

    fun toggleSound() {
        soundOn = !soundOn
        prefs.edit().putBoolean(KEY_SOUND, soundOn).apply()
    }

    fun reset() {
        totalStars = 0; learned = emptySet(); days = emptyMap()
        prefs.edit().remove(KEY_TOTAL).remove(KEY_LEARNED).remove(KEY_DAYS).apply()
    }

    /** Dias seguidos com atividade, terminando hoje (ou ontem, se hoje ainda não brincou). */
    fun streak(): Int {
        var d = today()
        if (!record(d).active) d = d.minusDays(1)
        var n = 0
        while (record(d).active) { n++; d = d.minusDays(1) }
        return n
    }

    private fun save() {
        prefs.edit()
            .putInt(KEY_TOTAL, totalStars)
            .putString(KEY_LEARNED, encode(learned))
            .putString(KEY_DAYS, days.entries.joinToString(";") { (date, r) -> "$date|${r.stars}|${encode(r.letters)}" })
            .apply()
    }

    private fun loadDays(): Map<LocalDate, DayRecord> {
        val raw = prefs.getString(KEY_DAYS, "") ?: ""
        if (raw.isBlank()) return emptyMap()
        return raw.split(';').mapNotNull { entry ->
            val p = entry.split('|')
            runCatching { LocalDate.parse(p[0]) to DayRecord(p[1].toInt(), decode(p.getOrElse(2) { "" })) }.getOrNull()
        }.toMap()
    }

    private fun encode(s: Set<Char>) = s.sorted().joinToString("")
    private fun decode(s: String) = s.filter { it.isLetter() }.toSet()

    companion object {
        private const val KEY_TOTAL = "total_stars"
        private const val KEY_LEARNED = "learned"
        private const val KEY_DAYS = "days"
        private const val KEY_SOUND = "sound_on"
    }
}
