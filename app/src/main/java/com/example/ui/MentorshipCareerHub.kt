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
            name = "Nomsa Khumalo",
            title = "Senior Frontend Engineer & Mom of 2",
            company = "TechBridge Africa",
            bio = "Self-taught mom developer who transitioned into full-time remote software engineering.",
            specialty = "HTML/CSS, Flexbox, First Portfolio Review",
            availableSlot = "Wednesdays @ 20:00 (Post-bedtime slot)"
        ),
        Mentor(
            id = "m_2",
            name = "Amina Diallo",
            title = "Mobile & Web Tech Lead",
            company = "SpazaPay",
            bio = "Specializes in building lightweight offline-first tools for grassroots businesses.",
            specialty = "JavaScript, Mobile Apps, Local Freelancing",
            availableSlot = "Saturdays @ 10:00 AM (Family morning)"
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
            val stage1Completed = completedCount >= 4
            val stage1InProgress = completedCount in 1..3
            val stage1Status = when {
                stage1Completed -> "COMPLETED ✅"
                stage1InProgress -> "IN PROGRESS ($completedCount / 4)"
                else -> "NOT STARTED (0%)"
            }
            val stage1Progress = (completedCount.toFloat() / 4f).coerceIn(0f, 1f)

            RoadmapStageCard(
                stageNumber = "STAGE 1",
                title = "Frontend Foundations & Web Storefronts",
                description = "Master HTML5 tags, CSS layouts, and deploy your first interactive local business site.",
                statusText = stage1Status,
                progress = stage1Progress,
                isCompleted = stage1Completed,
                color = MamaTeal
            )
        }

        // Stage 2
        item {
            val stage2Completed = completedCount >= 7
            val stage2InProgress = completedCount in 4..6
            val stage2Status = when {
                stage2Completed -> "COMPLETED ✅"
                stage2InProgress -> "IN PROGRESS (${completedCount - 4} / 3)"
                else -> "UPCOMING 🔒"
            }
            val stage2Progress = if (completedCount < 4) 0f else ((completedCount - 4).toFloat() / 3f).coerceIn(0f, 1f)

            RoadmapStageCard(
                stageNumber = "STAGE 2",
                title = "JavaScript Interactivity & Data Logic",
                description = "Write calculations, cart mechanisms, and Python data scripts for household cashflow.",
                statusText = stage2Status,
                progress = stage2Progress,
                isCompleted = stage2Completed,
                color = MamaCoral
            )
        }

        // Stage 3
        item {
            val stage3Completed = completedCount >= 10
            val stage3InProgress = completedCount in 7..9
            val stage3Status = when {
                stage3Completed -> "COMPLETED ✅"
                stage3InProgress -> "IN PROGRESS (${completedCount - 7} / 3)"
                else -> "UPCOMING 🔒"
            }
            val stage3Progress = if (completedCount < 7) 0f else ((completedCount - 7).toFloat() / 3f).coerceIn(0f, 1f)

            RoadmapStageCard(
                stageNumber = "STAGE 3",
                title = "Freelance & Flexible Tech Employment",
                description = "Build a capstone portfolio and freelance with local businesses and remote gigs.",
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
