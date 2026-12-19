package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AlphabetItem
import com.example.model.LearningData
import com.example.ui.components.MascotCompanion
import com.example.viewmodel.KidsLearnViewModel
import com.example.viewmodel.UiState
import kotlinx.coroutines.launch

@Composable
fun AlphabetScreen(
    uiState: UiState,
    viewModel: KidsLearnViewModel,
    modifier: Modifier = Modifier
) {
    val currentItem = LearningData.alphabetList[uiState.currentAlphabetIndex]
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Keep carousel centered on active letter
    LaunchedEffect(uiState.currentAlphabetIndex) {
        coroutineScope.launch {
            listState.animateScrollToItem(
                (uiState.currentAlphabetIndex - 2).coerceAtLeast(0)
            )
        }
    }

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
            onMascotTap = { viewModel.speakAlphabet(currentItem) },
            compact = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        // A-Z Quick Horizontal Carousel
        LazyRow(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("alphabet_carousel"),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            itemsIndexed(LearningData.alphabetList) { index, item ->
                val isSelected = index == uiState.currentAlphabetIndex
                val displayChar = if (uiState.isUppercaseMode) item.letter.uppercaseChar() else item.letter.lowercaseChar()

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isSelected) Color(item.cardColor) else Color(0xFFF0F4F8)
                        )
                        .border(
                            if (isSelected) 2.dp else 1.dp,
                            if (isSelected) Color.White else Color(0xFFCFD8DC),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { viewModel.selectAlphabet(index) }
                        .testTag("letter_tab_${item.letter}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$displayChar",
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = if (isSelected) Color.White else Color(0xFF455A64)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Mode Toggles: Uppercase/Lowercase & Tracing Canvas Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Case toggle
            Button(
                onClick = { viewModel.toggleUppercaseMode() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE0F2FE)
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Text(
                    text = if (uiState.isUppercaseMode) "🔡 Switch to Lowercase (a)" else "🔠 Switch to UPPERCASE (A)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0284C7)
                )
            }

            // Tracing Toggle
            Button(
                onClick = { viewModel.toggleTracingMode() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (uiState.isTracingMode) Color(0xFFFFE082) else Color(0xFFF3E8FF)
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(38.dp).testTag("trace_mode_button")
            ) {
                Text(
                    text = if (uiState.isTracingMode) "🃏 Card View" else "✏️ Trace Letter",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (uiState.isTracingMode) Color(0xFFE65100) else Color(0xFF7E22CE)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Main Letter Display / Tracing Area
        if (uiState.isTracingMode) {
            LetterTracingCanvas(
                item = currentItem,
                isUppercase = uiState.isUppercaseMode,
                onTracingDone = { viewModel.onLetterTracingCompleted() },
                modifier = Modifier.weight(1f)
            )
        } else {
            LetterCardView(
                item = currentItem,
                isUppercase = uiState.isUppercaseMode,
                onSpeak = { viewModel.speakAlphabet(currentItem) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bottom Navigation: Prev & Next Letter Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { viewModel.prevAlphabet() },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFECEC)),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("prev_letter_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Previous Letter",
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
                onClick = { viewModel.nextAlphabet() },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8F5E9)),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("next_letter_button")
            ) {
                Text(
                    text = "Next",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF2E7D32)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Next Letter",
                    tint = Color(0xFF2E7D32)
                )
            }
        }
    }
}

@Composable
private fun LetterCardView(
    item: AlphabetItem,
    isUppercase: Boolean,
    onSpeak: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayChar = if (isUppercase) item.letter.uppercaseChar() else item.letter.lowercaseChar()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .clickable { onSpeak() }
            .testTag("letter_card_main"),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color(item.cardColor)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceAround
        ) {
            // Big Letter Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "$displayChar",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 90.sp,
                        color = Color.White
                    )
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = item.emoji,
                    fontSize = 72.sp
                )
            }

            // Word Name
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.95f))
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                Text(
                    text = item.word,
                    fontWeight = FontWeight.Black,
                    fontSize = 28.sp,
                    color = Color(item.cardColor)
                )
            }

            // Phonics & Fun Fact Box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.25f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🔊 ${item.phonicsSound}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.funFact,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.95f),
                    textAlign = TextAlign.Center
                )
            }

            // Audio prompt
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Listen",
                    tint = Color(item.cardColor),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Tap Card to Listen!",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color(item.cardColor)
                )
            }
        }
    }
}

@Composable
private fun LetterTracingCanvas(
    item: AlphabetItem,
    isUppercase: Boolean,
    onTracingDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayChar = if (isUppercase) item.letter.uppercaseChar() else item.letter.lowercaseChar()
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .testTag("tracing_canvas_card"),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Trace '$displayChar' with your finger! 👆",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFFB45309)
                )

                Row {
                    IconButton(
                        onClick = {
                            strokes.clear()
                            currentStroke = emptyList()
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Clear Drawing",
                            tint = Color(0xFFEF4444)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = { onTracingDone() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Done Tracing",
                            tint = Color(0xFF10B981)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Interactive Drawing Canvas with Background Dotted Letter
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .border(2.dp, Color(0xFFFDE68A), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Background Guide Text
                Text(
                    text = "$displayChar",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 160.sp,
                        color = Color(0xFFE2E8F0)
                    )
                )

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    currentStroke = listOf(offset)
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    currentStroke = currentStroke + change.position
                                },
                                onDragEnd = {
                                    if (currentStroke.isNotEmpty()) {
                                        strokes.add(currentStroke)
                                        currentStroke = emptyList()
                                    }
                                }
                            )
                        }
                ) {
                    // Draw completed strokes
                    strokes.forEach { stroke ->
                        if (stroke.size > 1) {
                            val path = Path().apply {
                                moveTo(stroke.first().x, stroke.first().y)
                                for (i in 1 until stroke.size) {
                                    lineTo(stroke[i].x, stroke[i].y)
                                }
                            }
                            drawPath(
                                path = path,
                                color = Color(item.cardColor),
                                style = Stroke(
                                    width = 24f,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }

                    // Draw active dragging stroke
                    if (currentStroke.size > 1) {
                        val path = Path().apply {
                            moveTo(currentStroke.first().x, currentStroke.first().y)
                            for (i in 1 until currentStroke.size) {
                                lineTo(currentStroke[i].x, currentStroke[i].y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = Color(item.cardColor),
                            style = Stroke(
                                width = 24f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
            }
        }
    }
}
