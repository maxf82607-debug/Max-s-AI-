package com.example.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BattleRecord
import com.example.data.PlayerProfile
import com.example.data.ShadowArenaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

// Game state types
enum class FighterState { IDLE, RUNNING, ATTACKING_MELEE, ATTACKING_RANGED, DASHING, HIT, DEAD }
enum class EnemyType { SHADOW_IMP, CYBER_RONIN, TOXIC_SNIPER, MASTER_KENJI, FLAME_COMMANDER }

// Particle effect model
data class GameParticle(
    val x: Float,
    val y: Float,
    val dx: Float,
    val dy: Float,
    val color: Color,
    val maxLife: Int,
    var life: Int
)

// Floating damage text model
data class FloatingText(
    val text: String,
    val x: Float,
    val y: Float,
    val color: Color,
    val maxLife: Int,
    var life: Int,
    val isCrit: Boolean = false
)

// Projectile model
data class CombatProjectile(
    val id: Long,
    val x: Float,
    val y: Float,
    val dx: Float, // horizontal speed/direction
    val dy: Float = 0f,
    val isPlayerOwned: Boolean,
    val damage: Float,
    val size: Float = 2.5f,
    val color: Color = Color.Cyan
)

// Arena level settings
data class ArenaLevel(
    val levelNumber: Int,
    val title: String,
    val enemyName: String,
    val enemyType: EnemyType,
    val enemyMinHp: Float,
    val enemyMinDmg: Float,
    val goldReward: Int,
    val environmentColors: List<Color>
)

data class GunItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Int,
    val dmgBonusMultiplier: Float,
    val bulletSpeed: Float,
    val bulletColor: Color,
    val bulletSize: Float
)

class ShadowArenaViewModel(private val repository: ShadowArenaRepository) : ViewModel() {

    val availableGuns = listOf(
        GunItem(
            id = "pistol",
            name = "Cyber Colt .45",
            description = "Standard-issue tactical energy pistol. Reliable, fast burst rate.",
            price = 0,
            dmgBonusMultiplier = 1.0f,
            bulletSpeed = 5.5f,
            bulletColor = Color.Cyan,
            bulletSize = 2.0f
        ),
        GunItem(
            id = "deagle",
            name = "Magnum Deagle Neo",
            description = "Heavy custom Desert Eagle. High explosive particle impact.",
            price = 250,
            dmgBonusMultiplier = 1.6f,
            bulletSpeed = 7.0f,
            bulletColor = Color(0xFFFF5722),
            bulletSize = 3.2f
        ),
        GunItem(
            id = "smg",
            name = "MP5 Neon Spray",
            description = "Submachine gun engineered for spray velocity.",
            price = 500,
            dmgBonusMultiplier = 2.2f,
            bulletSpeed = 9.0f,
            bulletColor = Color(0xFFFF007F),
            bulletSize = 2.5f
        ),
        GunItem(
            id = "plasma",
            name = "V-7 Plasma Blaster",
            description = "Heavy launcher firing dense superheated nuclear plasma.",
            price = 900,
            dmgBonusMultiplier = 3.5f,
            bulletSpeed = 4.5f,
            bulletColor = Color(0xFFFFFF00),
            bulletSize = 5.5f
        ),
        GunItem(
            id = "laser_cannon",
            name = "MAX Omega Decimator",
            description = "Apex minigun delivering supreme devastation to enemies.",
            price = 1800,
            dmgBonusMultiplier = 5.5f,
            bulletSpeed = 12.0f,
            bulletColor = Color(0xFFFFFFFF),
            bulletSize = 3.5f
        )
    )

    // Persistent player profile observed from Database
    val playerProfile: StateFlow<PlayerProfile?> = repository.playerProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Persistent battle records logs
    val battleRecords: StateFlow<List<BattleRecord>> = repository.battleRecords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Tab Navigation state
    var selectedTab by mutableStateOf("ARENA") // "ARENA", "ARMORY", "BARRACKS", "CHRONICLES"

    // Initializer to guarantee a profile exists
    init {
        viewModelScope.launch {
            repository.initializeDefaultIfNeeded()
        }
    }

    // --- GAME STATE VARIABLES (Updated in real-time Game Loop on Dispatchers.Main) ---
    var isBattleActive by mutableStateOf(false)
        private set

    var arenaStatusMessage by mutableStateOf("PREPARE FOR BATTLE")
        private set

    // Selected battle stage
    var selectedArenaId by mutableStateOf(1)

