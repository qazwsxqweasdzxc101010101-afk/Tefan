package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AvatarAccessory
import com.example.model.AvatarHairStyle
import com.example.model.ClassMember

/**
 * Custom storybook vector avatar drawn in Jetpack Compose Canvas so each of the 12
 * Grade 6/1 characters has a crisp, distinct, expressive portrait at any size.
 */
@Composable
fun CharacterAvatar(
    member: ClassMember,
    size: Dp = 64.dp,
    borderWidth: Dp = 2.5.dp,
    borderColor: Color = member.primaryColor,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(member.bgTint)
            .border(width = borderWidth, color = borderColor, shape = CircleShape)
            .semantics {
                contentDescription = "ตัวละคร ${member.name}"
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f

            // Subtle decorative sun dot behind character
            drawCircle(
                color = member.primaryColor.copy(alpha = 0.14f),
                radius = w * 0.40f,
                center = Offset(cx, h * 0.54f),
            )

            // Back hair layer for long / bob / twin-tails
            drawBackHair(member, w, h, cx)

            // Shoulders & Thai student / teacher outfit
            drawUniformBody(member, w, h, cx)

            // Neck
            drawRoundRect(
                color = member.skinColor,
                topLeft = Offset(cx - w * 0.085f, h * 0.62f),
                size = Size(w * 0.17f, h * 0.16f),
                cornerRadius = CornerRadius(w * 0.05f),
            )

            // Ears
            drawCircle(
                color = member.skinColor,
                radius = w * 0.075f,
                center = Offset(cx - w * 0.255f, h * 0.485f),
            )
            drawCircle(
                color = member.skinColor,
                radius = w * 0.075f,
                center = Offset(cx + w * 0.255f, h * 0.485f),
            )

            // Face
            drawOval(
                color = member.skinColor,
                topLeft = Offset(cx - w * 0.25f, h * 0.23f),
                size = Size(w * 0.50f, h * 0.46f),
            )

            // Front hair
            drawFrontHair(member, w, h, cx)

            // Cheeks
            drawOval(
                color = Color(0xFFFF8F85).copy(alpha = 0.42f),
                topLeft = Offset(cx - w * 0.19f, h * 0.505f),
                size = Size(w * 0.095f, h * 0.055f),
            )
            drawOval(
                color = Color(0xFFFF8F85).copy(alpha = 0.42f),
                topLeft = Offset(cx + w * 0.095f, h * 0.505f),
                size = Size(w * 0.095f, h * 0.055f),
            )

            // Eyes
            val eyeY = h * 0.455f
            val eyeOffset = w * 0.105f
            val eyeColor = Color(0xFF231F20)
            drawCircle(color = eyeColor, radius = w * 0.036f, center = Offset(cx - eyeOffset, eyeY))
            drawCircle(color = eyeColor, radius = w * 0.036f, center = Offset(cx + eyeOffset, eyeY))
            // Eye sparkle
            drawCircle(
                color = Color.White,
                radius = w * 0.013f,
                center = Offset(cx - eyeOffset - w * 0.01f, eyeY - w * 0.012f),
            )
            drawCircle(
                color = Color.White,
                radius = w * 0.013f,
                center = Offset(cx + eyeOffset - w * 0.01f, eyeY - w * 0.012f),
            )

            // Happy eyebrows
            val browStroke = Stroke(width = w * 0.022f, cap = StrokeCap.Round)
            drawLine(
                color = member.hairColor,
                start = Offset(cx - eyeOffset - w * 0.045f, eyeY - h * 0.075f),
                end = Offset(cx - eyeOffset + w * 0.045f, eyeY - h * 0.085f),
                strokeWidth = browStroke.width,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = member.hairColor,
                start = Offset(cx + eyeOffset - w * 0.045f, eyeY - h * 0.085f),
                end = Offset(cx + eyeOffset + w * 0.045f, eyeY - h * 0.075f),
                strokeWidth = browStroke.width,
                cap = StrokeCap.Round,
            )

            // Cheerful smile
            val smilePath = Path().apply {
                moveTo(cx - w * 0.075f, h * 0.56f)
                quadraticTo(cx, h * 0.625f, cx + w * 0.075f, h * 0.56f)
            }
            drawPath(
                path = smilePath,
                color = Color(0xFF7D3B32),
                style = Stroke(width = w * 0.028f, cap = StrokeCap.Round),
            )

            // Signature accessory for each of the 12 characters
            drawAccessory(member, w, h, cx, eyeY, eyeOffset)
        }
    }
}

