package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WordCategory
import com.example.model.WordItem
import com.example.ui.components.MascotCompanion
import com.example.viewmodel.KidsLearnViewModel
import com.example.viewmodel.UiState

@Composable
fun WordsScreen(
    uiState: UiState,
    viewModel: KidsLearnViewModel,
    modifier: Modifier = Modifier
) {
    val wordList = viewModel.getFilteredWords()
    val currentWord = wordList.getOrElse(uiState.currentWordIndex) { wordList.first() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Mascot
        MascotCompanion(
            state = uiState.mascotState,
            speechText = uiState.mascotSpeech,
            onMascotTap = { viewModel.speakWord(currentWord) },
            compact = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Category Pills Row
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("word_categories_row"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(WordCategory.values()) { category ->
                val isSelected = category == uiState.selectedCategory
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectWordCategory(category) },
                    label = {
                        Text(
                            text = "${category.emoji} ${category.title}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF6366F1),
                        selectedLabelColor = Color.White,
                        containerColor = Color(0xFFF1F5F9),
                        labelColor = Color(0xFF475569)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("category_chip_${category.name}")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Word Flashcard & Interactive Letter Builder
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("word_builder_card"),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color(currentWord.cardColor)),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top word info & sound prompt
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.3f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Word ${uiState.currentWordIndex + 1} of ${wordList.size}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }

                    IconButton(
                        onClick = { viewModel.speakWord(currentWord) },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Speak Word",
                            tint = Color(currentWord.cardColor)
                        )
                    }
                }

                // Big Centered Emoji
                Text(
                    text = currentWord.emoji,
                    fontSize = 80.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                // Hint
                Text(
                    text = currentWord.hint,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.95f),
                    textAlign = TextAlign.Center
                )

                // Target Placed Letter Slots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    uiState.placedLetters.forEachIndexed { index, char ->
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .border(
                                    2.dp,
                                    if (uiState.isWordCompleted) Color(0xFF10B981) else Color.White.copy(alpha = 0.8f),
                                    RoundedCornerShape(14.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = char?.toString() ?: "_",
                                fontWeight = FontWeight.Black,
                                fontSize = 24.sp,
                                color = if (char != null) Color(currentWord.cardColor) else Color.LightGray
                            )
                        }
                    }
                }

                // Scrambled Letter Tiles to Tap
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (uiState.isWordCompleted) "🎉 Word Completed!" else "Tap letters below to spell:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        uiState.scrambledLetters.forEachIndexed { idx, char ->
                            Button(
                                onClick = { viewModel.tapScrambledLetter(char, idx) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier
                                    .size(46.dp)
                                    .testTag("scrambled_tile_$char")
                            ) {
                                Text(
                                    text = "$char",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 22.sp,
                                    color = Color(currentWord.cardColor)
                                )
                            }
                        }

                        // Reset button
                        IconButton(
                            onClick = { viewModel.resetWordPuzzle() },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.35f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset spelling",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Navigation Footer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { viewModel.prevWord() },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFECEC)),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("prev_word_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Previous Word",
                    tint = Color(0xFFE53935)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Previous",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFFE53935)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Button(
                onClick = { viewModel.nextWord() },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8F5E9)),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("next_word_button")
            ) {
                Text(
                    text = "Next Word",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF2E7D32)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Next Word",
                    tint = Color(0xFF2E7D32)
                )
            }
        }
    }
}
