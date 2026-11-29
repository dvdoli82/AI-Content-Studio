package com.example.alfababy.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.Month

class PtCalendarTest {
    private val today = LocalDate.of(2026, 11, 29) // sábado

    @Test fun fullDateInPortuguese() =
        assertEquals("sábado, 29 de novembro de 2026", PtCalendar.full(today))

    @Test fun spokenRelativeDays() {
        assertEquals("Hoje é sábado, 29 de novembro!", PtCalendar.spokenDay(today, today))
        assertEquals("Ontem foi sexta-feira, 28 de novembro.", PtCalendar.spokenDay(today.minusDays(1), today))
        assertEquals("Amanhã será domingo, 30 de novembro.", PtCalendar.spokenDay(today.plusDays(1), today))
        assertEquals("Terça-feira, 1 de dezembro.", PtCalendar.spokenDay(LocalDate.of(2026, 12, 1), today))
    }

    @Test fun monthGridStartsOnSunday() {
        // 1º de novembro de 2026 é domingo; dezembro começa numa terça
        val nov = PtCalendar.monthGrid(2026, Month.NOVEMBER)
        assertEquals(LocalDate.of(2026, 11, 1), nov[0][0])
        val dec = PtCalendar.monthGrid(2026, Month.DECEMBER)
        assertNull(dec[0][0]); assertNull(dec[0][1])
        assertEquals(LocalDate.of(2026, 12, 1), dec[0][2])
        assertEquals(31, dec.flatten().count { it != null })
        dec.forEach { assertEquals(7, it.size) }
    }

    @Test fun letterOfDayChangesDailyAndCycles() {
        assertNotEquals(PtCalendar.letterOfDay(today), PtCalendar.letterOfDay(today.plusDays(1)))
        assertEquals(PtCalendar.letterOfDay(today), PtCalendar.letterOfDay(today.plusDays(26)))
        assertEquals(26, (0L until 26L).map { PtCalendar.letterOfDay(today.plusDays(it)) }.toSet().size)
    }

    @Test fun weekdayLabels() {
        assertEquals(listOf("D", "S", "T", "Q", "Q", "S", "S"), PtCalendar.weekOrder.map(PtCalendar::weekdayInitial))
        assertEquals("Março", PtCalendar.monthTitle(Month.MARCH))
    }
}
