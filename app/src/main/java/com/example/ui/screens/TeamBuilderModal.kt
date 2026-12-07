package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.window.DialogProperties
import com.example.data.CricketCatalog
import com.example.data.OverPulseEngine
import com.example.model.CricketMatch
import com.example.model.Player
import com.example.model.PlayerRole
import com.example.model.SavedTeam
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
fun TeamBuilderModal(
    match: CricketMatch,
    existingTeam: SavedTeam?,
    onDismiss: () -> Unit,
    onSaveTeam: (
        playerIds: List<String>,
        captainId: String,
        viceCaptainId: String,
        totalCreditsUsed: Double
    ) -> Unit
) {
    val allPlayers = remember(match.id) { CricketCatalog.playersForMatch(match) }
    val selectedPlayers = remember(match.id, existingTeam?.id) {
        mutableStateListOf<Player>().apply {
            if (existingTeam != null) {
                addAll(existingTeam.playerIds.mapNotNull { id -> allPlayers.firstOrNull { it.id == id } })
            }
        }
    }
    var activeRole by remember { mutableStateOf(PlayerRole.WK) }
    var isCaptainStep by remember { mutableStateOf(false) }
    var captainId by remember(existingTeam?.id) { mutableStateOf(existingTeam?.captainId.orEmpty()) }
    var viceCaptainId by remember(existingTeam?.id) { mutableStateOf(existingTeam?.viceCaptainId.orEmpty()) }
    var smartPickNote by remember { mutableStateOf<String?>(null) }
    var inlineWarning by remember { mutableStateOf<String?>(null) }

    val usedCredits = OverPulseEngine.round1(selectedPlayers.sumOf { it.credits })
    val creditsLeft = OverPulseEngine.round1(100.0 - usedCredits)
    val teamACount = selectedPlayers.count { it.teamCode == match.teamA.code }
    val teamBCount = selectedPlayers.count { it.teamCode == match.teamB.code }
    val isSquadComplete = OverPulseEngine.isSquadValid(selectedPlayers)

    BackHandler {
        if (isCaptainStep) {
            isCaptainStep = false
        } else {
            onDismiss()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = MidnightSlate,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                // Top Builder Header
                Surface(
                    color = CardSlate,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                IconButton(
                                    onClick = {
                                        if (isCaptainStep) isCaptainStep = false else onDismiss()
                                    },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isCaptainStep) Icons.AutoMirrored.Rounded.ArrowBack else Icons.Rounded.Close,
                                        contentDescription = "Back or Close",
                                        tint = TextPrimary
                                    )
                                }
                                Spacer(Modifier.width(4.dp))
                                Column {
                                    Text(
                                        text = if (isCaptainStep) "Choose C (2x) & VC (1.5x)" else match.title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${match.teamA.code}: $teamACount  |  ${match.teamB.code}: $teamBCount  •  Max 7/team",
                                        style = TabularNumberStyle.copy(fontSize = 11.sp),
                                        color = TextSecondary
                                    )
                                }
                            }

                            if (!isCaptainStep) {
                                TextButton(
                                    onClick = {
                                        selectedPlayers.clear()
                                        captainId = ""
                                        viceCaptainId = ""
                                        inlineWarning = null
                                        smartPickNote = null
                                    }
                                ) {
                                    Text("Clear", color = RoseDanger, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Budget & Count Meter
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Players: ${selectedPlayers.size} / 11",
                                style = TabularNumberStyle.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (selectedPlayers.size == 11) NeonLime else TextPrimary
                            )
                            Text(
                                text = "Credits Left: $creditsLeft Cr",
                                style = TabularNumberStyle.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (creditsLeft < 10.0) AmberGold else ElectricCyan
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (selectedPlayers.size / 11f).coerceIn(0f, 1f) },
                            color = if (isSquadComplete) NeonLime else ElectricCyan,
                            trackColor = ElevatedSlate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                    }
                }
                HorizontalDivider(color = BorderSlate)

                if (!isCaptainStep) {
                    // Role Filter Tabs with exact min-max rules
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CardSlate)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PlayerRole.entries.forEach { role ->
                            val count = selectedPlayers.count { it.role == role }
                            val minMet = count >= role.minCount
                            val active = role == activeRole
                            Surface(
                                color = if (active) ElectricCyanDark else ElevatedSlate,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (active) ElectricCyan else if (minMet) NeonLime.copy(alpha = 0.4f) else BorderSlate
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { activeRole = role }
                                    .testTag("role_tab_${role.shortName.lowercase()}")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${role.shortName} ($count)",
                                            style = TabularNumberStyle.copy(
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (active) ElectricCyan else TextPrimary
                                        )
                                        if (minMet) {
                                            Spacer(Modifier.width(3.dp))
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = NeonLime,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${role.minCount}–${role.maxCount}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }

                    // Inline Rule Validation Banner
                    if (inlineWarning != null) {
                        Surface(
                            color = RoseDangerDark,
                            border = BorderStroke(1.dp, RoseDanger.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = RoseDanger,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = inlineWarning!!,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    val rolePlayers = allPlayers.filter { it.role == activeRole }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(rolePlayers, key = { it.id }) { player ->
                            val isSelected = selectedPlayers.any { it.id == player.id }
                            BuilderPlayerRow(
                                player = player,
                                isSelected = isSelected,
                                onToggle = {
                                    if (isSelected) {
                                        selectedPlayers.removeAll { it.id == player.id }
                                        if (captainId == player.id) captainId = ""
                                        if (viceCaptainId == player.id) viceCaptainId = ""
                                        inlineWarning = null
                                    } else {
                                        val check = OverPulseEngine.validateAddPlayer(
                                            currentSelected = selectedPlayers,
                                            candidate = player,
                                            teamACode = match.teamA.code,
                                            teamBCode = match.teamB.code
                                        )
                                        if (check.allowed) {
                                            selectedPlayers.add(player)
                                            inlineWarning = null
                                        } else {
                                            inlineWarning = check.reason
                                        }
                                    }
                                }
                            )
                        }
                    }

                    // Bottom Next CTA
                    Surface(
                        color = CardSlate,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            HorizontalDivider(color = BorderSlate)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isSquadComplete) "Squad Valid (11/11)" else "Pick ${11 - selectedPlayers.size} more players",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isSquadComplete) NeonLime else TextPrimary
                                    )
                                    Text(
                                        text = "Min: 1 WK • 3 BAT • 1 AR • 3 BOWL",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                }
                                Button(
                                    onClick = {
                                        if (captainId.isEmpty() || selectedPlayers.none { it.id == captainId }) {
                                            captainId = selectedPlayers.first().id
                                        }
                                        if (viceCaptainId.isEmpty() || viceCaptainId == captainId || selectedPlayers.none { it.id == viceCaptainId }) {
                                            viceCaptainId = selectedPlayers.first { it.id != captainId }.id
                                        }
                                        isCaptainStep = true
                                    },
                                    enabled = isSquadComplete,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NeonLime,
                                        contentColor = MidnightSlate,
                                        disabledContainerColor = ElevatedSlate,
                                        disabledContentColor = TextMuted
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .height(46.dp)
                                        .testTag("next_captain_step_button")
                                ) {
                                    Text("Next: Pick C & VC", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                } else {
                    // STEP 2: Captain (2x) & Vice-Captain (1.5x)
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            color = ElectricCyanDark,
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "C gets 2x pts • VC gets 1.5x pts",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            val pick = OverPulseEngine.smartPickCaptainAndVice(selectedPlayers, match)
                                            captainId = pick.captainId
                                            viceCaptainId = pick.viceCaptainId
                                            smartPickNote = pick.explanation
                                        },
                                        border = BorderStroke(1.dp, ElectricCyan),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .height(36.dp)
                                            .testTag("smart_ai_pick_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = ElectricCyan,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = "Smart AI Pick",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ElectricCyan
                                        )
                                    }
                                }
                                if (smartPickNote != null) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = smartPickNote!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NeonLime
                                    )
                                }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(selectedPlayers, key = { it.id }) { player ->
                                val isCap = player.id == captainId
                                val isVice = player.id == viceCaptainId
                                Surface(
                                    color = CardSlate,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        when {
                                            isCap -> AmberGold
                                            isVice -> ElectricCyan
                                            else -> BorderSlate
                                        }
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = player.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = "${player.teamCode} • ${player.role.shortName} • Avg ${player.avgPoints} pts",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Surface(
                                                color = if (isCap) AmberGold else ElevatedSlate,
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, if (isCap) AmberGold else BorderBright),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable {
                                                        if (viceCaptainId == player.id) {
                                                            viceCaptainId = captainId
                                                        }
                                                        captainId = player.id
                                                    }
                                                    .testTag("pick_c_${player.id}")
                                            ) {
                                                Text(
                                                    text = "C 2x",
                                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                                    color = if (isCap) MidnightSlate else TextPrimary,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                                )
                                            }
                                            Surface(
                                                color = if (isVice) ElectricCyan else ElevatedSlate,
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, if (isVice) ElectricCyan else BorderBright),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable {
                                                        if (captainId == player.id) {
                                                            captainId = viceCaptainId
                                                        }
                                                        viceCaptainId = player.id
                                                    }
                                                    .testTag("pick_vc_${player.id}")
                                            ) {
                                                Text(
                                                    text = "VC 1.5x",
                                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                                    color = if (isVice) MidnightSlate else TextPrimary,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        val canSave = captainId.isNotEmpty() && viceCaptainId.isNotEmpty() && captainId != viceCaptainId
                        Surface(color = CardSlate, modifier = Modifier.fillMaxWidth()) {
                            Column {
                                HorizontalDivider(color = BorderSlate)
                                Button(
                                    onClick = {
                                        onSaveTeam(
                                            selectedPlayers.map { it.id },
                                            captainId,
                                            viceCaptainId,
                                            usedCredits
                                        )
                                    },
                                    enabled = canSave,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NeonLime,
                                        contentColor = MidnightSlate
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                        .height(48.dp)
                                        .testTag("save_team_button")
                                ) {
                                    Text("Save Team", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BuilderPlayerRow(
    player: Player,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        color = if (isSelected) NeonLimeDark.copy(alpha = 0.55f) else CardSlate,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (isSelected) NeonLime.copy(alpha = 0.65f) else BorderSlate),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle)
            .testTag("player_row_${player.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = player.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        color = ElevatedSlate,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = player.teamCode,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ElectricCyan,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Avg ${player.avgPoints} pts • ${player.selectionPct}% sel",
                        style = TabularNumberStyle.copy(fontSize = 11.sp),
                        color = TextSecondary
                    )
                    player.tags.firstOrNull()?.let { tag ->
                        Surface(
                            color = AmberGoldDark,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = AmberGold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${player.credits} Cr",
                    style = TabularNumberStyle.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary
                )
                Spacer(Modifier.width(10.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) RoseDangerDark else NeonLimeDark)
                ) {
                    Icon(
                        imageVector = if (isSelected) Icons.Rounded.Remove else Icons.Rounded.Add,
                        contentDescription = if (isSelected) "Remove ${player.name}" else "Add ${player.name}",
                        tint = if (isSelected) RoseDanger else NeonLime,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
