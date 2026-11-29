package com.example.alfababy.ui.screens

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alfababy.data.Alphabet
import com.example.alfababy.data.ProgressStore
import com.example.alfababy.ui.theme.Kid

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AlphabetScreen(progress: ProgressStore, speak: (String) -> Unit, onHome: () -> Unit, openLetter: (Int) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        TopBar("Todas as letras", progress.totalStars, onHome)
        Text(
            "Toque para ouvir • segure para abrir",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(96.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(Alphabet.letters) { i, l ->
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Kid.card(i)),
                    modifier = Modifier.aspectRatio(1f).combinedClickable(
                        onClick = { speak(Alphabet.spoken(l)) },
                        onLongClick = { openLetter(i) },
                        onLongClickLabel = "Abrir letra",
                    ),
                ) {
                    Box(Modifier.fillMaxSize()) {
                        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(l.upper + l.lower, fontSize = 34.sp, style = MaterialTheme.typography.headlineMedium,
                                color = if (l.isVowel) Kid.Pink else Kid.Ink)
                            Text(l.emoji, fontSize = 24.sp)
                        }
                        if (l.char in progress.learned) Text("✅", Modifier.align(Alignment.TopEnd).padding(6.dp))
                    }
                }
            }
        }
    }
}
