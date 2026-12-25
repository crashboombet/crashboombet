package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppDestination
import com.example.ui.components.CrashboomLogo
import com.example.ui.components.TelegramSupportButton
import com.example.ui.components.WalletBalancePill
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CrashGameScreen
import com.example.ui.screens.FootballPredictionsScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.ProfileSupportScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.CrashboomBetTheme
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonYellow
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OnNeon
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.CrashboomViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as CrashboomApp).container
        setContent {
            CrashboomBetTheme {
                val vm: CrashboomViewModel = viewModel(
                    factory = CrashboomViewModel.Factory(appContainer.repository)
                )
                CrashboomRootApp(viewModel = vm)
            }
        }
    }
}

private data class NavTabItem(
    val destination: AppDestination,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavTabItem(AppDestination.HOME, Icons.Rounded.Home, Icons.Outlined.Home),
    NavTabItem(AppDestination.CRASH, Icons.Rounded.Bolt, Icons.Outlined.Bolt),
    NavTabItem(AppDestination.GAMES, Icons.Rounded.Casino, Icons.Outlined.Casino),
    NavTabItem(AppDestination.FOOTBALL, Icons.Rounded.SportsSoccer, Icons.Outlined.SportsSoccer),
    NavTabItem(AppDestination.WALLET, Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet)
)

