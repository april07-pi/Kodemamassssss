package com.example.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel

/**
 * Authentic Restored KodeMamas Home UI matching the user's preferred design screenshot.
 * Slate/teal palette, metric stat cards, emerald featured course card, practical toolkits, and spaza banner.
 */
@Composable
fun KodeMamasRestoredHomeView(
    viewModel: MainViewModel,
    onNavigateToCourse: () -> Unit,
    onNavigateToMentorship: () -> Unit,
    onStartProject: () -> Unit,
    onOpenShowcase: () -> Unit,
    onOpenSettings: () -> Unit,
    onNavigateToAiChat: () -> Unit = {}
) {
    val context = LocalContext.current
    val userProfile by viewModel.userProfile.collectAsState()
    val lessons by viewModel.allLessons.collectAsState()
    val progressList by viewModel.allProgress.collectAsState()

    var showResetDialog by remember { mutableStateOf(false) }

    val completedLessonIds = remember(progressList) {
        progressList.filter { it.isCompleted }.map { it.lessonId }.toSet()
    }
    val completedCount = completedLessonIds.size
    val totalLessonsCount = lessons.size.coerceAtLeast(1)
    val inProgressBonus = progressList
        .count { !it.isCompleted && (it.currentStepIndex > 0 || it.quizCompleted) } * 0.5f
    val progressRatio = ((completedCount.toFloat() + inProgressBonus) / totalLessonsCount.toFloat()).coerceIn(0f, 1f)
    val progressPercent = kotlin.math.round(progressRatio * 100f).toInt().coerceIn(0, 100)

    val firstLesson = lessons.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1316))
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
    ) {
        // 1. Top Header: Greeting & Graduation Cap Icon
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Molweni, ${userProfile?.name?.ifBlank { "Nokwazi Nobuhle Xaba" } ?: "Nokwazi Nobuhle Xaba"}! 👋",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Empowering care-givers with real-world tech skills",
                        color = Color(0xFF8EACB7),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0D332E))
                        .border(1.dp, Color(0xFF14574D), CircleShape)
                        .clickable { onOpenSettings() }
                        .testTag("header_settings_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = "Certificates & Settings",
                        tint = Color(0xFF14B8A6),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // 2. Metrics / Stats Row (3 Cards: XP Points, Day Streak, Lessons Done)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // XP Points
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("metric_xp_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF132025)),
                    border = BorderStroke(1.dp, Color(0xFF1F353C))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "XP Points",
                            tint = Color(0xFFEAB308),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "${userProfile?.xp ?: 0}",
                            color = Color(0xFFEAB308),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "XP Points",
                            color = Color(0xFF8EACB7),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Day Streak
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("metric_streak_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF132025)),
                    border = BorderStroke(1.dp, Color(0xFF1F353C))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Whatshot,
                            contentDescription = "Day Streak",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "${userProfile?.streak ?: 0} Days",
                            color = Color(0xFFEF4444),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Day Streak",
                            color = Color(0xFF8EACB7),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Lessons Done
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("metric_lessons_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF132025)),
                    border = BorderStroke(1.dp, Color(0xFF1F353C))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Lessons Done",
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "$completedCount / $totalLessonsCount",
                            color = Color(0xFF10B981),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Lessons Done",
                            color = Color(0xFF8EACB7),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // 3. Featured Hero Card (Emerald Green)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("featured_lesson_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF034E39)),
                border = BorderStroke(1.dp, Color(0xFF0D7858))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF045D44), Color(0xFF023C2C))
                            )
                        )
                        .padding(18.dp)
                ) {
                    // Top badges row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0D6E52))
                                .border(1.dp, Color(0xFF148566), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "$progressPercent% (Start Learning)",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color(0xFF2DD4BF),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "100% Offline",
                                color = Color(0xFF2DD4BF),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "1. Welcome to HTML & Web Building",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 24.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Learn how the web works and create your first webpage header for a home business.",
                        color = Color(0xFFA7D5C7),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF022E22))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressRatio.coerceAtLeast(0.02f))
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF2DD4BF), Color(0xFFEAB308))
                                    )
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = {
                            if (firstLesson != null) {
                                viewModel.startLesson(firstLesson)
                            } else {
                                onNavigateToCourse()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_first_lesson_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFA7268),
                            contentColor = Color(0xFF111827)
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color(0xFF111827),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (completedCount > 0) "Continue Lesson" else "Start First Lesson",
                                color = Color(0xFF111827),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 4. Practical Toolkits Header
        item {
            Text(
                text = "Practical Toolkits",
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // 5. Practical Toolkits Two Cards Side by Side
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Code Studio IDE
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onStartProject() }
                        .testTag("code_studio_ide_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131F24)),
                    border = BorderStroke(1.dp, Color(0xFF1F333C))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0F2F2D))
                                .border(1.dp, Color(0xFF154843), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Code,
                                contentDescription = null,
                                tint = Color(0xFF14B8A6),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Code Studio IDE",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Desktop browser preview",
                            color = Color(0xFF8EACB7),
                            fontSize = 12.sp
                        )
                    }
                }

                // Career Roadmap
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToMentorship() }
                        .testTag("career_roadmap_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131F24)),
                    border = BorderStroke(1.dp, Color(0xFF1F333C))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2D191F))
                                .border(1.dp, Color(0xFF482530), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = Color(0xFFF87171),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Career Roadmap",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Stages & Mentorship",
                            color = Color(0xFF8EACB7),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // 6. Featured Spaza Web App Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onStartProject() }
                    .testTag("featured_spaza_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131F24)),
                border = BorderStroke(1.dp, Color(0xFF1F333C))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF331A22))
                            .border(1.dp, Color(0xFF4D2532), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = "Spaza Store",
                            tint = Color(0xFFFA7268),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Featured: Mama's Spaza Web App",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Build a live product catalog with cart totals and instant WhatsApp ordering.",
                            color = Color(0xFF8EACB7),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open",
                        tint = Color(0xFFFA7268),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // 7. Reset Data row: "Reset Data" & "🔄 Restart from 0%"
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Reset Data",
                    color = Color(0xFF64748B),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )

                Surface(
                    onClick = { showResetDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF0E171C),
                    border = BorderStroke(1.dp, Color(0xFF273D47)),
                    modifier = Modifier.testTag("reset_data_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = Color(0xFF2DD4BF),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Restart from 0%",
                            color = Color(0xFF2DD4BF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = {
                Text("Restart from 0%?", fontWeight = FontWeight.Bold, color = Color.White)
            },
            text = {
                Text(
                    "This will reset all course progress, completed lessons, streak, and XP back to 0. Are you sure?",
                    color = Color(0xFF8EACB7)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetLearnerProgress()
                        showResetDialog = false
                        Toast.makeText(context, "Progress restarted from 0%", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Restart", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = Color(0xFF8EACB7))
                }
            },
            containerColor = Color(0xFF132025),
            shape = RoundedCornerShape(20.dp)
        )
    }
}

/**
 * Clean 5-Tab Navigation Bar matching screenshot:
 * Home, Learn, Builds, Career, Buddy
 */
@Composable
fun Restored5TabBottomBar(
    currentTab: String,
    onSelectTab: (String) -> Unit
) {
    val items = listOf(
        Triple("home", Icons.Default.Home, "Home"),
        Triple("learn", Icons.Default.MenuBook, "Learn"),
        Triple("builds", Icons.Default.Code, "Builds"),
        Triple("career", Icons.Default.WorkspacePremium, "Career"),
        Triple("buddy", Icons.Default.SmartToy, "Buddy")
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFF0D1619),
        border = BorderStroke(1.dp, Color(0xFF1A282F))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (route, icon, label) ->
                val isSelected = when (route) {
                    "home" -> currentTab == "home"
                    "learn" -> currentTab == "learn"
                    "builds" -> currentTab in listOf("builds", "projects")
                    "career" -> currentTab in listOf("career", "mentorship", "profile")
                    "buddy" -> currentTab in listOf("buddy", "ai_chat")
                    else -> currentTab == route
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectTab(route) }
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                        .testTag("nav_tab_$route")
                ) {
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF123832))
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = Color(0xFF14B8A6),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = Color(0xFF8EACB7),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Color(0xFF14B8A6) else Color(0xFF8EACB7),
                        maxLines = 1
                    )
                }
            }
        }
    }
}
