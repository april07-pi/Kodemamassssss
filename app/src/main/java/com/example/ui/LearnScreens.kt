package com.example.ui

import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import com.example.data.Lesson
import com.example.data.LessonStep
import com.example.data.QuizQuestion
import com.example.ui.theme.CodeBg
import com.example.ui.theme.CodeFunction
import com.example.ui.theme.MamaAmber
import com.example.ui.theme.MamaCoral
import com.example.ui.theme.MamaTeal

@Composable
fun LearnScreens(
    viewModel: MainViewModel,
    langCode: String = "en",
    modifier: Modifier = Modifier
) {
    val allLessons by viewModel.allLessons.collectAsState()
    val allProgress by viewModel.allProgress.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val context = LocalContext.current
    val completedLessonIds = remember(allProgress) {
        allProgress.filter { it.isCompleted }.map { it.lessonId }.toSet()
    }

    val categories = listOf("All", "Web Dev", "Python", "Mobile Dev", "Data & AI", "Design")
    val filteredLessons = when (selectedCategory) {
        "All" -> allLessons
        "Web Dev", "HTML", "CSS", "JavaScript" -> allLessons.filter {
            it.category.equals("HTML", ignoreCase = true) ||
                it.category.equals("CSS", ignoreCase = true) ||
                it.category.equals("JavaScript", ignoreCase = true)
        }
        else -> allLessons.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    val isAllOfflineSaved = userProfile?.hasDownloadedOffline == true

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("learn_screen")
    ) {
        // Top Title & Category Filters & 1-Tap Offline Pack
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = com.example.ui.theme.Localization.translate("interactive_curriculum", langCode),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = com.example.ui.theme.Localization.translate("curriculum_subtitle", langCode),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Category Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val catLabel = when (cat) {
                        "All" -> com.example.ui.theme.Localization.translate("all_categories", langCode)
                        "Web Dev" -> com.example.ui.theme.Localization.translate("cat_web_dev", langCode)
                        "Python" -> com.example.ui.theme.Localization.translate("cat_python", langCode)
                        "Mobile Dev" -> com.example.ui.theme.Localization.translate("cat_mobile_dev", langCode)
                        "Data & AI" -> com.example.ui.theme.Localization.translate("cat_data_ai", langCode)
                        "Design" -> com.example.ui.theme.Localization.translate("cat_design", langCode)
                        else -> cat
                    }
                    val isChipSelected = selectedCategory == cat ||
                        (cat == "Web Dev" && (selectedCategory == "HTML" || selectedCategory == "CSS" || selectedCategory == "JavaScript"))
                    FilterChip(
                        selected = isChipSelected,
                        onClick = { viewModel.setCategory(cat) },
                        label = { Text(catLabel, fontSize = 13.sp, maxLines = 1) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 1-Tap Offline Loadshedding Download Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isAllOfflineSaved) MamaTeal.copy(alpha = 0.14f) else MamaAmber.copy(alpha = 0.14f),
                border = BorderStroke(
                    1.dp,
                    if (isAllOfflineSaved) MamaTeal.copy(alpha = 0.4f) else MamaAmber.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isAllOfflineSaved) {
                        viewModel.downloadAllLessons()
                        Toast.makeText(
                            context,
                            com.example.ui.theme.Localization.translate("all_ready_offline", langCode),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .testTag("offline_pack_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (isAllOfflineSaved) Icons.Default.DownloadDone else Icons.Default.DownloadForOffline,
                        contentDescription = null,
                        tint = if (isAllOfflineSaved) MamaTeal else MamaAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    AutoFitText(
                        text = if (isAllOfflineSaved) {
                            com.example.ui.theme.Localization.translate("all_ready_offline", langCode)
                        } else {
                            com.example.ui.theme.Localization.translate("download_for_offline", langCode)
                        },
                        color = if (isAllOfflineSaved) MamaTeal else MaterialTheme.colorScheme.onSurface,
                        maxFontSize = 12.5.sp,
                        minFontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Lessons List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredLessons) { lesson ->
                val isCompleted = lesson.isCompleted || lesson.id in completedLessonIds
                LessonCardItem(
                    lesson = lesson,
                    isCompleted = isCompleted,
                    langCode = langCode,
                    onClick = { viewModel.selectLesson(lesson) },
                    onShareMilestone = { viewModel.openMilestoneForLesson(lesson) }
                )
            }
        }
    }
}

@Composable
fun LessonCardItem(
    lesson: Lesson,
    isCompleted: Boolean = lesson.isCompleted,
    langCode: String = "en",
    onClick: () -> Unit,
    onShareMilestone: () -> Unit = {}
) {
    val localizedTitle = com.example.ui.theme.Localization.getLessonTitle(lesson.id, langCode)
    val localizedSubtitle = com.example.ui.theme.Localization.getLessonSubtitle(lesson.id, langCode)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("lesson_card_${lesson.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (isCompleted) MamaTeal.copy(alpha = 0.15f) else MamaAmber.copy(alpha = 0.15f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isCompleted) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = MamaTeal)
                    } else {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = MamaAmber)
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = localizedTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${com.example.ui.theme.Localization.getCategoryName(lesson.category, langCode)} • $localizedSubtitle",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = com.example.ui.theme.Localization.formatMinutes(lesson.durationMinutes, langCode),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MamaTeal.copy(alpha = 0.12f),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.DownloadDone,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = MamaTeal
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = com.example.ui.theme.Localization.translate("offline_ready", langCode),
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                color = MamaTeal,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (isCompleted) {
                IconButton(
                    onClick = onShareMilestone,
                    modifier = Modifier.testTag("share_lesson_milestone_${lesson.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = com.example.ui.theme.Localization.translate("share", langCode),
                        tint = MamaTeal,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * Full-screen Active Lesson Simulator with Real Desktop Computer Browser Preview
 */
@Composable
fun ActiveLessonSimulator(
    lesson: Lesson,
    viewModel: MainViewModel,
    langCode: String = "en",
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val steps by viewModel.currentActiveSteps.collectAsState()
    val quizzes by viewModel.currentActiveQuiz.collectAsState()
    val currentStepIndex by viewModel.currentStepIndex.collectAsState()
    val editorCode by viewModel.editorCode.collectAsState()
    val consoleOutput by viewModel.simulatorConsoleOutput.collectAsState()

    val currentStep = steps.getOrNull(currentStepIndex)
    val requestedTab by viewModel.requestedLessonTab.collectAsState()
    var selectedTab by remember(lesson.id) { mutableIntStateOf(requestedTab) } // 0: Guide, 1: Code Studio, 2: Desktop Preview, 3: Quiz

    LaunchedEffect(requestedTab) {
        selectedTab = requestedTab
    }

    val localizedTitle = com.example.ui.theme.Localization.getLessonTitle(lesson.id, langCode)
    val stepLabel = com.example.ui.theme.Localization.translate("step", langCode)

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("active_lesson_simulator"),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Top Action Bar
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        IconButton(onClick = onClose) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close lesson")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = localizedTitle,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                lineHeight = 18.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (steps.isNotEmpty()) "$stepLabel ${currentStepIndex + 1} / ${steps.size}" else com.example.ui.theme.Localization.translate("course_overview", langCode),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.completeActiveLesson() },
                        colors = ButtonDefaults.buttonColors(containerColor = MamaTeal),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .widthIn(max = 132.dp)
                            .heightIn(min = 38.dp)
                    ) {
                        AutoFitText(
                            text = com.example.ui.theme.Localization.translate("lesson_completed", langCode),
                            maxFontSize = 12.sp,
                            minFontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }
            }

            // 2. Navigation Tabs
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                edgePadding = 8.dp
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = {
                        selectedTab = 0
                        viewModel.setRequestedLessonTab(0)
                    },
                    text = { Text(com.example.ui.theme.Localization.translate("hint", langCode), fontSize = 12.sp, maxLines = 1) },
                    icon = { Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = {
                        selectedTab = 1
                        viewModel.setRequestedLessonTab(1)
                    },
                    text = { Text(com.example.ui.theme.Localization.translate("live_code", langCode), fontSize = 12.sp, maxLines = 1) },
                    icon = { Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = {
                        selectedTab = 2
                        viewModel.setRequestedLessonTab(2)
                        viewModel.executeCodeInSimulator()
                    },
                    text = { Text(com.example.ui.theme.Localization.translate("emulator_preview", langCode), fontSize = 12.sp, maxLines = 1) },
                    icon = { Icon(Icons.Default.Laptop, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = {
                        selectedTab = 3
                        viewModel.setRequestedLessonTab(3)
                    },
                    text = { Text(com.example.ui.theme.Localization.translate("quizzes", langCode), fontSize = 12.sp, maxLines = 1) },
                    icon = { Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            // 3. Main Content Panes
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (selectedTab) {
                    0 -> GuidePane(
                        currentStep = currentStep,
                        langCode = langCode,
                        onFillExample = {
                            viewModel.resetActiveStepCode()
                            selectedTab = 1
                            viewModel.setRequestedLessonTab(1)
                        },
                        onAskAiHelp = {
                            val topic = currentStep?.let {
                                com.example.ui.theme.Localization.getStepTitle(it.id, langCode, it.title)
                            } ?: localizedTitle
                            val task = currentStep?.let {
                                com.example.ui.theme.Localization.getStepTask(it.id, langCode, it.taskInstruction)
                            } ?: ""
                            viewModel.askAiAbout("Explain step '$topic' in $localizedTitle: $task")
                        }
                    )
                    1 -> CodeEditorPane(
                        editorCode = editorCode,
                        consoleOutput = consoleOutput,
                        langCode = langCode,
                        onCodeChange = { viewModel.updateEditorCode(it) },
                        onResetCode = { viewModel.resetActiveStepCode() },
                        onAskAiHelp = {
                            viewModel.askAiAbout("Check my ${lesson.category} code in '$localizedTitle':\n$editorCode")
                        },
                        onRun = {
                            viewModel.executeCodeInSimulator()
                            selectedTab = 2
                            viewModel.setRequestedLessonTab(2)
                        }
                    )
                    2 -> DesktopSimulatorBrowserPane(
                        code = editorCode,
                        consoleOutput = consoleOutput,
                        onReload = { viewModel.executeCodeInSimulator() }
                    )
                    3 -> QuizPane(
                        quizzes = quizzes,
                        langCode = langCode,
                        onCompleteLesson = { score -> viewModel.completeActiveLesson(score) }
                    )
                }
            }

            // 4. Bottom Step Navigation Controls
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { viewModel.previousStep() },
                        enabled = currentStepIndex > 0,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(0.85f)
                            .heightIn(min = 44.dp)
                    ) {
                        AutoFitText(
                            text = com.example.ui.theme.Localization.translate("prev_step", langCode),
                            maxFontSize = 11.5.sp,
                            minFontSize = 8.5.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }

                    Button(
                        onClick = {
                            viewModel.executeCodeInSimulator()
                            selectedTab = 2
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MamaAmber),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1.1f)
                            .heightIn(min = 44.dp)
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        AutoFitText(
                            text = com.example.ui.theme.Localization.translate("run_code", langCode),
                            maxFontSize = 11.5.sp,
                            minFontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }

                    Button(
                        onClick = {
                            if (currentStepIndex < steps.size - 1) {
                                viewModel.nextStep()
                            } else {
                                viewModel.completeActiveLesson()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MamaCoral),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1.05f)
                            .heightIn(min = 44.dp)
                    ) {
                        AutoFitText(
                            text = if (currentStepIndex < steps.size - 1) com.example.ui.theme.Localization.translate("next_step", langCode) else com.example.ui.theme.Localization.translate("lesson_completed", langCode) + " (+50 XP)",
                            maxFontSize = 11.5.sp,
                            minFontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GuidePane(
    currentStep: LessonStep?,
    langCode: String = "en",
    onFillExample: () -> Unit = {},
    onAskAiHelp: () -> Unit = {}
) {
    if (currentStep == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(com.example.ui.theme.Localization.translate("loading_step", langCode).ifBlank { "..." })
        }
        return
    }

    val context = LocalContext.current
    val stepLabel = com.example.ui.theme.Localization.translate("step", langCode).uppercase()
    val localizedStepTitle = com.example.ui.theme.Localization.getStepTitle(currentStep.id, langCode, currentStep.title)
    val localizedStepDesc = com.example.ui.theme.Localization.getStepDescription(
        stepId = currentStep.id,
        lang = langCode,
        englishDesc = currentStep.content,
        zuluDesc = currentStep.hintsJson
    )
    val localizedTaskInstruction = com.example.ui.theme.Localization.getStepTask(
        stepId = currentStep.id,
        lang = langCode,
        defaultTask = currentStep.taskInstruction
    )

    var ttsReady by remember(langCode) { mutableStateOf(false) }
    var isSpeaking by remember(langCode) { mutableStateOf(false) }
    val tts = remember(context, langCode) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val targetLocale = when (langCode) {
                    "zu" -> Locale("zu", "ZA")
                    "xh" -> Locale("xh", "ZA")
                    "af" -> Locale("af", "ZA")
                    "st" -> Locale("st", "ZA")
                    "tn" -> Locale("tn", "ZA")
                    "nso" -> Locale("nso", "ZA")
                    "ts" -> Locale("ts", "ZA")
                    "ss" -> Locale("ss", "ZA")
                    "ve" -> Locale("ve", "ZA")
                    "nr" -> Locale("nr", "ZA")
                    else -> Locale("en", "ZA")
                }
                val res = engine?.setLanguage(targetLocale)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine?.setLanguage(Locale.ENGLISH)
                }
                ttsReady = true
            }
        }
        engine
    }

    DisposableEffect(currentStep.id, tts) {
        tts.stop()
        isSpeaking = false
        onDispose { }
    }

    DisposableEffect(tts) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MamaTeal.copy(alpha = 0.15f)
            ) {
                Text(
                    text = "$stepLabel ${currentStep.stepNumber}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MamaTeal,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Hands-Free Listen / Stop TTS Button
            OutlinedButton(
                onClick = {
                    if (isSpeaking) {
                        tts.stop()
                        isSpeaking = false
                    } else if (ttsReady) {
                        val spokenText = "$localizedStepTitle. $localizedStepDesc. $localizedTaskInstruction"
                        tts.speak(spokenText, TextToSpeech.QUEUE_FLUSH, null, "step_${currentStep.id}")
                        isSpeaking = true
                    } else {
                        Toast.makeText(context, com.example.ui.theme.Localization.translate("listen_btn", langCode) + "...", Toast.LENGTH_SHORT).show()
                    }
                },
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.heightIn(min = 36.dp)
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (isSpeaking) "Stop audio" else "Listen to guide",
                    tint = MamaTeal,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                AutoFitText(
                    text = if (isSpeaking) {
                        com.example.ui.theme.Localization.translate("stop_btn", langCode)
                    } else {
                        com.example.ui.theme.Localization.translate("listen_btn", langCode)
                    },
                    maxFontSize = 12.sp,
                    minFontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = MamaTeal,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = localizedStepTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = localizedStepDesc,
            style = MaterialTheme.typography.bodyLarge,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MamaCoral.copy(alpha = 0.08f)),
            border = BorderStroke(1.dp, MamaCoral.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = MamaCoral)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = com.example.ui.theme.Localization.translate("task_label", langCode),
                        fontWeight = FontWeight.Bold,
                        color = MamaCoral
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = localizedTaskInstruction,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onFillExample,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp)
                    ) {
                        AutoFitText(
                            text = com.example.ui.theme.Localization.translate("guided_fill", langCode),
                            maxFontSize = 11.5.sp,
                            minFontSize = 8.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                    Button(
                        onClick = onAskAiHelp,
                        colors = ButtonDefaults.buttonColors(containerColor = MamaCoral),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp)
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        AutoFitText(
                            text = com.example.ui.theme.Localization.translate("ask_ai_help", langCode),
                            maxFontSize = 11.5.sp,
                            minFontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CodeEditorPane(
    editorCode: String,
    consoleOutput: String,
    langCode: String = "en",
    onCodeChange: (String) -> Unit,
    onResetCode: () -> Unit = {},
    onAskAiHelp: () -> Unit = {},
    onRun: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Beginner Symbol Quick-Keys + HTML/JS Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1E2632))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val symbols = listOf("<", ">", "/", "=", "\"\"", ";")
            symbols.forEach { sym ->
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MamaAmber.copy(alpha = 0.25f),
                    modifier = Modifier.clickable { onCodeChange(editorCode + sym) }
                ) {
                    Text(
                        text = sym,
                        color = MamaAmber,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            val chips = listOf("<h1>", "<p>", "<button>", "<div>", "<style>", "<script>", "onclick=\"\"", "class=\"\"")
            chips.forEach { chip ->
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier.clickable {
                        onCodeChange(editorCode + "\n" + chip)
                    }
                ) {
                    Text(
                        text = chip,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Helper Action Bar (Reset & Ask AI Mama)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF171D27))
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color.White.copy(alpha = 0.08f),
                modifier = Modifier
                    .heightIn(min = 32.dp)
                    .clickable { onResetCode() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null, tint = Color(0xFFFDE68A), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    AutoFitText(
                        text = com.example.ui.theme.Localization.translate("reset_code", langCode),
                        color = Color(0xFFFDE68A),
                        maxFontSize = 11.sp,
                        minFontSize = 8.5.sp,
                        maxLines = 1
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MamaCoral.copy(alpha = 0.22f),
                modifier = Modifier
                    .heightIn(min = 32.dp)
                    .clickable { onAskAiHelp() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MamaCoral, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    AutoFitText(
                        text = com.example.ui.theme.Localization.translate("ask_ai_help", langCode),
                        color = Color.White,
                        maxFontSize = 11.sp,
                        minFontSize = 8.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }

        // Code Editor Box
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(CodeBg)
                .padding(12.dp)
        ) {
            BasicTextField(
                value = editorCode,
                onValueChange = onCodeChange,
                textStyle = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    color = Color(0xFFF8F8F2),
                    lineHeight = 18.sp
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("code_editor_field")
            )
        }

        // Mini Console Drawer
        Surface(
            color = Color(0xFF161A22),
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Terminal, contentDescription = null, tint = CodeFunction, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Terminal Console (Local)", color = CodeFunction, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                    Text("Ready", color = Color.Gray, fontSize = 11.sp)
                }
                Text(
                    text = if (consoleOutput.isBlank()) com.example.ui.theme.Localization.getConsoleReadyHint(langCode) else consoleOutput,
                    color = Color(0xFFD1D5DB),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.verticalScroll(rememberScrollState())
                )
            }
        }
    }
}

/**
 * Realistic Desktop Computer Browser Simulator Frame (100% Offline via WebView loadData)
 */
@Composable
fun DesktopSimulatorBrowserPane(
    code: String,
    consoleOutput: String,
    onReload: () -> Unit
) {
    var reloadTrigger by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE2E8F0))
            .padding(12.dp)
            .testTag("desktop_browser_simulator")
    ) {
        // Desktop Laptop Window Frame
        Card(
            modifier = Modifier
                .fillMaxSize(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // 1. Desktop Window Titlebar with Traffic Lights
                Surface(
                    color = Color(0xFFF1F5F9),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Traffic light buttons (Red, Yellow, Green)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(Color(0xFFFF5F56)))
                            Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(Color(0xFFFFBD2E)))
                            Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(Color(0xFF27C93F)))
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Browser Address Bar
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Secure local connection",
                                    tint = MamaTeal,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "https://kodemamas-spaza.internal:3000",
                                    fontSize = 12.sp,
                                    color = Color(0xFF475569),
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        IconButton(
                            onClick = {
                                reloadTrigger += 1
                                onReload()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("reload_desktop_browser_button")
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reload", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Divider(color = Color(0xFFE2E8F0))

                // 2. Offline WebView Browser Screen (Lifecycle-safe & crash-guarded)
                SafeOfflineWebView(
                    rawCode = code,
                    consoleOutput = consoleOutput,
                    reloadTrigger = reloadTrigger,
                    onRequestReload = onReload,
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                )
            }
        }
    }
}

@Composable
fun QuizPane(
    quizzes: List<QuizQuestion>,
    langCode: String = "en",
    onCompleteLesson: (Int) -> Unit = {}
) {
    if (quizzes.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = com.example.ui.theme.Localization.getNoQuizzesText(langCode),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    var answers by remember(quizzes) { mutableStateOf(mapOf<String, Int>()) }
    val allAnswered = answers.size >= quizzes.size
    val correctCount = quizzes.count { answers[it.id] == it.correctAnswer }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(quizzes) { q ->
            val localizedQuestion = com.example.ui.theme.Localization.getQuizQuestion(
                quizId = q.id,
                lang = langCode,
                englishQ = q.question,
                zuluQ = q.questionLocalized
            )
            val localizedExplanation = com.example.ui.theme.Localization.getQuizExplanation(
                quizId = q.id,
                lang = langCode,
                defaultExp = q.explanation
            )
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = localizedQuestion,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val selected = answers[q.id]
                    val options = listOf(q.optionA, q.optionB, q.optionC, q.optionD)

                    options.forEachIndexed { index, opt ->
                        val localizedOption = com.example.ui.theme.Localization.getQuizOption(
                            quizId = q.id,
                            optionIndex = index,
                            lang = langCode,
                            defaultOption = opt
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    answers = answers.toMutableMap().apply { put(q.id, index) }
                                }
                                .padding(vertical = 4.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected == index,
                                onClick = {
                                    answers = answers.toMutableMap().apply { put(q.id, index) }
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = localizedOption,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (selected != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        val isCorrect = selected == q.correctAnswer
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isCorrect) MamaTeal.copy(alpha = 0.15f) else MamaCoral.copy(alpha = 0.15f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (isCorrect) "✅ " + com.example.ui.theme.Localization.translate("correct_answer", langCode) else "❌ " + com.example.ui.theme.Localization.translate("try_again", langCode),
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCorrect) MamaTeal else MamaCoral,
                                    fontSize = 13.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = localizedExplanation,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        if (allAnswered) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MamaTeal.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, MamaTeal.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = com.example.ui.theme.Localization.getQuizScoreSummary(correctCount, quizzes.size, langCode),
                        fontWeight = FontWeight.Bold,
                        color = MamaTeal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { onCompleteLesson(correctCount) },
                    colors = ButtonDefaults.buttonColors(containerColor = MamaTeal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("quiz_complete_lesson_button")
                ) {
                    AutoFitText(
                        text = com.example.ui.theme.Localization.translate("lesson_completed", langCode) + " (+50 XP)",
                        maxFontSize = 14.sp,
                        minFontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