@Composable
private fun CrashboomRootApp(viewModel: CrashboomViewModel) {
    val user by viewModel.user.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val crashRounds by viewModel.crashRounds.collectAsStateWithLifecycle()
    val predictions by viewModel.predictions.collectAsStateWithLifecycle()
    val currentDest by viewModel.currentDestination.collectAsStateWithLifecycle()
    val selectedGamesTab by viewModel.selectedGamesTab.collectAsStateWithLifecycle()
    val selectedWalletTab by viewModel.selectedWalletTab.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val crashState by viewModel.crashState.collectAsStateWithLifecycle()
    val minesState by viewModel.minesState.collectAsStateWithLifecycle()
    val plinkoState by viewModel.plinkoState.collectAsStateWithLifecycle()
    val slotState by viewModel.slotState.collectAsStateWithLifecycle()
    val footballState by viewModel.footballState.collectAsStateWithLifecycle()
    val bankInquiryState by viewModel.bankInquiryState.collectAsStateWithLifecycle()
    val isSendingSupport by viewModel.isSendingSupport.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val activeUser = user

    if (activeUser == null) {
        Scaffold(
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(snackbarHostState, modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ObsidianSurface,
                        contentColor = NeonYellow,
                        actionColor = NeonGreen
                    )
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                AuthScreen(
                    authState = authState,
                    onRegister = viewModel::registerUser,
                    onClearError = viewModel::clearAuthError
                )
            }
        }
        return
    }

    // Post-registration welcome popup with exact required Persian copy
    if (!activeUser.hasSeenWelcomePopup) {
        AlertDialog(
            onDismissRequest = viewModel::dismissWelcomePopup,
            containerColor = ObsidianSurface,
            shape = RoundedCornerShape(24.dp),
            icon = {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NeonYellow.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, NeonYellow.copy(alpha = 0.55f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = "فعال‌سازی موجودی آزمایشی",
                        tint = NeonYellow,
                        modifier = Modifier.padding(12.dp).size(32.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "به CrashboomBet خوش آمدید!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = NeonGreen,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "۱,۰۰۰,۰۰۰ تومان موجودی/پول مجازی آزمایشی برای تست بازی‌ها در حساب شما فعال شد (این مبلغ بونوس نیست و قابل برداشت نیست)",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = viewModel::dismissWelcomePopup,
                    modifier = Modifier.fillMaxWidth().testTag("welcome_popup_ok_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = OnNeon
                    )
                ) {
                    Text("متوجه شدم، شروع کنیم!", fontWeight = FontWeight.ExtraBold)
                }
            }
        )
    }

    if (currentDest != AppDestination.HOME) {
        BackHandler {
            viewModel.navigateBackHome()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ObsidianSurface,
                        contentColor = NeonYellow,
                        actionColor = NeonGreen
                    )
                }
            },
            topBar = {
                Surface(
                    color = ObsidianBlack,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CrashboomLogo(compact = true)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (useRail) {
                                    TelegramSupportButton(
                                        compact = true,
                                        onClick = { viewModel.navigateTo(AppDestination.PROFILE) }
                                    )
                                }
                                WalletBalancePill(
                                    user = activeUser,
                                    onClick = { viewModel.navigateTo(AppDestination.WALLET) }
                                )
                                IconButton(
                                    onClick = { viewModel.navigateTo(AppDestination.PROFILE) },
                                    modifier = Modifier.testTag("header_profile_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountCircle,
                                        contentDescription = "حساب کاربری و پشتیبانی",
                                        tint = if (currentDest == AppDestination.PROFILE) NeonGreen else TextSecondary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.7f), thickness = 1.dp)
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = ObsidianBlack,
                        contentColor = TextPrimary,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navItems.forEach { item ->
                            val selected = currentDest == item.destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(item.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.destination.labelFa
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.destination.labelFa,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = OnNeon,
                                    selectedTextColor = NeonGreen,
                                    indicatorColor = NeonGreen,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("nav_${item.destination.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = ObsidianBlack,
                        contentColor = TextPrimary,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Spacer(modifier = Modifier.weight(0.2f))
                        navItems.forEach { item ->
                            val selected = currentDest == item.destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(item.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.destination.labelFa
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.destination.labelFa,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = OnNeon,
                                    selectedTextColor = NeonGreen,
                                    indicatorColor = NeonGreen,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("rail_${item.destination.route}")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 820.dp)
                    ) {
                        Crossfade(targetState = currentDest, label = "screenTransition") { destination ->
                            when (destination) {
                                AppDestination.HOME -> HomeDashboardScreen(
                                    user = activeUser,
                                    transactions = transactions,
                                    liveMatchesCount = footballState.matches.count { it.isLive },
                                    lastCrashMultiplier = crashRounds.firstOrNull()?.crashMultiplier,
                                    onNavigate = viewModel::navigateTo,
                                    onOpenGamesTab = viewModel::openGamesTab,
                                    onOpenWalletTab = viewModel::openWalletTab,
                                    onSelectBucket = viewModel::selectWalletBucket,
                                    onOpenSlotGame = viewModel::openSlotGame
                                )
                                AppDestination.CRASH -> CrashGameScreen(
                                    user = activeUser,
                                    state = crashState,
                                    recentRounds = crashRounds,
                                    onSelectBucket = viewModel::selectWalletBucket,
                                    onBetInputChange = viewModel::updateCrashBetInput,
                                    onScaleBet = viewModel::scaleCrashBet,
                                    onAutoCashoutToggle = viewModel::setCrashAutoCashoutEnabled,
                                    onAutoCashoutInputChange = viewModel::updateCrashAutoCashoutInput,
                                    onStartRound = viewModel::startCrashRound,
                                    onCashout = viewModel::manualCashout
                                )
                                AppDestination.GAMES -> GamesHubScreen(
                                    user = activeUser,
                                    selectedTab = selectedGamesTab,
                                    minesState = minesState,
                                    plinkoState = plinkoState,
                                    slotState = slotState,
                                    onSelectTab = viewModel::setSelectedGamesTab,
                                    onSelectBucket = viewModel::selectWalletBucket,
                                    onMinesBetChange = viewModel::updateMinesBet,
                                    onScaleMinesBet = viewModel::scaleMinesBet,
                                    onMinesCountSelect = viewModel::selectMinesCount,
                                    onStartMines = viewModel::startMinesGame,
                                    onRevealMinesTile = viewModel::revealMinesTile,
                                    onCashoutMines = viewModel::cashoutMinesGame,
                                    onPlinkoBetChange = viewModel::updatePlinkoBet,
                                    onScalePlinkoBet = viewModel::scalePlinkoBet,
                                    onPlinkoRiskSelect = viewModel::selectPlinkoRisk,
                                    onDropPlinko = viewModel::dropPlinkoBall,
                                    onOpenSlotGame = viewModel::openSlotGame,
                                    onCloseSlotGame = viewModel::closeSlotGame,
                                    onSlotBetChange = viewModel::updateSlotBet,
                                    onSpinSlot = viewModel::spinSlot
                                )
                                AppDestination.FOOTBALL -> FootballPredictionsScreen(
                                    user = activeUser,
                                    state = footballState,
                                    savedPredictions = predictions,
                                    onSelectBucket = viewModel::selectWalletBucket,
                                    onRefresh = { viewModel.refreshMatches(showLoader = true) },
                                    onSelectMatch = viewModel::selectFootballMatch,
                                    onUpdateForm = viewModel::updateFootballForm,
                                    onStakeChange = viewModel::updateFootballStakeInput,
                                    onSubmitPrediction = viewModel::submitFootballPrediction
                                )
                                AppDestination.WALLET -> WalletScreen(
                                    user = activeUser,
                                    selectedTab = selectedWalletTab,
                                    transactions = transactions,
                                    inquiryState = bankInquiryState,
                                    onSelectTab = viewModel::setSelectedWalletTab,
                                    onSelectBucket = viewModel::selectWalletBucket,
                                    onInquiryCardChange = viewModel::updateInquiryCardNumber,
                                    onInquiryOwnerChange = viewModel::updateInquiryOwnerName,
                                    onRunInquiry = viewModel::runBankOwnerInquiry,
                                    onSubmitDeposit = viewModel::submitDeposit,
                                    onSubmitWithdrawal = viewModel::submitWithdrawal,
                                    onNotify = viewModel::emitMessage
                                )
                                AppDestination.PROFILE -> ProfileSupportScreen(
                                    user = activeUser,
                                    isSendingSupport = isSendingSupport,
                                    onSendSupportMessage = viewModel::sendSupportMessage,
                                    onLogout = viewModel::logout
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
