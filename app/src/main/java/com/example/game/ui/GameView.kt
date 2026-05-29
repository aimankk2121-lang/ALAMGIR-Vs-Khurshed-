package com.example.game.ui

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.audio.GameAudio
import com.example.game.audio.SoundType
import com.example.game.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameViewMain(viewModel: GameViewModel) {
    val screenState = viewModel.currentScreen

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF0F0F16) // Core deep fighting void black
    ) {
        Crossfade(
            targetState = screenState,
            animationSpec = tween(durationMillis = 400),
            label = "ScreenTransition"
        ) { activeScreen ->
            when (activeScreen) {
                GameScreen.LOGO_INTRO -> LogoIntroScreen(viewModel)
                GameScreen.MAIN_MENU -> MainMenuScreen(viewModel)
                GameScreen.CHARACTER_SELECT -> CharacterSelectScreen(viewModel)
                GameScreen.FIGHT_ARENA -> FightArenaScreen(viewModel)
                GameScreen.HOW_TO_PLAY -> HowToPlayScreen(viewModel)
            }
        }
    }
}

/**
 * 1. ANIMATED LOGO INTRO SCREEN
 */
@Composable
fun LogoIntroScreen(viewModel: GameViewModel) {
    var animTrigger by remember { mutableStateOf(false) }
    val bounceAnim by animateFloatAsState(
        targetValue = if (animTrigger) 1.0f else 0.0f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessLow),
        label = "LogoBounce"
    )
    val opacityAnim by animateFloatAsState(
        targetValue = if (animTrigger) 1.0f else 0.0f,
        animationSpec = tween(durationMillis = 1000),
        label = "LogoOpacity"
    )

    LaunchedEffect(Unit) {
        delay(200)
        animTrigger = true
        GameAudio.playSound(SoundType.READY_FIGHT)
        delay(2200)
        viewModel.navigateTo(GameScreen.MAIN_MENU)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF2C1930), Color(0xFF0C0912)),
                    radius = 1200f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "CHAMPIONSHIP ARENA",
                fontSize = 15.sp,
                color = Color(0xFFF5A623),
                fontWeight = FontWeight.Bold,
                letterSpacing = 5.sp,
                modifier = Modifier
                    .scale(bounceAnim)
                    .padding(bottom = 12.dp)
            )

            // Dynamic Title Logo
            Box(
                modifier = Modifier
                    .scale(bounceAnim * 1.1f)
                    .graphicsLayer(alpha = opacityAnim)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                // Background Flame aura glow
                Box(
                    modifier = Modifier
                        .size(310.dp, 100.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFFF3B30).copy(alpha = 0.45f), Color.Transparent)
                            )
                        )
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ALAMGIR",
                        fontSize = 42.sp,
                        color = Color(0xFFE63946),
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.displayLarge.copy(
                            shadow = Shadow(Color.Black, Offset(3f, 3f), 10f)
                        )
                    )
                    Text(
                        text = " VS ",
                        fontSize = 24.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Light,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    Text(
                        text = "KHORSHED",
                        fontSize = 42.sp,
                        color = Color(0xFF38B6FF),
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.displayLarge.copy(
                            shadow = Shadow(Color.Black, Offset(-3f, -3f), 10f)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            CircularProgressIndicator(
                color = Color(0xFFE63946),
                strokeWidth = 3.dp,
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "LOADING GRAPHICS...",
                color = Color.White.copy(alpha = 0.45f),
                fontSize = 11.sp,
                letterSpacing = 2.sp
            )
        }
    }
}

/**
 * 2. ARCADE RETRO STYLISH MAIN MENU SCREEN
 */
