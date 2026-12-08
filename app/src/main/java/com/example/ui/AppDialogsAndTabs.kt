package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.UserProfile
import com.example.ui.theme.MamaTeal
import com.example.ui.theme.ThemeGold
import com.example.ui.theme.ThemeIndigo

@Composable
fun LearnTab(
    viewModel: MainViewModel,
    langCode: String = "en"
) {
    LearnScreens(viewModel = viewModel, langCode = langCode)
}

@Composable
fun BuildsTab(
    viewModel: MainViewModel,
    langCode: String = "en"
) {
    BuildsScreens(viewModel = viewModel, langCode = langCode)
}

@Composable
fun AiChatTab(
    viewModel: MainViewModel,
    langCode: String = "en"
) {
    AiChatScreens(langCode = langCode, viewModel = viewModel)
}

@Composable
fun CommunityTab(
    viewModel: MainViewModel,
    langCode: String = "en"
) {
    FirebasePeopleHub(viewModel = viewModel)
}

@Composable
fun FirebasePeopleHub(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val people by viewModel.allPeople.collectAsState()
    val posts by viewModel.allPosts.collectAsState()
    var selectedSegment by remember { mutableIntStateOf(0) } // 0: Community Feed, 1: Mentors & Mamas
    var newPostText by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0C0219))
            .padding(16.dp)
    ) {
        Text(
            text = "Community Circle 🇿🇦",
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            color = Color.White
        )
        Text(
            text = "Connect with learners, share progress & get mentorship across South Africa",
            fontSize = 12.sp,
            color = Color(0xFFC4B5DC),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        TabRow(
            selectedTabIndex = selectedSegment,
            containerColor = Color(0xFF1B0630),
            contentColor = ThemeGold
        ) {
            Tab(
                selected = selectedSegment == 0,
                onClick = { selectedSegment = 0 },
                text = {
                    AutoFitText(
                        text = "Discussion Posts (${posts.size})",
                        fontWeight = FontWeight.Bold,
                        maxFontSize = 12.5.sp,
                        minFontSize = 9.5.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            )
            Tab(
                selected = selectedSegment == 1,
                onClick = { selectedSegment = 1 },
                text = {
                    AutoFitText(
                        text = "Mentors & Members (${people.size})",
                        fontWeight = FontWeight.Bold,
                        maxFontSize = 12.5.sp,
                        minFontSize = 9.5.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedSegment == 0) {
            // New Post input
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newPostText,
                    onValueChange = { newPostText = it },
                    placeholder = { Text("Share code, questions, or ideas...", color = Color.Gray, fontSize = 13.sp) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = ThemeGold,
                        unfocusedBorderColor = Color(0xFF3B1366)
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (newPostText.isNotBlank()) {
                            viewModel.addForumPost(newPostText)
                            newPostText = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ThemeGold),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Post", color = Color(0xFF1B0630), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(posts) { post ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B0630)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(post.author, fontWeight = FontWeight.Bold, color = ThemeGold, fontSize = 14.sp)
                                Text(post.role, color = Color(0xFFC4B5DC), fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(post.content, color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { viewModel.likeForumPost(post.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Favorite, contentDescription = "Like", tint = Color(0xFFFF6584), modifier = Modifier.size(16.dp))
                                }
                                Text("${post.likes} Likes", color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(people) { person ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B0630)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(ThemeIndigo),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(person.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(person.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${person.role} • ${person.townshipOrCity}", color = ThemeGold, fontSize = 12.sp)
                                if (person.bio.isNotBlank()) {
                                    Text(person.bio, color = Color(0xFFC4B5DC), fontSize = 11.sp, maxLines = 1)
                                }
                            }
                            if (person.isMentorAvailable) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MamaTeal.copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("Mentor", color = MamaTeal, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsHubDialog(
    userProfile: UserProfile?,
    currentThemeMode: String,
    onSetThemeMode: (String) -> Unit,
    onDismiss: () -> Unit,
    onOpenRateDialog: () -> Unit,
    onOpenFeedbackDialog: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTermsOfService: () -> Unit,
    onOpenShowcase: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onOpenEditProfile: () -> Unit,
    onToggleDataSaving: (Boolean) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF1B0630),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3B1366)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Settings & Preferences ⚙️",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = Color.White,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                SettingsItem(Icons.Default.Person, "Edit Learner Profile", userProfile?.name ?: "Learner", onOpenEditProfile)
                SettingsItem(Icons.Default.Language, "Change Language", "12 Official SA Languages", onOpenLanguagePicker)
                SettingsItem(Icons.Default.Star, "Rate KodeMamas", "Share your feedback", onOpenRateDialog)
                SettingsItem(Icons.Default.Feedback, "Send Message / Bug Report", "Direct to developers", onOpenFeedbackDialog)
                SettingsItem(Icons.Default.Info, "About & Mission", "Solo Founder & Vision", onOpenShowcase)
                SettingsItem(Icons.Default.PrivacyTip, "Privacy Policy", "Data protection & zero ads", onOpenPrivacyPolicy)
                SettingsItem(Icons.Default.Description, "Terms of Service", "Educational license", onOpenTermsOfService)

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Data Saver Mode", color = Color.White, fontSize = 14.sp)
                    Switch(
                        checked = userProfile?.dataSavingMode == true,
                        onCheckedChange = { onToggleDataSaving(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = ThemeGold)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = ThemeGold, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = Color(0xFFC4B5DC), fontSize = 11.sp)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
    }
}

@Composable
fun RateAppDialog(
    initialRating: Int,
    onDismiss: () -> Unit,
    onSubmit: (Int, String) -> Unit
) {
    var rating by remember { mutableIntStateOf(initialRating.coerceAtLeast(5)) }
    var comment by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF1B0630),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Rate KodeMamas ⭐", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                Row {
                    for (i in 1..5) {
                        IconButton(onClick = { rating = i }) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = "$i Stars",
                                tint = if (i <= rating) ThemeGold else Color.Gray,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    placeholder = { Text("What do you love most?", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSubmit(rating, comment)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ThemeGold)
                    ) {
                        Text("Submit", color = Color(0xFF1B0630), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun UserFeedbackDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var category by remember { mutableStateOf("Bug Report") }
    var text by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF1B0630),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Send Feedback or Bug 📬", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("Describe what happened or suggestions...", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (text.isNotBlank()) {
                                onSubmit(category, text)
                            }
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ThemeGold)
                    ) {
                        Text("Send", color = Color(0xFF1B0630), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PrivacyPolicyDialog(
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF1B0630),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Privacy Policy 🔒", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "KodeMamas is strictly built for accessible education across South Africa.\n\n" +
                            "• Zero advertisement tracking.\n" +
                            "• Offline-First: All lesson data & progress remain locally on your device.\n" +
                            "• Cloud data is encrypted and used only for your learner profile & mentor connections.\n" +
                            "• Compliant with POPIA (Protection of Personal Information Act).",
                    color = Color.LightGray,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = ThemeGold),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Got It", color = Color(0xFF1B0630), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun TermsOfServiceDialog(
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF1B0630),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Terms of Service 📜", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "By using KodeMamas, you agree to:\n\n" +
                            "1. Use learning resources respectfully and collaboratively.\n" +
                            "2. Foster an encouraging, welcoming community for South African women and youth.\n" +
                            "3. Code creations and projects built in the IDE are 100% owned by you.",
                    color = Color.LightGray,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = ThemeGold),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Close", color = Color(0xFF1B0630), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PlayStoreShowcaseDialog(
    onDismiss: () -> Unit,
    onNavigateToTab: (String) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF1B0630),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Meet Founder Nokwazi 🌟", fontWeight = FontWeight.Black, fontSize = 18.sp, color = ThemeGold)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Founded by Nokwazi Nobuhle Xaba, studying IT & Computer Science in Bloemfontein.\n\n" +
                            "KodeMamas was created to eliminate the English language barrier in technology and bring interactive, offline-ready coding education to mothers, girls, and township communities across South Africa.",
                    color = Color.White,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = ThemeGold)
                ) {
                    Text("Siyabonga! (Close)", color = Color(0xFF1B0630), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SubscriptionPlansDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF1B0630),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Mentorship & Graduate Hub 👑", fontWeight = FontWeight.Black, fontSize = 18.sp, color = ThemeGold)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Unlock 1-on-1 mentorship, CV and job readiness reviews, and career guidance with senior engineers across South Africa.",
                    color = Color.White,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        viewModel.claimPremiumUpgrade()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ThemeGold)
                ) {
                    Text("Activate Full Access", color = Color(0xFF1B0630), fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onDismiss) {
                    Text("Maybe Later", color = Color.Gray)
                }
            }
        }
    }
}
