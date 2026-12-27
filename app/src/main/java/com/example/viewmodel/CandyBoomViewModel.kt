package com.example.viewmodel

import android.app.Application
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.CandyNarrator
import com.example.audio.CandySoundEngine
import com.example.data.PlayerPreferencesStore
import com.example.firebase.CloudLeaderboardEntry
import com.example.firebase.CloudSyncRepository
import com.example.firebase.CloudUiState
import com.example.game.CandyMatchEngine
import com.example.game.ResolutionStep
import com.example.localization.AppStrings
import com.example.localization.stringsFor
import com.example.model.AppLanguage
import com.example.model.AvatarAccessory
import com.example.model.AvatarAura
import com.example.model.AvatarFrame
import com.example.model.AvatarHat
import com.example.model.AvatarConfig
import com.example.model.BoardTheme
import com.example.model.BoosterType
import com.example.model.BurstParticle
import com.example.model.CandyCell
import com.example.model.CandyColor
import com.example.model.FloatingScorePopup
import com.example.model.GameContent
import com.example.model.GameStatus
import com.example.model.LaserBeam
import com.example.model.LeaderboardEntry
import com.example.model.LevelConfig
import com.example.model.LightningArc
import com.example.model.ObjectiveType
import com.example.model.ParticleShape
import com.example.model.PlayerData
import com.example.model.ScreenRoute
import com.example.model.ShockwaveRing
import com.example.model.ShopItem
import com.example.model.SpinReward
import com.example.model.SwapAnimState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class BoardUiState(
    val level: LevelConfig = GameContent.levels.first(),
    val grid: Array<Array<CandyCell?>> = emptyArray(),
    val boardRevision: Int = 0,
    val score: Int = 0,
    val movesLeft: Int = 18,
    val comboCount: Int = 0,
    val collectedColors: Map<CandyColor, Int> = emptyMap(),
    val jellyRemaining: Int = 0,
    val chocolateRemaining: Int = 0,
    val iceRemaining: Int = 0,
    val locksRemaining: Int = 0,
    val bossHpRemaining: Int = 0,
    val bossHitFlash: Boolean = false,
    val activeTutorialKey: String? = null,
    val timeRemainingSec: Int = 60,
    val selectedCell: Pair<Int, Int>? = null,
    val hintPair: Pair<Pair<Int, Int>, Pair<Int, Int>>? = null,
    val activeBooster: BoosterType? = null,
    val swapAnim: SwapAnimState? = null,
    val clearingCells: Set<Pair<Int, Int>> = emptySet(),
    val clearProgress: Float = 0f,
    val fallingOffset: Float = 0f, // legacy fallback
    val fallDistances: Map<Long, Float> = emptyMap(), // cell.id -> distance in rows above target
    val fallProgress: Float = 1f, // 0f start -> 1f settled
    val landSquash: Float = 0f, // 0f normal -> >0f brief impact squash-and-stretch
    val spawnPopIds: Set<Long> = emptySet(),
    val spawnPopProgress: Float = 1f,
    val boardFlashAlpha: Float = 0f,
    val bossHitKey: Int = 0,
    val particles: List<BurstParticle> = emptyList(),
    val lasers: List<LaserBeam> = emptyList(),
    val lightningArcs: List<LightningArc> = emptyList(),
    val shockwaves: List<ShockwaveRing> = emptyList(),
    val popups: List<FloatingScorePopup> = emptyList(),
    val comboBannerText: String? = null,
    val comboBannerKey: Int = 0,
    val shakeIntensity: Float = 0f,
    val isBusy: Boolean = false,
    val isShuffling: Boolean = false,
    val status: GameStatus = GameStatus.PLAYING,
    val earnedStars: Int = 0,
    val earnedCoins: Int = 0,
    val usedExtraMovesOffer: Boolean = false,
)

data class AuthSummary(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
)

enum class SyncBadgeState {
    OFFLINE,
    SYNCING,
    SYNCED,
    ERROR,
}

