package com.example.game

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.EchoSoundPlayer
import com.example.data.DungeonId
import com.example.data.GameBalance
import com.example.data.GameRepository
import com.example.data.ItemRarity
import com.example.data.ItemSlot
import com.example.data.LootItem
import com.example.data.NodeType
import com.example.data.PlayerProgress
import com.example.data.UpgradeType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

data class EchoWave(
    val id: Long,
    val xNorm: Float,
    val yNorm: Float,
    val radiusNorm: Float,
    val maxRadiusNorm: Float,
    val alpha: Float,
    val superWave: Boolean,
    val isResonance: Boolean = false,
    val isEnemyWave: Boolean = false,
    val damage: Int = 20,
    val hitMonsterIds: Set<Long> = emptySet()
)

enum class MonsterKind {
    NORMAL,
    ELITE,
    BOSS
}

data class DungeonMonster(
    val id: Long,
    val name: String,
    val kind: MonsterKind,
    val xNorm: Float,
    val yNorm: Float,
    val hp: Int,
    val maxHp: Int,
    val damage: Int,
    val speed: Float,
    val radiusNorm: Float,
    val color: Color,
    val accentColor: Color,
    val phase: Float = 0f,
    val hitFlashSec: Float = 0f,
    val attackCooldownSec: Float = 2.4f,
    val telegraphSec: Float = 0f,
    val spawnGraceSec: Float = 0.55f
)

enum class DropKind {
    GOLD,
    ENERGY,
    POTION,
    ITEM
}

data class FloorDrop(
    val id: Long,
    val kind: DropKind,
    val xNorm: Float,
    val yNorm: Float,
    val amount: Long = 0L,
    val item: LootItem? = null,
    val pulsePhase: Float = 0f,
    val magnetizing: Boolean = false
)

data class HeroTrail(
    val id: Long,
    val xNorm: Float,
    val yNorm: Float,
    val ageSec: Float,
    val maxAgeSec: Float,
    val isDashGhost: Boolean
)

data class Particle(
    val id: Long,
    val xNorm: Float,
    val yNorm: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val life: Float,
    val maxLife: Float,
    val sizeDp: Float
)

data class FloatingLabel(
    val id: Long,
    val xNorm: Float,
    val yNorm: Float,
    val text: String,
    val color: Color,
    val ageSec: Float = 0f
)

data class DungeonRunSummary(
    val dungeon: DungeonId,
    val reasonTitle: String,
    val reasonSubtitle: String,
    val highestRoom: Int,
    val monstersKilled: Int,
    val bossesKilled: Int,
    val goldEarned: Long,
    val energyEarned: Long,
    val itemsFound: List<LootItem>
)

enum class ActiveOverlay {
    NONE,
    HUB,
    MAP,
    IDLE,
    PAUSE,
    OFFLINE_WELCOME,
    DUNGEON_GATE,
    DUNGEON_SUMMARY
}

enum class HubTab(val label: String) {
    UPGRADES("Geliştir"),
    INVENTORY("Envanter"),
    ACHIEVEMENTS("Başarım")
}

sealed interface CloudLoadState {
    data object Loading : CloudLoadState
    data object Ready : CloudLoadState
    data class Error(val message: String) : CloudLoadState
}

data class GameUiState(
    val loadState: CloudLoadState = CloudLoadState.Loading,
    val progress: PlayerProgress = PlayerProgress(),
    // Hub vs Progressive Dungeon mode
    val activeDungeon: DungeonId? = null,
    val selectedDungeon: DungeonId? = null,
    val dungeonRoom: Int = 1,
    val roomThemeSeed: Int = 0,
    val dungeonTimeLeftSec: Float = 0f,
    val dungeonMaxTimeSec: Float = 90f,
    val roomCleared: Boolean = false,
    val roomTransitionFlash: Float = 0f,
    val dungeonSummary: DungeonRunSummary? = null,
    // Active run stats
    val runMonstersKilled: Int = 0,
    val runBossesKilled: Int = 0,
    val runGoldEarned: Long = 0L,
    val runEnergyEarned: Long = 0L,
    val runItemsFound: List<LootItem> = emptyList(),
    // Free-roaming hero state
    val heroX: Float = 0.50f,
    val heroY: Float = 0.55f,
    val heroVelX: Float = 0f,
    val heroVelY: Float = 0f,
    val heroFacingX: Float = 0f,
    val heroFacingY: Float = 1f,
    val walkCycle: Float = 0f,
    val isMoving: Boolean = false,
    val moveTargetX: Float? = null,
    val moveTargetY: Float? = null,
    // RPG Hero combat stats
    val heroHp: Int = 100,
    val heroMaxHp: Int = 100,
    val dashCooldownSec: Float = 0f,
    val dashMaxCooldownSec: Float = 2.0f,
    val dashActiveSec: Float = 0f,
    val invulnSec: Float = 0f,
    val damageFlash: Float = 0f,
    val screenShake: Float = 0f,
    val resonanceCharge: Float = 0.25f,
    // Entities
    val waves: List<EchoWave> = emptyList(),
    val monsters: List<DungeonMonster> = emptyList(),
    val drops: List<FloorDrop> = emptyList(),
    val trails: List<HeroTrail> = emptyList(),
    val particles: List<Particle> = emptyList(),
    val labels: List<FloatingLabel> = emptyList(),
    // UI state
    val overlay: ActiveOverlay = ActiveOverlay.NONE,
    val hubTab: HubTab = HubTab.UPGRADES,
    val soundEnabled: Boolean = true,
    val toastMessage: String? = null,
    val roomBannerText: String? = null,
    val offlineSecondsAway: Long = 0L,
    val offlineEnergyEarned: Long = 0L,
    val comboCount: Int = 0,
    val comboTimerSec: Float = 0f,
    val echoFlash: Float = 0f,
    val animTimeSec: Float = 0f,
    val autoEchoProgress: Float = 0f,
    val nowEpochMs: Long = System.currentTimeMillis()
) {
    val isInDungeon: Boolean get() = activeDungeon != null
    val activeBoss: DungeonMonster? get() = monsters.firstOrNull { it.kind == MonsterKind.BOSS }
}

