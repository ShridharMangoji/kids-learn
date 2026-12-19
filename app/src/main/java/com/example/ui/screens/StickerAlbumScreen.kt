package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LearningData
import com.example.model.StickerReward
import com.example.ui.components.MascotCompanion
import com.example.viewmodel.KidsLearnViewModel
import com.example.viewmodel.UiState

@Composable
fun StickerAlbumScreen(
    uiState: UiState,
    viewModel: KidsLearnViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Mascot Tip
        MascotCompanion(
            state = uiState.mascotState,
            speechText = uiState.mascotSpeech,
            onMascotTap = {
                viewModel.soundEngine.speak("Earn stars by learning letters, words, and numbers to unlock every magical sticker!")
            },
            compact = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Header Summary Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sticker_album_summary"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "⭐", fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "${uiState.totalStars} Stars Earned",
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp,
                            color = Color(0xFFE65100)
                        )
                        Text(
                            text = "${uiState.unlockedStickers.size} of ${LearningData.stickerRewards.size} Badges Collected",
                            fontSize = 12.sp,
                            color = Color(0xFF795548)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Sticker Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 88.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("sticker_grid")
        ) {
            items(LearningData.stickerRewards) { sticker ->
                val isUnlocked = uiState.unlockedStickers.contains(sticker.id)
                StickerCard(
                    sticker = sticker,
                    isUnlocked = isUnlocked,
                    currentStars = uiState.totalStars,
                    onClick = {
                        if (isUnlocked) {
                            viewModel.soundEngine.playStarCollect()
                            viewModel.soundEngine.speak("${sticker.name}! ${sticker.description}")
                        } else {
                            viewModel.soundEngine.playEncouragingBoop()
                            viewModel.soundEngine.speak("Requires ${sticker.requiredStars} stars to unlock. Keep learning!")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun StickerCard(
    sticker: StickerReward,
    isUnlocked: Boolean,
    currentStars: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("sticker_card_${sticker.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) Color(0xFFFEF9C3) else Color(0xFFF1F5F9)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isUnlocked) 4.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(
                        if (isUnlocked) Brush.radialGradient(
                            listOf(Color(0xFFFEF08A), Color(0xFFFDE047))
                        ) else Brush.radialGradient(
                            listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1))
                        )
                    )
                    .border(
                        2.dp,
                        if (isUnlocked) Color(0xFFEAB308) else Color(0xFF94A3B8),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isUnlocked) {
                    Text(text = sticker.emoji, fontSize = 32.sp)
                } else {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = sticker.name,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (isUnlocked) Color(0xFF854D0E) else Color(0xFF475569),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (isUnlocked) sticker.description else "Needs ${sticker.requiredStars} ⭐ (Have $currentStars)",
                fontSize = 11.sp,
                color = if (isUnlocked) Color(0xFFA16207) else Color(0xFF64748B),
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}
