package com.example.ui

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MamaAmber
import com.example.ui.theme.MamaCoral
import com.example.ui.theme.MamaTeal
import java.util.Locale

data class ChatMessage(
    val sender: String, // "mama" or "ai"
    val text: String,
    val timestamp: String = "Just now"
)

@Composable
fun AiChatScreens(
    langCode: String = "en",
    viewModel: MainViewModel? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                sender = "ai",
                text = com.example.ui.theme.Localization.getAiWelcomeMessage(langCode)
            )
        )
    }

    // Keep initial welcome bubble synced with selected language before user sends a message
    LaunchedEffect(langCode) {
        if (messages.size == 1 && messages.first().sender == "ai") {
            messages[0] = ChatMessage(
                sender = "ai",
                text = com.example.ui.theme.Localization.getAiWelcomeMessage(langCode)
            )
        }
    }

    var inputText by remember { mutableStateOf("") }
    var speakingMessageIndex by remember { mutableStateOf<Int?>(null) }
    var ttsReady by remember { mutableStateOf(false) }

    val tts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val locale = when (langCode) {
                    "zu" -> Locale("zu", "ZA")
                    "xh" -> Locale("xh", "ZA")
                    "af" -> Locale("af", "ZA")
                    "st" -> Locale("st", "ZA")
                    "tn" -> Locale("tn", "ZA")
                    else -> Locale("en", "ZA")
                }
                val res = engine?.setLanguage(locale)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine?.setLanguage(Locale.ENGLISH)
                }
                ttsReady = true
            }
        }
        engine
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    val sendQuestion: (String) -> Unit = { rawText ->
        val q = rawText.trim()
        if (q.isNotEmpty()) {
            messages.add(ChatMessage(sender = "mama", text = q))
            val answer = generateLocalAnswer(q, langCode)
            messages.add(ChatMessage(sender = "ai", text = answer))
        }
    }

    // Consume pending question triggered from active coding lessons ("Ask AI Mama")
    val pendingQuestionState = viewModel?.pendingAiQuestion?.collectAsState()
    val pendingQuestion = pendingQuestionState?.value
    LaunchedEffect(pendingQuestion) {
        val pending = pendingQuestion?.trim()
        if (!pending.isNullOrEmpty()) {
            sendQuestion(pending)
            viewModel?.clearPendingAiQuestion()
        }
    }

    // Zero-permission System Speech-to-Text Launcher
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenList = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = spokenList?.firstOrNull()?.trim()
            if (!spokenText.isNullOrEmpty()) {
                inputText = spokenText
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("ai_study_buddy_screen")
    ) {
        // Top Header
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MamaTeal.copy(alpha = 0.15f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(imageVector = Icons.Default.Psychology, contentDescription = null, tint = MamaTeal)
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = com.example.ui.theme.Localization.translate("study_buddy", langCode), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.DownloadDone, contentDescription = null, modifier = Modifier.size(12.dp), tint = MamaTeal)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = com.example.ui.theme.Localization.translate("offline_kb_active", langCode), fontSize = 11.sp, color = MamaTeal)
                    }
                }
            }
        }

        // Messages list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(messages) { index, msg ->
                val isUser = msg.sender == "mama"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Card(
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isUser) 16.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 16.dp
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUser) MamaTeal else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.widthIn(max = 300.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = msg.text,
                                color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                            if (!isUser) {
                                Spacer(modifier = Modifier.height(6.dp))
                                val isThisSpeaking = speakingMessageIndex == index
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MamaTeal.copy(alpha = 0.14f))
                                        .clickable {
                                            if (isThisSpeaking) {
                                                tts.stop()
                                                speakingMessageIndex = null
                                            } else if (ttsReady) {
                                                tts.speak(msg.text, TextToSpeech.QUEUE_FLUSH, null, "msg_$index")
                                                speakingMessageIndex = index
                                            } else {
                                                Toast.makeText(context, "Audio voice initializing...", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isThisSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = if (isThisSpeaking) "Stop audio" else "Listen",
                                        tint = MamaTeal,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    AutoFitText(
                                        text = if (isThisSpeaking) {
                                            com.example.ui.theme.Localization.translate("stop_btn", langCode)
                                        } else {
                                            com.example.ui.theme.Localization.translate("listen_btn", langCode)
                                        },
                                        color = MamaTeal,
                                        maxFontSize = 11.sp,
                                        minFontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1-Tap Quick Starter Prompts
        val starterPrompts = remember(langCode) {
            com.example.ui.theme.Localization.getStarterPrompts(langCode)
        }
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(top = 8.dp, bottom = 2.dp),
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(starterPrompts) { prompt ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MamaTeal.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, MamaTeal.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .heightIn(min = 34.dp)
                        .clickable { sendQuestion(prompt) }
                ) {
                    Text(
                        text = prompt,
                        color = MamaTeal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Bottom Input Row with Speak Mic & Send
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = com.example.ui.theme.Localization.translate("ask_something", langCode),
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_input"),
                    shape = RoundedCornerShape(20.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = {
                        val speechLang = when (langCode) {
                            "zu" -> "zu-ZA"
                            "xh" -> "xh-ZA"
                            "af" -> "af-ZA"
                            "st" -> "st-ZA"
                            "tn" -> "tn-ZA"
                            else -> "en-ZA"
                        }
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, speechLang)
                            putExtra(RecognizerIntent.EXTRA_PROMPT, com.example.ui.theme.Localization.translate("ask_something", langCode))
                        }
                        try {
                            speechLauncher.launch(intent)
                        } catch (_: Exception) {
                            Toast.makeText(
                                context,
                                "Voice typing not available on this device—type below or tap a quick topic.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MamaAmber.copy(alpha = 0.2f))
                        .testTag("ai_voice_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = com.example.ui.theme.Localization.translate("speak_btn", langCode),
                        tint = MamaAmber,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = {
                        val q = inputText.trim()
                        if (q.isNotEmpty()) {
                            inputText = ""
                            sendQuestion(q)
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MamaCoral)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send question",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private fun generateLocalAnswer(query: String, langCode: String = "en"): String {
    val greetingPrefix = when (langCode) {
        "zu" -> "Yebo Mama! "
        "xh" -> "Ewe Mama! "
        "af" -> "Goeie vraag, Mama! "
        "nso", "tn", "st" -> "Dumela Mme! "
        "ts" -> "Avuxeni Manana! "
        "ss" -> "Yebo Make! "
        "ve" -> "Aa Vho-Mama! "
        "nr" -> "Lotjhani Mama! "
        "sasl" -> "[🤝 SIGN STEP GUIDE] "
        else -> ""
    }
    val q = query.lowercase()
    val body = when {
        q.contains("html") || q.contains("<h1") ->
            "HTML (HyperText Markup Language) is the backbone of every website! Use <h1> for main headlines, <p> for paragraphs, and <button> for clickable actions. Try inserting <h1> in your Code Studio tab and tapping Run!"
        q.contains("css") || q.contains("color") || q.contains("style") || q.contains("mebala") || q.contains("imibala") || q.contains("mivalo") || q.contains("mivhala") ->
            "CSS styles your HTML elements. Try setting 'background: #00796B;', 'color: white;', and 'border-radius: 12px;' to give your Spaza shop cards a warm, modern look."
        q.contains("button") || q.contains("click") || q.contains("javascript") || q.contains("js") || q.contains("konopo") || q.contains("xibathini") || q.contains("butheni") || q.contains("knoppies") ->
            "In JavaScript, attach actions to buttons with 'onclick=\"myFunction()\"'. Inside the function, update text dynamically with 'document.getElementById(\"total\").innerText = \"R50\";'!"
        q.contains("python") || q.contains("izibalo") || q.contains("dipalo") || q.contains("tibalo") || q.contains("mbalo") || q.contains("tinhlayo") ->
            "Python is clean and easy to read. For daily Spaza or farm profit math: 'price = 15; count = 6; print(price * count)' calculates your subtotal immediately!"
        q.contains("spaza") || q.contains("cart") || q.contains("shop") ->
            "To build your Spaza cart, store added items in a list/array and add each item's price to a running total variable. Open the Projects tab to edit and test the Spaza Shop template!"
        else ->
            "In coding, breaking a task into small steps makes everything easy. Start with HTML for structure, add CSS for colors, and connect JavaScript for buttons. You can test every change in our offline simulator!"
    }
    return "$greetingPrefix$body"
}
