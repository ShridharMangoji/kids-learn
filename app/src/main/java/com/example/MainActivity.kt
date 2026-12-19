package com.example

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AdMobBannerView
import com.example.ui.components.ConfettiEffect
import com.example.ui.components.KidTopBar
import com.example.ui.screens.AlphabetScreen
import com.example.ui.screens.GamesQuizScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NumbersScreen
import com.example.ui.screens.ParentCornerScreen
import com.example.ui.screens.StickerAlbumScreen
import com.example.ui.screens.WordsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.KidsLearnViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                KidsLearnApp()
            }
        }
    }
}

private fun shareApp(context: Context) {
    val shareMessage = context.getString(R.string.share_app_message)
    val chooserTitle = context.getString(R.string.share_app_chooser_title)
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.app_name))
        putExtra(Intent.EXTRA_TEXT, shareMessage)
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, chooserTitle)
    if (context !is Activity) {
        shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(shareIntent)
}

@Composable
fun KidsLearnApp(
    viewModel: KidsLearnViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity
    val app = context.applicationContext as? KidsLearnApplication

    fun navigateHomeWithBreak() {
        val wasInLessonOrGame = uiState.currentScreen != AppScreen.HOME &&
            uiState.currentScreen != AppScreen.PARENT_CORNER
        viewModel.navigateTo(AppScreen.HOME)
        if (wasInLessonOrGame && activity != null && app != null) {
            app.showInterstitialIfReady(activity)
        }
    }

    // Handle back button to always return to HOME first
    BackHandler(enabled = uiState.currentScreen != AppScreen.HOME) {
        navigateHomeWithBreak()
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("kids_learn_root_scaffold"),
        topBar = {
            KidTopBar(
                currentScreen = uiState.currentScreen,
                totalStars = uiState.totalStars,
                soundEnabled = uiState.soundEnabled,
                musicEnabled = uiState.musicEnabled,
                onBackClick = { navigateHomeWithBreak() },
                onHomeClick = { navigateHomeWithBreak() },
                onToggleSound = { viewModel.toggleSound() },
                onToggleMusic = { viewModel.toggleMusic() },
                onOpenStickerAlbum = { viewModel.navigateTo(AppScreen.STICKER_ALBUM) }
            )
        },
        bottomBar = {
            AdMobBannerView()
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.soundEngine.playButtonClick()
                    shareApp(context)
                },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 6.dp,
                    pressedElevation = 10.dp
                ),
                modifier = Modifier.testTag("share_app_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = stringResource(R.string.share_app_cd)
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Main Screen Content
            AnimatedContent(
                targetState = uiState.currentScreen,
                label = "screen_transition"
            ) { screen ->
                when (screen) {
                    AppScreen.HOME -> HomeScreen(uiState = uiState, viewModel = viewModel)
                    AppScreen.ALPHABET -> AlphabetScreen(uiState = uiState, viewModel = viewModel)
                    AppScreen.WORDS -> WordsScreen(uiState = uiState, viewModel = viewModel)
                    AppScreen.NUMBERS -> NumbersScreen(uiState = uiState, viewModel = viewModel)
                    AppScreen.GAMES_QUIZ -> GamesQuizScreen(uiState = uiState, viewModel = viewModel)
                    AppScreen.STICKER_ALBUM -> StickerAlbumScreen(uiState = uiState, viewModel = viewModel)
                    AppScreen.PARENT_CORNER -> ParentCornerScreen(uiState = uiState, viewModel = viewModel)
                }
            }

            // Confetti Shower Overlay
            if (uiState.showConfetti) {
                ConfettiEffect(modifier = Modifier.fillMaxSize())
            }

            // Star Reward Toast Banner Overlay
            uiState.starRewardAnimation?.let { stars ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 16.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFFFD54F))
                        .border(2.dp, Color(0xFFFF8F00), RoundedCornerShape(24.dp))
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "⭐", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "+$stars Stars Earned!",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = Color(0xFF5D4037)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name!", modifier = modifier)
}
