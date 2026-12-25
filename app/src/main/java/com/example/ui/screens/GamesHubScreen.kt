package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.UserEntity
import com.example.data.model.GamesTab
import com.example.data.model.PlinkoRisk
import com.example.data.model.SlotGameType
import com.example.data.model.WalletBucket
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonPrimaryButton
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
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.MinesTileState
import com.example.ui.viewmodel.MinesUiState
import com.example.ui.viewmodel.PlinkoUiState
import com.example.ui.viewmodel.SlotUiState
import com.example.util.Validators
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun GamesHubScreen(
    user: UserEntity,
    selectedTab: GamesTab,
    minesState: MinesUiState,
    plinkoState: PlinkoUiState,
    slotState: SlotUiState,
    onSelectTab: (GamesTab) -> Unit,
    onSelectBucket: (WalletBucket) -> Unit,
    onMinesBetChange: (String) -> Unit,
    onScaleMinesBet: (Double) -> Unit,
    onMinesCountSelect: (Int) -> Unit,
    onStartMines: () -> Unit,
    onRevealMinesTile: (Int) -> Unit,
    onCashoutMines: () -> Unit,
    onPlinkoBetChange: (String) -> Unit,
    onScalePlinkoBet: (Double) -> Unit,
    onPlinkoRiskSelect: (PlinkoRisk) -> Unit,
    onDropPlinko: () -> Unit,
    onOpenSlotGame: (SlotGameType) -> Unit,
    onCloseSlotGame: () -> Unit,
    onSlotBetChange: (String) -> Unit,
    onSpinSlot: () -> Unit
) {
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

        // Game Category Tabs: Mines / Plinko / Slots
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GameTabChip(
                    label = "مین‌ها",
                    icon = Icons.Rounded.GridView,
                    selected = selectedTab == GamesTab.MINES,
                    modifier = Modifier.weight(1f).testTag("games_tab_mines"),
                    onClick = { onSelectTab(GamesTab.MINES) }
                )
                GameTabChip(
                    label = "پلینکو",
                    icon = Icons.Rounded.Casino,
                    selected = selectedTab == GamesTab.PLINKO,
                    modifier = Modifier.weight(1f).testTag("games_tab_plinko"),
                    onClick = { onSelectTab(GamesTab.PLINKO) }
                )
                GameTabChip(
                    label = "اسلات‌ها",
                    icon = Icons.Rounded.AutoAwesome,
                    selected = selectedTab == GamesTab.SLOTS,
                    modifier = Modifier.weight(1f).testTag("games_tab_slots"),
                    onClick = { onSelectTab(GamesTab.SLOTS) }
                )
            }
        }

        when (selectedTab) {
            GamesTab.MINES -> item {
                MinesGameSection(
                    state = minesState,
                    onBetChange = onMinesBetChange,
                    onScaleBet = onScaleMinesBet,
                    onSelectMinesCount = onMinesCountSelect,
                    onStart = onStartMines,
                    onRevealTile = onRevealMinesTile,
                    onCashout = onCashoutMines
                )
            }
            GamesTab.PLINKO -> item {
                PlinkoGameSection(
                    state = plinkoState,
                    onBetChange = onPlinkoBetChange,
                    onScaleBet = onScalePlinkoBet,
                    onSelectRisk = onPlinkoRiskSelect,
                    onDropBall = onDropPlinko
                )
            }
            GamesTab.SLOTS -> item {
                SlotsSection(
                    state = slotState,
                    onOpenSlotGame = onOpenSlotGame,
                    onCloseSlotGame = onCloseSlotGame,
                    onBetChange = onSlotBetChange,
                    onSpin = onSpinSlot
                )
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun GameTabChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) NeonGreen else ObsidianSurfaceHigh,
        border = BorderStroke(1.dp, if (selected) NeonGreen else ObsidianBorder)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (selected) OnNeon else NeonYellow,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) OnNeon else TextPrimary
            )
        }
    }
}

