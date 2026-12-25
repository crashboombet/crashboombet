package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.model.AppDestination
import com.example.data.model.GamesTab
import com.example.data.model.SlotGameType
import com.example.data.model.TransactionStatus
import com.example.data.model.WalletBucket
import com.example.data.model.WalletTab
import com.example.ui.components.NeonCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TelegramSupportButton
import com.example.ui.components.VerificationBadgeRow
import com.example.ui.components.WalletBucketSelector
import com.example.ui.theme.CrashRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonYellow
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.OnNeon
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.Validators

@Composable
fun HomeDashboardScreen(
    user: UserEntity,
    transactions: List<WalletTransactionEntity>,
    liveMatchesCount: Int,
    lastCrashMultiplier: Double?,
    onNavigate: (AppDestination) -> Unit,
    onOpenGamesTab: (GamesTab) -> Unit,
    onOpenWalletTab: (WalletTab) -> Unit,
    onSelectBucket: (WalletBucket) -> Unit,
    onOpenSlotGame: (SlotGameType) -> Unit
) {
    val crashBannerPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_crash_1798129545481)
    } else null
    val footballBannerPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_football_arena_1798129547224)
    } else null
    val sweetBonanzaPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_slot_sweet_bonanza_1798140208714)
    } else null
    val olympusPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_slot_gates_olympus_1798140211440)
    } else null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(modifier = Modifier.height(6.dp)) }

        // Dual Balance Hero Card
        item {
            NeonCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = NeonGreen.copy(alpha = 0.55f),
                backgroundColor = ObsidianSurface
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    NeonGreen.copy(alpha = 0.12f),
                                    ObsidianSurface,
                                    NeonYellow.copy(alpha = 0.08f)
                                )
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "خوش آمدی، ${user.fullName}",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )

                    WalletBucketSelector(
                        user = user,
                        onSelectBucket = onSelectBucket
                    )

                    VerificationBadgeRow(
                        isVerified = user.isBankVerified,
                        ownerName = user.verifiedCardOwner
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onOpenWalletTab(WalletTab.DEPOSIT) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_deposit_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonGreen,
                                contentColor = OnNeon
                            )
                        ) {
                            Icon(Icons.Rounded.AddCard, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("شارژ حساب", fontWeight = FontWeight.Bold, maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = { onOpenWalletTab(WalletTab.WITHDRAW) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_withdraw_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, NeonYellow.copy(alpha = 0.75f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonYellow)
                        ) {
                            Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("برداشت وجه", fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Crash Game Featured Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onNavigate(AppDestination.CRASH) }
                    .testTag("home_crash_card")
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_crash_1798129545481,
                    contentDescription = "بازی انفجار",
                    placeholder = crashBannerPreview,
                    error = crashBannerPreview,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 7.5f),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    ObsidianBlack.copy(alpha = 0.90f),
                                    ObsidianBlack.copy(alpha = 0.35f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusBadge(
                            text = if (lastCrashMultiplier != null) {
                                "آخرین ضریب: ${Validators.formatMultiplier(lastCrashMultiplier)}"
                            } else {
                                "شروع ضریب از 1.20x"
                            },
                            color = NeonYellow,
                            isPulse = true
                        )
                        Text(
                            text = "بازی انفجار",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "نمودار زنده، برداشت خودکار و آنی",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = NeonGreen
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = "بازی انفجار",
                            tint = OnNeon,
                            modifier = Modifier.padding(12.dp).size(26.dp)
                        )
                    }
                }
            }
        }

        // Side Games Quick Menu: Mines & Plinko
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickGameMenuCard(
                    title = "مین‌ها (Mines)",
                    subtitle = "الماس‌ها را کشف کنید",
                    icon = Icons.Rounded.GridView,
                    accent = NeonGreen,
                    modifier = Modifier.weight(1f).testTag("home_mines_card"),
                    onClick = { onOpenGamesTab(GamesTab.MINES) }
                )
                QuickGameMenuCard(
                    title = "پلینکو (Plinko)",
                    subtitle = "ضریب تا ۲۵x",
                    icon = Icons.Rounded.Casino,
                    accent = NeonYellow,
                    modifier = Modifier.weight(1f).testTag("home_plinko_card"),
                    onClick = { onOpenGamesTab(GamesTab.PLINKO) }
                )
            }
        }

        // Slots Showcase: Sweet Bonanza & Gates of Olympus
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "اسلات‌های محبوب",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "مشاهده همه",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonGreen,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenGamesTab(GamesTab.SLOTS) }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SlotCoverCard(
                        title = "Sweet Bonanza",
                        subtitle = "سوئیت بونانزا",
                        imageRes = R.drawable.img_slot_sweet_bonanza_1798140208714,
                        previewPainter = sweetBonanzaPreview,
                        accent = NeonYellow,
                        modifier = Modifier.weight(1f).testTag("home_slot_sweet"),
                        onClick = {
                            onOpenSlotGame(SlotGameType.SWEET_BONANZA)
                            onOpenGamesTab(GamesTab.SLOTS)
                        }
                    )
                    SlotCoverCard(
                        title = "Gates of Olympus",
                        subtitle = "دروازه‌های المپ",
                        imageRes = R.drawable.img_slot_gates_olympus_1798140211440,
                        previewPainter = olympusPreview,
                        accent = NeonGreen,
                        modifier = Modifier.weight(1f).testTag("home_slot_olympus"),
                        onClick = {
                            onOpenSlotGame(SlotGameType.GATES_OF_OLYMPUS)
                            onOpenGamesTab(GamesTab.SLOTS)
                        }
                    )
                }
            }
        }

        // Football Predictions Featured Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onNavigate(AppDestination.FOOTBALL) }
                    .testTag("home_football_card")
            ) {
                AsyncImage(
                    model = R.drawable.img_football_arena_1798129547224,
                    contentDescription = "پیش‌بینی زنده فوتبال",
                    placeholder = footballBannerPreview,
                    error = footballBannerPreview,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 7.5f),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    ObsidianBlack.copy(alpha = 0.90f),
                                    ObsidianBlack.copy(alpha = 0.35f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusBadge(
                            text = "$liveMatchesCount مسابقه زنده",
                            color = NeonGreen,
                            isPulse = true
                        )
                        Text(
                            text = "پیش‌بینی فوتبال",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "نتیجه نهایی، گل نیمه‌ها، کارت زرد، کرنر و پنالتی",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = NeonYellow
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsSoccer,
                            contentDescription = "پیش‌بینی فوتبال",
                            tint = OnNeon,
                            modifier = Modifier.padding(12.dp).size(26.dp)
                        )
                    }
                }
            }
        }

        // 24/7 Support Button
        item {
            TelegramSupportButton(
                onClick = { onNavigate(AppDestination.PROFILE) }
            )
        }

        // Recent Transactions
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "آخرین تراکنش‌ها",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "کیف پول",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonGreen,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onNavigate(AppDestination.WALLET) }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }

        items(transactions.take(4), key = { it.id }) { tx ->
            val isPositive = tx.amountToman >= 0
            val isPending = tx.status == TransactionStatus.PENDING.name
            NeonCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (isPending) NeonYellow.copy(alpha = 0.4f) else ObsidianBorder,
                cornerRadius = 14.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = tx.title,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val bucketLabel = runCatching { WalletBucket.valueOf(tx.walletBucket).labelFa }.getOrDefault("")
                        Text(
                            text = "${Validators.formatTimestamp(tx.createdAt)} • $bucketLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "${if (isPositive) "+" else ""}${Validators.formatToman(tx.amountToman)}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (isPending) NeonYellow else if (isPositive) NeonGreen else CrashRed,
                            fontSize = 14.sp
                        )
                        val statusFa = runCatching { TransactionStatus.valueOf(tx.status).labelFa }.getOrDefault(tx.status)
                        Text(
                            text = statusFa,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isPending) NeonYellow else TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
private fun QuickGameMenuCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            }
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1)
            Text(text = subtitle, style = MaterialTheme.typography.labelMedium, color = TextSecondary, maxLines = 1)
        }
    }
}

@Composable
private fun SlotCoverCard(
    title: String,
    subtitle: String,
    imageRes: Int,
    previewPainter: androidx.compose.ui.graphics.painter.Painter?,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = imageRes,
            contentDescription = title,
            placeholder = previewPainter,
            error = previewPainter,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianBlack.copy(alpha = 0.08f),
                            ObsidianBlack.copy(alpha = 0.88f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }
}