    // Fighter parameters (Coordinates on a 100x100 logical canvas grid)
    var playerX by mutableStateOf(20f)
    var playerY by mutableStateOf(80f) // 80f is ground Level
    var playerVy by mutableStateOf(0f)
    var playerHealth by mutableStateOf(100f)
    var playerMaxHealth by mutableStateOf(100f)
    var playerState by mutableStateOf(FighterState.IDLE)
    var playerFacingRight by mutableStateOf(true)
    var playerSpecialCooldown by mutableStateOf(0f) // 0 to 1 value (percentage of duration)
    var playerComboCount by mutableStateOf(0)
    var comboTimer by mutableStateOf(0f)
    var isVersusIntroActive by mutableStateOf(false)
    var versusCountdown by mutableStateOf(3)
    var versusMessage by mutableStateOf("ROUND 1")
    var highestComboInBattle by mutableStateOf(0)

    // Enemy parameters
    var enemyX by mutableStateOf(80f)
    var enemyY by mutableStateOf(80f)
    var enemyVy by mutableStateOf(0f)
    var enemyHealth by mutableStateOf(100f)
    var enemyMaxHealth by mutableStateOf(100f)
    var enemyState by mutableStateOf(FighterState.IDLE)
    var enemyFacingRight by mutableStateOf(false)
    var enemyAttackCooldown by mutableStateOf(0f)

    // Live gameplay assets list
    var projectiles = mutableListOf<CombatProjectile>()
    var particles = mutableListOf<GameParticle>()
    var floatingTexts = mutableListOf<FloatingText>()

    // Controls input states
    private var inputMoveLeft = false
    private var inputMoveRight = false

    // Particle/Projectile trackers
    private var projectileIdCounter = 0L
    private var gameLoopJob: Job? = null

    // Predefined Stages corresponding to typical COD/Mortal Kombat themes
    val arenas = listOf(
        ArenaLevel(
            levelNumber = 1,
            title = "Shadow Dojo",
            enemyName = "Phantom Ninja",
            enemyType = EnemyType.SHADOW_IMP,
            enemyMinHp = 100f,
            enemyMinDmg = 5f,
            goldReward = 150,
            environmentColors = listOf(Color(0xFF0F0F13), Color(0xFF1E1C27))
        ),
        ArenaLevel(
            levelNumber = 2,
            title = "Cyber Docks",
            enemyName = "Mecha Mercenary",
            enemyType = EnemyType.CYBER_RONIN,
            enemyMinHp = 150f,
            enemyMinDmg = 8f,
            goldReward = 250,
            environmentColors = listOf(Color(0xFF070B19), Color(0xFF131D3F))
        ),
        ArenaLevel(
            levelNumber = 3,
            title = "Gulag Prison",
            enemyName = "Toxic Juggernaut",
            enemyType = EnemyType.TOXIC_SNIPER,
            enemyMinHp = 220f,
            enemyMinDmg = 12f,
            goldReward = 400,
            environmentColors = listOf(Color(0xFF0B120B), Color(0xFF1D2F1E))
        ),
        ArenaLevel(
            levelNumber = 4,
            title = "Mortal Temple",
            enemyName = "Elder Sorcerer",
            enemyType = EnemyType.MASTER_KENJI,
            enemyMinHp = 300f,
            enemyMinDmg = 16f,
            goldReward = 600,
            environmentColors = listOf(Color(0xFF190606), Color(0xFF3B1212))
        ),
        ArenaLevel(
            levelNumber = 5,
            title = "Free Fire Warzone",
            enemyName = "Flame Overlord",
            enemyType = EnemyType.FLAME_COMMANDER,
            enemyMinHp = 450f,
            enemyMinDmg = 22f,
            goldReward = 1000,
            environmentColors = listOf(Color(0xFF1A1005), Color(0xFF422105))
        )
    )

    val currentArena: ArenaLevel
        get() = arenas.firstOrNull { it.levelNumber == selectedArenaId } ?: arenas[0]

    // --- GAME CONTROLS TRIGGER METHODS ---

    fun setMoveLeft(active: Boolean) {
        if (!isBattleActive || playerState == FighterState.DEAD) return
        inputMoveLeft = active
        if (active) {
            inputMoveRight = false
            playerFacingRight = false
            if (playerState != FighterState.DASHING && playerY >= 80f) {
                playerState = FighterState.RUNNING
            }
        } else if (playerState == FighterState.RUNNING) {
            playerState = FighterState.IDLE
        }
    }

