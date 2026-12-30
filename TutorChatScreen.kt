package com.sobhan.lexigate

import android.app.Activity
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class TutorChatScreen : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                var input by remember { mutableStateOf("") }
                val messages = remember { mutableStateListOf("LexiTutor: سلام! یک جمله انگلیسی بنویس تا بررسی‌اش کنیم.") }
                Column(Modifier.fillMaxSize().padding(16.dp)) {
                    Text("LexiTutor • مربی انگلیسی", style = MaterialTheme.typography.headlineSmall)
                    LazyColumn(Modifier.weight(1f).fillMaxWidth()) { items(messages) { Text(it, Modifier.padding(vertical = 6.dp)) } }
                    OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("جمله انگلیسی") })
                    Button(onClick = {
                        if (input.isNotBlank()) {
                            val sentence = input.trim()
                            messages.add("You: $sentence")
                            val local = when {
                                sentence.contains(" i ", true) -> "یادآوری: ضمیر I همیشه بزرگ نوشته می‌شود."
                                sentence.endsWith(" ") -> "فضای خالی انتهای جمله را حذف کن."
                                else -> "جمله دریافت شد. برای اصلاح دقیق‌تر، در این نقطه API مدل زبانی را متصل کن."
                            }
                            messages.add("LexiTutor: $local")
                            input = ""
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("ارسال و اصلاح") }
                }
            }
        }
    }
}
