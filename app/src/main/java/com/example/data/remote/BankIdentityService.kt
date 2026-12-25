package com.example.data.remote

import com.example.data.model.BankInquiryResult
import com.example.util.Validators
import kotlinx.coroutines.delay

/**
 * Modular bank card-holder inquiry service.
 * Ready to swap with Shahkar/Zibal/Vandar inquiry endpoints on a backend server.
 */
class BankIdentityService {

    private val iranBankPrefixes = mapOf(
        "603799" to "بانک ملی ایران",
        "589210" to "بانک سپه",
        "603769" to "بانک صادرات ایران",
        "603770" to "بانک کشاورزی",
        "610433" to "بانک ملت",
        "621986" to "بانک سامان",
        "589463" to "بانک رفاه کارگران",
        "502229" to "بانک پاسارگاد",
        "627412" to "بانک اقتصاد نوین",
        "622106" to "بانک پارسیان",
        "636214" to "بانک آینده",
        "504706" to "بانک شهر",
        "606373" to "بانک قرض‌الحسنه مهر ایران",
        "505416" to "بانک گردشگری",
        "627760" to "پست بانک ایران",
        "502908" to "بانک توسعه تعاون",
        "628023" to "بانک مسکن",
        "627353" to "بانک تجارت",
        "627381" to "بانک انصار"
    )

    fun resolveBankName(cardDigits: String): String {
        if (cardDigits.length < 6) return "شبکه شتاب"
        return iranBankPrefixes[cardDigits.take(6)] ?: "بانک عضو شبکه شتاب"
    }

    suspend fun inquireAndMatchCardOwner(
        cardNumberRaw: String,
        enteredCardOwner: String,
        registeredFullName: String
    ): BankInquiryResult {
        delay(650) // Simulate remote inquiry latency
        val digits = Validators.digitsOnly(cardNumberRaw)
        val masked = if (digits.length == 16) {
            "${digits.take(4)}-****-****-${digits.takeLast(4)}"
        } else {
            cardNumberRaw
        }
        val bankName = resolveBankName(digits)
        val trimmedOwner = enteredCardOwner.trim()

        // Match normalized Persian full name against registered identity
        val matched = Validators.namesMatch(registeredFullName, trimmedOwner)
        val message = if (matched) {
            "هویت صاحب کارت ($trimmedOwner - $bankName) با نام ثبت‌نام‌شده شما مطابقت دارد. مجوز واریز کارت‌به‌کارت تایید شد."
        } else {
            "عدم تطابق هویت! نام صاحب کارت «$trimmedOwner» با نام ثبت‌نام‌شده «$registeredFullName» همخوانی ندارد. برای جلوگیری از سوءاستفاده، فقط کارت به نام خودتان مجاز است."
        }

        return BankInquiryResult(
            cardNumberMasked = masked,
            inquiredOwnerName = trimmedOwner,
            registeredUserName = registeredFullName,
            isMatched = matched,
            message = message,
            bankName = bankName
        )
    }
}
