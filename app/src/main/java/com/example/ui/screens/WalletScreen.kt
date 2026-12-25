package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.data.model.WalletBucket
import com.example.data.model.WalletTab
import com.example.ui.components.CopyableInfoRow
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.VerificationBadgeRow
import com.example.ui.components.WalletBucketSelector
import com.example.ui.components.copyToClipboard
import com.example.ui.theme.CrashRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonYellow
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.OnNeon
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.BankInquiryUiState
import com.example.util.Validators

@Composable
fun WalletScreen(
    user: UserEntity,
    selectedTab: WalletTab,
    transactions: List<WalletTransactionEntity>,
    inquiryState: BankInquiryUiState,
    onSelectTab: (WalletTab) -> Unit,
    onSelectBucket: (WalletBucket) -> Unit,
    onInquiryCardChange: (String) -> Unit,
    onInquiryOwnerChange: (String) -> Unit,
    onRunInquiry: () -> Unit,
    onSubmitDeposit: (
        amountRaw: String,
        trackingCode: String,
        senderCardRaw: String,
        senderOwnerName: String,
        receiptUri: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onSubmitWithdrawal: (
        amountRaw: String,
        destinationCardRaw: String,
        destinationIbanRaw: String,
        ownerName: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current

    // Deposit state
    var depositAmount by rememberSaveable { mutableStateOf("1500000") }
    var trackingCode by rememberSaveable { mutableStateOf("") }
    var senderCard by rememberSaveable { mutableStateOf(user.verifiedCardNumber) }
    var senderOwner by rememberSaveable { mutableStateOf(user.fullName) }
    var receiptUri by rememberSaveable { mutableStateOf("") }

    // Withdrawal state
    var withdrawAmount by rememberSaveable { mutableStateOf("8000000") }
    var withdrawCard by rememberSaveable { mutableStateOf(user.verifiedCardNumber) }
    var withdrawIban by rememberSaveable { mutableStateOf("") }
    var withdrawOwner by rememberSaveable { mutableStateOf(user.fullName) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            receiptUri = uri.toString()
            onNotify("تصویر رسید پیوست شد")
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NeonGreen,
        unfocusedBorderColor = ObsidianBorder,
        focusedLabelColor = NeonGreen,
        unfocusedLabelColor = TextSecondary,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(modifier = Modifier.height(6.dp)) }

        // Dual Balance Overview Card
        item {
            NeonCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = NeonGreen.copy(alpha = 0.55f),
                backgroundColor = ObsidianSurface
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(NeonGreen.copy(alpha = 0.14f), ObsidianSurface)
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "مدیریت کیف پول و موجودی",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    WalletBucketSelector(user = user, onSelectBucket = onSelectBucket)
                    Text(
                        text = "اعتبار آزمایشی صرفاً برای تست بازی‌ها است و قابل برداشت نیست.",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    VerificationBadgeRow(user.isBankVerified, user.verifiedCardOwner)
                }
            }
        }

        // Side-by-side Deposit (شارژ حساب) and Withdraw (برداشت وجه) Switcher
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WalletActionTab(
                    label = "شارژ حساب (واریز)",
                    icon = Icons.Rounded.AddCard,
                    selected = selectedTab == WalletTab.DEPOSIT,
                    accent = NeonGreen,
                    modifier = Modifier.weight(1f).testTag("wallet_tab_deposit"),
                    onClick = { onSelectTab(WalletTab.DEPOSIT) }
                )
                WalletActionTab(
                    label = "برداشت وجه",
                    icon = Icons.Rounded.Payments,
                    selected = selectedTab == WalletTab.WITHDRAW,
                    accent = NeonYellow,
                    modifier = Modifier.weight(1f).testTag("wallet_tab_withdraw"),
                    onClick = { onSelectTab(WalletTab.WITHDRAW) }
                )
            }
        }

        if (selectedTab == WalletTab.DEPOSIT) {
            // Destination Card Details
            item {
                NeonCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = NeonYellow.copy(alpha = 0.6f),
                    backgroundColor = ObsidianSurface
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.CreditCard, contentDescription = null, tint = NeonYellow, modifier = Modifier.size(22.dp))
                            Text("اطلاعات مقصد کارت‌به‌کارت", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        }
                        Text(
                            text = "محدودیت واریز: حداقل ${Validators.formatToman(Validators.MIN_DEPOSIT_TOMAN)} و حداکثر ${Validators.formatToman(Validators.MAX_DEPOSIT_TOMAN)} تومان",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonGreen
                        )

                        CopyableInfoRow(
                            label = "شماره کارت مقصد",
                            value = Validators.DESTINATION_CARD,
                            valueColor = NeonYellow,
                            onCopy = {
                                copyToClipboard(context, "شماره کارت مقصد", Validators.DESTINATION_CARD, onNotify)
                            }
                        )
                        CopyableInfoRow(
                            label = "به نام",
                            value = Validators.DESTINATION_OWNER,
                            valueColor = NeonGreen,
                            onCopy = {
                                copyToClipboard(context, "نام صاحب حساب", Validators.DESTINATION_OWNER, onNotify)
                            }
                        )
                    }
                }
            }

            // Bank Card Owner Verification
            item {
                NeonCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (user.isBankVerified) NeonGreen.copy(alpha = 0.55f) else ObsidianBorder
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(22.dp))
                            Text("استعلام و تطبیق نام صاحب کارت", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        Text(
                            text = "نام صاحب کارت مبدا باید با هویت ثبت‌نام‌شده (${user.fullName}) مطابقت داشته باشد.",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )

                        OutlinedTextField(
                            value = inquiryState.cardNumberInput,
                            onValueChange = onInquiryCardChange,
                            label = { Text("شماره کارت ۱۶ رقمی مبدا") },
                            placeholder = { Text("6037-9911-2222-3333") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("inquiry_card_input")
                        )

                        OutlinedTextField(
                            value = inquiryState.ownerNameInput,
                            onValueChange = onInquiryOwnerChange,
                            label = { Text("نام صاحب کارت") },
                            placeholder = { Text(user.fullName) },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("inquiry_owner_input")
                        )

                        if (inquiryState.isChecking) {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = NeonGreen, modifier = Modifier.size(26.dp))
                            }
                        } else {
                            NeonPrimaryButton(
                                text = "استعلام و تایید هویت بانکی",
                                onClick = onRunInquiry,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "inquiry_submit_button"
                            )
                        }

                        inquiryState.result?.let { res ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (res.isMatched) NeonGreen.copy(alpha = 0.14f) else CrashRed.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, if (res.isMatched) NeonGreen.copy(alpha = 0.6f) else CrashRed.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (res.isMatched) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = if (res.isMatched) NeonGreen else CrashRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = res.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (res.isMatched) NeonGreen else CrashRed
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Card-to-Card Receipt Submission Form
            item {
                NeonCard(modifier = Modifier.fillMaxWidth(), borderColor = ObsidianBorder) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = NeonYellow, modifier = Modifier.size(22.dp))
                            Text("ثبت رسید واریز کارت‌به‌کارت", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        }
                        Text(
                            text = "پس از ثبت رسید، درخواست شما در وضعیت «در انتظار تایید» قرار گرفته و پس از بررسی ادمین، موجودی قابل برداشت شارژ خواهد شد.",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )

                        OutlinedTextField(
                            value = depositAmount,
                            onValueChange = { depositAmount = Validators.digitsOnly(it) },
                            label = { Text("مبلغ واریزی (تومان)") },
                            supportingText = { Text("مجاز: 1,500,000 تا 3,000,000 تومان", color = TextSecondary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("deposit_amount_input")
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("1500000" to "1.5M", "2000000" to "2M", "2500000" to "2.5M", "3000000" to "3M").forEach { (raw, label) ->
                                val selected = depositAmount == raw
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { depositAmount = raw },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) NeonGreen else ObsidianSurfaceHigh,
                                    border = BorderStroke(1.dp, if (selected) NeonGreen else ObsidianBorder)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) OnNeon else NeonGreen,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = trackingCode,
                            onValueChange = { trackingCode = it },
                            label = { Text("کد پیگیری / شماره رسید") },
                            placeholder = { Text("مثال: 9841205561") },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("deposit_tracking_input")
                        )

                        OutlinedTextField(
                            value = senderCard,
                            onValueChange = { senderCard = Validators.formatCardNumberInput(it) },
                            label = { Text("شماره کارت مبدا") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("deposit_sender_card_input")
                        )

                        OutlinedTextField(
                            value = senderOwner,
                            onValueChange = { senderOwner = it },
                            label = { Text("نام صاحب کارت مبدا") },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("deposit_sender_owner_input")
                        )

                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("deposit_attach_receipt_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ObsidianBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (receiptUri.isNotEmpty()) NeonGreen else TextSecondary
                            )
                        ) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (receiptUri.isNotEmpty()) "تصویر رسید پیوست شد" else "پیوست تصویر رسید (اختیاری)")
                        }

                        NeonPrimaryButton(
                            text = "ثبت و ارسال برای تایید",
                            onClick = {
                                onSubmitDeposit(depositAmount, trackingCode, senderCard, senderOwner, receiptUri) {
                                    trackingCode = ""
                                    receiptUri = ""
                                }
                            },
                            useYellow = true,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "deposit_submit_button"
                        )
                    }
                }
            }
        } else {
            // Withdrawal Form (Strict minimum 8,000,000 تومان!)
            item {
                val parsedWithdraw = Validators.digitsOnly(withdrawAmount).toLongOrNull() ?: 0L
                val belowMinimum = parsedWithdraw in 1 until Validators.MIN_WITHDRAW_TOMAN
                val exceedsBalance = parsedWithdraw > user.withdrawableBalanceToman

                NeonCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = NeonYellow.copy(alpha = 0.6f),
                    backgroundColor = ObsidianSurface
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Payments, contentDescription = null, tint = NeonYellow, modifier = Modifier.size(24.dp))
                            Text("درخواست برداشت وجه", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NeonYellow.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, NeonYellow.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("موجودی قابل برداشت شما", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                    Text(
                                        text = "${Validators.formatToman(user.withdrawableBalanceToman)} تومان",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = NeonGreen,
                                        fontSize = 18.sp
                                    )
                                }
                                StatusBadge(text = "حداقل ۸ میلیون", color = NeonYellow)
                            }
                        }

                        Text(
                            text = "حداقل مبلغ مجاز برای برداشت ۸,۰۰۰,۰۰۰ تومان است. مبالغ کمتر از ۸ میلیون تومان امکان ثبت درخواست ندارند. پس از بررسی و تایید مدیریت، مجوز پرداخت صادر می‌شود.",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )

                        OutlinedTextField(
                            value = withdrawAmount,
                            onValueChange = { withdrawAmount = Validators.digitsOnly(it) },
                            label = { Text("مبلغ برداشت (تومان)") },
                            supportingText = {
                                Text(
                                    text = "حداقل مجاز: ${Validators.formatToman(Validators.MIN_WITHDRAW_TOMAN)} تومان",
                                    color = if (belowMinimum) CrashRed else NeonYellow
                                )
                            },
                            isError = belowMinimum || exceedsBalance,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input")
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "8000000" to "8M",
                                "10000000" to "10M",
                                "15000000" to "15M",
                                user.withdrawableBalanceToman.toString() to "همه"
                            ).forEach { (raw, label) ->
                                val selected = withdrawAmount == raw && raw != "0"
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { if (raw != "0") withdrawAmount = raw },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) NeonYellow else ObsidianSurfaceHigh,
                                    border = BorderStroke(1.dp, if (selected) NeonYellow else ObsidianBorder)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) OnNeon else NeonYellow,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        if (belowMinimum) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = CrashRed, modifier = Modifier.size(16.dp))
                                Text(
                                    "مبلغ برداشت نباید کمتر از ۸,۰۰۰,۰۰۰ تومان باشد.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CrashRed
                                )
                            }
                        } else if (exceedsBalance) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = CrashRed, modifier = Modifier.size(16.dp))
                                Text(
                                    "موجودی قابل برداشت شما برای این مبلغ کافی نیست.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CrashRed
                                )
                            }
                        }

                        OutlinedTextField(
                            value = withdrawCard,
                            onValueChange = { withdrawCard = Validators.formatCardNumberInput(it) },
                            label = { Text("شماره کارت مقصد (به نام خودتان)") },
                            placeholder = { Text("6037-9911-2222-3333") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("withdraw_card_input")
                        )

                        OutlinedTextField(
                            value = withdrawIban,
                            onValueChange = { withdrawIban = it.uppercase().take(26) },
                            label = { Text("شماره شبا IR (اختیاری)") },
                            placeholder = { Text("IR000000000000000000000000") },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("withdraw_iban_input")
                        )

                        OutlinedTextField(
                            value = withdrawOwner,
                            onValueChange = { withdrawOwner = it },
                            label = { Text("نام صاحب حساب مقصد") },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("withdraw_owner_input")
                        )

                        NeonPrimaryButton(
                            text = "ثبت درخواست برداشت وجه",
                            enabled = !belowMinimum && !exceedsBalance && parsedWithdraw >= Validators.MIN_WITHDRAW_TOMAN,
                            onClick = {
                                onSubmitWithdrawal(withdrawAmount, withdrawCard, withdrawIban, withdrawOwner) {
                                    withdrawAmount = "8000000"
                                    withdrawIban = ""
                                }
                            },
                            useYellow = true,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "withdraw_submit_button"
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "تاریخچه تراکنش‌ها (${transactions.size})",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        }

        items(transactions, key = { it.id }) { tx ->
            val isPending = tx.status == TransactionStatus.PENDING.name
            val isApprovedWithdraw = tx.type == TransactionType.WITHDRAW.name && tx.status == TransactionStatus.APPROVED.name
            val isPositive = tx.amountToman >= 0
            val statusColor = when (tx.status) {
                TransactionStatus.PENDING.name -> NeonYellow
                TransactionStatus.APPROVED.name, TransactionStatus.COMPLETED.name -> NeonGreen
                else -> CrashRed
            }
            val statusLabel = when {
                isApprovedWithdraw -> "مجوز پرداخت صادر شد"
                else -> runCatching { TransactionStatus.valueOf(tx.status).labelFa }.getOrDefault(tx.status)
            }
            val bucketLabel = runCatching { WalletBucket.valueOf(tx.walletBucket).labelFa }.getOrDefault("")

            NeonCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (isPending) NeonYellow.copy(alpha = 0.5f) else if (isApprovedWithdraw) NeonGreen.copy(alpha = 0.55f) else ObsidianBorder,
                cornerRadius = 14.dp
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tx.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 14.sp,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        StatusBadge(text = statusLabel, color = statusColor, isPulse = isPending)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${if (isPositive) "+" else ""}${Validators.formatToman(tx.amountToman)} تومان",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (isPending) NeonYellow else if (isPositive) NeonGreen else CrashRed,
                            fontSize = 15.sp
                        )
                        Text(
                            text = bucketLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    if (tx.referenceCode.isNotBlank()) {
                        Text(
                            text = "مرجع: ${tx.referenceCode} • ${Validators.formatTimestamp(tx.createdAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
private fun WalletActionTab(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent else ObsidianSurfaceHigh,
        border = BorderStroke(1.2.dp, if (selected) accent else ObsidianBorder)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) OnNeon else accent,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) OnNeon else TextPrimary,
                maxLines = 1
            )
        }
    }
}
