package com.example.alfababy.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.temporal.ChronoUnit

/** Textos do calendário em português do Brasil, sem depender do Locale do aparelho. */
object PtCalendar {
    private val weekdays = mapOf(
        DayOfWeek.SUNDAY to "domingo",
        DayOfWeek.MONDAY to "segunda-feira",
        DayOfWeek.TUESDAY to "terça-feira",
        DayOfWeek.WEDNESDAY to "quarta-feira",
        DayOfWeek.THURSDAY to "quinta-feira",
        DayOfWeek.FRIDAY to "sexta-feira",
        DayOfWeek.SATURDAY to "sábado",
    )

    /** Domingo primeiro, como nos calendários brasileiros. */
    val weekOrder: List<DayOfWeek> = listOf(
        DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY,
    )

    private val months = listOf(
        "janeiro", "fevereiro", "março", "abril", "maio", "junho",
        "julho", "agosto", "setembro", "outubro", "novembro", "dezembro",
    )

    private val monthEmoji = listOf("🎉", "🎭", "🍂", "🐰", "🌼", "🌽", "❄️", "🪁", "🌺", "🎃", "⭐", "🎄")

    fun weekday(d: DayOfWeek): String = weekdays.getValue(d)
    fun weekdayShort(d: DayOfWeek): String = weekday(d).take(3).replaceFirstChar { it.uppercase() }
    fun weekdayInitial(d: DayOfWeek): String = weekday(d).take(1).uppercase()
    fun month(m: Month): String = months[m.value - 1]
    fun monthTitle(m: Month): String = month(m).replaceFirstChar { it.uppercase() }
    fun monthEmoji(m: Month): String = monthEmoji[m.value - 1]

    /** "sábado, 29 de novembro de 2026" */
    fun full(date: LocalDate): String =
        "${weekday(date.dayOfWeek)}, ${date.dayOfMonth} de ${month(date.month)} de ${date.year}"

    /** Frase para a criança ouvir ao tocar num dia. */
    fun spokenDay(date: LocalDate, today: LocalDate): String {
        val base = "${weekday(date.dayOfWeek)}, ${date.dayOfMonth} de ${month(date.month)}"
        return when (ChronoUnit.DAYS.between(today, date)) {
            0L -> "Hoje é $base!"
            -1L -> "Ontem foi $base."
            1L -> "Amanhã será $base."
            else -> base.replaceFirstChar { it.uppercase() } + "."
        }
    }

    /** Letra do dia: muda todo dia e percorre o alfabeto inteiro. */
    fun letterOfDay(date: LocalDate): Letter =
        Alphabet.letters[Math.floorMod(date.toEpochDay(), Alphabet.letters.size.toLong()).toInt()]

    /** Datas do mês arrumadas em semanas (domingo primeiro), com null nas casas vazias. */
    fun monthGrid(year: Int, month: Month): List<List<LocalDate?>> {
        val first = LocalDate.of(year, month, 1)
        val offset = first.dayOfWeek.value % 7 // domingo=0
        val cells = MutableList<LocalDate?>(offset) { null }
        for (d in 1..first.lengthOfMonth()) cells += first.withDayOfMonth(d)
        while (cells.size % 7 != 0) cells += null
        return cells.chunked(7)
    }
}
