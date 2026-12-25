package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserEntity
import com.example.data.model.WalletBucket
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonYellow
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.OnNeon
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TelegramBlue
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.Validators

fun copyToClipboard(context: Context, label: String, text: String, onCopied: (String) -> Unit) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
    onCopied("«$label» کپی شد")
}

@Composable
fun CrashboomLogo(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "logoGlow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 36.dp else 50.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(if (compact) 11.dp else 15.dp),
                    ambientColor = NeonGreen.copy(alpha = glowAlpha),
                    spotColor = NeonYellow.copy(alpha = glowAlpha)
                )
                .clip(RoundedCornerShape(if (compact) 11.dp else 15.dp))
                .background(
                    Brush.linearGradient(
                        listOf(ObsidianBlack, ObsidianSurfaceHigh)
                    )
                )
                .border(
                    width = 1.6.dp,
                    brush = Brush.linearGradient(listOf(NeonGreen, NeonYellow)),
                    shape = RoundedCornerShape(if (compact) 11.dp else 15.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = "CrashboomBet",
                tint = NeonYellow,
                modifier = Modifier.size(if (compact) 22.dp else 30.dp)
            )
        }

        Column {
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = NeonGreen,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    ) { append("Crash") }
                    withStyle(
                        SpanStyle(
                            color = NeonYellow,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    ) { append("boom") }
                    withStyle(
                        SpanStyle(
                            color = TextPrimary,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    ) { append("Bet") }
                },
                fontSize = if (compact) 17.sp else 26.sp,
                letterSpacing = (-0.5).sp,
                maxLines = 1
            )
            if (!compact) {
                Text(
                    text = "بیشترین ضرایب • پیش‌بینی زنده • بازی‌های هیجانی",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonGreen.copy(alpha = 0.9f),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun NeonCard(
    modifier: Modifier = Modifier,
    borderColor: Color = ObsidianBorder,
    backgroundColor: Color = ObsidianSurface,
    cornerRadius: Dp = 20.dp,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        content()
    }
}

@Composable
fun WalletBalancePill(
    user: UserEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBucket = runCatching { WalletBucket.valueOf(user.activeWalletBucket) }.getOrDefault(WalletBucket.DEMO)
    val activeBalance = if (activeBucket == WalletBucket.WITHDRAWABLE) {
        user.withdrawableBalanceToman
    } else {
        user.demoBalanceToman
    }
    Surface(
        modifier = modifier
            .testTag("header_balance_pill")
            .clip(RoundedCornerShape(50.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50.dp),
        color = ObsidianSurfaceHigh,
        border = BorderStroke(
            1.dp,
            if (activeBucket == WalletBucket.WITHDRAWABLE) NeonGreen.copy(alpha = 0.7f) else NeonYellow.copy(alpha = 0.65f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AccountBalanceWallet,
                contentDescription = "کیف پول",
                tint = if (activeBucket == WalletBucket.WITHDRAWABLE) NeonGreen else NeonYellow,
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text(
                    text = Validators.formatToman(activeBalance),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (activeBucket == WalletBucket.WITHDRAWABLE) NeonGreen else NeonYellow,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 13.sp
                )
                Text(
                    text = if (activeBucket == WalletBucket.WITHDRAWABLE) "قابل برداشت" else "اعتبار آزمایشی",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    fontSize = 9.sp,
                    lineHeight = 10.sp
                )
            }
        }
    }
}

@Composable
fun WalletBucketSelector(
    user: UserEntity,
    onSelectBucket: (WalletBucket) -> Unit,
    modifier: Modifier = Modifier
) {
    val active = runCatching { WalletBucket.valueOf(user.activeWalletBucket) }.getOrDefault(WalletBucket.DEMO)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BucketChip(
            label = "اعتبار آزمایشی",
            amount = user.demoBalanceToman,
            selected = active == WalletBucket.DEMO,
            accent = NeonYellow,
            modifier = Modifier.weight(1f).testTag("bucket_demo"),
            onClick = { onSelectBucket(WalletBucket.DEMO) }
        )
        BucketChip(
            label = "قابل برداشت",
            amount = user.withdrawableBalanceToman,
            selected = active == WalletBucket.WITHDRAWABLE,
            accent = NeonGreen,
            modifier = Modifier.weight(1f).testTag("bucket_withdrawable"),
            onClick = { onSelectBucket(WalletBucket.WITHDRAWABLE) }
        )
    }
}

@Composable
private fun BucketChip(
    label: String,
    amount: Long,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = 0.16f) else ObsidianSurfaceHigh,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) accent else ObsidianBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) accent else TextSecondary,
                fontSize = 11.sp
            )
            Text(
                text = "${Validators.formatToman(amount)} ت",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = if (selected) TextPrimary else TextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TelegramSupportButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    if (compact) {
        Surface(
            modifier = modifier
                .testTag("support_button_compact")
                .clip(RoundedCornerShape(50.dp))
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(50.dp),
            color = TelegramBlue.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, TelegramBlue.copy(alpha = 0.65f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SupportAgent,
                    contentDescription = "پشتیبانی ۲۴ ساعته",
                    tint = TelegramBlue,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "پشتیبانی ۲۴/۷",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = TelegramBlue,
                    fontSize = 11.sp
                )
            }
        }
    } else {
        Button(
            onClick = onClick,
            modifier = modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("support_button_primary"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = TelegramBlue,
                contentColor = ObsidianBlack
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.SupportAgent,
                contentDescription = "پشتیبانی ۲۴ ساعته",
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "پشتیبانی ۲۴ ساعته آنلاین",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CopyableInfoRow(
    label: String,
    value: String,
    valueColor: Color = NeonYellow,
    onCopy: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ObsidianBlack.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = value,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = valueColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onCopy,
                modifier = Modifier.testTag("copy_row_${label.hashCode()}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "کپی $label",
                    tint = NeonGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    color: Color,
    isPulse: Boolean = false
) {
    val tint by animateColorAsState(color, label = "badgeTint")
    Surface(
        shape = CircleShape,
        color = tint.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (isPulse) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(tint)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = tint,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun NeonPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    useYellow: Boolean = false,
    testTag: String = "neon_primary_button"
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(52.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (useYellow) NeonYellow else NeonGreen,
            contentColor = OnNeon,
            disabledContainerColor = ObsidianSurfaceHigh,
            disabledContentColor = TextSecondary
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun VerificationBadgeRow(
    isVerified: Boolean,
    ownerName: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = if (isVerified) Icons.Rounded.CheckCircle else Icons.Rounded.VerifiedUser,
            contentDescription = "وضعیت تایید حساب بانکی",
            tint = if (isVerified) NeonGreen else NeonYellow,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = if (isVerified) {
                "حساب بانکی تایید شده: $ownerName"
            } else {
                "برای واریز کارت‌به‌کارت، حساب بانکی خود را تایید کنید"
            },
            style = MaterialTheme.typography.labelMedium,
            color = if (isVerified) NeonGreen else NeonYellow
        )
    }
}
