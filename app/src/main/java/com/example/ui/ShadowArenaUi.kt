package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BattleRecord
import com.example.data.PlayerProfile
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import android.annotation.SuppressLint
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.launch
import kotlin.math.sin
import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.compose.ui.platform.LocalConfiguration
import android.content.res.Configuration

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShadowArenaMainScreen(viewModel: ShadowArenaViewModel) {
    val playerProfile by viewModel.playerProfile.collectAsStateWithLifecycle()
    val battleRecords by viewModel.battleRecords.collectAsStateWithLifecycle()

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val showBottomBar = !(viewModel.selectedTab == "ARCADE" && isLandscape)

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = NeonGunmetal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.White.copy(alpha = 0.08f))
                ) {
                    listOf(
                        Triple("ARENA", Icons.Default.SportsKabaddi, "Arena"),
                        Triple("ARMORY", Icons.Default.Build, "Armory"),
                        Triple("BARRACKS", Icons.Default.Shield, "Barracks"),
                        Triple("CHRONICLES", Icons.Default.History, "Chronicles"),
                        Triple("ARCADE", Icons.Default.Gamepad, "Arcade")
                    ).forEach { (tab, icon, label) ->
                        val isSelected = viewModel.selectedTab == tab
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { viewModel.selectedTab = tab },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (isSelected) NeonCyan else Color.White.copy(0.6f)
                                )
                            },
                            label = {
                                Text(
                                    text = label,
                                    color = if (isSelected) Color.White else Color.White.copy(0.6f),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 11.sp
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = NeonPurple.copy(alpha = 0.3f)
                            )
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkCanvas)
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = viewModel.selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                },
                label = "TabTransition"
            ) { tab ->
                when (tab) {
                    "ARENA" -> ArenaTab(viewModel, playerProfile)
                    "ARMORY" -> ArmoryTab(viewModel, playerProfile)
                    "BARRACKS" -> BarracksTab(viewModel, playerProfile)
                    "CHRONICLES" -> ChroniclesTab(viewModel, battleRecords)
                    "ARCADE" -> WebArcadeTab()
                }
            }
        }
    }
}

// --- TAB 1: ARENA SCREEN ---

