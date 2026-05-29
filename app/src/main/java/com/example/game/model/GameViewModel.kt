package com.example.game.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.audio.GameAudio
import com.example.game.audio.SoundType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sin

enum class GameScreen {
    LOGO_INTRO,
    MAIN_MENU,
    CHARACTER_SELECT,
    FIGHT_ARENA,
    HOW_TO_PLAY
}

class GameViewModel : ViewModel() {

    // Central UI Screen routes
    var currentScreen by mutableStateOf(GameScreen.LOGO_INTRO)
        private set

    // Fighter entities
    var player1 by mutableStateOf(Fighter(1, CharacterType.ALAMGIR, 250f))
        private set
    var player2 by mutableStateOf(Fighter(2, CharacterType.KHORSHED, 750f))
        private set

    // Entities in flight
    val projectiles = mutableStateListOf<Projectile>()
    val damageTexts = mutableStateListOf<DamageText>()
    val activeFrictionSparks = mutableStateListOf<Pair<Float, Float>>() // Coordinates to spawn sparks

    // Arena Selection
    var selectedArena by mutableStateOf(ArenaType.ROOFTOP)

    // Game Configs
    var isVsAi by mutableStateOf(true)
    var isPaused by mutableStateOf(false)
    var roundsWonP1 by mutableStateOf(0)
    var roundsWonP2 by mutableStateOf(0)
    var matchTimer by mutableStateOf(99)
    var isMatchOver by mutableStateOf(false)

    // Screen Shake Offset
    var shakeX by mutableFloatStateOf(0f)
    var shakeY by mutableFloatStateOf(0f)
    var shakeTimer by mutableStateOf(0)

    // Cinematic Finishing Slow Motion
    var isSlowMo by mutableStateOf(false)
    private var slowMoTicks = 0

    // Combat register to prevent multiple hits per animation cycle
    private var p1HasLandedHit = false
    private var p2HasLandedHit = false

    // Timing tracking
    private var secondCounterTimer = 0f

    init {
        // Start background music loop natively on app initialize
        viewModelScope.launch {
            GameAudio.startBgm()
        }
    }

    fun navigateTo(screen: GameScreen) {
        currentScreen = screen
        GameAudio.playSound(SoundType.SELECT)
        if (screen == GameScreen.FIGHT_ARENA) {
            setupMatch()
        }
    }

    /**
     * Set up characters and positions for a fresh fight
     */
    fun setupMatch() {
        val p1Char = player1.type
        val p2Char = player2.type

        player1 = Fighter(1, p1Char, 250f, isRobot = false)
        player2 = Fighter(2, p2Char, 750f, isRobot = isVsAi)

        projectiles.clear()
        damageTexts.clear()
        activeFrictionSparks.clear()

        isPaused = false
        matchTimer = 99
        isMatchOver = false
        secondCounterTimer = 0f
        isSlowMo = false
        slowMoTicks = 0

        p1HasLandedHit = false
        p2HasLandedHit = false

        GameAudio.playSound(SoundType.READY_FIGHT)
    }

    fun restartMatch() {
        roundsWonP1 = 0
        roundsWonP2 = 0
        setupMatch()
    }

    fun togglePause() {
        isPaused = !isPaused
        GameAudio.playSound(SoundType.SELECT)
    }

    fun changePlayer1Character(type: CharacterType) {
        player1 = Fighter(1, type, 250f, isRobot = false)
        GameAudio.playSound(SoundType.SELECT)
    }

    fun changePlayer2Character(type: CharacterType) {
        player2 = Fighter(2, type, 750f, isRobot = isVsAi)
        GameAudio.playSound(SoundType.SELECT)
    }

    fun setMatchVsAi(vsAi: Boolean) {
        isVsAi = vsAi
        player2 = Fighter(2, player2.type, 750f, isRobot = vsAi)
        GameAudio.playSound(SoundType.SELECT)
    }

    /**
     * Spawn screen shake values
     */
    private fun triggerScreenShake(ticks: Int) {
        shakeTimer = ticks
    }