private fun DrawScope.drawBackHair(member: ClassMember, w: Float, h: Float, cx: Float) {
    when (member.hairStyle) {
        AvatarHairStyle.LONG_WAVY -> {
            drawOval(
                color = member.hairColor,
                topLeft = Offset(cx - w * 0.34f, h * 0.20f),
                size = Size(w * 0.68f, h * 0.68f),
            )
        }
        AvatarHairStyle.BOB_CUT -> {
            drawOval(
                color = member.hairColor,
                topLeft = Offset(cx - w * 0.32f, h * 0.20f),
                size = Size(w * 0.64f, h * 0.48f),
            )
        }
        AvatarHairStyle.TWIN_TAILS -> {
            drawCircle(
                color = member.hairColor,
                radius = w * 0.145f,
                center = Offset(cx - w * 0.34f, h * 0.36f),
            )
            drawCircle(
                color = member.hairColor,
                radius = w * 0.145f,
                center = Offset(cx + w * 0.34f, h * 0.36f),
            )
            // Hair ties matching accent color
            drawCircle(
                color = member.primaryColor,
                radius = w * 0.048f,
                center = Offset(cx - w * 0.25f, h * 0.31f),
            )
            drawCircle(
                color = member.primaryColor,
                radius = w * 0.048f,
                center = Offset(cx + w * 0.25f, h * 0.31f),
            )
        }
        AvatarHairStyle.CURLY_PUFF -> {
            drawCircle(color = member.hairColor, radius = w * 0.14f, center = Offset(cx - w * 0.23f, h * 0.27f))
            drawCircle(color = member.hairColor, radius = w * 0.14f, center = Offset(cx + w * 0.23f, h * 0.27f))
            drawCircle(color = member.hairColor, radius = w * 0.15f, center = Offset(cx, h * 0.20f))
        }
        else -> Unit
    }
}

private fun DrawScope.drawFrontHair(member: ClassMember, w: Float, h: Float, cx: Float) {
    when (member.hairStyle) {
        AvatarHairStyle.SHORT_SPIKY -> {
            val hair = Path().apply {
                moveTo(cx - w * 0.265f, h * 0.42f)
                quadraticTo(cx - w * 0.30f, h * 0.16f, cx - w * 0.06f, h * 0.16f)
                lineTo(cx, h * 0.09f)
                lineTo(cx + w * 0.07f, h * 0.16f)
                lineTo(cx + w * 0.16f, h * 0.11f)
                lineTo(cx + w * 0.20f, h * 0.19f)
                quadraticTo(cx + w * 0.31f, h * 0.22f, cx + w * 0.265f, h * 0.42f)
                lineTo(cx + w * 0.20f, h * 0.33f)
                lineTo(cx + w * 0.08f, h * 0.37f)
                lineTo(cx - w * 0.04f, h * 0.31f)
                lineTo(cx - w * 0.18f, h * 0.36f)
                close()
            }
            drawPath(hair, color = member.hairColor)
        }
        AvatarHairStyle.CAP_BOY -> {
            // Hair peek under cap
            drawOval(
                color = member.hairColor,
                topLeft = Offset(cx - w * 0.27f, h * 0.24f),
                size = Size(w * 0.54f, h * 0.20f),
            )
        }
        AvatarHairStyle.SIDE_PART, AvatarHairStyle.SWEEPT_BANGS -> {
            val hair = Path().apply {
                moveTo(cx - w * 0.27f, h * 0.44f)
                quadraticTo(cx - w * 0.29f, h * 0.16f, cx, h * 0.16f)
                quadraticTo(cx + w * 0.30f, h * 0.16f, cx + w * 0.27f, h * 0.43f)
                lineTo(cx + w * 0.21f, h * 0.34f)
                quadraticTo(cx + w * 0.06f, h * 0.29f, cx - w * 0.10f, h * 0.36f)
                lineTo(cx - w * 0.22f, h * 0.33f)
                close()
            }
            drawPath(hair, color = member.hairColor)
        }
        else -> {
            val hair = Path().apply {
                moveTo(cx - w * 0.27f, h * 0.42f)
                quadraticTo(cx - w * 0.28f, h * 0.17f, cx, h * 0.17f)
                quadraticTo(cx + w * 0.28f, h * 0.17f, cx + w * 0.27f, h * 0.42f)
                lineTo(cx + w * 0.18f, h * 0.34f)
                quadraticTo(cx, h * 0.30f, cx - w * 0.18f, h * 0.35f)
                close()
            }
            drawPath(hair, color = member.hairColor)
        }
    }
}

