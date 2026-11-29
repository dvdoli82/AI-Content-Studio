package com.example.alfababy.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameLogicTest {
    @Test fun roundsHaveUniqueOptionsIncludingTarget() {
        val rnd = Random(42)
        var prev: Letter? = null
        repeat(500) {
            Level.entries.forEach { level ->
                val r = GameLogic.newRound(level, prev, rnd)
                assertEquals(level.options, r.options.size)
                assertEquals(level.options, r.options.toSet().size)
                assertTrue(r.target in r.options)
                assertNotEquals(prev, r.target)
                prev = r.target
            }
        }
    }

    @Test fun alphabetIsComplete() {
        assertEquals(('A'..'Z').toList(), Alphabet.letters.map { it.char })
        assertEquals("A. A de Abelha!", Alphabet.spoken(Alphabet.letters[0]))
    }
}