class CandyBoomViewModel @JvmOverloads constructor(
    application: Application,
) : AndroidViewModel(application) {

    private val store = PlayerPreferencesStore(application)
    private val cloudRepo = CloudSyncRepository(application)
    private val engine = CandyMatchEngine(GameContent.BOARD_SIZE)
    val soundEngine = CandySoundEngine()
    private val narrator = CandyNarrator(application)

    private val _playerData = MutableStateFlow(PlayerData())
    val playerData: StateFlow<PlayerData> = _playerData.asStateFlow()

    private val _currentScreen = MutableStateFlow(ScreenRoute.MENU)
    val currentScreen: StateFlow<ScreenRoute> = _currentScreen.asStateFlow()

    private val _boardState = MutableStateFlow(BoardUiState())
    val boardState: StateFlow<BoardUiState> = _boardState.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _authUser = MutableStateFlow<AuthSummary?>(null)
    val authUser: StateFlow<AuthSummary?> = _authUser.asStateFlow()

    private val _syncState = MutableStateFlow(SyncBadgeState.OFFLINE)
    val syncState: StateFlow<SyncBadgeState> = _syncState.asStateFlow()

    private val _globalLeaderboard = MutableStateFlow<CloudUiState<List<CloudLeaderboardEntry>>>(CloudUiState.Idle)
    val globalLeaderboard: StateFlow<CloudUiState<List<CloudLeaderboardEntry>>> = _globalLeaderboard.asStateFlow()

    private val _timeAttackLeaderboard = MutableStateFlow<CloudUiState<List<CloudLeaderboardEntry>>>(CloudUiState.Idle)
    val timeAttackLeaderboard: StateFlow<CloudUiState<List<CloudLeaderboardEntry>>> = _timeAttackLeaderboard.asStateFlow()

    private val _weeklyLeaderboard = MutableStateFlow<CloudUiState<List<CloudLeaderboardEntry>>>(CloudUiState.Idle)
    val weeklyLeaderboard: StateFlow<CloudUiState<List<CloudLeaderboardEntry>>> = _weeklyLeaderboard.asStateFlow()

    private var fxJob: Job? = null
    private var hintJob: Job? = null
    private var timerJob: Job? = null
    private var leaderboardJob: Job? = null
    private var timeAttackLeaderboardJob: Job? = null
    private var weeklyLeaderboardJob: Job? = null
    private var syncJob: Job? = null
    private var localLoaded = false
    private var lastSyncedUid: String? = null
    private var popupSeq = 1L

    val strings: AppStrings get() = stringsFor(_playerData.value.language)

    init {
        viewModelScope.launch {
            val saved = store.playerData.first()
            _playerData.value = saved
            soundEngine.sfxEnabled = saved.sfxEnabled
            narrator.enabled = saved.sfxEnabled
            soundEngine.updateMusicEnabled(saved.musicEnabled)
            localLoaded = true
            Firebase.auth.currentUser?.let { user ->
                onAuthStateChanged(user)
            }
        }
    }

    fun onAuthStateChanged(user: FirebaseUser?) {
        if (user == null || user.uid.isBlank()) {
            prepareForSignOut()
            return
        }
        val uidChanged = lastSyncedUid != user.uid
        _authUser.value = AuthSummary(
            uid = user.uid,
            displayName = user.displayName.orEmpty().ifBlank { user.email?.substringBefore("@").orEmpty() }.ifBlank { "Pemain" },
            email = user.email.orEmpty(),
        )
        if (localLoaded && uidChanged) {
            lastSyncedUid = user.uid
            startLeaderboardListener()
            syncWithCloud(mergeFirst = true, showToast = false)
        }
    }

    fun prepareForSignOut() {
        leaderboardJob?.cancel()
        leaderboardJob = null
        timeAttackLeaderboardJob?.cancel()
        timeAttackLeaderboardJob = null
        weeklyLeaderboardJob?.cancel()
        weeklyLeaderboardJob = null
        syncJob?.cancel()
        syncJob = null
        lastSyncedUid = null
        _authUser.value = null
        _syncState.value = SyncBadgeState.OFFLINE
        _globalLeaderboard.value = CloudUiState.Idle
        _timeAttackLeaderboard.value = CloudUiState.Idle
        _weeklyLeaderboard.value = CloudUiState.Idle
    }

    fun retryGlobalLeaderboard() {
        if (Firebase.auth.currentUser?.uid.isNullOrBlank()) return
        startLeaderboardListener()
    }

    private fun startLeaderboardListener() {
        val uid = Firebase.auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            _globalLeaderboard.value = CloudUiState.Idle
            _timeAttackLeaderboard.value = CloudUiState.Idle
            _weeklyLeaderboard.value = CloudUiState.Idle
            return
        }
        leaderboardJob?.cancel()
        _globalLeaderboard.value = CloudUiState.Loading
        leaderboardJob = viewModelScope.launch {
            cloudRepo.observeGlobalLeaderboard()
                .map<List<CloudLeaderboardEntry>, CloudUiState<List<CloudLeaderboardEntry>>> {
                    CloudUiState.Success(it)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    emit(CloudUiState.Error(rootError.message ?: strings.globalError))
                }
                .collect { state ->
                    _globalLeaderboard.value = state
                }
        }
        timeAttackLeaderboardJob?.cancel()
        _timeAttackLeaderboard.value = CloudUiState.Loading
        timeAttackLeaderboardJob = viewModelScope.launch {
            cloudRepo.observeTimeAttackLeaderboard()
                .map<List<CloudLeaderboardEntry>, CloudUiState<List<CloudLeaderboardEntry>>> {
                    CloudUiState.Success(it)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    emit(CloudUiState.Error(rootError.message ?: strings.globalError))
                }
                .collect { state ->
                    _timeAttackLeaderboard.value = state
                }
        }
        weeklyLeaderboardJob?.cancel()
        _weeklyLeaderboard.value = CloudUiState.Loading
        weeklyLeaderboardJob = viewModelScope.launch {
            cloudRepo.observeWeeklyLeaderboard()
                .map<List<CloudLeaderboardEntry>, CloudUiState<List<CloudLeaderboardEntry>>> {
                    CloudUiState.Success(it)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    emit(CloudUiState.Error(rootError.message ?: strings.globalError))
                }
                .collect { state ->
                    _weeklyLeaderboard.value = state
                }
        }
    }

    fun syncNow() {
        if (Firebase.auth.currentUser?.uid.isNullOrBlank()) return
        syncWithCloud(mergeFirst = true, showToast = true)
    }

    private fun scheduleCloudUpload() {
        if (Firebase.auth.currentUser?.uid.isNullOrBlank()) return
        if (!localLoaded) return
        syncJob?.cancel()
        syncJob = viewModelScope.launch {
            delay(400)
            uploadCurrentState(showToast = false)
        }
    }

    private fun syncWithCloud(mergeFirst: Boolean, showToast: Boolean) {
        if (Firebase.auth.currentUser?.uid.isNullOrBlank()) return
        syncJob?.cancel()
        syncJob = viewModelScope.launch {
            _syncState.value = SyncBadgeState.SYNCING
            val authName = _authUser.value?.displayName
            if (mergeFirst) {
                val fetchResult = cloudRepo.fetchCloudProgress()
                if (fetchResult.isFailure) {
                    // Never upload local progress when the cloud read failed: doing so could
                    // overwrite a newer cloud save with stale offline data.
                    _syncState.value = SyncBadgeState.ERROR
                    if (showToast) _toastMessage.tryEmit(strings.syncFailed)
                    return@launch
                }
                if (fetchResult.isSuccess) {
                    val cloud = fetchResult.getOrNull()
                    val current = _playerData.value
                    var merged = current
                    if (cloud != null) {
                        val mergedHighest = maxOf(current.highestUnlockedLevel, cloud.highestUnlockedLevel.toInt().coerceIn(1, GameContent.TOTAL_LEVELS))
                        val mergedCoins = maxOf(current.coins, cloud.coins.toInt().coerceAtLeast(0))
                        val mergedTotalCoins = maxOf(current.totalCoinsEarned, cloud.totalCoinsEarned.toInt().coerceAtLeast(0))
                        val mergedPops = maxOf(current.totalPops, cloud.totalPops.toInt().coerceAtLeast(0))
                        val mergedCombo = maxOf(current.maxCombo, cloud.maxCombo.toInt().coerceAtLeast(0))
                        val mergedBestStreak = maxOf(current.bestWinStreak, cloud.bestWinStreak.toInt().coerceAtLeast(0))
                        val mergedDisplayName = when {
                            current.avatarCustomized -> current.avatar.displayName
                            cloud.displayName.isNotBlank() && cloud.displayName != "Pemain" -> cloud.displayName
                            !authName.isNullOrBlank() -> authName
                            else -> current.avatar.displayName
                        }.trim().ifBlank { "Pemain" }.take(18)
                        val mergedAvatar = if (current.avatarCustomized) {
                            current.avatar.copy(displayName = mergedDisplayName)
                        } else {
                            AvatarConfig(
                                displayName = mergedDisplayName,
                                hat = enumValues<AvatarHat>().firstOrNull { it.name == cloud.avatarHat } ?: current.avatar.hat,
                                accessory = enumValues<AvatarAccessory>().firstOrNull { it.name == cloud.avatarAccessory } ?: current.avatar.accessory,
                                frame = enumValues<AvatarFrame>().firstOrNull { it.name == cloud.avatarFrame } ?: current.avatar.frame,
                                aura = enumValues<AvatarAura>().firstOrNull { it.name == cloud.avatarAura } ?: current.avatar.aura,
                            )
                        }
                        merged = current.copy(
                            coins = mergedCoins,
                            totalCoinsEarned = mergedTotalCoins,
                            highestUnlockedLevel = mergedHighest,
                            totalPops = mergedPops,
                            maxCombo = mergedCombo,
                            bestWinStreak = mergedBestStreak,
                            hammers = maxOf(current.hammers, cloud.hammers.toInt().coerceAtLeast(0)),
                            bombs = maxOf(current.bombs, cloud.bombs.toInt().coerceAtLeast(0)),
                            extraMovesBoosters = maxOf(current.extraMovesBoosters, cloud.extraMovesBoosters.toInt().coerceAtLeast(0)),
                            shuffles = maxOf(current.shuffles, cloud.shuffles.toInt().coerceAtLeast(0)),
                            avatar = mergedAvatar,
                        )
                    } else if (!current.avatarCustomized && !authName.isNullOrBlank()) {
                        merged = current.copy(avatar = current.avatar.copy(displayName = authName.trim().take(18)))
                    }
                    if (merged != current) {
                        _playerData.value = merged
                        store.save(merged)
                    }
                }
            }
            uploadCurrentState(showToast = showToast)
        }
    }

    private suspend fun uploadCurrentState(showToast: Boolean) {
        _syncState.value = SyncBadgeState.SYNCING
        val result = cloudRepo.uploadProgressAndLeaderboard(
            data = _playerData.value,
            fallbackDisplayName = _authUser.value?.displayName,
        )
        if (result.isSuccess) {
            _syncState.value = SyncBadgeState.SYNCED
            if (showToast) _toastMessage.tryEmit(strings.cloudSynced)
        } else {
            _syncState.value = SyncBadgeState.ERROR
            if (showToast) _toastMessage.tryEmit(strings.syncFailed)
        }
    }

    fun onAppResume() {
        soundEngine.onResume()
    }

    fun onAppPause() {
        soundEngine.onPause()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        leaderboardJob?.cancel()
        timeAttackLeaderboardJob?.cancel()
        weeklyLeaderboardJob?.cancel()
        syncJob?.cancel()
        narrator.release()
        soundEngine.release()
    }

    private fun persist(updated: PlayerData, syncToCloud: Boolean = false) {
        _playerData.value = updated
        viewModelScope.launch { store.save(updated) }
        if (syncToCloud) {
            scheduleCloudUpload()
        }
    }

    private fun vibrate(ms: Long = 22L) {
        if (!_playerData.value.hapticsEnabled) return
        try {
            val app = getApplication<Application>()
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                app.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                app.getSystemService(Vibrator::class.java)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(ms)
            }
        } catch (_: Exception) {
        }
    }

    fun navigateTo(route: ScreenRoute) {
        soundEngine.playButtonPop()
        _currentScreen.value = route
        if (route != ScreenRoute.GAME) {
            hintJob?.cancel()
            timerJob?.cancel()
        }
    }

    fun startLevel(levelNumber: Int) {
        soundEngine.playButtonPop()
        timerJob?.cancel()
        val level = GameContent.levelByNumber(levelNumber)
        val grid = engine.generateBoard(level)
        val jellyCount = countJelly(grid)
        val chocoCount = countChocolate(grid)
        val iceCount = countIce(grid)
        val lockCount = countLocks(grid)
        val seen = _playerData.value.seenTutorials
        val tutKey = when {
            level.isBoss && "boss" !in seen -> "boss"
            level.bombCells.isNotEmpty() && "bomb" !in seen -> "bomb"
            lockCount > 0 && "lock" !in seen -> "lock"
            iceCount > 0 && "ice" !in seen -> "ice"
            level.number == 1 && "intro" !in seen -> "intro"
            else -> null
        }
        val initialHint = if (tutKey == "intro") engine.findHintMove(grid) else null
        _boardState.value = BoardUiState(
            level = level,
            grid = grid,
            boardRevision = 1,
            score = 0,
            movesLeft = level.moves,
            comboCount = 0,
            collectedColors = emptyMap(),
            jellyRemaining = jellyCount,
            chocolateRemaining = chocoCount,
            iceRemaining = iceCount,
            locksRemaining = lockCount,
            bossHpRemaining = level.bossMaxHp,
            bossHitFlash = false,
            activeTutorialKey = tutKey,
            hintPair = initialHint,
            timeRemainingSec = level.timeAttackSeconds,
            status = GameStatus.PLAYING,
        )
        _currentScreen.value = ScreenRoute.GAME
        if (initialHint == null) {
            restartHintTimer()
        }
        if (level.isTimeAttack) {
            startTimeAttackTimer()
        }
    }

    fun dismissTutorial(key: String) {
        val cur = _playerData.value
        persist(cur.copy(seenTutorials = cur.seenTutorials + key))
        _boardState.update { if (it.activeTutorialKey == key) it.copy(activeTutorialKey = null) else it }
    }

    private fun startTimeAttackTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val st = _boardState.value
                if (_currentScreen.value != ScreenRoute.GAME || !st.level.isTimeAttack) break
                if (st.status != GameStatus.PLAYING) continue
                val nextSec = (st.timeRemainingSec - 1).coerceAtLeast(0)
                _boardState.update { it.copy(timeRemainingSec = nextSec) }
                if (nextSec in 1..10) {
                    soundEngine.playTick()
                }
                if (nextSec <= 0) {
                    finishLevel(isVictory = true)
                    break
                }
            }
        }
    }

    fun restartCurrentLevel() {
        startLevel(_boardState.value.level.number)
    }

    fun nextLevel() {
        val lvl = _boardState.value.level
        if (lvl.isTimeAttack || lvl.isEndless) {
            startLevel(lvl.number)
            return
        }
        val current = lvl.number
        val next = if (current >= GameContent.TOTAL_LEVELS) 1 else current + 1
        startLevel(next)
    }

    fun togglePause() {
        soundEngine.playButtonPop()
        _boardState.update { state ->
            when (state.status) {
                GameStatus.PLAYING -> state.copy(status = GameStatus.PAUSED)
                GameStatus.PAUSED -> state.copy(status = GameStatus.PLAYING)
                else -> state
            }
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        soundEngine.playButtonPop()
        persist(_playerData.value.copy(darkMode = enabled))
    }

    fun setLanguage(language: AppLanguage) {
        soundEngine.playButtonPop()
        persist(_playerData.value.copy(language = language))
    }

    fun toggleMusic(enabled: Boolean) {
        soundEngine.updateMusicEnabled(enabled)
        persist(_playerData.value.copy(musicEnabled = enabled))
    }

    fun toggleSfx(enabled: Boolean) {
        soundEngine.sfxEnabled = enabled
        narrator.enabled = enabled
        if (enabled) soundEngine.playButtonPop()
        persist(_playerData.value.copy(sfxEnabled = enabled))
    }

    fun toggleHaptics(enabled: Boolean) {
        persist(_playerData.value.copy(hapticsEnabled = enabled))
        if (enabled) vibrate(30L)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        persist(_playerData.value.copy(notificationsEnabled = enabled))
    }

    fun isDailyBonusAvailable(): Boolean {
        val today = System.currentTimeMillis() / 86_400_000L
        return _playerData.value.lastDailyBonusDay < today
    }

    fun claimDailyBonus() {
        val today = System.currentTimeMillis() / 86_400_000L
        val current = _playerData.value
        if (current.lastDailyBonusDay >= today) return
        soundEngine.playCoinChime()
        vibrate(35L)
        val bonus = 120
        persist(
            current.copy(
                coins = current.coins + bonus,
                totalCoinsEarned = current.totalCoinsEarned + bonus,
                dailyBonusClaims = current.dailyBonusClaims + 1,
                lastDailyBonusDay = today,
                hammers = current.hammers + 1,
            ),
            syncToCloud = true,
        )
        _toastMessage.tryEmit("+120 ${strings.coins} + 1 ${strings.hammerName}!")
    }

    fun isLoginCalendarClaimAvailable(): Boolean {
        val today = System.currentTimeMillis() / 86_400_000L
        return _playerData.value.lastLoginClaimDay < today
    }

    fun nextLoginCalendarDay(): Int {
        val today = System.currentTimeMillis() / 86_400_000L
        val cur = _playerData.value
        return when {
            cur.lastLoginClaimDay == today -> cur.loginStreakDay.coerceIn(1, 7)
            cur.lastLoginClaimDay == today - 1L && cur.loginStreakDay in 1..7 -> (cur.loginStreakDay % 7) + 1
            else -> 1
        }
    }

    fun claimLoginCalendarDay() {
        val today = System.currentTimeMillis() / 86_400_000L
        val current = _playerData.value
        if (current.lastLoginClaimDay >= today) return
        val day = nextLoginCalendarDay().coerceIn(1, GameContent.loginCalendar.size)
        val reward = GameContent.loginCalendar[day - 1]
        soundEngine.playVictory()
        vibrate(45L)
        persist(
            current.copy(
                coins = current.coins + reward.coins,
                totalCoinsEarned = current.totalCoinsEarned + reward.coins,
                hammers = current.hammers + reward.hammers,
                bombs = current.bombs + reward.bombs,
                extraMovesBoosters = current.extraMovesBoosters + reward.extraMoves,
                shuffles = current.shuffles + reward.shuffles,
                loginStreakDay = day,
                lastLoginClaimDay = today,
            ),
            syncToCloud = true,
        )
        _toastMessage.tryEmit("${strings.dayLabel} $day: +${reward.coins} ${strings.coins}!")
    }

    fun claimStarChest() {
        val current = _playerData.value
        if (!current.isStarChestReady) return
        soundEngine.playRainbowBoom()
        vibrate(55L)
        val chestCoins = 200
        persist(
            current.copy(
                coins = current.coins + chestCoins,
                totalCoinsEarned = current.totalCoinsEarned + chestCoins,
                hammers = current.hammers + 1,
                bombs = current.bombs + 1,
                starChestsClaimed = current.starChestsClaimed + 1,
            ),
            syncToCloud = true,
        )
        _toastMessage.tryEmit("${strings.starChestTitle}: +$chestCoins ${strings.coins} +1 ${strings.hammerName} +1 ${strings.bombName}!")
    }

    fun buyShopItem(item: ShopItem) {
        val current = _playerData.value
        if (current.coins < item.costCoins) {
            soundEngine.playInvalidSwap()
            _toastMessage.tryEmit(strings.notEnoughCoins)
            return
        }
        soundEngine.playCoinChime()
        vibrate(30L)
        persist(
            current.copy(
                coins = current.coins - item.costCoins,
                hammers = current.hammers + item.grantsHammer,
                bombs = current.bombs + item.grantsBomb,
                extraMovesBoosters = current.extraMovesBoosters + item.grantsExtraMoves,
                shuffles = current.shuffles + item.grantsShuffle,
            ),
            syncToCloud = true,
        )
        _toastMessage.tryEmit(strings.purchased)
    }

    fun selectOrBuyTheme(theme: BoardTheme) {
        val current = _playerData.value
        val unlocked = theme.name in current.unlockedThemes || theme.costCoins == 0
        if (unlocked) {
            soundEngine.playButtonPop()
            persist(current.copy(selectedTheme = theme))
            return
        }
        if (current.coins < theme.costCoins) {
            soundEngine.playInvalidSwap()
            _toastMessage.tryEmit(strings.notEnoughCoins)
            return
        }
        soundEngine.playRainbowBoom()
        vibrate(45L)
        persist(
            current.copy(
                coins = current.coins - theme.costCoins,
                selectedTheme = theme,
                unlockedThemes = current.unlockedThemes + theme.name,
            ),
            syncToCloud = true,
        )
        _toastMessage.tryEmit(strings.themeUnlocked)
    }

    fun saveAvatar(config: AvatarConfig) {
        soundEngine.playVictory()
        vibrate(25L)
        persist(
            _playerData.value.copy(
                avatar = config.copy(displayName = config.displayName.trim().ifBlank { "Pemain" }.take(18)),
                avatarCustomized = true,
            ),
            syncToCloud = true,
        )
        _toastMessage.tryEmit(strings.avatarSaved)
    }

    fun claimAchievement(id: String) {
        val def = GameContent.achievements.firstOrNull { it.id == id } ?: return
        val current = _playerData.value
        if (id in current.claimedAchievements) return
        if (GameContent.achievementProgress(def, current) < def.target) return
        soundEngine.playCoinChime()
        vibrate(40L)
        persist(
            current.copy(
                coins = current.coins + def.rewardCoins,
                totalCoinsEarned = current.totalCoinsEarned + def.rewardCoins,
                claimedAchievements = current.claimedAchievements + id,
            ),
            syncToCloud = true,
        )
        _toastMessage.tryEmit("+${def.rewardCoins} ${strings.coins}!")
    }

    fun claimEventTier(id: String) {
        val tier = GameContent.eventTiers.firstOrNull { it.id == id } ?: return
        val current = _playerData.value
        if (id in current.claimedEventTiers) return
        if (current.totalStars < tier.starsNeeded) return
        soundEngine.playVictory()
        vibrate(45L)
        persist(
            current.copy(
                coins = current.coins + tier.rewardCoins,
                totalCoinsEarned = current.totalCoinsEarned + tier.rewardCoins,
                hammers = current.hammers + tier.rewardHammer,
                bombs = current.bombs + tier.rewardBomb,
                claimedEventTiers = current.claimedEventTiers + id,
            ),
            syncToCloud = true,
        )
        _toastMessage.tryEmit("+${tier.rewardCoins} ${strings.coins}!")
    }

    fun isFreeSpinAvailable(): Boolean {
        val today = System.currentTimeMillis() / 86_400_000L
        return _playerData.value.lastSpinDay < today
    }

    fun payExtraSpinIfNeeded(): Boolean {
        if (isFreeSpinAvailable()) return true
        val current = _playerData.value
        if (current.coins < 80) {
            soundEngine.playInvalidSwap()
            _toastMessage.tryEmit(strings.notEnoughCoins)
            return false
        }
        persist(current.copy(coins = current.coins - 80), syncToCloud = true)
        return true
    }

    fun grantSpinReward(reward: SpinReward, usedFreeSpin: Boolean) {
        val today = System.currentTimeMillis() / 86_400_000L
        val current = _playerData.value
        soundEngine.playVictory()
        vibrate(45L)
        persist(
            current.copy(
                coins = current.coins + reward.coins,
                totalCoinsEarned = current.totalCoinsEarned + reward.coins,
                hammers = current.hammers + reward.hammers,
                bombs = current.bombs + reward.bombs,
                extraMovesBoosters = current.extraMovesBoosters + reward.extraMoves,
                shuffles = current.shuffles + reward.shuffles,
                lastSpinDay = if (usedFreeSpin) today else current.lastSpinDay,
            ),
            syncToCloud = true,
        )
        val label = if (current.language == AppLanguage.INDONESIAN) reward.labelId else reward.labelEn
        _toastMessage.tryEmit("${strings.wonReward} $label!")
    }

    fun claimDailyQuest(id: String) {
        val def = GameContent.dailyQuests.firstOrNull { it.id == id } ?: return
        val current = _playerData.value
        if (id in current.claimedDailyQuests) return
        if (GameContent.dailyQuestProgress(def, current) < def.target) return
        soundEngine.playCoinChime()
        vibrate(35L)
        persist(
            current.copy(
                coins = current.coins + def.rewardCoins,
                totalCoinsEarned = current.totalCoinsEarned + def.rewardCoins,
                hammers = current.hammers + def.rewardHammer,
                claimedDailyQuests = current.claimedDailyQuests + id,
            ),
            syncToCloud = true,
        )
        _toastMessage.tryEmit("+${def.rewardCoins} ${strings.coins}!")
    }

    fun selectBooster(type: BoosterType) {
        val state = _boardState.value
        if (state.isBusy || state.status != GameStatus.PLAYING) return
        val player = _playerData.value
        soundEngine.playButtonPop()

        when (type) {
            BoosterType.SHUFFLE -> {
                if (player.shuffles <= 0) {
                    _toastMessage.tryEmit("${strings.shuffleName}: 0")
                    return
                }
                persist(player.copy(shuffles = player.shuffles - 1, boostersUsed = player.boostersUsed + 1))
                performShuffle()
            }
            BoosterType.EXTRA_MOVES -> {
                if (player.extraMovesBoosters <= 0) {
                    _toastMessage.tryEmit("${strings.extraMovesName}: 0")
                    return
                }
                persist(
                    player.copy(
                        extraMovesBoosters = player.extraMovesBoosters - 1,
                        boostersUsed = player.boostersUsed + 1,
                    )
                )
                soundEngine.playCoinChime()
                _boardState.update { it.copy(movesLeft = it.movesLeft + 5) }
                _toastMessage.tryEmit(strings.addFiveMoves)
            }
            BoosterType.HAMMER -> {
                if (player.hammers <= 0) {
                    _toastMessage.tryEmit("${strings.hammerName}: 0")
                    return
                }
                _boardState.update {
                    it.copy(
                        activeBooster = if (it.activeBooster == BoosterType.HAMMER) null else BoosterType.HAMMER,
                        selectedCell = null,
                    )
                }
            }
            BoosterType.BOMB -> {
                if (player.bombs <= 0) {
                    _toastMessage.tryEmit("${strings.bombName}: 0")
                    return
                }
                _boardState.update {
                    it.copy(
                        activeBooster = if (it.activeBooster == BoosterType.BOMB) null else BoosterType.BOMB,
                        selectedCell = null,
                    )
                }
            }
        }
    }

    fun useExtraMovesOnPrompt() {
        val player = _playerData.value
        if (player.extraMovesBoosters > 0) {
            persist(
                player.copy(
                    extraMovesBoosters = player.extraMovesBoosters - 1,
                    boostersUsed = player.boostersUsed + 1,
                )
            )
            soundEngine.playCoinChime()
            _boardState.update {
                it.copy(movesLeft = it.movesLeft + 5, status = GameStatus.PLAYING, usedExtraMovesOffer = true)
            }
            restartHintTimer()
        } else if (player.coins >= 100) {
            persist(player.copy(coins = player.coins - 100))
            soundEngine.playCoinChime()
            _boardState.update {
                it.copy(movesLeft = it.movesLeft + 5, status = GameStatus.PLAYING, usedExtraMovesOffer = true)
            }
            restartHintTimer()
        } else {
            _toastMessage.tryEmit(strings.notEnoughCoins)
        }
    }

    fun declineExtraMoves() {
        finishLevel(isVictory = false)
    }

    fun onCellTapped(row: Int, col: Int) {
        val state = _boardState.value
        if (state.isBusy || state.status != GameStatus.PLAYING) return
        if (row !in 0 until GameContent.BOARD_SIZE || col !in 0 until GameContent.BOARD_SIZE) return

        // Handle active targeted booster
        val activeBooster = state.activeBooster
        if (activeBooster == BoosterType.HAMMER || activeBooster == BoosterType.BOMB) {
            val player = _playerData.value
            val radius = if (activeBooster == BoosterType.BOMB) 1 else 0
            val updatedPlayer = if (activeBooster == BoosterType.BOMB) {
                player.copy(bombs = (player.bombs - 1).coerceAtLeast(0), boostersUsed = player.boostersUsed + 1)
            } else {
                player.copy(hammers = (player.hammers - 1).coerceAtLeast(0), boostersUsed = player.boostersUsed + 1)
            }
            persist(updatedPlayer)
            _boardState.update { it.copy(activeBooster = null, hintPair = null) }
            runBoosterBlast(row, col, radius)
            return
        }

        val tappedCell = state.grid[row][col] ?: return
        if (tappedCell.hasChocolate || tappedCell.iceLayers > 0 || tappedCell.isLocked) return

        val prev = state.selectedCell
        if (prev == null) {
            soundEngine.playButtonPop()
            _boardState.update { it.copy(selectedCell = row to col) }
        } else if (prev == row to col) {
            _boardState.update { it.copy(selectedCell = null) }
        } else if (engine.areAdjacent(prev, row to col)) {
            attemptSwap(prev.first, prev.second, row, col)
        } else {
            soundEngine.playButtonPop()
            _boardState.update { it.copy(selectedCell = row to col) }
        }
    }

    fun onCellDragged(fromRow: Int, fromCol: Int, toRow: Int, toCol: Int) {
        val state = _boardState.value
        if (state.isBusy || state.status != GameStatus.PLAYING || state.activeBooster != null) return
        if (toRow !in 0 until GameContent.BOARD_SIZE || toCol !in 0 until GameContent.BOARD_SIZE) return
        if (!engine.areAdjacent(fromRow to fromCol, toRow to toCol)) return
        attemptSwap(fromRow, fromCol, toRow, toCol)
    }

    private fun attemptSwap(r1: Int, c1: Int, r2: Int, c2: Int) {
        val state = _boardState.value
        val a = state.grid[r1][c1] ?: return
        val b = state.grid[r2][c2] ?: return
        if (a.hasChocolate || b.hasChocolate || a.iceLayers > 0 || b.iceLayers > 0 || a.isLocked || b.isLocked) return

        hintJob?.cancel()
        _boardState.update { it.copy(isBusy = true, selectedCell = null, hintPair = null) }
        soundEngine.playSwap()

        viewModelScope.launch {
            animateSwap(r1, c1, r2, c2, reversing = false)
            val isCombo = engine.isSpecialComboSwap(state.grid, r1, c1, r2, c2)
            val swapped = engine.swapCopy(state.grid, r1, c1, r2, c2)

            if (isCombo) {
                val step = engine.resolveSpecialCombo(state.grid, r1, c1, r2, c2, combo = 1)
                _boardState.update { it.copy(movesLeft = (it.movesLeft - 1).coerceAtLeast(0), swapAnim = null) }
                executeResolutionChain(initialStep = step, startGrid = swapped, preferredCells = setOf(r1 to c1, r2 to c2))
                return@launch
            }

            val firstStep = engine.resolveMatches(swapped, combo = 1, preferredSpawnCells = setOf(r1 to c1, r2 to c2))
            if (firstStep == null) {
                soundEngine.playInvalidSwap()
                vibrate(18L)
                animateSwap(r1, c1, r2, c2, reversing = true)
                _boardState.update { it.copy(swapAnim = null, isBusy = false) }
                restartHintTimer()
            } else {
                _boardState.update {
                    it.copy(
                        grid = swapped,
                        boardRevision = it.boardRevision + 1,
                        movesLeft = (it.movesLeft - 1).coerceAtLeast(0),
                        swapAnim = null,
                    )
                }
                executeResolutionChain(initialStep = firstStep, startGrid = swapped, preferredCells = emptySet())
            }
        }
    }

    private fun runBoosterBlast(row: Int, col: Int, radius: Int) {
        hintJob?.cancel()
        _boardState.update { it.copy(isBusy = true, selectedCell = null) }
        viewModelScope.launch {
            val step = engine.applyBoosterBlast(_boardState.value.grid, row, col, radius)
            executeResolutionChain(step, _boardState.value.grid, emptySet())
        }
    }

    private suspend fun executeResolutionChain(
        initialStep: ResolutionStep,
        startGrid: Array<Array<CandyCell?>>,
        preferredCells: Set<Pair<Int, Int>>,
    ) {
        var step: ResolutionStep? = initialStep
        var combo = 1
        var totalPopsInTurn = 0
        var specialsInTurn = 0

        while (step != null) {
            val s = step
            totalPopsInTurn += s.clearedCells.size
            specialsInTurn += s.specialsCreated.size

            // Audio + haptic + combo banner + narrator
            if (s.iceCleared > 0) {
                soundEngine.playIceCrack()
            }
            when {
                s.rainbowUsed -> {
                    soundEngine.playRainbowBoom()
                    vibrate(55L)
                }
                s.bombCenters.isNotEmpty() || s.lasers.isNotEmpty() -> {
                    soundEngine.playSpecialBlast()
                    vibrate(45L)
                }
                else -> {
                    soundEngine.playMatchPop(combo)
                    vibrate((18L + combo * 4L).coerceAtMost(42L))
                }
            }

            val banner = when {
                s.rainbowUsed || combo >= 5 -> strings.comboLegend
                combo == 4 || s.bombCenters.isNotEmpty() -> strings.comboBoom
                combo == 3 -> strings.comboTasty
                combo == 2 -> strings.comboSweet
                s.clearedCells.size >= 4 -> strings.comboNice
                else -> null
            }
            if (banner != null) {
                narrator.speakCombo(banner, _playerData.value.language)
            }

            // Spawn juicy candy drops + obstacle-specific shards (ice crystals, golden chain links, choco crumbs)
            val preClearGrid = _boardState.value.grid
            val newParticles = spawnBurstParticles(s.clearedCells, preClearGrid)
            val newRings = s.bombCenters.map { (r, c) ->
                ShockwaveRing(r.toFloat(), c.toFloat(), 0xFFFFD53DL, 0f)
            } + (if (s.specialsCreated.isNotEmpty()) {
                s.specialsCreated.map { (pos, _, _) ->
                    ShockwaveRing(pos.first.toFloat(), pos.second.toFloat(), 0xFFFFFFFFL, 0f)
                }
            } else emptyList())
            val center = s.clearedCells.firstOrNull() ?: (3 to 3)
            val popup = FloatingScorePopup(
                id = popupSeq++,
                row = center.first.toFloat(),
                col = center.second.toFloat(),
                text = if (combo >= 2) "+${s.scoreGained} ×$combo" else "+${s.scoreGained}",
                colorArgb = when {
                    combo >= 4 || s.rainbowUsed -> 0xFFFFE57FL
                    combo >= 2 -> 0xFFFF9DE2L
                    else -> 0xFFFFFFFFL
                },
                progress = 0f,
                scale = (1f + (combo - 1) * 0.14f).coerceAtMost(1.65f),
            )

            val mergedCollected = _boardState.value.collectedColors.toMutableMap()
            s.clearedColors.forEach { (color, count) ->
                mergedCollected[color] = (mergedCollected[color] ?: 0) + count
            }

            val shake = when {
                s.rainbowUsed -> 20f
                s.bombCenters.isNotEmpty() -> 15f
                s.lasers.isNotEmpty() -> 10f
                combo >= 3 -> 7f
                s.clearedCells.size >= 4 -> 4f
                else -> 0f
            }
            val flashAlpha = when {
                s.rainbowUsed -> 0.52f
                s.bombCenters.isNotEmpty() -> 0.30f
                combo >= 4 -> 0.22f
                else -> 0f
            }

            // Build dramatic zigzag lightning arcs when a Rainbow Bomb fires
            val newArcs = if (s.rainbowUsed) {
                val origin = s.bombCenters.firstOrNull() ?: (3 to 3)
                val arcColors = listOf(0xFFFF2E93L, 0xFFFFD53DL, 0xFF00C2FFL, 0xFF2EDB6BL, 0xFFB64BFFL)
                s.clearedCells.take(14).mapIndexed { idx, target ->
                    LightningArc(
                        fromRow = origin.first,
                        fromCol = origin.second,
                        toRow = target.first,
                        toCol = target.second,
                        colorArgb = arcColors[idx % arcColors.size],
                        life = 1f,
                    )
                }
            } else emptyList()

            val newlySpawnedIds = mutableSetOf<Long>()
            s.specialsCreated.forEach { (pos, _, _) ->
                s.newGridAfterClear.getOrNull(pos.first)?.getOrNull(pos.second)?.id?.let { id ->
                    if (id > 0L) newlySpawnedIds.add(id)
                }
            }

            val bossDamage = if (_boardState.value.level.isBoss) {
                s.clearedCells.size * 10 + (if (s.bombCenters.isNotEmpty()) 80 else 0) +
                    (if (s.rainbowUsed) 180 else 0) + (combo - 1) * 25
            } else 0
            _boardState.update { st ->
                st.copy(
                    score = st.score + s.scoreGained,
                    bossHpRemaining = if (st.level.isBoss) (st.bossHpRemaining - bossDamage).coerceAtLeast(0) else 0,
                    bossHitFlash = bossDamage > 0,
                    bossHitKey = if (bossDamage > 0) st.bossHitKey + 1 else st.bossHitKey,
                    comboCount = combo,
                    collectedColors = mergedCollected,
                    clearingCells = s.clearedCells,
                    clearProgress = 0f,
                    spawnPopIds = newlySpawnedIds,
                    spawnPopProgress = 0f,
                    boardFlashAlpha = flashAlpha,
                    particles = (st.particles + newParticles).takeLast(180),
                    lasers = s.lasers,
                    lightningArcs = newArcs,
                    shockwaves = (st.shockwaves + newRings).takeLast(10),
                    popups = (st.popups + popup).takeLast(10),
                    comboBannerText = banner ?: st.comboBannerText,
                    comboBannerKey = if (banner != null) st.comboBannerKey + 1 else st.comboBannerKey,
                    shakeIntensity = shake,
                )
            }
            startFxTicker()

            // Animate anticipation swell + pop burst out
            val popFrames = 8
            for (f in 1..popFrames) {
                delay(18)
                val t = f / popFrames.toFloat()
                _boardState.update {
                    it.copy(
                        clearProgress = t,
                        spawnPopProgress = t,
                        boardFlashAlpha = flashAlpha * (1f - t).coerceAtLeast(0f),
                        shakeIntensity = shake * (1f - t * 0.7f).coerceAtLeast(0f),
                    )
                }
            }

            // Compute exact per-cell fall distances so candies physically drop from their old row!
            val oldRowById = mutableMapOf<Long, Int>()
            for (r in 0 until GameContent.BOARD_SIZE) {
                for (c in 0 until GameContent.BOARD_SIZE) {
                    val cell = s.newGridAfterClear.getOrNull(r)?.getOrNull(c)
                    if (cell != null && cell.id > 0L) {
                        oldRowById[cell.id] = r
                    }
                }
            }
            val collapsed = engine.collapseAndRefill(s.newGridAfterClear, _boardState.value.level.colorCount)
            val fallMap = mutableMapOf<Long, Float>()
            var maxFall = 1f
            for (c in 0 until GameContent.BOARD_SIZE) {
                // Assign staggered spawn heights above row 0 for brand-new candies
                val newInCol = mutableListOf<Pair<Int, Long>>()
                for (r in 0 until GameContent.BOARD_SIZE) {
                    val cell = collapsed[r][c] ?: continue
                    if (cell.id <= 0L) continue
                    val oldRow = oldRowById[cell.id]
                    if (oldRow != null) {
                        val dist = (r - oldRow).toFloat()
                        if (dist > 0f) {
                            fallMap[cell.id] = dist
                            if (dist > maxFall) maxFall = dist
                        }
                    } else {
                        newInCol.add(r to cell.id)
                    }
                }
                val spawnCount = newInCol.size
                newInCol.forEachIndexed { idx, (targetRow, cellId) ->
                    val startAbove = (spawnCount - idx).toFloat()
                    val dist = targetRow + startAbove + 0.35f
                    fallMap[cellId] = dist
                    if (dist > maxFall) maxFall = dist
                }
            }

            _boardState.update {
                it.copy(
                    grid = collapsed,
                    boardRevision = it.boardRevision + 1,
                    clearingCells = emptySet(),
                    clearProgress = 0f,
                    boardFlashAlpha = 0f,
                    jellyRemaining = countJelly(collapsed),
                    chocolateRemaining = countChocolate(collapsed),
                    iceRemaining = countIce(collapsed),
                    locksRemaining = countLocks(collapsed),
                    bossHitFlash = false,
                    fallDistances = fallMap,
                    fallProgress = 0f,
                    fallingOffset = 0f,
                    landSquash = 0f,
                )
            }

            // Gravity acceleration + subtle landing bounce overshoot
            val dropFrames = (8 + (maxFall * 0.9f).toInt()).coerceIn(9, 14)
            for (f in 1..dropFrames) {
                delay(18)
                val t = f / dropFrames.toFloat()
                // Gravity ease-in with soft bounce-out at end
                val eased = easeOutBounceSoft(t)
                _boardState.update { it.copy(fallProgress = eased) }
            }
            // Brief juicy squash-and-stretch settle when tiles hit the tray
            val squashFrames = 4
            for (f in 1..squashFrames) {
                delay(16)
                val sT = f / squashFrames.toFloat()
                val squashAmt = sin(sT * PI.toFloat()) * 0.14f
                _boardState.update { it.copy(fallProgress = 1f, landSquash = squashAmt) }
            }
            _boardState.update {
                it.copy(
                    fallDistances = emptyMap(),
                    fallProgress = 1f,
                    fallingOffset = 0f,
                    landSquash = 0f,
                    spawnPopIds = emptySet(),
                    spawnPopProgress = 1f,
                    shakeIntensity = 0f,
                )
            }

            combo++
            step = engine.resolveMatches(collapsed, combo = combo, preferredSpawnCells = preferredCells)
            if (combo > 12) break
        }

        // Update cumulative & daily player stats
        val curPlayer = _playerData.value
        val peakCombo = maxOf(curPlayer.maxCombo, combo - 1)
        val today = System.currentTimeMillis() / 86_400_000L
        val sameDay = curPlayer.dailyQuestDay == today
        val prevPopsToday = if (sameDay) curPlayer.dailyPopsToday else 0
        val prevComboToday = if (sameDay) curPlayer.dailyMaxComboToday else 0
        val prevWinsToday = if (sameDay) curPlayer.dailyWinsToday else 0
        val prevClaimedDaily = if (sameDay) curPlayer.claimedDailyQuests else emptySet()
        persist(
            curPlayer.copy(
                totalPops = curPlayer.totalPops + totalPopsInTurn,
                maxCombo = peakCombo,
                specialsCreated = curPlayer.specialsCreated + specialsInTurn,
                dailyQuestDay = today,
                dailyPopsToday = prevPopsToday + totalPopsInTurn,
                dailyWinsToday = prevWinsToday,
                dailyMaxComboToday = maxOf(prevComboToday, combo - 1),
                claimedDailyQuests = prevClaimedDaily,
            )
        )

        // Check win / lose / dead-board shuffle
        val endState = _boardState.value
        if (endState.level.isTimeAttack) {
            if (endState.timeRemainingSec <= 0) {
                finishLevel(isVictory = true)
                return
            }
        } else {
            if (!endState.level.isEndless && areObjectivesComplete(endState)) {
                val bonusFromMoves = endState.movesLeft * 120
                if (bonusFromMoves > 0) {
                    _boardState.update { it.copy(score = it.score + bonusFromMoves) }
                }
                finishLevel(isVictory = true)
                return
            }

            // Tick down any active candy bomb timers after the turn
            if (!endState.level.isEndless) {
                val (tickedGrid, bombExploded) = engine.tickBombs(endState.grid)
                _boardState.update { it.copy(grid = tickedGrid, boardRevision = it.boardRevision + 1) }
                if (bombExploded) {
                    _toastMessage.tryEmit(strings.bombExploded)
                    finishLevel(isVictory = false)
                    return
                }
            }

            if (endState.movesLeft <= 0) {
                if (endState.level.isEndless) {
                    finishLevel(isVictory = true)
                } else if (!endState.usedExtraMovesOffer) {
                    _boardState.update { it.copy(isBusy = false, status = GameStatus.OUT_OF_MOVES) }
                } else {
                    finishLevel(isVictory = false)
                }
                return
            }
        }

        if (engine.findHintMove(endState.grid) == null) {
            performShuffle()
            return
        }

        _boardState.update { it.copy(isBusy = false, comboBannerText = null) }
        restartHintTimer()
    }

    private fun performShuffle() {
        viewModelScope.launch {
            _boardState.update { it.copy(isBusy = true, isShuffling = true, hintPair = null) }
            delay(520)
            val shuffled = engine.shuffleBoardColors(_boardState.value.grid, _boardState.value.level.colorCount)
            soundEngine.playRainbowBoom()
            _boardState.update {
                it.copy(
                    grid = shuffled,
                    boardRevision = it.boardRevision + 1,
                    isShuffling = false,
                    isBusy = false,
                )
            }
            restartHintTimer()
        }
    }

    private fun finishLevel(isVictory: Boolean) {
        timerJob?.cancel()
        val state = _boardState.value
        val level = state.level
        val stars = if (isVictory) computeStars(state.score, level.starThresholds) else 0
        val coinsEarned = if (isVictory) level.coinReward + stars * 20 else 0

        if (isVictory) {
            soundEngine.playVictory()
            vibrate(70L)
        } else {
            soundEngine.playDefeat()
            vibrate(40L)
        }

        val current = _playerData.value
        val prevStars = current.levelStars[level.number] ?: 0
        val prevBest = current.levelBestScores[level.number] ?: 0
        val newStarsMap = if (isVictory && stars > prevStars) {
            current.levelStars + (level.number to stars)
        } else current.levelStars

        val newScoresMap = if (state.score > prevBest) {
            current.levelBestScores + (level.number to state.score)
        } else current.levelBestScores

        val nextUnlocked = if (isVictory && !level.isEndless && !level.isTimeAttack) {
            maxOf(current.highestUnlockedLevel, (level.number + 1).coerceAtMost(GameContent.TOTAL_LEVELS))
        } else current.highestUnlockedLevel
        val newTimeAttackBest = if (level.isTimeAttack) {
            maxOf(current.timeAttackBestScore, state.score)
        } else current.timeAttackBestScore

        val newLocalList = if (state.score > 0) {
            (current.localScores + LeaderboardEntry(
                levelNumber = level.number,
                score = state.score,
                stars = stars,
                playerName = current.avatar.displayName,
                timestampMillis = System.currentTimeMillis(),
            )).sortedByDescending { it.score }.take(25)
        } else current.localScores

        val newStreak = if (isVictory) current.winStreak + 1 else 0
        val streakBonusCoins = if (isVictory && newStreak >= 3) 40 else 0
        val streakBonusHammer = if (isVictory && newStreak > 0 && newStreak % 3 == 0) 1 else 0
        val bossBonusHammer = if (isVictory && level.isBoss) 1 else 0
        val bossBonusBomb = if (isVictory && level.isBoss) 1 else 0
        if (bossBonusHammer > 0) {
            _toastMessage.tryEmit(strings.bossDefeated)
        } else if (streakBonusHammer > 0) {
            _toastMessage.tryEmit("${strings.streakBonus} +$streakBonusCoins ${strings.coins} +1 ${strings.hammerName}!")
        }

        val today = System.currentTimeMillis() / 86_400_000L
        val sameDay = current.dailyQuestDay == today
        val newDailyWins = (if (sameDay) current.dailyWinsToday else 0) + (if (isVictory) 1 else 0)
        val weekKey = GameContent.currentWeekKey()
        val newWeeklyScore = if (current.weeklyKey == weekKey) current.weeklyScore + state.score else state.score

        persist(
            current.copy(
                coins = current.coins + coinsEarned + streakBonusCoins,
                totalCoinsEarned = current.totalCoinsEarned + coinsEarned + streakBonusCoins,
                hammers = current.hammers + streakBonusHammer + bossBonusHammer,
                bombs = current.bombs + bossBonusBomb,
                highestUnlockedLevel = nextUnlocked,
                levelStars = newStarsMap,
                levelBestScores = newScoresMap,
                localScores = newLocalList,
                timeAttackBestScore = newTimeAttackBest,
                weeklyScore = newWeeklyScore,
                weeklyKey = weekKey,
                winStreak = newStreak,
                bestWinStreak = maxOf(current.bestWinStreak, newStreak),
                dailyQuestDay = today,
                dailyWinsToday = newDailyWins,
            ),
            syncToCloud = true,
        )

        _boardState.update {
            it.copy(
                isBusy = false,
                status = if (isVictory) GameStatus.VICTORY else GameStatus.DEFEAT,
                earnedStars = stars,
                earnedCoins = coinsEarned,
            )
        }
    }

    private fun computeStars(score: Int, thresholds: Triple<Int, Int, Int>): Int = when {
        score >= thresholds.third -> 3
        score >= thresholds.second -> 2
        score >= thresholds.first -> 1
        else -> 1
    }

    private fun areObjectivesComplete(state: BoardUiState): Boolean {
        return state.level.objectives.all { obj ->
            when (obj.type) {
                ObjectiveType.SCORE -> state.score >= obj.target
                ObjectiveType.JELLY -> state.jellyRemaining == 0
                ObjectiveType.CHOCOLATE -> state.chocolateRemaining == 0
                ObjectiveType.ICE -> state.iceRemaining == 0
                ObjectiveType.LOCK -> state.locksRemaining == 0
                ObjectiveType.BOSS -> state.bossHpRemaining <= 0
                ObjectiveType.COLLECT_COLOR -> {
                    val col = obj.color ?: return@all true
                    (state.collectedColors[col] ?: 0) >= obj.target
                }
            }
        }
    }

    private fun easeOutBounceSoft(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        return when {
            x < 0.72f -> {
                val u = x / 0.72f
                u * u * 1.03f
            }
            x < 0.88f -> {
                val u = (x - 0.72f) / 0.16f
                1.03f - sin(u * PI.toFloat()) * 0.06f
            }
            else -> {
                val u = (x - 0.88f) / 0.12f
                0.985f + u * 0.015f
            }
        }
    }

    private suspend fun animateSwap(r1: Int, c1: Int, r2: Int, c2: Int, reversing: Boolean) {
        val frames = if (reversing) 8 else 7
        for (i in 1..frames) {
            val t = i / frames.toFloat()
            // Smooth cubic ease with subtle elastic snap
            val eased = if (reversing) {
                val inv = 1f - t
                inv * inv * (1f + 0.35f * t)
            } else {
                val inv = 1f - t
                1f - inv * inv * inv
            }
            _boardState.update {
                it.copy(swapAnim = SwapAnimState(r1, c1, r2, c2, progress = eased, reversing = reversing))
            }
            delay(16)
        }
    }

    private fun startFxTicker() {
        if (fxJob?.isActive == true) return
        fxJob = viewModelScope.launch {
            while (true) {
                delay(20)
                var hasAny = false
                _boardState.update { state ->
                    val nextParticles = state.particles.mapNotNull { p ->
                        val nextLife = p.life - 0.048f
                        if (nextLife <= 0f) null
                        else p.copy(
                            x = p.x + p.vx,
                            y = p.y + p.vy,
                            vx = p.vx * 0.96f,
                            vy = p.vy + 0.0075f * p.gravityScale,
                            life = nextLife,
                            rotation = p.rotation + p.spin,
                        )
                    }
                    val nextLasers = state.lasers.mapNotNull { l ->
                        val nextLife = l.life - 0.085f
                        if (nextLife <= 0f) null else l.copy(life = nextLife)
                    }
                    val nextArcs = state.lightningArcs.mapNotNull { a ->
                        val nextLife = a.life - 0.075f
                        if (nextLife <= 0f) null else a.copy(life = nextLife)
                    }
                    val nextRings = state.shockwaves.mapNotNull { r ->
                        val nextP = r.progress + 0.068f
                        if (nextP >= 1f) null else r.copy(progress = nextP)
                    }
                    val nextPopups = state.popups.mapNotNull { pop ->
                        val nextP = pop.progress + 0.036f
                        if (nextP >= 1f) null else pop.copy(progress = nextP)
                    }
                    hasAny = nextParticles.isNotEmpty() || nextLasers.isNotEmpty() ||
                        nextArcs.isNotEmpty() || nextRings.isNotEmpty() || nextPopups.isNotEmpty()
                    state.copy(
                        particles = nextParticles,
                        lasers = nextLasers,
                        lightningArcs = nextArcs,
                        shockwaves = nextRings,
                        popups = nextPopups,
                    )
                }
                if (!hasAny) break
            }
        }
    }

    private fun restartHintTimer() {
        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            delay(4200)
            val state = _boardState.value
            if (!state.isBusy && state.status == GameStatus.PLAYING && _currentScreen.value == ScreenRoute.GAME) {
                val hint = engine.findHintMove(state.grid)
                if (hint != null) {
                    _boardState.update { it.copy(hintPair = hint) }
                }
            }
        }
    }

    private fun spawnBurstParticles(
        cells: Set<Pair<Int, Int>>,
        grid: Array<Array<CandyCell?>>,
    ): List<BurstParticle> {
        val list = mutableListOf<BurstParticle>()
        val size = GameContent.BOARD_SIZE.toFloat()
        for ((r, c) in cells.take(22)) {
            val cell = grid.getOrNull(r)?.getOrNull(c)
            val colorArgb = candyColorHex(cell?.color ?: CandyColor.RED)
            val cx = (c + 0.5f) / size
            val cy = (r + 0.5f) / size
            val shape = when {
                cell?.hasChocolate == true -> ParticleShape.CHOCO_CRUMB
                cell?.isLocked == true -> ParticleShape.CHAIN_LINK
                (cell?.iceLayers ?: 0) > 0 -> ParticleShape.ICE_SHARD
                else -> ParticleShape.CIRCLE
            }
            val count = if (shape != ParticleShape.CIRCLE) 8 else 7
            repeat(count) { i ->
                val angle = (2.0 * PI * i / count) + Random.nextDouble(-0.32, 0.32)
                val speed = 0.015f + Random.nextFloat() * 0.021f
                val pShape = when {
                    shape == ParticleShape.ICE_SHARD -> if (i % 3 == 0) ParticleShape.STAR else ParticleShape.ICE_SHARD
                    shape == ParticleShape.CHAIN_LINK -> if (i % 2 == 0) ParticleShape.CHAIN_LINK else ParticleShape.STAR
                    shape == ParticleShape.CHOCO_CRUMB -> ParticleShape.CHOCO_CRUMB
                    i % 2 == 0 -> ParticleShape.STAR
                    else -> ParticleShape.CIRCLE
                }
                val pColor = when (pShape) {
                    ParticleShape.ICE_SHARD -> if (i % 2 == 0) 0xFFE3FBFFL else 0xFF4FC3F7L
                    ParticleShape.CHAIN_LINK -> if (i % 2 == 0) 0xFFFFD53DL else 0xFFFFB300L
                    ParticleShape.CHOCO_CRUMB -> if (i % 2 == 0) 0xFF8D4D2EL else 0xFF4A2210L
                    else -> if (i % 3 == 0) 0xFFFFE57FL else colorArgb
                }
                list.add(
                    BurstParticle(
                        x = cx,
                        y = cy,
                        vx = (cos(angle) * speed).toFloat(),
                        vy = (sin(angle) * speed).toFloat() - 0.009f,
                        colorArgb = pColor,
                        radius = 0.011f + Random.nextFloat() * 0.014f,
                        life = 1f,
                        isStar = pShape == ParticleShape.STAR,
                        shape = pShape,
                        rotation = Random.nextFloat() * 360f,
                        spin = (Random.nextFloat() - 0.5f) * 34f,
                        gravityScale = if (pShape == ParticleShape.CHOCO_CRUMB) 1.3f else 0.95f,
                    )
                )
            }
        }
        return list
    }

    private fun candyColorHex(color: CandyColor): Long = when (color) {
        CandyColor.RED -> 0xFFFF3B62L
        CandyColor.BLUE -> 0xFF1F9DFFL
        CandyColor.GREEN -> 0xFF2EDB6BL
        CandyColor.YELLOW -> 0xFFFFD12EL
        CandyColor.PURPLE -> 0xFFB64BFFL
        CandyColor.ORANGE -> 0xFFFF7A21L
    }

    private fun countJelly(grid: Array<Array<CandyCell?>>): Int {
        var total = 0
        for (row in grid) for (cell in row) {
            if (cell != null && cell.jellyLayers > 0) total += cell.jellyLayers
        }
        return total
    }

    private fun countChocolate(grid: Array<Array<CandyCell?>>): Int {
        var total = 0
        for (row in grid) for (cell in row) {
            if (cell != null && cell.hasChocolate) total++
        }
        return total
    }

    private fun countIce(grid: Array<Array<CandyCell?>>): Int {
        var total = 0
        for (row in grid) for (cell in row) {
            if (cell != null && cell.iceLayers > 0) total += cell.iceLayers
        }
        return total
    }

    private fun countLocks(grid: Array<Array<CandyCell?>>): Int {
        var total = 0
        for (row in grid) for (cell in row) {
            if (cell != null && cell.isLocked) total++
        }
        return total
    }
}
