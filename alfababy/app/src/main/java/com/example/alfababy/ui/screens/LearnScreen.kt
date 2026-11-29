package com.example.alfababy.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alfababy.data.Alphabet
import com.example.alfababy.data.ProgressStore
import com.example.alfababy.ui.theme.Kid

@Composable
fun LearnScreen(index: Int, setIndex: (Int) -> Unit, progress: ProgressStore, speak: (String) -> Unit, onHome: () -> Unit) {
    val n = Alphabet.letters.size
    val letter = Alphabet.letters[index]
    val prev = { setIndex((index - 1 + n) % n) }
    val next = { setIndex((index + 1) % n) }

    // Ao mostrar uma letra, ela é falada e conta como "aprendida" hoje.
    LaunchedEffect(index) {
        speak(Alphabet.spoken(letter))
        progress.markLearned(letter.char)
    }

    Column(Modifier.fillMaxSize()) {
        TopBar("Aprender", progress.totalStars, onHome)
        Column(
            Modifier.fillMaxSize().padding(horizontal = 20.dp)
                .pointerInput(index) {
                    var dx = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { dx = 0f },
                        onDragEnd = { if (dx < -80) next() else if (dx > 80) prev() },
                    ) { _, amount -> dx += amount }
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LinearProgressIndicator(
                progress = { (index + 1) / n.toFloat() },
                modifier = Modifier.fillMaxWidth().height(10.dp),
                color = Kid.Pink,
                trackColor = Kid.cards[0],
            )
            Text("${index + 1} de $n", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(6.dp))

            AnimatedContent(
                targetState = index,
                transitionSpec = {
                    val dir = if (targetState > initialState) 1 else -1
                    slideInHorizontally { it * dir } togetherWith slideOutHorizontally { -it * dir }
                },
                modifier = Modifier.weight(1f),
                label = "letter",
            ) { i ->
                val l = Alphabet.letters[i]
                Card(
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = Kid.card(i)),
                    modifier = Modifier.fillMaxSize().padding(vertical = 8.dp)
                        .semantics { contentDescription = "${l.upper} de ${l.word}" },
                ) {
                    Column(
                        Modifier.fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(l.upper, fontSize = 120.sp, style = MaterialTheme.typography.headlineLarge,
                                color = if (l.isVowel) Kid.Pink else Kid.Purple)
                            Text(l.lower, fontSize = 72.sp, style = MaterialTheme.typography.headlineLarge, color = Kid.Soft,
                                modifier = Modifier.padding(start = 10.dp, bottom = 14.dp))
                        }
                        Text(l.emoji, fontSize = 80.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            l.word,
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        if (l.isVowel) Pill("Vogal 🎵", Kid.Yellow, Modifier.padding(top = 8.dp))
                        if (l.char in progress.learned) Text("✅ Já aprendi!", style = MaterialTheme.typography.titleMedium, color = Kid.Green, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }

            BigButton("🔊 Ouvir a letra", Kid.Green) { speak(Alphabet.spoken(letter)) }
            BigButton("🗣️ Ouvir a palavra", Kid.Blue) { speak(letter.word) }
            Row(horizontalArrangement = Gap, modifier = Modifier.padding(bottom = 12.dp)) {
                BigButton("← Anterior", Kid.Soft, Modifier.weight(1f), onClick = prev)
                BigButton("Próxima →", Kid.Purple, Modifier.weight(1f), onClick = next)
            }
        }
    }
}