    fun setMoveRight(active: Boolean) {
        if (!isBattleActive || playerState == FighterState.DEAD) return
        inputMoveRight = active
        if (active) {
            inputMoveLeft = false
            playerFacingRight = true
            if (playerState != FighterState.DASHING && playerY >= 80f) {
                playerState = FighterState.RUNNING
            }
        } else if (playerState == FighterState.RUNNING) {
            playerState = FighterState.IDLE
        }
    }

    fun triggerJump() {
        if (!isBattleActive || playerState == FighterState.DEAD) return
        if (playerY >= 80f) { // Ground logic
            playerVy = -16f // Upward velocity
            spawnDustParticles(playerX, 80f, Color.DarkGray)
        }
    }

    fun triggerMeleeAttack() {
        if (!isBattleActive || playerState == FighterState.DEAD || playerState == FighterState.DASHING) return

        playerState = FighterState.ATTACKING_MELEE
        val p = playerProfile.value ?: PlayerProfile()

        // Get actual damage from profile
        val damage = p.meleeDamage

        // Calculate attack reach
        val reach = if (p.className == "Shadow Shinobi") 22f else 16f
        val inRangeY = abs(playerY - enemyY) < 15f
        val correctDirection = if (playerFacingRight) {
            enemyX > playerX && enemyX - playerX <= reach
        } else {
            enemyX < playerX && playerX - enemyX <= reach
        }

        // Spawn swipe visual particles
        val attackX = if (playerFacingRight) playerX + reach * 0.6f else playerX - reach * 0.6f
        spawnSlashParticles(attackX, playerY - 3f, Color.White)

        if (inRangeY && correctDirection) {
            val isCrit = Random.nextFloat() < 0.2f
            val finalDmg = if (isCrit) damage * 1.5f else damage
            damageEnemy(finalDmg, isCrit)
            increaseCombo()
        }

        // Return to idle after a brief duration
        viewModelScope.launch {
            delay(180)
            if (playerState == FighterState.ATTACKING_MELEE) {
                playerState = if (inputMoveLeft || inputMoveRight) FighterState.RUNNING else FighterState.IDLE
            }
        }
    }

    fun triggerRangedAttack() {
        if (!isBattleActive || playerState == FighterState.DEAD || playerState == FighterState.DASHING) return

        playerState = FighterState.ATTACKING_RANGED
        val p = playerProfile.value ?: PlayerProfile()
        
        // Find equipped gun
        val gun = availableGuns.firstOrNull { it.id == p.equippedGunId } ?: availableGuns[0]
        
        // Weapon-specific calculations
        val projectileDmg = p.rangedDamage * gun.dmgBonusMultiplier
        val speed = gun.bulletSpeed
        val dir = if (playerFacingRight) speed else -speed
        val projColor = gun.bulletColor
        val projSize = gun.bulletSize

        synchronized(projectiles) {
            projectiles.add(
                CombatProjectile(
                    id = ++projectileIdCounter,
                    x = if (playerFacingRight) playerX + 4f else playerX - 4f,
                    y = playerY - 4f,
                    dx = dir,
                    isPlayerOwned = true,
                    damage = projectileDmg,
                    size = projSize,
                    color = projColor
                )
            )
        }

        spawnSparkParticles(playerX, playerY - 4f, projColor, 6)

        viewModelScope.launch {
            delay(220)
            if (playerState == FighterState.ATTACKING_RANGED) {
                playerState = if (inputMoveLeft || inputMoveRight) FighterState.RUNNING else FighterState.IDLE
            }
        }
    }