class GameViewModel(
    private val repository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    val soundPlayer = EchoSoundPlayer()

    private var nextEntityId = 1L
    private var autoEchoAccumSec = 0f
    private var idleEnergyFraction = 0.0
    private var trailSpawnAccumSec = 0f
    private var portalPromptCooldownSec = 0f
    private var dashHitMonsterIds = mutableSetOf<Long>()
    private var saveDirty = false
    private var lastSaveJob: Job? = null
    private var toastClearJob: Job? = null
    private var roomBannerJob: Job? = null
    private var pendingSaveAccumulatorSec = 0f

    @Volatile
    private var joystickX: Float = 0f
    @Volatile
    private var joystickY: Float = 0f

    init {
        loadProgress()
    }

    fun setJoystickInput(x: Float, y: Float) {
        val len = hypot(x, y)
        if (len > 0.08f) {
            val scale = len.coerceAtMost(1f) / len
            joystickX = x * scale
            joystickY = y * scale
            if (_uiState.value.moveTargetX != null) {
                _uiState.update { it.copy(moveTargetX = null, moveTargetY = null) }
            }
        } else {
            joystickX = 0f
            joystickY = 0f
        }
    }

    fun loadProgress() {
        viewModelScope.launch {
            _uiState.update { it.copy(loadState = CloudLoadState.Loading) }
            val result = repository.loadOrCreateProgress()
            result.fold(
                onSuccess = { loaded ->
                    val now = System.currentTimeMillis()
                    val elapsedMs = (now - loaded.lastActiveEpochMs).coerceIn(0L, 12L * 3600L * 1000L)
                    val elapsedSec = elapsedMs / 1000L
                    val hourly = GameBalance.hourlyIdleEnergy(loaded)
                    val earnedOffline = if (elapsedSec >= 25L) {
                        ((hourly * elapsedSec) / 3600L).coerceAtLeast(1L)
                    } else 0L

                    val updatedProgress = loaded.copy(
                        pendingIdleEnergy = (loaded.pendingIdleEnergy + earnedOffline).coerceAtMost(1_000_000_000L),
                        lastActiveEpochMs = now
                    )
                    val maxHp = GameBalance.heroMaxHp(updatedProgress)
                    val showWelcome = earnedOffline > 0L
                    _uiState.update {
                        it.copy(
                            loadState = CloudLoadState.Ready,
                            progress = updatedProgress,
                            activeDungeon = null,
                            heroX = 0.50f,
                            heroY = 0.54f,
                            heroHp = maxHp,
                            heroMaxHp = maxHp,
                            monsters = emptyList(),
                            drops = emptyList(),
                            waves = emptyList(),
                            overlay = if (showWelcome) ActiveOverlay.OFFLINE_WELCOME else ActiveOverlay.NONE,
                            offlineSecondsAway = elapsedSec,
                            offlineEnergyEarned = earnedOffline,
                            nowEpochMs = now
                        )
                    }
                    if (earnedOffline > 0L) persistNow(updatedProgress)
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            loadState = CloudLoadState.Error(
                                error.message ?: "Yerel kayıt yüklenemedi. Lütfen tekrar dene."
                            )
                        )
                    }
                }
            )
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            soundPlayer.stopAll()
            val result = repository.resetProgress()
            result.onSuccess { fresh ->
                joystickX = 0f
                joystickY = 0f
                val maxHp = GameBalance.heroMaxHp(fresh)
                _uiState.update {
                    it.copy(
                        progress = fresh,
                        activeDungeon = null,
                        selectedDungeon = null,
                        dungeonSummary = null,
                        heroX = 0.50f,
                        heroY = 0.54f,
                        heroHp = maxHp,
                        heroMaxHp = maxHp,
                        moveTargetX = null,
                        moveTargetY = null,
                        resonanceCharge = 0.25f,
                        waves = emptyList(),
                        monsters = emptyList(),
                        drops = emptyList(),
                        particles = emptyList(),
                        labels = emptyList(),
                        trails = emptyList(),
                        overlay = ActiveOverlay.NONE,
                        comboCount = 0,
                        comboTimerSec = 0f
                    )
                }
                showToast("İlerleme sıfırlandı! Meydandasın.")
            }
        }
    }

    fun openDungeonGate(dungeon: DungeonId) {
        joystickX = 0f
        joystickY = 0f
        _uiState.update {
            it.copy(
                selectedDungeon = dungeon,
                moveTargetX = null,
                moveTargetY = null,
                overlay = ActiveOverlay.DUNGEON_GATE
            )
        }
    }

    fun enterDungeon(dungeon: DungeonId) {
        val state = _uiState.value
        val p = state.progress
        if (p.level < dungeon.minLevel) {
            showToast("Bu zindan için en az Lv.${dungeon.minLevel} gerekli!")
            return
        }
        if (p.gold < dungeon.entryGoldCost) {
            showToast("Giriş için ${GameBalance.formatCompact(dungeon.entryGoldCost)} altın gerekli!")
            return
        }
        val afterFee = p.copy(gold = p.gold - dungeon.entryGoldCost)
        val maxHp = GameBalance.heroMaxHp(afterFee)
        val roomMonsters = spawnRoomMonsters(dungeon, room = 1)
        joystickX = 0f
        joystickY = 0f
        autoEchoAccumSec = 0f
        dashHitMonsterIds.clear()
        soundPlayer.playEchoPulse(superWave = true)
        _uiState.update {
            it.copy(
                progress = afterFee,
                activeDungeon = dungeon,
                selectedDungeon = null,
                dungeonRoom = 1,
                roomThemeSeed = Random.nextInt(1000),
                dungeonTimeLeftSec = dungeon.durationSeconds.toFloat(),
                dungeonMaxTimeSec = dungeon.durationSeconds.toFloat(),
                roomCleared = false,
                roomTransitionFlash = 0.85f,
                runMonstersKilled = 0,
                runBossesKilled = 0,
                runGoldEarned = 0L,
                runEnergyEarned = 0L,
                runItemsFound = emptyList(),
                heroX = 0.50f,
                heroY = 0.72f,
                heroHp = maxHp,
                heroMaxHp = maxHp,
                invulnSec = 1.2f,
                dashCooldownSec = 0f,
                dashActiveSec = 0f,
                moveTargetX = null,
                moveTargetY = null,
                waves = emptyList(),
                monsters = roomMonsters,
                drops = emptyList(),
                trails = emptyList(),
                particles = emptyList(),
                labels = emptyList(),
                comboCount = 0,
                comboTimerSec = 0f,
                overlay = ActiveOverlay.NONE
            )
        }
        showRoomBanner("${dungeon.title} • Oda 1")
        persistNow(afterFee)
    }

    fun returnToHubFromDungeon(voluntary: Boolean = true) {
        val state = _uiState.value
        val dungeon = state.activeDungeon ?: return
        val maxHp = GameBalance.heroMaxHp(state.progress)
        val updatedProgress = state.progress.recordDungeonFloor(dungeon, state.dungeonRoom)
        portalPromptCooldownSec = 1.6f
        joystickX = 0f
        joystickY = 0f
        soundPlayer.stopAll()
        if (voluntary) {
            _uiState.update {
                it.copy(
                    progress = updatedProgress,
                    activeDungeon = null,
                    heroX = 0.50f,
                    heroY = 0.54f,
                    heroHp = maxHp,
                    heroMaxHp = maxHp,
                    moveTargetX = null,
                    moveTargetY = null,
                    waves = emptyList(),
                    monsters = emptyList(),
                    drops = emptyList(),
                    trails = emptyList(),
                    particles = emptyList(),
                    labels = emptyList(),
                    roomCleared = false,
                    roomBannerText = null,
                    overlay = ActiveOverlay.NONE
                )
            }
            showToast("Yankı Meydanı'na dönüldü.")
            persistNow(updatedProgress)
        } else {
            val summary = DungeonRunSummary(
                dungeon = dungeon,
                reasonTitle = if (state.heroHp <= 0) "Düştün!" else "Zindan Kapandı!",
                reasonSubtitle = if (state.heroHp <= 0) {
                    "Canın tükendi, topladığın tüm ganimetlerle meydana taşındın."
                } else {
                    "Zindanın süresi doldu, kazandığın eşya ve altınlar sende kaldı!"
                },
                highestRoom = state.dungeonRoom,
                monstersKilled = state.runMonstersKilled,
                bossesKilled = state.runBossesKilled,
                goldEarned = state.runGoldEarned,
                energyEarned = state.runEnergyEarned,
                itemsFound = state.runItemsFound
            )
            _uiState.update {
                it.copy(
                    progress = updatedProgress,
                    activeDungeon = null,
                    dungeonSummary = summary,
                    heroX = 0.50f,
                    heroY = 0.54f,
                    heroHp = maxHp,
                    heroMaxHp = maxHp,
                    moveTargetX = null,
                    moveTargetY = null,
                    waves = emptyList(),
                    monsters = emptyList(),
                    drops = emptyList(),
                    trails = emptyList(),
                    particles = emptyList(),
                    labels = emptyList(),
                    roomCleared = false,
                    roomBannerText = null,
                    overlay = ActiveOverlay.DUNGEON_SUMMARY
                )
            }
            persistNow(updatedProgress)
        }
    }

    fun stepFrame(dtRaw: Float) {
        val dt = dtRaw.coerceIn(0f, 0.05f)
        val state = _uiState.value
        if (state.loadState !is CloudLoadState.Ready) return
        val paused = state.overlay != ActiveOverlay.NONE

        val newTime = state.animTimeSec + dt
        val now = System.currentTimeMillis()
        var progress = state.progress

        // Passive idle energy keeps ticking outside Pause
        if (state.overlay != ActiveOverlay.PAUSE) {
            val perSec = GameBalance.hourlyIdleEnergy(progress) / 3600.0
            idleEnergyFraction += perSec * dt
            if (idleEnergyFraction >= 1.0) {
                val whole = idleEnergyFraction.toLong()
                idleEnergyFraction -= whole.toDouble()
                progress = progress.copy(
                    pendingIdleEnergy = (progress.pendingIdleEnergy + whole).coerceAtMost(1_000_000_000L)
                )
                saveDirty = true
            }
        }

        if (paused) {
            _uiState.update { it.copy(progress = progress, animTimeSec = newTime, nowEpochMs = now) }
            return
        }

        portalPromptCooldownSec = (portalPromptCooldownSec - dt).coerceAtLeast(0f)

        // 1. HERO MOVEMENT (shared between Hub & Dungeon!)
        var heroX = state.heroX
        var heroY = state.heroY
        var moveTargetX = state.moveTargetX
        var moveTargetY = state.moveTargetY
        var facingX = state.heroFacingX
        var facingY = state.heroFacingY
        val prevDashActive = state.dashActiveSec
        val dashActive = (state.dashActiveSec - dt).coerceAtLeast(0f)
        if (prevDashActive > 0f && dashActive <= 0f) dashHitMonsterIds.clear()
        val dashCd = (state.dashCooldownSec - dt).coerceAtLeast(0f)
        var invuln = (state.invulnSec - dt).coerceAtLeast(0f)
        var dmgFlash = (state.damageFlash - dt * 2.6f).coerceAtLeast(0f)
        var shake = (state.screenShake - dt * 3.8f).coerceAtLeast(0f)
        val transitionFlash = (state.roomTransitionFlash - dt * 1.9f).coerceAtLeast(0f)

        var dirX = joystickX
        var dirY = joystickY
        if (hypot(dirX, dirY) < 0.08f && moveTargetX != null && moveTargetY != null) {
            val dx = moveTargetX - heroX
            val dy = moveTargetY - heroY
            val dist = hypot(dx, dy)
            if (dist < 0.025f) {
                moveTargetX = null
                moveTargetY = null
            } else {
                dirX = dx / dist
                dirY = dy / dist
            }
        }

        val speedBoost = 1f + ((progress.speedLevel - 1L).coerceAtMost(15L) * 0.022f)
        val moveSpeed = (if (dashActive > 0f) 0.92f else 0.35f) * speedBoost
        val moving = dashActive > 0f || hypot(dirX, dirY) >= 0.08f

        val vx: Float
        val vy: Float
        if (dashActive > 0f) {
            val fLen = hypot(facingX, facingY).coerceAtLeast(0.01f)
            vx = (facingX / fLen) * moveSpeed
            vy = (facingY / fLen) * moveSpeed
        } else if (moving) {
            vx = dirX * moveSpeed
            vy = dirY * moveSpeed
            facingX = dirX
            facingY = dirY
        } else {
            vx = 0f
            vy = 0f
        }

        val minY = if (state.isInDungeon) 0.19f else 0.34f
        val maxY = if (state.isInDungeon) 0.78f else 0.74f
        heroX = (heroX + vx * dt).coerceIn(0.10f, 0.90f)
        heroY = (heroY + vy * dt).coerceIn(minY, maxY)
        val walkCycle = if (moving) state.walkCycle + dt * (if (dashActive > 0f) 18f else 11.5f) else state.walkCycle

        val trails = state.trails.mapNotNull { tr ->
            val nextAge = tr.ageSec + dt
            if (nextAge < tr.maxAgeSec) tr.copy(ageSec = nextAge) else null
        }.toMutableList()
        if (moving) {
            trailSpawnAccumSec += dt
            val every = if (dashActive > 0f) 0.032f else 0.16f
            if (trailSpawnAccumSec >= every) {
                trailSpawnAccumSec = 0f
                trails.add(
                    HeroTrail(
                        id = nextEntityId++,
                        xNorm = heroX,
                        yNorm = heroY + 0.01f,
                        ageSec = 0f,
                        maxAgeSec = if (dashActive > 0f) 0.28f else 0.85f,
                        isDashGhost = dashActive > 0f
                    )
                )
            }
        }

        // HUB MODE: check if hero walked into one of the 4 rune-circle teleport portals!
        val activeDungeon = state.activeDungeon
        if (activeDungeon == null) {
            val updatedWaves = state.waves.mapNotNull { wave ->
                val nextR = wave.radiusNorm + 0.45f * dt
                if (nextR < wave.maxRadiusNorm) {
                    wave.copy(radiusNorm = nextR, alpha = (1f - nextR / wave.maxRadiusNorm) * 0.78f)
                } else null
            }
            val keptParticles = (state.particles).mapNotNull { p ->
                val nl = p.life + dt
                if (nl < p.maxLife) p.copy(xNorm = p.xNorm + p.vx * dt, yNorm = p.yNorm + p.vy * dt, life = nl) else null
            }.takeLast(60)
            val keptLabels = state.labels.mapNotNull { l ->
                val na = l.ageSec + dt
                if (na < 1.2f) l.copy(yNorm = l.yNorm - 0.06f * dt, ageSec = na) else null
            }.takeLast(8)

            // Trigger portal entry preview if player physically walks onto a portal
            if (portalPromptCooldownSec <= 0f && moving) {
                val touched = DungeonId.entries.firstOrNull { d ->
                    hypot(heroX - d.portalX, (heroY - d.portalY) * 1.15f) < 0.068f
                }
                if (touched != null) {
                    portalPromptCooldownSec = 1.4f
                    joystickX = 0f
                    joystickY = 0f
                    soundPlayer.playEchoPulse(false)
                    _uiState.update {
                        it.copy(
                            progress = progress,
                            heroX = heroX,
                            heroY = heroY,
                            heroVelX = 0f,
                            heroVelY = 0f,
                            moveTargetX = null,
                            moveTargetY = null,
                            isMoving = false,
                            selectedDungeon = touched,
                            overlay = ActiveOverlay.DUNGEON_GATE,
                            animTimeSec = newTime,
                            nowEpochMs = now
                        )
                    }
                    return
                }
            }

            if (saveDirty) {
                pendingSaveAccumulatorSec += dt
                if (pendingSaveAccumulatorSec >= 8f) {
                    pendingSaveAccumulatorSec = 0f
                    saveDirty = false
                    persistNow(progress)
                }
            }

            val maxHp = GameBalance.heroMaxHp(progress)
            _uiState.update {
                it.copy(
                    progress = progress,
                    heroX = heroX,
                    heroY = heroY,
                    heroVelX = vx,
                    heroVelY = vy,
                    heroFacingX = facingX,
                    heroFacingY = facingY,
                    walkCycle = walkCycle,
                    isMoving = moving,
                    moveTargetX = moveTargetX,
                    moveTargetY = moveTargetY,
                    heroHp = maxHp,
                    heroMaxHp = maxHp,
                    dashCooldownSec = dashCd,
                    dashActiveSec = dashActive,
                    invulnSec = invuln,
                    damageFlash = dmgFlash,
                    screenShake = shake,
                    roomTransitionFlash = transitionFlash,
                    waves = updatedWaves,
                    trails = trails.takeLast(18),
                    particles = keptParticles,
                    labels = keptLabels,
                    echoFlash = (it.echoFlash - dt * 2.8f).coerceAtLeast(0f),
                    animTimeSec = newTime,
                    nowEpochMs = now
                )
            }
            return
        }

        // =================== ACTIVE PROGRESSIVE DUNGEON LOOP ===================
        var timeLeft = (state.dungeonTimeLeftSec - dt).coerceAtLeast(0f)
        var heroHp = state.heroHp
        val heroMaxHp = GameBalance.heroMaxHp(progress)
        var resonance = state.resonanceCharge
        var combo = state.comboCount
        var comboTimer = (state.comboTimerSec - dt).coerceAtLeast(0f)
        if (comboTimer <= 0f) combo = 0
        var room = state.dungeonRoom
        var roomCleared = state.roomCleared
        var roomThemeSeed = state.roomThemeSeed
        var runMonstersKilled = state.runMonstersKilled
        var runBossesKilled = state.runBossesKilled
        var runGold = state.runGoldEarned
        var runEnergy = state.runEnergyEarned
        val runItems = state.runItemsFound.toMutableList()
        val particleAdds = mutableListOf<Particle>()
        val labelAdds = mutableListOf<FloatingLabel>()

        // Auto-echo attack pulse while monsters remain!
        val interval = GameBalance.autoEchoIntervalSec(progress.speedLevel)
        val wavePool = state.waves.toMutableList()
        if (!roomCleared) {
            autoEchoAccumSec += dt
            if (autoEchoAccumSec >= interval) {
                autoEchoAccumSec = 0f
                wavePool.add(
                    EchoWave(
                        id = nextEntityId++,
                        xNorm = heroX,
                        yNorm = heroY,
                        radiusNorm = 0.03f,
                        maxRadiusNorm = GameBalance.echoMaxRadiusNorm(progress.rangeLevel) * 0.85f,
                        alpha = 0.88f,
                        superWave = false,
                        damage = (GameBalance.heroAttackPower(progress) * 0.85f).toInt().coerceAtLeast(10)
                    )
                )
            }
        }

        val activeMonsters = state.monsters.toMutableList()
        val dropsList = state.drops.toMutableList()
        val updatedWaves = mutableListOf<EchoWave>()

        // Update waves & hit monsters / hero (for enemy boss waves)
        for (wave in wavePool) {
            val wSpeed = when {
                wave.isEnemyWave -> 0.44f
                wave.isResonance -> 0.82f
                wave.superWave -> 0.62f
                else -> 0.48f
            }
            val nextR = wave.radiusNorm + wSpeed * dt
            val ratio = (nextR / wave.maxRadiusNorm).coerceIn(0f, 1f)
            val nextAlpha = (1f - ratio) * if (wave.isResonance || wave.superWave) 1f else 0.88f

            if (wave.isEnemyWave) {
                // Check hit against hero!
                val dHero = hypot(heroX - wave.xNorm, (heroY - wave.yNorm) * 1.12f)
                if (dHero <= nextR + 0.025f && dHero >= wave.radiusNorm - 0.045f && invuln <= 0f && dashActive <= 0f) {
                    heroHp = (heroHp - wave.damage).coerceAtLeast(0)
                    invuln = 1.0f
                    dmgFlash = 1f
                    shake = 0.55f
                    combo = 0
                    labelAdds.add(FloatingLabel(nextEntityId++, heroX, heroY - 0.06f, "-${wave.damage} HP", Color(0xFFFF6B6B)))
                    particleAdds.addAll(spawnSparkles(heroX, heroY, Color(0xFFFF5A5A), 12))
                }
                if (nextR < wave.maxRadiusNorm) {
                    updatedWaves.add(wave.copy(radiusNorm = nextR, alpha = nextAlpha))
                }
                continue
            }

            // Player wave damages each monster AT MOST ONCE (hitMonsterIds prevents multi-frame loops!)
            val alreadyHit = wave.hitMonsterIds.toMutableSet()
            for (i in activeMonsters.indices) {
                val m = activeMonsters[i]
                if (m.hp <= 0 || m.id in alreadyHit || m.spawnGraceSec > 0f) continue
                val dist = hypot(m.xNorm - wave.xNorm, (m.yNorm - wave.yNorm) * 1.12f)
                val hits = dist <= nextR + m.radiusNorm && (wave.isResonance || dist >= wave.radiusNorm - 0.065f)
                if (hits) {
                    alreadyHit.add(m.id)
                    val dmg = wave.damage
                    val newHp = (m.hp - dmg).coerceAtLeast(0)
                    activeMonsters[i] = m.copy(hp = newHp, hitFlashSec = 0.16f)
                    particleAdds.addAll(spawnSparkles(m.xNorm, m.yNorm, if (wave.isResonance) Color(0xFFFFD54F) else Color(0xFF7CEAFF), 6))
                    labelAdds.add(
                        FloatingLabel(
                            nextEntityId++,
                            m.xNorm,
                            m.yNorm - m.radiusNorm,
                            "-$dmg",
                            if (wave.isResonance || wave.superWave) Color(0xFFFFE066) else Color(0xFF9BEFFF)
                        )
                    )
                    if (newHp <= 0) {
                        val killRes = handleMonsterDefeated(m, activeDungeon, room, progress, combo, now)
                        progress = killRes.progress
                        combo = killRes.combo
                        comboTimer = 4.6f
                        resonance = (resonance + killRes.resonanceGain).coerceAtMost(1f)
                        timeLeft = (timeLeft + killRes.timeBonusSec).coerceAtMost(state.dungeonMaxTimeSec + 30f)
                        runGold += killRes.goldGain
                        runEnergy += killRes.energyGain
                        if (m.kind == MonsterKind.BOSS) runBossesKilled += 1 else runMonstersKilled += 1
                        shake = maxOf(shake, if (m.kind == MonsterKind.BOSS) 0.7f else 0.22f)
                        dropsList.addAll(killRes.drops)
                        particleAdds.addAll(killRes.particles)
                        labelAdds.add(killRes.label)
                        soundPlayer.playDiscover(m.kind != MonsterKind.NORMAL)
                        if (killRes.leveledUp) {
                            soundPlayer.playUpgrade()
                            heroHp = GameBalance.heroMaxHp(progress)
                            showToast("Seviye Atladın! Lv.${progress.level} (Can Yenilendi)")
                        }
                    }
                }
            }
            if (nextR < wave.maxRadiusNorm) {
                updatedWaves.add(wave.copy(radiusNorm = nextR, alpha = nextAlpha, hitMonsterIds = alreadyHit))
            }
        }

        // Monsters AI & Hero Collision / Dash Slash
        val keptMonsters = mutableListOf<DungeonMonster>()
        for (m in activeMonsters) {
            if (m.hp <= 0) continue
            val nextGrace = (m.spawnGraceSec - dt).coerceAtLeast(0f)
            val nextFlash = (m.hitFlashSec - dt).coerceAtLeast(0f)
            val dx = heroX - m.xNorm
            val dy = heroY - m.yNorm
            val dHero = hypot(dx, dy).coerceAtLeast(0.01f)
            val chaseSpeed = if (nextGrace > 0f) 0f else m.speed * (if (m.kind == MonsterKind.BOSS && m.hp < m.maxHp / 2) 1.32f else 1f)
            val wobble = sin(m.phase * 1.7f) * 0.03f
            val nx = (m.xNorm + ((dx / dHero) * chaseSpeed + wobble) * dt).coerceIn(0.11f, 0.89f)
            val ny = (m.yNorm + (dy / dHero) * chaseSpeed * dt).coerceIn(0.21f, 0.77f)
            var nextAtkCd = (m.attackCooldownSec - dt).coerceAtLeast(0f)
            var nextTelegraph = m.telegraphSec

            // Boss telegraph shockwave attack!
            if (m.kind == MonsterKind.BOSS && nextGrace <= 0f) {
                if (nextTelegraph > 0f) {
                    nextTelegraph -= dt
                    if (nextTelegraph <= 0f) {
                        updatedWaves.add(
                            EchoWave(
                                id = nextEntityId++,
                                xNorm = nx,
                                yNorm = ny,
                                radiusNorm = 0.04f,
                                maxRadiusNorm = 0.44f,
                                alpha = 1f,
                                superWave = true,
                                isEnemyWave = true,
                                damage = m.damage
                            )
                        )
                        shake = maxOf(shake, 0.35f)
                        nextAtkCd = if (m.hp < m.maxHp / 2) 2.5f else 3.4f
                    }
                } else if (nextAtkCd <= 0f) {
                    nextTelegraph = 0.85f
                }
            }

            // Dash slash or Hero contact damage
            if (nextGrace <= 0f && hypot(heroX - nx, (heroY - ny) * 1.1f) < (m.radiusNorm + 0.038f)) {
                if (dashActive > 0f && m.id !in dashHitMonsterIds) {
                    dashHitMonsterIds.add(m.id)
                    val dashDmg = (GameBalance.heroAttackPower(progress) * 1.4f).toInt()
                    val newHp = (m.hp - dashDmg).coerceAtLeast(0)
                    labelAdds.add(FloatingLabel(nextEntityId++, nx, ny - 0.05f, "Atılma -$dashDmg!", Color(0xFF7CEAFF)))
                    particleAdds.addAll(spawnSparkles(nx, ny, Color(0xFF7CEAFF), 10))
                    if (newHp <= 0) {
                        val killRes = handleMonsterDefeated(m, activeDungeon, room, progress, combo, now)
                        progress = killRes.progress
                        combo = killRes.combo
                        comboTimer = 4.6f
                        resonance = (resonance + killRes.resonanceGain).coerceAtMost(1f)
                        timeLeft = (timeLeft + killRes.timeBonusSec).coerceAtMost(state.dungeonMaxTimeSec + 30f)
                        runGold += killRes.goldGain
                        runEnergy += killRes.energyGain
                        if (m.kind == MonsterKind.BOSS) runBossesKilled += 1 else runMonstersKilled += 1
                        dropsList.addAll(killRes.drops)
                        particleAdds.addAll(killRes.particles)
                        labelAdds.add(killRes.label)
                        soundPlayer.playDiscover(true)
                        continue
                    } else {
                        keptMonsters.add(
                            m.copy(
                                xNorm = (nx - (dx / dHero) * 0.09f).coerceIn(0.11f, 0.89f),
                                yNorm = (ny - (dy / dHero) * 0.09f).coerceIn(0.21f, 0.77f),
                                hp = newHp,
                                hitFlashSec = 0.2f,
                                phase = m.phase + dt * 2.2f,
                                attackCooldownSec = nextAtkCd,
                                telegraphSec = nextTelegraph,
                                spawnGraceSec = 0f
                            )
                        )
                        continue
                    }
                } else if (invuln <= 0f && dashActive <= 0f) {
                    heroHp = (heroHp - m.damage).coerceAtLeast(0)
                    invuln = 1.05f
                    dmgFlash = 1f
                    shake = 0.55f
                    combo = 0
                    labelAdds.add(FloatingLabel(nextEntityId++, heroX, heroY - 0.06f, "-${m.damage} HP", Color(0xFFFF6B6B)))
                    particleAdds.addAll(spawnSparkles(heroX, heroY, Color(0xFFFF5A5A), 12))
                    // Push monster back slightly
                    keptMonsters.add(
                        m.copy(
                            xNorm = (nx - (dx / dHero) * 0.11f).coerceIn(0.11f, 0.89f),
                            yNorm = (ny - (dy / dHero) * 0.11f).coerceIn(0.21f, 0.77f),
                            hitFlashSec = nextFlash,
                            phase = m.phase + dt * 2.2f,
                            attackCooldownSec = nextAtkCd,
                            telegraphSec = nextTelegraph,
                            spawnGraceSec = 0f
                        )
                    )
                    continue
                }
            }
            keptMonsters.add(
                m.copy(
                    xNorm = nx,
                    yNorm = ny,
                    hitFlashSec = nextFlash,
                    phase = m.phase + dt * 2.2f,
                    attackCooldownSec = nextAtkCd,
                    telegraphSec = nextTelegraph,
                    spawnGraceSec = nextGrace
                )
            )
        }

        // Check if current room was JUST cleared!
        if (!roomCleared && keptMonsters.isEmpty()) {
            roomCleared = true
            soundPlayer.playChestOpen()
            progress = progress.recordDungeonFloor(activeDungeon, room)
            saveDirty = true
            showRoomBanner("Oda $room Temizlendi! Üstteki Kapıdan İlerle →")
        }

        // Collect floor drops (magnet pulls loot when hero walks near OR room cleared!)
        val magnetDist = if (roomCleared) 0.55f else if (dashActive > 0f) 0.25f else 0.17f
        val keptDrops = mutableListOf<FloorDrop>()
        for (drop in dropsList) {
            val d = hypot(heroX - drop.xNorm, (heroY - drop.yNorm) * 1.1f)
            val pull = drop.magnetizing || d < magnetDist
            var dx = drop.xNorm
            var dy = drop.yNorm
            if (pull && d > 0.008f) {
                val ps = if (roomCleared) 0.82f else 0.62f
                dx += ((heroX - dx) / d) * ps * dt
                dy += ((heroY - dy) / d) * ps * dt
            }
            if (hypot(heroX - dx, (heroY - dy) * 1.1f) < 0.068f) {
                when (drop.kind) {
                    DropKind.GOLD -> {
                        progress = progress.copy(gold = progress.gold + drop.amount)
                        runGold += drop.amount
                        labelAdds.add(FloatingLabel(nextEntityId++, dx, dy, "+${drop.amount} Altın", Color(0xFFFFD54F)))
                    }
                    DropKind.ENERGY -> {
                        progress = progress.copy(echoEnergy = progress.echoEnergy + drop.amount)
                        runEnergy += drop.amount
                        labelAdds.add(FloatingLabel(nextEntityId++, dx, dy, "+${drop.amount} Enerji", Color(0xFFC07BFF)))
                    }
                    DropKind.POTION -> {
                        val heal = (heroMaxHp * 0.34f).toInt().coerceAtLeast(25)
                        heroHp = (heroHp + heal).coerceAtMost(heroMaxHp)
                        labelAdds.add(FloatingLabel(nextEntityId++, dx, dy, "+$heal Can", Color(0xFF4ADE80)))
                        soundPlayer.playUpgrade()
                    }
                    DropKind.ITEM -> {
                        val item = drop.item
                        if (item != null) {
                            val updatedInv = (listOf(item) + progress.inventoryItems).take(40)
                            progress = progress.copy(inventoryItems = updatedInv)
                            runItems.add(item)
                            val col = Color(item.rarity.colorHex)
                            labelAdds.add(FloatingLabel(nextEntityId++, dx, dy - 0.02f, item.name, col))
                            if (item.rarity.ordinal >= ItemRarity.RARE.ordinal) {
                                showToast("${item.rarity.label} Eşya: ${item.name}!")
                            }
                            soundPlayer.playChestOpen()
                        }
                    }
                }
                saveDirty = true
            } else {
                keptDrops.add(drop.copy(xNorm = dx, yNorm = dy, pulsePhase = drop.pulsePhase + dt * 3f, magnetizing = pull))
            }
        }

        // Exit Gate to NEXT PROGRESSIVE ROOM when roomCleared!
        if (roomCleared && hypot(heroX - 0.50f, (heroY - 0.215f) * 1.15f) < 0.088f) {
            room += 1
            roomThemeSeed = Random.nextInt(1000)
            roomCleared = false
            heroHp = (heroHp + (heroMaxHp * 0.22f).toInt()).coerceAtMost(heroMaxHp)
            heroX = 0.50f
            heroY = 0.72f
            moveTargetX = null
            moveTargetY = null
            invuln = 1.1f
            progress = progress.recordDungeonFloor(activeDungeon, room)
            soundPlayer.playEchoPulse(superWave = true)
            val isBossRoom = room % 3 == 0
            showRoomBanner(if (isBossRoom) "BOSS ODASI: ${activeDungeon.bossName}!" else "${activeDungeon.title} • Oda $room")
            val nextMonsters = spawnRoomMonsters(activeDungeon, room)
            _uiState.update {
                it.copy(
                    progress = progress,
                    dungeonRoom = room,
                    roomThemeSeed = roomThemeSeed,
                    roomCleared = false,
                    roomTransitionFlash = 1f,
                    dungeonTimeLeftSec = timeLeft,
                    heroX = heroX,
                    heroY = heroY,
                    heroHp = heroHp,
                    heroMaxHp = heroMaxHp,
                    moveTargetX = null,
                    moveTargetY = null,
                    invulnSec = invuln,
                    waves = emptyList(),
                    monsters = nextMonsters,
                    drops = emptyList(),
                    trails = emptyList(),
                    particles = emptyList(),
                    labels = emptyList(),
                    runMonstersKilled = runMonstersKilled,
                    runBossesKilled = runBossesKilled,
                    runGoldEarned = runGold,
                    runEnergyEarned = runEnergy,
                    runItemsFound = runItems,
                    animTimeSec = newTime,
                    nowEpochMs = now
                )
            }
            persistNow(progress)
            return
        }

        // Check Timeout or Hero Death -> Return to Hub with Run Summary!
        if (timeLeft <= 0f || heroHp <= 0) {
            _uiState.update {
                it.copy(
                    progress = progress,
                    heroHp = heroHp,
                    dungeonTimeLeftSec = timeLeft,
                    runMonstersKilled = runMonstersKilled,
                    runBossesKilled = runBossesKilled,
                    runGoldEarned = runGold,
                    runEnergyEarned = runEnergy,
                    runItemsFound = runItems
                )
            }
            returnToHubFromDungeon(voluntary = false)
            return
        }

        // Particles & labels
        val keptParticles = (state.particles + particleAdds).mapNotNull { p ->
            val nl = p.life + dt
            if (nl < p.maxLife) p.copy(xNorm = p.xNorm + p.vx * dt, yNorm = p.yNorm + p.vy * dt, vy = p.vy + 0.08f * dt, life = nl)
            else null
        }.takeLast(95)

        val keptLabels = (state.labels + labelAdds).mapNotNull { l ->
            val na = l.ageSec + dt
            if (na < 1.15f) l.copy(yNorm = l.yNorm - 0.07f * dt, ageSec = na) else null
        }.takeLast(14)

        if (saveDirty) {
            pendingSaveAccumulatorSec += dt
            if (pendingSaveAccumulatorSec >= 8f) {
                pendingSaveAccumulatorSec = 0f
                saveDirty = false
                persistNow(progress)
            }
        }

        _uiState.update {
            it.copy(
                progress = progress,
                dungeonRoom = room,
                roomThemeSeed = roomThemeSeed,
                dungeonTimeLeftSec = timeLeft,
                roomCleared = roomCleared,
                roomTransitionFlash = transitionFlash,
                runMonstersKilled = runMonstersKilled,
                runBossesKilled = runBossesKilled,
                runGoldEarned = runGold,
                runEnergyEarned = runEnergy,
                runItemsFound = runItems,
                heroX = heroX,
                heroY = heroY,
                heroVelX = vx,
                heroVelY = vy,
                heroFacingX = facingX,
                heroFacingY = facingY,
                walkCycle = walkCycle,
                isMoving = moving,
                moveTargetX = moveTargetX,
                moveTargetY = moveTargetY,
                heroHp = heroHp,
                heroMaxHp = heroMaxHp,
                dashCooldownSec = dashCd,
                dashActiveSec = dashActive,
                invulnSec = invuln,
                damageFlash = dmgFlash,
                screenShake = shake,
                resonanceCharge = resonance,
                waves = updatedWaves.takeLast(10),
                monsters = keptMonsters,
                drops = keptDrops,
                trails = trails.takeLast(18),
                particles = keptParticles,
                labels = keptLabels,
                comboCount = combo,
                comboTimerSec = comboTimer,
                echoFlash = (it.echoFlash - dt * 2.8f).coerceAtLeast(0f),
                animTimeSec = newTime,
                autoEchoProgress = (autoEchoAccumSec / interval).coerceIn(0f, 1f),
                nowEpochMs = now
            )
        }
    }

    private data class KillRewardResult(
        val progress: PlayerProgress,
        val combo: Int,
        val resonanceGain: Float,
        val timeBonusSec: Float,
        val goldGain: Long,
        val energyGain: Long,
        val drops: List<FloorDrop>,
        val particles: List<Particle>,
        val label: FloatingLabel,
        val leveledUp: Boolean
    )

    private fun handleMonsterDefeated(
        m: DungeonMonster,
        dungeon: DungeonId,
        room: Int,
        currentProgress: PlayerProgress,
        currentCombo: Int,
        now: Long
    ): KillRewardResult {
        val nextCombo = (currentCombo + 1).coerceAtMost(15)
        val comboMult = if (nextCombo >= 8) 1.6 else if (nextCombo >= 4) 1.3 else 1.0
        val mult = GameBalance.rewardMultiplier(currentProgress, now) * dungeon.rewardMultiplier * comboMult
        val kindMult = when (m.kind) {
            MonsterKind.BOSS -> 6.5
            MonsterKind.ELITE -> 2.4
            MonsterKind.NORMAL -> 1.0
        }
        val gGain = (18L * mult * kindMult * (1.0 + room * 0.14)).toLong().coerceAtLeast(8L)
        val eGain = (4L * mult * kindMult).toLong().coerceAtLeast(2L)
        val xpGain = when (m.kind) {
            MonsterKind.BOSS -> 95L + room * 18L
            MonsterKind.ELITE -> 38L + room * 8L
            MonsterKind.NORMAL -> 16L + room * 4L
        }

        val baseUpdated = currentProgress.copy(
            totalMonstersDefeated = currentProgress.totalMonstersDefeated + 1L,
            totalBossesDefeated = currentProgress.totalBossesDefeated + (if (m.kind == MonsterKind.BOSS) 1L else 0L),
            totalDiscoveries = currentProgress.totalDiscoveries + 1L,
            chests = currentProgress.chests + (if (m.kind == MonsterKind.BOSS) 1L else 0L)
        )
        val (xpProg, leveledUp) = GameBalance.applyXp(baseUpdated, xpGain)
        saveDirty = true

        val drops = mutableListOf<FloorDrop>()
        drops.add(FloorDrop(nextEntityId++, DropKind.GOLD, m.xNorm - 0.02f, m.yNorm, amount = gGain))
        drops.add(FloorDrop(nextEntityId++, DropKind.ENERGY, m.xNorm + 0.025f, m.yNorm + 0.01f, amount = eGain))

        val potionChance = if (m.kind == MonsterKind.BOSS) 1f else if (m.kind == MonsterKind.ELITE) 0.45f else 0.18f
        if (Random.nextFloat() < potionChance) {
            drops.add(FloorDrop(nextEntityId++, DropKind.POTION, m.xNorm + 0.01f, m.yNorm - 0.025f))
        }

        val luckBonus = GameBalance.heroLuckBonus(xpProg)
        val itemChance = when (m.kind) {
            MonsterKind.BOSS -> 1f
            MonsterKind.ELITE -> 0.58f
            MonsterKind.NORMAL -> (0.20f + luckBonus * 0.004f).coerceAtMost(0.45f)
        }
        if (Random.nextFloat() < itemChance) {
            val item = GameBalance.generateLootItem(
                dungeon = dungeon,
                room = room,
                isBoss = m.kind == MonsterKind.BOSS,
                isElite = m.kind == MonsterKind.ELITE,
                luckBonus = luckBonus
            )
            drops.add(FloorDrop(nextEntityId++, DropKind.ITEM, m.xNorm, m.yNorm + 0.025f, item = item))
        }

        val labelText = when (m.kind) {
            MonsterKind.BOSS -> "${m.name} Yenildi!"
            MonsterKind.ELITE -> "Elit Yok Edildi!"
            MonsterKind.NORMAL -> "+${gGain} Altın"
        }
        val color = if (m.kind == MonsterKind.BOSS) Color(0xFFFFD54F) else Color(0xFF9CEEFF)
        val timeBonus = when (m.kind) {
            MonsterKind.BOSS -> 10f
            MonsterKind.ELITE -> 4f
            MonsterKind.NORMAL -> 1.5f
        }
        val resGain = when (m.kind) {
            MonsterKind.BOSS -> 0.45f
            MonsterKind.ELITE -> 0.25f
            MonsterKind.NORMAL -> 0.16f
        }
        return KillRewardResult(
            progress = xpProg,
            combo = nextCombo,
            resonanceGain = resGain,
            timeBonusSec = timeBonus,
            goldGain = gGain,
            energyGain = eGain,
            drops = drops,
            particles = spawnSparkles(m.xNorm, m.yNorm, m.color, if (m.kind == MonsterKind.BOSS) 26 else 12),
            label = FloatingLabel(nextEntityId++, m.xNorm, m.yNorm - 0.04f, labelText, color),
            leveledUp = leveledUp
        )
    }

    fun handleArenaTap(xNorm: Float, yNorm: Float) {
        val state = _uiState.value
        if (state.loadState !is CloudLoadState.Ready || state.overlay != ActiveOverlay.NONE) return

        // In Hub Courtyard, tapping directly on any of the 4 colored rune portals opens its Gate Card!
        if (!state.isInDungeon) {
            val tappedPortal = DungeonId.entries.firstOrNull { d ->
                hypot(xNorm - d.portalX, (yNorm - d.portalY) * 1.15f) < 0.095f
            }
            if (tappedPortal != null) {
                openDungeonGate(tappedPortal)
                return
            }
        }

        val minY = if (state.isInDungeon) 0.19f else 0.34f
        val maxY = if (state.isInDungeon) 0.78f else 0.74f
        val clampedX = xNorm.coerceIn(0.10f, 0.90f)
        val clampedY = yNorm.coerceIn(minY, maxY)
        val dx = clampedX - state.heroX
        val dy = clampedY - state.heroY
        val d = hypot(dx, dy).coerceAtLeast(0.01f)
        _uiState.update {
            it.copy(
                moveTargetX = clampedX,
                moveTargetY = clampedY,
                heroFacingX = dx / d,
                heroFacingY = dy / d
            )
        }
        if (state.isInDungeon) {
            spawnEchoInternal(state.heroX, state.heroY, superWave = false, countAsPlayerEcho = true)
        }
    }

    fun triggerDash() {
        val state = _uiState.value
        if (state.loadState !is CloudLoadState.Ready || state.overlay != ActiveOverlay.NONE) return
        if (state.dashCooldownSec > 0f) return
        dashHitMonsterIds.clear()
        soundPlayer.playEchoPulse(superWave = false)
        _uiState.update {
            it.copy(
                dashActiveSec = 0.24f,
                dashCooldownSec = it.dashMaxCooldownSec,
                invulnSec = maxOf(it.invulnSec, 0.36f),
                moveTargetX = null,
                moveTargetY = null,
                particles = (it.particles + spawnSparkles(it.heroX, it.heroY, Color(0xFF7CEAFF), 10)).takeLast(95)
            )
        }
    }

    fun triggerCenterEcho() {
        val state = _uiState.value
        if (state.loadState !is CloudLoadState.Ready) return
        if (state.overlay != ActiveOverlay.NONE) {
            _uiState.update { it.copy(overlay = ActiveOverlay.NONE) }
        }
        val isResonance = state.isInDungeon && state.resonanceCharge >= 0.99f
        if (isResonance) {
            soundPlayer.playChestOpen()
            _uiState.update { it.copy(resonanceCharge = 0f, screenShake = 0.6f) }
            showToast("SÜPER REZONANS! Geniş yankı saldırısı!")
        }
        spawnEchoInternal(
            xNorm = state.heroX,
            yNorm = state.heroY,
            superWave = true,
            countAsPlayerEcho = true,
            isResonance = isResonance
        )
    }

    private fun spawnEchoInternal(
        xNorm: Float,
        yNorm: Float,
        superWave: Boolean,
        countAsPlayerEcho: Boolean,
        isResonance: Boolean = false
    ) {
        val state = _uiState.value
        val baseMaxR = GameBalance.echoMaxRadiusNorm(state.progress.rangeLevel)
        val maxR = when {
            isResonance -> 0.98f
            superWave -> (baseMaxR * 1.32f).coerceAtMost(0.76f)
            else -> baseMaxR
        }
        val baseAtk = GameBalance.heroAttackPower(state.progress)
        val dmg = when {
            isResonance -> (baseAtk * 2.8f).toInt()
            superWave -> (baseAtk * 1.25f).toInt()
            else -> baseAtk
        }
        val newWave = EchoWave(
            id = nextEntityId++,
            xNorm = xNorm,
            yNorm = yNorm,
            radiusNorm = 0.03f,
            maxRadiusNorm = maxR,
            alpha = 1f,
            superWave = superWave || isResonance,
            isResonance = isResonance,
            damage = dmg
        )

        var updatedProgress = state.progress
        if (countAsPlayerEcho) {
            if (!isResonance) soundPlayer.playEchoPulse(superWave)
            val (xpProg, leveledUp) = GameBalance.applyXp(
                updatedProgress.copy(totalEchoes = updatedProgress.totalEchoes + 1L),
                if (state.isInDungeon) 1L else 0L
            )
            updatedProgress = xpProg
            if (leveledUp) {
                soundPlayer.playUpgrade()
                showToast("Seviye Atladın! Kaşif Lv.${updatedProgress.level}")
            }
            saveDirty = true
        }

        _uiState.update {
            it.copy(
                progress = updatedProgress,
                waves = (it.waves + newWave).takeLast(10),
                echoFlash = if (superWave || isResonance) 1f else 0.65f,
                particles = (it.particles + spawnSparkles(xNorm, yNorm, if (isResonance) Color(0xFFFFD54F) else Color(0xFF7CEAFF), if (superWave) 10 else 4)).takeLast(95)
            )
        }
    }

    // ---- RPG Equipment Actions ----
    fun equipItem(item: LootItem) {
        val p = _uiState.value.progress
        val updated = when (item.slot) {
            ItemSlot.WEAPON -> p.copy(equippedWeaponId = if (p.equippedWeaponId == item.id) null else item.id)
            ItemSlot.ARMOR -> p.copy(equippedArmorId = if (p.equippedArmorId == item.id) null else item.id)
            ItemSlot.RELIC -> p.copy(equippedRelicId = if (p.equippedRelicId == item.id) null else item.id)
        }
        val maxHp = GameBalance.heroMaxHp(updated)
        soundPlayer.playUpgrade()
        _uiState.update {
            it.copy(
                progress = updated,
                heroMaxHp = maxHp,
                heroHp = it.heroHp.coerceAtMost(maxHp)
            )
        }
        showToast("${item.name} güncellendi")
        persistNow(updated)
    }

    fun sellItem(item: LootItem) {
        val p = _uiState.value.progress
        val remaining = p.inventoryItems.filterNot { it.id == item.id }
        val updated = p.copy(
            gold = p.gold + item.sellGold,
            inventoryItems = remaining,
            equippedWeaponId = if (p.equippedWeaponId == item.id) null else p.equippedWeaponId,
            equippedArmorId = if (p.equippedArmorId == item.id) null else p.equippedArmorId,
            equippedRelicId = if (p.equippedRelicId == item.id) null else p.equippedRelicId
        )
        soundPlayer.playDiscover(false)
        _uiState.update { it.copy(progress = updated, heroMaxHp = GameBalance.heroMaxHp(updated)) }
        showToast("${item.name} satıldı (+${item.sellGold} altın)")
        persistNow(updated)
    }

    fun purchaseUpgrade(type: UpgradeType) {
        val p = _uiState.value.progress
        val lv = GameBalance.upgradeLevel(p, type)
        val goldCost = GameBalance.upgradeGoldCost(type, lv)
        val energyCost = GameBalance.upgradeEnergyCost(type, lv)
        if (p.gold < goldCost || p.echoEnergy < energyCost || lv >= 500L) {
            showToast("Yetersiz altın veya enerji")
            return
        }
        val upgraded = when (type) {
            UpgradeType.POWER -> p.copy(powerLevel = lv + 1L)
            UpgradeType.RANGE -> p.copy(rangeLevel = lv + 1L)
            UpgradeType.SPEED -> p.copy(speedLevel = lv + 1L)
            UpgradeType.LUCK -> p.copy(luckLevel = lv + 1L)
        }.copy(gold = p.gold - goldCost, echoEnergy = p.echoEnergy - energyCost)
        soundPlayer.playUpgrade()
        val maxHp = GameBalance.heroMaxHp(upgraded)
        _uiState.update { it.copy(progress = upgraded, heroMaxHp = maxHp, heroHp = if (!it.isInDungeon) maxHp else it.heroHp) }
        showToast("${type.title} Lv.${lv + 1} oldu!")
        persistNow(upgraded)
    }

    fun openTreasureChest() {
        val p = _uiState.value.progress
        if (p.chests <= 0L) return
        val mult = GameBalance.rewardMultiplier(p, System.currentTimeMillis())
        val bonusGold = ((180L + Random.nextLong(140L)) * mult).toLong()
        val bonusEnergy = ((32L + Random.nextLong(26L)) * mult).toLong()
        val dungeonRef = DungeonId.entries.filter { p.level >= it.minLevel }.maxByOrNull { it.ordinal } ?: DungeonId.MOSS_CRYPT
        val droppedItem = GameBalance.generateLootItem(dungeonRef, room = (p.level.toInt() / 2).coerceAtLeast(1), isBoss = false, isElite = true, luckBonus = GameBalance.heroLuckBonus(p))
        val (xpProg, _) = GameBalance.applyXp(
            p.copy(
                chests = p.chests - 1L,
                chestsOpened = p.chestsOpened + 1L,
                gold = p.gold + bonusGold,
                echoEnergy = p.echoEnergy + bonusEnergy,
                inventoryItems = (listOf(droppedItem) + p.inventoryItems).take(40)
            ),
            45L
        )
        soundPlayer.playChestOpen()
        _uiState.update { it.copy(progress = xpProg) }
        showToast("Sandıktan ${droppedItem.name} (${droppedItem.rarity.label}) ve +${bonusGold} altın çıktı!")
        persistNow(xpProg)
    }

    fun activateRuneBoost() {
        val p = _uiState.value.progress
        if (p.runeStones <= 0L) return
        val now = System.currentTimeMillis()
        val updated = p.copy(
            runeStones = p.runeStones - 1L,
            boostExpiresEpochMs = maxOf(p.boostExpiresEpochMs, now) + 3L * 60L * 1000L
        )
        soundPlayer.playUpgrade()
        _uiState.update { it.copy(progress = updated, nowEpochMs = now) }
        showToast("2x Yankı Güçlendirmesi aktif! (+3 dk)")
        persistNow(updated)
    }

    fun convertShard(isAmber: Boolean) {
        val p = _uiState.value.progress
        val updated = if (isAmber) {
            if (p.amberShards <= 0L) return
            p.copy(amberShards = p.amberShards - 1L, gold = p.gold + 260L, echoEnergy = p.echoEnergy + 45L)
        } else {
            if (p.blueShards <= 0L) return
            p.copy(blueShards = p.blueShards - 1L, gold = p.gold + 120L, echoEnergy = p.echoEnergy + 22L)
        }
        soundPlayer.playDiscover(isAmber)
        _uiState.update { it.copy(progress = updated) }
        showToast(if (isAmber) "Kehribar dönüştürüldü (+260 altın)" else "Mavi kristal dönüştürüldü (+120 altın)")
        persistNow(updated)
    }

    fun claimAchievement(achievementId: String) {
        val def = GameBalance.achievements.firstOrNull { it.id == achievementId } ?: return
        val p = _uiState.value.progress
        if (def.id in p.claimedAchievements || def.progressSelector(p) < def.target) return
        val updated = p.copy(
            gold = p.gold + def.rewardGold,
            echoEnergy = p.echoEnergy + def.rewardEnergy,
            claimedAchievements = (p.claimedAchievements + def.id).distinct().take(20)
        )
        soundPlayer.playChestOpen()
        _uiState.update { it.copy(progress = updated) }
        showToast("${def.title} ödülü alındı!")
        persistNow(updated)
    }

    fun collectIdleEnergy() {
        val p = _uiState.value.progress
        if (p.pendingIdleEnergy <= 0L) {
            showToast("Biriken enerji henüz yok")
            return
        }
        val gained = p.pendingIdleEnergy
        val goldBonus = gained * 2L
        val (xpProg, _) = GameBalance.applyXp(
            p.copy(
                echoEnergy = p.echoEnergy + gained,
                gold = p.gold + goldBonus,
                pendingIdleEnergy = 0L,
                lastActiveEpochMs = System.currentTimeMillis()
            ),
            (gained / 5L).coerceIn(5L, 120L)
        )
        soundPlayer.playChestOpen()
        _uiState.update {
            it.copy(
                progress = xpProg,
                offlineEnergyEarned = 0L,
                overlay = if (it.overlay == ActiveOverlay.OFFLINE_WELCOME) ActiveOverlay.NONE else it.overlay
            )
        }
        showToast("+${GameBalance.formatCompact(gained)} enerji ve +${GameBalance.formatCompact(goldBonus)} altın toplandı!")
        persistNow(xpProg)
    }

    fun openOverlay(overlay: ActiveOverlay, tab: HubTab = _uiState.value.hubTab) {
        joystickX = 0f
        joystickY = 0f
        _uiState.update { it.copy(overlay = overlay, hubTab = tab) }
    }

    fun selectHubTab(tab: HubTab) {
        _uiState.update { it.copy(hubTab = tab) }
    }

    fun closeOverlay() {
        _uiState.update { it.copy(overlay = ActiveOverlay.NONE, selectedDungeon = null) }
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        soundPlayer.isEnabled = next
        if (!next) soundPlayer.stopAll()
        _uiState.update { it.copy(soundEnabled = next) }
        if (next) soundPlayer.playEchoPulse(false)
    }

    fun persistOnPause() {
        soundPlayer.stopAll()
        val state = _uiState.value
        if (state.loadState is CloudLoadState.Ready) {
            persistNow(state.progress)
        }
    }

    private fun persistNow(progress: PlayerProgress) {
        saveDirty = false
        pendingSaveAccumulatorSec = 0f
        lastSaveJob?.cancel()
        lastSaveJob = viewModelScope.launch {
            try {
                repository.saveProgress(progress)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    private fun showToast(message: String) {
        toastClearJob?.cancel()
        _uiState.update { it.copy(toastMessage = message) }
        toastClearJob = viewModelScope.launch {
            delay(2500L)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }

    private fun showRoomBanner(message: String) {
        roomBannerJob?.cancel()
        _uiState.update { it.copy(roomBannerText = message) }
        roomBannerJob = viewModelScope.launch {
            delay(2400L)
            _uiState.update { it.copy(roomBannerText = null) }
        }
    }

    private fun spawnRoomMonsters(dungeon: DungeonId, room: Int): List<DungeonMonster> {
        val list = mutableListOf<DungeonMonster>()
        val scale = 1f + (room - 1) * 0.24f
        val mainColor = Color(dungeon.colorHex)
        val glowColor = Color(dungeon.glowColorHex)
        val isBossRoom = room % 3 == 0

        if (isBossRoom) {
            val bossHp = (dungeon.baseMonsterHp * 5.8f * scale).toInt()
            list.add(
                DungeonMonster(
                    id = nextEntityId++,
                    name = dungeon.bossName,
                    kind = MonsterKind.BOSS,
                    xNorm = 0.50f,
                    yNorm = 0.30f,
                    hp = bossHp,
                    maxHp = bossHp,
                    damage = (dungeon.baseMonsterDmg * 1.65f * scale).toInt(),
                    speed = 0.085f,
                    radiusNorm = 0.072f,
                    color = mainColor,
                    accentColor = Color(0xFFFF5A6E),
                    attackCooldownSec = 2.6f
                )
            )
            // 2 bodyguards
            repeat(2) { idx ->
                val hp = (dungeon.baseMonsterHp * 0.9f * scale).toInt()
                list.add(
                    DungeonMonster(
                        id = nextEntityId++,
                        name = dungeon.monsterName,
                        kind = MonsterKind.NORMAL,
                        xNorm = if (idx == 0) 0.24f else 0.76f,
                        yNorm = 0.36f,
                        hp = hp,
                        maxHp = hp,
                        damage = (dungeon.baseMonsterDmg * scale).toInt(),
                        speed = 0.11f,
                        radiusNorm = 0.042f,
                        color = mainColor,
                        accentColor = glowColor,
                        phase = idx * 1.9f
                    )
                )
            }
            return list
        }

        val normalCount = (3 + room / 2).coerceAtMost(6)
        repeat(normalCount) { idx ->
            val angle = (idx.toFloat() / normalCount) * Math.PI.toFloat() - Math.PI.toFloat() * 0.1f
            val x = (0.50f + cos(angle) * 0.30f).coerceIn(0.16f, 0.84f)
            val y = (0.34f + sin(angle) * 0.10f).coerceIn(0.24f, 0.48f)
            val hp = (dungeon.baseMonsterHp * scale).toInt()
            list.add(
                DungeonMonster(
                    id = nextEntityId++,
                    name = dungeon.monsterName,
                    kind = MonsterKind.NORMAL,
                    xNorm = x,
                    yNorm = y,
                    hp = hp,
                    maxHp = hp,
                    damage = (dungeon.baseMonsterDmg * scale).toInt(),
                    speed = 0.095f + (dungeon.ordinal * 0.008f),
                    radiusNorm = 0.040f,
                    color = mainColor,
                    accentColor = glowColor,
                    phase = idx * 1.3f
                )
            )
        }
        if (room >= 2) {
            val eHp = (dungeon.baseMonsterHp * 2.2f * scale).toInt()
            list.add(
                DungeonMonster(
                    id = nextEntityId++,
                    name = dungeon.eliteName,
                    kind = MonsterKind.ELITE,
                    xNorm = 0.50f,
                    yNorm = 0.28f,
                    hp = eHp,
                    maxHp = eHp,
                    damage = (dungeon.baseMonsterDmg * 1.3f * scale).toInt(),
                    speed = 0.105f,
                    radiusNorm = 0.052f,
                    color = Color(0xFFFFB74D),
                    accentColor = Color(0xFFFFF1A8),
                    phase = 0.7f
                )
            )
        }
        return list
    }

    private fun spawnSparkles(xNorm: Float, yNorm: Float, color: Color, count: Int): List<Particle> =
        List(count) {
            val a = Random.nextFloat() * (2f * Math.PI.toFloat())
            val sp = 0.05f + Random.nextFloat() * 0.19f
            Particle(
                id = nextEntityId++,
                xNorm = xNorm,
                yNorm = yNorm,
                vx = cos(a) * sp,
                vy = sin(a) * sp - 0.04f,
                color = color,
                life = 0f,
                maxLife = 0.40f + Random.nextFloat() * 0.38f,
                sizeDp = 2.5f + Random.nextFloat() * 3.8f
            )
        }

    override fun onCleared() {
        soundPlayer.release()
        persistOnPause()
        super.onCleared()
    }
}
