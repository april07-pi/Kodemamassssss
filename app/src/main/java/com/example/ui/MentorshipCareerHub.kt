package com.example.ui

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Diversity1
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MamaAmber
import com.example.ui.theme.MamaCoral
import com.example.ui.theme.MamaTeal

data class Mentor(
    val id: String,
    val name: String,
    val title: String,
    val company: String,
    val bio: String,
    val specialty: String,
    val availableSlot: String
)

@Composable
fun MentorshipCareerHub(
    viewModel: MainViewModel,
    langCode: String = "en",
    modifier: Modifier = Modifier
) {
    val completedCount by viewModel.completedLessonsCount.collectAsState()

    var bookedMentor by remember { mutableStateOf<String?>(null) }

    val mentors = listOf(
        Mentor(
            id = "m_1",
            name = "Nokwazi Nobuhle Xaba",
            title = "Founder & Lead Tech Mentor (IT & Computer Science)",
            company = "KodeMamas • Bloemfontein",
            bio = "Founder of KodeMamas empowering South African mothers, girls, and communities through accessible coding & GitHub projects.",
            specialty = "HTML/CSS/JS, Python, Kotlin & GitHub Portfolio Reviews",
            availableSlot = "Wednesdays @ 20:00 (Evening mentorship slot)"
        ),
        Mentor(
            id = "m_2",
            name = "KodeMamas Peer Study Circle",
            title = "Community Coding & GitHub Review Group",
            company = "South African Community Network",
            bio = "Collaborative weekend study sessions focused on offline-first mobile tools, Git workflows, and portfolio readiness.",
            specialty = "GitHub Pages, Android Compose, AI & Data Projects",
            availableSlot = "Saturdays @ 10:00 AM (Weekend study session)"
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("mentorship_hub_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header
        item {
            Column {
                Text(
                    text = com.example.ui.theme.Localization.translate("mentorship_title", langCode),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = com.example.ui.theme.Localization.translate("mentorship_tagline", langCode),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
            }
        }

        // 2. Dynamic Career Roadmap Stages
        item {
            Text(
                text = com.example.ui.theme.Localization.translate("tech_roadmap", langCode),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // Stage 1
        item {
            val stage1Total = 12
            val stage1DoneCount = completedCount.coerceAtMost(stage1Total)
            val stage1Completed = completedCount >= stage1Total
            val stage1Pct = ((stage1DoneCount.toFloat() / stage1Total.toFloat()) * 100f).toInt().coerceIn(0, 100)
            val stage1Status = when {
                stage1Completed -> "COMPLETED ✅ (100%)"
                stage1DoneCount > 0 -> "IN PROGRESS ($stage1DoneCount / $stage1Total • $stage1Pct%)"
                else -> "NOT STARTED (0%)"
            }
            val stage1Progress = (stage1DoneCount.toFloat() / stage1Total.toFloat()).coerceIn(0f, 1f)

            RoadmapStageCard(
                stageNumber = "STAGE 1",
                title = "Frontend Foundations & GitHub Pages",
                description = "Master HTML5, CSS, JavaScript, and publish your first local business website on GitHub.",
                statusText = stage1Status,
                progress = stage1Progress,
                isCompleted = stage1Completed,
                color = MamaTeal
            )
        }

        // Stage 2
        item {
            val stage2Total = 8
            val stage2DoneCount = (completedCount - 12).coerceIn(0, stage2Total)
            val stage2Completed = completedCount >= 20
            val stage2Pct = ((stage2DoneCount.toFloat() / stage2Total.toFloat()) * 100f).toInt().coerceIn(0, 100)
            val stage2Status = when {
                stage2Completed -> "COMPLETED ✅ (100%)"
                completedCount >= 12 -> "IN PROGRESS ($stage2DoneCount / $stage2Total • $stage2Pct%)"
                else -> "UPCOMING 🔒 (0%)"
            }
            val stage2Progress = (stage2DoneCount.toFloat() / stage2Total.toFloat()).coerceIn(0f, 1f)

            RoadmapStageCard(
                stageNumber = "STAGE 2",
                title = "Python Logic, Mobile Apps & Git Repos",
                description = "Build Python automation, Jetpack Compose Android apps, and structured GitHub repositories.",
                statusText = stage2Status,
                progress = stage2Progress,
                isCompleted = stage2Completed,
                color = MamaCoral
            )
        }

        // Stage 3
        item {
            val stage3Total = 8
            val stage3DoneCount = (completedCount - 20).coerceIn(0, stage3Total)
            val stage3Completed = completedCount >= 28
            val stage3Pct = ((stage3DoneCount.toFloat() / stage3Total.toFloat()) * 100f).toInt().coerceIn(0, 100)
            val stage3Status = when {
                stage3Completed -> "COMPLETED ✅ (100%)"
                completedCount >= 20 -> "IN PROGRESS ($stage3DoneCount / $stage3Total • $stage3Pct%)"
                else -> "UPCOMING 🔒 (0%)"
            }
            val stage3Progress = (stage3DoneCount.toFloat() / stage3Total.toFloat()).coerceIn(0f, 1f)

            RoadmapStageCard(
                stageNumber = "STAGE 3",
                title = "Data, AI, Design & GitHub Portfolios",
                description = "Protect API keys safely, collaborate with Pull Requests, and showcase real GitHub projects.",
                statusText = stage3Status,
                progress = stage3Progress,
                isCompleted = stage3Completed,
                color = MamaAmber
            )
        }

        // 3. Mentors Section
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = com.example.ui.theme.Localization.translate("one_on_one_mentors", langCode),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = com.example.ui.theme.Localization.translate("book_advisory", langCode),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
        }

        items(mentors) { mentor ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MamaTeal.copy(alpha = 0.15f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = MamaTeal)
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = mentor.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(text = mentor.title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = mentor.bio, fontSize = 13.sp, lineHeight = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(14.dp), tint = MamaCoral)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = mentor.availableSlot, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val isBooked = bookedMentor == mentor.id

                    Button(
                        onClick = { bookedMentor = if (isBooked) null else mentor.id },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isBooked) MamaTeal else MamaCoral),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isBooked) "Session Confirmed! Check Email" else "Book Flexible Session",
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
fun RoadmapStageCard(
    stageNumber: String,
    title: String,
    description: String,
    statusText: String,
    progress: Float,
    isCompleted: Boolean,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = color.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = stageNumber,
                        color = color,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = statusText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    color = if (isCompleted) MamaTeal else color,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(text = description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = color,
                trackColor = color.copy(alpha = 0.2f)
            )
        }
    }
}