    fun triggerSpecialAbility() {
        if (!isBattleActive || playerState == FighterState.DEAD || playerSpecialCooldown > 0f) return

        val p = playerProfile.value ?: PlayerProfile()
        viewModelScope.launch {
            playerSpecialCooldown = 1f // Trigger cool-down
            when (p.className) {
                "Shadow Shinobi" -> {
                    // Dash teleport through / behind enemies
                    playerState = FighterState.DASHING
                    val dashDistance = if (playerFacingRight) 30f else -30f
                    spawnGhostParticles(playerX, playerY, Color.Magenta)
                    playerX = min(95f, max(5f, playerX + dashDistance))
                    spawnGuestHitSparks(playerX, playerY, Color.Magenta)

                    // Melee strike everything on path
                    val playerPos1 = playerX - dashDistance
                    val playerPos2 = playerX
                    val minPos = min(playerPos1, playerPos2)
                    val maxPos = max(playerPos1, playerPos2)
                    if (enemyX in minPos..maxPos && abs(playerY - enemyY) < 15f) {
                        damageEnemy(p.meleeDamage * 1.8f, isCrit = true)
                    }

                    delay(200)
                    playerState = FighterState.IDLE
                }
                "Cyber Commando" -> {
                    // Shield active (visual and mechanical)
                    playerState = FighterState.DASHING // reuse dashing state for invincibility visual representation
                    spawnShieldBurst(playerX, playerY, Color.Cyan)
                    floatingTexts.add(FloatingText("SHIELD ACTIVE", playerX, playerY - 14f, Color.Cyan, 30, 30))

                    // Give player a persistent shield charge that reduces next hits
                    delay(3000)
                    playerState = FighterState.IDLE
                }
                "Fire Royale" -> {
                    // Flame Burst - area explosions
                    spawnFlameOutburst(playerX, playerY)
                    val distance = abs(playerX - enemyX)
                    if (distance <= 25f && abs(playerY - enemyY) < 15f) {
                        damageEnemy(p.rangedDamage * 2.2f, isCrit = true)
                    }
                    floatingTexts.add(FloatingText("FIRE STORM!", playerX, playerY - 14f, Color(0xFFFF5722), 30, 30))
                }
                "Mortal Brawler" -> {
                    // Instant Heal + Strike Buff
                    val healAmt = 35f
                    playerHealth = min(playerMaxHealth, playerHealth + healAmt)
                    spawnSparkParticles(playerX, playerY, Color.Green, 20)
                    floatingTexts.add(FloatingText("+$healAmt HP", playerX, playerY - 14f, Color.Green, 30, 30, true))
                }
            }
        }
    }

    // --- GAME ENGINE AND LOOPS ---

    fun triggerVersusClash() {
        if (isBattleActive || isVersusIntroActive) return
        isVersusIntroActive = true
        versusCountdown = 3
        versusMessage = "ROUND 1"
        
        viewModelScope.launch {
            delay(700)
            versusCountdown = 2
            delay(700)
            versusCountdown = 1
            delay(700)
            versusCountdown = 0
            versusMessage = "FIGHT!"
            delay(700)
            isVersusIntroActive = false
            startBattle()
        }
    }

