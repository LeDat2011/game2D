package com.example.game2d.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Canvas chính để vẽ game
 */
@Composable
fun GameCanvas(
    gameState: GameState,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF87CEEB)) // Màu xanh da trời
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val cameraOffset = gameState.cameraOffset
        
        // Vẽ background
        drawBackground()
        
        // Tối ưu: Chỉ vẽ các đối tượng trong tầm nhìn
        val viewLeft = cameraOffset.x
        val viewRight = cameraOffset.x + canvasWidth
        val viewTop = cameraOffset.y
        val viewBottom = cameraOffset.y + canvasHeight
        
        // Vẽ các platform (chỉ những cái trong tầm nhìn)
        gameState.platforms.forEach { platform ->
            if (isInView(platform.position, platform.size, viewLeft, viewRight, viewTop, viewBottom)) {
                drawPlatform(platform, cameraOffset)
            }
        }
        
        // Vẽ đồng xu (chỉ những cái trong tầm nhìn)
        gameState.coins.forEach { coin ->
            if (isInView(coin.position, coin.size, viewLeft, viewRight, viewTop, viewBottom)) {
                drawCoin(coin, cameraOffset)
            }
        }
        
        // Vẽ kẻ thù (chỉ những cái trong tầm nhìn)
        gameState.enemies.forEach { enemy ->
            if (isInView(enemy.position, enemy.size, viewLeft, viewRight, viewTop, viewBottom)) {
                drawEnemy(enemy, cameraOffset)
            }
        }
        
        // Vẽ nhân vật
        gameState.player?.let { player ->
            drawPlayer(player, cameraOffset)
        }
    }
}

/**
 * Kiểm tra xem đối tượng có trong tầm nhìn không
 */
private fun isInView(
    position: Offset,
    size: Offset,
    viewLeft: Float,
    viewRight: Float,
    viewTop: Float,
    viewBottom: Float
): Boolean {
    val objectLeft = position.x
    val objectRight = position.x + size.x
    val objectTop = position.y
    val objectBottom = position.y + size.y
    
    return objectRight > viewLeft && objectLeft < viewRight && 
           objectBottom > viewTop && objectTop < viewBottom
}

/**
 * Vẽ background
 */
private fun DrawScope.drawBackground() {
    // Vẽ gradient từ xanh da trời đến xanh lá
    val gradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF87CEEB), // Sky blue
            Color(0xFF98FB98)  // Pale green
        )
    )
    drawRect(gradient)
    
    // Vẽ một số đám mây đơn giản
    drawClouds()
}

/**
 * Vẽ đám mây
 */
private fun DrawScope.drawClouds() {
    val cloudColor = Color.White.copy(alpha = 0.8f)
    
    // Cloud 1
    drawCircle(cloudColor, 30f, Offset(200f, 100f))
    drawCircle(cloudColor, 40f, Offset(220f, 100f))
    drawCircle(cloudColor, 35f, Offset(240f, 100f))
    drawCircle(cloudColor, 25f, Offset(210f, 80f))
    drawCircle(cloudColor, 30f, Offset(230f, 80f))
    
    // Cloud 2
    drawCircle(cloudColor, 25f, Offset(600f, 80f))
    drawCircle(cloudColor, 35f, Offset(620f, 80f))
    drawCircle(cloudColor, 30f, Offset(640f, 80f))
    drawCircle(cloudColor, 20f, Offset(610f, 60f))
    drawCircle(cloudColor, 25f, Offset(630f, 60f))
}

/**
 * Vẽ platform
 */
private fun DrawScope.drawPlatform(platform: Platform, cameraOffset: Offset) {
    val adjustedPosition = platform.position - cameraOffset
    
    // Vẽ shadow
    drawRect(
        color = Color.Black.copy(alpha = 0.3f),
        topLeft = adjustedPosition + Offset(2f, 2f),
        size = Size(platform.size.x, platform.size.y)
    )
    
    // Vẽ platform chính
    drawRect(
        color = platform.gameObject.color,
        topLeft = adjustedPosition,
        size = Size(platform.size.x, platform.size.y)
    )
    
    // Vẽ border
    drawRect(
        color = Color.Black,
        topLeft = adjustedPosition,
        size = Size(platform.size.x, platform.size.y),
        style = Stroke(width = 2f)
    )
}

