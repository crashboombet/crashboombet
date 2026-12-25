package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FootballPredictionEntity
import com.example.data.local.UserEntity
import com.example.data.model.FootballMatch
import com.example.data.model.FootballPredictionForm
import com.example.data.model.MatchOutcome
import com.example.data.model.WalletBucket
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.WalletBucketSelector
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
import com.example.ui.viewmodel.FootballUiState
import com.example.util.Validators
import java.util.Locale

@Composable
fun FootballPredictionsScreen(
    user: UserEntity,
    state: FootballUiState,
    savedPredictions: List<FootballPredictionEntity>,
    onSelectBucket: (WalletBucket) -> Unit,
    onRefresh: () -> Unit,
    onSelectMatch: (String) -> Unit,
    onUpdateForm: ((FootballPredictionForm) -> FootballPredictionForm) -> Unit,
    onStakeChange: (String) -> Unit,
    onSubmitPrediction: () -> Unit
) {
    val activeBalance = user.balanceFor(user.activeWalletBucket)
    val selectedMatch = state.selectedMatch
    val stakeLong = state.stakeInput.toLongOrNull() ?: 0L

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

        // Clean Sports Header
        item {
            NeonCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = NeonGreen.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.SportsSoccer,
                            contentDescription = null,
                            tint = NeonGreen,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "مسابقات زنده فوتبال",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "به‌روزرسانی لحظه‌ای نتایج و آمار بازی",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonYellow
                            )
                        }
                    }
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = NeonGreen
                        )
                    } else {
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("football_refresh_button")
                        ) {
                            Icon(
                                Icons.Rounded.Refresh,
                                contentDescription = "به‌روزرسانی مسابقات",
                                tint = NeonYellow
                            )
                        }
                    }
                }
            }
        }

        // Match Selector Carousel
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.matches, key = { it.id }) { match ->
                    MatchSelectableCard(
                        match = match,
                        isSelected = match.id == selectedMatch?.id,
                        onClick = { onSelectMatch(match.id) }
                    )
                }
            }
        }

        // Graphical Prediction Form (NO JSON anywhere!)
        selectedMatch?.let { match ->
            item {
                val odds = String.format(Locale.US, "%.2f", state.form.toEstimatedOdds(match.baseOdds)).toDouble()
                val potential = (stakeLong * odds).toLong()

                NeonCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = NeonGreen.copy(alpha = 0.55f),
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${match.homeTeam}  vs  ${match.awayTeam}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontSize = 19.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${match.league} • کرنر: ${match.cornersSoFar} | کارت زرد: ${match.yellowCardsSoFar} | نیمه اول: ${match.halfTimeScore}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                            StatusBadge(
                                text = "ضریب ${String.format(Locale.US, "%.2f", odds)}x",
                                color = NeonYellow
                            )
                        }

                        // 1. Final Outcome (Win / Draw / Lose)
                        Text(
                            text = "نتیجه نهایی مسابقه",
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 14.sp,
                            color = TextPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MatchOutcome.entries.forEach { outcome ->
                                val selected = state.form.matchOutcome == outcome
                                val label = when (outcome) {
                                    MatchOutcome.HOME_WIN -> "برد ${match.homeTeam}"
                                    MatchOutcome.DRAW -> "مساوی"
                                    MatchOutcome.AWAY_WIN -> "برد ${match.awayTeam}"
                                }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            onUpdateForm { it.copy(matchOutcome = outcome) }
                                        }
                                        .testTag("outcome_${outcome.name}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) NeonGreen else ObsidianSurfaceHigh,
                                    border = BorderStroke(1.dp, if (selected) NeonGreen else ObsidianBorder)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) OnNeon else TextPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // 2. First Half Goals
                        MarketStepperRow(
                            title = "تعداد گل‌های نیمه اول",
                            value = state.form.firstHalfGoals,
                            onDecrement = {
                                onUpdateForm { it.copy(firstHalfGoals = (it.firstHalfGoals - 1).coerceAtLeast(0)) }
                            },
                            onIncrement = {
                                onUpdateForm { it.copy(firstHalfGoals = (it.firstHalfGoals + 1).coerceAtMost(10)) }
                            },
                            testTagPrefix = "market_ht_goals"
                        )

                        // 3. Second Half Goals
                        MarketStepperRow(
                            title = "تعداد گل‌های نیمه دوم",
                            value = state.form.secondHalfGoals,
                            onDecrement = {
                                onUpdateForm { it.copy(secondHalfGoals = (it.secondHalfGoals - 1).coerceAtLeast(0)) }
                            },
                            onIncrement = {
                                onUpdateForm { it.copy(secondHalfGoals = (it.secondHalfGoals + 1).coerceAtMost(10)) }
                            },
                            testTagPrefix = "market_sh_goals"
                        )

                        // 4. Total Goals
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NeonGreen.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "جمع کل گل‌ها",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NeonGreen,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "${state.form.totalGoals} گل",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonYellow,
                                    fontSize = 17.sp
                                )
                            }
                        }

                        // 5. Yellow Cards
                        MarketStepperRow(
                            title = "کارت‌های زرد",
                            value = state.form.yellowCards,
                            onDecrement = {
                                onUpdateForm { it.copy(yellowCards = (it.yellowCards - 1).coerceAtLeast(0)) }
                            },
                            onIncrement = {
                                onUpdateForm { it.copy(yellowCards = (it.yellowCards + 1).coerceAtMost(20)) }
                            },
                            testTagPrefix = "market_yellow_cards"
                        )

                        // 6. Total Corners
                        MarketStepperRow(
                            title = "جمع کرنرها",
                            value = state.form.totalCorners,
                            onDecrement = {
                                onUpdateForm { it.copy(totalCorners = (it.totalCorners - 1).coerceAtLeast(0)) }
                            },
                            onIncrement = {
                                onUpdateForm { it.copy(totalCorners = (it.totalCorners + 1).coerceAtMost(30)) }
                            },
                            testTagPrefix = "market_corners"
                        )

                        // 7. Penalty
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianSurfaceHigh,
                            border = BorderStroke(1.dp, ObsidianBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "اعلام پنالتی در مسابقه",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = if (state.form.penalty) "بله" else "خیر",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (state.form.penalty) NeonYellow else TextSecondary
                                    )
                                }
                                Switch(
                                    checked = state.form.penalty,
                                    onCheckedChange = { checked ->
                                        onUpdateForm { it.copy(penalty = checked) }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = OnNeon,
                                        checkedTrackColor = NeonYellow
                                    ),
                                    modifier = Modifier.testTag("market_penalty_switch")
                                )
                            }
                        }

                        OutlinedTextField(
                            value = state.stakeInput,
                            onValueChange = onStakeChange,
                            label = { Text("مبلغ پیش‌بینی (تومان)") },
                            supportingText = {
                                Text(
                                    text = "موجودی فعال: ${Validators.formatToman(activeBalance)} ت • برد احتمالی: ${Validators.formatToman(potential)} ت",
                                    color = NeonYellow
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonGreen,
                                unfocusedBorderColor = ObsidianBorder,
                                focusedTextColor = NeonYellow,
                                unfocusedTextColor = NeonYellow
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("football_stake_input")
                        )

                        NeonPrimaryButton(
                            text = "ثبت فرم پیش‌بینی",
                            onClick = onSubmitPrediction,
                            useYellow = true,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "football_submit_button"
                        )
                    }
                }
            }
        }

        // Visual Prediction Tickets History (NO JSON!)
        if (savedPredictions.isNotEmpty()) {
            item {
                Text(
                    text = "فرم‌های پیش‌بینی ثبت‌شده (${savedPredictions.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(savedPredictions, key = { it.id }) { pred ->
                NeonCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = NeonGreen.copy(alpha = 0.35f),
                    cornerRadius = 16.dp
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = pred.matchTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            StatusBadge(text = pred.matchOutcomeLabel, color = NeonYellow)
                        }
                        Text(
                            text = "گل نیمه۱: ${pred.firstHalfGoals} • گل نیمه۲: ${pred.secondHalfGoals} • کل گل: ${pred.totalGoals}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = "کارت زرد: ${pred.yellowCards} • کرنر: ${pred.totalCorners} • پنالتی: ${if (pred.penalty) "بله" else "خیر"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "مبلغ شرط: ${Validators.formatToman(pred.stakeToman)} تومان",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "برد احتمالی: ${Validators.formatToman(pred.potentialPayoutToman)} ت",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = NeonGreen
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
private fun MatchSelectableCard(
    match: FootballMatch,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(230.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("match_card_${match.id}"),
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) ObsidianSurfaceHigh else ObsidianSurface,
        border = BorderStroke(
            width = if (isSelected) 1.6.dp else 1.dp,
            color = if (isSelected) NeonGreen else ObsidianBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.league,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    maxLines = 1
                )
                StatusBadge(
                    text = match.minuteLabel,
                    color = if (match.isLive) NeonGreen else NeonYellow,
                    isPulse = match.isLive
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.homeTeam,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontSize = 14.sp
                )
                Text(
                    text = if (match.isLive) "${match.homeScore} - ${match.awayScore}" else "vs",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = NeonYellow,
                    fontSize = 16.sp
                )
                Text(
                    text = match.awayTeam,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontSize = 14.sp
                )
            }
            Text(
                text = "کرنر: ${match.cornersSoFar} • کارت زرد: ${match.yellowCardsSoFar} • نیمه۱: ${match.halfTimeScore}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun MarketStepperRow(
    title: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    testTagPrefix: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ObsidianSurfaceHigh,
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier.testTag("${testTagPrefix}_dec")
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(ObsidianBlack),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Remove,
                            contentDescription = "کاهش $title",
                            tint = NeonYellow,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = value.toString(),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = NeonGreen,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier.testTag("${testTagPrefix}_inc")
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(NeonGreen.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = "افزایش $title",
                            tint = NeonGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