@Composable
fun MainMenuScreen(viewModel: GameViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF020617))
                )
            )
    ) {
        // Glowing decorative ambient light trails
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0xFF3B82F6).copy(alpha = 0.15f),
                radius = 450f,
                center = Offset(size.width * 0.15f, size.height * 0.2f)
            )
            drawCircle(
                color = Color(0xFFEF4444).copy(alpha = 0.12f),
                radius = 400f,
                center = Offset(size.width * 0.85f, size.height * 0.8f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Title
            Column(
                modifier = Modifier.padding(top = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ALAMGIR VS KHORSHED",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 2.sp,
                    style = MaterialTheme.typography.displayMedium,
                    modifier = Modifier.drawBehind {
                        drawLine(
                            color = Color(0xFFF5A623),
                            start = Offset(0f, size.height + 8.dp.toPx()),
                            end = Offset(size.width, size.height + 8.dp.toPx()),
                            strokeWidth = 3.dp.toPx()
                        )
                    }
                )

                Text(
                    text = "2D RETRO ACTION CHAMPIONSHIP",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.6f),
                    letterSpacing = 4.sp,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            // Central selections
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.width(360.dp)
            ) {
                MenuButton(
                    text = "VS SYSTEM AI (1 PLAYER)",
                    tagText = "HOT",
                    accentColor = Color(0xFFEF4444),
                    testTag = "btn_vs_ai"
                ) {
                    viewModel.setMatchVsAi(true)
                    viewModel.navigateTo(GameScreen.CHARACTER_SELECT)
                }

                MenuButton(
                    text = "VERSUS LOCAL (SPLIT CONTROLS)",
                    tagText = "2P",
                    accentColor = Color(0xFF3B82F6),
                    testTag = "btn_vs_local"
                ) {
                    viewModel.setMatchVsAi(false)
                    viewModel.navigateTo(GameScreen.CHARACTER_SELECT)
                }

                MenuButton(
                    text = "HOW TO PLAY & CONTROLS",
                    tagText = "HELP",
                    accentColor = Color(0xFF10B981),
                    testTag = "btn_how_to_play"
                ) {
                    viewModel.navigateTo(GameScreen.HOW_TO_PLAY)
                }
            }

            // Footer credits with system status
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PORTABLE VERSION v1.2",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.35f),
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "PLAY OFFLINE • KOTLIN ENGINE",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.35f),
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun MenuButton(
    text: String,
    tagText: String? = null,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .shadow(4.dp, RoundedCornerShape(12.dp))
            .background(Color(0xFF1E293B), RoundedCornerShape(12.dp))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 18.dp, horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Square decorative color indicator
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(accentColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = text,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 0.5.sp
                )
            }

            if (tagText != null) {
                Box(
                    modifier = Modifier
                        .background(accentColor.copy(alpha = 0.25f), RoundedCornerShape(4.dp))
                        .border(1.dp, accentColor, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = tagText,
                        fontSize = 10.sp,
                        color = accentColor,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

/**
 * 3. CHARACTER SELECTION MENU WITH STATS PANEL
 */
@Composable
fun CharacterSelectScreen(viewModel: GameViewModel) {
    val selectedP1 = viewModel.player1.type
    val selectedP2 = viewModel.player2.type
    val isVsAi = viewModel.isVsAi

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F111A), Color(0xFF1A1D2B))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo(GameScreen.MAIN_MENU) },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowLeft,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Text(
                    text = "SELECT YOUR FIGHTERS",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 1.sp
                )

                // Small decorative space
                Spacer(modifier = Modifier.size(48.dp))
            }

            // Custom Split Configuration Layout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.0f)
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Left Panel: Player 1 Customizer
                Box(
                    modifier = Modifier
                        .weight(1.0f)
                        .fillMaxHeight()
                        .background(Color(0xFF161924), RoundedCornerShape(16.dp))
                        .border(
                            2.dp,
                            if (selectedP1 == CharacterType.ALAMGIR) Color(0xFFE63946) else Color(0xFF38B6FF),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(16.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = "PLAYER 1 CONTROLLER",
                            color = Color(0xFFF5A623),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )

                        // Selector Chips
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CharacterSelectorCard(
                                char = CharacterType.ALAMGIR,
                                isSelected = (selectedP1 == CharacterType.ALAMGIR),
                                testTag = "p1_select_alamgir"
                            ) {
                                viewModel.changePlayer1Character(CharacterType.ALAMGIR)
                            }

                            CharacterSelectorCard(
                                char = CharacterType.KHORSHED,
                                isSelected = (selectedP1 == CharacterType.KHORSHED),
                                testTag = "p1_select_khorshed"
                            ) {
                                viewModel.changePlayer1Character(CharacterType.KHORSHED)
                            }
                        }

                        // Detailed stats
                        CharacterStatsView(selectedP1)
                    }
                }

                // Right Panel: Player 2 / AI Setup
                Box(
                    modifier = Modifier
                        .weight(1.0f)
                        .fillMaxHeight()
                        .background(Color(0xFF161924), RoundedCornerShape(16.dp))
                        .border(
                            2.dp,
                            if (selectedP2 == CharacterType.KHORSHED) Color(0xFF38B6FF) else Color(0xFFE63946),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(16.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = if (isVsAi) "SYSTEM BOT OPPONENT" else "PLAYER 2 CONTROLLER",
                            color = Color(0xFFF5A623),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CharacterSelectorCard(
                                char = CharacterType.ALAMGIR,
                                isSelected = (selectedP2 == CharacterType.ALAMGIR),
                                testTag = "p2_select_alamgir"
                            ) {
                                viewModel.changePlayer2Character(CharacterType.ALAMGIR)
                            }

                            CharacterSelectorCard(
                                char = CharacterType.KHORSHED,
                                isSelected = (selectedP2 == CharacterType.KHORSHED),
                                testTag = "p2_select_khorshed"
                            ) {
                                viewModel.changePlayer2Character(CharacterType.KHORSHED)
                            }
                        }

                        CharacterStatsView(selectedP2)
                    }
                }
            }

            // Arena Selector Row Drawer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF10131E), RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "CHAMPIONSHIP BATTLE ARENA",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ArenaType.values().forEach { arena ->
                        val isSel = (viewModel.selectedArena == arena)
                        Box(
                            modifier = Modifier
                                .weight(1.0f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) Color(0xFF2B2D42) else Color(0xFF1E293B))
                                .border(
                                    1.dp,
                                    if (isSel) Color(0xFFF5A623) else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    viewModel.selectedArena = arena
                                    GameAudio.playSound(SoundType.SELECT)
                                }
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = arena.title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.White else Color.White.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = arena.subtitle.take(24) + "...",
                                    fontSize = 8.sp,
                                    color = Color.White.copy(alpha = 0.4f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // FIGHT ACTION BUTTON
            Button(
                onClick = { viewModel.navigateTo(GameScreen.FIGHT_ARENA) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE63946)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_start_fight")
                    .padding(vertical = 4.dp, horizontal = 2.dp)
                    .height(56.dp)
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Fight", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ENTER BATTLEFIELD",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp,
                    color = Color.White
                )
            }
        }
    }
}

// Extensions removed in favor of direct standard modifier calls

@Composable
fun CharacterSelectorCard(
    char: CharacterType,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val activeColor = if (char == CharacterType.ALAMGIR) Color(0xFFE63946) else Color(0xFF38B6FF)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) activeColor.copy(alpha = 0.15f) else Color(0xFF1E2230))
            .border(
                1.3.dp,
                if (isSelected) activeColor else Color.Transparent,
                RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Character Mini Avatar
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(activeColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = char.charName.first().toString(),
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = char.charName,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.8f)
            )
            Text(
                text = if (char == CharacterType.ALAMGIR) "Power Brawler" else "Speed Boxer",
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.45f)
            )
        }
    }
}

@Composable
fun CharacterStatsView(char: CharacterType) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = char.description,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.65f),
            minLines = 3,
            lineHeight = 15.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        // STRENGTH METER
        StatProgressLine(
            title = "STRIKING ATTACK",
            value = if (char == CharacterType.ALAMGIR) 0.88f else 0.62f,
            barColor = Color(0xFFE63946)
        )

        // SPEED METER
        StatProgressLine(
            title = "SPEED MOBILITY",
            value = if (char == CharacterType.ALAMGIR) 0.58f else 0.94f,
            barColor = Color(0xFF38B6FF)
        )

        // SPECIAL MOVE METER
        StatProgressLine(
            title = "SPECIAL: ${char.specialAttackName.uppercase()}",
            value = 0.75f,
            barColor = Color(0xFFF5A623)
        )
    }
}

@Composable
fun StatProgressLine(title: String, value: Float, barColor: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, fontSize = 9.sp, color = Color.White.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)
            Text("${(value * 100).toInt()}%", fontSize = 9.sp, color = Color.White.copy(alpha = 0.8f))
        }
        LinearProgressIndicator(
            progress = { value },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp, bottom = 4.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = barColor,
            trackColor = Color.White.copy(alpha = 0.1f)
        )
    }
}

/**
 * 4. INTERACTIVE COMBAT BATTLE ARENA (60FPS GAME LOOP RENDERING IN CANVAS + HUD)
 */