    /**
     * Add floating impact text
     */
    private fun spawnDamageText(text: String, x: Float, y: Float, color: Color) {
        damageTexts.add(DamageText(text, x, y, color = color))
    }

    /**
     * Trigger heavy impact slow motion finisher look
     */
    private fun triggerSlowMoFinish() {
        isSlowMo = true
        slowMoTicks = 120 // ~2 seconds of extreme slow motion visual glorification
    }

    /**
     * Main 60hz game update tick
     */
    fun gameTick(delta: Float) {
        if (isPaused) return

        // Manage cinematic slow-down
        val currentSpeed = if (isSlowMo) {
            slowMoTicks--
            if (slowMoTicks <= 0) {
                isSlowMo = false
            }
            0.22f // 22% engine speed
        } else {
            1.0f
        }

        // Screen shake dampening
        if (shakeTimer > 0) {
            shakeTimer--
            shakeX = (Math.random() * 20 - 10).toFloat()
            shakeY = (Math.random() * 20 - 10).toFloat()
            if (shakeTimer == 0) {
                shakeX = 0f
                shakeY = 0f
            }
        }

        // Accumulate time towards timer countdown
        if (!isMatchOver) {
            secondCounterTimer += delta * currentSpeed
            if (secondCounterTimer >= 1.0f) {
                secondCounterTimer = 0f
                if (matchTimer > 0) {
                    matchTimer--
                    if (matchTimer == 0) {
                        endRoundByTime()
                    }
                }
            }
        }

        // Apply physical movements & AI reactions
        p1Update(currentSpeed)
        p2Update(currentSpeed)

        // Prevent ghost clipping - make bodies solid!
        solveSolidActorCollisions()

        // Update Projectiles trajectories
        updateProjectiles(currentSpeed)

        // Float and fade damage logs
        updateDamageLogs()

        // Check weapon reach collisions (fist/feet checks)
        checkAttackingCollisions()
    }

    private fun p1Update(speedMultiplier: Float) {
        val p1 = player1
        val p2 = player2

        // Record direction facing
        if (p1.state in listOf(FighterState.IDLE, FighterState.WALKING, FighterState.RUNNING)) {
            p1.isFacingRight = (p1.x < p2.x)
        }

        // Frame reset tracker
        val prevState = p1.state
        p1.update(p2)
        if (p1.state != prevState) {
            p1HasLandedHit = false // allow fresh hit registers on new attack frames
        }
    }

    private fun p2Update(speedMultiplier: Float) {
        val p1 = player1
        val p2 = player2

        if (p2.state in listOf(FighterState.IDLE, FighterState.WALKING, FighterState.RUNNING)) {
            p2.isFacingRight = (p2.x < p1.x)
        }

        val prevState = p2.state
        p2.update(p1)
        if (p2.state != prevState) {
            p2HasLandedHit = false
        }
    }

    /**
     * Resolves body overlaps. If two fighters collide, push them slightly back
     */
    private fun solveSolidActorCollisions() {
        val p1 = player1
        val p2 = player2
        val overlapThreshold = 95f // spacing threshold
        val currentDist = p2.x - p1.x

        if (abs(currentDist) < overlapThreshold) {
            val overlap = overlapThreshold - abs(currentDist)
            val push = overlap / 2.0f
            // Push apart respecting floor arena boundaries
            if (p1.x < p2.x) {
                p1.x = (p1.x - push).coerceAtLeast(Fighter.MIN_X + p1.width / 2)
                p2.x = (p2.x + push).coerceAtMost(Fighter.MAX_X - p2.width / 2)
            } else {
                p1.x = (p1.x + push).coerceAtMost(Fighter.MAX_X - p1.width / 2)
                p2.x = (p2.x - push).coerceAtLeast(Fighter.MIN_X + p2.width / 2)
            }
        }
    }

