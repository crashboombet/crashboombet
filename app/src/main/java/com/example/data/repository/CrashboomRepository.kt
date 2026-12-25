package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.local.CrashRoundEntity
import com.example.data.local.FootballPredictionEntity
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.model.BankInquiryResult
import com.example.data.model.FootballMatch
import com.example.data.model.FootballPredictionForm
import com.example.data.model.RegistrationInput
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.data.model.WalletBucket
import com.example.data.remote.BankIdentityService
import com.example.data.remote.CrashEngineService
import com.example.data.remote.CrashRoundSeed
import com.example.data.remote.SportsApiService
import com.example.data.remote.TelegramBotService
import com.example.data.remote.TelegramCallbackAction
import com.example.util.Validators
import kotlinx.coroutines.flow.Flow
import java.util.Locale

sealed class RepoResult<out T> {
    data class Success<T>(val data: T) : RepoResult<T>()
    data class Error(val message: String) : RepoResult<Nothing>()
}

class CrashboomRepository(
    private val database: AppDatabase,
    private val telegramBotService: TelegramBotService,
    private val sportsApiService: SportsApiService,
    private val bankIdentityService: BankIdentityService,
    private val crashEngineService: CrashEngineService
) {
    companion object {
        const val INITIAL_DEMO_CREDIT_TOMAN = 1_000_000L
    }

    private val userDao = database.userDao()
    private val txDao = database.walletTransactionDao()
    private val crashDao = database.crashRoundDao()
    private val predictionDao = database.footballPredictionDao()

    val userFlow: Flow<UserEntity?> = userDao.observeUser()
    val transactionsFlow: Flow<List<WalletTransactionEntity>> = txDao.observeAllTransactions()
    val crashRoundsFlow: Flow<List<CrashRoundEntity>> = crashDao.observeRecentRounds()
    val predictionsFlow: Flow<List<FootballPredictionEntity>> = predictionDao.observeAllPredictions()

    suspend fun registerUser(input: RegistrationInput): RepoResult<Unit> {
        val cleanFirst = input.firstName.trim()
        val cleanLast = input.lastName.trim()
        val cleanPhone = Validators.digitsOnly(input.phone)
        val cleanNationalId = Validators.digitsOnly(input.nationalId)
        val cleanEmail = input.email.trim()
        val cleanBirth = Validators.normalizeDigits(input.birthDate.trim()).replace('-', '/')

        if (cleanFirst.length < 2) {
            return RepoResult.Error("لطفاً نام خود را به درستی وارد کنید")
        }
        if (cleanLast.length < 2) {
            return RepoResult.Error("لطفاً نام خانوادگی خود را به درستی وارد کنید")
        }
        if (!Validators.isValidIranianPhone(cleanPhone)) {
            return RepoResult.Error("شماره تلفن همراه معتبر نیست (مثال: 09123456789)")
        }
        if (!Validators.isValidIranianNationalId(cleanNationalId)) {
            return RepoResult.Error("کد ملی ۱۰ رقمی وارد شده نامعتبر است")
        }
        if (!Validators.isValidEmail(cleanEmail)) {
            return RepoResult.Error("آدرس ایمیل وارد شده معتبر نیست")
        }
        val (birthOk, birthErr) = Validators.validateBirthDate(cleanBirth)
        if (!birthOk) {
            return RepoResult.Error(birthErr ?: "تاریخ تولد نامعتبر است")
        }

        val fullName = "$cleanFirst $cleanLast"
        val user = UserEntity(
            id = 1,
            firstName = cleanFirst,
            lastName = cleanLast,
            fullName = fullName,
            phone = cleanPhone,
            nationalId = cleanNationalId,
            email = cleanEmail,
            birthDate = cleanBirth,
            isBankVerified = false,
            withdrawableBalanceToman = 0L,
            demoBalanceToman = INITIAL_DEMO_CREDIT_TOMAN,
            activeWalletBucket = WalletBucket.DEMO.name,
            hasSeenWelcomePopup = false,
            registeredAt = System.currentTimeMillis()
        )

        database.withTransaction {
            userDao.upsertUser(user)
            txDao.insert(
                WalletTransactionEntity(
                    type = TransactionType.DEMO_WELCOME.name,
                    amountToman = INITIAL_DEMO_CREDIT_TOMAN,
                    status = TransactionStatus.COMPLETED.name,
                    walletBucket = WalletBucket.DEMO.name,
                    title = "فعال‌سازی موجودی مجازی آزمایشی (غیرقابل برداشت)",
                    referenceCode = "TEST-${System.currentTimeMillis().toString().takeLast(6)}",
                    balanceAfterToman = INITIAL_DEMO_CREDIT_TOMAN
                )
            )
        }

        return RepoResult.Success(Unit)
    }

    suspend fun markWelcomePopupSeen() {
        userDao.markWelcomePopupSeen()
    }

    suspend fun setActiveWalletBucket(bucket: WalletBucket) {
        userDao.updateActiveBucket(bucket.name)
    }

    suspend fun verifyBankCardOwner(
        cardNumberRaw: String,
        ownerFullName: String
    ): RepoResult<BankInquiryResult> {
        val user = userDao.getUserOnce()
            ?: return RepoResult.Error("حساب کاربری یافت نشد")
        val digits = Validators.digitsOnly(cardNumberRaw)
        if (!Validators.isValidCardNumber(digits)) {
            return RepoResult.Error("شماره کارت ۱۶ رقمی وارد شده نامعتبر است")
        }
        if (ownerFullName.trim().length < 4) {
            return RepoResult.Error("نام و نام خانوادگی صاحب کارت را کامل وارد کنید")
        }
        val result = bankIdentityService.inquireAndMatchCardOwner(
            cardNumberRaw = digits,
            enteredCardOwner = ownerFullName,
            registeredFullName = user.fullName
        )
        if (result.isMatched) {
            userDao.updateUser(
                user.copy(
                    isBankVerified = true,
                    verifiedCardNumber = Validators.formatCardNumberInput(digits),
                    verifiedCardOwner = result.inquiredOwnerName
                )
            )
        }
        telegramBotService.notifyAccountVerificationRequest(
            user = user,
            maskedCard = result.cardNumberMasked,
            enteredOwner = ownerFullName.trim(),
            bankName = result.bankName,
            isAutoMatched = result.isMatched
        )
        return RepoResult.Success(result)
    }

    suspend fun submitSupportMessage(
        subject: String,
        messageBody: String
    ): RepoResult<Long> {
        val cleanMessage = messageBody.trim()
        if (cleanMessage.length < 5) {
            return RepoResult.Error("لطفاً متن پیام پشتیبانی را وارد کنید (حداقل ۵ کاراکتر)")
        }
        val user = userDao.getUserOnce()
            ?: return RepoResult.Error("حساب کاربری یافت نشد")
        val ticketId = System.currentTimeMillis() % 1_000_000L
        if (!telegramBotService.canSend()) {
            return RepoResult.Error("در حال حاضر امکان ارسال مستقیم پیام پشتیبانی برقرار نیست.")
        }
        val sentMessageId = telegramBotService.notifySupportMessage(
            user = user,
            ticketId = ticketId,
            subject = subject.trim(),
            messageBody = cleanMessage
        )
        return if (sentMessageId != null) {
            RepoResult.Success(ticketId)
        } else {
            RepoResult.Error("ارسال پیام پشتیبانی ناموفق بود. اتصال اینترنت خود را بررسی کنید و دوباره تلاش کنید.")
        }
    }

    suspend fun submitCardToCardDeposit(
        amountToman: Long,
        trackingCode: String,
        senderCardRaw: String,
        senderOwnerName: String,
        receiptUri: String
    ): RepoResult<Long> {
        val amountErr = Validators.validateDepositAmount(amountToman)
        if (amountErr != null) return RepoResult.Error(amountErr)
        val cleanTracking = trackingCode.trim()
        if (cleanTracking.length < 4) {
            return RepoResult.Error("کد پیگیری یا شماره رسید بانکی را وارد کنید")
        }

        val user = userDao.getUserOnce()
            ?: return RepoResult.Error("حساب کاربری یافت نشد")

        val cardDigits = Validators.digitsOnly(senderCardRaw)
        val ownerToCheck = senderOwnerName.trim().ifBlank { user.verifiedCardOwner }
        if (!Validators.namesMatch(user.fullName, ownerToCheck)) {
            return RepoResult.Error("نام صاحب کارت مبدا با نام ثبت‌نام‌شده (${user.fullName}) مطابقت ندارد")
        }
        if (cardDigits.isNotEmpty() && cardDigits.length != 16) {
            return RepoResult.Error("شماره کارت مبدا باید ۱۶ رقم باشد")
        }

        val last4 = if (cardDigits.length == 16) cardDigits.takeLast(4) else user.verifiedCardNumber.takeLast(4)
        val txId = txDao.insert(
            WalletTransactionEntity(
                type = TransactionType.DEPOSIT_CARD.name,
                amountToman = amountToman,
                status = TransactionStatus.PENDING.name,
                walletBucket = WalletBucket.WITHDRAWABLE.name,
                title = "واریز کارت‌به‌کارت (${Validators.formatToman(amountToman)} تومان)",
                referenceCode = cleanTracking,
                receiptUri = receiptUri,
                cardHolderName = ownerToCheck,
                senderCardLast4 = last4,
                balanceAfterToman = user.withdrawableBalanceToman
            )
        )

        // Immediate silent notification to new Telegram bot with inline approval glass buttons
        telegramBotService.notifyDepositPendingWithApprovalButtons(
            txId = txId,
            user = user,
            amountToman = amountToman,
            trackingCode = cleanTracking,
            senderOwnerName = ownerToCheck,
            senderCardLast4 = last4,
            hasReceiptImage = receiptUri.isNotBlank()
        )
        return RepoResult.Success(txId)
    }

    /**
     * Submits a withdrawal payout request (strict minimum 8,000,000 تومان).
     * Immediately reserves the amount from withdrawableBalanceToman (never demoBalanceToman),
     * saves status PENDING, and sends Telegram admin message with inline approval buttons.
     */
    suspend fun submitWithdrawalRequest(
        amountToman: Long,
        destinationCardRaw: String,
        destinationIbanRaw: String,
        cardHolderName: String
    ): RepoResult<Long> {
        val user = userDao.getUserOnce()
            ?: return RepoResult.Error("حساب کاربری یافت نشد")

        val amountErr = Validators.validateWithdrawAmount(amountToman, user.withdrawableBalanceToman)
        if (amountErr != null) return RepoResult.Error(amountErr)

        val cardDigits = Validators.digitsOnly(destinationCardRaw)
        if (!Validators.isValidCardNumber(cardDigits)) {
            return RepoResult.Error("شماره کارت ۱۶ رقمی مقصد نامعتبر است")
        }

        val cleanOwner = cardHolderName.trim().ifBlank { user.verifiedCardOwner }
        if (!Validators.namesMatch(user.fullName, cleanOwner)) {
            return RepoResult.Error("نام صاحب حساب مقصد باید با نام ثبت‌نام‌شده (${user.fullName}) مطابقت داشته باشد")
        }

        val cleanIban = destinationIbanRaw.trim().uppercase()
        if (cleanIban.isNotEmpty() && !Regex("^IR\\d{24}$").matches(cleanIban)) {
            return RepoResult.Error("فرمت شماره شبا نامعتبر است (مثال: IR + ۲۴ رقم)")
        }

        val formattedCard = Validators.formatCardNumberInput(cardDigits)
        val txId = database.withTransaction {
            val freshUser = userDao.getUserOnce()
                ?: return@withTransaction -1L
            if (freshUser.withdrawableBalanceToman < amountToman) {
                return@withTransaction -2L
            }
            val newWithdrawable = freshUser.withdrawableBalanceToman - amountToman
            userDao.updateBalances(freshUser.demoBalanceToman, newWithdrawable)
            txDao.insert(
                WalletTransactionEntity(
                    type = TransactionType.WITHDRAW.name,
                    amountToman = -amountToman,
                    status = TransactionStatus.PENDING.name,
                    walletBucket = WalletBucket.WITHDRAWABLE.name,
                    title = "درخواست برداشت وجه (${Validators.formatToman(amountToman)} تومان)",
                    referenceCode = formattedCard.takeLast(4),
                    cardHolderName = cleanOwner,
                    senderCardLast4 = formattedCard.takeLast(4),
                    balanceAfterToman = newWithdrawable
                )
            )
        }

        if (txId == -1L) return RepoResult.Error("حساب کاربری یافت نشد")
        if (txId == -2L) return RepoResult.Error("موجودی قابل برداشت کافی نیست")

        // Silent Telegram alert with inline glass approval buttons
        telegramBotService.notifyWithdrawalPendingWithApprovalButtons(
            txId = txId,
            user = user,
            amountToman = amountToman,
            destinationCard = formattedCard,
            destinationIban = cleanIban,
            cardHolderName = cleanOwner
        )
        return RepoResult.Success(txId)
    }

    private var telegramUpdateOffset: Long = 0L

    /**
     * Listens for Telegram admin inline-button callback clicks pressed directly on
     * the admin's personal DM message (8021865374) for account verification,
     * card-to-card deposits, withdrawal payout authorizations, and support tickets.
     */
    suspend fun processTelegramApprovalCallbacks(): List<String> {
        if (!telegramBotService.canSend()) return emptyList()
        val (nextOffset, events) = telegramBotService.pollAdminApprovalCallbacks(telegramUpdateOffset)
        telegramUpdateOffset = nextOffset
        if (events.isEmpty()) return emptyList()

        val uiMessages = mutableListOf<String>()
        for (event in events) {
            val outcome = when (event.action) {
                TelegramCallbackAction.APPROVE_ACCOUNT -> {
                    database.withTransaction {
                        val user = userDao.getUserOnce()
                            ?: return@withTransaction Triple(false, "کاربر یافت نشد", null)
                        val keepOrVerifyBank = user.isBankVerified || user.verifiedCardNumber.isNotBlank()
                        userDao.updateAccountApprovalStatus("APPROVED", keepOrVerifyBank)
                        Triple(
                            true,
                            "✅ حساب کاربری ${user.fullName} تایید شد",
                            "حساب کاربری شما توسط مدیریت تایید شد!"
                        )
                    }
                }
                TelegramCallbackAction.REJECT_ACCOUNT -> {
                    database.withTransaction {
                        val user = userDao.getUserOnce()
                            ?: return@withTransaction Triple(false, "کاربر یافت نشد", null)
                        userDao.updateAccountApprovalStatus("REJECTED", false)
                        Triple(
                            true,
                            "❌ حساب کاربری ${user.fullName} رد شد",
                            "درخواست تایید حساب کاربری رد شد؛ لطفاً اطلاعات خود را با پشتیبانی بررسی کنید."
                        )
                    }
                }
                TelegramCallbackAction.RESOLVE_SUPPORT -> {
                    Triple(
                        true,
                        "✅ تیکت پشتیبانی #${event.targetId} تایید و رسیدگی شد",
                        "پیام پشتیبانی #${event.targetId} بررسی و رسیدگی شد."
                    )
                }
                TelegramCallbackAction.REJECT_SUPPORT -> {
                    Triple(
                        true,
                        "❌ تیکت پشتیبانی #${event.targetId} رد و بسته شد",
                        "درخواست پشتیبانی #${event.targetId} بسته شد."
                    )
                }
                TelegramCallbackAction.APPROVE_DEPOSIT,
                TelegramCallbackAction.REJECT_DEPOSIT,
                TelegramCallbackAction.APPROVE_WITHDRAW,
                TelegramCallbackAction.REJECT_WITHDRAW -> {
                    database.withTransaction {
                        val tx = txDao.getById(event.targetId)
                            ?: return@withTransaction Triple(false, "تراکنش #${event.targetId} یافت نشد", null)
                        if (tx.status != TransactionStatus.PENDING.name) {
                            return@withTransaction Triple(false, "این تراکنش قبلاً بررسی شده است", null)
                        }
                        val user = userDao.getUserOnce()
                            ?: return@withTransaction Triple(false, "کاربر یافت نشد", null)

                        when (event.action) {
                            TelegramCallbackAction.APPROVE_DEPOSIT -> {
                                val newWithdrawable = user.withdrawableBalanceToman + tx.amountToman
                                userDao.updateBalances(user.demoBalanceToman, newWithdrawable)
                                txDao.updateStatus(tx.id, TransactionStatus.APPROVED.name, newWithdrawable)
                                Triple(
                                    true,
                                    "✅ واریز #${tx.id} تایید و ${Validators.formatToman(tx.amountToman)} تومان شارژ شد",
                                    "واریز ${Validators.formatToman(tx.amountToman)} تومان تایید و به موجودی قابل برداشت اضافه شد!"
                                )
                            }
                            TelegramCallbackAction.REJECT_DEPOSIT -> {
                                txDao.updateStatus(tx.id, TransactionStatus.REJECTED.name, user.withdrawableBalanceToman)
                                Triple(
                                    true,
                                    "❌ درخواست واریز #${tx.id} رد شد",
                                    "درخواست واریز ${Validators.formatToman(tx.amountToman)} تومان رد شد."
                                )
                            }
                            TelegramCallbackAction.APPROVE_WITHDRAW -> {
                                val absAmount = kotlin.math.abs(tx.amountToman)
                                txDao.updateStatus(tx.id, TransactionStatus.APPROVED.name, user.withdrawableBalanceToman)
                                Triple(
                                    true,
                                    "✅ برداشت #${tx.id} (${Validators.formatToman(absAmount)} تومان) تایید شد و مجوز پرداخت صادر گردید",
                                    "درخواست برداشت ${Validators.formatToman(absAmount)} تومان تایید و مجوز پرداخت صادر شد!"
                                )
                            }
                            TelegramCallbackAction.REJECT_WITHDRAW -> {
                                val refundAmount = kotlin.math.abs(tx.amountToman)
                                val newWithdrawable = user.withdrawableBalanceToman + refundAmount
                                userDao.updateBalances(user.demoBalanceToman, newWithdrawable)
                                txDao.updateStatus(tx.id, TransactionStatus.REJECTED.name, newWithdrawable)
                                txDao.insert(
                                    WalletTransactionEntity(
                                        type = TransactionType.WITHDRAW_REFUND.name,
                                        amountToman = refundAmount,
                                        status = TransactionStatus.COMPLETED.name,
                                        walletBucket = WalletBucket.WITHDRAWABLE.name,
                                        title = "بازگشت وجه درخواست برداشت ردشده (#${tx.id})",
                                        referenceCode = "REF-${tx.id}",
                                        balanceAfterToman = newWithdrawable
                                    )
                                )
                                Triple(
                                    true,
                                    "❌ برداشت #${tx.id} رد شد و ${Validators.formatToman(refundAmount)} تومان به موجودی کاربر بازگشت",
                                    "درخواست برداشت ${Validators.formatToman(refundAmount)} تومان رد شد و مبلغ به موجودی قابل برداشت بازگشت."
                                )
                            }
                            else -> Triple(false, "عملیات نامعتبر", null)
                        }
                    }
                }
            }

            val footer = if (outcome.first) outcome.second else "⚠️ ${outcome.second}"
            telegramBotService.acknowledgeAndFinalizeCallback(
                event = event,
                alertText = outcome.second,
                statusFooter = footer
            )
            outcome.third?.let { uiMessages.add(it) }
        }
        return uiMessages
    }

    /**
     * Atomically deducts exact bet amount from the user's currently selected wallet bucket.
     */
    suspend fun deductBet(
        type: TransactionType,
        title: String,
        stakeToman: Long,
        referenceCode: String = ""
    ): RepoResult<WalletBucket> = database.withTransaction {
        if (stakeToman < Validators.MIN_BET_TOMAN) {
            return@withTransaction RepoResult.Error("حداقل مبلغ شرط ${Validators.formatToman(Validators.MIN_BET_TOMAN)} تومان است")
        }
        val user = userDao.getUserOnce()
            ?: return@withTransaction RepoResult.Error("حساب کاربری یافت نشد")
        val bucket = runCatching { WalletBucket.valueOf(user.activeWalletBucket) }.getOrDefault(WalletBucket.DEMO)
        val currentBucketBalance = if (bucket == WalletBucket.WITHDRAWABLE) {
            user.withdrawableBalanceToman
        } else {
            user.demoBalanceToman
        }
        if (currentBucketBalance < stakeToman) {
            val bucketName = bucket.labelFa
            return@withTransaction RepoResult.Error("موجودی $bucketName کافی نیست")
        }
        val newDemo = if (bucket == WalletBucket.DEMO) user.demoBalanceToman - stakeToman else user.demoBalanceToman
        val newReal = if (bucket == WalletBucket.WITHDRAWABLE) user.withdrawableBalanceToman - stakeToman else user.withdrawableBalanceToman
        val balanceAfter = if (bucket == WalletBucket.WITHDRAWABLE) newReal else newDemo

        userDao.updateBalances(newDemo, newReal)
        txDao.insert(
            WalletTransactionEntity(
                type = type.name,
                amountToman = -stakeToman,
                status = TransactionStatus.COMPLETED.name,
                walletBucket = bucket.name,
                title = title,
                referenceCode = referenceCode,
                balanceAfterToman = balanceAfter
            )
        )
        RepoResult.Success(bucket)
    }

    suspend fun creditWin(
        type: TransactionType,
        title: String,
        payoutToman: Long,
        bucket: WalletBucket,
        referenceCode: String = ""
    ): RepoResult<Long> = database.withTransaction {
        if (payoutToman <= 0L) return@withTransaction RepoResult.Success(0L)
        val user = userDao.getUserOnce()
            ?: return@withTransaction RepoResult.Error("حساب کاربری یافت نشد")
        val newDemo = if (bucket == WalletBucket.DEMO) user.demoBalanceToman + payoutToman else user.demoBalanceToman
        val newReal = if (bucket == WalletBucket.WITHDRAWABLE) user.withdrawableBalanceToman + payoutToman else user.withdrawableBalanceToman
        val balanceAfter = if (bucket == WalletBucket.WITHDRAWABLE) newReal else newDemo

        userDao.updateBalances(newDemo, newReal)
        txDao.insert(
            WalletTransactionEntity(
                type = type.name,
                amountToman = payoutToman,
                status = TransactionStatus.COMPLETED.name,
                walletBucket = bucket.name,
                title = title,
                referenceCode = referenceCode,
                balanceAfterToman = balanceAfter
            )
        )
        RepoResult.Success(balanceAfter)
    }

    fun prepareCrashRound(): CrashRoundSeed = crashEngineService.generateNextRound()

    suspend fun recordCrashRound(
        seed: CrashRoundSeed,
        stakeToman: Long,
        cashoutMultiplier: Double?,
        bucket: WalletBucket
    ): RepoResult<Long> {
        val didWin = cashoutMultiplier != null && cashoutMultiplier <= seed.crashMultiplier
        val payout = if (didWin && cashoutMultiplier != null) {
            (stakeToman * cashoutMultiplier).toLong()
        } else {
            0L
        }
        if (didWin && payout > 0L) {
            creditWin(
                type = TransactionType.CRASH_WIN,
                title = "برداشت انفجار روی ${Validators.formatMultiplier(cashoutMultiplier!!)}",
                payoutToman = payout,
                bucket = bucket,
                referenceCode = seed.roundCode
            )
        }
        crashDao.insert(
            CrashRoundEntity(
                roundLabel = seed.roundCode,
                crashMultiplier = seed.crashMultiplier,
                betAmountToman = stakeToman,
                cashoutMultiplier = if (didWin) cashoutMultiplier else null,
                payoutToman = payout,
                didWin = didWin,
                walletBucket = bucket.name
            )
        )
        return RepoResult.Success(payout)
    }

    suspend fun fetchMatches(): List<FootballMatch> = sportsApiService.fetchLiveMatches()

    suspend fun submitFootballPrediction(
        match: FootballMatch,
        form: FootballPredictionForm,
        stakeToman: Long
    ): RepoResult<Unit> = database.withTransaction {
        val deduct = deductBet(
            type = TransactionType.FOOTBALL_BET,
            title = "پیش‌بینی ${match.homeTeam} - ${match.awayTeam}",
            stakeToman = stakeToman,
            referenceCode = match.id
        )
        if (deduct is RepoResult.Error) return@withTransaction deduct
        val usedBucket = (deduct as RepoResult.Success).data
        val odds = String.format(Locale.US, "%.2f", form.toEstimatedOdds(match.baseOdds)).toDouble()
        val potentialPayout = (stakeToman * odds).toLong()

        predictionDao.insert(
            FootballPredictionEntity(
                matchId = match.id,
                matchTitle = "${match.homeTeam} - ${match.awayTeam}",
                league = match.league,
                matchOutcomeLabel = form.matchOutcome.labelFa,
                stakeToman = stakeToman,
                estimatedOdds = odds,
                potentialPayoutToman = potentialPayout,
                firstHalfGoals = form.firstHalfGoals,
                secondHalfGoals = form.secondHalfGoals,
                totalGoals = form.totalGoals,
                yellowCards = form.yellowCards,
                totalCorners = form.totalCorners,
                penalty = form.penalty,
                walletBucket = usedBucket.name,
                status = "ثبت شده"
            )
        )
        RepoResult.Success(Unit)
    }

    suspend fun logoutAndReset() = database.withTransaction {
        userDao.clearUsers()
        txDao.clearAll()
        crashDao.clearAll()
        predictionDao.clearAll()
    }
}
