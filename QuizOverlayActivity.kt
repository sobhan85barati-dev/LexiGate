package com.sobhan.lexigate

import android.app.Activity
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.random.Random

class QuizOverlayActivity : Activity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        val target = intent.getStringExtra("target_package").orEmpty()
        val prefs = getSharedPreferences("lexigate_settings", Context.MODE_PRIVATE)
        val required = prefs.getInt("required_correct", 3).coerceAtLeast(1)
        val count = prefs.getInt("question_count", 8).coerceAtLeast(1)
        val holdMs = prefs.getLong("bypass_ms", 5000L).coerceAtLeast(1000L)
        setContent {
            MaterialTheme {
                var correct by remember { mutableIntStateOf(0) }
                var asked by remember { mutableIntStateOf(0) }
                var hint by remember { mutableStateOf(false) }
                var current by remember { mutableStateOf(WordRepository(this).all().random()) }
                var answer by remember { mutableStateOf("") }
                var bypassing by remember { mutableStateOf(false) }
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text("LexiGate • قفل واژگان", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(12.dp))
                        Text("معنی این کلمه را به انگلیسی وارد کن:")
                        Text(current.meaning, style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(answer, { answer = it }, label = { Text("English word") }, singleLine = true)
                        if (hint) Text("راهنما: ${current.word.firstOrNull() ?: '?'}…")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { hint = true }) { Text("Hint") }
                            Button(onClick = {
                                asked++
                                if (answer.trim().equals(current.word, true)) correct++
                                answer = ""; hint = false
                                if (correct >= required) {
                                    prefs.edit().putLong("unlock_${target}", System.currentTimeMillis() + prefs.getLong("cooldown_ms", 900000L)).apply()
                                    finish()
                                } else if (asked >= count) {
                                    current = WordRepository(this@QuizOverlayActivity).all().random()
                                    asked = 0
                                } else current = WordRepository(this@QuizOverlayActivity).all().random()
                            }) { Text("بررسی (${correct}/$required)") }
                            Button(onClick = { tts?.speak(current.word, TextToSpeech.QUEUE_FLUSH, null, "lexigate_word") }) { Text("🔊") }
                        }
                        Spacer(Modifier.height(22.dp))
                        Text("عبور اضطراری: دکمه را ${holdMs / 1000} ثانیه نگه دار")
                        var downAt by remember { mutableLongStateOf(0L) }
                        Button(onClick = {
                            if (downAt != 0L && System.currentTimeMillis() - downAt >= holdMs) {
                                prefs.edit().putLong("unlock_${target}", System.currentTimeMillis() + 60000L).apply()
                                finish()
                            } else Toast.makeText(this@QuizOverlayActivity, "برای عبور، لمس طولانی لازم است.", Toast.LENGTH_SHORT).show()
                            downAt = 0L
                        }) { Text("عبور اضطراری (برای فعال‌سازی: لمس و نگه‌داری)") }
                    }
                }
            }
        }
    }
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            tts?.setSpeechRate(0.88f)
            tts?.setPitch(1.0f)
        }
    }
    override fun onDestroy() { tts?.stop(); tts?.shutdown(); super.onDestroy() }
}
