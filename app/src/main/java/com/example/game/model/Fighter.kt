package com.example.game.model

import androidx.compose.ui.graphics.Color
import com.example.game.audio.GameAudio
import com.example.game.audio.SoundType
import kotlin.math.abs

/**
 * Factions/Character templates for Alamgir vs Khorshed
 */
enum class CharacterType(
    val charName: String,
    val hexColor: String,
    val subhexColor: String,
    val description: String,
    val moveSpeed: Float,
    val strength: Int,
    val specialAttackName: String
) {
    ALAMGIR(
        charName = "Alamgir Hossain",
        hexColor = "#E63946", // Fiery Crimson Red jacket
        subhexColor = "#1D3557", // Deep navy pants
        description = "Heavy striker, aggressive attitude, uses Red Combat Jacket and launches Fire Fist special projectiles.",
        moveSpeed = 7.5f,
        strength = 14,
        specialAttackName = "Dragon Fire Strike"
    ),
    KHORSHED(
        charName = "Khorshed Alam",
        hexColor = "#3A86C8", // Rapid cobalt Blue hoodie
        subhexColor = "#F1FAEE", // White sneakers and detail accents
        description = "Fast combat master, uses Athletic Blue Combat Hoodie, fast frame data, and charges Electric Spark kicks.",
        moveSpeed = 9.2f,
        strength = 11,
        specialAttackName = "Lightning Falcon Kick"
    )
}

/**
 * Active states of the Fighter
 */
enum class FighterState {
    IDLE,
    WALKING,
    RUNNING,
    JUMP_UP,
    JUMP_FALL,
    PUNCHING,
    KICKING,
    SPECIAL,
    BLOCKING,
    HIT,
    VICTORY,
    DEFEATED
}

/**
 * Projectiles thrown during special moves
 */
data class Projectile(
    var x: Float,
    var y: Float,
    var vx: Float,
    val isFacingRight: Boolean,
    val ownerId: Int, // 1 or 2
    val damage: Float,
    val radius: Float = 35f,
    var active: Boolean = true,
    val style: ProjectileStyle
)

enum class ProjectileStyle {
    FIRE_FIST,
    ELECTRIC_STAR
}

/**
 * Floating damage text indicator with physical drift
 */
data class DamageText(
    val text: String,
    var x: Float,
    var y: Float,
    var opacity: Float = 1.0f,
    val color: Color = Color.Yellow,
    var lifetimeFrames: Int = 45 // ~0.75 seconds on 60fps
)