@Composable
fun FightArenaScreen(viewModel: GameViewModel) {
    val coroutineScope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }

    val p1 = viewModel.player1
    val p2 = viewModel.player2
    val arena = viewModel.selectedArena

    // 60FPS high-speed loop driver
    LaunchedEffect(key1 = viewModel.isPaused, key2 = viewModel.isMatchOver) {
        var lastTime = System.nanoTime()
        while (isActive) {
            if (!viewModel.isPaused && !viewModel.isMatchOver) {
                val now = System.nanoTime()
                val elapsedSeconds = (now - lastTime) / 1_000_000_000f
                lastTime = now

                // Step physics using high-precision tick rates
                viewModel.gameTick(elapsedSeconds.coerceIn(0.005f, 0.05f))
            } else {
                lastTime = System.nanoTime()
            }
            delay(16) // tick roughly at ~60fps
        }
    }

    // Force keyboard accessibility focus on load for PC
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            // Map PC keyboard bindings (W, A, S, D, J, K, L, Space, Escape, etc.)
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    when (keyEvent.key) {
                        Key.A -> {
                            viewModel.triggerPlayer1Action("RUN_LEFT")
                            true
                        }
                        Key.D -> {
                            viewModel.triggerPlayer1Action("RUN_RIGHT")
                            true
                        }
                        Key.W -> {
                            viewModel.triggerPlayer1Action("JUMP")
                            true
                        }
                        Key.S -> {
                            viewModel.triggerPlayer1Action("BLOCK_ON")
                            true
                        }
                        Key.J -> {
                            viewModel.triggerPlayer1Action("PUNCH")
                            true
                        }
                        Key.K -> {
                            viewModel.triggerPlayer1Action("KICK")
                            true
                        }
                        Key.L -> {
                            viewModel.triggerPlayer1Action("SPECIAL")
                            true
                        }

                        // Player 2 Controls (PC Keyboard Arrow / alternate bindings I, J, K, L style or NumPad)
                        Key.NumPad4 -> {
                            viewModel.triggerPlayer2Action("WALK_LEFT")
                            true
                        }
                        Key.NumPad6 -> {
                            viewModel.triggerPlayer2Action("WALK_RIGHT")
                            true
                        }
                        Key.NumPad8 -> {
                            viewModel.triggerPlayer2Action("JUMP")
                            true
                        }
                        Key.NumPad5 -> {
                            viewModel.triggerPlayer2Action("BLOCK_ON")
                            true
                        }
                        Key.NumPad1 -> {
                            viewModel.triggerPlayer2Action("PUNCH")
                            true
                        }
                        Key.NumPad2 -> {
                            viewModel.triggerPlayer2Action("KICK")
                            true
                        }
                        Key.NumPad3 -> {
                            viewModel.triggerPlayer2Action("SPECIAL")
                            true
                        }
                        Key.Escape, Key.P -> {
                            viewModel.togglePause()
                            true
                        }
                        else -> false
                    }
                } else if (keyEvent.type == KeyEventType.KeyUp) {
                    when (keyEvent.key) {
                        Key.S -> {
                            viewModel.triggerPlayer1Action("BLOCK_OFF")
                            true
                        }
                        Key.NumPad5 -> {
                            viewModel.triggerPlayer2Action("BLOCK_OFF")
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
            .background(Color(0xFF0C090D))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // TOP HUD (Health state displays & countdown)
            CombatStatusHud(viewModel)

            // COMBAT ARENA GRAPHICAL PANEL
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.0f)
                    .graphicsLayer(
                        translationX = viewModel.shakeX,
                        translationY = viewModel.shakeY
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // 1. Draw static and dynamic Arena Background layer
                    drawArenaBackground(arena)

                    // 2. Shadows on floor projected dynamically based on jumps
                    drawFeetShadow(p1)
                    drawFeetShadow(p2)

                    // 3. Render Fighters skeletal vector meshes, custom frames
                    drawFighterSkeletalMesh(p1)
                    drawFighterSkeletalMesh(p2)

                    // 4. Render energy/projectile layers in flight
                    drawActiveProjectiles(viewModel.projectiles)

                    // 5. Draw active hit sparkles
                    drawCombatParticles(viewModel.activeFrictionSparks)
                }

                // Floating damage texts drawn in overlay
                viewModel.damageTexts.forEach { damage ->
                    Box(
                        modifier = Modifier
                            .offset(
                                x = (damage.x / 1000f * maxWidth.value).dp - 24.dp,
                                y = (maxHeight.value - (damage.y / 450f * maxHeight.value) - 90f).dp
                            )
                            .graphicsLayer(alpha = damage.opacity)
                    ) {
                        Text(
                            text = damage.text,
                            color = damage.color,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                shadow = Shadow(Color.Black, Offset(2f, 2f), 8f)
                            )
                        )
                    }
                }

                // Pause indicator cover
                if (viewModel.isPaused) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "GAME PAUSED\nPRESS PAUSE OR 'P' TO RESUME",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            textAlign = TextAlign.Center,
                            letterSpacing = 2.sp
                        )
                    }
                }
            }

            // CONTROLLERS BOTTOM PANEL (MOBILE DPAD + STRIKE KEYPADS)
            CombatMobileGamepadOverlay(viewModel)
        }

        // POP-UP ROUND COMPLETE BANNER OVERLAY
        if (viewModel.isMatchOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .width(420.dp)
                        .padding(24.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF161924)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        val p1W = viewModel.player1.health > viewModel.player2.health
                        val winnerName = if (p1W) viewModel.player1.type.charName else viewModel.player2.type.charName
                        val winColor = if (p1W) Color(0xFFE63946) else Color(0xFF38B6FF)

                        Text(
                            text = "MATCH TERMINATED",
                            color = Color(0xFFF5A623),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 3.sp
                        )

                        Text(
                            text = "$winnerName VICTORY!",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = winColor,
                            textAlign = TextAlign.Center,
                            lineHeight = 30.sp
                        )

                        Text(
                            text = "SCORECARD\nPlayer 1: ${viewModel.roundsWonP1} wins | Opponent: ${viewModel.roundsWonP2} wins",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { viewModel.setupMatch() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE63946)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1.0f)
                                    .testTag("btn_rematch")
                            ) {
                                Text("REPLAY MATCH", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                            }

                            Button(
                                onClick = { viewModel.navigateTo(GameScreen.CHARACTER_SELECT) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1.0f)
                                    .testTag("btn_menu")
                            ) {
                                Text("CHARACTER SELECT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * ARENA RENDERER CANVAS EXTENSION
 */
fun DrawScope.drawArenaBackground(arena: ArenaType) {
    val w = size.width
    val h = size.height

    // Draw bottom ground ceiling first
    val groundHeight = h * 0.16f
    val floorY = h - groundHeight

    when (arena) {
        ArenaType.ROOFTOP -> {
            // SKY gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B)),
                    startY = 0f,
                    endY = floorY
                ),
                size = Size(w, floorY)
            )

            // Draw moon
            drawCircle(
                color = Color(0xFFFFFDF0),
                radius = 48f,
                center = Offset(w * 0.25f, h * 0.25f)
            )
            // Moon aura glow
            drawCircle(
                color = Color(0xFFFFFDF0).copy(alpha = 0.12f),
                radius = 80f,
                center = Offset(w * 0.25f, h * 0.25f)
            )

            // Draw Stars
            val starPositions = listOf(
                Offset(w * 0.1f, h * 0.1f), Offset(w * 0.45f, h * 0.15f), Offset(w * 0.65f, h * 0.12f),
                Offset(w * 0.82f, h * 0.22f), Offset(w * 0.9f, h * 0.08f), Offset(w * 0.38f, h * 0.06f)
            )
            starPositions.forEach { offset ->
                drawCircle(Color.White, radius = 2.4f, center = offset)
            }

            // Distant skyline buildings
            val buildings = listOf(
                Pair(w * 0.02f to w * 0.15f, h * 0.45f),
                Pair(w * 0.15f to w * 0.32f, h * 0.35f),
                Pair(w * 0.32f to w * 0.5f, h * 0.49f),
                Pair(w * 0.5f to w * 0.65f, h * 0.42f),
                Pair(w * 0.65f to w * 0.85f, h * 0.28f),
                Pair(w * 0.85f to w * 0.98f, h * 0.4f)
            )
            buildings.forEach { (range, heightVal) ->
                val (xStart, xEnd) = range
                val bWidth = xEnd - xStart
                val bHeight = floorY - heightVal
                // Solid building
                drawRect(
                    color = Color(0xFF090D16),
                    topLeft = Offset(xStart, heightVal),
                    size = Size(bWidth, bHeight)
                )
                // Windows inside buildings
                val columns = 3
                val rows = 5
                val cw = bWidth / (columns + 1)
                val rh = bHeight / (rows + 1)
                for (c in 1..columns) {
                    for (r in 1..rows) {
                        if ((c + r) % 3 == 0) {
                            val winX = xStart + c * cw
                            val winY = heightVal + r * rh
                            drawRect(
                                color = Color(0xFFF5A623).copy(alpha = 0.65f),
                                topLeft = Offset(winX, winY),
                                size = Size(6f, 10f)
                            )
                        }
                    }
                }
            }

            // Rooftop Floor Floor Line
            drawRect(
                color = Color(0xFF334155),
                topLeft = Offset(0f, floorY),
                size = Size(w, groundHeight)
            )
            // Warning neon line strip
            drawLine(
                color = Color(0xFFEF4444),
                start = Offset(0f, floorY),
                end = Offset(w, floorY),
                strokeWidth = 4f
            )
        }

        ArenaType.UNDERGROUND -> {
            // Masonry background brick theme
            drawRect(
                color = Color(0xFF1E1B18),
                size = Size(w, floorY)
            )

            // Red brick outlines
            val rowCount = 8
            val colCount = 14
            val rh = floorY / rowCount
            val cw = w / colCount
            for (r in 0 until rowCount) {
                val yOffset = r * rh
                drawLine(
                    color = Color.White.copy(alpha = 0.06f),
                    start = Offset(0f, yOffset),
                    end = Offset(w, yOffset),
                    strokeWidth = 2f
                )
                for (c in 0 until colCount) {
                    val shift = if (r % 2 == 0) cw / 2 else 0f
                    val xVal = c * cw + shift
                    drawLine(
                        color = Color.White.copy(alpha = 0.06f),
                        start = Offset(xVal, yOffset),
                        end = Offset(xVal, yOffset + rh),
                        strokeWidth = 2f
                    )
                }
            }

            // FIGHT CLUB Glowing neon tubes signage
            val neonX = w * 0.5f
            val neonY = h * 0.35f
            // Sign core glow
            drawRect(
                color = Color(0xFF1E1B18),
                topLeft = Offset(neonX - 160f, neonY - 45f),
                size = Size(320f, 95f)
            )
            drawRect(
                color = Color(0xFFFF007F).copy(alpha = 0.2f),
                topLeft = Offset(neonX - 170f, neonY - 50f),
                size = Size(340f, 105f),
                style = Stroke(width = 8f)
            )
            drawRect(
                color = Color(0xFFFF007F),
                topLeft = Offset(neonX - 160f, neonY - 45f),
                size = Size(320f, 95f),
                style = Stroke(width = 3f)
            )

            // Steel cages & decorative vertical heavy hanging chains
            val chainPositions = listOf(0.18f, 0.4f, 0.65f, 0.88f)
            chainPositions.forEach { chainFrac ->
                val chainX = w * chainFrac
                val linkH = 20f
                for (lc in 0 until 12) {
                    drawOval(
                        color = Color.Gray.copy(alpha = 0.32f),
                        topLeft = Offset(chainX - 4f, lc * linkH),
                        size = Size(8f, linkH * 1.2f),
                        style = Stroke(width = 2f)
                    )
                }
            }

            // Solid wooden combat floor
            drawRect(
                color = Color(0xFF2B1B15),
                topLeft = Offset(0f, floorY),
                size = Size(w, groundHeight)
            )
            // Metal nails detailing on wood lines
            val numBoards = 5
            val bHeight = groundHeight / numBoards
            for (bi in 1..numBoards) {
                val bY = floorY + bi * bHeight
                drawLine(
                    color = Color.Black.copy(alpha = 0.35f),
                    start = Offset(0f, bY),
                    end = Offset(w, bY),
                    strokeWidth = 3f
                )
            }
        }

        ArenaType.STREET -> {
            // Street dark asphalt background
            drawRect(
                color = Color(0xFF111116),
                size = Size(w, floorY)
            )

            // Graffiti Text sprayed behind fighters
            val graffitiY = h * 0.42f
            // (We represent graffiti artist spray blobs procedurally since we don't carry raw asset paths)
            drawCircle(Color(0xFFE63946).copy(alpha = 0.28f), radius = 95f, center = Offset(w * 0.3f, graffitiY))
            drawCircle(Color(0xFF38B6FF).copy(alpha = 0.25f), radius = 80f, center = Offset(w * 0.72f, graffitiY - 30f))

            // Streetlamp illumination cone casting shadows
            val lampX = w * 0.5f
            val lampHeadY = h * 0.12f
            // Yellow streetlight light cone
            val path = Path().apply {
                moveTo(lampX, lampHeadY)
                lineTo(lampX - 250f, floorY)
                lineTo(lampX + 250f, floorY)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFF5A623).copy(alpha = 0.33f), Color.Transparent)
                )
            )

            // Metal pole of streetlight
            drawLine(
                color = Color(0xFF454F5E),
                start = Offset(lampX, lampHeadY),
                end = Offset(lampX, 0f),
                strokeWidth = 10f
            )
            drawCircle(
                color = Color(0xFFF5A623),
                radius = 20f,
                center = Offset(lampX, lampHeadY)
            )

            // Pavement concrete floor curb
            drawRect(
                color = Color(0xFF1F1F24),
                topLeft = Offset(0f, floorY),
                size = Size(w, groundHeight)
            )
            // Sidewalk lane yellow separator DASHES
            val dashW = 60f
            val dashG = 40f
            val blockCount = (w / (dashW + dashG)).toInt()
            for (i in 0..blockCount) {
                drawRect(
                    color = Color(0xFFF5A623).copy(alpha = 0.78f),
                    topLeft = Offset(i * (dashW + dashG) + 12f, floorY + groundHeight * 0.4f),
                    size = Size(dashW, 6f)
                )
            }
        }
    }
}

