package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.CrashRoundEntity
import com.example.data.local.FootballPredictionEntity
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.model.AppDestination
import com.example.data.model.BankInquiryResult
import com.example.data.model.CrashPhase
import com.example.data.model.FootballMatch
import com.example.data.model.FootballPredictionForm
import com.example.data.model.GamesTab
import com.example.data.model.PlinkoRisk
import com.example.data.model.RegistrationInput
import com.example.data.model.SlotGameType
import com.example.data.model.TransactionType
import com.example.data.model.WalletBucket
import com.example.data.model.WalletTab
import com.example.data.remote.CrashRoundSeed
import com.example.data.repository.CrashboomRepository
import com.example.data.repository.RepoResult
import com.example.util.Validators
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.exp
import kotlin.math.floor
import kotlin.random.Random

data class CrashUiState(
    val phase: CrashPhase = CrashPhase.IDLE,
    val currentMultiplier: Double = 1.20,
    val elapsedSeconds: Float = 0f,
    val curvePoints: List<Pair<Float, Float>> = listOf(0f to 1.20f),
    val betInput: String = "50000",
    val activeStakeToman: Long = 0L,
    val activeBucket: WalletBucket = WalletBucket.DEMO,
    val autoCashoutEnabled: Boolean = true,
    val autoCashoutInput: String = "2.50",
    val lastSeed: CrashRoundSeed? = null,
    val lastPayoutToman: Long = 0L,
    val lastCashoutMultiplier: Double? = null,
    val lastMessage: String? = null
)

enum class MinesTileState { HIDDEN, SAFE_GEM, MINE_HIT, MINE_REVEALED }

data class MinesUiState(
    val isActive: Boolean = false,
    val betInput: String = "50000",
    val minesCount: Int = 5,
    val activeStakeToman: Long = 0L,
    val activeBucket: WalletBucket = WalletBucket.DEMO,
    val mineIndices: Set<Int> = emptySet(),
    val revealedSafeIndices: Set<Int> = emptySet(),
    val hitMineIndex: Int? = null,
    val currentMultiplier: Double = 1.0,
    val nextMultiplier: Double = 1.20,
    val lastResultMessage: String? = null,
    val didLastWin: Boolean = false
) {
    val safeTilesTotal: Int get() = 25 - minesCount
    val safeTilesRemaining: Int get() = (safeTilesTotal - revealedSafeIndices.size).coerceAtLeast(0)

    fun tileState(index: Int): MinesTileState = when {
        hitMineIndex == index -> MinesTileState.MINE_HIT
        index in revealedSafeIndices -> MinesTileState.SAFE_GEM
        !isActive && hitMineIndex != null && index in mineIndices -> MinesTileState.MINE_REVEALED
        else -> MinesTileState.HIDDEN
    }
}

data class PlinkoDrop(
    val id: Long,
    val path: List<Int>, // 0 = left, 1 = right per row
    val progress: Float,
    val targetBucketIndex: Int,
    val multiplier: Double,
    val payoutToman: Long
)

data class PlinkoUiState(
    val betInput: String = "50000",
    val risk: PlinkoRisk = PlinkoRisk.MEDIUM,
    val activeDrops: List<PlinkoDrop> = emptyList(),
    val lastHitBucketIndex: Int? = null,
    val recentMultipliers: List<Double> = emptyList(),
    val lastResultMessage: String? = null
) {
    val isDropping: Boolean get() = activeDrops.isNotEmpty()
}

data class SlotUiState(
    val activeGame: SlotGameType? = null,
    val betInput: String = "50000",
    val isSpinning: Boolean = false,
    val gridSymbols: List<String> = emptyList(),
    val lastMultiplier: Double = 0.0,
    val lastWinToman: Long = 0L,
    val lastResultMessage: String? = null
)

data class FootballUiState(
    val matches: List<FootballMatch> = emptyList(),
    val isLoading: Boolean = false,
    val selectedMatchId: String? = null,
    val form: FootballPredictionForm = FootballPredictionForm(),
    val stakeInput: String = "50000"
) {
    val selectedMatch: FootballMatch?
        get() = matches.firstOrNull { it.id == selectedMatchId } ?: matches.firstOrNull()
}

