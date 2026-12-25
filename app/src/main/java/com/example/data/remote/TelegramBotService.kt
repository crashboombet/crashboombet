package com.example.data.remote

import com.example.BuildConfig
import com.example.data.local.UserEntity
import com.example.util.Validators
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

enum class TelegramCallbackAction {
    APPROVE_ACCOUNT,
    REJECT_ACCOUNT,
    APPROVE_DEPOSIT,
    REJECT_DEPOSIT,
    APPROVE_WITHDRAW,
    REJECT_WITHDRAW,
    RESOLVE_SUPPORT,
    REJECT_SUPPORT
}

data class TelegramAdminCallbackEvent(
    val updateId: Long,
    val callbackQueryId: String,
    val chatId: Long,
    val messageId: Long,
    val originalText: String,
    val action: TelegramCallbackAction,
    val targetId: Long
)

/**
 * Direct Telegram Bot API client (long-polling, no webhooks) sending strictly the four
 * allowed notifications to the admin's personal Telegram ID (default: 8021865374):
 *  1) Support messages
 *  2) Account verification requests
 *  3) Direct deposit requests
 *  4) Direct withdrawal requests
 *
 * The bot token is loaded exclusively from BuildConfig (configured in AI Studio Secrets).
 * No credentials, tokens, or technical details are ever exposed in the public UI.
 */
