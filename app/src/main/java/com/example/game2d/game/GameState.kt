package com.example.game2d.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.max

/**
 * Enum định nghĩa các trạng thái của game
 */
enum class GameStatus {
    MENU,
    LEVEL_SELECTION,
    PLAYING,
    PAUSED,
    GAME_OVER,
    VICTORY
}

/**
 * Enum định nghĩa mức độ khó
 */
enum class DifficultyLevel(val displayName: String, val multiplier: Float) {
    EASY("Dễ", 0.7f),
    MEDIUM("Trung bình", 1.0f),
    HARD("Khó", 1.5f)
}

/**
 * Class định nghĩa cấu hình level
 */
data class LevelConfig(
    val levelNumber: Int,
    val difficulty: DifficultyLevel,
    val enemyCount: Int,
    val coinCount: Int,
    val platformCount: Int,
    val enemySpeed: Float,
    val gravity: Float,
    val jumpPower: Float,
    val timeLimit: Int? = null // Giây, null = không giới hạn
)

/**
 * Class quản lý trạng thái game
 */
data class GameState(
    var status: GameStatus = GameStatus.MENU,
    var player: Player? = null,
    var platforms: MutableList<Platform> = mutableListOf(),
    var coins: MutableList<Coin> = mutableListOf(),
    var enemies: MutableList<Enemy> = mutableListOf(),
    var cameraOffset: Offset = Offset.Zero,
    var gravity: Float = 800f, // Lực hấp dẫn
    var worldWidth: Float = 0f,
    var worldHeight: Float = 0f,
    var level: Int = 1,
    var lives: Int = 3,
    var currentDifficulty: DifficultyLevel = DifficultyLevel.MEDIUM,
    var selectedLevel: Int = 1,
    var unlockedLevels: MutableSet<Int> = mutableSetOf(1),
    var timeRemaining: Int? = null,
    var levelStartTime: Long = 0L
) {
    /**
     * Khởi tạo level mới
     */
    fun initializeLevel() {
        val config = getLevelConfig(selectedLevel, currentDifficulty)
        
        // Cập nhật gravity theo độ khó
        gravity = config.gravity
        
        // Tạo nhân vật người chơi
        player = Player(
            gameObject = GameObject(
                id = "player",
                position = Offset(100f, 400f),
                size = Offset(40f, 40f),
                color = Color.Blue
            ),
            jumpPower = config.jumpPower
        )
        
        // Xóa các đối tượng cũ
        platforms.clear()
        coins.clear()
        enemies.clear()
        
        // Tạo nền đất
        createPlatforms(config.platformCount)
        
        // Tạo đồng xu
        createCoins(config.coinCount)
        
        // Tạo kẻ thù
        createEnemies(config.enemyCount, config.enemySpeed)
        
        // Reset camera và thời gian
        cameraOffset = Offset.Zero
        timeRemaining = config.timeLimit
        levelStartTime = System.currentTimeMillis()
    }
    
    /**
     * Lấy cấu hình level dựa trên số level và độ khó
     */
    fun getLevelConfig(levelNumber: Int, difficulty: DifficultyLevel): LevelConfig {
        val baseConfig = when (levelNumber) {
            1 -> LevelConfig(
                levelNumber = 1,
                difficulty = difficulty,
                enemyCount = 2,
                coinCount = 5,
                platformCount = 4,
                enemySpeed = 50f,
                gravity = 800f,
                jumpPower = 400f,
                timeLimit = null
            )
            2 -> LevelConfig(
                levelNumber = 2,
                difficulty = difficulty,
                enemyCount = 3,
                coinCount = 8,
                platformCount = 6,
                enemySpeed = 60f,
                gravity = 850f,
                jumpPower = 420f,
                timeLimit = 120
            )
            3 -> LevelConfig(
                levelNumber = 3,
                difficulty = difficulty,
                enemyCount = 4,
                coinCount = 12,
                platformCount = 8,
                enemySpeed = 70f,
                gravity = 900f,
                jumpPower = 450f,
                timeLimit = 90
            )
            else -> LevelConfig(
                levelNumber = levelNumber,
                difficulty = difficulty,
                enemyCount = 3 + levelNumber,
                coinCount = 8 + levelNumber * 2,
                platformCount = 5 + levelNumber,
                enemySpeed = 50f + levelNumber * 10f,
                gravity = 800f + levelNumber * 50f,
                jumpPower = 400f + levelNumber * 20f,
                timeLimit = max(60, 120 - levelNumber * 10)
            )
        }
        
        // Áp dụng multiplier cho độ khó
        return baseConfig.copy(
            enemyCount = (baseConfig.enemyCount * difficulty.multiplier).toInt(),
            enemySpeed = baseConfig.enemySpeed * difficulty.multiplier,
            gravity = baseConfig.gravity * difficulty.multiplier,
            jumpPower = baseConfig.jumpPower * (2f - difficulty.multiplier), // Khó hơn = nhảy thấp hơn
            timeLimit = baseConfig.timeLimit?.let { (it * (2f - difficulty.multiplier)).toInt() }
        )
    }
    
    private fun createPlatforms(count: Int) {
        // Nền đất chính
        platforms.add(
            Platform(
                GameObject(
                    id = "ground",
                    position = Offset(0f, worldHeight - 100f),
                    size = Offset(worldWidth, 100f),
                    color = Color.Green
                )
            )
        )
        
        // Các platform khác
        val platformPositions = listOf(
            Offset(200f, worldHeight - 200f),
            Offset(400f, worldHeight - 300f),
            Offset(600f, worldHeight - 250f),
            Offset(800f, worldHeight - 180f),
            Offset(1000f, worldHeight - 320f),
            Offset(1200f, worldHeight - 280f),
            Offset(1400f, worldHeight - 350f),
            Offset(1600f, worldHeight - 220f),
            Offset(1800f, worldHeight - 400f),
            Offset(2000f, worldHeight - 300f)
        )
        
        platformPositions.take(count).forEachIndexed { index, pos ->
            platforms.add(
                Platform(
                    GameObject(
                        id = "platform_$index",
                        position = pos,
                        size = Offset(120f, 20f),
                        color = Color(0xFF8B4513) // Brown color
                    )
                )
            )
        }
    }
    
    private fun createCoins(count: Int) {
        val coinPositions = listOf(
            Offset(250f, worldHeight - 250f),
            Offset(450f, worldHeight - 350f),
            Offset(650f, worldHeight - 300f),
            Offset(850f, worldHeight - 230f),
            Offset(1050f, worldHeight - 370f),
            Offset(300f, worldHeight - 150f),
            Offset(500f, worldHeight - 400f),
            Offset(700f, worldHeight - 200f),
            Offset(1250f, worldHeight - 330f),
            Offset(1450f, worldHeight - 400f),
            Offset(1650f, worldHeight - 270f),
            Offset(1850f, worldHeight - 450f),
            Offset(2050f, worldHeight - 350f),
            Offset(1350f, worldHeight - 180f),
            Offset(1550f, worldHeight - 320f)
        )
        
        coinPositions.take(count).forEachIndexed { index, pos ->
            coins.add(
                Coin(
                    gameObject = GameObject(
                        id = "coin_$index",
                        position = pos,
                        size = Offset(20f, 20f),
                        color = Color.Yellow
                    )
                )
            )
        }
    }
    
    private fun createEnemies(count: Int, speed: Float) {
        val enemyPositions = listOf(
            Offset(300f, worldHeight - 140f),
            Offset(500f, worldHeight - 140f),
            Offset(750f, worldHeight - 140f),
            Offset(1000f, worldHeight - 140f),
            Offset(1250f, worldHeight - 140f),
            Offset(1500f, worldHeight - 140f),
            Offset(1750f, worldHeight - 140f),
            Offset(2000f, worldHeight - 140f)
        )
        
        enemyPositions.take(count).forEachIndexed { index, pos ->
            enemies.add(
                Enemy(
                    gameObject = GameObject(
                        id = "enemy_$index",
                        position = pos,
                        size = Offset(30f, 30f),
                        color = Color.Red
                    ),
                    moveSpeed = speed
                )
            )
        }
    }
    
    /**
     * Cập nhật trạng thái game
     */
    fun update(deltaTime: Float) {
        if (status != GameStatus.PLAYING) return
        
        // Tối ưu: Chỉ cập nhật khi cần thiết
        val currentPlayer = player
        if (currentPlayer != null) {
            // Cập nhật nhân vật - chỉ thêm gravity vào velocity Y, giữ nguyên velocity X
            val currentVelocity = currentPlayer.gameObject.velocity
            currentPlayer.gameObject.velocity = currentVelocity.copy(
                y = currentVelocity.y + gravity * deltaTime
                // X velocity được giữ nguyên từ input
            )
            currentPlayer.gameObject.update(deltaTime)
            
            // Kiểm tra va chạm với nền đất
            checkGroundCollision(currentPlayer)
            
            // Kiểm tra va chạm với platform
            checkPlatformCollision(currentPlayer)
            
            // Cập nhật camera theo nhân vật
            updateCamera(currentPlayer)
        }
        
        // Tối ưu: Cập nhật đồng xu (chỉ xoay)
        coins.forEach { coin ->
            coin.rotation += deltaTime * 180f // Xoay 180 độ mỗi giây
        }
        
        // Tối ưu: Cập nhật kẻ thù
        enemies.forEach { enemy ->
            enemy.update(deltaTime)
            
            // Kiểm tra va chạm với nền đất và đổi hướng
            if (enemy.position.y >= worldHeight - 100f - enemy.size.y) {
                enemy.gameObject.position = enemy.gameObject.position.copy(
                    y = worldHeight - 100f - enemy.size.y
                )
                enemy.gameObject.velocity = enemy.gameObject.velocity.copy(y = 0f)
            }
            
            // Đổi hướng khi chạm biên
            if (enemy.position.x <= 0f || enemy.position.x >= worldWidth - enemy.size.x) {
                enemy.reverseDirection()
            }
        }
        
        // Tối ưu: Chỉ kiểm tra va chạm khi cần thiết
        if (currentPlayer != null) {
            checkCoinCollisions()
            checkEnemyCollisions()
        }
        
        // Cập nhật thời gian
        updateTime()
        
        // Kiểm tra điều kiện thắng/thua
        checkGameConditions()
    }
    
    private fun checkGroundCollision(player: Player) {
        if (player.position.y >= worldHeight - 100f - player.size.y) {
            player.gameObject.position = player.gameObject.position.copy(
                y = worldHeight - 100f - player.size.y
            )
            player.gameObject.velocity = player.gameObject.velocity.copy(y = 0f)
            player.isOnGround = true
        }
    }
    
    private fun checkPlatformCollision(player: Player) {
        // Tối ưu: Chỉ kiểm tra platform gần nhân vật
        val playerX = player.position.x
        val playerY = player.position.y
        
        platforms.forEach { platform ->
            // Tối ưu: Kiểm tra khoảng cách trước khi kiểm tra va chạm
            val distanceX = kotlin.math.abs(playerX - platform.position.x)
            val distanceY = kotlin.math.abs(playerY - platform.position.y)
            
            if (distanceX < 100f && distanceY < 100f && player.bounds.overlaps(platform.bounds)) {
                // Kiểm tra nếu nhân vật đang rơi xuống và chạm vào platform từ trên
                if (player.gameObject.velocity.y > 0f && 
                    player.position.y < platform.position.y) {
                    player.gameObject.position = player.gameObject.position.copy(
                        y = platform.position.y - player.size.y
                    )
                    player.gameObject.velocity = player.gameObject.velocity.copy(y = 0f)
                    player.isOnGround = true
                }
            }
        }
    }
    
    private fun updateCamera(player: Player) {
        val targetCameraX = player.position.x - worldWidth / 2f
        // Tối ưu: Chỉ cập nhật camera khi cần thiết
        val newCameraX = targetCameraX.coerceIn(0f, worldWidth - worldWidth)
        if (kotlin.math.abs(cameraOffset.x - newCameraX) > 5f) {
            cameraOffset = cameraOffset.copy(x = newCameraX)
        }
    }
    
    private fun checkCoinCollisions() {
        val player = player ?: return
        val playerX = player.position.x
        val playerY = player.position.y
        
        coins.removeAll { coin ->
            // Tối ưu: Kiểm tra khoảng cách trước
            val distanceX = kotlin.math.abs(playerX - coin.position.x)
            val distanceY = kotlin.math.abs(playerY - coin.position.y)
            
            if (distanceX < 50f && distanceY < 50f && player.gameObject.isCollidingWith(coin.gameObject)) {
                player.score += 10
                true
            } else {
                false
            }
        }
    }
    
    private fun checkEnemyCollisions() {
        val player = player ?: return
        val playerX = player.position.x
        val playerY = player.position.y
        
        enemies.forEach { enemy ->
            // Tối ưu: Kiểm tra khoảng cách trước
            val distanceX = kotlin.math.abs(playerX - enemy.position.x)
            val distanceY = kotlin.math.abs(playerY - enemy.position.y)
            
            if (distanceX < 50f && distanceY < 50f && player.gameObject.isCollidingWith(enemy.gameObject)) {
                player.health -= 20
                if (player.health <= 0) {
                    lives--
                    if (lives <= 0) {
                        status = GameStatus.GAME_OVER
                    } else {
                        // Reset vị trí nhân vật
                        player.gameObject.position = Offset(100f, 400f)
                        player.health = 100
                    }
                }
            }
        }
    }
    
    private fun updateTime() {
        timeRemaining?.let { time ->
            val elapsed = (System.currentTimeMillis() - levelStartTime) / 1000
            timeRemaining = max(0, time - elapsed.toInt())
            
            if (timeRemaining == 0) {
                status = GameStatus.GAME_OVER
            }
        }
    }
    
    private fun checkGameConditions() {
        val player = player ?: return
        
        // Kiểm tra thắng game
        if (coins.isEmpty()) {
            // Mở khóa level tiếp theo
            unlockedLevels.add(selectedLevel + 1)
            status = GameStatus.VICTORY
        }
        
        // Kiểm tra rơi xuống vực
        if (player.position.y > worldHeight) {
            lives--
            if (lives <= 0) {
                status = GameStatus.GAME_OVER
            } else {
                player.gameObject.position = Offset(100f, 400f)
                player.health = 100
            }
        }
    }
    
    fun resetGame() {
        status = GameStatus.MENU
        level = 1
        lives = 3
        player = null
        platforms.clear()
        coins.clear()
        enemies.clear()
        cameraOffset = Offset.Zero
    }
}