private fun DrawScope.drawUniformBody(member: ClassMember, w: Float, h: Float, cx: Float) {
    val shirtColor = if (member.isTeacher) member.primaryColor else Color.White
    // Shoulders
    drawOval(
        color = shirtColor,
        topLeft = Offset(cx - w * 0.38f, h * 0.70f),
        size = Size(w * 0.76f, h * 0.50f),
    )

    if (member.isTeacher) {
        // Teacher neat cream collar blouse inside cardigan
        val collar = Path().apply {
            moveTo(cx - w * 0.14f, h * 0.70f)
            lineTo(cx, h * 0.87f)
            lineTo(cx + w * 0.14f, h * 0.70f)
            close()
        }
        drawPath(collar, color = Color(0xFFFFFBF2))
    } else {
        // Thai student uniform collar + accent tie/ribbon
        val collar = Path().apply {
            moveTo(cx - w * 0.16f, h * 0.72f)
            lineTo(cx, h * 0.85f)
            lineTo(cx + w * 0.16f, h * 0.72f)
            lineTo(cx + w * 0.10f, h * 0.70f)
            lineTo(cx, h * 0.78f)
            lineTo(cx - w * 0.10f, h * 0.70f)
            close()
        }
        drawPath(collar, color = Color(0xFFE7EFEA))

        // Colored badge / necktie representing each student's personality
        if (member.isFemalePresentation) {
            drawOval(
                color = member.primaryColor,
                topLeft = Offset(cx - w * 0.085f, h * 0.79f),
                size = Size(w * 0.08f, h * 0.06f),
            )
            drawOval(
                color = member.primaryColor,
                topLeft = Offset(cx + w * 0.005f, h * 0.79f),
                size = Size(w * 0.08f, h * 0.06f),
            )
        } else {
            val tie = Path().apply {
                moveTo(cx - w * 0.03f, h * 0.78f)
                lineTo(cx + w * 0.03f, h * 0.78f)
                lineTo(cx + w * 0.045f, h * 0.90f)
                lineTo(cx, h * 0.96f)
                lineTo(cx - w * 0.045f, h * 0.90f)
                close()
            }
            drawPath(tie, color = member.primaryColor)
        }
    }
}

