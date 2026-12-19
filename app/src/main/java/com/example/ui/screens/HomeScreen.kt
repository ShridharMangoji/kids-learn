package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.example.model.MascotState
import com.example.ui.components.MascotCompanion
import com.example.viewmodel.AppScreen
import com.example.viewmodel.KidsLearnViewModel
import com.example.viewmodel.UiState

@Composable
fun HomeScreen(
    uiState: UiState,
    viewModel: KidsLearnViewModel,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 88.dp)
    ) {
        // Hero Header & Interactive Mascot
        item {
            MascotCompanion(
                state = uiState.mascotState,
                speechText = uiState.mascotSpeech,
                onMascotTap = {
                    viewModel.soundEngine.playStarCollect()
                    viewModel.soundEngine.speak("Roar! I'm Leo! Let's learn and play together!")
                    viewModel.setMascot(MascotState.DANCING, "Yay! Let's learn something fun today!")
                }
            )
        }

        // Learning Hub Grid: 4 Core Adventures
        item {
            Text(
                text = "Choose Your Adventure! 🚀",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = Color(0xFF3E2723)
                ),
                modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
            )
        }

        // 1. Alphabet Adventure Card
        item {
            LessonHubCard(
                title = "Alphabet Adventure",
                subtitle = "Explore A to Z, Phonics & Tracing",
                badgeText = "A B C",
                emoji = "🅰️",
                startColor = Color(0xFFFF6B6B),
                endColor = Color(0xFFFF8E53),
                onClick = { viewModel.navigateTo(AppScreen.ALPHABET) },
                testTag = "alphabet_card_button"
            )
        }

        // 2. Word Builder Card
        item {
            LessonHubCard(
                title = "Word Builder",
                subtitle = "Spelling, Animals, Food & Colors",
                badgeText = "CAT 🐱 DOG 🐶",
                emoji = "📝",
                startColor = Color(0xFF4D96FF),
                endColor = Color(0xFF6BCB77),
                onClick = { viewModel.navigateTo(AppScreen.WORDS) },
                testTag = "words_card_button"
            )
        }

        // 3. Numbers Safari Card
        item {
            LessonHubCard(
                title = "Numbers Safari",
                subtitle = "Count 1 to 20, Math Fun & Animals",
                badgeText = "1 2 3 4 5",
                emoji = "🔢",
                startColor = Color(0xFFFF9F45),
                endColor = Color(0xFFFFD93D),
                onClick = { viewModel.navigateTo(AppScreen.NUMBERS) },
                testTag = "numbers_card_button"
            )
        }

        // 4. Games & Encouragement Quizzes Card
        item {
            LessonHubCard(
                title = "Games & Pop Quiz",
                subtitle = "Balloon Pop & Positive Mascot Cheers",
                badgeText = "POP & WIN ⭐",
                emoji = "🎈",
                startColor = Color(0xFF9D4EDD),
                endColor = Color(0xFFFF7597),
                onClick = { viewModel.navigateTo(AppScreen.GAMES_QUIZ) },
                testTag = "games_card_button"
            )
        }

        // 5. Sticker Album Reward Row
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.navigateTo(AppScreen.STICKER_ALBUM) }
                    .testTag("sticker_album_card"),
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
                        Text(text = "🏆", fontSize = 32.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Sticker Reward Book",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFFE65100)
                            )
                            Text(
                                text = "${uiState.unlockedStickers.size} of 8 Stickers Unlocked!",
                                fontSize = 13.sp,
                                color = Color(0xFF795548)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFFFB74D))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Open 📖",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // 6. Parent Information & Child Safety link
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.navigateTo(AppScreen.PARENT_CORNER) }
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Parent Corner",
                    tint = Color(0xFF8D6E63),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Parents Corner & Child Safe Guarantee",
                    fontSize = 12.sp,
                    color = Color(0xFF8D6E63),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun LessonHubCard(
    title: String,
    subtitle: String,
    badgeText: String,
    emoji: String,
    startColor: Color,
    endColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(listOf(startColor, endColor)))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f))
                            .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 28.sp)
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp,
                                color = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.95f),
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.3f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
