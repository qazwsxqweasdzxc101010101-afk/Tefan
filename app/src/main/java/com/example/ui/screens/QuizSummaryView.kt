package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.ClassMember
import com.example.model.QuizPhase
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.DedicationCreditCard
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBg
import com.example.ui.theme.MangoMarigold
import com.example.ui.theme.MangoMarigoldBright
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedBg
import kotlin.math.sin

@Composable
fun QuizSummaryView(
    summary: QuizPhase.Summary,
    selectedMember: ClassMember,
    onPlayAgain: () -> Unit,
    onGoToClassroom: () -> Unit,
    onChangeCharacter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accuracy = if (summary.totalCount > 0) {
        (summary.correctCount * 100) / summary.totalCount
    } else {
        0
    }
    val starsEarned = when {
        accuracy >= 80 -> 3
        accuracy >= 50 -> 2
        else -> 1
    }
    val resultMessage = when (starsEarned) {
        3 -> "ยอดเยี่ยมระดับแชมป์ ป.6/1!"
        2 -> "เก่งมากเลย อีกนิดเดียวจะเต็มร้อยแล้ว!"
        else -> "พยายามได้ดีมาก มาลองลุยกันอีกรอบนะ!"
    }

    var showReview by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Gentle celebratory confetti canvas behind the top trophy
        if (starsEarned >= 2) {
            ConfettiOverlay(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (summary.isNewRecord) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MangoMarigoldBright,
                    shadowElevation = 4.dp,
                    modifier = Modifier.testTag("new_record_badge"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFF3E2400),
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.quiz_new_record),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF3E2400),
                        )
                    }
                }
            }

            // Trophy illustration
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_quiz_trophy_1798099002269)
            } else {
                null
            }
            Surface(
                modifier = Modifier
                    .size(172.dp)
                    .clip(CircleShape),
                shape = CircleShape,
                color = Color(0xFFFFFBF2),
                border = BorderStroke(3.dp, MangoMarigoldBright.copy(alpha = 0.7f)),
                shadowElevation = 6.dp,
            ) {
                AsyncImage(
                    model = R.drawable.img_quiz_trophy_1798099002269,
                    contentDescription = stringResource(R.string.cd_quiz_trophy),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Star Rating
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { idx ->
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (idx < starsEarned) MangoMarigold else MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }

            Text(
                text = stringResource(R.string.quiz_result_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )

            // Big Score Display Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiz_summary_score_card"),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 4.dp,
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 20.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "คะแนนรอบนี้ (${summary.subject.label})",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.88f),
                    )
                    Text(
                        text = "${summary.score}",
                        style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                        color = MangoMarigoldBright,
                    )
                    Text(
                        text = resultMessage,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Metrics Breakdown
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SummaryStatTile(
                    label = stringResource(R.string.quiz_correct_label),
                    value = "${summary.correctCount}/${summary.totalCount}",
                    modifier = Modifier.weight(1f),
                )
                SummaryStatTile(
                    label = stringResource(R.string.quiz_accuracy_label),
                    value = "$accuracy%",
                    modifier = Modifier.weight(1f),
                )
                SummaryStatTile(
                    label = stringResource(R.string.quiz_best_streak_label),
                    value = "x${summary.bestStreak}",
                    modifier = Modifier.weight(1f),
                )
            }

            // Selected character cheering card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = selectedMember.bgTint.copy(alpha = 0.88f),
                border = BorderStroke(1.5.dp, selectedMember.primaryColor.copy(alpha = 0.5f)),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CharacterAvatar(
                        member = selectedMember,
                        size = 56.dp,
                        borderWidth = 2.5.dp,
                        borderColor = selectedMember.primaryColor,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedMember.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF1D2622),
                        )
                        Text(
                            text = "\"${selectedMember.quizCheer}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF2F3A35),
                        )
                    }
                }
            }

            // Prominent Credit Card: 'ให้ ป. 6/1 by Tefan'
            DedicationCreditCard(
                subtitle = stringResource(R.string.quiz_credit_subtitle),
                modifier = Modifier.testTag("quiz_summary_credit_card"),
            )

            // Action Buttons
            Button(
                onClick = onPlayAgain,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("play_again_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Replay,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.btn_play_again),
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(
                    onClick = onGoToClassroom,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("summary_back_classroom_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "ห้องเรียน", maxLines = 1)
                }

                OutlinedButton(
                    onClick = onChangeCharacter,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("summary_change_char_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = stringResource(R.string.btn_change_character), maxLines = 1)
                }
            }

            // Expandable Answer Review
            Surface(
                onClick = { showReview = !showReview },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("toggle_review_button"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.quiz_review_title) + " (${summary.totalCount} ข้อ)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Icon(
                        imageVector = if (showReview) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = stringResource(R.string.cd_toggle_review),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            AnimatedVisibility(visible = showReview) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    summary.records.forEachIndexed { index, record ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = if (record.isCorrect) CorrectGreenBg else WrongRedBg,
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = if (record.isCorrect) {
                                            Icons.Rounded.CheckCircle
                                        } else {
                                            Icons.Rounded.Cancel
                                        },
                                        contentDescription = null,
                                        tint = if (record.isCorrect) CorrectGreen else WrongRed,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = "${index + 1}. ${record.question.question}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color(0xFF1D2622),
                                    )
                                }
                                Text(
                                    text = "คำตอบที่ถูก: ${record.question.choices[record.question.correctIndex]}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = CorrectGreen,
                                )
                                Text(
                                    text = record.question.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF3A4440),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SummaryStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ConfettiOverlay(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "confetti")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "confetti_phase",
    )

    val colors = remember {
        listOf(
            Color(0xFFFBBF24),
            Color(0xFF1B6B5A),
            Color(0xFFD9534F),
            Color(0xFF2980B9),
            Color(0xFF7B4DA8),
            Color(0xFF3A9142),
        )
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        for (i in 0 until 22) {
            val seedX = ((i * 73) % 100) / 100f
            val baseOffset = (i * 0.13f) % 1f
            val y = ((phase + baseOffset) % 1f) * h
            val x = w * seedX + sin((phase * 6.28f + i).toDouble()).toFloat() * 14f
            drawCircle(
                color = colors[i % colors.size].copy(alpha = (1f - (y / h)).coerceIn(0.15f, 0.75f)),
                radius = (4 + (i % 4) * 1.5f).dp.toPx(),
                center = Offset(x, y),
            )
        }
    }
}