private fun DrawScope.drawAccessory(
    member: ClassMember,
    w: Float,
    h: Float,
    cx: Float,
    eyeY: Float,
    eyeOffset: Float,
) {
    when (member.accessory) {
        AvatarAccessory.BENTO_PIN -> {
            // Tiny golden chef/food emblem badge on top-right hair
            drawCircle(color = Color(0xFFFBBF24), radius = w * 0.065f, center = Offset(cx + w * 0.21f, h * 0.24f))
            drawCircle(color = Color.White, radius = w * 0.035f, center = Offset(cx + w * 0.21f, h * 0.24f))
        }
        AvatarAccessory.GLASSES_FLOWER -> {
            val glassStroke = Stroke(width = w * 0.025f)
            drawCircle(
                color = Color(0xFF42302B),
                radius = w * 0.078f,
                center = Offset(cx - eyeOffset, eyeY),
                style = glassStroke,
            )
            drawCircle(
                color = Color(0xFF42302B),
                radius = w * 0.078f,
                center = Offset(cx + eyeOffset, eyeY),
                style = glassStroke,
            )
            drawLine(
                color = Color(0xFF42302B),
                start = Offset(cx - eyeOffset + w * 0.078f, eyeY),
                end = Offset(cx + eyeOffset - w * 0.078f, eyeY),
                strokeWidth = w * 0.022f,
            )
            // Small flower pin on hair
            drawCircle(color = Color(0xFFFBBF24), radius = w * 0.045f, center = Offset(cx + w * 0.22f, h * 0.28f))
            drawCircle(color = Color.White, radius = w * 0.02f, center = Offset(cx + w * 0.22f, h * 0.28f))
        }
        AvatarAccessory.HEADPHONES -> {
            val band = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
            drawArc(
                color = member.primaryColor,
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.30f, h * 0.14f),
                size = Size(w * 0.60f, h * 0.44f),
                style = band,
            )
            drawRoundRect(
                color = member.primaryColor,
                topLeft = Offset(cx - w * 0.34f, h * 0.40f),
                size = Size(w * 0.09f, h * 0.17f),
                cornerRadius = CornerRadius(w * 0.04f),
            )
            drawRoundRect(
                color = member.primaryColor,
                topLeft = Offset(cx + w * 0.25f, h * 0.40f),
                size = Size(w * 0.09f, h * 0.17f),
                cornerRadius = CornerRadius(w * 0.04f),
            )
        }
        AvatarAccessory.SPORT_CAP -> {
            drawArc(
                color = member.primaryColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - w * 0.29f, h * 0.11f),
                size = Size(w * 0.58f, h * 0.36f),
            )
            drawRoundRect(
                color = Color(0xFFFBBF24),
                topLeft = Offset(cx - w * 0.28f, h * 0.265f),
                size = Size(w * 0.64f, h * 0.06f),
                cornerRadius = CornerRadius(w * 0.03f),
            )
        }
        AvatarAccessory.LIGHTNING_BAND -> {
            drawRoundRect(
                color = member.primaryColor,
                topLeft = Offset(cx - w * 0.26f, h * 0.24f),
                size = Size(w * 0.52f, h * 0.065f),
                cornerRadius = CornerRadius(w * 0.03f),
            )
            val bolt = Path().apply {
                moveTo(cx + w * 0.01f, h * 0.21f)
                lineTo(cx - w * 0.035f, h * 0.28f)
                lineTo(cx, h * 0.28f)
                lineTo(cx - w * 0.02f, h * 0.34f)
                lineTo(cx + w * 0.04f, h * 0.265f)
                lineTo(cx + w * 0.005f, h * 0.265f)
                close()
            }
            drawPath(bolt, color = Color(0xFFFBBF24))
        }
        AvatarAccessory.STAR_HAIRPIN -> {
            drawCircle(color = Color(0xFFFBBF24), radius = w * 0.062f, center = Offset(cx - w * 0.17f, h * 0.285f))
            drawCircle(color = member.primaryColor, radius = w * 0.024f, center = Offset(cx - w * 0.17f, h * 0.285f))
        }
        AvatarAccessory.SKY_BANDANA -> {
            drawArc(
                color = Color(0xFF4FC3F7),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.26f, h * 0.17f),
                size = Size(w * 0.52f, h * 0.28f),
                style = Stroke(width = w * 0.045f, cap = StrokeCap.Round),
            )
        }
        AvatarAccessory.ROUND_GLASSES -> {
            val gStroke = Stroke(width = w * 0.024f)
            drawCircle(
                color = Color(0xFF7C4D12),
                radius = w * 0.075f,
                center = Offset(cx - eyeOffset, eyeY),
                style = gStroke,
            )
            drawCircle(
                color = Color(0xFF7C4D12),
                radius = w * 0.075f,
                center = Offset(cx + eyeOffset, eyeY),
                style = gStroke,
            )
            drawLine(
                color = Color(0xFF7C4D12),
                start = Offset(cx - eyeOffset + w * 0.075f, eyeY),
                end = Offset(cx + eyeOffset - w * 0.075f, eyeY),
                strokeWidth = w * 0.022f,
            )
        }
        AvatarAccessory.MUSIC_NOTE -> {
            drawCircle(color = member.primaryColor, radius = w * 0.04f, center = Offset(cx + w * 0.29f, h * 0.23f))
            drawLine(
                color = member.primaryColor,
                start = Offset(cx + w * 0.32f, h * 0.23f),
                end = Offset(cx + w * 0.32f, h * 0.12f),
                strokeWidth = w * 0.025f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = member.primaryColor,
                start = Offset(cx + w * 0.32f, h * 0.12f),
                end = Offset(cx + w * 0.38f, h * 0.15f),
                strokeWidth = w * 0.025f,
                cap = StrokeCap.Round,
            )
        }
        AvatarAccessory.TOAST_BADGE -> {
            drawRoundRect(
                color = Color(0xFFF3C677),
                topLeft = Offset(cx - w * 0.18f, h * 0.80f),
                size = Size(w * 0.095f, h * 0.085f),
                cornerRadius = CornerRadius(w * 0.02f),
            )
            drawRoundRect(
                color = Color(0xFF9C5B25),
                topLeft = Offset(cx - w * 0.18f, h * 0.80f),
                size = Size(w * 0.095f, h * 0.085f),
                cornerRadius = CornerRadius(w * 0.02f),
                style = Stroke(width = w * 0.015f),
            )
        }
        AvatarAccessory.GLOBE_SCARF -> {
            drawRoundRect(
                color = member.primaryColor,
                topLeft = Offset(cx - w * 0.16f, h * 0.72f),
                size = Size(w * 0.32f, h * 0.075f),
                cornerRadius = CornerRadius(w * 0.035f),
            )
            drawCircle(color = Color(0xFFFBBF24), radius = w * 0.042f, center = Offset(cx + w * 0.14f, h * 0.76f))
        }
        AvatarAccessory.LIME_STAR -> {
            drawCircle(color = Color(0xFF9BE15D), radius = w * 0.056f, center = Offset(cx + w * 0.19f, h * 0.25f))
            drawCircle(color = Color(0xFF1F6E2A), radius = w * 0.022f, center = Offset(cx + w * 0.19f, h * 0.25f))
        }
    }
}
