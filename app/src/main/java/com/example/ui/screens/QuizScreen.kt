package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ClassRepository
import com.example.model.ClassMember
import com.example.model.QuizPhase
import com.example.model.QuizSubject
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.DedicationRibbon
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBg
import com.example.ui.theme.MangoMarigold
import com.example.ui.theme.MangoMarigoldBright
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedBg

private val ChoiceLabels = listOf("ก", "ข", "ค", "ง")

@Composable
fun QuizScreen(
    phase: QuizPhase,
    selectedSubject: QuizSubject,
    selectedMember: ClassMember,
    highScore: Int,
    totalGamesPlayed: Int,
    onSelectSubject: (QuizSubject) -> Unit,
    onStartQuiz: (QuizSubject) -> Unit,
    onSubmitAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onReturnToLobby: () -> Unit,
    onGoToClassroom: () -> Unit,
    onChangeCharacter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Allow hardware back inside active quiz or summary to return to lobby cleanly
    BackHandler(enabled = phase !is QuizPhase.Lobby) {
        onReturnToLobby()
    }

    when (phase) {
        is QuizPhase.Lobby -> QuizLobbyView(
            selectedSubject = selectedSubject,
            selectedMember = selectedMember,
            highScore = highScore,
            totalGamesPlayed = totalGamesPlayed,
            onSelectSubject = onSelectSubject,
            onStartQuiz = { onStartQuiz(selectedSubject) },
            modifier = modifier,
        )

        is QuizPhase.Playing -> QuizPlayingView(
            playing = phase,
            selectedMember = selectedMember,
            onSubmitAnswer = onSubmitAnswer,
            onNextQuestion = onNextQuestion,
            modifier = modifier,
        )

        is QuizPhase.Summary -> QuizSummaryView(
            summary = phase,
            selectedMember = selectedMember,
            onPlayAgain = { onStartQuiz(phase.subject) },
            onGoToClassroom = onGoToClassroom,
            onChangeCharacter = onChangeCharacter,
            modifier = modifier,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuizLobbyView(
    selectedSubject: QuizSubject,
    selectedMember: ClassMember,
    highScore: Int,
    totalGamesPlayed: Int,
    onSelectSubject: (QuizSubject) -> Unit,
    onStartQuiz: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DedicationRibbon(text = ClassRepository.DEDICATION_TEXT)

            // Inviting Quiz Header Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 5.dp,
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .background(MangoMarigoldBright, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Quiz,
                            contentDescription = null,
                            tint = Color(0xFF3E2400),
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    Text(
                        text = stringResource(R.string.quiz_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "ท้าทายความรู้ 4 วิชาหลัก วิทยาศาสตร์ • สังคมฯ • คณิต • ไทย-อังกฤษ\nตอบถูกติดกันได้โบนัสคอมโบ +5 คะแนน!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Player & High Score Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    color = selectedMember.bgTint.copy(alpha = 0.85f),
                    border = BorderStroke(1.5.dp, selectedMember.primaryColor.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CharacterAvatar(
                            member = selectedMember,
                            size = 48.dp,
                            borderWidth = 2.dp,
                            borderColor = selectedMember.primaryColor,
                        )
                        Column {
                            Text(
                                text = "ผู้เข้าแข่งขัน",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF47524E),
                            )
                            Text(
                                text = selectedMember.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF1D2622),
                                maxLines = 1,
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color.White.copy(alpha = 0.85f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = MangoMarigold,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.quiz_best_score),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Text(
                                text = "$highScore แต้ม",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Topic selector
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.quiz_select_topic),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        QuizSubject.entries.forEach { subject ->
                            val countText = if (subject == QuizSubject.ALL) "10 ข้อ" else "5 ข้อ"
                            FilterChip(
                                selected = subject == selectedSubject,
                                onClick = { onSelectSubject(subject) },
                                label = {
                                    Text(
                                        text = "${subject.label} ($countText)",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                ),
                                modifier = Modifier.testTag("quiz_subject_${subject.name.lowercase()}"),
                            )
                        }
                    }
                    if (totalGamesPlayed > 0) {
                        Text(
                            text = "เล่นไปแล้วทั้งหมด $totalGamesPlayed รอบ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Button(
                onClick = onStartQuiz,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("start_quiz_play_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "เริ่มตอบคำถาม!",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Composable
private fun QuizPlayingView(
    playing: QuizPhase.Playing,
    selectedMember: ClassMember,
    onSubmitAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val question = playing.questions[playing.currentIndex]
    val answered = playing.selectedChoiceIndex != null
    val isLastQuestion = playing.currentIndex == playing.questions.lastIndex
    val progress = (playing.currentIndex + 1f) / playing.questions.size.toFloat()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Live Scoreboard Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = stringResource(
                            R.string.quiz_question_progress,
                            playing.currentIndex + 1,
                            playing.questions.size,
                        ),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (playing.streak >= 2) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "x${playing.streak}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = MangoMarigold,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "${playing.score}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
            )

            // Question Card with cheering character
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiz_question_card"),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 3.dp,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        ) {
                            Text(
                                text = question.subject.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            )
                        }
                        CharacterAvatar(
                            member = selectedMember,
                            size = 42.dp,
                            borderWidth = 2.dp,
                            borderColor = selectedMember.primaryColor,
                        )
                    }

                    Text(
                        text = question.question,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // 4 Choice Buttons
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                question.choices.forEachIndexed { idx, choice ->
                    val isSelected = playing.selectedChoiceIndex == idx
                    val isCorrectChoice = idx == question.correctIndex

                    val bgColor = when {
                        !answered -> MaterialTheme.colorScheme.surface
                        isCorrectChoice -> CorrectGreenBg
                        isSelected && !isCorrectChoice -> WrongRedBg
                        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                    }
                    val borderColor = when {
                        !answered -> MaterialTheme.colorScheme.outlineVariant
                        isCorrectChoice -> CorrectGreen
                        isSelected && !isCorrectChoice -> WrongRed
                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    }
                    val badgeBg = when {
                        !answered -> MaterialTheme.colorScheme.primaryContainer
                        isCorrectChoice -> CorrectGreen
                        isSelected && !isCorrectChoice -> WrongRed
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    val badgeText = when {
                        !answered -> MaterialTheme.colorScheme.onPrimaryContainer
                        isCorrectChoice || isSelected -> Color.White
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Surface(
                        onClick = { if (!answered) onSubmitAnswer(idx) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_choice_$idx"),
                        shape = RoundedCornerShape(18.dp),
                        color = bgColor,
                        border = BorderStroke(if (answered && (isCorrectChoice || isSelected)) 2.dp else 1.dp, borderColor),
                        shadowElevation = if (!answered) 1.dp else 0.dp,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(badgeBg, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = ChoiceLabels[idx],
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = badgeText,
                                )
                            }
                            Text(
                                text = choice,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (answered && (isCorrectChoice || isSelected)) {
                                    Color(0xFF1D2622)
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.weight(1f),
                            )
                            if (answered && isCorrectChoice) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "ถูกต้อง",
                                    tint = CorrectGreen,
                                    modifier = Modifier.size(22.dp),
                                )
                            } else if (answered && isSelected && !isCorrectChoice) {
                                Icon(
                                    imageVector = Icons.Rounded.Cancel,
                                    contentDescription = "ยังไม่ถูก",
                                    tint = WrongRed,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Explanation & Next Button
            AnimatedVisibility(
                visible = answered,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 }),
            ) {
                val gotItRight = playing.selectedChoiceIndex == question.correctIndex
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = if (gotItRight) CorrectGreenBg else WrongRedBg,
                        border = BorderStroke(1.5.dp, if (gotItRight) CorrectGreen else WrongRed),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = if (gotItRight) {
                                    "ถูกต้อง! +${playing.lastPointsEarned} คะแนน" +
                                        if (playing.streak >= 2) " (คอมโบ x${playing.streak}!)" else ""
                                } else {
                                    "เสียดายจัง คำตอบที่ถูกคือ \"${question.choices[question.correctIndex]}\""
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (gotItRight) CorrectGreen else WrongRed,
                            )
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF26302C),
                            )
                        }
                    }

                    Button(
                        onClick = onNextQuestion,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("quiz_next_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    ) {
                        Text(
                            text = if (isLastQuestion) {
                                stringResource(R.string.btn_see_results)
                            } else {
                                stringResource(R.string.btn_next_question)
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}
