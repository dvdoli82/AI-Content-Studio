package com.example.alfababy

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import com.example.alfababy.data.ProgressStore
import com.example.alfababy.ui.AlfababyApp
import com.example.alfababy.ui.theme.AlfababyTheme
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    /** null = carregando, true = voz pt-BR pronta, false = sem voz em português. */
    private val voiceReady = mutableStateOf<Boolean?>(null)
    private lateinit var progress: ProgressStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        progress = ProgressStore(applicationContext)
        tts = TextToSpeech(this, this)
        setContent {
            AlfababyTheme {
                AlfababyApp(
                    progress = progress,
                    voiceReady = voiceReady.value,
                    speak = ::speak,
                )
            }
        }
    }

    override fun onInit(status: Int) {
        val engine = tts
        if (status != TextToSpeech.SUCCESS || engine == null) {
            voiceReady.value = false
            return
        }
        val result = engine.setLanguage(Locale.forLanguageTag("pt-BR"))
        val ok = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
        if (ok) {
            engine.setSpeechRate(0.85f) // um pouco mais devagar para crianças
            engine.setPitch(1.1f)
        }
        voiceReady.value = ok
    }

    private fun speak(text: String) {
        if (voiceReady.value == true && progress.soundOn) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "alfababy_voice")
        }
    }

    override fun onPause() {
        tts?.stop()
        super.onPause()
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }
}
