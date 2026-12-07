package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.CricketCatalog
import com.example.data.OverPulseEngine
import com.example.model.AiBotProfile
import com.example.model.CricketMatch
import com.example.model.DuelFormat
import com.example.model.DuelOutcome
import com.example.model.DuelResult
import com.example.model.Player
import com.example.model.PlayerSimulationPoints
import com.example.model.SavedTeam
import com.example.ui.components.formatCoins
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

@Composable
fun AiDuelScreen(
    matches: List<CricketMatch>,
    selectedMatch: CricketMatch,
    selectedBot: AiBotProfile,
    duelFormat: DuelFormat,
    duelStake: Int,
    userPower5Ids: List<String>,
    userPower5CaptainId: String,
    savedTeams: List<SavedTeam>,
    selectedFullXiTeamId: String?,
    latestResult: DuelResult?,
    recentDuels: List<DuelResult>,
    onSelectMatch: (String) -> Unit,
    onSelectBot: (AiBotProfile) -> Unit,
    onSelectFormat: (DuelFormat) -> Unit,
    onSelectStake: (Int) -> Unit,
    onRefreshPower5: () -> Unit,
    onSetPower5Captain: (String) -> Unit,
    onSwapPower5Player: (String, Player) -> Unit,
    onSelectSavedTeam: (String) -> Unit,
    onQuickBuildXi: () -> Unit,
    onOpenTeamBuilder: (String) -> Unit,
    onPlayDuel: () -> Unit
) {
    val allPlayers = remember(selectedMatch.id) { CricketCatalog.playersForMatch(selectedMatch) }
    val matchSavedTeams = remember(savedTeams, selectedMatch.id) {
        savedTeams.filter { it.matchId == selectedMatch.id }
    }

    val userSquad: List<Player>
    val userCaptainId: String
    if (duelFormat == DuelFormat.POWER_5) {
        val mapped = userPower5Ids.mapNotNull { id -> allPlayers.firstOrNull { it.id == id } }
        userSquad = if (mapped.size == 5) mapped else OverPulseEngine.buildPower5Squad(allPlayers).first
        userCaptainId = if (userSquad.any { it.id == userPower5CaptainId }) userPower5CaptainId else userSquad.firstOrNull()?.id.orEmpty()
    } else {
        val saved = matchSavedTeams.firstOrNull { it.id == selectedFullXiTeamId } ?: matchSavedTeams.firstOrNull()
        if (saved != null) {
            userSquad = saved.playerIds.mapNotNull { id -> allPlayers.firstOrNull { it.id == id } }
            userCaptainId = saved.captainId
        } else {
            val auto = OverPulseEngine.buildValidFullXISquad(allPlayers, selectedMatch) { it.avgPoints.toDouble() }
            userSquad = auto.first
            userCaptainId = auto.second
        }
    }

    val (aiSquad, aiCaptainId) = remember(selectedMatch.id, selectedBot, duelFormat) {
        OverPulseEngine.buildBotSquad(allPlayers, selectedMatch, selectedBot, duelFormat)
    }

    var swapTargetPlayer by remember { mutableStateOf<Player?>(null) }
    var breakdownExpanded by remember(latestResult?.id) { mutableStateOf(true) }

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
            // Match Selector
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
                            border = BorderStroke(1.dp, if (active) ElectricCyan else BorderSlate),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { onSelectMatch(match.id) }
                        ) {
                            Text(
                                text = "${match.teamA.code} vs ${match.teamB.code}",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                color = if (active) ElectricCyan else TextPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // AI Bot Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Choose AI Opponent",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    AiBotProfile.entries.forEach { bot ->
                        val active = bot == selectedBot
                        Surface(
                            color = if (active) ElectricCyanDark else CardSlate,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (active) ElectricCyan else BorderSlate),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectBot(bot) }
                                .testTag("bot_select_${bot.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SmartToy,
                                        contentDescription = null,
                                        tint = if (active) ElectricCyan else TextSecondary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = bot.displayName,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = bot.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                Surface(
                                    color = ElevatedSlate,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "${bot.winRatePct}% WR",
                                        style = TabularNumberStyle.copy(
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (active) ElectricCyan else AmberGold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Format Toggle (Power 5 vs Full XI)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DuelFormat.entries.forEach { fmt ->
                        val active = fmt == duelFormat
                        Surface(
                            color = if (active) NeonLime else CardSlate,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (active) NeonLime else BorderSlate),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectFormat(fmt) }
                                .testTag("duel_format_${fmt.name.lowercase()}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = fmt.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) MidnightSlate else TextPrimary
                                )
                                Text(
                                    text = if (fmt == DuelFormat.POWER_5) "5 Players • 1 Cap (2x)" else "11 Players • Saved/Auto XI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) MidnightSlate.copy(alpha = 0.8f) else TextMuted
                                )
                            }
                        }
                    }
                }
            }

            // Quick Squad Controls
            item {
                if (duelFormat == DuelFormat.POWER_5) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tap player to set C (2x) or swap",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        OutlinedButton(
                            onClick = onRefreshPower5,
                            border = BorderStroke(1.dp, BorderBright),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Auto-Pick 5", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                        }
                    }
                } else {
                    Surface(
                        color = CardSlate,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderSlate),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            if (matchSavedTeams.isEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Using Quick Auto XI",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = onQuickBuildXi,
                                            border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.6f)),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp),
                                            modifier = Modifier.height(34.dp)
                                        ) {
                                            Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, tint = NeonLime, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Save Quick XI", style = MaterialTheme.typography.labelSmall, color = NeonLime)
                                        }
                                        OutlinedButton(
                                            onClick = { onOpenTeamBuilder(selectedMatch.id) },
                                            border = BorderStroke(1.dp, BorderBright),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp),
                                            modifier = Modifier.height(34.dp)
                                        ) {
                                            Text("Build XI", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = "Saved Squads for ${selectedMatch.teamA.code} vs ${selectedMatch.teamB.code}:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    matchSavedTeams.forEach { t ->
                                        val active = t.id == (selectedFullXiTeamId ?: matchSavedTeams.first().id)
                                        Surface(
                                            color = if (active) NeonLimeDark else ElevatedSlate,
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, if (active) NeonLime else BorderBright),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { onSelectSavedTeam(t.id) }
                                        ) {
                                            Text(
                                                text = t.name,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (active) NeonLime else TextPrimary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Head-to-Head Arena Side-by-Side
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // AI Strategy Note
                    Surface(
                        color = ElectricCyanDark,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = selectedBot.strategyNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = ElectricCyan,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Left: Your Squad
                        Surface(
                            color = CardSlate,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.4f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "YOUR SQUAD",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = NeonLime
                                )
                                Spacer(Modifier.height(6.dp))
                                userSquad.forEach { p ->
                                    val isCap = p.id == userCaptainId
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable(enabled = duelFormat == DuelFormat.POWER_5) {
                                                onSetPower5Captain(p.id)
                                            }
                                            .padding(vertical = 4.dp, horizontal = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = OverPulseEngine.formatShortName(p.name),
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${p.role.shortName} • ${p.teamCode}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                color = TextMuted
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (isCap) {
                                                Surface(color = AmberGold, shape = RoundedCornerShape(4.dp)) {
                                                    Text(
                                                        text = "C 2x",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        color = MidnightSlate,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                            if (duelFormat == DuelFormat.POWER_5) {
                                                IconButton(
                                                    onClick = { swapTargetPlayer = p },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.SwapHoriz,
                                                        contentDescription = "Swap ${p.name}",
                                                        tint = TextSecondary,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Right: AI Bot Squad
                        Surface(
                            color = CardSlate,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = selectedBot.displayName.uppercase(),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ElectricCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(6.dp))
                                aiSquad.forEach { p ->
                                    val isCap = p.id == aiCaptainId
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp, horizontal = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = OverPulseEngine.formatShortName(p.name),
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${p.role.shortName} • ${p.teamCode}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                color = TextMuted
                                            )
                                        }
                                        if (isCap) {
                                            Surface(color = ElectricCyan, shape = RoundedCornerShape(4.dp)) {
                                                Text(
                                                    text = "C 2x",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = MidnightSlate,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Stake & Play Button
            item {
                Surface(
                    color = ElevatedSlate,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderBright),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Duel Stake",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "Win Return: ${formatCoins(duelStake * 2)} (+${formatCoins(duelStake)} Net)",
                                style = TabularNumberStyle.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = NeonLime
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(50, 100, 250, 500).forEach { stake ->
                                val active = duelStake == stake
                                Surface(
                                    color = if (active) AmberGold else CardSlate,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, if (active) AmberGold else BorderBright),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onSelectStake(stake) }
                                        .testTag("duel_stake_$stake")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(vertical = 9.dp)
                                    ) {
                                        Text(
                                            text = "$stake",
                                            style = TabularNumberStyle.copy(
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (active) MidnightSlate else TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = onPlayDuel,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonLime,
                                contentColor = MidnightSlate
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("play_duel_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Play & Sim Match (${formatCoins(duelStake)} Coins)",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // Latest Duel Result + Expandable Breakdown
            if (latestResult != null) {
                item {
                    DuelResultCard(
                        result = latestResult,
                        expanded = breakdownExpanded,
                        onToggleExpand = { breakdownExpanded = !breakdownExpanded }
                    )
                }
            }

            // Recent Duels
            if (recentDuels.isNotEmpty()) {
                item {
                    Text(
                        text = "Recent Duels",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                items(recentDuels, key = { it.id }) { duel ->
                    Surface(
                        color = CardSlate,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderSlate),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${duel.matchTitle} vs ${duel.bot.displayName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${duel.format.label} • You ${duel.userTotalPoints} vs AI ${duel.aiTotalPoints} pts",
                                    style = TabularNumberStyle.copy(fontSize = 11.sp),
                                    color = TextSecondary
                                )
                            }
                            val net = duel.returnedCoins - duel.stakeCoins
                            Surface(
                                color = when (duel.outcome) {
                                    DuelOutcome.YOU_WIN -> NeonLimeDark
                                    DuelOutcome.AI_WINS -> RoseDangerDark
                                    DuelOutcome.TIE -> AmberGoldDark
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = when (duel.outcome) {
                                        DuelOutcome.YOU_WIN -> "WON +$net"
                                        DuelOutcome.AI_WINS -> "LOST -${duel.stakeCoins}"
                                        DuelOutcome.TIE -> "TIE 0"
                                    },
                                    style = TabularNumberStyle.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = when (duel.outcome) {
                                        DuelOutcome.YOU_WIN -> NeonLime
                                        DuelOutcome.AI_WINS -> RoseDanger
                                        DuelOutcome.TIE -> AmberGold
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Power 5 Player Swap Dialog
    if (swapTargetPlayer != null) {
        val target = swapTargetPlayer!!
        val candidates = allPlayers.filter { p ->
            p.role == target.role && p.id !in userPower5Ids
        }
        Dialog(onDismissRequest = { swapTargetPlayer = null }) {
            Surface(
                color = ElevatedSlate,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderBright)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Swap ${target.name} (${target.role.shortName})",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(10.dp))
                    candidates.forEach { cand ->
                        Surface(
                            color = CardSlate,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderSlate),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onSwapPower5Player(target.id, cand)
                                    swapTargetPlayer = null
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${cand.name} (${cand.teamCode})",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Avg ${cand.avgPoints}",
                                    style = TabularNumberStyle.copy(fontSize = 12.sp),
                                    color = NeonLime
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DuelResultCard(
    result: DuelResult,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val bannerColor = when (result.outcome) {
        DuelOutcome.YOU_WIN -> NeonLimeDark
        DuelOutcome.AI_WINS -> RoseDangerDark
        DuelOutcome.TIE -> AmberGoldDark
    }
    val accentColor = when (result.outcome) {
        DuelOutcome.YOU_WIN -> NeonLime
        DuelOutcome.AI_WINS -> RoseDanger
        DuelOutcome.TIE -> AmberGold
    }
    val titleText = when (result.outcome) {
        DuelOutcome.YOU_WIN -> "YOU WIN! +${formatCoins(result.returnedCoins)} Coins"
        DuelOutcome.AI_WINS -> "AI WINS! (-${formatCoins(result.stakeCoins)} Coins)"
        DuelOutcome.TIE -> "TIE! ${formatCoins(result.stakeCoins)} Coins Returned"
    }

    Surface(
        color = bannerColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, accentColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("duel_result_banner")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = accentColor
                    )
                    Text(
                        text = "You: ${result.userTotalPoints} pts  vs  ${result.bot.displayName}: ${result.aiTotalPoints} pts",
                        style = TabularNumberStyle.copy(fontSize = 12.sp),
                        color = TextPrimary
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = "Toggle breakdown",
                    tint = TextPrimary
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = BorderBright)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Your Squad Breakdown",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonLime
                    )
                    Spacer(Modifier.height(4.dp))
                    result.userBreakdown.forEach { row ->
                        PlayerBreakdownRow(row)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "${result.bot.displayName} Breakdown",
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricCyan
                    )
                    Spacer(Modifier.height(4.dp))
                    result.aiBreakdown.forEach { row ->
                        PlayerBreakdownRow(row)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerBreakdownRow(row: PlayerSimulationPoints) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = row.player.name + if (row.isCaptain) " (C 2x)" else "",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${row.runs}r (${row.fours}x4, ${row.sixes}x6) • ${row.wickets}w • ${row.fieldingPoints} fld",
                style = TabularNumberStyle.copy(fontSize = 10.sp),
                color = TextSecondary
            )
        }
        Text(
            text = "${row.finalPoints} pts",
            style = TabularNumberStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
            color = if (row.isCaptain) AmberGold else TextPrimary
        )
    }
}