/**
 * Vẽ đồng xu
 */
private fun DrawScope.drawCoin(coin: Coin, cameraOffset: Offset) {
    val adjustedPosition = coin.position - cameraOffset
    val center = adjustedPosition + Offset(coin.size.x / 2f, coin.size.y / 2f)
    
    // Tối ưu: Vẽ shadow đơn giản hơn
    drawCircle(
        color = Color.Black.copy(alpha = 0.2f),
        radius = coin.size.x / 2f,
        center = center + Offset(1f, 1f)
    )
    
    // Tối ưu: Vẽ đồng xu đơn giản hơn
    drawCircle(
        color = Color(0xFFFFD700), // Gold
        radius = coin.size.x / 2f,
        center = center
    )
    
    // Tối ưu: Vẽ ký hiệu $ đơn giản
    drawCircle(
        color = Color.Black,
        radius = 3f,
        center = center
    )
}

/**
 * Vẽ kẻ thù
 */
private fun DrawScope.drawEnemy(enemy: Enemy, cameraOffset: Offset) {
    val adjustedPosition = enemy.position - cameraOffset
    
    // Tối ưu: Vẽ đơn giản hơn
    drawRect(
        color = enemy.gameObject.color,
        topLeft = adjustedPosition,
        size = Size(enemy.size.x, enemy.size.y)
    )
    
    // Tối ưu: Vẽ mắt đơn giản
    val eyeSize = 4f
    val eyeOffset = 6f
    drawCircle(
        color = Color.White,
        radius = eyeSize,
        center = adjustedPosition + Offset(eyeOffset, eyeOffset)
    )
    drawCircle(
        color = Color.White,
        radius = eyeSize,
        center = adjustedPosition + Offset(enemy.size.x - eyeOffset, eyeOffset)
    )
    
    // Tối ưu: Vẽ con ngươi đơn giản
    drawCircle(
        color = Color.Black,
        radius = 2f,
        center = adjustedPosition + Offset(eyeOffset, eyeOffset)
    )
    drawCircle(
        color = Color.Black,
        radius = 2f,
        center = adjustedPosition + Offset(enemy.size.x - eyeOffset, eyeOffset)
    )
}

/**
 * Vẽ nhân vật
 */
private fun DrawScope.drawPlayer(player: Player, cameraOffset: Offset) {
    val adjustedPosition = player.position - cameraOffset
    
    // Tối ưu: Vẽ thân người đơn giản
    drawRect(
        color = player.gameObject.color,
        topLeft = adjustedPosition,
        size = Size(player.size.x, player.size.y)
    )
    
    // Tối ưu: Vẽ mắt đơn giản
    val eyeSize = 3f
    val eyeOffset = 6f
    drawCircle(
        color = Color.White,
        radius = eyeSize,
        center = adjustedPosition + Offset(eyeOffset, eyeOffset)
    )
    drawCircle(
        color = Color.White,
        radius = eyeSize,
        center = adjustedPosition + Offset(player.size.x - eyeOffset, eyeOffset)
    )
    
    // Tối ưu: Vẽ con ngươi đơn giản
    drawCircle(
        color = Color.Black,
        radius = 1.5f,
        center = adjustedPosition + Offset(eyeOffset, eyeOffset)
    )
    drawCircle(
        color = Color.Black,
        radius = 1.5f,
        center = adjustedPosition + Offset(player.size.x - eyeOffset, eyeOffset)
    )
    
    // Tối ưu: Vẽ miệng đơn giản
    drawLine(
        color = Color.Black,
        start = Offset(adjustedPosition.x + 8f, adjustedPosition.y + player.size.y - 8f),
        end = Offset(adjustedPosition.x + player.size.x - 8f, adjustedPosition.y + player.size.y - 8f),
        strokeWidth = 2f
    )
}