/**
 * Dynamic character projection footprint shadows
 */
fun DrawScope.drawFeetShadow(fighter: Fighter) {
    if (fighter.state == FighterState.DEFEATED) return

    val w = size.width
    val h = size.height
    val groundHeight = h * 0.16f
    val floorY = h - groundHeight

    // Transform virtual coordinates (0..1000) into actual Canvas limits
    val actualX = fighter.x / 1000f * w
    val scaleFactor = (1.0f - fighter.y / 280f).coerceIn(0.2f, 1.0f)
    val shadowWidth = 110f * scaleFactor
    val shadowHeight = 24f * scaleFactor

    drawOval(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(actualX - shadowWidth / 2f, floorY - shadowHeight / 2f),
        size = Size(shadowWidth, shadowHeight)
    )
}

/**
 * 5. HIGH-DENSITY PROCEDURAL SKELETAL RENDERING ENGINE FOR FIGHTERS
 */
fun DrawScope.drawFighterSkeletalMesh(fighter: Fighter) {
    val canvasW = size.width
    val canvasH = size.height
    val floorY = canvasH - (canvasH * 0.16f)

    // Virtual physics space to pixels conversion
    val actorX = fighter.x / 1000f * canvasW
    // Reverse vertical offset since standard Canvas y direction is downwards
    val actorY = floorY - fighter.y - 12f // Offset offset spacing

    val frame = fighter.stateFrame
    val styleColor = Color(android.graphics.Color.parseColor(fighter.type.hexColor))
    val pColor = Color(android.graphics.Color.parseColor(fighter.type.subhexColor))

    withTransform({
        // Scale negative width horizontally when facing left to automatically mirror skeletal vectors
        if (!fighter.isFacingRight) {
            scale(-1.0f, 1.0f, pivot = Offset(actorX, actorY))
        }
    }) {
        // Core animations joint angles computations
        var torsoOffset = Offset(0f, 0f)
        var headOffset = Offset(0f, -170f)
        var actionArm = Offset(50f, -90f)
        var rearArm = Offset(-50f, -100f)
        var actionLeg = Offset(30f, 0f)
        var rearLeg = Offset(-30f, 0f)

        // Smooth breathing waves animation
        val breathSine = sin(frame * 0.18f) * 4f

        when (fighter.state) {
            FighterState.IDLE -> {
                torsoOffset = Offset(0f, breathSine)
                headOffset = Offset(0f, -170f + breathSine * 1.2f)
                actionArm = Offset(45f, -90f + breathSine)
                rearArm = Offset(-45f, -100f - breathSine)
                actionLeg = Offset(25f, 0f)
                rearLeg = Offset(-25f, 0f)
            }
            FighterState.WALKING, FighterState.RUNNING -> {
                val cycleSpeed = if (fighter.state == FighterState.RUNNING) 0.34f else 0.2f
                val amplitude = if (fighter.state == FighterState.RUNNING) 45f else 28f
                val runningOffset = sin(frame * cycleSpeed)
                
                torsoOffset = Offset(0f, abs(runningOffset) * 6f)
                headOffset = Offset(0f + runningOffset * 3f, -170f + abs(runningOffset) * 4f)
                
                // Arms swings in opposition
                actionArm = Offset(40f + runningOffset * amplitude, -90f)
                rearArm = Offset(-40f - runningOffset * amplitude, -100f)
                
                // Legs scissors
                actionLeg = Offset(runningOffset * amplitude * 1.5f, 0f)
                rearLeg = Offset(-runningOffset * amplitude * 1.5f, 0f)
            }
            FighterState.JUMP_UP -> {
                torsoOffset = Offset(0f, -5f)
                headOffset = Offset(0f, -175f)
                // Arms raised high
                actionArm = Offset(55f, -180f)
                rearArm = Offset(-40f, -170f)
                // Knees tucked
                actionLeg = Offset(20f, -30f)
                rearLeg = Offset(-20f, -25f)
            }
            FighterState.JUMP_FALL -> {
                torsoOffset = Offset(0f, 5f)
                headOffset = Offset(0f, -165f)
                // Arms spread wide falling
                actionArm = Offset(65f, -110f)
                rearArm = Offset(-60f, -110f)
                actionLeg = Offset(25f, -15f)
                rearLeg = Offset(-25f, -12f)
            }
            FighterState.PUNCHING -> {
                // Extended fast punch strike
                val punchExtend = if (frame < 8) frame * 16f else (15 - frame) * 16f
                torsoOffset = Offset(punchExtend * 0.15f, 2f)
                headOffset = Offset(punchExtend * 0.1f, -168f)
                // Leading fist flies out
                actionArm = Offset(45f + punchExtend.coerceIn(0f, 110f), -115f)
                rearArm = Offset(-35f, -90f) // guarding chest guard
            }
            FighterState.KICKING -> {
                // High horizontal kick rotation
                val kickExtend = if (frame < 10) frame * 15f else (20 - frame) * 15f
                torsoOffset = Offset(-kickExtend * 0.12f, 8f) // lean back
                headOffset = Offset(-kickExtend * 0.2f, -162f)
                
                actionArm = Offset(-30f, -105f) // guard balance
                rearArm = Offset(-55f, -95f)

                // Attacking leg launches high
                actionLeg = Offset(25f + kickExtend.coerceIn(0f, 130f), -80f - kickExtend * 0.35f)
                rearLeg = Offset(-15f, 0f)
            }
            FighterState.SPECIAL -> {
                // Low power loading crouch
                torsoOffset = Offset(-10f, 20f)
                headOffset = Offset(-8f, -150f)
                actionArm = Offset(72f, -60f) // palms forward release energy
                rearArm = Offset(-20f, -70f)
                actionLeg = Offset(40f, 0f)
                rearLeg = Offset(-40f, 0f)
            }
            FighterState.BLOCKING -> {
                torsoOffset = Offset(-5f, 12f) // crouch safety
                headOffset = Offset(-6f, -158f)
                // Hands defensive crossed shielding head
                actionArm = Offset(28f, -128f)
                rearArm = Offset(18f, -135f)
                actionLeg = Offset(15f, 0f)
                rearLeg = Offset(-25f, 0f)
            }
            FighterState.HIT -> {
                // High recoil impact
                torsoOffset = Offset(-30f, -8f)
                headOffset = Offset(-42f, -174f)
                actionArm = Offset(-10f, -145f)
                rearArm = Offset(-55f, -130f)
                actionLeg = Offset(10f, -25f)
                rearLeg = Offset(-40f, -15f)
            }
            FighterState.VICTORY -> {
                // Proud hands up high
                torsoOffset = Offset(0f, -4f + breathSine * 0.5f)
                headOffset = Offset(0f, -172f + breathSine * 0.6f)
                actionArm = Offset(52f, -195f)
                rearArm = Offset(-52f, -195f)
                actionLeg = Offset(20f, 0f)
                rearLeg = Offset(-20f, 0f)
            }
            FighterState.DEFEATED -> {
                // Lying down flat on ground
                torsoOffset = Offset(15f, 220f)
                headOffset = Offset(105f, 228f)
                actionArm = Offset(62f, 220f)
                rearArm = Offset(-18f, 215f)
                actionLeg = Offset(-45f, 220f)
                rearLeg = Offset(-82f, 222f)
            }
        }

        // --- DRAW SKELETAL SEGMENTS ---
        val brushCap = StrokeCap.Round

        // Shadow multiplier under hips
        val hipP = Offset(actorX, actorY) + torsoOffset

        // Torso/Chest Core Body Segment
        val shoulderP = Offset(actorX, actorY - 120f) + torsoOffset
        val headP = Offset(actorX, actorY) + headOffset

        // Double check character elements (Alamgir wears a bulkier jacket, Khorshed a hoodie)
        if (fighter.type == CharacterType.ALAMGIR) {
            // Draw Bulky open-collar Red Fighting Jacket
            drawRoundRect(
                color = styleColor,
                topLeft = Offset(hipP.x - 32f, shoulderP.y),
                size = Size(64f, hipP.y - shoulderP.y + 10f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            // Jacket highlights inside zipper lines
            drawLine(
                color = Color.Black.copy(alpha = 0.45f),
                start = Offset(hipP.x, shoulderP.y),
                end = Offset(hipP.x, hipP.y + 10f),
                strokeWidth = 6f
            )
            // Fierce Black gloves and combat wrist bands
            drawCircle(Color.Black, radius = 10f, center = hipP + actionArm)
            drawCircle(Color.Black, radius = 10f, center = hipP + rearArm)
        } else {
            // Draw Blue Combat Hoodie
            drawRoundRect(
                color = styleColor,
                topLeft = Offset(hipP.x - 26f, shoulderP.y - 12f),
                size = Size(52f, hipP.y - shoulderP.y + 16f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            // White hoodie drawstrings
            drawLine(
                color = Color.White,
                start = Offset(hipP.x - 8f, shoulderP.y),
                end = Offset(hipP.x - 8f, shoulderP.y + 35f),
                strokeWidth = 2.4f,
                cap = brushCap
            )
            drawLine(
                color = Color.White,
                start = Offset(hipP.x + 8f, shoulderP.y),
                end = Offset(hipP.x + 8f, shoulderP.y + 35f),
                strokeWidth = 2.4f,
                cap = brushCap
            )
        }

        // Draw Pants Layer
        val kneeLeft = Offset(hipP.x - 18f, hipP.y + 55f)
        val feetLeft = hipP + actionLeg
        val kneeRight = Offset(hipP.x + 18f, hipP.y + 55f)
        val feetRight = hipP + rearLeg

        // Draw Left, Right Leg Bones
        drawLine(pColor, hipP, kneeLeft, strokeWidth = 14f, cap = brushCap)
        drawLine(pColor, kneeLeft, feetLeft, strokeWidth = 12f, cap = brushCap)
        drawLine(pColor, hipP, kneeRight, strokeWidth = 14f, cap = brushCap)
        drawLine(pColor, kneeRight, feetRight, strokeWidth = 12f, cap = brushCap)

        // Draw White Sneakers (Khorshed special) or dark shoes
        drawCircle(
            if (fighter.type == CharacterType.KHORSHED) Color.White else Color(0xFF1E293B),
            radius = 11f,
            center = feetLeft
        )
        drawCircle(
            if (fighter.type == CharacterType.KHORSHED) Color.White else Color(0xFF1E293B),
            radius = 11f,
            center = feetRight
        )

        // Draw Arm Bones
        val elbowLeft = Offset(shoulderP.x + 18f, shoulderP.y + 38f)
        val handLeft = hipP + actionArm
        val elbowRight = Offset(shoulderP.x - 18f, shoulderP.y + 38f)
        val handRight = hipP + rearArm

        drawLine(styleColor, shoulderP, elbowLeft, strokeWidth = 11f, cap = brushCap)
        drawLine(styleColor, elbowLeft, handLeft, strokeWidth = 10f, cap = brushCap)
        drawLine(styleColor, shoulderP, elbowRight, strokeWidth = 11f, cap = brushCap)
        drawLine(styleColor, elbowRight, handRight, strokeWidth = 10f, cap = brushCap)

        // Draw Head with details
        if (fighter.type == CharacterType.KHORSHED) {
            // Drawn hooded shroud blocking face
            drawCircle(styleColor, radius = 25f, center = headP + Offset(0f, -8f))
            drawCircle(Color(0xFF0F111A), radius = 16f, center = headP + Offset(4f, -4f)) // Hood Shadow
        } else {
            // Draw Alamgir facial skin with fierce messy spiked black hair
            val faceSkin = Color(0xFFFFCC99)
            drawCircle(faceSkin, radius = 23f, center = headP)
            // Fierce spikey hair polygon
            val hairPath = Path().apply {
                moveTo(headP.x - 26f, headP.y - 12f)
                lineTo(headP.x - 15f, headP.y - 38f)
                lineTo(headP.x - 2f, headP.y - 25f)
                lineTo(headP.x + 8f, headP.y - 41f)
                lineTo(headP.x + 18f, headP.y - 22f)
                lineTo(headP.x + 28f, headP.y - 34f)
                lineTo(headP.x + 26f, headP.y + 5f)
                close()
            }
            drawPath(hairPath, Color.Black)
        }

        // --- SPECIAL FX DECORATIVE LAYERS ---

        // A. FIRE ATTACK SMOKE (Alamgir punching/kicking)
        if (fighter.type == CharacterType.ALAMGIR && (fighter.state == FighterState.PUNCHING || fighter.state == FighterState.KICKING)) {
            val punchFXCenter = hipP + actionArm
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFF9F0A), Color(0xFFFF3F30).copy(alpha = 0.5f), Color.Transparent)
                ),
                radius = 48f,
                center = punchFXCenter
            )
            drawCircle(Color.White, radius = 12f, center = punchFXCenter)
        }

        // B. ELECTRIC KICK BOLTS (Khorshed rapid attacks)
        if (fighter.type == CharacterType.KHORSHED && (fighter.state == FighterState.PUNCHING || fighter.state == FighterState.KICKING)) {
            val kickFXCenter = hipP + actionLeg
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF64D2FF), Color(0xFF0A84FF).copy(alpha = 0.45f), Color.Transparent)
                ),
                radius = 52f,
                center = kickFXCenter
            )
            // Jagged bolt
            drawLine(
                color = Color.White,
                start = kickFXCenter + Offset(-15f, -15f),
                end = kickFXCenter + Offset(15f, 15f),
                strokeWidth = 3f
            )
            drawLine(
                color = Color.White,
                start = kickFXCenter + Offset(15f, -15f),
                end = kickFXCenter + Offset(-15f, 15f),
                strokeWidth = 3f
            )
        }

        // C. PROTECTIVE SOLID SHIELD SPARK (While blocking hitpoints)
        if (fighter.isShieldFlashing) {
            val shieldCenter = headP + Offset(10f, 35f)
            val pX = shieldCenter.x
            val pY = shieldCenter.y
            // Green holographic protective lines
            val hexPath = Path().apply {
                moveTo(pX, pY - 70f)
                lineTo(pX + 60f, pY - 35f)
                lineTo(pX + 60f, pY + 35f)
                lineTo(pX, pY + 70f)
                lineTo(pX - 60f, pY + 35f)
                lineTo(pX - 60f, pY - 35f)
                close()
            }
            drawPath(
                path = hexPath,
                color = Color(0xFF10B981).copy(alpha = 0.3f)
            )
            drawPath(
                path = hexPath,
                color = Color(0xFF34D399),
                style = Stroke(width = 4f)
            )
        }

        // D. POWER CHARGING GLOW AURA (During special build rates)
        if (fighter.state == FighterState.SPECIAL) {
            val chargeColor = if (fighter.type == CharacterType.ALAMGIR) Color(0xFFFF5252) else Color(0xFF40C4FF)
            drawCircle(
                color = chargeColor.copy(alpha = 0.35f),
                radius = 120f + breathSine * 10f,
                center = hipP,
                style = Stroke(width = 3.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.25f),
                radius = 80f + breathSine * 15f,
                center = hipP,
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

/**
 * Render flying projectile forces (Flame fists / electric lightning stars)
 */
fun DrawScope.drawActiveProjectiles(projectiles: List<Projectile>) {
    val canvasW = size.width
    val canvasH = size.height
    val floorY = canvasH - (canvasH * 0.16f)

    projectiles.forEach { proj ->
        // Convert to screen boundaries
        val projX = proj.x / 1000f * canvasW
        val projY = floorY - proj.y

        if (proj.style == ProjectileStyle.FIRE_FIST) {
            // Drew burning dragon fist core
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, Color(0xFFFF5E00), Color(0xFFFF003C).copy(alpha = 0.3f), Color.Transparent),
                    center = Offset(projX, projY)
                ),
                radius = proj.radius * 2.1f,
                center = Offset(projX, projY)
            )
            // Internal fist silhouette element
            drawCircle(
                color = Color(0xFFFFCC00),
                radius = proj.radius * 0.7f,
                center = Offset(projX, projY)
            )
            // Tail trail particles
            val trailOffset = if (proj.isFacingRight) -45f else 45f
            drawCircle(Color(0xFFFF2D55).copy(alpha = 0.7f), radius = proj.radius * 0.9f, center = Offset(projX + trailOffset, projY))
            drawCircle(Color(0xFFFF9500).copy(alpha = 0.5f), radius = proj.radius * 0.5f, center = Offset(projX + trailOffset * 1.8f, projY))
        } else {
            // Drew electric star spinner
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, Color(0xFF00C7FF), Color(0xFF003CFF).copy(alpha = 0.25f), Color.Transparent),
                    center = Offset(projX, projY)
                ),
                radius = proj.radius * 2.3f,
                center = Offset(projX, projY)
            )

            // Spinning cross of lightning star
            drawRect(
                color = Color.White,
                topLeft = Offset(projX - proj.radius, projY - 5f),
                size = Size(proj.radius * 2f, 10f)
            )
            drawRect(
                color = Color.White,
                topLeft = Offset(projX - 5f, projY - proj.radius),
                size = Size(10f, proj.radius * 2f)
            )
        }
    }
}