    /**
     * Calculate weapon/strike hitbox contacts
     */
    private fun checkAttackingCollisions() {
        if (isMatchOver) return

        val p1 = player1
        val p2 = player2
        val distance = abs(p2.x - p1.x)
        val verticalOverlap = abs(p1.y - p2.y) < 160f // both on ground or similar heights

        // Player 1 attacks Player 2
        if (p1.state == FighterState.PUNCHING && !p1HasLandedHit && verticalOverlap) {
            val reach = 125f
            val correctSide = if (p1.isFacingRight) (p2.x > p1.x) else (p2.x < p1.x)
            if (correctSide && distance < reach + 40f) {
                p1HasLandedHit = true
                damageOpponent(attacker = p1, defender = p2, baseDmg = p1.type.strength.toFloat(), specialEffect = "FIRE")
            }
        }

        if (p1.state == FighterState.KICKING && !p1HasLandedHit && verticalOverlap) {
            val reach = 160f
            val correctSide = if (p1.isFacingRight) (p2.x > p1.x) else (p2.x < p1.x)
            if (correctSide && distance < reach + 40f) {
                p1HasLandedHit = true
                damageOpponent(attacker = p1, defender = p2, baseDmg = p1.type.strength * 1.3f, isHeavy = true, specialEffect = "FIRE")
            }
        }

        // Player 2 attacks Player 1
        if (p2.state == FighterState.PUNCHING && !p2HasLandedHit && verticalOverlap) {
            val reach = 125f
            val correctSide = if (p2.isFacingRight) (p1.x > p2.x) else (p1.x < p2.x)
            if (correctSide && distance < reach + 40f) {
                p2HasLandedHit = true
                damageOpponent(attacker = p2, defender = p1, baseDmg = p2.type.strength.toFloat(), specialEffect = "ELECTRIC")
            }
        }

        if (p2.state == FighterState.KICKING && !p2HasLandedHit && verticalOverlap) {
            val reach = 160f
            val correctSide = if (p2.isFacingRight) (p1.x > p2.x) else (p1.x < p2.x)
            if (correctSide && distance < reach + 40f) {
                p2HasLandedHit = true
                damageOpponent(attacker = p2, defender = p1, baseDmg = p2.type.strength * 1.3f, isHeavy = true, specialEffect = "ELECTRIC")
            }
        }
    }

    private fun damageOpponent(attacker: Fighter, defender: Fighter, baseDmg: Float, isHeavy: Boolean = false, specialEffect: String) {
        val prevDefState = defender.state
        val prevHealth = defender.health

        // Apply hit
        defender.takeHit(baseDmg, heavyKnockback = isHeavy)

        // UI Feedback & Animations
        val pointsDmg = prevHealth - defender.health
        triggerScreenShake(if (isHeavy) 15 else 8)

        val dmgColor = if (defender.state == FighterState.BLOCKING) Color.LightGray else Color.Red
        val titleDmg = if (defender.state == FighterState.BLOCKING) "BLOCKED!" else "-${pointsDmg.toInt()} HP"
        
        spawnDamageText(
            text = titleDmg,
            x = defender.x,
            y = defender.y + defender.height - 40f,
            color = dmgColor
        )

        // Spars friction flashes
        activeFrictionSparks.add(Pair(defender.x, defender.y + 120f))
        if (activeFrictionSparks.size > 8) activeFrictionSparks.removeAt(0)

        // Combo text amplification
        if (attacker.activeComboText != null && attacker.comboTimer == 60) {
            spawnDamageText(attacker.activeComboText!!, attacker.x, attacker.y + attacker.height, Color.Yellow)
        }

        // Check if round-ending KO occurred
        if (defender.health <= 0f) {
            p1HasLandedHit = true
            p2HasLandedHit = true
            triggerSlowMoFinish()
            endRound(winnerId = attacker.id)
        }
    }

