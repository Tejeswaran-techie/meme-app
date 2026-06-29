package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun MeeMeeLogo(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "logoAnimation")
    
    // Smooth floating animation for the stickers
    val floatAnim by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floating"
    )

    // Smooth scaling animation for the central cool face
    val scaleAnim by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = EaseInOutBack),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scaling"
    )

    Box(
        modifier = modifier
            .size(240.dp)
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF2E2A0A),
                        Color(0xFF090909)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Draw decorative background concentric circles
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Gold.copy(alpha = 0.15f),
                radius = size.minDimension / 2.3f,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx())
            )
            drawCircle(
                color = Cyan.copy(alpha = 0.1f),
                radius = size.minDimension / 2.8f,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
            )
        }

        // Surrounding Mood Sticker Badges
        MoodSticker(
            text = "FUNNY 😂",
            color = Cyan,
            offsetX = (-60).dp,
            offsetY = (-60).dp + floatAnim.dp,
            rotation = -15f
        )
        MoodSticker(
            text = "RELATABLE 🤝",
            color = Gold,
            offsetX = (55).dp,
            offsetY = (-65).dp - floatAnim.dp,
            rotation = 12f
        )
        MoodSticker(
            text = "SARCASM 🙄",
            color = Pink,
            offsetX = (-65).dp,
            offsetY = (55).dp + floatAnim.dp,
            rotation = -10f
        )
        MoodSticker(
            text = "DARK 💀",
            color = InkSoft,
            textColor = Color.White,
            offsetX = (65).dp,
            offsetY = (45).dp - floatAnim.dp,
            rotation = 15f
        )
        MoodSticker(
            text = "ANIME 🌸",
            color = Violet,
            textColor = Color.White,
            offsetX = (0).dp,
            offsetY = (-85).dp + (floatAnim * 0.5f).dp,
            rotation = -5f
        )

        // Central Meme Character face
        Box(
            modifier = Modifier
                .graphicsLayer(
                    scaleX = scaleAnim,
                    scaleY = scaleAnim
                )
                .offset(y = (-10).dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "😎✌️",
                fontSize = 48.sp
            )
        }

        // MeeMee Primary Brand Text
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-30).dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "meeMee",
                style = TextStyle(
                    fontSize = 38.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    color = Gold,
                    shadow = Shadow(
                        color = Color.Black,
                        offset = Offset(3f, 3f),
                        blurRadius = 6f
                    )
                )
            )
        }

        // Subtitle slogan: "ALL MEMES. ALL MOODS."
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-12).dp)
        ) {
            Text(
                text = "ALL MEMES. ALL MOODS.",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp
            )
        }
    }
}

@Composable
fun MoodSticker(
    text: String,
    color: Color,
    offsetX: androidx.compose.ui.unit.Dp,
    offsetY: androidx.compose.ui.unit.Dp,
    rotation: Float,
    textColor: Color = Ink
) {
    Box(
        modifier = Modifier
            .offset(x = offsetX, y = offsetY)
            .graphicsLayer(rotationZ = rotation)
            .background(
                color = color,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp
        )
    }
}
