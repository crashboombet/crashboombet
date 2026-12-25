package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Validators {

    const val MIN_DEPOSIT_TOMAN = 1_500_000L
    const val MAX_DEPOSIT_TOMAN = 3_000_000L
    const val MIN_WITHDRAW_TOMAN = 8_000_000L
    const val MIN_BET_TOMAN = 10_000L
    const val DESTINATION_CARD = "8761-6693-6311-5894"
    const val DESTINATION_OWNER = "هاله قنبری کلجاهی"
    const val DEFAULT_TELEGRAM_ADMIN_USER_ID = "8021865374"

    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val pIdx = persianDigits.indexOf(ch)
            val aIdx = arabicDigits.indexOf(ch)
            when {
                pIdx >= 0 -> sb.append(('0' + pIdx))
                aIdx >= 0 -> sb.append(('0' + aIdx))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun digitsOnly(input: String): String =
        normalizeDigits(input).filter { it.isDigit() }

    fun normalizePersianName(input: String): String {
        return input
            .trim()
            .replace('ي', 'ی')
            .replace('ك', 'ک')
            .replace('\u200C', ' ')
            .replace(Regex("\\s+"), " ")
            .lowercase(Locale.ROOT)
    }

    fun isValidIranianPhone(raw: String): Boolean {
        val phone = digitsOnly(raw)
        return Regex("^09\\d{9}$").matches(phone)
    }

    fun isValidIranianNationalId(raw: String): Boolean {
        val code = digitsOnly(raw)
        if (code.length != 10) return false
        if (code.all { it == code[0] }) return false
        val check = code[9].digitToInt()
        var sum = 0
        for (i in 0 until 9) {
            sum += code[i].digitToInt() * (10 - i)
        }
        val remainder = sum % 11
        return if (remainder < 2) {
            check == remainder
        } else {
            check == (11 - remainder)
        }
    }

    fun isValidEmail(raw: String): Boolean {
        val email = raw.trim()
        return Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(email)
    }

    /**
     * Supports both Jalali (e.g. 1378/05/12) and Gregorian (e.g. 1999/08/03 or 1999-08-03) dates.
     */
    fun validateBirthDate(raw: String): Pair<Boolean, String?> {
        val normalized = normalizeDigits(raw.trim()).replace('-', '/')
        val parts = normalized.split('/')
        if (parts.size != 3) {
            return false to "فرمت تاریخ باید به‌صورت YYYY/MM/DD باشد (مثال: 1378/05/12 یا 1999/08/03)"
        }
        val year = parts[0].toIntOrNull()
        val month = parts[1].toIntOrNull()
        val day = parts[2].toIntOrNull()
        if (year == null || month == null || day == null) {
            return false to "مقادیر تاریخ باید عددی باشند"
        }
        if (month !in 1..12 || day !in 1..31) {
            return false to "ماه یا روز وارد شده معتبر نیست"
        }
        val currentGregorianYear = Calendar.getInstance().get(Calendar.YEAR)
        val currentJalaliYear = currentGregorianYear - 621
        val age = when (year) {
            in 1300..1405 -> currentJalaliYear - year
            in 1920..2026 -> currentGregorianYear - year
            else -> return false to "سال تولد باید بین 1300-1405 (شمسی) یا 1920-2026 (میلادی) باشد"
        }
        return if (age < 18) {
            false to "حداقل سن مجاز برای ثبت‌نام ۱۸ سال است"
        } else {
            true to null
        }
    }

    fun isValidCardNumber(raw: String): Boolean {
        val digits = digitsOnly(raw)
        if (digits.length != 16) return false
        // Standard Luhn checksum validation for Iranian Shetab cards
        var sum = 0
        for (i in 0 until 16) {
            var d = digits[i].digitToInt()
            if (i % 2 == 0) {
                d *= 2
                if (d > 9) d -= 9
            }
            sum += d
        }
        return sum % 10 == 0
    }

    fun formatCardNumberInput(raw: String): String {
        val digits = digitsOnly(raw).take(16)
        return digits.chunked(4).joinToString("-")
    }

    fun validateDepositAmount(amount: Long?): String? {
        if (amount == null || amount <= 0L) return "لطفاً مبلغ واریز را وارد کنید"
        if (amount < MIN_DEPOSIT_TOMAN) {
            return "حداقل مبلغ واریز ${formatToman(MIN_DEPOSIT_TOMAN)} تومان است"
        }
        if (amount > MAX_DEPOSIT_TOMAN) {
            return "حداکثر مبلغ واریز ${formatToman(MAX_DEPOSIT_TOMAN)} تومان است"
        }
        return null
    }

    fun validateWithdrawAmount(amount: Long?, availableWithdrawable: Long): String? {
        if (amount == null || amount <= 0L) return "لطفاً مبلغ برداشت را وارد کنید"
        if (amount < MIN_WITHDRAW_TOMAN) {
            return "حداقل مبلغ مجاز برای برداشت ${formatToman(MIN_WITHDRAW_TOMAN)} تومان است"
        }
        if (amount > availableWithdrawable) {
            return "موجودی قابل برداشت شما کافی نیست (موجودی قابل برداشت: ${formatToman(availableWithdrawable)} تومان)"
        }
        return null
    }

    fun namesMatch(registeredName: String, bankOwnerName: String): Boolean {
        val normA = normalizePersianName(registeredName)
        val normB = normalizePersianName(bankOwnerName)
        if (normA.isEmpty() || normB.isEmpty()) return false
        if (normA == normB) return true
        val tokensA = normA.split(" ").filter { it.length >= 2 }.toSet()
        val tokensB = normB.split(" ").filter { it.length >= 2 }.toSet()
        return tokensA.isNotEmpty() && tokensA == tokensB
    }

    fun formatToman(amount: Long): String {
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = ','
        }
        val df = DecimalFormat("#,###", symbols)
        return df.format(amount)
    }

    fun formatMultiplier(value: Double): String {
        return String.format(Locale.US, "%.2fx", value)
    }

    fun formatTimestamp(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy/MM/dd  HH:mm", Locale.US)
        return sdf.format(Date(millis))
    }

    fun formatTimeShort(millis: Long): String {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.US)
        return sdf.format(Date(millis))
    }

    fun isPlaceholderSecret(value: String): Boolean {
        val trimmed = value.trim()
        return trimmed.isEmpty() ||
            trimmed.startsWith("YOUR_", ignoreCase = true) ||
            trimmed.startsWith("MY_", ignoreCase = true) ||
            trimmed.contains("PLACEHOLDER", ignoreCase = true)
    }
}
