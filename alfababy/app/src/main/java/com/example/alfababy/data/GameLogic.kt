package com.example.alfababy.data

import kotlin.random.Random

enum class GameMode(val title: String) {
    FindByName("Onde está a letra?"),
    StartsWith("Com que letra começa?"),
}

enum class Level(val title: String, val options: Int) {
    Easy("Fácil", 3), Medium("Médio", 4), Hard("Difícil", 6),
}

data class Round(val target: Letter, val options: List<Letter>)

object GameLogic {
    /** Nova rodada sem repetir a letra anterior; as opções são únicas e incluem a resposta. */
    fun newRound(level: Level, previous: Letter?, random: Random = Random.Default): Round {
        val pool = Alphabet.letters.filter { it != previous }
        val target = pool.random(random)
        val distractors = Alphabet.letters.filter { it != target }.shuffled(random).take(level.options - 1)
        return Round(target, (distractors + target).shuffled(random))
    }

    fun prompt(mode: GameMode, target: Letter): String = when (mode) {
        GameMode.FindByName -> "Onde está a letra ${target.upper}?"
        GameMode.StartsWith -> "${target.word}. Com que letra começa ${target.word}?"
    }
}