/**
 * Splat impact sparkles drawn during physical strikes
 */
fun DrawScope.drawCombatParticles(sparks: List<Pair<Float, Float>>) {
    val canvasW = size.width
    val canvasH = size.height
    val floorY = canvasH - (canvasH * 0.16f)

    sparks.forEach { (spX, spY) ->
        val xVal = spX / 1000f * canvasW
        val yVal = floorY - spY

        // Playful visual impact spikes
        for (i in 0 until 6) {
            val angle = i * (Math.PI / 3)
            val dx = cos(angle) * 35f
            val dy = sin(angle) * 35f
            drawLine(
                color = Color.Yellow,
                start = Offset(xVal, yVal),
                end = Offset((xVal + dx).toFloat(), (yVal + dy).toFloat()),
                strokeWidth = 4f
            )
        }
    }
}

/**
 * TOP HUD (Fighters names, health progress bars, special energy meters)
 */
@Composable
fun CombatStatusHud(viewModel: GameViewModel) {
    val p1 = viewModel.player1
    val p2 = viewModel.player2

    // Health damage buffer indicators smooth animation tracking
    val p1HealthDmgTrail by animateFloatAsState(targetValue = p1.health / Fighter.MAX_HEALTH, animationSpec = tween(700), label = "p1DmgTrail")
    val p2HealthDmgTrail by animateFloatAsState(targetValue = p2.health / Fighter.MAX_HEALTH, animationSpec = tween(700), label = "p2DmgTrail")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0F0F16))
            .padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Player 1 Left HUD State
        Column(modifier = Modifier.weight(1.0f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = p1.type.charName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                // Win marks
                Row {
                    repeat(viewModel.roundsWonP1) {
                        Text(text = "★", color = Color(0xFFFFCC00), fontSize = 16.sp, modifier = Modifier.padding(horizontal = 1.dp))
                    }
                }
            }

            // Health Bar Stack
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .height(20.dp)
                    .border(2.dp, Color(0xFFF5A623), RoundedCornerShape(4.dp))
                    .background(Color(0xFF2D161B), RoundedCornerShape(4.dp))
            ) {
                // Catchup red-orange damage trail
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction = p1HealthDmgTrail)
                        .background(Color(0xFFFF9500), RoundedCornerShape(2.dp))
                )
                // Dynamic active green life segment
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction = p1.health / Fighter.MAX_HEALTH)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFFE63946), Color(0xFF4CD964))
                            ),
                            RoundedCornerShape(2.dp)
                        )
                )
            }

            // Energy power meter line
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "POWER",
                    fontSize = 9.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                LinearProgressIndicator(
                    progress = { p1.energy / Fighter.MAX_ENERGY },
                    modifier = Modifier
                        .weight(1.0f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Color(0xFFFF9F0A),
                    trackColor = Color.White.copy(alpha = 0.1f)
                )
                if (p1.energy >= 50f) {
                    Text(
                        text = " SPECIAL READY!",
                        fontSize = 9.sp,
                        color = Color(0xFFFFCC00),
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Center Countdown Core Timer
        Column(
            modifier = Modifier
                .width(82.dp)
                .padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(45.dp)
                    .background(Color(0xFF1E293B), CircleShape)
                    .border(2.dp, Color(0xFFFFCC00), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                val timerColor = if (viewModel.matchTimer <= 15) Color(0xFFE63946) else Color.White
                Text(
                    text = viewModel.matchTimer.toString(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = timerColor,
                    fontFamily = FontFamily.Monospace
                )
            }
            
            IconButton(
                onClick = { viewModel.togglePause() },
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(24.dp)
            ) {
                Icon(
                    imageVector = if (viewModel.isPaused) Icons.Default.PlayArrow else Icons.Default.Info,
                    contentDescription = "Pause",
                    tint = Color.White.copy(alpha = 0.60f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Player 2 Right HUD State
        Column(
            modifier = Modifier.weight(1.0f),
            horizontalAlignment = Alignment.End
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Row {
                    repeat(viewModel.roundsWonP2) {
                        Text(text = "★", color = Color(0xFFFFCC00), fontSize = 16.sp, modifier = Modifier.padding(horizontal = 1.dp))
                    }
                }
                Text(
                    text = p2.type.charName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Health Bar Stack P2 (faded or flipped mirrors)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .height(20.dp)
                    .border(2.dp, Color(0xFFF5A623), RoundedCornerShape(4.dp))
                    .background(Color(0xFF2D161B), RoundedCornerShape(4.dp))
            ) {
                // Catchup trail
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .align(Alignment.CenterEnd)
                        .fillMaxWidth(fraction = p2HealthDmgTrail)
                        .background(Color(0xFFFF9500), RoundedCornerShape(2.dp))
                )
                // Dynamic segment
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .align(Alignment.CenterEnd)
                        .fillMaxWidth(fraction = p2.health / Fighter.MAX_HEALTH)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF4CD964), Color(0xFFE63946))
                            ),
                            RoundedCornerShape(2.dp)
                        )
                )
            }

            // Energy P2 HUD
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                if (p2.energy >= 50f) {
                    Text(
                        text = "SPECIAL READY! ",
                        fontSize = 9.sp,
                        color = Color(0xFFFFCC00),
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                LinearProgressIndicator(
                    progress = { p2.energy / Fighter.MAX_ENERGY },
                    modifier = Modifier
                        .weight(1.0f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Color(0xFF38B6FF),
                    trackColor = Color.White.copy(alpha = 0.1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "POWER",
                    fontSize = 9.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * 6. CONTROLLERS PANEL DESIGN FOR MOBILE TOUCH SCREEN ACCESS
 */
@Composable
fun CombatMobileGamepadOverlay(viewModel: GameViewModel) {
    val coroutineScope = rememberCoroutineScope()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0F0F16))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // A. DPAD: DIRECTION KEYS (LEFT, RIGHT, JUMP, BLOCK)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // MOVE BACK/LEFT KEY
            GamepadButton(
                title = "◄",
                activeColor = Color(0xFF334155),
                testTag = "btn_pad_left"
            ) {
                viewModel.triggerPlayer1Action("RUN_LEFT")
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // JUMP KEY
                GamepadButton(
                    title = "JUMP ▲",
                    activeColor = Color(0xFF34D399),
                    testTag = "btn_pad_jump"
                ) {
                    viewModel.triggerPlayer1Action("JUMP")
                }

                // BLOCK SECURE GUARD KEY
                GamepadToggleHoldButton(
                    title = "GUARD 🛡️",
                    activeColor = Color(0xFF6B7280),
                    testTag = "btn_pad_shield",
                    onPressState = { isActive ->
                        if (isActive) viewModel.triggerPlayer1Action("BLOCK_ON") else viewModel.triggerPlayer1Action("BLOCK_OFF")
                    }
                )
            }

            // MOVE FORWARD/RIGHT KEY
            GamepadButton(
                title = "►",
                activeColor = Color(0xFF334155),
                testTag = "btn_pad_right"
            ) {
                viewModel.triggerPlayer1Action("RUN_RIGHT")
            }
        }

        // B. SKILL INTERACTIVE KEYBOARD: MELEE ACTIONS
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // PUNCH FIGHT KEY
            GamepadButton(
                title = "P",
                caption = "PUNCH",
                activeColor = Color(0xFFE63946),
                testTag = "btn_strike_punch"
            ) {
                viewModel.triggerPlayer1Action("PUNCH")
            }

            // KICK FIGHT KEY
            GamepadButton(
                title = "K",
                caption = "KICK",
                activeColor = Color(0xFF38B6FF),
                testTag = "btn_strike_kick"
            ) {
                viewModel.triggerPlayer1Action("KICK")
            }

            // SPECIAL ULTIMATE ATTACK KEY
            val p1Energy = viewModel.player1.energy
            val isEnabled = p1Energy >= 50f
            val specOpacity by animateFloatAsState(targetValue = if (isEnabled) 1.0f else 0.40f, label = "specOpa")

            GamepadButton(
                title = "X",
                caption = "SPECIAL",
                activeColor = Color(0xFFFFCC00),
                isEnabled = isEnabled,
                modifier = Modifier.graphicsLayer(alpha = specOpacity),
                testTag = "btn_strike_special"
            ) {
                viewModel.triggerPlayer1Action("SPECIAL")
            }
        }
    }
}

@Composable
fun GamepadButton(
    title: String,
    caption: String? = null,
    activeColor: Color,
    isEnabled: Boolean = true,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .testTag(testTag)
            .size(width = 68.dp, height = 62.dp)
            .shadow(2.dp, RoundedCornerShape(10.dp))
            .background(if (isEnabled) activeColor else Color(0xFF1E293B).copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .border(
                1.5.dp,
                if (isEnabled) Color.White.copy(alpha = 0.35f) else Color.Transparent,
                RoundedCornerShape(10.dp)
            )
            .clickable(enabled = isEnabled, onClick = onClick)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isEnabled) Color.White else Color.White.copy(alpha = 0.25f)
            )
            if (caption != null) {
                Text(
                    text = caption,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isEnabled) Color.White.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.25f)
                )
            }
        }
    }
}

