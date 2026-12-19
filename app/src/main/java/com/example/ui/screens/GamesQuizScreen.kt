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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LearningData
import com.example.ui.components.MascotCompanion
import com.example.viewmodel.BalloonItem
import com.example.viewmodel.KidsLearnViewModel
import com.example.viewmodel.QuizType
import com.example.viewmodel.UiState

@Composable
fun GamesQuizScreen(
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

        // Mascot
        MascotCompanion(
            state = uiState.mascotState,
            speechText = uiState.mascotSpeech,
            onMascotTap = {
                if (uiState.activeQuizType == QuizType.BALLOON_POP_SPELLING) {
                    viewModel.soundEngine.speak("Pop balloons in order to spell ${uiState.balloonWordTarget.word}!")
                } else {
                    viewModel.speakCurrentQuiz()
                }
            },
            compact = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Quiz Mode Selection Tabs
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quiz_mode_tabs"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                QuizTabButton(
                    title = "Find Letter 🅰️",
                    isSelected = uiState.activeQuizType == QuizType.FIND_LETTER,
                    onClick = { viewModel.selectQuizType(QuizType.FIND_LETTER) },
                    testTag = "quiz_tab_letter"
                )
            }
            item {
                QuizTabButton(
                    title = "Word Match 🖼️",
                    isSelected = uiState.activeQuizType == QuizType.PICTURE_TO_WORD,
                    onClick = { viewModel.selectQuizType(QuizType.PICTURE_TO_WORD) },
                    testTag = "quiz_tab_word"
                )
            }
            item {
                QuizTabButton(
                    title = "Count Safari 🔢",
                    isSelected = uiState.activeQuizType == QuizType.COUNT_OBJECTS,
                    onClick = { viewModel.selectQuizType(QuizType.COUNT_OBJECTS) },
                    testTag = "quiz_tab_count"
                )
            }
            item {
                QuizTabButton(
                    title = "Balloon Pop 🎈",
                    isSelected = uiState.activeQuizType == QuizType.BALLOON_POP_SPELLING,
                    onClick = { viewModel.selectQuizType(QuizType.BALLOON_POP_SPELLING) },
                    testTag = "quiz_tab_balloon"
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.activeQuizType == QuizType.BALLOON_POP_SPELLING) {
            BalloonPopGameView(
                uiState = uiState,
                viewModel = viewModel,
                modifier = Modifier.weight(1f)
            )
        } else {
            MultipleChoiceQuizView(
                uiState = uiState,
                viewModel = viewModel,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun QuizTabButton(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFF8B5CF6),
            selectedLabelColor = Color.White,
            containerColor = Color(0xFFEDE9FE),
            labelColor = Color(0xFF5B21B6)
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.testTag(testTag)
    )
}

@Composable
private fun MultipleChoiceQuizView(
    uiState: UiState,
    viewModel: KidsLearnViewModel,
    modifier: Modifier = Modifier
) {
    val q = viewModel.getCurrentQuizQuestion()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("quiz_card_view"),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFE2E8F0))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Question ${uiState.currentQuizIndex + 1} • Streak 🔥 ${uiState.quizStreak}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color(0xFF334155)
                    )
                }

                IconButton(
                    onClick = { viewModel.speakCurrentQuiz() },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF8B5CF6))
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Read Question",
                        tint = Color.White
                    )
                }
            }

            // Question prompt & emoji hint
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = q.prompt,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = Color(0xFF1E293B),
                        textAlign = TextAlign.Center
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFFEF3C7))
                        .border(2.dp, Color(0xFFFDE68A), RoundedCornerShape(24.dp))
                        .padding(horizontal = 24.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = q.emojiHint,
                        fontSize = 44.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Correction Encouragement Notification banner (if kid made an initial mistake and is trying again!)
            if (uiState.hadCorrectionInCurrentQuiz && uiState.quizIsCorrect != true) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFFFBEB))
                        .border(1.5.dp, Color(0xFFFBBF24), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "💡", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Super try! ${q.encouragementHint}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB45309)
                        )
                    }
                }
            }

            // Options 2x2 Grid
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val row1 = q.options.take(2)
                val row2 = q.options.drop(2)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row1.forEach { option ->
                        QuizOptionButton(
                            text = option,
                            isSelected = uiState.quizSelectedOption == option,
                            isCorrect = if (uiState.quizSelectedOption == option) uiState.quizIsCorrect else null,
                            onClick = { viewModel.submitQuizAnswer(option) },
                            modifier = Modifier.weight(1f),
                            testTag = "quiz_opt_$option"
                        )
                    }
                }

                if (row2.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row2.forEach { option ->
                            QuizOptionButton(
                                text = option,
                                isSelected = uiState.quizSelectedOption == option,
                                isCorrect = if (uiState.quizSelectedOption == option) uiState.quizIsCorrect else null,
                                onClick = { viewModel.submitQuizAnswer(option) },
                                modifier = Modifier.weight(1f),
                                testTag = "quiz_opt_$option"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizOptionButton(
    text: String,
    isSelected: Boolean,
    isCorrect: Boolean?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val backgroundColor = when {
        isSelected && isCorrect == true -> Color(0xFF10B981) // Correct Green!
        isSelected && isCorrect == false -> Color(0xFFF59E0B) // Gentle Orange/Amber for Encouragement
        else -> Color.White
    }

    val textColor = when {
        isSelected -> Color.White
        else -> Color(0xFF1E293B)
    }

    val borderColor = when {
        isSelected && isCorrect == true -> Color(0xFF059669)
        isSelected && isCorrect == false -> Color(0xFFD97706)
        else -> Color(0xFFCBD5E1)
    }

    Button(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(containerColor = backgroundColor),
        border = androidx.compose.foundation.BorderStroke(2.dp, borderColor),
        modifier = modifier
            .height(56.dp)
            .testTag(testTag)
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Black,
            fontSize = 20.sp,
            color = textColor
        )
    }
}

@Composable
private fun BalloonPopGameView(
    uiState: UiState,
    viewModel: KidsLearnViewModel,
    modifier: Modifier = Modifier
) {
    val targetWord = uiState.balloonWordTarget

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("balloon_game_card"),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2FE)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Target Word & Current Spelled Progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = targetWord.emoji, fontSize = 32.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Spell: ${targetWord.word}",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = Color(0xFF0369A1)
                        )
                        Text(
                            text = "Progress: ${uiState.balloonSpelledProgress.ifEmpty { "(Pop first letter!)" }}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF0284C7)
                        )
                    }
                }

                IconButton(
                    onClick = { viewModel.initBalloonGame(LearningData.wordsList.random()) },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "New Word",
                        tint = Color(0xFF0284C7)
                    )
                }
            }

            // Floating Balloons Playground Arena
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.6f))
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxSize()
                ) {
                    val chunked = uiState.currentBalloons.chunked(3)
                    chunked.forEach { rowBalloons ->
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rowBalloons.forEach { balloon ->
                                BalloonItemView(
                                    balloon = balloon,
                                    onPop = { viewModel.popBalloon(balloon) }
                                )
                            }
                        }
                    }
                }
            }

            // Bottom tip
            Text(
                text = "🎈 Tap the balloons in order to spell the word!",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0369A1)
            )
        }
    }
}

@Composable
private fun BalloonItemView(
    balloon: BalloonItem,
    onPop: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "balloon_float")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200 + (balloon.id * 200), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "balloon_offset"
    )

    if (balloon.isPopped) {
        // Popped star placeholder
        Box(
            modifier = Modifier.size(54.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "✨", fontSize = 24.sp)
        }
    } else {
        Box(
            modifier = Modifier
                .offset(y = floatOffset.dp)
                .size(56.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color(balloon.color), Color(balloon.color).copy(alpha = 0.8f))
                    )
                )
                .border(2.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                .clickable { onPop() }
                .testTag("balloon_item_${balloon.char}_${balloon.id}"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${balloon.char}",
                fontWeight = FontWeight.Black,
                fontSize = 24.sp,
                color = Color.White
            )
        }
    }
}
