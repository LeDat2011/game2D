package com.example.game2d.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * UI chính của game
 */
@Composable
fun GameUI(
    gameState: GameState,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onStopMoving: () -> Unit,
    onJump: () -> Unit,
    onStartGame: () -> Unit,
    onPauseGame: () -> Unit,
    onResumeGame: () -> Unit,
    onResetGame: () -> Unit,
    onSelectLevel: (Int) -> Unit,
    onSelectDifficulty: (DifficultyLevel) -> Unit,
    onBackToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // Game Canvas
        GameCanvas(
            gameState = gameState,
            modifier = Modifier.fillMaxSize()
        )
        
        // HUD
        GameHUD(
            gameState = gameState,
            modifier = Modifier.align(Alignment.TopStart)
        )
        
        // Game Controls
        when (gameState.status) {
            GameStatus.MENU -> {
                MenuScreen(
                    onStartGame = onStartGame,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            GameStatus.LEVEL_SELECTION -> {
                LevelSelectionScreen(
                    gameState = gameState,
                    onSelectLevel = onSelectLevel,
                    onSelectDifficulty = onSelectDifficulty,
                    onBackToMenu = onBackToMenu,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            GameStatus.PLAYING -> {
                GameControls(
                    onMoveLeft = onMoveLeft,
                    onMoveRight = onMoveRight,
                    onStopMoving = onStopMoving,
                    onJump = onJump,
                    onPause = onPauseGame,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
            GameStatus.PAUSED -> {
                PauseScreen(
                    onResume = onResumeGame,
                    onReset = onResetGame,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            GameStatus.GAME_OVER -> {
                GameOverScreen(
                    score = gameState.player?.score ?: 0,
                    level = gameState.level,
                    onRestart = onResetGame,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            GameStatus.VICTORY -> {
                VictoryScreen(
                    score = gameState.player?.score ?: 0,
                    level = gameState.level,
                    onNextLevel = { 
                        if (gameState.level + 1 in gameState.unlockedLevels) {
                            onSelectLevel(gameState.level + 1)
                        }
                    },
                    onRestart = onResetGame,
                    hasNextLevel = (gameState.level + 1) in gameState.unlockedLevels,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

/**
 * HUD hiển thị thông tin game
 */
@Composable
private fun GameHUD(
    gameState: GameState,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .padding(16.dp)
            .clip(RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(
            containerColor = Color.Black.copy(alpha = 0.7f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = "Score: ${gameState.player?.score ?: 0}",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "Level: ${gameState.level}",
                color = Color.White,
                fontSize = 14.sp
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "Lives: ${gameState.lives}",
                color = Color.White,
                fontSize = 14.sp
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "Health: ${gameState.player?.health ?: 0}%",
                color = Color.White,
                fontSize = 14.sp
            )
            
            gameState.timeRemaining?.let { time ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Time: ${time}s",
                    color = if (time <= 10) Color.Red else Color.White,
                    fontSize = 14.sp,
                    fontWeight = if (time <= 10) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

/**
 * Màn hình menu chính
 */
@Composable
private fun MenuScreen(
    onStartGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .padding(32.dp)
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.9f)
        )
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "2D Platformer Game",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Thu thập đồng xu và tránh kẻ thù!",
                fontSize = 16.sp,
                color = Color.Gray
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = onStartGame,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50)
                )
            ) {
                Text(
                    text = "Bắt đầu chơi",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Điều khiển:",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            
            Text(
                text = "• Chạm nút trái/phải để di chuyển\n• Chạm nút nhảy để nhảy\n• Thu thập tất cả đồng xu để thắng",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

/**
 * Màn hình tạm dừng
 */
@Composable
private fun PauseScreen(
    onResume: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .padding(32.dp)
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.9f)
        )
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Tạm dừng",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = onResume,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2196F3)
                )
            ) {
                Text(
                    text = "Tiếp tục",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = onReset,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF9800)
                )
            ) {
                Text(
                    text = "Chơi lại",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Màn hình game over
 */
@Composable
private fun GameOverScreen(
    score: Int,
    level: Int,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .padding(32.dp)
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.9f)
        )
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Game Over",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Red
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Điểm số: $score",
                fontSize = 18.sp,
                color = Color.Black
            )
            
            Text(
                text = "Level: $level",
                fontSize = 16.sp,
                color = Color.Gray
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = onRestart,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50)
                )
            ) {
                Text(
                    text = "Chơi lại",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Màn hình chiến thắng
 */
@Composable
private fun VictoryScreen(
    score: Int,
    level: Int,
    onNextLevel: () -> Unit,
    onRestart: () -> Unit,
    hasNextLevel: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .padding(32.dp)
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.9f)
        )
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Chúc mừng!",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4CAF50)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Bạn đã hoàn thành Level $level",
                fontSize = 18.sp,
                color = Color.Black
            )
            
            Text(
                text = "Điểm số: $score",
                fontSize = 16.sp,
                color = Color.Gray
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            if (hasNextLevel) {
                Button(
                    onClick = onNextLevel,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Text(
                        text = "Level tiếp theo",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = onRestart,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2196F3)
                )
            ) {
                Text(
                    text = "Chơi lại",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Điều khiển game
 */
@Composable
private fun GameControls(
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onStopMoving: () -> Unit,
    onJump: () -> Unit,
    onPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isMovingLeft by remember { mutableStateOf(false) }
    var isMovingRight by remember { mutableStateOf(false) }
    
    // Xử lý di chuyển liên tục
    LaunchedEffect(isMovingLeft) {
        if (isMovingLeft) {
            onMoveLeft()
        }
    }
    
    LaunchedEffect(isMovingRight) {
        if (isMovingRight) {
            onMoveRight()
        }
    }
    
    // Dừng di chuyển khi không còn giữ nút
    LaunchedEffect(isMovingLeft, isMovingRight) {
        if (!isMovingLeft && !isMovingRight) {
            onStopMoving()
        }
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        // Nút điều khiển trái
        Row {
            Button(
                onClick = { isMovingLeft = !isMovingLeft },
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(30.dp)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isMovingLeft) Color(0xFF4CAF50) else Color.Black.copy(alpha = 0.7f)
                )
            ) {
                Text(
                    text = "←",
                    fontSize = 20.sp,
                    color = Color.White
                )
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Button(
                onClick = { isMovingRight = !isMovingRight },
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(30.dp)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isMovingRight) Color(0xFF4CAF50) else Color.Black.copy(alpha = 0.7f)
                )
            ) {
                Text(
                    text = "→",
                    fontSize = 20.sp,
                    color = Color.White
                )
            }
        }
        
        // Nút tạm dừng
        Button(
            onClick = onPause,
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(25.dp)),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black.copy(alpha = 0.7f)
            )
        ) {
            Text(
                text = "⏸",
                fontSize = 16.sp,
                color = Color.White
            )
        }
        
        // Nút nhảy
        Button(
            onClick = onJump,
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(30.dp)),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4CAF50).copy(alpha = 0.8f)
            )
        ) {
            Text(
                text = "↑",
                fontSize = 20.sp,
                color = Color.White
            )
        }
    }
}

/**
 * Màn hình chọn level
 */
@Composable
private fun LevelSelectionScreen(
    gameState: GameState,
    onSelectLevel: (Int) -> Unit,
    onSelectDifficulty: (DifficultyLevel) -> Unit,
    onBackToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .padding(16.dp)
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.95f)
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Chọn Level",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Chọn độ khó
            Text(
                text = "Độ khó:",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DifficultyLevel.values().forEach { difficulty ->
                    Button(
                        onClick = { onSelectDifficulty(difficulty) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (gameState.currentDifficulty == difficulty) 
                                Color(0xFF4CAF50) else Color.Gray
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = difficulty.displayName,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Chọn level
            Text(
                text = "Level:",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Grid levels
            val maxLevels = 9
            val levelsPerRow = 3
            
            for (row in 0 until (maxLevels + levelsPerRow - 1) / levelsPerRow) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (col in 0 until levelsPerRow) {
                        val levelNumber = row * levelsPerRow + col + 1
                        if (levelNumber <= maxLevels) {
                            LevelButton(
                                levelNumber = levelNumber,
                                isUnlocked = levelNumber in gameState.unlockedLevels,
                                isSelected = levelNumber == gameState.selectedLevel,
                                onClick = { onSelectLevel(levelNumber) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Thông tin level
            val config = gameState.getLevelConfig(gameState.selectedLevel, gameState.currentDifficulty)
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE3F2FD)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Level ${config.levelNumber} - ${config.difficulty.displayName}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "• Kẻ thù: ${config.enemyCount}",
                        fontSize = 14.sp,
                        color = Color.Black
                    )
                    Text(
                        text = "• Đồng xu: ${config.coinCount}",
                        fontSize = 14.sp,
                        color = Color.Black
                    )
                    Text(
                        text = "• Platform: ${config.platformCount}",
                        fontSize = 14.sp,
                        color = Color.Black
                    )
                    config.timeLimit?.let { timeLimit ->
                        Text(
                            text = "• Thời gian: ${timeLimit}s",
                            fontSize = 14.sp,
                            color = Color.Black
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Nút bắt đầu
            Button(
                onClick = { onSelectLevel(gameState.selectedLevel) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50)
                ),
                enabled = gameState.selectedLevel in gameState.unlockedLevels
            ) {
                Text(
                    text = "Bắt đầu Level ${gameState.selectedLevel}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Nút quay lại
            Button(
                onClick = onBackToMenu,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF757575)
                )
            ) {
                Text(
                    text = "Quay lại Menu",
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        }
    }
}

/**
 * Nút level
 */
@Composable
private fun LevelButton(
    levelNumber: Int,
    isUnlocked: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = isUnlocked,
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp)),
        colors = ButtonDefaults.buttonColors(
            containerColor = when {
                !isUnlocked -> Color.Gray.copy(alpha = 0.3f)
                isSelected -> Color(0xFF4CAF50)
                else -> Color(0xFF2196F3)
            }
        )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = levelNumber.toString(),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (isUnlocked) Color.White else Color.Gray
            )
            if (!isUnlocked) {
                Text(
                    text = "🔒",
                    fontSize = 12.sp
                )
            }
        }
    }
}
