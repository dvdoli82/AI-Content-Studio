package com.example.alfababy.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alfababy.data.GameLogic
import com.example.alfababy.data.GameMode
import com.example.alfababy.data.Letter
import com.example.alfababy.data.Level
import com.example.alfababy.data.ProgressStore
import com.example.alfababy.ui.theme.Kid
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val praises = listOf(
    "Muito bem! Você conseguiu!", "Parabéns!", "Isso mesmo!", "Que demais!", "Você é incrível!",
)

@Composable
fun GameScreen(progress: ProgressStore, speak: (String) -> Unit, onHome: () -> Unit) {
    var mode by rememberSaveable { mutableStateOf(GameMode.FindByName) }
    var level by rememberSaveable { mutableStateOf(Level.Easy) }
    var round by remember { mutableStateOf(GameLogic.newRound(level, null)) }
    var solved by remember { mutableStateOf(false) }
    var wrong by remember { mutableStateOf<Letter?>(null) }
    var combo by remember { mutableIntStateOf(0) }
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val celebrate = remember { Animatable(1f) }
    val shake = remember { Animatable(0f) }

    fun nextRound() {
        round = GameLogic.newRound(level, round.target)
        solved = false; wrong = null
    }

    LaunchedEffect(round, mode) { speak(GameLogic.prompt(mode, round.target)) }

    Column(Modifier.fillMaxSize()) {
        TopBar("Brincar", progress.totalStars, onHome)
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GameMode.entries.forEach { m ->
                    FilterChip(selected = mode == m, onClick = { mode = m; nextRound() }, label = { Text(m.title) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Level.entries.forEach { l ->
                    FilterChip(selected = level == l, onClick = { level = l; nextRound() }, label = { Text(l.title) })
                }
            }

            // Pergunta
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    .clickable { speak(GameLogic.prompt(mode, round.target)) },
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    when (mode) {
                        GameMode.FindByName -> {
                            Text("Encontre a letra:", style = MaterialTheme.typography.bodyMedium)
                            Text(round.target.upper, fontSize = 64.sp, style = MaterialTheme.typography.headlineLarge, color = Kid.Purple)
                        }
                        GameMode.StartsWith -> {
                            Text(round.target.emoji, fontSize = 64.sp)
                            Text(round.target.word, style = MaterialTheme.typography.headlineMedium)
                        }
                    }
                    Text("🔊 toque para ouvir de novo", style = MaterialTheme.typography.bodyMedium)
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(if (level.options <= 4) 2 else 3),
                contentPadding = PaddingValues(4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                itemsIndexed(round.options, key = { _, l -> l.char }) { i, l ->
                    val isAnswer = l == round.target
                    val bg = when {
                        solved && isAnswer -> Kid.Green
                        wrong == l -> Kid.Red.copy(alpha = 0.35f)
                        else -> Kid.card(i)
                    }
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = bg),
                        modifier = Modifier.aspectRatio(1f)
                            .scale(if (solved && isAnswer) celebrate.value else 1f)
                            .graphicsLayer { translationX = if (wrong == l) shake.value else 0f }
                            .clickable(enabled = !solved) {
                                if (isAnswer) {
                                    solved = true; combo++
                                    progress.addStar()
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    speak(praises.random() + if (mode == GameMode.StartsWith) " ${l.word} começa com ${l.upper}." else "")
                                    val solvedRound = round
                                    scope.launch {
                                        celebrate.snapTo(0.8f)
                                        celebrate.animateTo(1.1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                                        celebrate.animateTo(1f)
                                        delay(1400)
                                        if (round == solvedRound) nextRound() // não pula se já tocou em "Próxima"
                                    }
                                } else {
                                    wrong = l; combo = 0
                                    speak("Essa é a letra ${l.upper}. Vamos tentar de novo!")
                                    scope.launch {
                                        repeat(3) { shake.animateTo(18f, tween(50)); shake.animateTo(-18f, tween(50)) }
                                        shake.animateTo(0f, tween(50))
                                    }
                                }
                            },
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(l.upper, fontSize = if (level == Level.Hard) 52.sp else 68.sp, style = MaterialTheme.typography.headlineLarge,
                                color = if (solved && isAnswer) androidx.compose.ui.graphics.Color.White else Kid.Ink)
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Text(
                when {
                    solved -> "🎉 Muito bem! +1 ⭐" + if (combo >= 3) "  🔥 $combo seguidas!" else ""
                    wrong != null -> "Vamos tentar de novo! 💛"
                    else -> "Você consegue! 💪"
                },
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            BigButton("➡️ Próxima rodada", Kid.Orange, Modifier.padding(bottom = 10.dp)) { nextRound() }
        }
    }
}
