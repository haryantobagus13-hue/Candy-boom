package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.signOutGoogle
import com.example.localization.stringsFor
import com.example.model.ScreenRoute
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.example.notifications.CandyNotificationHelper
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.AvatarScreen
import com.example.ui.screens.DailyRewardsBottomSheet
import com.example.ui.screens.EventScreen
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LevelMapScreen
import com.example.ui.screens.LuckySpinScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsBottomSheet
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.CandyBoomTheme
import com.example.viewmodel.CandyBoomViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: CandyBoomViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        CandyNotificationHelper.ensureChannel(this)

        setContent {
            val playerData by viewModel.playerData.collectAsStateWithLifecycle()
            CandyBoomTheme(darkTheme = playerData.darkMode) {
                CandyBoomApp(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppResume()
    }

    override fun onPause() {
        super.onPause()
        viewModel.onAppPause()
    }
}

@Composable
private fun CandyBoomApp(viewModel: CandyBoomViewModel) {
    val playerData by viewModel.playerData.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val boardState by viewModel.boardState.collectAsStateWithLifecycle()
    val authUser by viewModel.authUser.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()
    val globalLeaderboard by viewModel.globalLeaderboard.collectAsStateWithLifecycle()
    val weeklyLeaderboard by viewModel.weeklyLeaderboard.collectAsStateWithLifecycle()
    val timeAttackLeaderboard by viewModel.timeAttackLeaderboard.collectAsStateWithLifecycle()
    val strings = remember(playerData.language) { stringsFor(playerData.language) }

    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var showSettings by remember { mutableStateOf(false) }
    var showDailyRewards by remember { mutableStateOf(false) }
    val hasDailyReward = viewModel.isLoginCalendarClaimAvailable() || playerData.isStarChestReady
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            viewModel.onAuthStateChanged(auth.currentUser)
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = { viewModel.onAuthStateChanged(Firebase.auth.currentUser) },
            onUnauthenticated = {},
        )
    }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back navigation handler for all secondary screens
    BackHandler(enabled = currentScreen != ScreenRoute.MENU) {
        when (currentScreen) {
            ScreenRoute.GAME -> viewModel.navigateTo(ScreenRoute.LEVEL_MAP)
            else -> viewModel.navigateTo(ScreenRoute.MENU)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                (fadeIn(tween(240)) + scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = 0.78f, stiffness = 380f)))
                    .togetherWith(fadeOut(tween(170)) + scaleOut(targetScale = 1.03f, animationSpec = tween(170)))
            },
            label = "candyScreenTransition",
        ) { route ->
            when (route) {
                ScreenRoute.MENU -> MainMenuScreen(
                    playerData = playerData,
                    strings = strings,
                    showRewardBadge = hasDailyReward,
                    onPlayClicked = { viewModel.navigateTo(ScreenRoute.LEVEL_MAP) },
                    onNavigate = { viewModel.navigateTo(it) },
                    onOpenDailyRewards = { showDailyRewards = true },
                    onOpenSettings = { showSettings = true },
                )

                ScreenRoute.LEVEL_MAP -> LevelMapScreen(
                    playerData = playerData,
                    strings = strings,
                    onBack = { viewModel.navigateTo(ScreenRoute.MENU) },
                    onStartLevel = { lvl -> viewModel.startLevel(lvl) },
                )

                ScreenRoute.GAME -> GamePlayScreen(
                    state = boardState,
                    playerData = playerData,
                    strings = strings,
                    onCellTap = viewModel::onCellTapped,
                    onCellDrag = viewModel::onCellDragged,
                    onBoosterSelected = viewModel::selectBooster,
                    onTogglePause = viewModel::togglePause,
                    onToggleSfx = { viewModel.toggleSfx(!playerData.sfxEnabled) },
                    onRestart = viewModel::restartCurrentLevel,
                    onNextLevel = viewModel::nextLevel,
                    onExitToMap = { viewModel.navigateTo(ScreenRoute.LEVEL_MAP) },
                    onUseExtraMoves = viewModel::useExtraMovesOnPrompt,
                    onDeclineExtraMoves = viewModel::declineExtraMoves,
                    onDismissTutorial = viewModel::dismissTutorial,
                )

                ScreenRoute.SHOP -> ShopScreen(
                    playerData = playerData,
                    strings = strings,
                    dailyBonusAvailable = viewModel.isDailyBonusAvailable(),
                    onBack = { viewModel.navigateTo(ScreenRoute.MENU) },
                    onClaimDailyBonus = viewModel::claimDailyBonus,
                    onBuyItem = viewModel::buyShopItem,
                    onSelectOrBuyTheme = viewModel::selectOrBuyTheme,
                )

                ScreenRoute.AVATAR -> AvatarScreen(
                    playerData = playerData,
                    strings = strings,
                    onBack = { viewModel.navigateTo(ScreenRoute.MENU) },
                    onSaveAvatar = viewModel::saveAvatar,
                )

                ScreenRoute.ACHIEVEMENTS -> AchievementsScreen(
                    playerData = playerData,
                    strings = strings,
                    onBack = { viewModel.navigateTo(ScreenRoute.MENU) },
                    onClaim = viewModel::claimAchievement,
                )

                ScreenRoute.EVENT -> EventScreen(
                    playerData = playerData,
                    strings = strings,
                    onBack = { viewModel.navigateTo(ScreenRoute.MENU) },
                    onClaimTier = viewModel::claimEventTier,
                    onClaimQuest = viewModel::claimDailyQuest,
                )

                ScreenRoute.LEADERBOARD -> LeaderboardScreen(
                    playerData = playerData,
                    strings = strings,
                    authUser = authUser,
                    syncState = syncState,
                    globalLeaderboard = globalLeaderboard,
                    weeklyLeaderboard = weeklyLeaderboard,
                    timeAttackLeaderboard = timeAttackLeaderboard,
                    onBack = { viewModel.navigateTo(ScreenRoute.MENU) },
                    onAuthSuccess = {
                        viewModel.onAuthStateChanged(Firebase.auth.currentUser)
                    },
                    onAuthError = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                    onSyncNow = viewModel::syncNow,
                    onSignOut = {
                        signOutGoogle(
                            context = context,
                            scope = scope,
                            onBeforeSignOut = viewModel::prepareForSignOut,
                        )
                    },
                    onRetryGlobal = viewModel::retryGlobalLeaderboard,
                    onShareChallenge = {
                        val best = playerData.levelBestScores.values.maxOrNull() ?: 0
                        val taBest = playerData.timeAttackBestScore
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "${strings.challengeShareText} Lv.${playerData.highestUnlockedLevel} • Best: $best • Time Attack: $taBest (${playerData.avatar.displayName})! #CandyBoom",
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, strings.shareScore))
                    },
                )

                ScreenRoute.LUCKY_SPIN -> LuckySpinScreen(
                    playerData = playerData,
                    strings = strings,
                    isFreeAvailable = viewModel.isFreeSpinAvailable(),
                    onBack = { viewModel.navigateTo(ScreenRoute.MENU) },
                    onCanStartPaidSpin = viewModel::payExtraSpinIfNeeded,
                    onSpinComplete = viewModel::grantSpinReward,
                )
            }
        }

        if (showDailyRewards) {
            DailyRewardsBottomSheet(
                playerData = playerData,
                strings = strings,
                loginClaimAvailable = viewModel.isLoginCalendarClaimAvailable(),
                nextLoginDay = viewModel.nextLoginCalendarDay(),
                onClaimLoginDay = viewModel::claimLoginCalendarDay,
                onClaimStarChest = viewModel::claimStarChest,
                onDismiss = { showDailyRewards = false },
            )
        }

        if (showSettings) {
            SettingsBottomSheet(
                playerData = playerData,
                strings = strings,
                authUser = authUser,
                syncState = syncState,
                onDismiss = { showSettings = false },
                onToggleDarkMode = viewModel::toggleDarkMode,
                onLanguageChange = viewModel::setLanguage,
                onToggleMusic = viewModel::toggleMusic,
                onToggleSfx = viewModel::toggleSfx,
                onToggleHaptics = viewModel::toggleHaptics,
                onNotificationsChange = viewModel::setNotificationsEnabled,
                onAuthSuccess = {
                    viewModel.onAuthStateChanged(Firebase.auth.currentUser)
                },
                onAuthError = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                onSyncNow = viewModel::syncNow,
                onSignOut = {
                    signOutGoogle(
                        context = context,
                        scope = scope,
                        onBeforeSignOut = viewModel::prepareForSignOut,
                    )
                },
                onToast = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
        )
    }
}