class Fighter(
    val id: Int, // 1 = Left side, 2 = Right side
    val type: CharacterType,
    var x: Float,
    var y: Float = 0f, // 0 = ground level
    var isFacingRight: Boolean = (id == 1),
    var isRobot: Boolean = false
) {
    // Stats and state
    var health: Float = 100f
    var energy: Float = 0f // max 100
    var state: FighterState = FighterState.IDLE
    var stateFrame: Int = 0 // frame counter for current state
    
    // Physical attributes
    var vx: Float = 0f
    var vy: Float = 0f
    val width: Float = 100f
    val height: Float = 240f
    
    // Combo memory tracking
    private val comboKeys = mutableListOf<String>()
    private var lastKeyTime: Long = 0L
    var activeComboText: String? = null
    var comboTimer: Int = 0

    // Sound cooldowns/triggers
    var isShieldFlashing: Boolean = false
    var shieldFlashTimer: Int = 0

    // Constants
    companion object {
        const val GROUND_Y = 0f
        const val MAX_X = 1000f
        const val MIN_X = 0f
        const val GRAVITY = 1.4f
        const val JUMP_FORCE = 26f
        const val MAX_HEALTH = 100f
        const val MAX_ENERGY = 100f
    }

    fun reset() {
        health = MAX_HEALTH
        energy = 0f
        state = FighterState.IDLE
        stateFrame = 0
        vx = 0f
        vy = 0f
        y = GROUND_Y
        isShieldFlashing = false
        shieldFlashTimer = 0
        comboKeys.clear()
        activeComboText = null
        comboTimer = 0
    }

    /**
     * Set state with frame reset
     */
    fun changeState(newState: FighterState) {
        if (state == FighterState.DEFEATED && newState != FighterState.IDLE) return // Dead cannot transition!
        if (state != newState) {
            state = newState
            stateFrame = 0
        }
    }

    /**
     * Input actions called by controller or keyboard
     */
    fun moveLeft() {
        if (canMove()) {
            vx = -type.moveSpeed
            isFacingRight = false
            changeState(FighterState.WALKING)
        }
    }

    fun moveRight() {
        if (canMove()) {
            vx = type.moveSpeed
            isFacingRight = true
            changeState(FighterState.WALKING)
        }
    }

    fun runLeft() {
        if (canMove()) {
            vx = -type.moveSpeed * 1.6f
            isFacingRight = false
            changeState(FighterState.RUNNING)
        }
    }

    fun runRight() {
        if (canMove()) {
            vx = type.moveSpeed * 1.6f
            isFacingRight = true
            changeState(FighterState.RUNNING)
        }
    }

    fun jump() {
        if (canMove() && y == GROUND_Y) {
            vy = JUMP_FORCE
            changeState(FighterState.JUMP_UP)
            GameAudio.playSound(SoundType.SELECT)
        }
    }

    fun block(active: Boolean) {
        if (canMove() || state == FighterState.BLOCKING) {
            if (active) {
                vx = 0f
                changeState(FighterState.BLOCKING)
            } else if (state == FighterState.BLOCKING) {
                changeState(FighterState.IDLE)
            }
        }
    }

    fun punch(): Boolean {
        if (canAttack()) {
            vx = if (isFacingRight) type.moveSpeed * 0.4f else -type.moveSpeed * 0.4f // minor lunge
            changeState(FighterState.PUNCHING)
            recordComboKey("P")
            GameAudio.playSound(SoundType.HIT_LIGHT)
            return true
        }
        return false
    }

    fun kick(): Boolean {
        if (canAttack()) {
            vx = if (isFacingRight) type.moveSpeed * 0.7f else -type.moveSpeed * 0.7f // heavier lunge
            changeState(FighterState.KICKING)
            recordComboKey("K")
            GameAudio.playSound(SoundType.HIT_HEAVY)
            return true
        }
        return false
    }

    fun triggerSpecial(): Projectile? {
        if (canAttack() && energy >= 50f) {
            energy -= 50f
            vx = if (isFacingRight) -3f else 3f // recoil
            changeState(FighterState.SPECIAL)
            GameAudio.playSound(SoundType.SPECIAL_LAUNCH)

            val projX = if (isFacingRight) x + 80f else x - 80f
            val projY = y + 130f
            val speed = if (isFacingRight) 20f else -20f
            val style = if (type == CharacterType.ALAMGIR) ProjectileStyle.FIRE_FIST else ProjectileStyle.ELECTRIC_STAR

            return Projectile(
                x = projX,
                y = projY,
                vx = speed,
                isFacingRight = isFacingRight,
                ownerId = id,
                damage = type.strength.toFloat() * 1.5f,
                style = style
            )
        }
        return null
    }

    fun canMove(): Boolean {
        return state in listOf(FighterState.IDLE, FighterState.WALKING, FighterState.RUNNING, FighterState.JUMP_UP, FighterState.JUMP_FALL)
    }

    fun canAttack(): Boolean {
        return state in listOf(FighterState.IDLE, FighterState.WALKING, FighterState.RUNNING, FighterState.JUMP_UP, FighterState.JUMP_FALL, FighterState.BLOCKING)
    }

    private fun recordComboKey(key: String) {
        val now = System.currentTimeMillis()
        if (now - lastKeyTime > 1500) {
            comboKeys.clear()
        }
        lastKeyTime = now
        comboKeys.add(key)
        if (comboKeys.size > 3) {
            comboKeys.removeAt(0)
        }

        // Check patterns
        val keySequence = comboKeys.joinToString("-")
        if (keySequence == "P-P-K") {
            activeComboText = "BREAKER COMBO!"
            comboTimer = 60
            energy = (energy + 30f).coerceAtMost(MAX_ENERGY)
            GameAudio.playSound(SoundType.COMBO)
        } else if (keySequence == "K-P-P") {
            activeComboText = "FIGHTER CRUNCH!"
            comboTimer = 60
            energy = (energy + 25f).coerceAtMost(MAX_ENERGY)
            GameAudio.playSound(SoundType.COMBO)
        } else if (comboKeys.size == 2 && keySequence == "P-K") {
            activeComboText = "QUICK CRUSH!"
            comboTimer = 50
            energy = (energy + 10f).coerceAtMost(MAX_ENERGY)
        }
    }

    /**
     * Primary physics update run at 60fps
     */
    fun update(opponent: Fighter) {
        stateFrame++
        
        // Horizontal deceleration/limiters
        if (state != FighterState.WALKING && state != FighterState.RUNNING) {
            vx *= 0.82f // friction
            if (abs(vx) < 0.2f) vx = 0f
        }

        // Gravity acceleration
        if (y > GROUND_Y) {
            vy -= GRAVITY
            y += vy
            if (y <= GROUND_Y) {
                y = GROUND_Y
                vy = 0f
                if (state == FighterState.JUMP_FALL || state == FighterState.JUMP_UP) {
                    changeState(FighterState.IDLE)
                }
            } else {
                if (vy < 0) changeState(FighterState.JUMP_FALL)
            }
        } else {
            y = GROUND_Y
            vy = 0f
        }

        // Update positions
        x += vx
        x = x.coerceIn(MIN_X + width / 2, MAX_X - width / 2)

        // Shield flash cooling down
        if (isShieldFlashing) {
            shieldFlashTimer--
            if (shieldFlashTimer <= 0) {
                isShieldFlashing = false
            }
        }

        // Combo timer fade
        if (comboTimer > 0) {
            comboTimer--
            if (comboTimer <= 0) {
                activeComboText = null
            }
        }

        // AI behavior
        if (isRobot) {
            updateAi(opponent)
        }

        // Attack recovery animations handling
        if (state == FighterState.PUNCHING && stateFrame > 15) {
            changeState(FighterState.IDLE)
        }
        if (state == FighterState.KICKING && stateFrame > 20) {
            changeState(FighterState.IDLE)
        }
        if (state == FighterState.SPECIAL && stateFrame > 25) {
            changeState(FighterState.IDLE)
        }
        if (state == FighterState.HIT && stateFrame > 14) {
            changeState(FighterState.IDLE)
        }
    }

    /**
     * Simple reactive, challenging Offline bot AI logic
     */
    private fun updateAi(opponent: Fighter) {
        val dx = opponent.x - x
        val distance = abs(dx)
        
        // Turn towards opponent
        isFacingRight = dx > 0
        
        // Dead or victory bots stop fighting
        if (opponent.state == FighterState.DEFEATED || state == FighterState.VICTORY) return

        // Make occasional random decisions to feel natural
        val decisionRoll = (stateFrame % 40 == 0)

        if (decisionRoll) {
            if (distance > 350f) {
                // Far - move closer or run
                if (Math.random() < 0.4 && opponent.state == FighterState.SPECIAL) {
                    jump() // jump avoid projectiles
                } else {
                    if (dx > 0) runRight() else runLeft()
                }
            } else if (distance > 120f) {
                // Mid range - walk or charge energy
                if (Math.random() < 0.7) {
                    if (dx > 0) moveRight() else moveLeft()
                } else {
                    block(true)
                }
            } else {
                // Close range combat
                block(false) // release guard
                val choice = Math.random()
                when {
                    choice < 0.35 -> punch()
                    choice < 0.65 -> kick()
                    choice < 0.85 && energy >= 50f -> {
                        // Throw special
                        // handled by triggering fight logic directly
                    }
                    else -> block(true) // guard combat
                }
            }
        }

        // Emergency action: block if opponent is attacking in front
        val frontAttacking = opponent.state in listOf(FighterState.PUNCHING, FighterState.KICKING)
        if (frontAttacking && distance < 180f && Math.random() < 0.68) {
            block(true)
        }
    }

    /**
     * Called when taking damage from punches, kicks, or projectiles
     */
    fun takeHit(damageAmount: Float, heavyKnockback: Boolean) {
        if (state == FighterState.DEFEATED || state == FighterState.VICTORY) return

        if (state == FighterState.BLOCKING) {
            // Guard state - absorb 86% of incoming damage, trigger shield spark
            health -= (damageAmount * 0.14f)
            energy = (energy + 4f).coerceAtMost(MAX_ENERGY)
            isShieldFlashing = true
            shieldFlashTimer = 10
            GameAudio.playSound(SoundType.BLOCK)
        } else {
            // Direct hit state
            health -= damageAmount
            energy = (energy + damageAmount * 0.45f).coerceAtMost(MAX_ENERGY) // charge up on hits!
            changeState(FighterState.HIT)
            vx = if (isFacingRight) -4.5f else 4.5f // light knockback
            if (heavyKnockback) {
                vx = if (isFacingRight) -10f else 10f // heavy slide
                vy = 3f // minor visual jump pop
            }
            GameAudio.playSound(if (heavyKnockback) SoundType.HIT_HEAVY else SoundType.HIT_LIGHT)
        }

        if (health <= 0f) {
            health = 0f
            changeState(FighterState.DEFEATED)
            GameAudio.playSound(SoundType.KO_SLOW_MO)
        }
    }
}
