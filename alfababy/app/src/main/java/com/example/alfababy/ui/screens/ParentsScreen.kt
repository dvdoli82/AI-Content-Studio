package com.example.alfababy.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.alfababy.data.ProgressStore
import com.example.alfababy.ui.theme.Kid

@Composable
fun ParentsScreen(progress: ProgressStore, voiceReady: Boolean?, onHome: () -> Unit) {
    val context = LocalContext.current
    var confirmReset by remember { mutableStateOf(false) }
    val active = progress.days.values.count { it.active }
    val last30 = (0L until 30L).count { progress.record(progress.today().minusDays(it)).active }

    Column(Modifier.fillMaxSize()) {
        TopBar("Área dos pais", progress.totalStars, onHome)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
            Text("Resumo", style = MaterialTheme.typography.titleLarge)
            Text("• Letras aprendidas: ${progress.learned.size} de 26", style = MaterialTheme.typography.bodyLarge)
            Text("• Estrelinhas no jogo: ${progress.totalStars}", style = MaterialTheme.typography.bodyLarge)
            Text("• Dias com atividade: $active (últimos 30 dias: $last30)", style = MaterialTheme.typography.bodyLarge)
            Text("• Sequência atual: ${progress.streak()} dia(s)", style = MaterialTheme.typography.bodyLarge)
            val missing = ('A'..'Z').filter { it !in progress.learned }
            if (missing.isNotEmpty()) Text("• Ainda faltam: ${missing.joinToString(" ")}", style = MaterialTheme.typography.bodyLarge)

            Spacer(Modifier.height(20.dp))
            Text("Som", style = MaterialTheme.typography.titleLarge)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Voz ligada", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Switch(checked = progress.soundOn, onCheckedChange = { progress.toggleSound() })
            }
            Text(
                when (voiceReady) {
                    true -> "✅ Voz em português (Brasil) pronta."
                    false -> "⚠️ A voz em português não está disponível. Instale os dados de voz pt-BR no motor de voz do aparelho."
                    null -> "Carregando a voz…"
                },
                style = MaterialTheme.typography.bodyMedium,
            )
            if (voiceReady == false) {
                BigButton("Instalar voz em português", Kid.Blue) {
                    try {
                        context.startActivity(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (_: ActivityNotFoundException) { }
                }
            }

            Spacer(Modifier.height(20.dp))
            BigButton("🗑️ Apagar progresso", Kid.Red) { confirmReset = true }
            Text("Tudo fica salvo só neste aparelho. Nenhum dado é enviado para a internet.", style = MaterialTheme.typography.bodyMedium)
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Apagar progresso?") },
            text = { Text("As estrelinhas, as letras aprendidas e o histórico do calendário serão apagados.") },
            confirmButton = { TextButton(onClick = { progress.reset(); confirmReset = false }) { Text("Apagar") } },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancelar") } },
        )
    }
}
