package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ClassRepository
import com.example.model.ClassMember
import com.example.model.ClassroomHotspot
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.DedicationRibbon
import com.example.ui.theme.MangoMarigoldBright
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ClassroomExploreScreen(
    selectedMember: ClassMember,
    members: List<ClassMember>,
    hotspots: List<ClassroomHotspot>,
    activeHotspot: ClassroomHotspot,
    exploredIds: Set<String>,
    onTapHotspot: (ClassroomHotspot) -> Unit,
    onSelectMember: (ClassMember) -> Unit,
    onStartQuiz: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val verticalScroll = rememberScrollState()
    val panScroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val sceneWidthDp = 760.dp
    val sceneHeightDp = 428.dp // exact ~16:9 ratio for img_classroom_scene
    val sceneWidthPx = with(density) { sceneWidthDp.toPx() }

    val allExplored = exploredIds.size >= hotspots.size

    // Smoothly auto-pan the panoramic camera when user selects a hotspot
    LaunchedEffect(activeHotspot.id) {
        val targetCenterPx = activeHotspot.normalizedX * sceneWidthPx
        val viewportHalfPx = panScroll.viewportSize / 2f
        val desiredScroll = (targetCenterPx - viewportHalfPx)
            .roundToInt()
            .coerceIn(0, panScroll.maxValue)
        if (panScroll.maxValue > 0) {
            panScroll.animateScrollTo(desiredScroll, tween(durationMillis = 480, easing = FastOutSlowInEasing))
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 900.dp)
                .verticalScroll(verticalScroll)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Prominent Top Welcome Bar with 'ให้ ป. 6/1 by Tefan'
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DedicationRibbon(text = ClassRepository.DEDICATION_TEXT)

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (allExplored) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = if (allExplored) Icons.Rounded.Star else Icons.Rounded.Explore,
                                contentDescription = null,
                                tint = if (allExplored) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stringResource(
                                    R.string.classroom_progress_format,
                                    exploredIds.size,
                                    hotspots.size,
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (allExplored) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                            )
                        }
                    }
                }

                Text(
                    text = if (allExplored) {
                        stringResource(R.string.classroom_all_found)
                    } else {
                        stringResource(R.string.classroom_hint_pan)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Panoramic Interactive Classroom Scene
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .testTag("classroom_scene_container"),
                shape = RoundedCornerShape(26.dp),
                shadowElevation = 6.dp,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_classroom_scene_1798099003582)
                    } else {
                        null
                    }

                    val charX by animateFloatAsState(
                        targetValue = activeHotspot.standX,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessLow),
                        label = "char_x",
                    )
                    val charY by animateFloatAsState(
                        targetValue = activeHotspot.standY,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessLow),
                        label = "char_y",
                    )

                    val infiniteTransition = rememberInfiniteTransition(label = "scene_anim")
                    val bobDp by infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = -6f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(900, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse,
                        ),
                        label = "bob",
                    )
                    val pulseScale by infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = 1.24f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1100, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse,
                        ),
                        label = "pulse",
                    )

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(sceneHeightDp)
                            .horizontalScroll(panScroll),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(sceneWidthDp)
                                .height(sceneHeightDp),
                        ) {
                            AsyncImage(
                                model = R.drawable.img_classroom_scene_1798099003582,
                                contentDescription = stringResource(R.string.cd_classroom_panorama),
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )

                            // Subtle warm chalkboard dedication message right on the classroom chalkboard!
                            Box(
                                modifier = Modifier
                                    .offset(x = 12.dp, y = 92.dp)
                                    .rotate(-12f)
                                    .width(126.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = ClassRepository.DEDICATION_TEXT,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFFFF8DC).copy(alpha = 0.94f),
                                    textAlign = TextAlign.Center,
                                    lineHeight = 19.sp,
                                )
                            }

                            // Interactive Hotspots
                            hotspots.forEach { spot ->
                                val isExplored = spot.id in exploredIds
                                val isCurrent = spot.id == activeHotspot.id
                                val pxX = (spot.normalizedX * sceneWidthPx).roundToInt()
                                val pxY = (spot.normalizedY * with(density) { sceneHeightDp.toPx() }).roundToInt()

                                Box(
                                    modifier = Modifier
                                        .offset { IntOffset(pxX - 28.dp.roundToPx(), pxY - 28.dp.roundToPx()) }
                                        .size(56.dp)
                                        .testTag("hotspot_${spot.id}")
                                        .clickable { onTapHotspot(spot) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    // Pulsing halo ring
                                    if (!isExplored || isCurrent) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .scale(pulseScale)
                                                .clip(CircleShape)
                                                .background(
                                                    (if (isCurrent) MangoMarigoldBright else spot.badgeColor)
                                                        .copy(alpha = 0.30f),
                                                ),
                                        )
                                    }

                                    // Crisp pin badge
                                    Surface(
                                        modifier = Modifier.size(if (isCurrent) 42.dp else 36.dp),
                                        shape = CircleShape,
                                        color = if (isCurrent) spot.badgeColor else Color.White.copy(alpha = 0.94f),
                                        border = BorderStroke(
                                            width = if (isCurrent) 2.5.dp else 2.dp,
                                            color = if (isCurrent) Color.White else spot.badgeColor,
                                        ),
                                        shadowElevation = 5.dp,
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (isExplored && !isCurrent) {
                                                    Icons.Rounded.Check
                                                } else {
                                                    hotspotIcon(spot.id)
                                                },
                                                contentDescription = spot.title,
                                                tint = if (isCurrent) Color.White else spot.badgeColor,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            // Selected Character Avatar standing & greeting in the classroom!
                            val charPxX = (charX * sceneWidthPx).roundToInt()
                            val charPxY = (charY * with(density) { sceneHeightDp.toPx() }).roundToInt()

                            Column(
                                modifier = Modifier.offset {
                                    IntOffset(
                                        charPxX - 72.dp.roundToPx(),
                                        charPxY - 122.dp.roundToPx(),
                                    )
                                },
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                // Floating speech bubble
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.96f),
                                    border = BorderStroke(1.5.dp, selectedMember.primaryColor),
                                    shadowElevation = 4.dp,
                                    modifier = Modifier.widthIn(max = 148.dp),
                                ) {
                                    Text(
                                        text = "${selectedMember.name}: ${shortBubbleText(activeHotspot.id)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color(0xFF1D2622),
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier.offset(y = bobDp.dp),
                                    contentAlignment = Alignment.BottomCenter,
                                ) {
                                    CharacterAvatar(
                                        member = selectedMember,
                                        size = 64.dp,
                                        borderWidth = 3.dp,
                                        borderColor = selectedMember.primaryColor,
                                    )
                                }
                                // Soft floor shadow
                                Box(
                                    modifier = Modifier
                                        .width(44.dp)
                                        .height(8.dp)
                                        .background(
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    Color.Black.copy(alpha = 0.25f),
                                                    Color.Transparent,
                                                ),
                                            ),
                                            shape = CircleShape,
                                        ),
                                )
                            }
                        }
                    }

                    // Left / Right Quick Pan Buttons
                    if (panScroll.canScrollBackward) {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    panScroll.animateScrollTo((panScroll.value - 260).coerceAtLeast(0))
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 6.dp)
                                .testTag("pan_left_button"),
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = Color.White.copy(alpha = 0.90f),
                                contentColor = MaterialTheme.colorScheme.primary,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_pan_left),
                            )
                        }
                    }

                    if (panScroll.canScrollForward) {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    panScroll.animateScrollTo((panScroll.value + 260).coerceAtMost(panScroll.maxValue))
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 6.dp)
                                .testTag("pan_right_button"),
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = Color.White.copy(alpha = 0.90f),
                                contentColor = MaterialTheme.colorScheme.primary,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = stringResource(R.string.cd_pan_right),
                            )
                        }
                    }
                }
            }

            // Quick Hotspot Selector Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(hotspots, key = { it.id }) { spot ->
                    val isSelected = spot.id == activeHotspot.id
                    val isExplored = spot.id in exploredIds
                    FilterChip(
                        selected = isSelected,
                        onClick = { onTapHotspot(spot) },
                        label = {
                            Text(
                                text = spot.shortLabel,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (isExplored) Icons.Rounded.CheckCircle else hotspotIcon(spot.id),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = spot.badgeColor,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White,
                        ),
                        modifier = Modifier.testTag("spot_chip_${spot.id}"),
                    )
                }
            }

            // Active Discovery Detail Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("hotspot_detail_card"),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, activeHotspot.badgeColor.copy(alpha = 0.45f)),
                shadowElevation = 3.dp,
            ) {
                AnimatedContent(
                    targetState = activeHotspot,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "hotspot_detail",
                ) { spot ->
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(spot.badgeColor.copy(alpha = 0.14f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = hotspotIcon(spot.id),
                                    contentDescription = null,
                                    tint = spot.badgeColor,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = spot.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = spot.badgeColor,
                                )
                                Text(
                                    text = spot.headline,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        Text(
                            text = spot.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .padding(top = 1.dp),
                                )
                                Text(
                                    text = spot.funFact,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }

                        if (spot.opensQuizShortcut || allExplored) {
                            Button(
                                onClick = onStartQuiz,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("classroom_start_quiz_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Quiz,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = stringResource(R.string.btn_play_quiz_now))
                            }
                        }
                    }
                }
            }

            // Quick Classmate Switcher right inside the classroom
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "สลับเพื่อนเดินสำรวจห้อง ป.6/1",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(members, key = { it.id }) { member ->
                        val isCurrent = member.id == selectedMember.id
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectMember(member) }
                                .background(
                                    if (isCurrent) member.bgTint else Color.Transparent,
                                )
                                .border(
                                    width = if (isCurrent) 1.5.dp else 0.dp,
                                    color = if (isCurrent) member.primaryColor else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp),
                                )
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("classroom_avatar_switch_${member.id}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            CharacterAvatar(
                                member = member,
                                size = 46.dp,
                                borderWidth = if (isCurrent) 2.5.dp else 1.dp,
                                borderColor = if (isCurrent) member.primaryColor else member.primaryColor.copy(alpha = 0.4f),
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = member.name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isCurrent) Color(0xFF1D2622) else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun hotspotIcon(id: String): ImageVector = when (id) {
    "chalkboard" -> Icons.Rounded.AutoAwesome
    "teacher_desk" -> Icons.Rounded.School
    "window" -> Icons.Rounded.WbSunny
    "bookshelf" -> Icons.Rounded.MenuBook
    "science_globe" -> Icons.Rounded.Public
    "pride_board" -> Icons.Rounded.Star
    else -> Icons.Rounded.Explore
}

private fun shortBubbleText(id: String): String = when (id) {
    "chalkboard" -> "ยินดีต้อนรับ ป.6/1!"
    "teacher_desk" -> "แวะทักทายครูแอน!"
    "window" -> "ลมพัดเย็นสบายจัง!"
    "bookshelf" -> "มีหนังสือสนุกๆ เพียบ!"
    "science_globe" -> "โลกของเราใหญ่มาก!"
    "pride_board" -> "ภูมิใจในห้อง ป.6/1!"
    else -> "ไปสำรวจกันเลย!"
}
