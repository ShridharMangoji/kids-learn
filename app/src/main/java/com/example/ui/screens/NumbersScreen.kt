package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LearningData
import com.example.model.NumberItem
import com.example.ui.components.MascotCompanion
import com.example.viewmodel.KidsLearnViewModel
import com.example.viewmodel.UiState
import kotlinx.coroutines.launch

@Composable
fun NumbersScreen(
    uiState: UiState,
    viewModel: KidsLearnViewModel,
    modifier: Modifier = Modifier
) {
    val currentNumberItem = LearningData.numbersList[uiState.currentNumberIndex]
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(uiState.currentNumberIndex) {
        coroutineScope.launch {
            listState.animateScrollToItem(
                (uiState.currentNumberIndex - 2).coerceAtLeast(0)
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

        // Mascot
        MascotCompanion(
            state = uiState.mascotState,
            speechText = uiState.mascotSpeech,
            onMascotTap = { viewModel.speakNumber(currentNumberItem) },
            compact = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 1-20 Quick Number Carousel
        LazyRow(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("numbers_carousel"),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            itemsIndexed(LearningData.numbersList) { index, item ->
                val isSelected = index == uiState.currentNumberIndex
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
                        .clickable { viewModel.selectNumber(index) }
                        .testTag("number_tab_${item.number}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${item.number}",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = if (isSelected) Color.White else Color(0xFF455A64)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Interactive Counting Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("number_main_card"),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color(currentNumberItem.cardColor)),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header with number and word
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${currentNumberItem.number}",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 48.sp,
                                color = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = currentNumberItem.word,
                                fontWeight = FontWeight.Black,
                                fontSize = 22.sp,
                                color = Color.White
                            )
                            Text(
                                text = "${uiState.tappedCountItems.size} / ${currentNumberItem.number} Counted",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.speakNumber(currentNumberItem) },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Speak Number",
                            tint = Color(currentNumberItem.cardColor)
                        )
                    }
                }

                // Interactive Counting Items Grid
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val columns = when {
                        currentNumberItem.number <= 4 -> 2
                        currentNumberItem.number <= 10 -> 4
                        else -> 5
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(currentNumberItem.number) { itemIndex ->
                            val isTapped = uiState.tappedCountItems.contains(itemIndex)
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isTapped) Color(0xFFFFD54F) else Color.White.copy(alpha = 0.9f)
                                    )
                                    .border(
                                        2.dp,
                                        if (isTapped) Color(0xFFFF8F00) else Color.Transparent,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .clickable { viewModel.tapCountItem(itemIndex) }
                                    .testTag("count_item_$itemIndex"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = currentNumberItem.emoji,
                                        fontSize = if (currentNumberItem.number > 10) 24.sp else 32.sp
                                    )
                                    if (isTapped) {
                                        Text(
                                            text = "⭐",
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Math tip
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.95f))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "💡 ${currentNumberItem.mathTip}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(currentNumberItem.cardColor),
                        textAlign = TextAlign.Center
                    )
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
                onClick = { viewModel.prevNumber() },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFECEC)),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("prev_number_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Previous Number",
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
                onClick = { viewModel.nextNumber() },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8F5E9)),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("next_number_button")
            ) {
                Text(
                    text = "Next Number",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF2E7D32)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Next Number",
                    tint = Color(0xFF2E7D32)
                )
            }
        }
    }
}
