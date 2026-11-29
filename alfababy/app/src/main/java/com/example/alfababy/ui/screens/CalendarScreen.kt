package com.example.alfababy.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alfababy.data.Alphabet
import com.example.alfababy.data.PtCalendar
import com.example.alfababy.data.ProgressStore
import com.example.alfababy.ui.theme.Kid
import java.time.LocalDate
import java.time.YearMonth

/**
 * Calendário infantil:
 *  - mostra e fala "Hoje é sábado, 29 de novembro";
 *  - ensina os dias da semana e os meses (toque para ouvir);
 *  - marca com estrelinhas os dias em que a criança brincou e mostra a sequência 🔥;
 *  - cada dia tem uma "letra do dia" que abre a lição daquela letra.
 */
@Composable
fun CalendarScreen(progress: ProgressStore, speak: (String) -> Unit, onHome: () -> Unit, openLetter: (Int) -> Unit) {
    val today = progress.today()
    var shown by remember { mutableStateOf(YearMonth.from(today)) }
    var selected by remember { mutableStateOf(today) }
    val streak = progress.streak()

    Column(Modifier.fillMaxSize()) {
        TopBar("Calendário", progress.totalStars, onHome)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {

            // Hoje
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Kid.Purple),
                modifier = Modifier.fillMaxWidth().clickable { speak(PtCalendar.spokenDay(today, today)) },
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("🔊 Hoje é...", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.titleMedium)
                    Text(PtCalendar.full(today).replaceFirstChar { it.uppercase() }, color = Color.White,
                        style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill(if (streak > 0) "🔥 $streak ${if (streak == 1) "dia" else "dias"} seguidos" else "🔥 Comece hoje!", Kid.Yellow)
                        Pill("⭐ ${progress.record(today).stars} hoje", Color.White)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Navegação de mês
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                RoundNav("◀") { shown = shown.minusMonths(1) }
                Text(
                    "${PtCalendar.monthEmoji(shown.month)} ${PtCalendar.monthTitle(shown.month)} ${shown.year}",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).clickable {
                        speak("${PtCalendar.monthTitle(shown.month)}. É o mês número ${shown.monthValue} do ano.")
                    },
                )
                RoundNav("▶") { shown = shown.plusMonths(1) }
            }
            if (shown != YearMonth.from(today)) {
                Text(
                    "Voltar para hoje",
                    color = Kid.Purple, fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally).clickable { shown = YearMonth.from(today); selected = today }.padding(6.dp),
                )
            }

            // Dias da semana: tocar fala o nome
            Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                PtCalendar.weekOrder.forEach { d ->
                    Text(
                        PtCalendar.weekdayInitial(d),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        color = if (d == today.dayOfWeek) Kid.Pink else Kid.Soft,
                        modifier = Modifier.weight(1f).clickable { speak(PtCalendar.weekday(d)) }.padding(vertical = 6.dp),
                    )
                }
            }

            // Grade do mês
            PtCalendar.monthGrid(shown.year, shown.month).forEach { week ->
                Row(Modifier.fillMaxWidth()) {
                    week.forEach { date ->
                        Box(Modifier.weight(1f).aspectRatio(0.85f).padding(3.dp)) {
                            if (date != null) DayCell(date, today, selected, progress) {
                                selected = date
                                val r = progress.record(date)
                                val extra = when {
                                    date.isAfter(today) -> ""
                                    r.stars > 0 -> " Você ganhou ${r.stars} ${if (r.stars == 1) "estrelinha" else "estrelinhas"}!"
                                    r.letters.isNotEmpty() -> " Você estudou ${r.letters.size} ${if (r.letters.size == 1) "letra" else "letras"}."
                                    else -> ""
                                }
                                speak(PtCalendar.spokenDay(date, today) + extra)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            SelectedDayCard(selected, today, progress, speak, openLetter)
            Spacer(Modifier.height(10.dp))
            Text(
                "⭐ = estrelinhas no jogo   📖 = letras estudadas",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 16.dp),
            )
        }
    }
}

@Composable
private fun RoundNav(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Kid.Ink),
    ) { Text(label, fontSize = 20.sp) }
}

@Composable
private fun DayCell(date: LocalDate, today: LocalDate, selected: LocalDate, progress: ProgressStore, onClick: () -> Unit) {
    val r = progress.record(date)
    val isToday = date == today
    val future = date.isAfter(today)
    val bg = when {
        isToday -> Kid.Pink
        r.stars > 0 -> Kid.Yellow
        r.letters.isNotEmpty() -> Kid.cards[2]
        else -> Color.White
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (future) Color.White.copy(alpha = 0.5f) else bg,
        border = if (date == selected) BorderStroke(3.dp, Kid.Purple) else null,
        modifier = Modifier.fillMaxSize()
            .clickable(onClick = onClick)
            .semantics { contentDescription = "${date.dayOfMonth} de ${PtCalendar.month(date.month)}" },
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(
                "${date.dayOfMonth}",
                fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Bold,
                fontSize = 17.sp,
                color = when { isToday -> Color.White; future -> Kid.Soft.copy(alpha = 0.6f); else -> Kid.Ink },
            )
            when {
                r.stars > 0 -> Text(if (r.stars >= 10) "🏆" else "⭐", fontSize = 13.sp)
                r.letters.isNotEmpty() -> Text("📖", fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun SelectedDayCard(date: LocalDate, today: LocalDate, progress: ProgressStore, speak: (String) -> Unit, openLetter: (Int) -> Unit) {
    val r = progress.record(date)
    val letter = PtCalendar.letterOfDay(date)
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(PtCalendar.full(date).replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleMedium)
                when {
                    date.isAfter(today) -> Text("Esse dia ainda vai chegar! ⏳", style = MaterialTheme.typography.bodyMedium)
                    !r.active -> Text(if (date == today) "Vamos brincar hoje? 😊" else "Nenhuma atividade nesse dia.", style = MaterialTheme.typography.bodyMedium)
                    else -> {
                        Text("⭐ ${r.stars} estrelinhas   📖 ${r.letters.size} letras", style = MaterialTheme.typography.bodyLarge)
                        if (r.letters.isNotEmpty()) Text(r.letters.sorted().joinToString(" "), style = MaterialTheme.typography.titleMedium, color = Kid.Purple)
                    }
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable {
                    speak("A letra desse dia é ${letter.upper}, de ${letter.word}!")
                    openLetter(Alphabet.indexOf(letter.char))
                }.padding(start = 8.dp),
            ) {
                Text("Letra do dia", style = MaterialTheme.typography.bodyMedium)
                Text(letter.upper, fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, color = Kid.Pink)
                Text("${letter.emoji} abrir", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
