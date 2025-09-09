package com.example.game2d.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.State
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * ViewModel quản lý logic game
 */
class GameViewModel : ViewModel() {
    private val _gameState = mutableStateOf(GameState())
    val gameState: State<GameState> = _gameState
    
    private fun updateGameState(update: (GameState) -> GameState) {
        _gameState.value = update(_gameState.value)
    }
    
    private var gameLoopJob: kotlinx.coroutines.Job? = null
    private var lastTime = System.currentTimeMillis()
    
    /**
     * Bắt đầu game
     */
    fun startGame() {
        updateGameState { it.copy(status = GameStatus.LEVEL_SELECTION) }
    }
    
    /**
     * Chọn level
     */
    fun selectLevel(level: Int) {
        val currentState = _gameState.value
        if (level in currentState.unlockedLevels) {
            updateGameState { 
                it.copy(
                    selectedLevel = level,
                    level = level,
                    status = GameStatus.PLAYING
                )
            }
            _gameState.value.initializeLevel()
            startGameLoop()
        }
    }
    
    /**
     * Chọn độ khó
     */
    fun selectDifficulty(difficulty: DifficultyLevel) {
        updateGameState { it.copy(currentDifficulty = difficulty) }
    }
    
    /**
     * Bắt đầu level đã chọn
     */
    fun startSelectedLevel() {
        updateGameState { it.copy(status = GameStatus.PLAYING) }
        _gameState.value.initializeLevel()
        startGameLoop()
    }
    
    /**
     * Tạm dừng game
     */
    fun pauseGame() {
        updateGameState { it.copy(status = GameStatus.PAUSED) }
        stopGameLoop()
    }
    
    /**
     * Tiếp tục game
     */
    fun resumeGame() {
        updateGameState { it.copy(status = GameStatus.PLAYING) }
        startGameLoop()
    }
    
    /**
     * Kết thúc game
     */
    fun endGame() {
        updateGameState { it.copy(status = GameStatus.GAME_OVER) }
        stopGameLoop()
    }
    
    /**
     * Reset game
     */
    fun resetGame() {
        updateGameState { 
            it.copy(
                status = GameStatus.MENU,
                level = 1,
                lives = 3,
                selectedLevel = 1,
                unlockedLevels = mutableSetOf(1),
                timeRemaining = null,
                levelStartTime = 0L
            )
        }
        stopGameLoop()
    }
    
    /**
     * Chuyển level tiếp theo
     */
    fun nextLevel() {
        updateGameState { it.copy(level = it.level + 1) }
        _gameState.value.initializeLevel()
        startGameLoop()
    }
    
    /**
     * Điều khiển nhân vật
     */
    fun movePlayerLeft() {
        println("DEBUG: movePlayerLeft called")
        _gameState.value.player?.moveLeft()
        println("DEBUG: Player velocity after moveLeft: ${_gameState.value.player?.gameObject?.velocity}")
        // Trigger recomposition by updating state
        updateGameState { it }
    }
    
    fun movePlayerRight() {
        _gameState.value.player?.moveRight()
        // Trigger recomposition by updating state
        updateGameState { it }
    }
    
    fun stopPlayerMoving() {
        _gameState.value.player?.stopMoving()
        // Trigger recomposition by updating state
        updateGameState { it }
    }
    
    fun jumpPlayer() {
        _gameState.value.player?.jump()
        // Trigger recomposition by updating state
        updateGameState { it }
    }
    
    /**
     * Cập nhật kích thước màn hình
     */
    fun updateScreenSize(width: Float, height: Float) {
        updateGameState { 
            it.copy(
                worldWidth = width,
                worldHeight = height
            )
        }
    }
    
    /**
     * Bắt đầu game loop
     */
    private fun startGameLoop() {
        stopGameLoop()
        gameLoopJob = viewModelScope.launch {
            val targetFPS = 60
            val frameTime = 1000L / targetFPS // ~16.67ms per frame
            
            while (isActive && _gameState.value.status == GameStatus.PLAYING) {
                val frameStartTime = System.currentTimeMillis()
                
                // Cập nhật game logic
                val currentTime = System.currentTimeMillis()
                val deltaTime = (currentTime - lastTime) / 1000f
                lastTime = currentTime
                
                // Giới hạn deltaTime để tránh lag spike
                val clampedDeltaTime = deltaTime.coerceAtMost(0.1f) // Max 100ms
                _gameState.value.update(clampedDeltaTime)
                
                // Trigger recomposition để UI cập nhật
                updateGameState { it }
                
                // Tính toán thời gian cần delay
                val actualFrameTime = System.currentTimeMillis() - frameStartTime
                val delayTime = (frameTime - actualFrameTime).coerceAtLeast(1L)
                
                delay(delayTime)
            }
        }
    }
    
    /**
     * Dừng game loop
     */
    private fun stopGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = null
    }
    
    override fun onCleared() {
        super.onCleared()
        stopGameLoop()
    }
}