/**
 * Special block hold button designed with gesture triggers
 */
@Composable
fun GamepadToggleHoldButton(
    title: String,
    activeColor: Color,
    testTag: String,
    onPressState: (Boolean) -> Unit
) {
    var isToggled by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .testTag(testTag)
            .size(width = 82.dp, height = 50.dp)
            .shadow(2.dp, RoundedCornerShape(8.dp))
            .background(if (isToggled) activeColor else Color(0xFF1E293B), RoundedCornerShape(8.dp))
            .border(1.5.dp, if (isToggled) Color.White else Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
            .clickable {
                isToggled = !isToggled
                onPressState(isToggled)
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isToggled) "BLOCKING..." else "BLOCK 🛡️",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isToggled) Color.White else Color.White.copy(alpha = 0.85f),
            textAlign = TextAlign.Center
        )
    }
}

/**
 * 7. RETRO HOW TO PLAY INSTRUCTIONS SCREEN
 */
@Composable
fun HowToPlayScreen(viewModel: GameViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0C090D))
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo(GameScreen.MAIN_MENU) },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Back", tint = Color.White)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = "RETRO COMBAT MANUAL",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    letterSpacing = 1.sp
                )
            }

            // List of guide details
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.0f)
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161924))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "MOBILE CONTROLS",
                        color = Color(0xFFF5A623),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "• D-Pad Left/Right (◄ / ►): Moves your fighter around the arena.\n" +
                               "• Jump up (▲): Launches in air to avoid standard sweeps and projectiles.\n" +
                               "• Block shield button: Toggle guard on/off to absorb 86% of oncoming strikes.\n" +
                               "• 'P' Combos: Punch standard damage key frame.\n" +
                               "• 'K' Combos: Kick heavy frame dealing extra impact damage.\n" +
                               "• Power special: Released if power bar >= 50% to throw elemental fireballs/stars!",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )

                    Divider(color = Color.White.copy(alpha = 0.1f))

                    Text(
                        text = "PC DESKTOP KEYBOARD BINDINGS",
                        color = Color(0xFFF5A623),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "• Fighter 1: W (Jump) | A (Walk left) | S (Block guard) | D (Walk right)\n" +
                               "• Attacks 1: J (Punch) | K (Kick) | L (Special strike energy projectile)\n" +
                               "• Fighter 2: NumPad 8 (Jump) | NumPad 4 (Walk left) | NumPad 5 (Guard) | NumPad 6 (Walk right)\n" +
                               "• Attacks 2: NumPad 1 (Punch) | NumPad 2 (Kick) | NumPad 3 (Special energy projectable)\n" +
                               "• Back/Pause: Tap Escape Key anytime to pause active gameplay.",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )

                    Divider(color = Color.White.copy(alpha = 0.1f))

                    Text(
                        text = "COMBO COMBAT SYSTEMS",
                        color = Color(0xFFFFCC00),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Chain hits in rapid succession to unlock elite combos! (e.g. tap PUNCH - PUNCH - KICK). Combos instantly replenish action energy and trigger visual heavy-damage impact text multipliers.",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Button(
                onClick = { viewModel.navigateTo(GameScreen.MAIN_MENU) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("UNDERSTOOD - RETURN TO MENU", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** Custom ripple configurations **/
private object LocalRippleTheme {
    val current: RippleTheme? = null
}
private interface RippleTheme
private interface RippleConfiguration
