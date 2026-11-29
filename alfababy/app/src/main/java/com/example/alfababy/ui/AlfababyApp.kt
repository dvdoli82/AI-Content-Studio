package com.example.alfababy.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.alfababy.data.ProgressStore
import com.example.alfababy.ui.screens.AlphabetScreen
import com.example.alfababy.ui.screens.CalendarScreen
import com.example.alfababy.ui.screens.GameScreen
import com.example.alfababy.ui.screens.HomeScreen
import com.example.alfababy.ui.screens.LearnScreen
import com.example.alfababy.ui.screens.ParentsScreen
import com.example.alfababy.ui.theme.Kid

enum class Screen { Home, Learn, Alphabet, Game, Calendar, Parents }

@Composable
fun AlfababyApp(progress: ProgressStore, voiceReady: Boolean?, speak: (String) -> Unit) {
    var screen by rememberSaveable { mutableStateOf(Screen.Home) }
    var learnIndex by rememberSaveable { mutableStateOf(0) }

    // O botão "voltar" do Android volta para o início em vez de fechar o app.
    BackHandler(enabled = screen != Screen.Home) { screen = Screen.Home }

    val go: (Screen) -> Unit = { screen = it }
    val home = { screen = Screen.Home }

    Surface(Modifier.fillMaxSize(), color = Kid.Bg) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier.systemBarsPadding(),
            label = "screen",
        ) { s ->
            when (s) {
                Screen.Home -> HomeScreen(progress, voiceReady, speak, go)
                Screen.Learn -> LearnScreen(learnIndex, { learnIndex = it }, progress, speak, home)
                Screen.Alphabet -> AlphabetScreen(progress, speak, home) { i ->
                    learnIndex = i; screen = Screen.Learn
                }
                Screen.Game -> GameScreen(progress, speak, home)
                Screen.Calendar -> CalendarScreen(progress, speak, home) { i ->
                    learnIndex = i; screen = Screen.Learn
                }
                Screen.Parents -> ParentsScreen(progress, voiceReady, home)
            }
        }
    }
}
