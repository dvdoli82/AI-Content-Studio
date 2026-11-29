package com.example.alfababy.data

data class Letter(val char: Char, val word: String, val emoji: String) {
    val upper: String get() = char.uppercase()
    val lower: String get() = char.lowercase()
    val isVowel: Boolean get() = char in "AEIOU"
}

object Alphabet {
    val letters: List<Letter> = listOf(
        Letter('A', "Abelha", "🐝"),
        Letter('B', "Bola", "⚽"),
        Letter('C', "Casa", "🏠"),
        Letter('D', "Dado", "🎲"),
        Letter('E', "Elefante", "🐘"),
        Letter('F', "Flor", "🌸"),
        Letter('G', "Gato", "🐱"),
        Letter('H', "Hipopótamo", "🦛"),
        Letter('I', "Igreja", "⛪"),
        Letter('J', "Jacaré", "🐊"),
        Letter('K', "Kiwi", "🥝"),
        Letter('L', "Lua", "🌙"),
        Letter('M', "Macaco", "🐒"),
        Letter('N', "Navio", "🚢"),
        Letter('O', "Ovo", "🥚"),
        Letter('P', "Pato", "🦆"),
        Letter('Q', "Queijo", "🧀"),
        Letter('R', "Rato", "🐭"),
        Letter('S', "Sol", "☀️"),
        Letter('T', "Tartaruga", "🐢"),
        Letter('U', "Uva", "🍇"),
        Letter('V', "Vaca", "🐮"),
        Letter('W', "Waffle", "🧇"),
        Letter('X', "Xícara", "☕"),
        Letter('Y', "Yoga", "🧘"),
        Letter('Z', "Zebra", "🦓"),
    )

    fun indexOf(c: Char): Int = letters.indexOfFirst { it.char == c.uppercaseChar() }

    /** Frase falada para uma letra: "A. A de Abelha!" */
    fun spoken(l: Letter): String = "${l.upper}. ${l.upper} de ${l.word}!"
}
