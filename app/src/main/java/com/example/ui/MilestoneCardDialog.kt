package com.example.ui

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.data.Language
import com.example.ui.theme.Localization
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import android.graphics.Color as AndroidColor

data class LessonMilestone(
    val lessonId: String,
    val category: String,
    val conceptEnglish: String,
    val langCode: String,
    val xpEarned: Int = 50,
    val quizScore: Int = 0,
    val totalQuizzes: Int = 0,
    val completedLessonsTotal: Int = 1,
    val completedAtMillis: Long = System.currentTimeMillis()
)

@Composable
fun MilestoneCardDialog(
    milestone: LessonMilestone,
    learnerName: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var isSharing by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(milestone.lessonId) {
        visible = true
    }

    val safeName = learnerName.ifBlank { "Nokwazi Nobuhle Xaba" }
    val language = remember(milestone.langCode) { Language.fromCode(milestone.langCode) }
    val languageName = language.displayName
    val localizedConcept = remember(milestone.lessonId, milestone.langCode) {
        Localization.getLessonTitle(milestone.lessonId, milestone.langCode)
            .ifBlank { milestone.conceptEnglish }
    }
    val localizedSubtitle = remember(milestone.lessonId, milestone.langCode) {
        Localization.getLessonSubtitle(milestone.lessonId, milestone.langCode)
    }
    val localizedCategory = remember(milestone.category, milestone.langCode) {
        Localization.getCategoryName(milestone.category, milestone.langCode)
    }
    val milestoneHeadline = remember(safeName, localizedConcept, languageName, milestone.langCode) {
        Localization.getMilestoneHeadline(
            learnerName = safeName,
            concept = localizedConcept,
            languageName = languageName,
            lang = milestone.langCode
        )
    }
    val milestoneBadge = remember(milestone.langCode) {
        Localization.getMilestoneBadgeText(milestone.langCode)
    }
    val footerTagline = remember(milestone.langCode) {
        Localization.getMilestoneFooterTagline(milestone.langCode)
    }
    val shareButtonLabel = remember(milestone.langCode) {
        Localization.getShareStoryButtonText(milestone.langCode)
    }
    val playStoreLinkCue = remember(context.packageName) {
        "play.google.com/store/apps/details?id=${context.packageName}"
    }
    val shareCaption = remember(milestoneHeadline, footerTagline, playStoreLinkCue) {
        "$milestoneHeadline\n$footerTagline • KodeMamas\n▶ Google Play: https://$playStoreLinkCue"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.84f))
                .padding(horizontal = 16.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn() + scaleIn(
                    initialScale = 0.93f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 400.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top close affordance (48dp touch target)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = Localization.translate("congrats", milestone.langCode),
                            color = Color(0xFFFDE68A),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_milestone_dialog_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = Localization.translate("close", milestone.langCode),
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Exact 9:16 Vertical Milestone Card (Story / Status format)
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        val cardMaxWidth = maxWidth.coerceAtMost(330.dp)
                        MilestoneStoryCard9x16(
                            learnerName = safeName,
                            languageName = languageName,
                            categoryLabel = localizedCategory,
                            conceptTitle = localizedConcept,
                            conceptSubtitle = localizedSubtitle,
                            headlineStatement = milestoneHeadline,
                            badgeLabel = milestoneBadge,
                            xpEarned = milestone.xpEarned,
                            footerTagline = footerTagline,
                            playStoreLinkCue = playStoreLinkCue,
                            modifier = Modifier
                                .width(cardMaxWidth)
                                .aspectRatio(9f / 16f)
                                .testTag("milestone_card_9x16")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Share to WhatsApp Status / TikTok / Instagram Stories CTA (generates real 1080x1920 PNG)
                    Button(
                        onClick = {
                            if (!isSharing) {
                                isSharing = true
                                scope.launch {
                                    val launched = shareMilestoneStoryCard(
                                        context = context,
                                        lessonId = milestone.lessonId,
                                        learnerName = safeName,
                                        languageName = languageName,
                                        categoryLabel = localizedCategory,
                                        conceptTitle = localizedConcept,
                                        conceptSubtitle = localizedSubtitle,
                                        headlineStatement = milestoneHeadline,
                                        badgeLabel = milestoneBadge,
                                        xpEarned = milestone.xpEarned,
                                        footerTagline = footerTagline,
                                        playStoreLinkCue = playStoreLinkCue,
                                        shareCaption = shareCaption
                                    )
                                    isSharing = false
                                    if (!launched) {
                                        Toast.makeText(
                                            context,
                                            "Could not open share menu on this device.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .testTag("share_milestone_story_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFF7C22CE),
                                            Color(0xFFE02885),
                                            Color(0xFFFBBF24)
                                        )
                                    )
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (isSharing) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.Share,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                AutoFitText(
                                    text = shareButtonLabel,
                                    color = Color.White,
                                    maxFontSize = 13.5.sp,
                                    minFontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Secondary Row: Copy Caption + Done/Continue (all >= 48dp touch targets)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(shareCaption))
                                Toast.makeText(
                                    context,
                                    "Milestone caption copied!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFF3B1366)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFDE68A)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("copy_milestone_caption_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            AutoFitText(
                                text = Localization.translate("copy_code", milestone.langCode)
                                    .replace("Code", "Text")
                                    .ifBlank { "Copy" },
                                color = Color(0xFFFDE68A),
                                maxFontSize = 12.sp,
                                minFontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1B0630),
                                contentColor = Color.White
                            ),
                            border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("milestone_done_button")
                        ) {
                            AutoFitText(
                                text = Localization.translate("continue_lesson", milestone.langCode),
                                color = Color.White,
                                maxFontSize = 13.sp,
                                minFontSize = 10.sp,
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

/**
 * Clean 9:16 vertical completion / milestone card tailored for WhatsApp Status, TikTok & Instagram Stories.
 * Respects vertical story safe zones at the top & bottom while showcasing learner name, chosen SA language,
 * finished concept, subtle KodeMamas branding, and Play Store / link cue.
 */
@Composable
fun MilestoneStoryCard9x16(
    learnerName: String,
    languageName: String,
    categoryLabel: String,
    conceptTitle: String,
    conceptSubtitle: String,
    headlineStatement: String,
    badgeLabel: String,
    xpEarned: Int,
    footerTagline: String,
    playStoreLinkCue: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xFFFBBF24).copy(alpha = 0.7f),
                        Color(0xFFFA4D89).copy(alpha = 0.45f),
                        Color(0xFF7C22CE).copy(alpha = 0.65f)
                    )
                ),
                shape = RoundedCornerShape(26.dp)
            ),
        shape = RoundedCornerShape(26.dp),
        color = Color(0xFF0C0219)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF190633),
                            Color(0xFF0F0322),
                            Color(0xFF16042B),
                            Color(0xFF090114)
                        )
                    )
                )
                .drawBehind {
                    // Subtle warm glow behind the central crest
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF7C22CE).copy(alpha = 0.34f),
                                Color(0xFFE02885).copy(alpha = 0.12f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.34f),
                            radius = size.width * 0.72f
                        ),
                        radius = size.width * 0.72f,
                        center = Offset(size.width * 0.5f, size.height * 0.34f)
                    )
                    // Subtle architectural rings for depth
                    drawCircle(
                        color = Color(0xFFFBBF24).copy(alpha = 0.08f),
                        radius = size.width * 0.44f,
                        center = Offset(size.width * 0.5f, size.height * 0.33f),
                        style = Stroke(width = 2f)
                    )
                    drawCircle(
                        color = Color(0xFFFA4D89).copy(alpha = 0.06f),
                        radius = size.width * 0.62f,
                        center = Offset(size.width * 0.5f, size.height * 0.33f),
                        style = Stroke(width = 1.5f)
                    )
                }
                // Story-safe top & bottom padding so social app overlays never clip text
                .padding(horizontal = 20.dp, vertical = 22.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. TOP SAFE BAR: SA Language Flag Pill & XP Reward
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF240944),
                        border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(text = "🇿🇦", fontSize = 11.sp)
                            Text(
                                text = languageName,
                                color = Color(0xFFFDE68A),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF10B981).copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "+$xpEarned XP",
                            color = Color(0xFF6EE7B7),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // 2. CENTER ACHIEVEMENT HERO
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Glowing Emblem Crest
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFFFBBF24), Color(0xFFE02885), Color(0xFF7C22CE))
                                )
                            )
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1D0736)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = badgeLabel.uppercase(),
                        color = Color(0xFFFBBF24),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.6.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Explicit milestone headline: e.g., "Nokwazi Nobuhle Xaba finished Intro to HTML in isiZulu"
                    AutoFitText(
                        text = headlineStatement,
                        color = Color.White,
                        maxFontSize = 20.sp,
                        minFontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Concept Spotlight Card inside poster
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF1E0838).copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF7C22CE).copy(alpha = 0.35f)
                            ) {
                                Text(
                                    text = categoryLabel.uppercase(),
                                    color = Color(0xFFE9D5FF),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            AutoFitText(
                                text = conceptTitle,
                                color = Color(0xFFFDE68A),
                                maxFontSize = 15.sp,
                                minFontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )

                            if (conceptSubtitle.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = conceptSubtitle,
                                    color = Color(0xFFC4B5DC),
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "👤 $learnerName  •  🇿🇦 $languageName",
                                color = Color(0xFF93E8C8),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // 3. SUBTLE KODEMAMAS FOOTER & PLAY STORE / LINK CUE (Walking Billboard)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = Color(0xFFFBBF24).copy(alpha = 0.22f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF7C22CE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "</>",
                                color = Color(0xFFFBBF24),
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "KodeMamas",
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = footerTagline,
                        color = Color(0xFFC4B5DC).copy(alpha = 0.85f),
                        fontSize = 9.5.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(7.dp))

                    // Subtle Play Store & Link Cue Pill
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color(0xFF6EE7B7),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Google Play • Search \"KodeMamas\"",
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = playStoreLinkCue,
                        color = Color(0xFFFDE68A).copy(alpha = 0.68f),
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Generates a crisp 1080x1920 (9:16) PNG image of the Milestone Card in cache/milestones
 * and opens Android's system Share Sheet so users can repost to WhatsApp Status, TikTok, or Instagram Stories.
 */
private suspend fun shareMilestoneStoryCard(
    context: Context,
    lessonId: String,
    learnerName: String,
    languageName: String,
    categoryLabel: String,
    conceptTitle: String,
    conceptSubtitle: String,
    headlineStatement: String,
    badgeLabel: String,
    xpEarned: Int,
    footerTagline: String,
    playStoreLinkCue: String,
    shareCaption: String
): Boolean {
    return try {
        val shareUri = withContext(Dispatchers.Default) {
            val bitmap = renderMilestoneCardBitmap(
                learnerName = learnerName,
                languageName = languageName,
                categoryLabel = categoryLabel,
                conceptTitle = conceptTitle,
                conceptSubtitle = conceptSubtitle,
                headlineStatement = headlineStatement,
                badgeLabel = badgeLabel,
                xpEarned = xpEarned,
                footerTagline = footerTagline,
                playStoreLinkCue = playStoreLinkCue
            )
            val dir = File(context.cacheDir, "milestones").apply { mkdirs() }
            val safeId = lessonId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val file = File(dir, "kodemamas_milestone_${safeId}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bitmap.recycle()
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, shareUri)
            putExtra(Intent.EXTRA_TEXT, shareCaption)
            clipData = ClipData.newUri(context.contentResolver, "KodeMamas Milestone Card", shareUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(sendIntent, "Share 9:16 Milestone Card")
        context.startActivity(chooser)
        true
    } catch (_: Exception) {
        false
    }
}

/**
 * Draws a razor-sharp 1080x1920 (exact 9:16) milestone poster matching MilestoneStoryCard9x16.
 */
private fun renderMilestoneCardBitmap(
    learnerName: String,
    languageName: String,
    categoryLabel: String,
    conceptTitle: String,
    conceptSubtitle: String,
    headlineStatement: String,
    badgeLabel: String,
    xpEarned: Int,
    footerTagline: String,
    playStoreLinkCue: String
): Bitmap {
    val width = 1080
    val height = 1920
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    // Background vertical gradient
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            intArrayOf(
                AndroidColor.parseColor("#190633"),
                AndroidColor.parseColor("#0F0322"),
                AndroidColor.parseColor("#16042B"),
                AndroidColor.parseColor("#090114")
            ),
            null,
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    // Subtle radial spotlight behind center crest
    val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            width * 0.5f, height * 0.34f, width * 0.72f,
            intArrayOf(
                AndroidColor.argb(90, 124, 34, 206),
                AndroidColor.argb(35, 224, 40, 133),
                AndroidColor.TRANSPARENT
            ),
            null,
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawCircle(width * 0.5f, height * 0.34f, width * 0.72f, glowPaint)

    // Decorative orbital rings
    val ringPaint1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = AndroidColor.argb(24, 251, 191, 36)
    }
    canvas.drawCircle(width * 0.5f, height * 0.33f, width * 0.43f, ringPaint1)
    val ringPaint2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        color = AndroidColor.argb(18, 250, 77, 137)
    }
    canvas.drawCircle(width * 0.5f, height * 0.33f, width * 0.60f, ringPaint2)

    val marginX = 76f
    val topY = 120f

    // Top language pill
    val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#240944")
    }
    val pillStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
        color = AndroidColor.argb(130, 251, 191, 36)
    }
    val langLabel = "🇿🇦 $languageName"
    val pillTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#FDE68A")
        textSize = 34f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val langPillW = (pillTextPaint.measureText(langLabel) + 64f).coerceAtMost(width * 0.56f)
    val langRect = RectF(marginX, topY, marginX + langPillW, topY + 68f)
    canvas.drawRoundRect(langRect, 34f, 34f, pillPaint)
    canvas.drawRoundRect(langRect, 34f, 34f, pillStroke)
    canvas.drawText(langLabel, marginX + 32f, topY + 46f, pillTextPaint)

    // Top XP pill
    val xpText = "+$xpEarned XP"
    val xpTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#6EE7B7")
        textSize = 34f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val xpPillW = xpTextPaint.measureText(xpText) + 60f
    val xpRect = RectF(width - marginX - xpPillW, topY, width - marginX, topY + 68f)
    val xpBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.argb(42, 16, 185, 129) }
    val xpStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
        color = AndroidColor.argb(145, 16, 185, 129)
    }
    canvas.drawRoundRect(xpRect, 34f, 34f, xpBgPaint)
    canvas.drawRoundRect(xpRect, 34f, 34f, xpStrokePaint)
    canvas.drawText(xpText, xpRect.left + 30f, topY + 46f, xpTextPaint)

    // Center crest circle
    val crestCenterX = width * 0.5f
    val crestCenterY = 420f
    val crestOuterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            crestCenterX - 96f, crestCenterY - 96f,
            crestCenterX + 96f, crestCenterY + 96f,
            intArrayOf(
                AndroidColor.parseColor("#FBBF24"),
                AndroidColor.parseColor("#E02885"),
                AndroidColor.parseColor("#7C22CE")
            ),
            null,
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawCircle(crestCenterX, crestCenterY, 96f, crestOuterPaint)
    val crestInnerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#1D0736")
    }
    canvas.drawCircle(crestCenterX, crestCenterY, 88f, crestInnerPaint)

    // Crisp vector checkmark inside crest
    val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#FBBF24")
        style = Paint.Style.STROKE
        strokeWidth = 14f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    val checkPath = android.graphics.Path().apply {
        moveTo(crestCenterX - 36f, crestCenterY + 2f)
        lineTo(crestCenterX - 8f, crestCenterY + 30f)
        lineTo(crestCenterX + 40f, crestCenterY - 26f)
    }
    canvas.drawPath(checkPath, checkPaint)

    // Badge text
    val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#FBBF24")
        textSize = 32f
        letterSpacing = 0.14f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText(badgeLabel.uppercase(), crestCenterX, 580f, badgePaint)

    // Headline statement (wrapped cleanly via StaticLayout)
    val contentWidth = (width - marginX * 2).toInt()
    val headlinePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        textSize = 62f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val headlineLayout = StaticLayout.Builder
        .obtain(headlineStatement, 0, headlineStatement.length, headlinePaint, contentWidth)
        .setAlignment(Layout.Alignment.ALIGN_CENTER)
        .setLineSpacing(10f, 1.0f)
        .setMaxLines(4)
        .build()

    val headlineTop = 630f
    canvas.save()
    canvas.translate(marginX, headlineTop)
    headlineLayout.draw(canvas)
    canvas.restore()

    // Inner spotlight card
    val spotlightTop = headlineTop + headlineLayout.height + 58f
    val spotlightPad = 42f
    val catPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#E9D5FF")
        textSize = 30f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#FDE68A")
        textSize = 46f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#C4B5DC")
        textSize = 34f
    }
    val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#93E8C8")
        textSize = 32f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    val innerW = (contentWidth - spotlightPad * 2).toInt()
    val titleLayout = StaticLayout.Builder
        .obtain(conceptTitle, 0, conceptTitle.length, titlePaint, innerW)
        .setAlignment(Layout.Alignment.ALIGN_CENTER)
        .setMaxLines(2)
        .build()
    val subLayout = StaticLayout.Builder
        .obtain(conceptSubtitle, 0, conceptSubtitle.length, subPaint, innerW)
        .setAlignment(Layout.Alignment.ALIGN_CENTER)
        .setMaxLines(2)
        .build()

    val spotlightHeight = 64f + titleLayout.height + (if (conceptSubtitle.isNotBlank()) subLayout.height + 24f else 0f) + 128f
    val spotlightRect = RectF(marginX, spotlightTop, width - marginX, spotlightTop + spotlightHeight)
    val spotlightBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.argb(230, 30, 8, 56) }
    val spotlightStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
        color = AndroidColor.argb(90, 251, 191, 36)
    }
    canvas.drawRoundRect(spotlightRect, 42f, 42f, spotlightBg)
    canvas.drawRoundRect(spotlightRect, 42f, 42f, spotlightStroke)

    // Category pill inside spotlight card
    val catUpper = categoryLabel.uppercase()
    val catW = catPaint.measureText(catUpper) + 48f
    val catRect = RectF(
        crestCenterX - catW / 2f,
        spotlightTop + 36f,
        crestCenterX + catW / 2f,
        spotlightTop + 92f
    )
    val catBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.argb(95, 124, 34, 206) }
    canvas.drawRoundRect(catRect, 20f, 20f, catBg)
    catPaint.textAlign = Paint.Align.CENTER
    canvas.drawText(catUpper, crestCenterX, catRect.top + 39f, catPaint)

    var cursorY = catRect.bottom + 30f
    canvas.save()
    canvas.translate(marginX + spotlightPad, cursorY)
    titleLayout.draw(canvas)
    canvas.restore()
    cursorY += titleLayout.height

    if (conceptSubtitle.isNotBlank()) {
        cursorY += 18f
        canvas.save()
        canvas.translate(marginX + spotlightPad, cursorY)
        subLayout.draw(canvas)
        canvas.restore()
        cursorY += subLayout.height
    }

    cursorY += 46f
    metaPaint.textAlign = Paint.Align.CENTER
    canvas.drawText("👤 $learnerName  •  🇿🇦 $languageName", crestCenterX, cursorY, metaPaint)

    // Footer + Play Store / Link Cue inside Story-safe bottom zone
    val dividerY = height - 340f
    val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.argb(60, 251, 191, 36)
        strokeWidth = 2f
    }
    canvas.drawLine(marginX, dividerY, width - marginX, dividerY, dividerPaint)

    val brandTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        textSize = 42f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val brandText = "KodeMamas"
    val brandW = brandTextPaint.measureText(brandText)
    val badgeSize = 54f
    val totalBrandW = badgeSize + 18f + brandW
    val brandStartX = crestCenterX - totalBrandW / 2f
    val badgeTop = dividerY + 34f

    val logoRect = RectF(brandStartX, badgeTop, brandStartX + badgeSize, badgeTop + badgeSize)
    val logoBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor("#7C22CE") }
    canvas.drawRoundRect(logoRect, 14f, 14f, logoBg)
    val monoPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#FBBF24")
        textSize = 24f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("</>", logoRect.centerX(), logoRect.centerY() + 9f, monoPaint)
    canvas.drawText(brandText, logoRect.right + 18f, logoRect.centerY() + 14f, brandTextPaint)

    val taglinePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.argb(215, 196, 181, 220)
        textSize = 30f
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText(footerTagline, crestCenterX, badgeTop + 98f, taglinePaint)

    // Google Play Pill
    val playPillText = "▶  Google Play  •  Search \"KodeMamas\""
    val playPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        textSize = 30f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    val playW = playPaint.measureText(playPillText) + 72f
    val playTop = badgeTop + 126f
    val playRect = RectF(crestCenterX - playW / 2f, playTop, crestCenterX + playW / 2f, playTop + 62f)
    val playBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.argb(24, 255, 255, 255) }
    val playStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        color = AndroidColor.argb(50, 255, 255, 255)
    }
    canvas.drawRoundRect(playRect, 31f, 31f, playBg)
    canvas.drawRoundRect(playRect, 31f, 31f, playStroke)
    canvas.drawText(playPillText, crestCenterX, playTop + 42f, playPaint)

    // Subtle link cue at very bottom
    val linkPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.argb(180, 253, 230, 138)
        textSize = 23f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText(playStoreLinkCue, crestCenterX, playRect.bottom + 40f, linkPaint)

    return bitmap
}
