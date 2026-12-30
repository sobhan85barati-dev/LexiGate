package com.sobhan.lexigate

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.content.pm.PackageManager
import android.speech.tts.TextToSpeech
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("lexigate_settings", Context.MODE_PRIVATE)
        val pm = packageManager
        val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { it.packageName != packageName }
            .sortedBy { pm.getApplicationLabel(it).toString().lowercase() }
        setContent {
            MaterialTheme {
                var selected by remember { mutableStateOf(prefs.getStringSet("targets", emptySet())?.toMutableSet() ?: mutableSetOf()) }
                var questions by remember { mutableIntStateOf(prefs.getInt("question_count", 8)) }
                var required by remember { mutableIntStateOf(prefs.getInt("required_correct", 3)) }
                var cooldown by remember { mutableIntStateOf((prefs.getLong("cooldown_ms", 900000L) / 60000L).toInt()) }
                var bypass by remember { mutableIntStateOf((prefs.getLong("bypass_ms", 5000L) / 1000L).toInt()) }
                var expandedApps by remember { mutableStateOf(false) }
                var expandedSettings by remember { mutableStateOf(true) }
                var newWord by remember { mutableStateOf("") }
                var meaning by remember { mutableStateOf("") }
                val repo = remember { WordRepository(this@MainActivity) }
                Column(Modifier.fillMaxSize().padding(16.dp)) {
                    Text("LexiGate", style = MaterialTheme.typography.headlineLarge)
                    Text("قفل هوشمند با تمرین واژگان • پنل تنظیمات")
                    Spacer(Modifier.height(10.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))) {
                        Column(Modifier.padding(12.dp)) {
                            TextButton(onClick = { expandedSettings = !expandedSettings }) { Text("تنظیمات آزمون ${if (expandedSettings) "⌃" else "⌄"}") }
                            if (expandedSettings) {
                                Text("تعداد پرسش‌ها: $questions")
                                Slider(questions.toFloat(), { questions = it.toInt().coerceIn(1, 30) }, valueRange = 1f..30f)
                                Text("پاسخ درست لازم: $required")
                                Slider(required.toFloat(), { required = it.toInt().coerceIn(1, 10) }, valueRange = 1f..10f)
                                Text("Cooldown برای هر اپ: $cooldown دقیقه")
                                Slider(cooldown.toFloat(), { cooldown = it.toInt().coerceIn(1, 180) }, valueRange = 1f..180f)
                                Text("زمان عبور اضطراری: $bypass ثانیه")
                                Slider(bypass.toFloat(), { bypass = it.toInt().coerceIn(2, 20) }, valueRange = 2f..20f)
                                Button(onClick = { prefs.edit().putInt("question_count", questions).putInt("required_correct", required).putLong("cooldown_ms", cooldown * 60000L).putLong("bypass_ms", bypass * 1000L).putStringSet("targets", selected).apply() }) { Text("ذخیره تنظیمات") }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }) { Text("فعال‌سازی Accessibility") }
                        Button(onClick = { startActivity(Intent(this@MainActivity, TutorChatScreen::class.java)) }) { Text("چت مربی") }
                    }
                    TextButton(onClick = { expandedApps = !expandedApps }) { Text("انتخاب اپ‌های قفل‌شده (${selected.size}) ${if (expandedApps) "⌃" else "⌄"}") }
                    if (expandedApps) {
                        LazyColumn(Modifier.weight(1f)) {
                            items(apps) { app ->
                                val label = pm.getApplicationLabel(app).toString()
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(label, Modifier.padding(vertical = 4.dp))
                                    Checkbox(checked = selected.contains(app.packageName), onCheckedChange = {
                                        if (it) selected.add(app.packageName) else selected.remove(app.packageName)
                                        prefs.edit().putStringSet("targets", selected.toSet()).apply()
                                    })
                                }
                            }
                        }
                    } else Spacer(Modifier.weight(1f))
                    Text("افزودن واژه به بانک شخصی")
                    OutlinedTextField(newWord, { newWord = it }, label = { Text("Word") }, singleLine = true)
                    OutlinedTextField(meaning, { meaning = it }, label = { Text("معنی فارسی") }, singleLine = true)
                    Button(onClick = { if (newWord.isNotBlank() && meaning.isNotBlank()) { repo.add(WordEntry(newWord.trim(), meaning.trim())); newWord = ""; meaning = "" } }) { Text("افزودن واژه") }
                }
            }
        }
    }
}