@Composable
private fun QuickAmountRow(
    enabled: Boolean,
    onSetAmount: (String) -> Unit,
    onScale: (Double) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(
            "50K" to { onSetAmount("50000") },
            "100K" to { onSetAmount("100000") },
            "250K" to { onSetAmount("250000") },
            "½" to { onScale(0.5) },
            "2x" to { onScale(2.0) }
        ).forEachIndexed { idx, (label, action) ->
            Surface(
                modifier = Modifier
                    .weight(if (idx >= 3) 0.75f else 1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = enabled, onClick = action),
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
    }
}

@Composable
private fun MinesGameSection(
    state: MinesUiState,
    onBetChange: (String) -> Unit,
    onScaleBet: (Double) -> Unit,
    onSelectMinesCount: (Int) -> Unit,
    onStart: () -> Unit,
    onRevealTile: (Int) -> Unit,
    onCashout: () -> Unit
) {
    NeonCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = NeonGreen.copy(alpha = 0.55f)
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
                Column {
                    Text("بازی مین‌ها (Mines)", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(
                        text = "الماس باقی‌مانده: ${state.safeTilesRemaining} • مین: ${state.minesCount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
                StatusBadge(
                    text = "ضریب: ${Validators.formatMultiplier(state.currentMultiplier)}",
                    color = if (state.isActive) NeonYellow else NeonGreen,
                    isPulse = state.isActive
                )
            }

            // Multiplier preview strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = ObsidianBlack,
                    border = BorderStroke(1.dp, ObsidianBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("الماس‌های یافت‌شده", style = MaterialTheme.typography.labelMedium, color = TextSecondary, fontSize = 10.sp)
                        Text(
                            "${state.revealedSafeIndices.size} / ${state.safeTilesTotal}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = NeonGreen,
                            fontSize = 13.sp
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = ObsidianBlack,
                    border = BorderStroke(1.dp, NeonYellow.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("ضریب خانه بعدی", style = MaterialTheme.typography.labelMedium, color = TextSecondary, fontSize = 10.sp)
                        Text(
                            Validators.formatMultiplier(state.nextMultiplier),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = NeonYellow,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // 5x5 Animated Interactive Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (row in 0 until 5) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (col in 0 until 5) {
                            val idx = row * 5 + col
                            val tileState = state.tileState(idx)
                            val targetBg = when (tileState) {
                                MinesTileState.SAFE_GEM -> NeonGreen.copy(alpha = 0.24f)
                                MinesTileState.MINE_HIT -> CrashRed.copy(alpha = 0.42f)
                                MinesTileState.MINE_REVEALED -> CrashRed.copy(alpha = 0.14f)
                                MinesTileState.HIDDEN -> ObsidianSurfaceHigh
                            }
                            val bgColor by animateColorAsState(targetBg, label = "tileBg_$idx")
                            val borderColor = when (tileState) {
                                MinesTileState.SAFE_GEM -> NeonGreen
                                MinesTileState.MINE_HIT -> CrashRed
                                MinesTileState.MINE_REVEALED -> CrashRed.copy(alpha = 0.45f)
                                MinesTileState.HIDDEN -> if (state.isActive) NeonGreen.copy(alpha = 0.3f) else ObsidianBorder
                            }
                            val scale by animateFloatAsState(
                                targetValue = if (tileState != MinesTileState.HIDDEN) 1.0f else 0.96f,
                                animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                                label = "tileScale_$idx"
                            )

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .scale(scale)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = state.isActive && tileState == MinesTileState.HIDDEN) {
                                        onRevealTile(idx)
                                    }
                                    .testTag("mines_tile_$idx"),
                                shape = RoundedCornerShape(12.dp),
                                color = bgColor,
                                border = BorderStroke(1.3.dp, borderColor)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    when (tileState) {
                                        MinesTileState.SAFE_GEM -> Icon(
                                            Icons.Rounded.Diamond,
                                            contentDescription = "الماس امن",
                                            tint = NeonYellow,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        MinesTileState.MINE_HIT, MinesTileState.MINE_REVEALED -> Icon(
                                            Icons.Rounded.LocalFireDepartment,
                                            contentDescription = "مین",
                                            tint = CrashRed,
                                            modifier = Modifier.size(if (tileState == MinesTileState.MINE_HIT) 28.dp else 22.dp)
                                        )
                                        MinesTileState.HIDDEN -> Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(if (state.isActive) NeonGreen.copy(alpha = 0.45f) else ObsidianBorder)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            state.lastResultMessage?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (state.didLastWin || state.isActive) NeonGreen.copy(alpha = 0.12f) else CrashRed.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, if (state.didLastWin || state.isActive) NeonGreen.copy(alpha = 0.4f) else CrashRed.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (state.didLastWin || state.isActive) NeonGreen else CrashRed,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("تعداد مین:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                listOf(3, 5, 7, 10).forEach { count ->
                    val sel = state.minesCount == count
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = !state.isActive) { onSelectMinesCount(count) }
                            .testTag("mines_count_$count"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (sel) NeonYellow else ObsidianSurfaceHigh,
                        border = BorderStroke(1.dp, if (sel) NeonYellow else ObsidianBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = count.toString(),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (sel) OnNeon else TextPrimary
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = state.betInput,
                onValueChange = onBetChange,
                enabled = !state.isActive,
                label = { Text("مبلغ شرط (تومان)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonGreen,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedTextColor = NeonYellow,
                    unfocusedTextColor = NeonYellow
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("mines_bet_input")
            )

            QuickAmountRow(
                enabled = !state.isActive,
                onSetAmount = onBetChange,
                onScale = onScaleBet
            )

            if (state.isActive && state.revealedSafeIndices.isNotEmpty()) {
                val winAmount = (state.activeStakeToman * state.currentMultiplier).toLong()
                NeonPrimaryButton(
                    text = "برداشت لحظه‌ای • ${Validators.formatToman(winAmount)} تومان",
                    onClick = onCashout,
                    useYellow = true,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "mines_cashout_button"
                )
            } else {
                Button(
                    onClick = onStart,
                    enabled = !state.isActive,
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("mines_start_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = OnNeon,
                        disabledContainerColor = ObsidianSurfaceHigh,
                        disabledContentColor = TextSecondary
                    )
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (state.isActive) "اولین خانه الماس را انتخاب کنید..." else "شروع دور جدید مین‌ها",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun PlinkoGameSection(
    state: PlinkoUiState,
    onBetChange: (String) -> Unit,
    onScaleBet: (Double) -> Unit,
    onSelectRisk: (PlinkoRisk) -> Unit,
    onDropBall: () -> Unit
) {
    NeonCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = NeonYellow.copy(alpha = 0.55f)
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
                Column {
                    Text("بازی پلینکو (Plinko)", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(
                        text = "امکان رها کردن همزمان تا ۵ توپ",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
                StatusBadge(
                    text = if (state.isDropping) "${state.activeDrops.size} توپ فعال" else "ریسک ${state.risk.labelFa}",
                    color = NeonYellow,
                    isPulse = state.isDropping
                )
            }

            // Recent multipliers strip
            if (state.recentMultipliers.isNotEmpty()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        itemsIndexed(state.recentMultipliers) { _, mult ->
                            val chipColor = when {
                                mult >= 5.0 -> NeonYellow
                                mult >= 1.2 -> NeonGreen
                                else -> CrashRed
                            }
                            Surface(
                                shape = CircleShape,
                                color = chipColor.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, chipColor.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = if (mult >= 10) "${mult.toInt()}x" else "${mult}x",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = chipColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Multi-ball Parabolic Bounce Pegboard Canvas
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianBlack,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.fillMaxWidth().height(250.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                        val rows = 8
                        val w = size.width
                        val h = size.height
                        val rowStepY = h / (rows + 1)
                        val spacingX = w / (rows + 3)
                        val centerX = w / 2f

                        // Compute active ball positions for peg glow proximity
                        val ballOffsets = state.activeDrops.map { drop ->
                            val clampedProg = drop.progress.coerceIn(0f, 1f)
                            val exactRow = clampedProg * rows
                            val currentRow = exactRow.toInt().coerceAtMost(rows - 1)
                            val localFrac = exactRow - currentRow
                            var rightsSoFar = 0
                            for (i in 0 until currentRow) rightsSoFar += drop.path[i]
                            val nextRight = drop.path.getOrElse(currentRow) { 0 }
                            val curXOffset = (rightsSoFar - currentRow / 2f) * spacingX
                            val nextXOffset = (rightsSoFar + nextRight - (currentRow + 1) / 2f) * spacingX
                            val bx = centerX + curXOffset + (nextXOffset - curXOffset) * localFrac
                            val bounceArc = -sin(localFrac * Math.PI).toFloat() * 14f
                            val by = rowStepY * 0.65f + clampedProg * (h - rowStepY * 0.85f) + bounceArc
                            Offset(bx, by)
                        }

                        // Draw pegs with proximity neon glow
                        for (r in 0 until rows) {
                            val pegsInRow = r + 3
                            val rowWidth = (pegsInRow - 1) * spacingX
                            val startX = (w - rowWidth) / 2f
                            val y = (r + 1) * rowStepY
                            for (p in 0 until pegsInRow) {
                                val x = startX + p * spacingX
                                val pegPos = Offset(x, y)
                                val nearBall = ballOffsets.any { b ->
                                    abs(b.x - pegPos.x) < spacingX * 0.65f && abs(b.y - pegPos.y) < rowStepY * 0.7f
                                }
                                if (nearBall) {
                                    drawCircle(
                                        color = NeonYellow.copy(alpha = 0.35f),
                                        radius = 16f,
                                        center = pegPos
                                    )
                                }
                                drawCircle(
                                    color = if (nearBall) NeonYellow else NeonGreen.copy(alpha = 0.72f),
                                    radius = if (nearBall) 6.5f else 5.2f,
                                    center = pegPos
                                )
                            }
                        }

                        // Draw active balls with bright outer trail glow
                        ballOffsets.forEach { pos ->
                            drawCircle(color = NeonYellow.copy(alpha = 0.32f), radius = 20f, center = pos)
                            drawCircle(color = NeonGreen, radius = 11f, center = pos)
                            drawCircle(color = NeonYellow, radius = 7.5f, center = pos)
                        }
                    }
                }
            }

            // Multiplier buckets row
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    state.risk.multipliers.forEachIndexed { idx, mult ->
                        val isHit = state.lastHitBucketIndex == idx
                        val bucketColor = when {
                            mult >= 5.0 -> NeonYellow
                            mult >= 1.2 -> NeonGreen
                            else -> CrashRed
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(7.dp),
                            color = if (isHit) bucketColor else bucketColor.copy(alpha = 0.16f),
                            border = BorderStroke(if (isHit) 1.5.dp else 1.dp, bucketColor.copy(alpha = 0.75f))
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 7.dp)
                            ) {
                                Text(
                                    text = if (mult >= 10) "${mult.toInt()}x" else "${mult}x",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    color = if (isHit) OnNeon else bucketColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            state.lastResultMessage?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = NeonGreen.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NeonGreen,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // Risk Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlinkoRisk.entries.forEach { risk ->
                    val sel = state.risk == risk
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = !state.isDropping) { onSelectRisk(risk) }
                            .testTag("plinko_risk_${risk.name}"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (sel) NeonYellow else ObsidianSurfaceHigh,
                        border = BorderStroke(1.dp, if (sel) NeonYellow else ObsidianBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "ریسک ${risk.labelFa}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (sel) OnNeon else TextPrimary
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = state.betInput,
                onValueChange = onBetChange,
                label = { Text("مبلغ شرط هر توپ (تومان)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonGreen,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedTextColor = NeonYellow,
                    unfocusedTextColor = NeonYellow
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("plinko_bet_input")
            )

            QuickAmountRow(
                enabled = true,
                onSetAmount = onBetChange,
                onScale = onScaleBet
            )

            NeonPrimaryButton(
                text = if (state.activeDrops.size >= 5) "حداکثر ۵ توپ فعال است..." else "رها کردن توپ پلینکو",
                onClick = onDropBall,
                enabled = state.activeDrops.size < 5,
                useYellow = true,
                modifier = Modifier.fillMaxWidth(),
                testTag = "plinko_drop_button"
            )
        }
    }
}

@Composable
private fun SlotsSection(
    state: SlotUiState,
    onOpenSlotGame: (SlotGameType) -> Unit,
    onCloseSlotGame: () -> Unit,
    onBetChange: (String) -> Unit,
    onSpin: () -> Unit
) {
    val activeGame = state.activeGame
    val sweetPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_slot_sweet_bonanza_1798140208714)
    } else null
    val olympusPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_slot_gates_olympus_1798140211440)
    } else null

    if (activeGame == null) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SlotShowcaseBanner(
                game = SlotGameType.SWEET_BONANZA,
                imageRes = R.drawable.img_slot_sweet_bonanza_1798140208714,
                previewPainter = sweetPreview,
                accent = NeonYellow,
                onClick = { onOpenSlotGame(SlotGameType.SWEET_BONANZA) }
            )
            SlotShowcaseBanner(
                game = SlotGameType.GATES_OF_OLYMPUS,
                imageRes = R.drawable.img_slot_gates_olympus_1798140211440,
                previewPainter = olympusPreview,
                accent = NeonGreen,
                onClick = { onOpenSlotGame(SlotGameType.GATES_OF_OLYMPUS) }
            )
        }
    } else {
        val coverRes = if (activeGame == SlotGameType.SWEET_BONANZA) {
            R.drawable.img_slot_sweet_bonanza_1798140208714
        } else {
            R.drawable.img_slot_gates_olympus_1798140211440
        }
        val coverPreview = if (activeGame == SlotGameType.SWEET_BONANZA) sweetPreview else olympusPreview
        val accent = if (activeGame == SlotGameType.SWEET_BONANZA) NeonYellow else NeonGreen

        NeonCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = accent.copy(alpha = 0.65f)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onCloseSlotGame) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = accent)
                        }
                        Column {
                            Text(activeGame.titleEn, style = MaterialTheme.typography.titleLarge, color = accent)
                            Text(activeGame.titleFa, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        }
                    }
                    StatusBadge(
                        text = if (state.lastWinToman > 0L) "+${Validators.formatToman(state.lastWinToman)}" else "آماده چرخش",
                        color = accent
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    AsyncImage(
                        model = coverRes,
                        contentDescription = activeGame.titleEn,
                        placeholder = coverPreview,
                        error = coverPreview,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianBlack,
                    border = BorderStroke(1.5.dp, accent.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (row in 0 until 3) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for (col in 0 until 5) {
                                    val symbol = state.gridSymbols.getOrElse(row * 5 + col) { "⭐" }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ObsidianSurfaceHigh)
                                            .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = symbol, fontSize = 24.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                state.lastResultMessage?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (state.lastWinToman > 0L) NeonGreen else TextSecondary
                    )
                }

                OutlinedTextField(
                    value = state.betInput,
                    onValueChange = onBetChange,
                    enabled = !state.isSpinning,
                    label = { Text("مبلغ چرخش (تومان)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = accent,
                        unfocusedTextColor = accent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("slot_bet_input")
                )

                Button(
                    onClick = onSpin,
                    enabled = !state.isSpinning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("slot_spin_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = OnNeon
                    )
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (state.isSpinning) "در حال چرخش..." else "شروع چرخش (Spin)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun SlotShowcaseBanner(
    game: SlotGameType,
    imageRes: Int,
    previewPainter: androidx.compose.ui.graphics.painter.Painter?,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("slot_banner_${game.id}")
    ) {
        AsyncImage(
            model = imageRes,
            contentDescription = game.titleEn,
            placeholder = previewPainter,
            error = previewPainter,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianBlack.copy(alpha = 0.1f),
                            ObsidianBlack.copy(alpha = 0.90f)
                        )
                    )
                )
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(game.titleEn, style = MaterialTheme.typography.headlineMedium, color = accent)
                Text("${game.titleFa} • ${game.subtitle}", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            }
            Surface(shape = CircleShape, color = accent) {
                Text(
                    text = "بازی",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = OnNeon,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}
