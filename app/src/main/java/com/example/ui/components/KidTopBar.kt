package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.AppScreen

@Composable
fun KidTopBar(
    currentScreen: AppScreen,
    totalStars: Int,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onOpenStickerAlbum: () -> Unit,
    modifier: Modifier = Modifier
) {
    val starScaleTransition = rememberInfiniteTransition(label = "star_pulse")
    val starScale by starScaleTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_scale"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("kid_top_bar"),
        color = Color(0xFFFFFDF5),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Controls: Back / Home
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (currentScreen != AppScreen.HOME) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFECEC))
                            .border(1.5.dp, Color(0xFFFFCDD2), CircleShape)
                            .testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go Back",
                            tint = Color(0xFFD32F2F)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }

                IconButton(
                    onClick = onHomeClick,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE8F5E9))
                        .border(1.5.dp, Color(0xFFC8E6C9), CircleShape)
                        .testTag("home_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Home Hub",
                        tint = Color(0xFF2E7D32)
                    )
                }
            }

            // Center: Stars Bank & Sticker Album Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFFFECB3), Color(0xFFFFD54F))
                        )
                    )
                    .border(2.dp, Color(0xFFFFB300), RoundedCornerShape(20.dp))
                    .clickable { onOpenStickerAlbum() }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("stars_counter_pill")
            ) {
                Text(
                    text = "⭐",
                    fontSize = 18.sp,
                    modifier = Modifier.scale(starScale)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "$totalStars",
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = Color(0xFF5D4037)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "🏆",
                    fontSize = 14.sp
                )
            }

            // Right Controls: Sound & Music Toggles
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (soundEnabled) Color(0xFFE1F5FE) else Color(0xFFEEEEEE))
                        .border(1.5.dp, if (soundEnabled) Color(0xFF81D4FA) else Color(0xFFBDBDBD), CircleShape)
                        .testTag("sound_toggle_button")
                ) {
                    Icon(
                        imageVector = if (soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                        contentDescription = if (soundEnabled) "Voice Sound On" else "Voice Sound Off",
                        tint = if (soundEnabled) Color(0xFF0288D1) else Color(0xFF757575),
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = onToggleMusic,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (musicEnabled) Color(0xFFF3E5F5) else Color(0xFFEEEEEE))
                        .border(1.5.dp, if (musicEnabled) Color(0xFFCE93D8) else Color(0xFFBDBDBD), CircleShape)
                        .testTag("music_toggle_button")
                ) {
                    Icon(
                        imageVector = if (musicEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                        contentDescription = if (musicEnabled) "Nursery Music On" else "Nursery Music Off",
                        tint = if (musicEnabled) Color(0xFF7B1FA2) else Color(0xFF757575),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