@Composable
fun ArenaTab(viewModel: ShadowArenaViewModel, profile: PlayerProfile?) {
    val nonNullProfile = profile ?: PlayerProfile()
    val currentArena = viewModel.currentArena

    val battleTimerSeconds = remember { mutableStateOf(99) }
    LaunchedEffect(viewModel.isBattleActive) {
        if (viewModel.isBattleActive) {
            battleTimerSeconds.value = 99
            while (viewModel.isBattleActive && battleTimerSeconds.value > 0) {
                delay(1000)
                battleTimerSeconds.value -= 1
                if (battleTimerSeconds.value == 0) {
                    // Time Up! Force conclusion by damaging the fighter with less health
                    if (viewModel.playerHealth >= viewModel.enemyHealth) {
                        viewModel.enemyHealth = 0f
                    } else {
                        viewModel.playerHealth = 0f
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top level/Gold header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = nonNullProfile.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "CLASS: ${nonNullProfile.className.uppercase()}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NeonCyan
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.MonetizationOn,
                    contentDescription = "Gold Indicator",
                    tint = GoldAccent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${nonNullProfile.gold}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.testTag("gold_value")
                )
            }
        }

        // Horizontal Campaign Arena Map selection (Only if NOT currently in combat)
        if (!viewModel.isBattleActive) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "SELECT RECON COMBAT STAGE",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.6f),
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    viewModel.arenas.forEach { stage ->
                        val isSelected = viewModel.selectedArenaId == stage.levelNumber
                        val isLocked = stage.levelNumber > nonNullProfile.level

                        val outlineColor = when {
                            isSelected -> NeonCyan
                            isLocked -> Color.White.copy(alpha = 0.1f)
                            else -> NeonPurple.copy(alpha = 0.6f)
                        }

                        Box(
                            modifier = Modifier
                                .size(width = 62.dp, height = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) NeonGunmetal else Color.Transparent)
                                .border(
                                    2.dp,
                                    outlineColor,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    if (!isLocked) {
                                        viewModel.selectedArenaId = stage.levelNumber
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "S${stage.levelNumber}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLocked) Color.White.copy(0.3f) else Color.White
                                )
                                if (isLocked) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Locked Stage",
                                        tint = Color.White.copy(0.3f),
                                        modifier = Modifier.size(10.dp)
                                    )
                                } else {
                                    Text(
                                        text = "${stage.goldReward}G",
                                        fontSize = 8.sp,
                                        color = GoldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- BATTLEFIELD STAGED BOX WINDOW ---
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        colors = currentArena.environmentColors
                    )
                )
                .border(
                    2.dp,
                    if (viewModel.isBattleActive) NeonOrange else NeonPurple.copy(alpha = 0.4f),
                    RoundedCornerShape(16.dp)
                )
        ) {
            val playerX = viewModel.playerX
            val playerY = viewModel.playerY
            val enemyX = viewModel.enemyX
            val enemyY = viewModel.enemyY

            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasW = size.width
                val canvasH = size.height

                val scaleX = canvasW / 100f
                val scaleY = canvasH / 100f

                val timeMs = System.currentTimeMillis()

                // --- DETAILED BACKGROUND SCENERY (MORTAL KOMBAT STYLE SHADOW ARENA) ---
                // 1. Distant dark mountain ridge silhouettes
                val mountainPath = Path().apply {
                    moveTo(0f, 65f * scaleY)
                    lineTo(15f * scaleX, 48f * scaleY)
                    lineTo(30f * scaleX, 55f * scaleY)
                    lineTo(50f * scaleX, 42f * scaleY)
                    lineTo(70f * scaleX, 58f * scaleY)
                    lineTo(85f * scaleX, 50f * scaleY)
                    lineTo(canvasW, 62f * scaleY)
                    lineTo(canvasW, 80f * scaleY)
                    lineTo(0f, 80f * scaleY)
                    close()
                }
                drawPath(
                    path = mountainPath,
                    color = Color.Black.copy(alpha = 0.25f)
                )

                // 2. Draw 4 Ancient Stone Pillars with glowing torches (Torches breathe and flicker)
                val pillarXPositions = listOf(12f, 38f, 62f, 88f)
                pillarXPositions.forEach { px ->
                    val pillarW = 2.5f * scaleX
                    val pillarLeft = (px - 1.25f) * scaleX
                    val pillarTop = 45f * scaleY
                    val pillarHeight = 35f * scaleY

                    // Draw stone pillar shadow column
                    drawRect(
                        color = Color(0xFF07070B),
                        topLeft = Offset(pillarLeft, pillarTop),
                        size = Size(pillarW, pillarHeight)
                    )
                    // Pillar high contrast side border lines
                    drawLine(
                        color = Color.White.copy(0.06f),
                        start = Offset(pillarLeft, pillarTop),
                        end = Offset(pillarLeft, pillarTop + pillarHeight),
                        strokeWidth = 1f * scaleX
                    )

                    // Draw metal torch socket bracket
                    drawRect(
                        color = Color(0xFF1E1C27),
                        topLeft = Offset(pillarLeft - 0.5f * scaleX, pillarTop - 1f * scaleY),
                        size = Size(pillarW + 1f * scaleX, 2f * scaleY)
                    )

                    // Flickering fire circle simulation
                    val flickerOffset = sin(timeMs / 130f + px).toFloat() * 1.8f
                    val flamesBaseRadius = 2.2f * scaleX
                    val actualFlickerRadius = flamesBaseRadius + (flickerOffset * 0.4f * scaleX)
                    
                    // Layered composite flame circles (Volcanic Red-Orange core)
                    drawCircle(
                        color = NeonOrange.copy(0.4f),
                        radius = actualFlickerRadius * 1.5f,
                        center = Offset(px * scaleX, pillarTop - 2f * scaleY)
                    )
                    drawCircle(
                        color = Color(0xFFFF9100),
                        radius = actualFlickerRadius,
                        center = Offset(px * scaleX, pillarTop - 2f * scaleY + flickerOffset * 0.3f)
                    )
                    drawCircle(
                        color = Color(0xFFFFEA00),
                        radius = actualFlickerRadius * 0.5f,
                        center = Offset(px * scaleX, pillarTop - 2.4f * scaleY)
                    )
                }

                // 3. Draw background grid pattern
                val gridStroke = Stroke(width = 0.5f)
                for (i in 0..10) {
                    val x = i * 10f * scaleX
                    drawLine(
                        color = Color.White.copy(alpha = 0.03f),
                        start = Offset(x, 0f),
                        end = Offset(x, canvasH),
                        strokeWidth = 1f
                    )
                }

                // 4. Heavy rugged arena grid cracks & lava glow under-floor
                val lavaFlicker = sin(timeMs / 90f).toFloat() * 0.15f + 0.3f
                listOf(5f, 22f, 45f, 68f, 85f).forEach { lx ->
                    val crackPath = Path().apply {
                        moveTo(lx * scaleX, 80f * scaleY)
                        lineTo((lx + 4f) * scaleX, 86f * scaleY)
                        lineTo((lx + 1f) * scaleX, 93f * scaleY)
                        lineTo((lx + 6f) * scaleX, canvasH)
                    }
                    drawPath(
                        path = crackPath,
                        color = NeonOrange.copy(alpha = lavaFlicker),
                        style = Stroke(width = 2.5f * scaleX, cap = StrokeCap.Round)
                    )
                }

                // Draw Ground horizontal heavy boundary zone line
                drawLine(
                    color = NeonCyan.copy(alpha = 0.5f),
                    start = Offset(0f, 80f * scaleY),
                    end = Offset(canvasW, 80f * scaleY),
                    strokeWidth = 3f
                )

                // Render Particles sparks / hit splash splatters
                synchronized(viewModel.particles) {
                    viewModel.particles.forEach { part ->
                        drawCircle(
                            color = part.color,
                            radius = (part.life.toFloat() / part.maxLife.toFloat()) * 4.5f,
                            center = Offset(part.x * scaleX, part.y * scaleY)
                        )
                    }
                }

                // Render Projectiles
                synchronized(viewModel.projectiles) {
                    viewModel.projectiles.forEach { proj ->
                        drawCircle(
                            color = proj.color,
                            radius = proj.size * scaleX * 0.45f,
                            center = Offset(proj.x * scaleX, proj.y * scaleY),
                            alpha = 0.95f
                        )
                        drawLine(
                            color = proj.color.copy(alpha = 0.35f),
                            start = Offset((proj.x - proj.dx * 1.5f) * scaleX, proj.y * scaleY),
                            end = Offset(proj.x * scaleX, proj.y * scaleY),
                            strokeWidth = proj.size * scaleX * 0.35f,
                            cap = StrokeCap.Round
                        )
                    }
                }

                // --- DETAILED SHADOW FIGHTER CHARACTERS GEOMETRIC PATH DRAWING ---

                // Setup player class for rendering
                val pClass = nonNullProfile.className

                // Draw Enemy Fighter Character
                val enemyFighterColor = NeonRed
                val enemyStateVal = viewModel.enemyState
                val isEnemyFacingRightDirection = viewModel.enemyFacingRight

                // Draw Enemy Shadow Silhouette representation
                val enemyLeft = enemyX - 4f
                val enemyTop = enemyY - 14f

                // Draw detailed warrior silhouette
                fun drawDetailedFighter(
                    cx: Float,
                    cy: Float,
                    isFacingRight: Boolean,
                    isPlayer: Boolean,
                    fighterClass: String,
                    state: FighterState,
                    accentColor: Color
                ) {
                    val hx = cx * scaleX
                    val hy = (cy - 12.5f) * scaleY
                    val tx = cx * scaleX
                    val ty = (cy - 6.5f) * scaleY

                    val isAttacking = state == FighterState.ATTACKING_MELEE || state == FighterState.ATTACKING_RANGED
                    val isHit = state == FighterState.HIT
                    val isDashing = state == FighterState.DASHING
                    val isDead = state == FighterState.DEAD

                    val tiltY = if (isHit) (-2f * scaleY) else 0f
                    val tiltX = if (isHit) (if (isFacingRight) -1.8f else 1.8f) * scaleX else 0f

                    if (isDead) {
                        // Collapsed shadow on bottom with crimson pool overlay
                        drawOval(
                            color = Color(0xFFC62828).copy(0.7f),
                            topLeft = Offset((cx - 8f) * scaleX, (cy - 1f) * scaleY),
                            size = Size(16f * scaleX, 2.5f * scaleY)
                        )
                        drawRoundRect(
                            color = Color.Black,
                            topLeft = Offset((cx - 7f) * scaleX, (cy - 2f) * scaleY),
                            size = Size(14f * scaleX, 2.5f * scaleY),
                            cornerRadius = CornerRadius(2f * scaleX, 2f * scaleY)
                        )
                        drawCircle(
                            color = Color.Black,
                            radius = 1.3f * scaleX,
                            center = Offset((if (isFacingRight) cx + 6f else cx - 6f) * scaleX, (cy - 1.5f) * scaleY)
                        )
                        drawLine(
                            color = accentColor.copy(0.35f),
                            start = Offset((cx - 4f) * scaleX, (cy - 1f) * scaleY),
                            end = Offset((cx + 4f) * scaleX, (cy - 1f) * scaleY),
                            strokeWidth = 1f * scaleX
                        )
                        return
                    }

                    // --- DETAILED ANIME ENERGY AURA FIELD (Behind the silhouette) ---
                    val isChargingOrAttacking = isAttacking || state == FighterState.DASHING || viewModel.playerComboCount > 1
                    if (isChargingOrAttacking) {
                        val auraPulse = sin(timeMs / 100f).toFloat() * 1.5f + 4.5f
                        val auraPath = Path().apply {
                            moveTo((cx - auraPulse) * scaleX, cy * scaleY)
                            lineTo((cx - auraPulse * 1.6f) * scaleX, (cy - 6f) * scaleY)
                            lineTo((cx - auraPulse * 0.9f) * scaleX, (cy - 11f) * scaleY)
                            lineTo(cx * scaleX, (cy - 16.5f) * scaleY) // High apex spike above head
                            lineTo((cx + auraPulse * 0.9f) * scaleX, (cy - 11f) * scaleY)
                            lineTo((cx + auraPulse * 1.6f) * scaleX, (cy - 6f) * scaleY)
                            lineTo((cx + auraPulse) * scaleX, cy * scaleY)
                            close()
                        }
                        // Draw semi-translucent neon aura halo
                        drawPath(
                            path = auraPath,
                            color = accentColor.copy(alpha = 0.16f)
                        )
                        // Internal glowing spark contours
                        val contourPath = Path().apply {
                            moveTo((cx - 1.8f) * scaleX, cy * scaleY)
                            lineTo((cx - auraPulse * 0.8f) * scaleX, (cy - 6f) * scaleY)
                            lineTo(cx * scaleX, (cy - 14f) * scaleY)
                            lineTo((cx + auraPulse * 0.8f) * scaleX, (cy - 6f) * scaleY)
                            lineTo((cx + 1.8f) * scaleX, cy * scaleY)
                        }
                        drawPath(
                            path = contourPath,
                            color = accentColor.copy(alpha = 0.38f),
                            style = Stroke(width = 1.5f * scaleX)
                        )
                    }

                    // Shadow body trails representation
                    if (isDashing) {
                        for (i in 1..2) {
                            val trailOffset = (if (isFacingRight) -i * 5f else i * 5f) * scaleX
                            drawRoundRect(
                                color = accentColor.copy(alpha = 0.3f / i),
                                topLeft = Offset((cx - 3.5f) * scaleX + trailOffset, (cy - 13.5f) * scaleY),
                                size = Size(7f * scaleX, 13f * scaleY),
                                cornerRadius = CornerRadius(3f * scaleX, 3f * scaleY)
                            )
                        }
                    }

                    // Render jointed stance legs
                    val finalFeetBaseY = cy * scaleY
                    val leftFootX: Float
                    val rightFootX: Float

                    when {
                        state == FighterState.RUNNING -> {
                            val cycle = sin(timeMs / 80f).toFloat()
                            leftFootX = (cx - 2.5f + cycle * 1.5f) * scaleX
                            rightFootX = (cx + 2.5f - cycle * 1.5f) * scaleX
                        }
                        cy < 80f -> {
                            // jump - curled legs
                            leftFootX = (cx - 1.2f) * scaleX
                            rightFootX = (cx + 1.2f) * scaleX
                        }
                        isAttacking -> {
                            // wide stance
                            leftFootX = (cx - 4f) * scaleX
                            rightFootX = (cx + 4f) * scaleX
                        }
                        else -> {
                            // idle stance
                            leftFootX = (cx - 2.2f) * scaleX
                            rightFootX = (cx + 2.2f) * scaleX
                        }
                    }

                    // Draw thigh/calf bone segment representations
                    listOf(leftFootX, rightFootX).forEach { fx ->
                        drawLine(
                            color = Color.Black,
                            start = Offset(tx, ty),
                            end = Offset(fx, finalFeetBaseY),
                            strokeWidth = 3.5f * scaleX,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = accentColor.copy(0.4f),
                            start = Offset(tx, ty),
                            end = Offset(fx, finalFeetBaseY),
                            strokeWidth = 1.2f * scaleX,
                            cap = StrokeCap.Round
                        )
                    }

                    // Render Torso capsule body
                    drawRoundRect(
                        color = Color.Black,
                        topLeft = Offset((cx - 3.5f) * scaleX + tiltX, (cy - 11.5f) * scaleY + tiltY),
                        size = Size(7f * scaleX, 7.5f * scaleY),
                        cornerRadius = CornerRadius(2f * scaleX, 3f * scaleY)
                    )

                    // Chest armor glowing highlights
                    val chestSlitPath = Path().apply {
                        val startX = (cx + (if (isFacingRight) 0.5f else -1.5f)) * scaleX + tiltX
                        val startY = (cy - 10f) * scaleY + tiltY
                        moveTo(startX, startY)
                        lineTo(startX + (if (isFacingRight) 1.2f else -1.2f) * scaleX, startY + 1.5f * scaleY)
                        lineTo(startX, startY + 3.2f * scaleY)
                    }
                    drawPath(
                        path = chestSlitPath,
                        color = accentColor.copy(alpha = if (isHit) 0.95f else 0.65f),
                        style = Stroke(width = 1.5f * scaleX)
                    )

                    // Draw arms and weapons
                    val extDir = if (isFacingRight) 1f else -1f
                    val shoulderX = (cx + 3.3f * extDir) * scaleX + tiltX
                    val shoulderY = (cy - 10.3f) * scaleY + tiltY

                    val handX = (cx + (if (isAttacking) 8.5f else 4f) * extDir) * scaleX + tiltX
                    val handY = (cy - (if (isAttacking) 8.8f else 6.8f)) * scaleY + tiltY

                    // Draw arm line
                    drawLine(
                        color = Color.Black,
                        start = Offset(shoulderX, shoulderY),
                        end = Offset(handX, handY),
                        strokeWidth = 3f * scaleX,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = accentColor.copy(0.5f),
                        start = Offset(shoulderX, shoulderY),
                        end = Offset(handX, handY),
                        strokeWidth = 1f * scaleX,
                        cap = StrokeCap.Round
                    )

                    // Draw head circle
                    drawCircle(
                        color = Color.Black,
                        radius = 2.4f * scaleX,
                        center = Offset(hx + tiltX, hy + tiltY)
                    )

                    // --- HIGH FIDELITY SPIKY ANIME HAIRSTYLE ---
                    val hairPath = Path()
                    val headCenterX = hx + tiltX
                    val headCenterY = hy + tiltY
                    val hr = 2.4f * scaleX

                    // Select hair color based on warrior identity
                    val hairColor = if (isPlayer) {
                        when (fighterClass) {
                            "Shadow Shinobi" -> Color(0xFFD8B4FE) // Super-premium light Lavender
                            "Cyber Commando" -> Color(0xFF67E8F9) // Electric Neon Cyan
                            "Fire Royale" -> Color(0xFFFB923C) // Vivid volcano Fire Orange
                            "Mortal Brawler" -> Color(0xFFFDE047) // Super Saiyan Golden Yellow
                            else -> Color(0xFFFADE5E)
                        }
                    } else {
                        Color(0xFFEF4444) // Boss Crimson Red Spark
                    }

                    val fDir = if (isFacingRight) 1f else -1f
                    if (fighterClass == "Fire Royale") {
                        // Rising Flame spiky hair that flickers with time
                        val hOsc = sin(timeMs / 95f).toFloat() * 0.4f * scaleX
                        hairPath.apply {
                            moveTo(headCenterX - hr, headCenterY + 0.3f * scaleY)
                            // Outer left flare spike
                            lineTo(headCenterX - hr * 1.5f, headCenterY - hr * 0.6f)
                            lineTo(headCenterX - hr * 0.8f, headCenterY - hr * 1.2f)
                            // Centered high super flame spikes (leaning slightly with direction)
                            lineTo(headCenterX - 0.5f * scaleX + hOsc, headCenterY - hr * 2.5f)
                            lineTo(headCenterX + 0.3f * scaleX + hOsc, headCenterY - hr * 1.5f)
                            // Secondary high flare
                            lineTo(headCenterX + hr * 0.8f + hOsc, headCenterY - hr * 2.2f)
                            lineTo(headCenterX + hr * 0.9f, headCenterY - hr * 1.1f)
                            // Far right fringe
                            lineTo(headCenterX + hr * 1.7f, headCenterY - hr * 0.3f)
                            lineTo(headCenterX + hr, headCenterY + 0.3f * scaleY)
                            close()
                        }
                    } else if (fighterClass == "Shadow Shinobi") {
                        // Sleek ninja rogue spikes swooping backward (Sasuke style)
                        val flowDir = if (isFacingRight) -1f else 1f
                        hairPath.apply {
                            moveTo(headCenterX - hr * flowDir, headCenterY - hr * 0.3f)
                            // Primary rear swoop spikes
                            lineTo(headCenterX + 2.8f * flowDir * scaleX, headCenterY - hr * 1.8f)
                            lineTo(headCenterX + 1.4f * flowDir * scaleX, headCenterY - hr * 1.0f)
                            
                            lineTo(headCenterX + 4.8f * flowDir * scaleX, headCenterY - hr * 1.3f)
                            lineTo(headCenterX + 2.2f * flowDir * scaleX, headCenterY - hr * 0.4f)
                            
                            lineTo(headCenterX + 3.9f * flowDir * scaleX, headCenterY + 0.9f * scaleY)
                            lineTo(headCenterX + hr * flowDir, headCenterY + 1.3f * scaleY)
                            
                            // Front forehead diagonal bang
                            lineTo(headCenterX - 0.4f * flowDir * scaleX, headCenterY - hr * 1.2f)
                            close()
                        }
                    } else {
                        // Ultimate 5-point spiky canopy anime hair (Goku/Cloud style)
                        hairPath.apply {
                            moveTo(headCenterX - hr, headCenterY + 0.2f * scaleY)
                            // Spike 1
                            lineTo(headCenterX - hr * 1.5f, headCenterY - hr * 0.8f)
                            lineTo(headCenterX - hr * 0.7f, headCenterY - hr * 1.1f)
                            // Spike 2 (Tall Left Outer)
                            lineTo(headCenterX - hr * 0.6f, headCenterY - hr * 2.1f)
                            lineTo(headCenterX - hr * 0.1f, headCenterY - hr * 1.2f)
                            // Spike 3 (Tall Main Central Canopy)
                            lineTo(headCenterX + hr * 0.5f * fDir, headCenterY - hr * 2.4f)
                            lineTo(headCenterX + hr * 0.4f * fDir, headCenterY - hr * 1.2f)
                            // Spike 4 (Angled Right Crown)
                            lineTo(headCenterX + hr * 1.4f * fDir, headCenterY - hr * 1.5f)
                            lineTo(headCenterX + hr * 0.8f * fDir, headCenterY - hr * 0.6f)
                            // Spike 5 (Lower Fringe Sideburn)
                            lineTo(headCenterX + hr * 1.2f * fDir, headCenterY + hr * 0.3f)
                            lineTo(headCenterX + hr, headCenterY + hr * 0.6f)
                            close()
                        }
                    }
                    // Render solid silhouette hair shadow + stunning high contrast neon stroke halo
                    drawPath(path = hairPath, color = Color.Black)
                    drawPath(
                        path = hairPath,
                        color = hairColor,
                        style = Stroke(width = 1.3f * scaleX, cap = StrokeCap.Round)
                    )

                    // Flowing bandana ribbon tail (忍者)
                    val scarfTailPath = Path().apply {
                        val startScarfX = hx - (2.4f * extDir * scaleX) + tiltX
                        val startScarfY = hy + tiltY
                        moveTo(startScarfX, startScarfY)
                        
                        val osc1 = sin(timeMs / 140f + cx).toFloat() * 1.8f * scaleY
                        val osc2 = sin(timeMs / 100f + cx + 1f).toFloat() * 1.4f * scaleY

                        val pt1X = startScarfX - (4f * extDir * scaleX)
                        val pt1Y = startScarfY + osc1
                        val pt2X = startScarfX - (8f * extDir * scaleX)
                        val pt2Y = startScarfY + osc2

                        quadraticTo(pt1X, pt1Y, pt2X, pt2Y)
                    }
                    drawPath(
                        path = scarfTailPath,
                        color = accentColor,
                        style = Stroke(width = 2.5f * scaleX, cap = StrokeCap.Round)
                    )

                    // Face mask glow eyes
                    val eyeX = (cx + 1.2f * extDir) * scaleX + tiltX
                    val eyeY = (cy - 12.5f) * scaleY + tiltY
                    drawCircle(
                        color = if (isPlayer) Color.White else Color(0xFFFF2222),
                        radius = 0.8f * scaleX,
                        center = Offset(eyeX, eyeY)
                    )
                    drawCircle(
                        color = accentColor,
                        radius = 1.3f * scaleX,
                        center = Offset(eyeX, eyeY),
                        alpha = 0.45f
                    )

                    // Weapons overlays
                    val hasRangedGlow = state == FighterState.ATTACKING_RANGED
                    val weaponEndX = (cx + (if (state == FighterState.ATTACKING_MELEE) 11f else 7.8f) * extDir) * scaleX + tiltX
                    val weaponEndY = (cy - (if (state == FighterState.ATTACKING_MELEE) 8.5f else 4.8f)) * scaleY + tiltY

                    if (isPlayer) {
                        val weaponColor = when (fighterClass) {
                            "Shadow Shinobi" -> NeonPurple
                            "Cyber Commando" -> NeonCyan
                            "Fire Royale" -> NeonOrange
                            else -> NeonYellow
                        }

                        if (fighterClass == "Mortal Brawler") {
                            // Golden spiked iron gloves knuckles
                            drawCircle(
                                color = Color.Black,
                                radius = 2.3f * scaleX,
                                center = Offset(handX, handY)
                            )
                            drawCircle(
                                color = NeonYellow,
                                radius = 2.3f * scaleX,
                                center = Offset(handX, handY),
                                style = Stroke(width = 1.6f * scaleX)
                            )
                        } else {
                            val strokeThick = (if (state == FighterState.ATTACKING_MELEE) 3.6f else 1.8f) * scaleX
                            drawLine(
                                color = if (hasRangedGlow) Color.White else weaponColor,
                                start = Offset(handX, handY),
                                end = Offset(weaponEndX, weaponEndY),
                                strokeWidth = strokeThick,
                                cap = StrokeCap.Round
                            )
                            // Bright center core line
                            drawLine(
                                color = Color.White,
                                start = Offset(handX, handY),
                                end = Offset(weaponEndX, weaponEndY),
                                strokeWidth = strokeThick * 0.4f,
                                cap = StrokeCap.Round
                            )
                        }

                        // Attacking sword sweeping slash trail arc
                        if (state == FighterState.ATTACKING_MELEE) {
                            val arcPath = Path().apply {
                                moveTo(handX, handY - 4.5f * scaleY)
                                quadraticTo(
                                    weaponEndX + 3.2f * extDir * scaleX, (handY + weaponEndY) / 2f,
                                    handX, handY + 4.5f * scaleY
                                )
                            }
                            drawPath(
                                path = arcPath,
                                color = weaponColor.copy(0.35f),
                                style = Stroke(width = 5.5f * scaleX, cap = StrokeCap.Round)
                            )
                        }
                    } else {
                        // Enemy weapon: Blood Crimson Spiked Saber
                        val strokeThick = (if (state == FighterState.ATTACKING_MELEE) 3.2f else 1.6f) * scaleX
                        drawLine(
                            color = NeonOrange,
                            start = Offset(handX, handY),
                            end = Offset(weaponEndX, weaponEndY),
                            strokeWidth = strokeThick,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color.White,
                            start = Offset(handX, handY),
                            end = Offset(weaponEndX, weaponEndY),
                            strokeWidth = strokeThick * 0.4f,
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Call detailed fighter for Enemy
                drawDetailedFighter(
                    cx = enemyX,
                    cy = enemyY,
                    isFacingRight = isEnemyFacingRightDirection,
                    isPlayer = false,
                    fighterClass = "Champion",
                    state = enemyStateVal,
                    accentColor = enemyFighterColor
                )

                // Call detailed fighter for Player
                if (viewModel.playerState != FighterState.DEAD) {
                    val playerHeroFacingRight = viewModel.playerFacingRight
                    val playerStateVal = viewModel.playerState
                    val playerAccentColor = when (pClass) {
                        "Shadow Shinobi" -> NeonPurple
                        "Cyber Commando" -> NeonCyan
                        "Fire Royale" -> NeonOrange
                        "Mortal Brawler" -> NeonYellow
                        else -> NeonCyan
                    }

                    drawDetailedFighter(
                        cx = playerX,
                        cy = playerY,
                        isFacingRight = playerHeroFacingRight,
                        isPlayer = true,
                        fighterClass = pClass,
                        state = playerStateVal,
                        accentColor = playerAccentColor
                    )
                }
            }

            // --- USER INTERFACE FLOATING LAYERS ON CANVAS ---

            val infiniteTransition = rememberInfiniteTransition(label = "FinishPulse")
            val finishAlpha by infiniteTransition.animateFloat(
                initialValue = 0.3f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(350, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "FinishAlpha"
            )

            // Dynamic Arena State Title Overlay Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.72f)),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, NeonOrange.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = viewModel.arenaStatusMessage,
                        color = if (viewModel.isBattleActive) Color.White else GoldAccent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
            }

            // --- SPECIALLY POLISHED MORTAL KOMBAT CLASSIC HEALTHBAR BOARD ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(top = 42.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Left Gauge: Player Profile & Health
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = nonNullProfile.className.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "HP: ${viewModel.playerHealth.toInt()}",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(0.6f)
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    
                    // Beveled Metallic progress bar track
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(13.dp)
                            .background(Color(0xFF210000), RoundedCornerShape(2.dp))
                            .border(1.dp, GoldAccent.copy(0.4f), RoundedCornerShape(2.dp))
                            .padding(1.dp)
                    ) {
                        // Health Progress block
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(viewModel.playerHealth / viewModel.playerMaxHealth)
                                .fillMaxHeight()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(NeonRed, GoldAccent, NeonYellow)
                                    )
                                )
                        )
                    }

                    // Live Active Combo counter block
                    if (viewModel.isBattleActive && viewModel.playerComboCount > 0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${viewModel.playerComboCount} HIT COMBO!",
                            color = GoldAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.scale(finishAlpha * 0.15f + 0.85f)
                        )
                    }
                }

                // Centered Metal Board (VS sign and Retro LED timer count)
                Box(
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .size(width = 44.dp, height = 40.dp)
                        .background(Color.Black, RoundedCornerShape(4.dp))
                        .border(1.5.dp, GoldAccent, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (viewModel.isBattleActive) "${battleTimerSeconds.value}" else "99",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = if (battleTimerSeconds.value <= 15) NeonRed else GoldAccent,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "VS",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White.copy(0.3f)
                        )
                    }
                }

                // Right Gauge: Enemy Profile & Health
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "HP: ${viewModel.enemyHealth.toInt()}",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(0.6f)
                        )
                        Text(
                            text = currentArena.enemyName.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = 0.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    
                    // Beveled Metallic progress bar track
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(13.dp)
                            .background(Color(0xFF210000), RoundedCornerShape(2.dp))
                            .border(1.dp, GoldAccent.copy(0.4f), RoundedCornerShape(2.dp))
                            .padding(1.dp)
                    ) {
                        // Progress block
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .fillMaxWidth(viewModel.enemyHealth / viewModel.enemyMaxHealth)
                                .fillMaxHeight()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(NeonYellow, GoldAccent, NeonRed)
                                    )
                                )
                        )
                    }
                }
            }

            // Flashing Mortal Kombat style "FINISH THEM!" Alert
            if (viewModel.isBattleActive && viewModel.enemyHealth > 0f && viewModel.enemyHealth <= viewModel.enemyMaxHealth * 0.22f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-45).dp)
                        .scale(finishAlpha * 0.12f + 0.95f)
                        .background(Color.Red.copy(0.15f * finishAlpha), RoundedCornerShape(8.dp))
                        .border(1.5.dp, NeonRed, RoundedCornerShape(8.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "FINISH THEM!",
                        color = NeonRed,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        letterSpacing = 1.5.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Floating Damage Text Layer overlay
            synchronized(viewModel.floatingTexts) {
                viewModel.floatingTexts.forEach { ft ->
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = ((ft.x / 100f) * this@BoxWithConstraints.constraints.maxWidth).toInt() - 25,
                                    y = ((ft.y / 100f) * this@BoxWithConstraints.constraints.maxHeight).toInt()
                                )
                            }
                    ) {
                        Text(
                            text = ft.text,
                            color = ft.color,
                            fontSize = if (ft.isCrit) 16.sp else 12.sp,
                            fontWeight = if (ft.isCrit) FontWeight.ExtraBold else FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.drawBehind {
                                if (ft.isCrit) {
                                    drawCircle(
                                        color = Color.Black.copy(0.5f),
                                        radius = size.width,
                                        alpha = 0.3f
                                    )
                                }
                            }
                        )
                    }
                }
            }

            // BIG START ENGAGE BATTLE LAYOVER
            if (!viewModel.isBattleActive && !viewModel.isVersusIntroActive) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = currentArena.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Target: ${currentArena.enemyName} | Bounty: ${currentArena.goldReward} Gold",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GoldAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { viewModel.triggerVersusClash() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonOrange
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .testTag("engage_battle_button")
                                .border(1.dp, Color.White.copy(0.3f), RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Start"
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "ENGAGE ARENA STAGE",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // SPECULAR CLASH VERSUS SCREEN OVERLAY (from Mortal Kombat / Shadow Fighter)
            if (viewModel.isVersusIntroActive) {
                val fighterColor = when (nonNullProfile.className) {
                    "Shadow Shinobi" -> NeonPurple
                    "Cyber Commando" -> NeonCyan
                    "Fire Royale" -> NeonOrange
                    "Mortal Brawler" -> NeonYellow
                    else -> NeonCyan
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.94f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "STAGE ${currentArena.levelNumber}: ${currentArena.title.uppercase()}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = NeonOrange,
                            letterSpacing = 2.sp,
                            modifier = Modifier.padding(top = 16.dp)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            // Player's Avatar
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(CircleShape)
                                        .background(fighterColor.copy(alpha = 0.15f))
                                        .border(2.dp, fighterColor, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SportsKabaddi,
                                        contentDescription = "Player",
                                        tint = fighterColor,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = nonNullProfile.name.uppercase(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = nonNullProfile.className.uppercase(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = fighterColor,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "HP: ${nonNullProfile.maxHp.toInt()} | ATK: ${nonNullProfile.meleeDamage.toInt()}",
                                    fontSize = 8.sp,
                                    color = Color.White.copy(0.6f)
                                )
                            }

                            // Dynamic clashing VS emblem
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(Color.Yellow.copy(0.08f), CircleShape)
                                    .border(2.dp, GoldAccent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "VS",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = GoldAccent
                                )
                            }

                            // Enemy Avatar
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(CircleShape)
                                        .background(NeonRed.copy(alpha = 0.15f))
                                        .border(2.dp, NeonRed, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FlashOn,
                                        contentDescription = "Enemy",
                                        tint = NeonRed,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = currentArena.enemyName.uppercase(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "CHAMPION",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonRed,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "HP: ${currentArena.enemyMinHp.toInt()} | ATK: ${currentArena.enemyMinDmg.toInt()}",
                                    fontSize = 8.sp,
                                    color = Color.White.copy(0.6f)
                                )
                            }
                        }

                        // Countdown status flags
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 20.dp)
                        ) {
                            Text(
                                text = viewModel.versusMessage.uppercase(),
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Black,
                                color = if (viewModel.versusCountdown == 0) NeonOrange else Color.White,
                                letterSpacing = 2.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            if (viewModel.versusCountdown > 0) {
                                Text(
                                    text = "${viewModel.versusCountdown}",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Black,
                                    color = GoldAccent
                                )
                            } else {
                                Text(
                                    text = "UNLEASH THE RAGE",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.4f),
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- BRUSHED METAL SOLID ARCADE CABINET STEERING WHEEL PANEL ---
        if (viewModel.isBattleActive) {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF141520), Color(0xFF0C0D15))
                        ),
                        RoundedCornerShape(12.dp)
                    )
                    .border(1.dp, Color.White.copy(0.12f), RoundedCornerShape(12.dp))
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // LEFT SIDE: MOVEMENT RETRO D-PAD / JOYSTICK CONSOLE
                    Box(
                        modifier = Modifier
                            .size(105.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color(0xFF202230), Color(0xFF090A0F))
                                )
                            )
                            .border(2.dp, NeonCyan.copy(alpha = 0.6f), CircleShape)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Up/Jump button (top sector)
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .size(34.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(0.5f))
                                .clickable { viewModel.triggerJump() }
                                .testTag("jump_action"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowDropUp,
                                contentDescription = "Jump",
                                tint = NeonCyan,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        // Left button (left sector)
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .size(34.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(0.5f))
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onPress = {
                                            viewModel.setMoveLeft(true)
                                            tryAwaitRelease()
                                            viewModel.setMoveLeft(false)
                                        }
                                    )
                                }
                                .testTag("left_mover"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowLeft,
                                contentDescription = "Move Left",
                                tint = NeonCyan,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        // Right button (right sector)
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .size(34.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(0.5f))
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onPress = {
                                            viewModel.setMoveRight(true)
                                            tryAwaitRelease()
                                            viewModel.setMoveRight(false)
                                        }
                                    )
                                }
                                .testTag("right_mover"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowRight,
                                contentDescription = "Move Right",
                                tint = NeonCyan,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        // Down/Aesthetic button (bottom sector)
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .size(34.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(0.5f))
                                .clickable {
                                    // Fun crouch trigger gesture
                                    viewModel.triggerMeleeAttack()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Crouch",
                                tint = NeonCyan.copy(alpha = 0.5f),
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        // Center chrome joystick cap
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(Color(0xFF505570), Color(0xFF1B1D2A))
                                    )
                                )
                                .border(1.5.dp, Color.White.copy(0.25f), CircleShape)
                        )
                    }

                    // RIGHT SIDE: RETRO FIGHTING MECHANICAL ACTION BUTTON CLUSTER
                    Row(
                        modifier = Modifier.wrapContentSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // 1. SLASH / PUNCH (Neon Yellow)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.offset(y = 5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0xFF2B291A), Color(0xFF100F09))
                                        )
                                    )
                                    .border(2.5.dp, NeonYellow, CircleShape)
                                    .clickable { viewModel.triggerMeleeAttack() }
                                    .testTag("melee_action"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FormatPaint,
                                    contentDescription = "Melee Slash",
                                    tint = NeonYellow,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "SLASH",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                color = NeonYellow,
                                letterSpacing = 0.5.sp
                            )
                        }

                        // 2. HADOUKEN / BLAST (Neon Orange)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.offset(y = (-4).dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0xFF2C1911), Color(0xFF110A06))
                                        )
                                    )
                                    .border(2.5.dp, NeonOrange, CircleShape)
                                    .clickable { viewModel.triggerRangedAttack() }
                                    .testTag("ranged_action"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FlashOn,
                                    contentDescription = "Shoot Pulse",
                                    tint = NeonOrange,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "BLAST",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                color = NeonOrange,
                                letterSpacing = 0.5.sp
                            )
                        }

                        // 3. ULTRA RAGE SPECIAL (Neon Purple)
                        val hasCooldown = viewModel.playerSpecialCooldown > 0f
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.offset(y = 3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .then(
                                        if (hasCooldown) {
                                            Modifier.background(Color.White.copy(0.04f))
                                        } else {
                                            Modifier.background(Brush.verticalGradient(colors = listOf(Color(0xFF22112C), Color(0xFF0F0714))))
                                        }
                                    )
                                    .border(
                                        2.5.dp,
                                        if (hasCooldown) Color.White.copy(0.15f) else NeonPurple,
                                        CircleShape
                                    )
                                    .clickable(!hasCooldown) { viewModel.triggerSpecialAbility() }
                                    .testTag("special_action"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (hasCooldown) {
                                    Text(
                                        text = "${(viewModel.playerSpecialCooldown * 10).toInt()}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White.copy(alpha = 0.4f)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.AllInclusive,
                                        contentDescription = "Ultimate Rage",
                                        tint = NeonPurple,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "ULTRA",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                color = if (hasCooldown) Color.White.copy(alpha = 0.3f) else NeonPurple,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 2: WEAPON ARMORY ENGINE ---

@Composable
fun ArmoryTab(viewModel: ShadowArenaViewModel, profile: PlayerProfile?) {
    val p = profile ?: PlayerProfile()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(
            text = "WEAPON UPGRADE COMMAND",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = Color.White,
            letterSpacing = 1.sp
        )
        Text(
            text = "Enhance weapons & chassis to defeat higher tier enemies.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Large gold treasury overview card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            colors = CardDefaults.cardColors(containerColor = NeonGunmetal),
            border = BorderStroke(1.dp, Color.White.copy(0.08f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "FORT KNOX TREASURY",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonCyan,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "${p.gold} GOLD",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }

                Icon(
                    imageVector = Icons.Default.MonetizationOn,
                    contentDescription = "Treasure",
                    tint = GoldAccent,
                    modifier = Modifier.size(54.dp)
                )
            }
        }

        // List of upgrades
        listOf(
            Triple("HP", "Reinforced Composite Armor", "Increases maximum health. Current: ${p.maxHp.toInt()} HP"),
            Triple("MELEE", "Vibranium Blade Edging", "Increases close range shadow slash. Current: ${p.meleeDamage.toInt()} DM"),
            Triple("RANGED", "Plasma Battery Cell", "Increases tactical firearms kinetic force. Current: ${p.rangedDamage.toInt()} DM")
        ).forEach { (type, title, desc) ->
            val uLevel = when (type) {
                "HP" -> p.hpUpgradeLevel
                "MELEE" -> p.meleeUpgradeLevel
                else -> p.rangedUpgradeLevel
            }

            val cost = viewModel.getUpgradeCost(type, p)
            val canUpgrade = p.gold >= cost

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = NeonGunmetal.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, Color.White.copy(0.05f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Badge(
                                containerColor = NeonPurple,
                                contentColor = Color.White
                            ) {
                                Text("Lvl $uLevel")
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = desc,
                            fontSize = 11.sp,
                            color = Color.White.copy(0.6f)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { viewModel.upgradeAttribute(type) },
                        enabled = canUpgrade,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            disabledContainerColor = Color.White.copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("upgrade_${type.lowercase()}_button")
                    ) {
                        Text(
                            text = if (canUpgrade) "$cost G" else "LOCKED",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (canUpgrade) Color.Black else Color.White.copy(0.3f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Divider
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = Color.White.copy(0.15f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "LEGENDARY FIREARMS DEPOT",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = Color.White,
            letterSpacing = 1.sp
        )
        Text(
            text = "Acquire high-tech combat firearms. Equipped guns multiply ranged firepower directly.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(14.dp))

        val purchasedGuns = p.purchasedGunIdsCsv.split(",").map { it.trim() }

        viewModel.availableGuns.forEach { gun ->
            val isOwned = purchasedGuns.contains(gun.id)
            val isEquipped = p.equippedGunId == gun.id
            val canBuy = p.gold >= gun.price

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isEquipped) NeonGunmetal else NeonGunmetal.copy(alpha = 0.4f)
                ),
                border = BorderStroke(
                    1.5.dp,
                    if (isEquipped) gun.bulletColor else Color.White.copy(0.05f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = gun.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isEquipped) gun.bulletColor else Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            if (isEquipped) {
                                Badge(
                                    containerColor = gun.bulletColor,
                                    contentColor = Color.Black
                                ) {
                                    Text("EQUIPPED ACTIVE", fontWeight = FontWeight.Bold, fontSize = 8.sp, modifier = Modifier.padding(horizontal = 4.dp))
                                }
                            } else if (isOwned) {
                                Badge(
                                    containerColor = Color.Gray,
                                    contentColor = Color.White
                                ) {
                                    Text("UNLOCKED", fontSize = 8.sp, modifier = Modifier.padding(horizontal = 4.dp))
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = gun.description,
                            fontSize = 11.sp,
                            color = Color.White.copy(0.6f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        // Gun specs row
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.FlashOn,
                                    contentDescription = "Damage Multiplier",
                                    tint = NeonYellow,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("x${gun.dmgBonusMultiplier} DMG", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NeonYellow)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Speed,
                                    contentDescription = "Bullet Velocity",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("${gun.bulletSpeed} VEL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NeonCyan)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    if (isEquipped) {
                        Button(
                            onClick = {},
                            enabled = false,
                            colors = ButtonDefaults.buttonColors(
                                disabledContainerColor = gun.bulletColor.copy(alpha = 0.15f)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                "READY",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = gun.bulletColor
                            )
                        }
                    } else if (isOwned) {
                        Button(
                            onClick = { viewModel.equipGun(gun.id) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(0.12f),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("equip_gun_${gun.id}")
                        ) {
                            Text(
                                "EQUIP",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    } else {
                        Button(
                            onClick = { viewModel.purchaseGun(gun.id) },
                            enabled = canBuy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldAccent,
                                disabledContainerColor = Color.White.copy(alpha = 0.1f)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("purchase_gun_${gun.id}")
                        ) {
                            Text(
                                text = "${gun.price} G",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (canBuy) Color.Black else Color.White.copy(0.3f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 3: BARRACKS FIGHTERS CENTER ---

@Composable
fun BarracksTab(viewModel: ShadowArenaViewModel, profile: PlayerProfile?) {
    val p = profile ?: PlayerProfile()

    val classesSpecs = listOf(
        FighterClassSpec(
            className = "Shadow Shinobi",
            description = "Lethal assassin utilizing dual plasma katana blades. Extremely fast, featuring instant dodge warp mechanics.",
            speedSkillVal = 0.95f,
            attackSkillVal = 0.85f,
            armorSkillVal = 0.50f,
            specialDesc = "Phantom teleport that strikes all enemies on path.",
            accentColor = NeonPurple
        ),
        FighterClassSpec(
            className = "Cyber Commando",
            description = "Chunky mercenary packed with cyber shield core. High absorption, fast firing rates.",
            speedSkillVal = 0.60f,
            attackSkillVal = 0.70f,
            armorSkillVal = 0.90f,
            specialDesc = "Plasma shield dome that reduces next damage by 50%.",
            accentColor = NeonCyan
        ),
        FighterClassSpec(
            className = "Fire Royale",
            description = "Explosives ranger of standard battlegrounds. Heavy impact tactical fire attacks and wide blast areas.",
            speedSkillVal = 0.70f,
            attackSkillVal = 0.95f,
            armorSkillVal = 0.60f,
            specialDesc = "Erupts wide burning storm dealing high fire impact.",
            accentColor = NeonOrange
        ),
        FighterClassSpec(
            className = "Mortal Brawler",
            description = "Heavy power fist gladiator of ancient bloodlines. Massive melee impact and high health index.",
            speedSkillVal = 0.50f,
            attackSkillVal = 0.88f,
            armorSkillVal = 0.92f,
            specialDesc = "Adrenaline wave healing 35 health points instantly.",
            accentColor = NeonYellow
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "BARRACKS FORCE COMMAND",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = Color.White,
            letterSpacing = 1.sp
        )
        Text(
            text = "Select fighter blueprint to command on battlefield.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(classesSpecs) { spec ->
                val isSelected = p.className == spec.className

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                        .clickable { viewModel.changePlayerClass(spec.className) }
                        .testTag("class_choice_${spec.className.replace(" ", "_").lowercase()}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) NeonGunmetal else NeonGunmetal.copy(alpha = 0.4f)
                    ),
                    border = BorderStroke(
                        1.5.dp,
                        if (isSelected) GoldAccent else Color.White.copy(0.06f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = spec.className,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = if (isSelected) GoldAccent else Color.White
                            )

                            if (isSelected) {
                                Badge(
                                    containerColor = GoldAccent,
                                    contentColor = Color.Black
                                ) {
                                    Text(
                                        "COMMAND ACTIVE",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                }
                            } else {
                                Text(
                                    "TAP TO DEPLOY",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.4f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = spec.description,
                            fontSize = 11.sp,
                            color = Color.White.copy(0.7f),
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Stats indices bars
                        listOf(
                            "SPEED" to spec.speedSkillVal,
                            "ATTACK" to spec.attackSkillVal,
                            "DEFENSE" to spec.armorSkillVal
                        ).forEach { (stat, fraction) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stat,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(0.5f),
                                    modifier = Modifier.width(54.dp)
                                )
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(4.dp)
                                        .clip(CircleShape),
                                    color = spec.accentColor,
                                    trackColor = Color.White.copy(0.08f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Special: ${spec.specialDesc}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = spec.accentColor
                        )
                    }
                }
            }
        }
    }
}

data class FighterClassSpec(
    val className: String,
    val description: String,
    val speedSkillVal: Float,
    val attackSkillVal: Float,
    val armorSkillVal: Float,
    val specialDesc: String,
    val accentColor: Color
)

// --- TAB 4: CHRONICLES OF BATTLES (HISTORY DATABASE) ---

@Composable
fun ChroniclesTab(viewModel: ShadowArenaViewModel, records: List<BattleRecord>) {
    val totalWins = records.count { it.outcome == "VICTORY" }
    val totalMatches = records.size
    val winRatio = if (totalMatches > 0) (totalWins.toFloat() / totalMatches.toFloat() * 100).toInt() else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "BATTLE CHRONICLES",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Historical records of recent war missions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }

            if (records.isNotEmpty()) {
                IconButton(
                    onClick = { viewModel.clearLogHistory() },
                    modifier = Modifier.testTag("clear_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteForever,
                        contentDescription = "Reset History Logs",
                        tint = NeonRed.copy(0.8f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // High level match metrics row cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = NeonGunmetal)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("TOTAL BOUTS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(0.5f))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("$totalMatches MATCHES", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = NeonGunmetal)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("WIN RATIO", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(0.5f))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("$winRatio%", fontSize = 16.sp, fontWeight = FontWeight.Black, color = if (winRatio >= 50) NeonCyan else NeonOrange)
                }
            }
        }

        if (records.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Inventory,
                        contentDescription = "Empty Chronicles",
                        tint = Color.White.copy(alpha = 0.15f),
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "CHRONICLES VACANT",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.3f),
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Engage in Arena match levels to record first chronicles.",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.3f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(records) { record ->
                    val isWin = record.outcome == "VICTORY"

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = NeonGunmetal.copy(alpha = 0.4f)),
                        border = BorderStroke(1.dp, Color.White.copy(0.04f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Badge(
                                        containerColor = if (isWin) NeonCyan else NeonRed,
                                        contentColor = Color.Black
                                    ) {
                                        Text(
                                            record.outcome,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "vs ${record.enemyName}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Class deployed: ${record.playerClass} | Mode: ${record.difficulty}",
                                    fontSize = 10.sp,
                                    color = Color.White.copy(0.5f)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "+${record.goldEarned} G",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = GoldAccent
                                )
                                Text(
                                    text = "Bounty Pay",
                                    fontSize = 8.sp,
                                    color = Color.White.copy(0.4f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebArcadeTab() {
    val context = LocalContext.current
    val activity = context as? Activity

    // When leaving this composable, make sure to reset the screen orientation to unspecified
    DisposableEffect(Unit) {
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .testTag("arcade_webview"),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        cacheMode = WebSettings.LOAD_NO_CACHE
                        mediaPlaybackRequiresUserGesture = false
                    }
                    setBackgroundColor(0)
                    
                    // Add the Javascript Interface for rotation
                    activity?.let { act ->
                        addJavascriptInterface(object {
                            @android.webkit.JavascriptInterface
                            fun toggleRotation() {
                                act.runOnUiThread {
                                    val current = act.requestedOrientation
                                    if (current == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE ||
                                        current == ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE) {
                                        act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                    } else {
                                        act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                    }
                                }
                            }
                        }, "AndroidInterface")
                    }
                    
                    loadDataWithBaseURL(null, ARCADE_HTML_STRING, "text/html", "utf-8", null)
                }
            }
        )

        // Floating screen rotation toggle button
        FloatingActionButton(
            onClick = {
                activity?.let { act ->
                    val current = act.requestedOrientation
                    if (current == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE ||
                        current == ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE) {
                        act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    } else {
                        act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    }
                }
            },
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.TopEnd)
                .size(46.dp)
                .testTag("floating_arcade_rotate"),
            containerColor = NeonPurple.copy(alpha = 0.85f),
            contentColor = Color.White
        ) {
            Icon(
                imageVector = Icons.Default.ScreenRotation,
                contentDescription = "Rotate Screen",
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
