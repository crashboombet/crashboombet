package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CrashRoundEntity
import com.example.data.local.UserEntity
import com.example.data.model.CrashPhase
import com.example.data.model.WalletBucket
import com.example.ui.components.NeonCard
import com.example.ui.components.StatusBadge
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
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.CrashUiState
import com.example.util.Validators
import kotlin.math.max

@Composable
fun CrashGameScreen(
    user: UserEntity,
    state: CrashUiState,
    recentRounds: List<CrashRoundEntity>,
    onSelectBucket: (WalletBucket) -> Unit,
    onBetInputChange: (String) -> Unit,
    onScaleBet: (Double) -> Unit,
    onAutoCashoutToggle: (Boolean) -> Unit,
    onAutoCashoutInputChange: (String) -> Unit,
    onStartRound: () -> Unit,
    onCashout: () -> Unit
) {
    val activeBalance = user.balanceFor(user.activeWalletBucket)
    val accentColor by animateColorAsState(
        targetValue = when (state.phase) {
            CrashPhase.CRASHED -> CrashRed
            CrashPhase.CASHED_OUT -> NeonYellow
            CrashPhase.RUNNING -> NeonGreen
            CrashPhase.IDLE -> NeonGreen
        },
        label = "crashAccent"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(modifier = Modifier.height(6.dp)) }

        item {
            WalletBucketSelector(user = user, onSelectBucket = onSelectBucket)
        }

        // Recent multiplier chips bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "تاریخچه ضرایب اخیر",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    StatusBadge(text = "شروع از 1.20x", color = NeonYellow)
                }

                if (recentRounds.isEmpty()) {
                    Text(
                        text = "ضرایب دورهای قبلی پس از اولین بازی نمایش داده می‌شوند.",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                } else {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(recentRounds, key = { it.id }) { round ->
                                val chipColor = when {
                                    round.crashMultiplier >= 5.0 -> NeonYellow
                                    round.crashMultiplier >= 2.0 -> NeonGreen
                                    else -> CrashRed
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = chipColor.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, chipColor.copy(alpha = 0.55f))
                                ) {
                                    Text(
                                        text = Validators.formatMultiplier(round.crashMultiplier),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = chipColor,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Multiplier Graph Card (clean public chrome — zero hashes)
        item {
            NeonCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = accentColor.copy(alpha = 0.7f),
                backgroundColor = ObsidianBlack,
                cornerRadius = 24.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = 0.14f),
                                    ObsidianBlack
                                )
                            )
                        )
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        CrashMultiplierCanvas(
                            points = state.curvePoints,
                            phase = state.phase,
                            accentColor = accentColor,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 20.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val phaseLabel = when (state.phase) {
                            CrashPhase.IDLE -> "آماده شروع"
                            CrashPhase.RUNNING -> "ضریب در حال صعود..."
                            CrashPhase.CASHED_OUT -> "برداشت موفق!"
                            CrashPhase.CRASHED -> "کرش شد!"
                        }
                        Surface(
                            shape = CircleShape,
                            color = ObsidianBlack.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = phaseLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = Validators.formatMultiplier(state.currentMultiplier),
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 56.sp,
                                color = accentColor,
                                letterSpacing = (-1.5).sp
                            )
                        }

                        if (state.phase == CrashPhase.RUNNING) {
                            val liveReturn = (state.activeStakeToman * state.currentMultiplier).toLong()
                            Text(
                                text = "برداشت لحظه‌ای: ${Validators.formatToman(liveReturn)} تومان",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonYellow
                            )
                        } else if (state.lastMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ObsidianBlack.copy(alpha = 0.8f)
                            ) {
                                Text(
                                    text = state.lastMessage,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (state.phase == CrashPhase.CRASHED) CrashRed else NeonGreen,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bet Controls Card
        item {
            NeonCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = ObsidianBorder,
                backgroundColor = ObsidianSurface
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ثبت شرط انفجار",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "موجودی فعال: ${Validators.formatToman(activeBalance)} ت",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonYellow
                        )
                    }

                    OutlinedTextField(
                        value = state.betInput,
                        onValueChange = onBetInputChange,
                        enabled = state.phase != CrashPhase.RUNNING,
                        label = { Text("مبلغ شرط (تومان)") },
                        placeholder = { Text("50000") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonGreen,
                            unfocusedBorderColor = ObsidianBorder,
                            focusedTextColor = NeonYellow,
                            unfocusedTextColor = NeonYellow,
                            focusedLabelColor = NeonGreen,
                            unfocusedLabelColor = TextSecondary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("crash_bet_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val enabled = state.phase != CrashPhase.RUNNING
                        QuickBetChip("50K", enabled, Modifier.weight(1f)) { onBetInputChange("50000") }
                        QuickBetChip("100K", enabled, Modifier.weight(1f)) { onBetInputChange("100000") }
                        QuickBetChip("250K", enabled, Modifier.weight(1f)) { onBetInputChange("250000") }
                        QuickBetChip("½", enabled, Modifier.weight(0.75f)) { onScaleBet(0.5) }
                        QuickBetChip("2x", enabled, Modifier.weight(0.75f)) { onScaleBet(2.0) }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianSurfaceHigh,
                        border = BorderStroke(1.dp, ObsidianBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "برداشت خودکار",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontSize = 14.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "حداقل ضریب 1.20x",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                            OutlinedTextField(
                                value = state.autoCashoutInput,
                                onValueChange = onAutoCashoutInputChange,
                                enabled = state.autoCashoutEnabled && state.phase != CrashPhase.RUNNING,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonGreen
                                ),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonYellow,
                                    unfocusedBorderColor = ObsidianBorder
                                ),
                                modifier = Modifier
                                    .width(86.dp)
                                    .testTag("crash_auto_cashout_input")
                            )
                            Switch(
                                checked = state.autoCashoutEnabled,
                                onCheckedChange = onAutoCashoutToggle,
                                enabled = state.phase != CrashPhase.RUNNING,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = OnNeon,
                                    checkedTrackColor = NeonGreen
                                )
                            )
                        }
                    }

                    if (state.phase == CrashPhase.RUNNING) {
                        val liveReturn = (state.activeStakeToman * state.currentMultiplier).toLong()
                        Button(
                            onClick = onCashout,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .testTag("crash_cashout_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonYellow,
                                contentColor = OnNeon
                            )
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(26.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "برداشت لحظه‌ای • ${Validators.formatToman(liveReturn)} تومان",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    } else {
                        Button(
                            onClick = onStartRound,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("crash_start_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonGreen,
                                contentColor = OnNeon
                            )
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(26.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ثبت شرط و شروع بازی",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    if (activeBalance < (state.betInput.toLongOrNull() ?: 0L)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Warning, contentDescription = null, tint = CrashRed, modifier = Modifier.size(16.dp))
                            Text(
                                text = "موجودی این کیف پول کافی نیست.",
                                style = MaterialTheme.typography.labelMedium,
                                color = CrashRed
                            )
                        }
                    }
                }
            }
        }

        if (recentRounds.isNotEmpty()) {
            item {
                Text(
                    text = "نتایج دورهای اخیر",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }
            items(recentRounds.take(8), key = { "detail_${it.id}" }) { round ->
                NeonCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (round.didWin) NeonGreen.copy(alpha = 0.4f) else ObsidianBorder,
                    cornerRadius = 14.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "ضریب پایان: ${Validators.formatMultiplier(round.crashMultiplier)}",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Text(
                                text = "شرط: ${Validators.formatToman(round.betAmountToman)} تومان",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Text(
                            text = if (round.didWin) {
                                "+${Validators.formatToman(round.payoutToman)}"
                            } else {
                                "-${Validators.formatToman(round.betAmountToman)}"
                            },
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (round.didWin) NeonGreen else CrashRed
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
private fun QuickBetChip(
    label: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = ObsidianSurfaceHigh,
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = if (enabled) NeonGreen else TextSecondary
            )
        }
    }
}

@Composable
private fun CrashMultiplierCanvas(
    points: List<Pair<Float, Float>>,
    phase: CrashPhase,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val gridColor = Color(0xFF1F2A36)
        for (i in 0..4) {
            val y = h * (i.toFloat() / 4)
            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.2f)
        }
        for (i in 0..5) {
            val x = w * (i.toFloat() / 5)
            drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1.2f)
        }

        if (points.size < 2) return@Canvas

        val maxT = max(6f, points.last().first * 1.08f)
        val maxM = max(2.6f, points.maxOf { it.second } * 1.15f)
        val minM = 1.20f

        val linePath = Path()
        val fillPath = Path()
        var lastOffset = Offset.Zero

        points.forEachIndexed { idx, (t, m) ->
            val x = (t / maxT) * w
            val yNorm = ((m - minM) / (maxM - minM)).coerceIn(0f, 1f)
            val y = h - yNorm * (h * 0.88f) - h * 0.04f
            val pt = Offset(x, y)
            if (idx == 0) {
                linePath.moveTo(pt.x, pt.y)
                fillPath.moveTo(pt.x, h)
                fillPath.lineTo(pt.x, pt.y)
            } else {
                linePath.lineTo(pt.x, pt.y)
                fillPath.lineTo(pt.x, pt.y)
            }
            lastOffset = pt
        }
        fillPath.lineTo(lastOffset.x, h)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(colors = listOf(accentColor.copy(alpha = 0.28f), Color.Transparent))
        )
        drawPath(
            path = linePath,
            brush = Brush.horizontalGradient(
                colors = if (phase == CrashPhase.CRASHED) listOf(CrashRed.copy(alpha = 0.6f), CrashRed)
                else listOf(NeonGreen, NeonYellow)
            ),
            style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        drawCircle(color = accentColor.copy(alpha = 0.3f), radius = 22f, center = lastOffset)
        drawCircle(color = if (phase == CrashPhase.CRASHED) CrashRed else NeonYellow, radius = 9f, center = lastOffset)
    }
}