    fun startBattle() {
        if (isBattleActive) return

        val p = playerProfile.value ?: PlayerProfile()

        // Reset stage state
        playerHealth = p.maxHp
        playerMaxHealth = p.maxHp
        playerX = 20f
        playerY = 80f
        playerVy = 0f
        playerState = FighterState.IDLE
        playerFacingRight = true
        playerSpecialCooldown = 0f
        playerComboCount = 0
        highestComboInBattle = 0

        val level = currentArena
        enemyHealth = level.enemyMinHp
        enemyMaxHealth = level.enemyMinHp
        enemyX = 80f
        enemyY = 80f
        enemyVy = 0f
        enemyState = FighterState.IDLE
        enemyFacingRight = false
        enemyAttackCooldown = 0f

        projectiles.clear()
        particles.clear()
        floatingTexts.clear()

        arenaStatusMessage = "FIGHT!"
        isBattleActive = true

        // Start active ticker
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            var frames = 0
            while (isBattleActive) {
                gameTick(frames)
                frames++
                delay(30) // Appx 33 FPS for optimal performance and logic simplicity in emulator
            }
        }
    }

    private fun gameTick(frameIndex: Int) {
        if (!isBattleActive) return

        // 1. Cooldowns updating
        if (playerSpecialCooldown > 0f) {
            playerSpecialCooldown = max(0f, playerSpecialCooldown - 0.015f)
        }
        if (comboTimer > 0f) {
            comboTimer = max(0f, comboTimer - 0.03f)
            if (comboTimer <= 0f) {
                playerComboCount = 0
            }
        }

        // 2. Playable physics (Player Horizontal Move & Gravity)
        if (playerState != FighterState.DEAD && playerState != FighterState.DASHING) {
            if (inputMoveLeft) {
                playerX = max(5f, playerX - 1.8f)
            } else if (inputMoveRight) {
                playerX = min(95f, playerX + 1.8f)
            }
        }

        // Gravity for player
        if (playerY < 80f || playerVy != 0f) {
            playerVy += 1.4f // gravity pull
            playerY += playerVy
            if (playerY >= 80f) {
                playerY = 80f
                playerVy = 0f
            }
        }

        // Gravity for enemy
        if (enemyY < 80f || enemyVy != 0f) {
            enemyVy += 1.4f
            enemyY += enemyVy
            if (enemyY >= 80f) {
                enemyY = 80f
                enemyVy = 0f
            }
        }

        // 3. Enemy AI Actions
        processEnemyAI(frameIndex)

        // 4. Update Game Projectiles
        synchronized(projectiles) {
            val iterator = projectiles.iterator()
            while (iterator.hasNext()) {
                val proj = iterator.next()
                val nextX = proj.x + proj.dx
                // Boundary check
                if (nextX < 0f || nextX > 100f) {
                    iterator.remove()
                    continue
                }

                // Move projectile
                var collisionDetected = false

                if (proj.isPlayerOwned) {
                    // Check hitting enemy
                    val distanceY = abs(proj.y - (enemyY - 4f)) < 10f
                    val distanceX = abs(nextX - enemyX) < 6f
                    if (distanceX && distanceY && enemyState != FighterState.DEAD) {
                        collidingHit(proj, isPlayerHit = false)
                        collisionDetected = true
                    }
                } else {
                    // Check hitting player
                    val distanceY = abs(proj.y - (playerY - 4f)) < 10f
                    val distanceX = abs(nextX - playerX) < 6f
                    if (distanceX && distanceY && playerState != FighterState.DEAD && playerState != FighterState.DASHING) {
                        collidingHit(proj, isPlayerHit = true)
                        collisionDetected = true
                    }
                }

                if (collisionDetected) {
                    iterator.remove()
                } else {
                    // update location
                    // Can't mutate val directly, so replace in visual update below
                    // To keep implementation simple, we will replace coordinates during visual render or recreate.
                }
            }

            // Move projectiles coordinate updates
            projectiles = projectiles.map { it.copy(x = it.x + it.dx) }.toMutableList()
        }

        // 5. Update Floating Texts & Particles
        synchronized(floatingTexts) {
            floatingTexts.forEach {
                it.life--
                // float upwards
                // We'll update coordinates dynamically or recreate them
            }
            floatingTexts = floatingTexts.filter { it.life > 0 }.map { it.copy(y = it.y - 1.2f) }.toMutableList()
        }

        synchronized(particles) {
            particles.forEach {
                it.life--
            }
            particles = particles.filter { it.life > 0 }.map {
                it.copy(
                    x = it.x + it.dx,
                    y = it.y + it.dy + 0.1f // small gravity effect
                )
            }.toMutableList()
        }

        // 6. Win / Death State Checks
        if (enemyHealth <= 0f && enemyState != FighterState.DEAD) {
            enemyHealth = 0f
            enemyState = FighterState.DEAD
            concludeBattle(victory = true)
        } else if (playerHealth <= 0f && playerState != FighterState.DEAD) {
            playerHealth = 0f
            playerState = FighterState.DEAD
            concludeBattle(victory = false)
        }
    }

    private fun processEnemyAI(frameIndex: Int) {
        if (enemyState == FighterState.DEAD || playerState == FighterState.DEAD) return

        // Compute AI Strategy based on type
        val lvl = currentArena
        val distanceX = playerX - enemyX
        enemyFacingRight = distanceX > 0f

        val distAbs = abs(distanceX)

        if (enemyAttackCooldown > 0f) {
            enemyAttackCooldown -= 0.05f
        }

        // Decide movement & logic
        when (lvl.enemyType) {
            EnemyType.SHADOW_IMP, EnemyType.CYBER_RONIN -> {
                // Relentless close-range chaser
                if (distAbs > 12f) {
                    enemyState = FighterState.RUNNING
                    enemyX += if (distanceX > 0) 1.2f else -1.2f
                } else {
                    enemyState = FighterState.IDLE
                    // Strike attack
                    if (enemyAttackCooldown <= 0f) {
                        performEnemyMeleeAttack(lvl.enemyMinDmg)
                    }
                }
            }
            EnemyType.TOXIC_SNIPER -> {
                // Snipes, runs away if player gets too close
                if (distAbs < 22f) {
                    // retreat!
                    enemyState = FighterState.RUNNING
                    enemyX += if (distanceX > 0) -1.4f else 1.4f
                    enemyX = min(92f, max(8f, enemyX))
                } else if (distAbs > 40f) {
                    // march closer
                    enemyState = FighterState.RUNNING
                    enemyX += if (distanceX > 0) 1.0f else -1.0f
                } else {
                    enemyState = FighterState.IDLE
                    // Shoot projectile
                    if (enemyAttackCooldown <= 0f) {
                        performEnemyRangedAttack(lvl.enemyMinDmg, Color.Green)
                    }
                }
            }
            EnemyType.MASTER_KENJI -> {
                // Aggressive, has combo strikes & jumps occasionally!
                if (frameIndex % 80 == 0 && enemyY >= 80f) {
                    enemyVy = -14f // Jump!
                    spawnDustParticles(enemyX, 81f, Color.Red)
                }

                if (distAbs > 14f) {
                    enemyState = FighterState.RUNNING
                    enemyX += if (distanceX > 0) 1.5f else -1.5f
                } else {
                    if (enemyAttackCooldown <= 0f) {
                        // Multi strike
                        performEnemyMeleeAttack(lvl.enemyMinDmg * 1.2f)
                        enemyAttackCooldown = 1.2f // longer cooldown
                    }
                }
            }
            EnemyType.FLAME_COMMANDER -> {
                // Heavy boss, fires multiple weapons
                if (distAbs > 25f && frameIndex % 45 == 0 && enemyAttackCooldown <= 0.2f) {
                    // Fireballs
                    performEnemyRangedAttack(lvl.enemyMinDmg * 1.5f, Color(0xFFFF9800), sizePlus = 1.3f)
                }

                if (distAbs > 16f) {
                    enemyState = FighterState.RUNNING
                    enemyX += if (distanceX > 0) 1.1f else -1.1f
                } else {
                    if (enemyAttackCooldown <= 0f) {
                        performEnemyMeleeAttack(lvl.enemyMinDmg * 1.8f)
                    }
                }
            }
        }
    }

    private fun performEnemyMeleeAttack(damage: Float) {
        enemyState = FighterState.ATTACKING_MELEE
        enemyAttackCooldown = 1.0f + Random.nextFloat() * 0.8f // Randomize attack patterns

        val pClass = playerProfile.value?.className ?: ""
        val damageMultiplier = if (pClass == "Cyber Commando" && playerState == FighterState.DASHING) 0.5f else 1.0f // Shield Check

        val applyDmg = damage * damageMultiplier

        val insideY = abs(enemyY - playerY) < 15f
        // Check if player is hit
        val withinRange = abs(enemyX - playerX) <= 14f
        if (insideY && withinRange && playerState != FighterState.DEAD && playerState != FighterState.DASHING) {
            damagePlayer(applyDmg, isCrit = false)
            spawnSlashParticles(playerX, playerY, Color.Red)
        }

        viewModelScope.launch {
            delay(200)
            if (enemyState == FighterState.ATTACKING_MELEE) {
                enemyState = FighterState.IDLE
            }
        }
    }

    private fun performEnemyRangedAttack(damage: Float, color: Color, sizePlus: Float = 1.0f) {
        enemyState = FighterState.ATTACKING_RANGED
        enemyAttackCooldown = 1.5f + Random.nextFloat() * 1.0f

        val projectileDirection = if (enemyFacingRight) 5f else -5f
        synchronized(projectiles) {
            projectiles.add(
                CombatProjectile(
                    id = ++projectileIdCounter,
                    x = if (enemyFacingRight) enemyX + 4f else enemyX - 4f,
                    y = enemyY - 4f,
                    dx = projectileDirection,
                    isPlayerOwned = false,
                    damage = damage,
                    size = 2f * sizePlus,
                    color = color
                )
            )
        }

        viewModelScope.launch {
            delay(250)
            if (enemyState == FighterState.ATTACKING_RANGED) {
                enemyState = FighterState.IDLE
            }
        }
    }

    private fun collidingHit(proj: CombatProjectile, isPlayerHit: Boolean) {
        val isCrit = Random.nextFloat() < 0.15f
        val dmg = if (isCrit) proj.damage * 1.5f else proj.damage

        if (isPlayerHit) {
            val pClass = playerProfile.value?.className ?: ""
            // Cyber Commando shield active
            val shielded = pClass == "Cyber Commando" && playerState == FighterState.DASHING
            val finalDmg = if (shielded) dmg * 0.5f else dmg

            damagePlayer(finalDmg, isCrit)
            spawnSparkParticles(playerX, playerY - 4f, proj.color, 12)
        } else {
            damageEnemy(dmg, isCrit)
            spawnSparkParticles(enemyX, enemyY - 4f, proj.color, 12)
            increaseCombo()
        }
    }

    private fun damagePlayer(dmg: Float, isCrit: Boolean) {
        playerHealth = max(0f, playerHealth - dmg)
        playerState = FighterState.HIT
        floatingTexts.add(
            FloatingText(
                text = "${dmg.toInt()}",
                x = playerX,
                y = playerY - 12f,
                color = Color.Red,
                maxLife = 20,
                life = 20,
                isCrit = isCrit
            )
        )

        viewModelScope.launch {
            delay(150)
            if (playerState == FighterState.HIT) {
                playerState = FighterState.IDLE
            }
        }
    }

    private fun damageEnemy(dmg: Float, isCrit: Boolean) {
        enemyHealth = max(0f, enemyHealth - dmg)
        enemyState = FighterState.HIT
        floatingTexts.add(
            FloatingText(
                text = "${dmg.toInt()}",
                x = enemyX,
                y = enemyY - 12f,
                color = if (isCrit) Color(0xFFFFEB3B) else Color.White,
                maxLife = 20,
                life = 20,
                isCrit = isCrit
            )
        )

        viewModelScope.launch {
            delay(150)
            if (enemyState == FighterState.HIT) {
                enemyState = FighterState.IDLE
            }
        }
    }

    // --- ACCENT VISUAL GENERATORS ---

    private fun increaseCombo() {
        playerComboCount++
        comboTimer = 1f
        if (playerComboCount > highestComboInBattle) {
            highestComboInBattle = playerComboCount
        }
        if (playerComboCount >= 3) {
            floatingTexts.add(
                FloatingText(
                    text = "$playerComboCount COMBO!",
                    x = playerX,
                    y = playerY - 20f,
                    color = Color(0xFFFFC107),
                    maxLife = 18,
                    life = 18,
                    isCrit = true
                )
            )
        }
    }

    private fun spawnSlashParticles(x: Float, y: Float, color: Color) {
        synchronized(particles) {
            for (i in 0..10) {
                particles.add(
                    GameParticle(
                        x = x,
                        y = y,
                        dx = (Random.nextFloat() - 0.5f) * 6f,
                        dy = (Random.nextFloat() - 0.5f) * 6f,
                        color = color,
                        maxLife = 12,
                        life = 12
                    )
                )
            }
        }
    }

    private fun spawnSparkParticles(x: Float, y: Float, color: Color, count: Int) {
        synchronized(particles) {
            for (i in 0..count) {
                particles.add(
                    GameParticle(
                        x = x,
                        y = y,
                        dx = (Random.nextFloat() - 0.5f) * 4f,
                        dy = (Random.nextFloat() - 0.8f) * 5f,
                        color = color,
                        maxLife = 15,
                        life = 15
                    )
                )
            }
        }
    }

    private fun spawnDustParticles(x: Float, y: Float, color: Color) {
        synchronized(particles) {
            for (i in 0..8) {
                particles.add(
                    GameParticle(
                        x = x,
                        y = y,
                        dx = (Random.nextFloat() - 0.5f) * 2f,
                        dy = -Random.nextFloat() * 1.5f,
                        color = color,
                        maxLife = 18,
                        life = 18
                    )
                )
            }
        }
    }

    private fun spawnGhostParticles(x: Float, y: Float, color: Color) {
        synchronized(particles) {
            for (i in 0..5) {
                particles.add(
                    GameParticle(
                        x = x + (Random.nextFloat() - 0.5f) * 10f,
                        y = y - 4f,
                        dx = 0f,
                        dy = 0f,
                        color = color.copy(alpha = 0.5f),
                        maxLife = 10,
                        life = 10
                    )
                )
            }
        }
    }

    private fun spawnGuestHitSparks(x: Float, y: Float, color: Color) {
        spawnSparkParticles(x, y - 4f, color, 12)
    }

    private fun spawnShieldBurst(x: Float, y: Float, color: Color) {
        synchronized(particles) {
            for (i in 0..15) {
                val angle = (i.toFloat() / 15f) * 2 * Math.PI
                val speed = 2.5f
                particles.add(
                    GameParticle(
                        x = x,
                        y = y - 4f,
                        dx = (kotlin.math.cos(angle) * speed).toFloat(),
                        dy = (kotlin.math.sin(angle) * speed).toFloat(),
                        color = color,
                        maxLife = 15,
                        life = 15
                    )
                )
            }
        }
    }

    private fun spawnFlameOutburst(x: Float, y: Float) {
        synchronized(particles) {
            for (i in 0..25) {
                particles.add(
                    GameParticle(
                        x = x + (Random.nextFloat() - 0.5f) * 15f,
                        y = y - 4f,
                        dx = (Random.nextFloat() - 0.5f) * 4f,
                        dy = -(Random.nextFloat() * 4f + 1f),
                        color = Color(0xFFFF5722),
                        maxLife = 20,
                        life = 20
                    )
                )
            }
        }
    }

    // --- END GAME PROTOCOL ---

    private fun concludeBattle(victory: Boolean) {
        isBattleActive = false
        gameLoopJob?.cancel()

        inputMoveLeft = false
        inputMoveRight = false

        val currentProfile = playerProfile.value ?: PlayerProfile()
        val stage = currentArena

        val earnedGold = if (victory) stage.goldReward else (stage.goldReward * 0.2f).toInt()
        val newGold = currentProfile.gold + earnedGold
        var newHighScore = currentProfile.highScore

        if (victory) {
            val isFlawless = playerHealth >= playerMaxHealth * 0.95f
            val isDoubleDigitCombo = highestComboInBattle >= 8
            
            arenaStatusMessage = when {
                isFlawless -> "FLAWLESS VICTORY! +$earnedGold GOLD"
                isDoubleDigitCombo -> "ULTRA BRUTALITY! +$earnedGold GOLD"
                else -> "FATALITY! VICTORY +$earnedGold GOLD"
            }
            
            val scoreGained = stage.levelNumber * 1000 + (playerHealth * 10).toInt() + (highestComboInBattle * 150)
            if (scoreGained > newHighScore) {
                newHighScore = scoreGained
            }
        } else {
            arenaStatusMessage = "BRUTAL DEFEAT! SAVED +$earnedGold G"
        }

        val updatedProfile = currentProfile.copy(
            gold = newGold,
            highScore = newHighScore,
            level = if (victory && stage.levelNumber == currentProfile.level) currentProfile.level + 1 else currentProfile.level
        )

        // Save progress and battle records securely inside Room database!
        viewModelScope.launch {
            repository.updateProfile(updatedProfile)

            val record = BattleRecord(
                enemyName = stage.enemyName,
                outcome = if (victory) "VICTORY" else "DEFEAT",
                goldEarned = earnedGold,
                playerClass = currentProfile.className,
                difficulty = when (stage.levelNumber) {
                    1 -> "Easy"
                    2 -> "Normal"
                    3 -> "Hard"
                    4 -> "Insane"
                    else -> "Legendary"
                }
            )
            repository.insertRecord(record)
        }
    }

    // --- UPGRADES AND BARRACKS (FIGHTER SELECTION) OPERATIONS ---

    fun changePlayerClass(className: String) {
        val current = playerProfile.value ?: return
        if (current.className == className) return

        viewModelScope.launch {
            repository.updateProfile(current.copy(className = className))
        }
    }

    fun upgradeAttribute(attrType: String) {
        val current = playerProfile.value ?: return
        val cost = getUpgradeCost(attrType, current)

        if (current.gold >= cost) {
            val updated = when (attrType) {
                "HP" -> current.copy(
                    gold = current.gold - cost,
                    hpUpgradeLevel = current.hpUpgradeLevel + 1
                )
                "MELEE" -> current.copy(
                    gold = current.gold - cost,
                    meleeUpgradeLevel = current.meleeUpgradeLevel + 1
                )
                "RANGED" -> current.copy(
                    gold = current.gold - cost,
                    rangedUpgradeLevel = current.rangedUpgradeLevel + 1
                )
                else -> current
            }
            viewModelScope.launch {
                repository.updateProfile(updated)
            }
        }
    }

    fun getUpgradeCost(attrType: String, profile: PlayerProfile): Int {
        val currentLevel = when (attrType) {
            "HP" -> profile.hpUpgradeLevel
            "MELEE" -> profile.meleeUpgradeLevel
            "RANGED" -> profile.rangedUpgradeLevel
            else -> 1
        }
        return 100 + (currentLevel - 1) * 75
    }

    fun purchaseGun(gunId: String) {
        val current = playerProfile.value ?: return
        val gun = availableGuns.firstOrNull { it.id == gunId } ?: return
        
        val purchasedList = current.purchasedGunIdsCsv.split(",").map { it.trim() }.toMutableList()
        if (purchasedList.contains(gunId)) return // already bought
        
        if (current.gold >= gun.price) {
            purchasedList.add(gunId)
            val updated = current.copy(
                gold = current.gold - gun.price,
                purchasedGunIdsCsv = purchasedList.joinToString(",")
            )
            viewModelScope.launch {
                repository.updateProfile(updated)
            }
        }
    }

    fun equipGun(gunId: String) {
        val current = playerProfile.value ?: return
        val purchasedList = current.purchasedGunIdsCsv.split(",").map { it.trim() }
        if (!purchasedList.contains(gunId)) return // not owned
        
        val updated = current.copy(equippedGunId = gunId)
        viewModelScope.launch {
            repository.updateProfile(updated)
        }
    }

    fun clearLogHistory() {
        viewModelScope.launch {
            repository.clearAllRecords()
        }
    }
}

class ShadowArenaViewModelFactory(private val repository: ShadowArenaRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ShadowArenaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ShadowArenaViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
