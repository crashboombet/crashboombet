package com.example.data.model

enum class AppDestination(val route: String, val labelFa: String) {
    HOME("home", "خانه"),
    CRASH("crash", "انفجار"),
    GAMES("games", "بازی‌ها"),
    FOOTBALL("football", "فوتبال"),
    WALLET("wallet", "کیف پول"),
    PROFILE("profile", "حساب من")
}

enum class GamesTab {
    MINES,
    PLINKO,
    SLOTS
}

enum class WalletTab {
    DEPOSIT,
    WITHDRAW
}

enum class WalletBucket(val labelFa: String) {
    DEMO("اعتبار آزمایشی"),
    WITHDRAWABLE("قابل برداشت")
}

enum class TransactionType(val labelFa: String) {
    DEPOSIT_CARD("واریز کارت‌به‌کارت"),
    WITHDRAW("برداشت وجه"),
    WITHDRAW_REFUND("بازگشت وجه برداشت ردشده"),
    DEMO_WELCOME("اعتبار مجازی آزمایشی"),
    CRASH_BET("ثبت شرط انفجار"),
    CRASH_WIN("برداشت بازی انفجار"),
    MINES_BET("شرط بازی مین‌ها"),
    MINES_WIN("برداشت بازی مین‌ها"),
    PLINKO_BET("شرط بازی پلینکو"),
    PLINKO_WIN("جایزه بازی پلینکو"),
    SLOT_BET("شرط بازی اسلات"),
    SLOT_WIN("جایزه بازی اسلات"),
    FOOTBALL_BET("پیش‌بینی فوتبال")
}

enum class TransactionStatus(val labelFa: String) {
    PENDING("در انتظار تایید"),
    APPROVED("تایید شده"),
    REJECTED("رد شده"),
    COMPLETED("انجام شده")
}

enum class CrashPhase {
    IDLE,
    RUNNING,
    CASHED_OUT,
    CRASHED
}

enum class MatchOutcome(val labelFa: String) {
    HOME_WIN("برد میزبان"),
    DRAW("مساوی"),
    AWAY_WIN("برد میهمان")
}

enum class PlinkoRisk(val labelFa: String, val multipliers: List<Double>) {
    LOW("کم", listOf(5.6, 2.1, 1.3, 1.1, 0.8, 1.1, 1.3, 2.1, 5.6)),
    MEDIUM("متوسط", listOf(12.0, 3.0, 1.5, 0.9, 0.5, 0.9, 1.5, 3.0, 12.0)),
    HIGH("زیاد", listOf(25.0, 4.5, 1.8, 0.6, 0.3, 0.6, 1.8, 4.5, 25.0))
}

enum class SlotGameType(val id: String, val titleEn: String, val titleFa: String, val subtitle: String) {
    SWEET_BONANZA(
        id = "sweet_bonanza",
        titleEn = "Sweet Bonanza",
        titleFa = "سوئیت بونانزا",
        subtitle = "ضرایب شیرین و انفجار میوه‌ای"
    ),
    GATES_OF_OLYMPUS(
        id = "gates_of_olympus",
        titleEn = "Gates of Olympus",
        titleFa = "دروازه‌های المپ",
        subtitle = "صاعقه طلایی و ضرایب تا ۵۰۰x"
    )
}

data class BankInquiryResult(
    val cardNumberMasked: String,
    val inquiredOwnerName: String,
    val registeredUserName: String,
    val isMatched: Boolean,
    val message: String,
    val bankName: String
)

data class FootballMatch(
    val id: String,
    val league: String,
    val homeTeam: String,
    val awayTeam: String,
    val homeScore: Int,
    val awayScore: Int,
    val minuteLabel: String,
    val isLive: Boolean,
    val cornersSoFar: Int,
    val yellowCardsSoFar: Int,
    val halfTimeScore: String,
    val penaltyAwardedSoFar: Boolean,
    val baseOdds: Double,
    val updatedAtMillis: Long
)

data class FootballPredictionForm(
    val matchOutcome: MatchOutcome = MatchOutcome.HOME_WIN,
    val firstHalfGoals: Int = 1,
    val secondHalfGoals: Int = 1,
    val yellowCards: Int = 4,
    val totalCorners: Int = 9,
    val penalty: Boolean = false
) {
    val totalGoals: Int get() = firstHalfGoals + secondHalfGoals

    fun toEstimatedOdds(baseOdds: Double): Double {
        val outcomeFactor = when (matchOutcome) {
            MatchOutcome.HOME_WIN -> 1.15
            MatchOutcome.DRAW -> 1.55
            MatchOutcome.AWAY_WIN -> 1.32
        }
        val penaltyFactor = if (penalty) 2.25 else 1.08
        val goalVariance = kotlin.math.abs(totalGoals - 2.5) * 0.22
        val cardVariance = kotlin.math.abs(yellowCards - 4.0) * 0.12
        val cornerVariance = kotlin.math.abs(totalCorners - 9.0) * 0.07
        return (baseOdds + goalVariance + cardVariance + cornerVariance) * outcomeFactor * penaltyFactor / 1.35
    }
}

data class RegistrationInput(
    val firstName: String,
    val lastName: String,
    val phone: String,
    val nationalId: String,
    val email: String,
    val birthDate: String
)