class TelegramBotService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    private val botToken: String get() = BuildConfig.TELEGRAM_BOT_TOKEN.trim()

    private val adminChatId: String
        get() {
            val configured = BuildConfig.TELEGRAM_ADMIN_CHAT_ID.trim()
            return if (Validators.isPlaceholderSecret(configured)) {
                Validators.DEFAULT_TELEGRAM_ADMIN_USER_ID
            } else {
                Validators.digitsOnly(configured).ifBlank { configured }
            }
        }

    @Volatile
    private var clearedLegacyUpdatesMode = false

    fun canSend(): Boolean =
        !Validators.isPlaceholderSecret(botToken) && adminChatId.isNotBlank()

    /**
     * 1) Account verification request with inline approve/reject buttons.
     */
    suspend fun notifyAccountVerificationRequest(
        user: UserEntity,
        maskedCard: String,
        enteredOwner: String,
        bankName: String,
        isAutoMatched: Boolean
    ): Long? {
        val matchLabel = if (isAutoMatched) {
            "تطابق نام خودکار: موفق"
        } else {
            "تطابق نام خودکار: نامطابق (نیاز به بررسی)"
        }
        val text = buildString {
            appendLine("🏦 درخواست تایید حساب کاربری و بانکی — CrashboomBet")
            appendLine("━━━━━━━━━━━━━━")
            appendLine("👤 کاربر ثبت‌نامی: ${user.fullName}")
            appendLine("📱 شماره تلفن: ${user.phone}")
            appendLine("🪪 کد ملی: ${user.nationalId}")
            appendLine("📧 ایمیل: ${user.email}")
            appendLine("💳 کارت بانکی: $maskedCard ($bankName)")
            appendLine("📝 نام صاحب کارت واردشده: $enteredOwner")
            appendLine("🔎 $matchLabel")
            append("🕒 زمان: ${Validators.formatTimestamp(System.currentTimeMillis())}")
        }
        val markup = buildInlineDecisionKeyboard(
            approveText = "✅ تایید حساب کاربری",
            approveData = "approve_account:${user.id}",
            rejectText = "❌ رد تایید حساب",
            rejectData = "reject_account:${user.id}"
        )
        return sendMessageSilently(text, markup)
    }

    /**
     * 2) Direct deposit request with inline approve/reject buttons.
     */
    suspend fun notifyDepositPendingWithApprovalButtons(
        txId: Long,
        user: UserEntity,
        amountToman: Long,
        trackingCode: String,
        senderOwnerName: String,
        senderCardLast4: String,
        hasReceiptImage: Boolean
    ): Long? {
        val text = buildString {
            appendLine("💳 درخواست واریز مستقیم (در انتظار تایید)")
            appendLine("━━━━━━━━━━━━━━")
            appendLine("🔖 شناسه تراکنش: #$txId")
            appendLine("👤 کاربر: ${user.fullName}")
            appendLine("📱 شماره تلفن: ${user.phone}")
            appendLine("🪪 کد ملی: ${user.nationalId}")
            appendLine("💰 مبلغ واریز: ${Validators.formatToman(amountToman)} تومان")
            appendLine("🔢 کد پیگیری/رسید: $trackingCode")
            appendLine("🏦 صاحب کارت مبدا: $senderOwnerName")
            if (senderCardLast4.isNotBlank()) {
                appendLine("💳 چهار رقم آخر کارت: ****-$senderCardLast4")
            }
            if (hasReceiptImage) {
                appendLine("🖼 تصویر رسید پیوست شده است")
            }
            appendLine("🎯 مقصد: ${Validators.DESTINATION_CARD} (${Validators.DESTINATION_OWNER})")
            append("🕒 زمان: ${Validators.formatTimestamp(System.currentTimeMillis())}")
        }
        val markup = buildInlineDecisionKeyboard(
            approveText = "✅ تایید واریز و شارژ حساب",
            approveData = "approve_deposit:$txId",
            rejectText = "❌ رد واریز",
            rejectData = "reject_deposit:$txId"
        )
        return sendMessageSilently(text, markup)
    }

    /**
     * 3) Direct withdrawal request with inline approve/reject buttons.
     */
    suspend fun notifyWithdrawalPendingWithApprovalButtons(
        txId: Long,
        user: UserEntity,
        amountToman: Long,
        destinationCard: String,
        destinationIban: String,
        cardHolderName: String
    ): Long? {
        val text = buildString {
            appendLine("💸 درخواست برداشت مستقیم (در انتظار تایید)")
            appendLine("━━━━━━━━━━━━━━")
            appendLine("🔖 شناسه تراکنش: #$txId")
            appendLine("👤 کاربر: ${user.fullName}")
            appendLine("📱 شماره تلفن: ${user.phone}")
            appendLine("🪪 کد ملی: ${user.nationalId}")
            appendLine("📧 ایمیل: ${user.email}")
            appendLine("💰 مبلغ برداشت: ${Validators.formatToman(amountToman)} تومان")
            appendLine("🏦 نام صاحب حساب: $cardHolderName")
            appendLine("💳 شماره کارت مقصد: $destinationCard")
            if (destinationIban.isNotBlank()) {
                appendLine("🏛 شماره شبا: $destinationIban")
            }
            append("🕒 زمان: ${Validators.formatTimestamp(System.currentTimeMillis())}")
        }
        val markup = buildInlineDecisionKeyboard(
            approveText = "✅ تایید برداشت و صدور مجوز پرداخت",
            approveData = "approve_withdraw:$txId",
            rejectText = "❌ رد برداشت و بازگشت وجه",
            rejectData = "reject_withdraw:$txId"
        )
        return sendMessageSilently(text, markup)
    }

    /**
     * 4) Support ticket message with inline approve/reject buttons.
     */
    suspend fun notifySupportMessage(
        user: UserEntity,
        ticketId: Long,
        subject: String,
        messageBody: String
    ): Long? {
        val text = buildString {
            appendLine("🆘 پیام پشتیبانی جدید — CrashboomBet")
            appendLine("━━━━━━━━━━━━━━")
            appendLine("🎫 شماره تیکت: #$ticketId")
            appendLine("👤 کاربر: ${user.fullName}")
            appendLine("📱 شماره تلفن: ${user.phone}")
            appendLine("🪪 کد ملی: ${user.nationalId}")
            appendLine("📧 ایمیل: ${user.email}")
            if (subject.isNotBlank()) {
                appendLine("📌 موضوع: $subject")
            }
            appendLine("💬 پیام:")
            appendLine(messageBody)
            append("🕒 زمان: ${Validators.formatTimestamp(System.currentTimeMillis())}")
        }
        val markup = buildInlineDecisionKeyboard(
            approveText = "✅ تایید و رسیدگی شد",
            approveData = "resolve_support:$ticketId",
            rejectText = "❌ رد درخواست پشتیبانی",
            rejectData = "reject_support:$ticketId"
        )
        return sendMessageSilently(text, markup)
    }

    /**
     * Polls Telegram Bot API `getUpdates` for admin inline-button callback queries
     * pressed directly on the admin's personal message.
     */
    suspend fun pollAdminApprovalCallbacks(offset: Long): Pair<Long, List<TelegramAdminCallbackEvent>> =
        withContext(Dispatchers.IO) {
            if (!canSend()) return@withContext offset to emptyList()
            ensurePollingMode()
            try {
                val url = "https://api.telegram.org/bot$botToken/getUpdates?offset=$offset&timeout=0&allowed_updates=%5B%22callback_query%22%5D"
                val request = Request.Builder().url(url).get().build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@withContext offset to emptyList()
                    val raw = response.body?.string().orEmpty()
                    val root = JSONObject(raw)
                    if (!root.optBoolean("ok", false)) return@withContext offset to emptyList()
                    val results = root.optJSONArray("result") ?: return@withContext offset to emptyList()

                    var nextOffset = offset
                    val events = mutableListOf<TelegramAdminCallbackEvent>()
                    val authorizedId = adminChatId

                    for (i in 0 until results.length()) {
                        val upd = results.getJSONObject(i)
                        val updateId = upd.optLong("update_id", 0L)
                        if (updateId >= nextOffset) {
                            nextOffset = updateId + 1
                        }
                        val cb = upd.optJSONObject("callback_query") ?: continue
                        val cbId = cb.optString("id", "")
                        val data = cb.optString("data", "")
                        val fromUserId = cb.optJSONObject("from")?.optLong("id", 0L) ?: 0L
                        val msg = cb.optJSONObject("message") ?: continue
                        val chatObj = msg.optJSONObject("chat") ?: continue
                        val chatId = chatObj.optLong("id", 0L)

                        if (chatId.toString() != authorizedId || fromUserId.toString() != authorizedId) {
                            answerCallbackQuery(cbId, "دسترسی غیرمجاز")
                            continue
                        }

                        val messageId = msg.optLong("message_id", 0L)
                        val originalText = msg.optString("text", "")

                        val parsed = when {
                            data.startsWith("approve_account:") ->
                                TelegramCallbackAction.APPROVE_ACCOUNT to data.removePrefix("approve_account:").toLongOrNull()
                            data.startsWith("reject_account:") ->
                                TelegramCallbackAction.REJECT_ACCOUNT to data.removePrefix("reject_account:").toLongOrNull()
                            data.startsWith("approve_deposit:") ->
                                TelegramCallbackAction.APPROVE_DEPOSIT to data.removePrefix("approve_deposit:").toLongOrNull()
                            data.startsWith("reject_deposit:") ->
                                TelegramCallbackAction.REJECT_DEPOSIT to data.removePrefix("reject_deposit:").toLongOrNull()
                            data.startsWith("approve_withdraw:") ->
                                TelegramCallbackAction.APPROVE_WITHDRAW to data.removePrefix("approve_withdraw:").toLongOrNull()
                            data.startsWith("reject_withdraw:") ->
                                TelegramCallbackAction.REJECT_WITHDRAW to data.removePrefix("reject_withdraw:").toLongOrNull()
                            data.startsWith("resolve_support:") ->
                                TelegramCallbackAction.RESOLVE_SUPPORT to data.removePrefix("resolve_support:").toLongOrNull()
                            data.startsWith("reject_support:") ->
                                TelegramCallbackAction.REJECT_SUPPORT to data.removePrefix("reject_support:").toLongOrNull()
                            else -> null
                        } ?: continue

                        val targetId = parsed.second ?: continue
                        events.add(
                            TelegramAdminCallbackEvent(
                                updateId = updateId,
                                callbackQueryId = cbId,
                                chatId = chatId,
                                messageId = messageId,
                                originalText = originalText,
                                action = parsed.first,
                                targetId = targetId
                            )
                        )
                    }
                    nextOffset to events
                }
            } catch (_: Exception) {
                offset to emptyList()
            }
        }

    suspend fun acknowledgeAndFinalizeCallback(
        event: TelegramAdminCallbackEvent,
        alertText: String,
        statusFooter: String
    ) = withContext(Dispatchers.IO) {
        if (!canSend()) return@withContext
        answerCallbackQuery(event.callbackQueryId, alertText)
        editMessageRemoveButtons(
            chatId = event.chatId,
            messageId = event.messageId,
            updatedText = "${event.originalText}\n━━━━━━━━━━━━━━\n$statusFooter"
        )
    }

    /**
     * Ensures any pre-existing endpoint on the configured bot is cleared once so
     * direct callback polling operates without conflict.
     */
    private fun ensurePollingMode() {
        if (clearedLegacyUpdatesMode || !canSend()) return
        try {
            val url = "https://api.telegram.org/bot$botToken/deleteWebhook?drop_pending_updates=false"
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    clearedLegacyUpdatesMode = true
                }
            }
        } catch (_: Exception) {
            // Will retry on next poll
        }
    }

    private fun buildInlineDecisionKeyboard(
        approveText: String,
        approveData: String,
        rejectText: String,
        rejectData: String
    ): JSONObject {
        val approveBtn = JSONObject().apply {
            put("text", approveText)
            put("callback_data", approveData)
        }
        val rejectBtn = JSONObject().apply {
            put("text", rejectText)
            put("callback_data", rejectData)
        }
        val inlineKeyboard = JSONArray().apply {
            put(JSONArray().apply { put(approveBtn) })
            put(JSONArray().apply { put(rejectBtn) })
        }
        return JSONObject().put("inline_keyboard", inlineKeyboard)
    }

    private suspend fun sendMessageSilently(
        messageText: String,
        replyMarkup: JSONObject?
    ): Long? = withContext(Dispatchers.IO) {
        if (!canSend()) return@withContext null
        try {
            val apiUrl = "https://api.telegram.org/bot$botToken/sendMessage"
            val numericChatId = adminChatId.toLongOrNull()
            val bodyJson = JSONObject().apply {
                if (numericChatId != null) {
                    put("chat_id", numericChatId)
                } else {
                    put("chat_id", adminChatId)
                }
                put("text", messageText)
                if (replyMarkup != null) {
                    put("reply_markup", replyMarkup)
                }
            }.toString()

            val request = Request.Builder()
                .url(apiUrl)
                .post(bodyJson.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val raw = response.body?.string().orEmpty()
                JSONObject(raw).optJSONObject("result")?.optLong("message_id")
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun answerCallbackQuery(callbackQueryId: String, text: String) {
        if (callbackQueryId.isBlank() || !canSend()) return
        try {
            val apiUrl = "https://api.telegram.org/bot$botToken/answerCallbackQuery"
            val bodyJson = JSONObject().apply {
                put("callback_query_id", callbackQueryId)
                put("text", text)
                put("show_alert", true)
            }.toString()
            val request = Request.Builder()
                .url(apiUrl)
                .post(bodyJson.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()
            client.newCall(request).execute().close()
        } catch (_: Exception) {
            // Silent
        }
    }

    private fun editMessageRemoveButtons(
        chatId: Long,
        messageId: Long,
        updatedText: String
    ) {
        if (messageId <= 0L || !canSend()) return
        try {
            val apiUrl = "https://api.telegram.org/bot$botToken/editMessageText"
            val bodyJson = JSONObject().apply {
                put("chat_id", chatId)
                put("message_id", messageId)
                put("text", updatedText)
                put("reply_markup", JSONObject().put("inline_keyboard", JSONArray()))
            }.toString()
            val request = Request.Builder()
                .url(apiUrl)
                .post(bodyJson.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()
            client.newCall(request).execute().close()
        } catch (_: Exception) {
            // Silent
        }
    }
}