data class BankInquiryUiState(
    val cardNumberInput: String = "",
    val ownerNameInput: String = "",
    val isChecking: Boolean = false,
    val result: BankInquiryResult? = null
)

data class AuthUiState(
    val isRegistering: Boolean = false,
    val errorMessage: String? = null
)

class CrashboomViewModel(
    private val repository: CrashboomRepository
) : ViewModel() {

    val user: StateFlow<UserEntity?> = repository.userFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val transactions: StateFlow<List<WalletTransactionEntity>> = repository.transactionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val crashRounds: StateFlow<List<CrashRoundEntity>> = repository.crashRoundsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val predictions: StateFlow<List<FootballPredictionEntity>> = repository.predictionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentDestination = MutableStateFlow(AppDestination.HOME)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _selectedGamesTab = MutableStateFlow(GamesTab.MINES)
    val selectedGamesTab: StateFlow<GamesTab> = _selectedGamesTab.asStateFlow()

    private val _selectedWalletTab = MutableStateFlow(WalletTab.DEPOSIT)
    val selectedWalletTab: StateFlow<WalletTab> = _selectedWalletTab.asStateFlow()

    private val _authState = MutableStateFlow(AuthUiState())
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _crashState = MutableStateFlow(CrashUiState())
    val crashState: StateFlow<CrashUiState> = _crashState.asStateFlow()

    private val _minesState = MutableStateFlow(MinesUiState())
    val minesState: StateFlow<MinesUiState> = _minesState.asStateFlow()

    private val _plinkoState = MutableStateFlow(PlinkoUiState())
    val plinkoState: StateFlow<PlinkoUiState> = _plinkoState.asStateFlow()

    private val _slotState = MutableStateFlow(SlotUiState())
    val slotState: StateFlow<SlotUiState> = _slotState.asStateFlow()

    private val _footballState = MutableStateFlow(FootballUiState())
    val footballState: StateFlow<FootballUiState> = _footballState.asStateFlow()

    private val _bankInquiryState = MutableStateFlow(BankInquiryUiState())
    val bankInquiryState: StateFlow<BankInquiryUiState> = _bankInquiryState.asStateFlow()

    private val _isSendingSupport = MutableStateFlow(false)
    val isSendingSupport: StateFlow<Boolean> = _isSendingSupport.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    private var crashLoopJob: Job? = null
    private var slotJob: Job? = null
    private var sportsPollingJob: Job? = null
    private var telegramApprovalPollingJob: Job? = null
    private var dropSequenceId = 0L

    init {
        startSportsPolling()
        startTelegramApprovalPolling()
    }

    private fun startTelegramApprovalPolling() {
        telegramApprovalPollingJob?.cancel()
        telegramApprovalPollingJob = viewModelScope.launch {
            while (isActive) {
                delay(4_000L)
                val messages = repository.processTelegramApprovalCallbacks()
                messages.forEach { emitMessage(it) }
            }
        }
    }

    fun navigateTo(destination: AppDestination) {
        _currentDestination.value = destination
    }

    fun openGamesTab(tab: GamesTab) {
        _selectedGamesTab.value = tab
        if (tab != GamesTab.SLOTS) {
            _slotState.update { it.copy(activeGame = null, isSpinning = false) }
        }
        _currentDestination.value = AppDestination.GAMES
    }

    fun setSelectedGamesTab(tab: GamesTab) {
        _selectedGamesTab.value = tab
        if (tab != GamesTab.SLOTS) {
            _slotState.update { it.copy(activeGame = null, isSpinning = false) }
        }
    }

    fun openWalletTab(tab: WalletTab) {
        _selectedWalletTab.value = tab
        _currentDestination.value = AppDestination.WALLET
    }

    fun setSelectedWalletTab(tab: WalletTab) {
        _selectedWalletTab.value = tab
    }

    fun navigateBackHome() {
        _currentDestination.value = AppDestination.HOME
    }

    fun emitMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    fun selectWalletBucket(bucket: WalletBucket) {
        viewModelScope.launch {
            repository.setActiveWalletBucket(bucket)
        }
    }

    fun dismissWelcomePopup() {
        viewModelScope.launch {
            repository.markWelcomePopupSeen()
        }
    }

    // --- Registration ---

    fun registerUser(input: RegistrationInput) {
        if (_authState.value.isRegistering) return
        viewModelScope.launch {
            _authState.update { it.copy(isRegistering = true, errorMessage = null) }
            when (val result = repository.registerUser(input)) {
                is RepoResult.Success -> {
                    _authState.update { it.copy(isRegistering = false, errorMessage = null) }
                }
                is RepoResult.Error -> {
                    _authState.update { it.copy(isRegistering = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun clearAuthError() {
        _authState.update { it.copy(errorMessage = null) }
    }

    // --- Bank Identity Verification ---

    fun updateInquiryCardNumber(raw: String) {
        _bankInquiryState.update { it.copy(cardNumberInput = Validators.formatCardNumberInput(raw), result = null) }
    }

    fun updateInquiryOwnerName(raw: String) {
        _bankInquiryState.update { it.copy(ownerNameInput = raw, result = null) }
    }

    fun runBankOwnerInquiry() {
        val state = _bankInquiryState.value
        viewModelScope.launch {
            _bankInquiryState.update { it.copy(isChecking = true, result = null) }
            when (val res = repository.verifyBankCardOwner(state.cardNumberInput, state.ownerNameInput)) {
                is RepoResult.Success -> {
                    _bankInquiryState.update { it.copy(isChecking = false, result = res.data) }
                    emitMessage(if (res.data.isMatched) "هویت صاحب حساب بانکی با موفقیت تایید شد" else "عدم تطابق نام صاحب کارت با هویت شما")
                }
                is RepoResult.Error -> {
                    _bankInquiryState.update { it.copy(isChecking = false) }
                    emitMessage(res.message)
                }
            }
        }
    }

    // --- Card-to-Card Deposit ---

    fun submitDeposit(
        amountRaw: String,
        trackingCode: String,
        senderCardRaw: String,
        senderOwnerName: String,
        receiptUri: String,
        onSuccess: () -> Unit
    ) {
        val amount = Validators.digitsOnly(amountRaw).toLongOrNull()
        val amountErr = Validators.validateDepositAmount(amount)
        if (amountErr != null) {
            emitMessage(amountErr)
            return
        }
        viewModelScope.launch {
            when (
                val res = repository.submitCardToCardDeposit(
                    amountToman = amount!!,
                    trackingCode = trackingCode,
                    senderCardRaw = senderCardRaw,
                    senderOwnerName = senderOwnerName,
                    receiptUri = receiptUri
                )
            ) {
                is RepoResult.Success -> {
                    emitMessage("درخواست واریز با وضعیت «در انتظار تایید» ثبت و برای بررسی ارسال شد")
                    onSuccess()
                }
                is RepoResult.Error -> emitMessage(res.message)
            }
        }
    }

    // --- Withdrawal ---

    fun submitWithdrawal(
        amountRaw: String,
        destinationCardRaw: String,
        destinationIbanRaw: String,
        ownerName: String,
        onSuccess: () -> Unit
    ) {
        val amount = Validators.digitsOnly(amountRaw).toLongOrNull()
        val available = user.value?.withdrawableBalanceToman ?: 0L
        val err = Validators.validateWithdrawAmount(amount, available)
        if (err != null) {
            emitMessage(err)
            return
        }
        viewModelScope.launch {
            when (
                val res = repository.submitWithdrawalRequest(
                    amountToman = amount!!,
                    destinationCardRaw = destinationCardRaw,
                    destinationIbanRaw = destinationIbanRaw,
                    cardHolderName = ownerName
                )
            ) {
                is RepoResult.Success -> {
                    emitMessage("درخواست برداشت وجه ثبت و جهت تایید و صدور مجوز پرداخت ارسال شد")
                    onSuccess()
                }
                is RepoResult.Error -> emitMessage(res.message)
            }
        }
    }

    // --- Crash Game ---

    fun updateCrashBetInput(raw: String) {
        _crashState.update { it.copy(betInput = Validators.digitsOnly(raw)) }
    }

    fun scaleCrashBet(multiplier: Double) {
        val current = _crashState.value.betInput.toLongOrNull() ?: 50_000L
        val next = (current * multiplier).toLong().coerceAtLeast(Validators.MIN_BET_TOMAN)
        _crashState.update { it.copy(betInput = next.toString()) }
    }

    fun setCrashAutoCashoutEnabled(enabled: Boolean) {
        _crashState.update { it.copy(autoCashoutEnabled = enabled) }
    }

    fun updateCrashAutoCashoutInput(raw: String) {
        val normalized = Validators.normalizeDigits(raw).filter { it.isDigit() || it == '.' }
        _crashState.update { it.copy(autoCashoutInput = normalized) }
    }

    fun startCrashRound() {
        if (_crashState.value.phase == CrashPhase.RUNNING) return
        val stake = _crashState.value.betInput.toLongOrNull() ?: 0L
        val seed = repository.prepareCrashRound()
        val autoTarget = if (_crashState.value.autoCashoutEnabled) {
            _crashState.value.autoCashoutInput.toDoubleOrNull()?.takeIf { it >= 1.20 }
        } else null

        viewModelScope.launch {
            when (
                val res = repository.deductBet(
                    type = TransactionType.CRASH_BET,
                    title = "شرط بازی انفجار",
                    stakeToman = stake,
                    referenceCode = seed.roundCode
                )
            ) {
                is RepoResult.Error -> {
                    emitMessage(res.message)
                }
                is RepoResult.Success -> {
                    emitMessage("${Validators.formatToman(stake)} تومان کسر شد — شروع از 1.20x")
                    runCrashAnimationLoop(seed, stake, res.data, autoTarget)
                }
            }
        }
    }

    private fun runCrashAnimationLoop(
        seed: CrashRoundSeed,
        stake: Long,
        bucket: WalletBucket,
        autoTarget: Double?
    ) {
        crashLoopJob?.cancel()
        val points = mutableListOf(0f to 1.20f)
        _crashState.update {
            it.copy(
                phase = CrashPhase.RUNNING,
                currentMultiplier = 1.20,
                elapsedSeconds = 0f,
                curvePoints = points.toList(),
                activeStakeToman = stake,
                activeBucket = bucket,
                lastSeed = seed,
                lastPayoutToman = 0L,
                lastCashoutMultiplier = null,
                lastMessage = null
            )
        }

        crashLoopJob = viewModelScope.launch {
            var elapsed = 0f
            var currentMult = 1.20
            val stepMs = 45L
            val stepSec = stepMs / 1000f
            var settled = false

            while (isActive && !settled) {
                delay(stepMs)
                elapsed += stepSec
                currentMult = 1.20 * exp(0.165 * elapsed)
                val roundedMult = floor(currentMult * 100.0) / 100.0

                if (autoTarget != null && roundedMult >= autoTarget && autoTarget <= seed.crashMultiplier) {
                    settled = true
                    points.add(elapsed to autoTarget.toFloat())
                    val payout = (stake * autoTarget).toLong()
                    repository.recordCrashRound(seed, stake, autoTarget, bucket)
                    _crashState.update {
                        it.copy(
                            phase = CrashPhase.CASHED_OUT,
                            currentMultiplier = autoTarget,
                            elapsedSeconds = elapsed,
                            curvePoints = points.toList(),
                            lastPayoutToman = payout,
                            lastCashoutMultiplier = autoTarget,
                            lastMessage = "برداشت خودکار روی ${Validators.formatMultiplier(autoTarget)} — سود +${Validators.formatToman(payout - stake)} تومان"
                        )
                    }
                    emitMessage("برداشت خودکار موفق: +${Validators.formatToman(payout)} تومان")
                    break
                }

                if (roundedMult >= seed.crashMultiplier) {
                    settled = true
                    points.add(elapsed to seed.crashMultiplier.toFloat())
                    repository.recordCrashRound(seed, stake, null, bucket)
                    _crashState.update {
                        it.copy(
                            phase = CrashPhase.CRASHED,
                            currentMultiplier = seed.crashMultiplier,
                            elapsedSeconds = elapsed,
                            curvePoints = points.toList(),
                            lastPayoutToman = 0L,
                            lastCashoutMultiplier = null,
                            lastMessage = "ضریب در ${Validators.formatMultiplier(seed.crashMultiplier)} متوقف شد"
                        )
                    }
                    break
                }

                points.add(elapsed to roundedMult.toFloat())
                _crashState.update {
                    it.copy(
                        currentMultiplier = roundedMult,
                        elapsedSeconds = elapsed,
                        curvePoints = points.toList()
                    )
                }
            }
        }
    }

    fun manualCashout() {
        val state = _crashState.value
        if (state.phase != CrashPhase.RUNNING) return
        val seed = state.lastSeed ?: return
        val cashoutMult = state.currentMultiplier.coerceAtMost(seed.crashMultiplier)
        val stake = state.activeStakeToman
        val bucket = state.activeBucket

        crashLoopJob?.cancel()
        viewModelScope.launch {
            val payout = (stake * cashoutMult).toLong()
            repository.recordCrashRound(seed, stake, cashoutMult, bucket)
            _crashState.update {
                it.copy(
                    phase = CrashPhase.CASHED_OUT,
                    currentMultiplier = cashoutMult,
                    lastPayoutToman = payout,
                    lastCashoutMultiplier = cashoutMult,
                    lastMessage = "برداشت موفق روی ${Validators.formatMultiplier(cashoutMult)} — دریافت ${Validators.formatToman(payout)} تومان"
                )
            }
            emitMessage("برداشت انجام شد: +${Validators.formatToman(payout)} تومان")
        }
    }

    // --- Mines Game (5x5 Grid) ---

    fun updateMinesBet(raw: String) {
        _minesState.update { it.copy(betInput = Validators.digitsOnly(raw)) }
    }

    fun scaleMinesBet(factor: Double) {
        val current = _minesState.value.betInput.toLongOrNull() ?: 50_000L
        val next = (current * factor).toLong().coerceAtLeast(Validators.MIN_BET_TOMAN)
        _minesState.update { it.copy(betInput = next.toString()) }
    }

    fun selectMinesCount(count: Int) {
        if (_minesState.value.isActive) return
        val nextPreview = computeMinesMultiplier(1, count)
        _minesState.update { it.copy(minesCount = count, nextMultiplier = nextPreview) }
    }

    fun startMinesGame() {
        val state = _minesState.value
        if (state.isActive) return
        val stake = state.betInput.toLongOrNull() ?: 0L
        viewModelScope.launch {
            when (
                val res = repository.deductBet(
                    type = TransactionType.MINES_BET,
                    title = "شرط بازی مین‌ها (${state.minesCount} مین)",
                    stakeToman = stake
                )
            ) {
                is RepoResult.Error -> emitMessage(res.message)
                is RepoResult.Success -> {
                    val mines = (0 until 25).shuffled().take(state.minesCount).toSet()
                    _minesState.update {
                        it.copy(
                            isActive = true,
                            activeStakeToman = stake,
                            activeBucket = res.data,
                            mineIndices = mines,
                            revealedSafeIndices = emptySet(),
                            hitMineIndex = null,
                            currentMultiplier = 1.0,
                            nextMultiplier = computeMinesMultiplier(1, state.minesCount),
                            lastResultMessage = "خانه‌های الماس را پیدا کنید و هر زمان خواستید برداشت نمایید.",
                            didLastWin = false
                        )
                    }
                }
            }
        }
    }

    fun revealMinesTile(index: Int) {
        val state = _minesState.value
        if (!state.isActive || index in state.revealedSafeIndices) return
        if (index in state.mineIndices) {
            _minesState.update {
                it.copy(
                    isActive = false,
                    hitMineIndex = index,
                    lastResultMessage = "روی مین رفتید! دور به پایان رسید.",
                    didLastWin = false
                )
            }
            emitMessage("مین منفجر شد!")
            return
        }
        val nextRevealed = state.revealedSafeIndices + index
        val nextMult = computeMinesMultiplier(nextRevealed.size, state.minesCount)
        val upcomingMult = computeMinesMultiplier(nextRevealed.size + 1, state.minesCount)
        _minesState.update {
            it.copy(
                revealedSafeIndices = nextRevealed,
                currentMultiplier = nextMult,
                nextMultiplier = upcomingMult,
                lastResultMessage = "عالی! ضریب فعلی: ${Validators.formatMultiplier(nextMult)} • خانه بعدی: ${Validators.formatMultiplier(upcomingMult)}"
            )
        }
        if (nextRevealed.size >= 25 - state.minesCount) {
            cashoutMinesGame()
        }
    }

    fun cashoutMinesGame() {
        val state = _minesState.value
        if (!state.isActive || state.revealedSafeIndices.isEmpty()) return
        val payout = (state.activeStakeToman * state.currentMultiplier).toLong()
        val mult = state.currentMultiplier
        val bucket = state.activeBucket
        viewModelScope.launch {
            repository.creditWin(
                type = TransactionType.MINES_WIN,
                title = "برداشت بازی مین‌ها (${Validators.formatMultiplier(mult)})",
                payoutToman = payout,
                bucket = bucket
            )
            _minesState.update {
                it.copy(
                    isActive = false,
                    hitMineIndex = -1,
                    lastResultMessage = "برداشت موفق! ${Validators.formatToman(payout)} تومان به حساب اضافه شد.",
                    didLastWin = true
                )
            }
            emitMessage("برداشت مین‌ها: +${Validators.formatToman(payout)} تومان")
        }
    }

    private fun computeMinesMultiplier(safePicked: Int, minesCount: Int): Double {
        if (safePicked <= 0) return 1.0
        if (safePicked > 25 - minesCount) return 1.0
        var prob = 1.0
        for (i in 0 until safePicked) {
            prob *= (25 - minesCount - i).toDouble() / (25 - i).toDouble()
        }
        return floor((0.96 / prob) * 100.0) / 100.0
    }

    // --- Plinko Game (Multi-ball smooth animation) ---

    fun updatePlinkoBet(raw: String) {
        _plinkoState.update { it.copy(betInput = Validators.digitsOnly(raw)) }
    }

    fun scalePlinkoBet(factor: Double) {
        val current = _plinkoState.value.betInput.toLongOrNull() ?: 50_000L
        val next = (current * factor).toLong().coerceAtLeast(Validators.MIN_BET_TOMAN)
        _plinkoState.update { it.copy(betInput = next.toString()) }
    }

    fun selectPlinkoRisk(risk: PlinkoRisk) {
        if (_plinkoState.value.isDropping) return
        _plinkoState.update { it.copy(risk = risk, lastHitBucketIndex = null) }
    }

    fun dropPlinkoBall() {
        val state = _plinkoState.value
        if (state.activeDrops.size >= 5) return
        val stake = state.betInput.toLongOrNull() ?: 0L
        val risk = state.risk
        viewModelScope.launch {
            when (
                val res = repository.deductBet(
                    type = TransactionType.PLINKO_BET,
                    title = "شرط بازی پلینکو (ریسک ${risk.labelFa})",
                    stakeToman = stake
                )
            ) {
                is RepoResult.Error -> emitMessage(res.message)
                is RepoResult.Success -> {
                    val usedBucket = res.data
                    val rows = 8
                    val path = List(rows) { if (Random.nextBoolean()) 1 else 0 }
                    val targetIdx = path.sum().coerceIn(0, risk.multipliers.lastIndex)
                    val mult = risk.multipliers[targetIdx]
                    val payout = (stake * mult).toLong()
                    val dropId = ++dropSequenceId
                    val initialDrop = PlinkoDrop(dropId, path, 0f, targetIdx, mult, payout)

                    _plinkoState.update { cur ->
                        cur.copy(activeDrops = cur.activeDrops + initialDrop)
                    }

                    viewModelScope.launch {
                        val steps = 36
                        for (i in 1..steps) {
                            delay(28L)
                            val prog = i.toFloat() / steps.toFloat()
                            _plinkoState.update { current ->
                                current.copy(
                                    activeDrops = current.activeDrops.map { d ->
                                        if (d.id == dropId) d.copy(progress = prog) else d
                                    }
                                )
                            }
                        }
                        if (payout > 0L) {
                            repository.creditWin(
                                type = TransactionType.PLINKO_WIN,
                                title = "جایزه پلینکو (${Validators.formatMultiplier(mult)})",
                                payoutToman = payout,
                                bucket = usedBucket
                            )
                        }
                        _plinkoState.update { current ->
                            current.copy(
                                activeDrops = current.activeDrops.filterNot { it.id == dropId },
                                lastHitBucketIndex = targetIdx,
                                recentMultipliers = (listOf(mult) + current.recentMultipliers).take(10),
                                lastResultMessage = "ضریب فرود: ${Validators.formatMultiplier(mult)} — دریافت ${Validators.formatToman(payout)} تومان"
                            )
                        }
                        emitMessage("پلینکو ${Validators.formatMultiplier(mult)}: +${Validators.formatToman(payout)} تومان")
                    }
                }
            }
        }
    }

    // --- Slots (Sweet Bonanza & Gates of Olympus) ---

    private val sweetBonanzaSymbols = listOf("🍭", "🍓", "🍇", "🍑", "💎", "❤️", "⭐")
    private val olympusSymbols = listOf("⚡", "👑", "🏛️", "💎", "🔮", "🏆", "💍")

    fun openSlotGame(type: SlotGameType) {
        val pool = if (type == SlotGameType.SWEET_BONANZA) sweetBonanzaSymbols else olympusSymbols
        _slotState.update {
            it.copy(
                activeGame = type,
                gridSymbols = List(15) { pool.random() },
                lastMultiplier = 0.0,
                lastWinToman = 0L,
                lastResultMessage = null
            )
        }
    }

    fun closeSlotGame() {
        slotJob?.cancel()
        _slotState.update { it.copy(activeGame = null, isSpinning = false) }
    }

    fun updateSlotBet(raw: String) {
        _slotState.update { it.copy(betInput = Validators.digitsOnly(raw)) }
    }

    fun spinSlot() {
        val state = _slotState.value
        val game = state.activeGame ?: return
        if (state.isSpinning) return
        val stake = state.betInput.toLongOrNull() ?: 0L
        val pool = if (game == SlotGameType.SWEET_BONANZA) sweetBonanzaSymbols else olympusSymbols

        viewModelScope.launch {
            when (
                val res = repository.deductBet(
                    type = TransactionType.SLOT_BET,
                    title = "چرخش اسلات ${game.titleEn}",
                    stakeToman = stake
                )
            ) {
                is RepoResult.Error -> emitMessage(res.message)
                is RepoResult.Success -> {
                    val usedBucket = res.data
                    slotJob?.cancel()
                    slotJob = viewModelScope.launch {
                        _slotState.update { it.copy(isSpinning = true, lastResultMessage = null) }
                        repeat(10) {
                            delay(85L)
                            _slotState.update { cur -> cur.copy(gridSymbols = List(15) { pool.random() }) }
                        }
                        val finalGrid = List(15) { pool.random() }
                        val maxMatch = finalGrid.groupingBy { it }.eachCount().values.maxOrNull() ?: 1
                        val mult = when {
                            maxMatch >= 6 -> listOf(8.0, 12.0, 25.0).random()
                            maxMatch == 5 -> listOf(3.2, 4.5, 6.0).random()
                            maxMatch == 4 -> listOf(1.6, 2.2, 2.8).random()
                            maxMatch == 3 && Random.nextFloat() < 0.45f -> 0.8
                            else -> 0.0
                        }
                        val payout = (stake * mult).toLong()
                        if (payout > 0L) {
                            repository.creditWin(
                                type = TransactionType.SLOT_WIN,
                                title = "برد اسلات ${game.titleEn} (${Validators.formatMultiplier(mult)})",
                                payoutToman = payout,
                                bucket = usedBucket
                            )
                        }
                        _slotState.update {
                            it.copy(
                                isSpinning = false,
                                gridSymbols = finalGrid,
                                lastMultiplier = mult,
                                lastWinToman = payout,
                                lastResultMessage = if (payout > 0L) {
                                    "تبریک! ${Validators.formatMultiplier(mult)} — جایزه ${Validators.formatToman(payout)} تومان"
                                } else {
                                    "این دور بدون جایزه بود — دوباره امتحان کنید!"
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // --- Football Predictions ---

    private fun startSportsPolling() {
        sportsPollingJob?.cancel()
        sportsPollingJob = viewModelScope.launch {
            refreshMatches(showLoader = true)
            while (isActive) {
                delay(12_000L)
                refreshMatches(showLoader = false)
            }
        }
    }

    fun refreshMatches(showLoader: Boolean = true) {
        viewModelScope.launch {
            if (showLoader) {
                _footballState.update { it.copy(isLoading = true) }
            }
            val matches = repository.fetchMatches()
            _footballState.update { current ->
                val keptSelection = current.selectedMatchId?.takeIf { id ->
                    matches.any { it.id == id }
                } ?: matches.firstOrNull()?.id
                current.copy(
                    matches = matches,
                    isLoading = false,
                    selectedMatchId = keptSelection
                )
            }
        }
    }

    fun selectFootballMatch(matchId: String) {
        _footballState.update { it.copy(selectedMatchId = matchId) }
    }

    fun updateFootballForm(transform: (FootballPredictionForm) -> FootballPredictionForm) {
        _footballState.update { it.copy(form = transform(it.form)) }
    }

    fun updateFootballStakeInput(raw: String) {
        _footballState.update { it.copy(stakeInput = Validators.digitsOnly(raw)) }
    }

    fun submitFootballPrediction() {
        val state = _footballState.value
        val match = state.selectedMatch ?: run {
            emitMessage("ابتدا یک مسابقه را انتخاب کنید")
            return
        }
        val stake = state.stakeInput.toLongOrNull() ?: 0L
        viewModelScope.launch {
            when (val res = repository.submitFootballPrediction(match, state.form, stake)) {
                is RepoResult.Success -> emitMessage("پیش‌بینی ثبت و ${Validators.formatToman(stake)} تومان از موجودی کسر شد")
                is RepoResult.Error -> emitMessage(res.message)
            }
        }
    }

    fun sendSupportMessage(
        subject: String,
        messageBody: String,
        onSuccess: () -> Unit
    ) {
        if (_isSendingSupport.value) return
        viewModelScope.launch {
            _isSendingSupport.value = true
            when (val res = repository.submitSupportMessage(subject, messageBody)) {
                is RepoResult.Success -> {
                    emitMessage("پیام پشتیبانی با شماره #${res.data} با موفقیت ارسال شد")
                    onSuccess()
                }
                is RepoResult.Error -> emitMessage(res.message)
            }
            _isSendingSupport.value = false
        }
    }

    fun logout() {
        crashLoopJob?.cancel()
        slotJob?.cancel()
        viewModelScope.launch {
            repository.logoutAndReset()
            _currentDestination.value = AppDestination.HOME
            _selectedGamesTab.value = GamesTab.MINES
            _crashState.value = CrashUiState()
            _minesState.value = MinesUiState()
            _plinkoState.value = PlinkoUiState()
            _slotState.value = SlotUiState()
            _authState.value = AuthUiState()
            emitMessage("از حساب کاربری خارج شدید")
        }
    }

    override fun onCleared() {
        super.onCleared()
        crashLoopJob?.cancel()
        slotJob?.cancel()
        sportsPollingJob?.cancel()
        telegramApprovalPollingJob?.cancel()
    }

    class Factory(private val repository: CrashboomRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CrashboomViewModel(repository) as T
        }
    }
}
