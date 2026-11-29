package com.example.alfababy.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alfababy.data.PtCalendar
import com.example.alfababy.data.ProgressStore
import com.example.alfababy.ui.Screen
import com.example.alfababy.ui.theme.Kid

@Composable
fun HomeScreen(progress: ProgressStore, voiceReady: Boolean?, speak: (String) -> Unit, go: (Screen) -> Unit) {
    val today = progress.today()
    val letter = PtCalendar.letterOfDay(today)
    val streak = progress.streak()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { StarBadge(progress.totalStars) }
        Text("🌈 Alfababy", style = MaterialTheme.typography.headlineLarge)
        Text("Oi, amiguinho! 🐻", style = MaterialTheme.typography.titleMedium, color = Kid.Soft)
        Spacer(Modifier.height(14.dp))

        // Cartão "Hoje": dia da semana + letra do dia (liga com o calendário)
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(3.dp),
            modifier = Modifier.fillMaxWidth().clickable { speak(PtCalendar.spokenDay(today, today) + " A letra do dia é ${letter.upper}, de ${letter.word}.") },
        ) {
            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Hoje é", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        PtCalendar.weekday(today.dayOfWeek).replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.headlineMedium,
                        color = Kid.Purple,
                    )
                    Text("${today.dayOfMonth} de ${PtCalendar.month(today.month)} ${PtCalendar.monthEmoji(today.month)}", style = MaterialTheme.typography.titleMedium)
                    if (streak > 0) Text("🔥 $streak ${if (streak == 1) "dia" else "dias"} seguidos!", style = MaterialTheme.typography.titleMedium, color = Kid.Orange)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Letra do dia", style = MaterialTheme.typography.bodyMedium)
                    Text(letter.upper, fontSize = 56.sp, style = MaterialTheme.typography.headlineLarge, color = Kid.Pink)
                    Text(letter.emoji, fontSize = 28.sp)
                }
            }
        }

        if (voiceReady == false) {
            Spacer(Modifier.height(10.dp))
            Text(
                "🔇 A voz em português não está instalada neste aparelho. Peça a um adulto para abrir a Área dos pais.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = Kid.Red,
            )
        }

        Spacer(Modifier.height(16.dp))
        BigButton("📚 Vamos aprender!", Kid.Purple) { go(Screen.Learn); speak("Vamos aprender as letras!") }
        BigButton("🎲 Vamos brincar!", Kid.Orange) { go(Screen.Game); speak("Você consegue! Vamos brincar?") }
        BigButton("📅 Calendário", Kid.Green) { go(Screen.Calendar); speak(PtCalendar.spokenDay(today, today)) }
        BigButton("🔤 Ver todas as letras", Kid.Blue) { go(Screen.Alphabet); speak("Toque numa letra!") }
        Spacer(Modifier.height(10.dp))
        Text(
            "🏅 ${progress.learned.size} de 26 letras aprendidas",
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(18.dp))
        Text(
            "👨‍👩‍👧 Área dos pais",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.clickable { go(Screen.Parents) }.padding(8.dp),
        )
        Text("Feito com carinho 💜", style = MaterialTheme.typography.bodyMedium)
    }
}
