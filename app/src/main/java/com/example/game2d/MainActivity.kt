package com.example.game2d

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game2d.game.*
import com.example.game2d.ui.theme.Game2DTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Game2DTheme {
                GameScreen()
            }
        }
    }
}

@Composable
fun GameScreen() {
    val viewModel: GameViewModel = viewModel()
    val gameState by viewModel.gameState
    val configuration = LocalConfiguration.current
    
    // Cập nhật kích thước màn hình
    LaunchedEffect(configuration) {
        viewModel.updateScreenSize(
            width = configuration.screenWidthDp.dp.value,
            height = configuration.screenHeightDp.dp.value
        )
    }
    
    GameUI(
        gameState = gameState,
        onMoveLeft = { viewModel.movePlayerLeft() },
        onMoveRight = { viewModel.movePlayerRight() },
        onStopMoving = { viewModel.stopPlayerMoving() },
        onJump = { viewModel.jumpPlayer() },
        onStartGame = { viewModel.startGame() },
        onPauseGame = { viewModel.pauseGame() },
        onResumeGame = { viewModel.resumeGame() },
        onResetGame = { viewModel.resetGame() },
        onSelectLevel = { level -> viewModel.selectLevel(level) },
        onSelectDifficulty = { difficulty -> viewModel.selectDifficulty(difficulty) },
        onBackToMenu = { viewModel.resetGame() }
    )
}