    /**
     * Trajectory & collision logic for special power elements
     */
    private fun updateProjectiles(currentSpeed: Float) {
        val speedFactor = currentSpeed

        val iterator = projectiles.iterator()
        while (iterator.hasNext()) {
            val proj = iterator.next()
            proj.x += proj.vx * speedFactor

            // Check if offscreen
            if (proj.x < -100f || proj.x > 1100f) {
                proj.active = false
                iterator.remove()
                continue
            }

            // Collide checks with players
            val target = if (proj.ownerId == 1) player2 else player1
            val dist = abs(proj.x - target.x)
            val verticalOverlap = abs(proj.y - (target.y + 110f)) < 120f

            if (dist < proj.radius + (target.width / 2) && verticalOverlap) {
                // Sound and hit register
                proj.active = false
                iterator.remove()

                damageOpponent(
                    attacker = if (proj.ownerId == 1) player1 else player2,
                    defender = target,
                    baseDmg = proj.damage,
                    isHeavy = true,
                    specialEffect = if (proj.style == ProjectileStyle.FIRE_FIST) "FIRE" else "ELECTRIC"
                )
            }
        }
    }

    private fun updateDamageLogs() {
        val iterator = damageTexts.iterator()
        while (iterator.hasNext()) {
            val packet = iterator.next()
            packet.lifetimeFrames--
            packet.y += 1.5f // float slightly upwards
            packet.opacity = (packet.lifetimeFrames / 45f).coerceIn(0.0f, 1.0f)
            if (packet.lifetimeFrames <= 0) {
                iterator.remove()
            }
        }
    }

    /**
     * Trigger Player 1 Attack movements (Called by UI Controller or PC keyboard)
     */
    fun triggerPlayer1Action(action: String) {
        if (isPaused || isMatchOver) return
        when (action) {
            "WALK_LEFT" -> player1.moveLeft()
            "WALK_RIGHT" -> player1.moveRight()
            "RUN_LEFT" -> player1.runLeft()
            "RUN_RIGHT" -> player1.runRight()
            "JUMP" -> player1.jump()
            "BLOCK_ON" -> player1.block(true)
            "BLOCK_OFF" -> player1.block(false)
            "PUNCH" -> player1.punch()
            "KICK" -> player1.kick()
            "SPECIAL" -> {
                val proj = player1.triggerSpecial()
                if (proj != null) projectiles.add(proj)
            }
        }
    }

    /**
     * Trigger Player 2/AI movements (Used for PC local split controller)
     */
    fun triggerPlayer2Action(action: String) {
        if (isPaused || isMatchOver || isVsAi) return
        when (action) {
            "WALK_LEFT" -> player2.moveLeft()
            "WALK_RIGHT" -> player2.moveRight()
            "JUMP" -> player2.jump()
            "BLOCK_ON" -> player2.block(true)
            "BLOCK_OFF" -> player2.block(false)
            "PUNCH" -> player2.punch()
            "KICK" -> player2.kick()
            "SPECIAL" -> {
                val proj = player2.triggerSpecial()
                if (proj != null) projectiles.add(proj)
            }
        }
    }

    private fun endRoundByTime() {
        if (isMatchOver) return
        val p1H = player1.health
        val p2H = player2.health
        val winnerId = if (p1H > p2H) 1 else if (p2H > p1H) 2 else 0 // 0 = draw
        endRound(winnerId)
    }

    private fun endRound(winnerId: Int) {
        isMatchOver = true

        if (winnerId == 1) {
            roundsWonP1++
            player1.changeState(FighterState.VICTORY)
            player2.changeState(FighterState.DEFEATED)
        } else if (winnerId == 2) {
            roundsWonP2++
            player2.changeState(FighterState.VICTORY)
            player1.changeState(FighterState.DEFEATED)
        } else {
            // Draw state
            player1.changeState(FighterState.IDLE)
            player2.changeState(FighterState.IDLE)
        }

        // Play victory voice/chime sound effects
        viewModelScope.launch {
            GameAudio.playSound(SoundType.COMBO)
        }
    }

    // Clean up synth loops on exit lifecycle
    override fun onCleared() {
        GameAudio.stopBgm()
        super.onCleared()
    }
}
