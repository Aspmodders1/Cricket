package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActivePrediction
import com.example.model.CricketMatch
import com.example.model.PredictionMarketType
import com.example.model.PredictionOption
import com.example.model.SettledOverRecord
import com.example.ui.components.formatCoins
import com.example.ui.components.formatShortTimer
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldDark
import com.example.ui.theme.BorderBright
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CardSlate
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanDark
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.NeonLime
import com.example.ui.theme.NeonLimeDark
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.RoseDangerDark
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun PredictScreen(
    matches: List<CricketMatch>,
    selectedMatch: CricketMatch,
    userCoins: Int,
    streak: Int,
    autoPlayOvers: Boolean,
    selectedMarketOptions: Map<PredictionMarketType, PredictionOption>,
    stakeCoins: Int,
    activePredictions: List<ActivePrediction>,
    overHistory: List<SettledOverRecord>,
    liveGeminiTip: String,
    onSelectMatch: (String) -> Unit,
    onToggleAutoPlay: (Boolean) -> Unit,
    onToggleOption: (PredictionOption) -> Unit,
    onChangeStake: (Int) -> Unit,
    onLockPrediction: () -> Unit,
    onSimulateOver: () -> Unit
) {
    var showCustomStake by remember { mutableStateOf(false) }
    var customStakeText by remember(stakeCoins) { mutableStateOf(stakeCoins.toString()) }

    val selectedCount = selectedMarketOptions.size
    val totalStake = stakeCoins * selectedCount
    val estimatedPayout = selectedMarketOptions.values.sumOf { (stakeCoins * it.multiplier).roundToInt() }
    val activeForMatch = activePredictions.filter { it.matchId == selectedMatch.id }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Match Selector Strip
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    matches.forEach { match ->
                        val active = match.id == selectedMatch.id
                        Surface(
                            color = if (active) ElectricCyanDark else CardSlate,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(
                                1.dp,
                                if (active) ElectricCyan else BorderSlate
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { onSelectMatch(match.id) }
                                .testTag("predict_match_chip_${match.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "${match.teamA.code} vs ${match.teamB.code}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    color = if (active) ElectricCyan else TextPrimary
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Ov ${match.liveState.currentOver}",
                                    style = TabularNumberStyle.copy(fontSize = 10.sp),
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Live Over Banner
            item {
                LiveOverBannerCard(
                    match = selectedMatch,
                    streak = streak,
                    autoPlayOvers = autoPlayOvers,
                    onToggleAutoPlay = onToggleAutoPlay
                )
            }

            if (liveGeminiTip.isNotBlank()) {
                item {
                    Surface(
                        color = ElectricCyanDark.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = liveGeminiTip,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // Market 1: Over Runs Range
            item {
                Surface(
                    color = CardSlate,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderSlate),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "1. Over Runs Range",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(8.dp))
                        val runsOpts = listOf(
                            PredictionOption.RUNS_0_5,
                            PredictionOption.RUNS_6_10,
                            PredictionOption.RUNS_11_15,
                            PredictionOption.RUNS_16_PLUS
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                runsOpts.take(2).forEach { opt ->
                                    MarketOptionTile(
                                        option = opt,
                                        selected = selectedMarketOptions[opt.market] == opt,
                                        onClick = { onToggleOption(opt) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                runsOpts.drop(2).forEach { opt ->
                                    MarketOptionTile(
                                        option = opt,
                                        selected = selectedMarketOptions[opt.market] == opt,
                                        onClick = { onToggleOption(opt) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Market 2: Wicket Call
            item {
                Surface(
                    color = CardSlate,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderSlate),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "2. Wicket Call",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(PredictionOption.WICKET_YES, PredictionOption.WICKET_NO).forEach { opt ->
                                MarketOptionTile(
                                    option = opt,
                                    selected = selectedMarketOptions[opt.market] == opt,
                                    onClick = { onToggleOption(opt) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Market 3: Boundary Blitz
            item {
                Surface(
                    color = CardSlate,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderSlate),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "3. Boundary Blitz",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(PredictionOption.BND_0_1, PredictionOption.BND_2_PLUS).forEach { opt ->
                                MarketOptionTile(
                                    option = opt,
                                    selected = selectedMarketOptions[opt.market] == opt,
                                    onClick = { onToggleOption(opt) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Stake Selector & Lock-In Bar
            item {
                Surface(
                    color = ElevatedSlate,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Stake per Pick",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = if (selectedCount > 0) "Est. Payout: ${formatCoins(estimatedPayout)} Coins" else "Tap a market above",
                                style = TabularNumberStyle.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (selectedCount > 0) NeonLime else TextMuted
                            )
                        }
                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(25, 50, 100, 250).forEach { amt ->
                                val active = !showCustomStake && stakeCoins == amt
                                Surface(
                                    color = if (active) AmberGold else CardSlate,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, if (active) AmberGold else BorderBright),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            showCustomStake = false
                                            onChangeStake(amt)
                                        }
                                        .testTag("stake_chip_$amt")
                                ) {
                                    Text(
                                        text = "$amt",
                                        style = TabularNumberStyle.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (active) MidnightSlate else TextPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                            Surface(
                                color = CardSlate,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, BorderBright),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        showCustomStake = false
                                        val maxPerPick = (userCoins / selectedCount.coerceAtLeast(1)).coerceAtLeast(25)
                                        onChangeStake(maxPerPick)
                                    }
                            ) {
                                Text(
                                    text = "Max",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ElectricCyan,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                            Surface(
                                color = if (showCustomStake) ElectricCyanDark else CardSlate,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (showCustomStake) ElectricCyan else BorderBright),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showCustomStake = !showCustomStake }
                            ) {
                                Text(
                                    text = "Custom",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }

                        if (showCustomStake) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = customStakeText,
                                onValueChange = { raw ->
                                    val digits = raw.filter { it.isDigit() }.take(5)
                                    customStakeText = digits
                                    digits.toIntOrNull()?.let { onChangeStake(it) }
                                },
                                label = { Text("Custom Coin Stake") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ElectricCyan,
                                    unfocusedBorderColor = BorderBright,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedContainerColor = CardSlate,
                                    unfocusedContainerColor = CardSlate
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onLockPrediction,
                                enabled = selectedCount > 0,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonLime,
                                    contentColor = MidnightSlate,
                                    disabledContainerColor = CardSlate,
                                    disabledContentColor = TextMuted
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1.15f)
                                    .height(46.dp)
                                    .testTag("lock_prediction_button")
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (selectedCount > 0) "Lock (${formatCoins(totalStake)})" else "Lock Pick",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    maxLines = 1
                                )
                            }

                            OutlinedButton(
                                onClick = onSimulateOver,
                                border = BorderStroke(1.dp, ElectricCyan),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("sim_next_over_button")
                            ) {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Sim Next Over",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    color = ElectricCyan,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Active Locked Predictions
            if (activeForMatch.isNotEmpty()) {
                item {
                    Surface(
                        color = CardSlate,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Locked for Over ${selectedMatch.liveState.currentOver} (${activeForMatch.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = AmberGold
                            )
                            Spacer(Modifier.height(8.dp))
                            activeForMatch.forEach { active ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${active.option.label} (${active.option.multiplier}x)",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${active.stakeCoins} → ${active.potentialPayout} Coins",
                                        style = TabularNumberStyle.copy(fontSize = 12.sp),
                                        color = NeonLime
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recent Overs History
            item {
                Text(
                    text = "Recent Overs History",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(overHistory, key = { it.id }) { record ->
                OverHistoryCard(record)
            }
        }
    }
}

@Composable
private fun LiveOverBannerCard(
    match: CricketMatch,
    streak: Int,
    autoPlayOvers: Boolean,
    onToggleAutoPlay: (Boolean) -> Unit
) {
    val live = match.liveState
    Surface(
        color = CardSlate,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = NeonLimeDark,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "UPCOMING OVER ${live.currentOver}",
                            style = TabularNumberStyle.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = NeonLime,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    if (streak > 0) {
                        Surface(
                            color = AmberGoldDark,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "🔥 $streak Streak",
                                style = TabularNumberStyle.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = AmberGold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Countdown Timer
                Surface(
                    color = if (live.countdownSeconds <= 6) RoseDangerDark else ElevatedSlate,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(
                        1.dp,
                        if (live.countdownSeconds <= 6) RoseDanger else ElectricCyan.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "Over timer",
                            tint = if (live.countdownSeconds <= 6) RoseDanger else ElectricCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = formatShortTimer(live.countdownSeconds),
                            style = TabularNumberStyle.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (live.countdownSeconds <= 6) RoseDanger else TextPrimary
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Score + Run Rate Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = match.teamA.code,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "${live.totalRuns}/${live.wickets}",
                        style = TabularNumberStyle.copy(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextPrimary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "CRR ${String.format(Locale.US, "%.2f", live.runRate)}",
                        style = TabularNumberStyle.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = ElectricCyan
                    )
                    Text(
                        text = "${match.venue} • Ov ${live.overDisplay}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            HorizontalDivider(color = BorderSlate, modifier = Modifier.padding(vertical = 10.dp))

            // Batters & Bowler
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "BATTERS",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Text(
                        text = "${live.striker} ${live.strikerScore}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = NeonLime,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${live.nonStriker} ${live.nonStrikerScore}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "BOWLER",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Text(
                        text = live.bowler,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = live.bowlerSpell,
                        style = TabularNumberStyle.copy(fontSize = 11.sp),
                        color = ElectricCyan
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Auto-Play Toggle
            Surface(
                color = ElevatedSlate,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = NeonLime,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Auto-Play Overs on 00:00",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary
                        )
                    }
                    Switch(
                        checked = autoPlayOvers,
                        onCheckedChange = onToggleAutoPlay,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MidnightSlate,
                            checkedTrackColor = NeonLime
                        ),
                        modifier = Modifier.testTag("autoplay_overs_switch")
                    )
                }
            }
        }
    }
}

@Composable
private fun MarketOptionTile(
    option: PredictionOption,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) NeonLimeDark else ElevatedSlate,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (selected) NeonLime else BorderBright),
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("market_opt_${option.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = option.label,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                color = if (selected) NeonLime else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(6.dp))
            Surface(
                color = if (selected) NeonLime else CardSlate,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = "${option.multiplier}x",
                    style = TabularNumberStyle.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (selected) MidnightSlate else ElectricCyan,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun OverHistoryCard(record: SettledOverRecord) {
    Surface(
        color = CardSlate,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderSlate),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Over ${record.overNumber} (${record.matchLabel})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = "${record.runsScored} Runs • ${record.wicketsLost} Wkt • ${record.boundariesHit} Bnd",
                    style = TabularNumberStyle.copy(fontSize = 11.sp),
                    color = TextSecondary
                )
            }

            Spacer(Modifier.height(8.dp))

            // 6 Balls
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                record.balls.forEach { ball ->
                    val bg = when (ball) {
                        "W" -> RoseDanger
                        "6" -> NeonLime
                        "4" -> ElectricCyan
                        else -> ElevatedSlate
                    }
                    val fg = if (ball == "6" || ball == "4" || ball == "W") MidnightSlate else TextPrimary
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(bg)
                    ) {
                        Text(
                            text = ball,
                            style = TabularNumberStyle.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = fg
                        )
                    }
                }
            }

            if (record.settledPredictions.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    record.settledPredictions.take(3).forEach { settled ->
                        Surface(
                            color = if (settled.won) NeonLimeDark else RoseDangerDark,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(
                                1.dp,
                                if (settled.won) NeonLime.copy(alpha = 0.5f) else RoseDanger.copy(alpha = 0.45f)
                            )
                        ) {
                            Text(
                                text = if (settled.won) "${settled.optionLabel}: WON +${settled.payout}" else "${settled.optionLabel}: -${settled.stake}",
                                style = TabularNumberStyle.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (settled.won) NeonLime else RoseDanger,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
