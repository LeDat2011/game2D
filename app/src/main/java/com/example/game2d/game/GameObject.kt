package com.example.game2d.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color

/**
 * Lớp cơ sở cho tất cả các đối tượng trong game
 */
data class GameObject(
    val id: String,
    var position: Offset,
    val size: Offset,
    val color: Color,
    var velocity: Offset = Offset.Zero,
    var isActive: Boolean = true
) {
    val bounds: Rect
        get() = Rect(position, position + size)
    
    fun update(deltaTime: Float) {
        if (isActive) {
            position += velocity * deltaTime
        }
    }
    
    fun isCollidingWith(other: GameObject): Boolean {
        return isActive && other.isActive && bounds.overlaps(other.bounds)
    }
}

/**
 * Nhân vật người chơi
 */
data class Player(
    val gameObject: GameObject,
    var isOnGround: Boolean = false,
    var jumpPower: Float = 0f,
    var health: Int = 100,
    var score: Int = 0
) {
    val position: Offset
        get() = gameObject.position
    
    val size: Offset
        get() = gameObject.size
    
    val bounds: Rect
        get() = gameObject.bounds
    
    fun jump() {
        if (isOnGround) {
            gameObject.velocity = gameObject.velocity.copy(y = -jumpPower)
            isOnGround = false
        }
    }
    
    fun moveLeft() {
        gameObject.velocity = gameObject.velocity.copy(x = -200f)
    }
    
    fun moveRight() {
        gameObject.velocity = gameObject.velocity.copy(x = 200f)
    }
    
    fun stopMoving() {
        gameObject.velocity = gameObject.velocity.copy(x = 0f)
    }
}

/**
 * Nền đất
 */
data class Platform(
    val gameObject: GameObject
) {
    val position: Offset
        get() = gameObject.position
    
    val size: Offset
        get() = gameObject.size
    
    val bounds: Rect
        get() = gameObject.bounds
}

/**
 * Đồng xu để thu thập
 */
data class Coin(
    val gameObject: GameObject,
    var rotation: Float = 0f
) {
    val position: Offset
        get() = gameObject.position
    
    val size: Offset
        get() = gameObject.size
    
    val bounds: Rect
        get() = gameObject.bounds
    
    fun update(deltaTime: Float) {
        gameObject.update(deltaTime)
        rotation += deltaTime * 180f // Xoay 180 độ mỗi giây
    }
}

/**
 * Kẻ thù
 */
data class Enemy(
    val gameObject: GameObject,
    var direction: Float = 1f, // 1 = phải, -1 = trái
    var moveSpeed: Float = 50f
) {
    val position: Offset
        get() = gameObject.position
    
    val size: Offset
        get() = gameObject.size
    
    val bounds: Rect
        get() = gameObject.bounds
    
    fun update(deltaTime: Float) {
        gameObject.velocity = gameObject.velocity.copy(x = direction * moveSpeed)
        gameObject.update(deltaTime)
    }
    
    fun reverseDirection() {
        direction *= -1f
    }
}
