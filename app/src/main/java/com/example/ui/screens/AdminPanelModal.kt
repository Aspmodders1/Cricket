package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AdminConfig
import com.example.model.ApiConnectionStatus
import com.example.model.CricketMatch
import com.example.model.MatchFormat
import com.example.model.MatchStatus
import com.example.model.OverPreset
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
fun AdminPanelModal(
    adminConfig: AdminConfig,
    matches: List<CricketMatch>,
    savedTeamsCount: Int,
    predictionsLockedCount: Int,
    duelsPlayedCount: Int,
    oversSettledCount: Int,
    userCoins: Int,
    onDismiss: () -> Unit,
    onSaveAndTestGemini: (String) -> Unit,
    onSaveAndTestFeed: (String, String) -> Unit,
    onSaveAllKeys: (String, String, String, String, String) -> Unit,
    onClearAllKeys: () -> Unit,
    onAddMatch: (String, String, MatchFormat, String, String, MatchStatus) -> Unit,
    onUpdateMatchStatus: (String, MatchStatus) -> Unit,
    onAutoSim3Overs: () -> Unit,
    onSelectOverPreset: (OverPreset) -> Unit,
    onGrantBonusCoins: (Int) -> Unit,
    onResetDemoData: () -> Unit,
    onAddRewardItem: (String, Int, String) -> Unit,
    onSetRewardedAdCoins: (Int) -> Unit,
    onUpdateAnnouncement: (Boolean, String) -> Unit
) {
    var activeSection by remember { mutableIntStateOf(0) }
    val sections = listOf("API Keys", "Matches", "Auto-Sim", "Economy", "Metrics")

    BackHandler(onBack = onDismiss)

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
                // Header
                Surface(color = CardSlate, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = NeonLime,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "OverPulse Admin Panel",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "PIN Verified (@Bhiraj1234)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonLime
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close Admin Panel", tint = TextPrimary)
                        }
                    }
                }
                HorizontalDivider(color = BorderSlate)

                // Section Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sections.forEachIndexed { idx, label ->
                        val active = activeSection == idx
                        Surface(
                            color = if (active) ElectricCyan else CardSlate,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, if (active) ElectricCyan else BorderSlate),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { activeSection = idx }
                                .testTag("admin_tab_${label.lowercase().replace(" ", "_")}")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                color = if (active) MidnightSlate else TextPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (activeSection) {
                        0 -> item {
                            AdminApiKeysSection(
                                adminConfig = adminConfig,
                                onSaveAndTestGemini = onSaveAndTestGemini,
                                onSaveAndTestFeed = onSaveAndTestFeed,
                                onSaveAllKeys = onSaveAllKeys,
                                onClearAllKeys = onClearAllKeys
                            )
                        }
                        1 -> item {
                            AdminMatchesSection(
                                matches = matches,
                                onAddMatch = onAddMatch,
                                onUpdateMatchStatus = onUpdateMatchStatus
                            )
                        }
                        2 -> item {
                            AdminAutoSimSection(
                                currentPreset = adminConfig.nextOverPreset,
                                onAutoSim3Overs = onAutoSim3Overs,
                                onSelectPreset = onSelectOverPreset,
                                onGrantBonusCoins = onGrantBonusCoins,
                                onResetDemoData = onResetDemoData
                            )
                        }
                        3 -> item {
                            AdminEconomySection(
                                adminConfig = adminConfig,
                                onAddRewardItem = onAddRewardItem,
                                onSetRewardedAdCoins = onSetRewardedAdCoins,
                                onUpdateAnnouncement = onUpdateAnnouncement
                            )
                        }
                        else -> item {
                            AdminMetricsSection(
                                savedTeamsCount = savedTeamsCount,
                                predictionsLockedCount = predictionsLockedCount,
                                duelsPlayedCount = duelsPlayedCount,
                                oversSettledCount = oversSettledCount,
                                userCoins = userCoins,
                                geminiStatus = adminConfig.geminiStatus,
                                liveFeedStatus = adminConfig.liveScoreStatus
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminApiKeysSection(
    adminConfig: AdminConfig,
    onSaveAndTestGemini: (String) -> Unit,
    onSaveAndTestFeed: (String, String) -> Unit,
    onSaveAllKeys: (String, String, String, String, String) -> Unit,
    onClearAllKeys: () -> Unit
) {
    var geminiKey by remember(adminConfig.geminiApiKey) { mutableStateOf(adminConfig.geminiApiKey) }
    var showGemini by remember { mutableStateOf(false) }
    var liveScoreKey by remember(adminConfig.liveScoreApiKey) { mutableStateOf(adminConfig.liveScoreApiKey) }
    var liveScoreUrl by remember(adminConfig.liveScoreEndpoint) { mutableStateOf(adminConfig.liveScoreEndpoint) }
    var adMobId by remember(adminConfig.adMobAppId) { mutableStateOf(adminConfig.adMobAppId) }
    var webhookKey by remember(adminConfig.backendWebhookKey) { mutableStateOf(adminConfig.backendWebhookKey) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Gemini Card
        Surface(
            color = CardSlate,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Gemini AI API Key", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    StatusPill(adminConfig.geminiStatus)
                }
                OutlinedTextField(
                    value = geminiKey,
                    onValueChange = { geminiKey = it },
                    label = { Text("Enter AIza... key (optional)") },
                    singleLine = true,
                    visualTransformation = if (showGemini) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showGemini = !showGemini }) {
                            Icon(
                                imageVector = if (showGemini) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Show/hide Gemini key",
                                tint = TextSecondary
                            )
                        }
                    },
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onSaveAndTestGemini(geminiKey) },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = MidnightSlate),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save & Test Gemini", style = MaterialTheme.typography.labelLarge)
                }
                if (adminConfig.liveGeminiTip.isNotBlank()) {
                    Text(
                        text = "Tip Preview: ${adminConfig.liveGeminiTip}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ElectricCyan
                    )
                }
            }
        }

        // Live Cricket Score Feed Card
        Surface(
            color = CardSlate,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Live Cricket Score API", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    StatusPill(adminConfig.liveScoreStatus)
                }
                OutlinedTextField(
                    value = liveScoreKey,
                    onValueChange = { liveScoreKey = it },
                    label = { Text("Cricket Score API Key") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = liveScoreUrl,
                    onValueChange = { liveScoreUrl = it },
                    label = { Text("Endpoint URL (https://...)") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { onSaveAndTestFeed(liveScoreKey, liveScoreUrl) },
                    border = BorderStroke(1.dp, ElectricCyan),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Text("Save & Test Feed", style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
                }
            }
        }

        // AdMob / Webhook Keys
        Surface(
            color = CardSlate,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("AdMob / Sponsor & Backend Keys", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                OutlinedTextField(
                    value = adMobId,
                    onValueChange = { adMobId = it },
                    label = { Text("AdMob / Sponsor App ID") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = webhookKey,
                    onValueChange = { webhookKey = it },
                    label = { Text("Backend Webhook / DB Key") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            onSaveAllKeys(geminiKey, liveScoreKey, liveScoreUrl, adMobId, webhookKey)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = MidnightSlate),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Save All Keys", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp))
                    }
                    OutlinedButton(
                        onClick = {
                            geminiKey = ""
                            liveScoreKey = ""
                            liveScoreUrl = ""
                            adMobId = ""
                            webhookKey = ""
                            onClearAllKeys()
                        },
                        border = BorderStroke(1.dp, RoseDanger),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(0.8f).height(44.dp)
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = RoseDanger, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Clear Keys", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = RoseDanger)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMatchesSection(
    matches: List<CricketMatch>,
    onAddMatch: (String, String, MatchFormat, String, String, MatchStatus) -> Unit,
    onUpdateMatchStatus: (String, MatchStatus) -> Unit
) {
    var teamA by remember { mutableStateOf("GT") }
    var teamB by remember { mutableStateOf("RR") }
    var venue by remember { mutableStateOf("Narendra Modi Stadium, Ahmedabad") }
    var pitch by remember { mutableStateOf("True Pace • High Scoring") }
    var format by remember { mutableStateOf(MatchFormat.T20) }
    var status by remember { mutableStateOf(MatchStatus.LIVE) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            color = CardSlate,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add New Match", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = teamA,
                        onValueChange = { teamA = it },
                        label = { Text("Team A Code") },
                        singleLine = true,
                        colors = adminFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = teamB,
                        onValueChange = { teamB = it },
                        label = { Text("Team B Code") },
                        singleLine = true,
                        colors = adminFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = venue,
                    onValueChange = { venue = it },
                    label = { Text("Venue / Stadium") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pitch,
                    onValueChange = { pitch = it },
                    label = { Text("Pitch Note") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MatchFormat.entries.forEach { fmt ->
                        val active = format == fmt
                        Surface(
                            color = if (active) ElectricCyan else ElevatedSlate,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { format = fmt }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(
                                    text = fmt.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) MidnightSlate else TextPrimary
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(MatchStatus.LIVE, MatchStatus.UPCOMING).forEach { st ->
                        val active = status == st
                        Surface(
                            color = if (active) NeonLime else ElevatedSlate,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { status = st }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(
                                    text = st.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) MidnightSlate else TextPrimary
                                )
                            }
                        }
                    }
                }
                Button(
                    onClick = { onAddMatch(teamA, teamB, format, venue, pitch, status) },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = MidnightSlate),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Match", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Text("Toggle Existing Match Status", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
        matches.forEach { match ->
            Surface(
                color = CardSlate,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderSlate),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = match.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MatchStatus.entries.forEach { st ->
                            val active = match.status == st
                            Surface(
                                color = if (active) ElectricCyan else ElevatedSlate,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (active) ElectricCyan else BorderBright),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onUpdateMatchStatus(match.id, st) }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 7.dp)) {
                                    Text(
                                        text = st.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (active) MidnightSlate else TextSecondary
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

@Composable
private fun AdminAutoSimSection(
    currentPreset: OverPreset,
    onAutoSim3Overs: () -> Unit,
    onSelectPreset: (OverPreset) -> Unit,
    onGrantBonusCoins: (Int) -> Unit,
    onResetDemoData: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            color = CardSlate,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Auto-Sim & Settlement Controls", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Button(
                    onClick = onAutoSim3Overs,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = MidnightSlate),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Auto-Sim 3 Overs", style = MaterialTheme.typography.labelLarge)
                }

                Text("Next Over Outcome Preset", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                OverPreset.entries.forEach { preset ->
                    val active = currentPreset == preset
                    Surface(
                        color = if (active) ElectricCyanDark else ElevatedSlate,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (active) ElectricCyan else BorderBright),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectPreset(preset) }
                    ) {
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (active) ElectricCyan else TextPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        Surface(
            color = CardSlate,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Test Coins & Demo State", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Button(
                    onClick = { onGrantBonusCoins(1000) },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = MidnightSlate),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Grant +1,000 Test Coins", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onResetDemoData,
                    border = BorderStroke(1.dp, RoseDanger),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = RoseDanger, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reset Demo Data", style = MaterialTheme.typography.labelLarge, color = RoseDanger)
                }
            }
        }
    }
}

@Composable
private fun AdminEconomySection(
    adminConfig: AdminConfig,
    onAddRewardItem: (String, Int, String) -> Unit,
    onSetRewardedAdCoins: (Int) -> Unit,
    onUpdateAnnouncement: (Boolean, String) -> Unit
) {
    var rewardTitle by remember { mutableStateOf("") }
    var rewardCost by remember { mutableStateOf("500") }
    var rewardDesc by remember { mutableStateOf("") }
    var bannerText by remember(adminConfig.announcementText) { mutableStateOf(adminConfig.announcementText) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Rewarded Ad Payout
        Surface(
            color = CardSlate,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Rewarded Ad Coin Payout", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(50, 100, 150, 300, 500).forEach { amt ->
                        val active = adminConfig.rewardedAdCoins == amt
                        Surface(
                            color = if (active) NeonLime else ElevatedSlate,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSetRewardedAdCoins(amt) }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(
                                    text = "$amt",
                                    style = TabularNumberStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                    color = if (active) MidnightSlate else TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Announcement Banner
        Surface(
            color = CardSlate,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("App Announcement Banner", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Switch(
                        checked = adminConfig.announcementEnabled,
                        onCheckedChange = { enabled -> onUpdateAnnouncement(enabled, bannerText) },
                        colors = SwitchDefaults.colors(checkedThumbColor = MidnightSlate, checkedTrackColor = NeonLime)
                    )
                }
                OutlinedTextField(
                    value = bannerText,
                    onValueChange = { bannerText = it },
                    label = { Text("Banner Text") },
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { onUpdateAnnouncement(true, bannerText) },
                    border = BorderStroke(1.dp, ElectricCyan),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(42.dp)
                ) {
                    Text("Publish Announcement", style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
                }
            }
        }

        // Add New Virtual Reward
        Surface(
            color = CardSlate,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add Virtual Reward to Store", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                OutlinedTextField(
                    value = rewardTitle,
                    onValueChange = { rewardTitle = it },
                    label = { Text("Reward Title") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rewardCost,
                    onValueChange = { rewardCost = it.filter { c -> c.isDigit() } },
                    label = { Text("Cost (Coins)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rewardDesc,
                    onValueChange = { rewardDesc = it },
                    label = { Text("Short Description") },
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onAddRewardItem(rewardTitle, rewardCost.toIntOrNull() ?: 0, rewardDesc)
                        rewardTitle = ""
                        rewardDesc = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = MidnightSlate),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Text("Add Virtual Reward", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun AdminMetricsSection(
    savedTeamsCount: Int,
    predictionsLockedCount: Int,
    duelsPlayedCount: Int,
    oversSettledCount: Int,
    userCoins: Int,
    geminiStatus: ApiConnectionStatus,
    liveFeedStatus: ApiConnectionStatus
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Metrics Snapshot", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("Active Coins", formatCoins(userCoins), AmberGold, Modifier.weight(1f))
            MetricCard("Saved Teams", "$savedTeamsCount", NeonLime, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("Active Picks", "$predictionsLockedCount", ElectricCyan, Modifier.weight(1f))
            MetricCard("Overs Settled", "$oversSettledCount", TextPrimary, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("AI Duels Played", "$duelsPlayedCount", ElectricCyan, Modifier.weight(1f))
            MetricCard("Gemini Mode", geminiStatus.label, NeonLime, Modifier.weight(1f))
        }
        MetricCard("Cricket Feed", liveFeedStatus.label, TextSecondary, Modifier.fillMaxWidth())
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CardSlate,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderSlate),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = TabularNumberStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                color = accent
            )
        }
    }
}

@Composable
private fun StatusPill(status: ApiConnectionStatus) {
    val (bg, fg) = when (status) {
        ApiConnectionStatus.CONNECTED_LIVE -> NeonLimeDark to NeonLime
        ApiConnectionStatus.TESTING -> AmberGoldDark to AmberGold
        ApiConnectionStatus.ERROR_FALLBACK -> RoseDangerDark to RoseDanger
        ApiConnectionStatus.DEMO_MODE -> ElectricCyanDark to ElectricCyan
    }
    Surface(color = bg, shape = RoundedCornerShape(6.dp)) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun adminFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ElectricCyan,
    unfocusedBorderColor = BorderBright,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedContainerColor = ElevatedSlate,
    unfocusedContainerColor = ElevatedSlate
)
