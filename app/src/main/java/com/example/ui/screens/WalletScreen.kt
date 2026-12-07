package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.LeaderboardEntry
import com.example.model.VirtualRewardItem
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
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun WalletScreen(
    coins: Int,
    streak: Int,
    totalPoints: Int,
    duelRankPoints: Int,
    dailyBonusClaimed: Boolean,
    rewardedAdCoins: Int,
    streakShieldCount: Int,
    hasNeonProfileFrame: Boolean,
    proTipPassRemaining: Int,
    rewards: List<VirtualRewardItem>,
    baseLeaderboard: List<LeaderboardEntry>,
    isAdminUnlocked: Boolean,
    onClaimDailyBonus: () -> Unit,
    onWatchRewardedAd: () -> Unit,
    onRedeemReward: (String) -> Unit,
    onOpenAdminPanel: () -> Unit
) {
    var leaderboardTab by remember { mutableIntStateOf(0) } // 0 = Global Top, 1 = AI Duel Rank

    val combinedLeaderboard = remember(baseLeaderboard, totalPoints, duelRankPoints, streak, leaderboardTab) {
        val userEntry = LeaderboardEntry(
            rank = 0,
            initials = "YOU",
            name = "You (OverPulse)",
            streak = streak,
            points = totalPoints,
            duelRankPoints = duelRankPoints,
            isCurrentUser = true
        )
        val sorted = (baseLeaderboard + userEntry).sortedByDescending {
            if (leaderboardTab == 0) it.points else it.duelRankPoints
        }
        sorted.mapIndexed { idx, entry -> entry.copy(rank = idx + 1) }
    }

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
            // Virtual Coin Wallet & Streak Card
            item {
                Surface(
                    color = CardSlate,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "VIRTUAL COIN WALLET",
                                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                                    color = AmberGold
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.MonetizationOn,
                                        contentDescription = null,
                                        tint = AmberGold,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = formatCoins(coins),
                                        style = TabularNumberStyle.copy(
                                            fontSize = 30.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = TextPrimary,
                                        modifier = Modifier.testTag("wallet_coin_balance")
                                    )
                                }
                            }

                            Surface(
                                color = AmberGoldDark,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = AmberGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "$streak Day Streak",
                                        style = TabularNumberStyle.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = AmberGold
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Active perks / points strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = ElevatedSlate,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Points: ${formatCoins(totalPoints)}",
                                    style = TabularNumberStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                                    color = NeonLime,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Surface(
                                color = ElevatedSlate,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Shields: $streakShieldCount • Tips: $proTipPassRemaining",
                                    style = TabularNumberStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                                    color = ElectricCyan,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onClaimDailyBonus,
                                enabled = !dailyBonusClaimed,
                                border = BorderStroke(
                                    1.dp,
                                    if (dailyBonusClaimed) BorderSlate else AmberGold
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("claim_daily_bonus_button")
                            ) {
                                Icon(
                                    imageVector = if (dailyBonusClaimed) Icons.Rounded.CheckCircle else Icons.Rounded.CardGiftcard,
                                    contentDescription = null,
                                    tint = if (dailyBonusClaimed) TextMuted else AmberGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (dailyBonusClaimed) "Claimed Today" else "Daily +100",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    color = if (dailyBonusClaimed) TextMuted else AmberGold,
                                    maxLines = 1
                                )
                            }

                            Button(
                                onClick = onWatchRewardedAd,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonLime,
                                    contentColor = MidnightSlate
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .weight(1.15f)
                                    .height(46.dp)
                                    .testTag("watch_rewarded_ad_button")
                            ) {
                                Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Watch Ad +$rewardedAdCoins",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Admin Panel Entry Card (Second Prominent Entry Point)
            item {
                Surface(
                    color = ElectricCyanDark.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenAdminPanel)
                        .testTag("wallet_admin_panel_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ElevatedSlate)
                            ) {
                                Icon(
                                    imageVector = if (isAdminUnlocked) Icons.Rounded.AdminPanelSettings else Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = if (isAdminUnlocked) NeonLime else ElectricCyan
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Admin Panel",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (isAdminUnlocked) "Unlocked • API Keys, Matches & Sim Controls" else "PIN Protected (@Bhiraj1234) • Keys, Matches & Sim",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Surface(
                            color = if (isAdminUnlocked) NeonLime else ElectricCyan,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (isAdminUnlocked) "Open" else "Unlock",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MidnightSlate,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Virtual Rewards Store Header + Free-to-Play Notice
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Virtual Rewards & Perks Store",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Surface(
                        color = ElevatedSlate,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, BorderSlate),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Free-to-Play Virtual Rewards & Promotional Demo Vouchers only. No real-money wagering or cash payouts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Rewards Items
            items(rewards, key = { it.id }) { reward ->
                Surface(
                    color = CardSlate,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (reward.isRedeemed) NeonLime.copy(alpha = 0.5f) else BorderSlate
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        color = ElevatedSlate,
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = reward.categoryTag,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = ElectricCyan,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = reward.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = reward.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { onRedeemReward(reward.id) },
                                enabled = !reward.isRedeemed,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (reward.isRedeemed) NeonLimeDark else AmberGold,
                                    contentColor = if (reward.isRedeemed) NeonLime else MidnightSlate,
                                    disabledContainerColor = NeonLimeDark,
                                    disabledContentColor = NeonLime
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("redeem_${reward.id}")
                            ) {
                                Text(
                                    text = if (reward.isRedeemed) "Owned" else "${formatCoins(reward.costCoins)}",
                                    style = TabularNumberStyle.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        if (!reward.generatedCode.isNullOrBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                color = NeonLimeDark,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Demo Voucher Code:",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = reward.generatedCode,
                                        style = TabularNumberStyle.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = NeonLime
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Leaderboard Section
            item {
                Column(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Leaderboard",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Global Top", "AI Duel Rank").forEachIndexed { idx, label ->
                                val active = leaderboardTab == idx
                                Surface(
                                    color = if (active) ElectricCyan else CardSlate,
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(1.dp, if (active) ElectricCyan else BorderSlate),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { leaderboardTab = idx }
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (active) MidnightSlate else TextSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            items(combinedLeaderboard, key = { "${it.name}_${it.rank}" }) { entry ->
                val isYou = entry.isCurrentUser
                Surface(
                    color = if (isYou) NeonLimeDark.copy(alpha = 0.55f) else CardSlate,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        if (isYou) 1.5.dp else 1.dp,
                        if (isYou) NeonLime else BorderSlate
                    ),
                    modifier = Modifier.fillMaxWidth()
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
                            Text(
                                text = "#${entry.rank}",
                                style = TabularNumberStyle.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (entry.rank <= 3) AmberGold else TextSecondary,
                                modifier = Modifier.width(28.dp)
                            )
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isYou) ElectricCyanDark else ElevatedSlate)
                                    .then(
                                        if (isYou && hasNeonProfileFrame) {
                                            Modifier.border(
                                                2.dp,
                                                Brush.linearGradient(listOf(NeonLime, ElectricCyan)),
                                                CircleShape
                                            )
                                        } else {
                                            Modifier.border(1.dp, BorderBright, CircleShape)
                                        }
                                    )
                            ) {
                                Text(
                                    text = entry.initials.take(3),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isYou) NeonLime else TextPrimary
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = entry.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isYou) NeonLime else TextPrimary
                                    )
                                    if (isYou && hasNeonProfileFrame) {
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.Verified,
                                            contentDescription = "Neon frame",
                                            tint = ElectricCyan,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "🔥 ${entry.streak} streak",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AmberGold
                                )
                            }
                        }

                        Text(
                            text = "${formatCoins(if (leaderboardTab == 0) entry.points else entry.duelRankPoints)} pts",
                            style = TabularNumberStyle.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isYou) NeonLime else ElectricCyan
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RewardedAdModal(
    rewardCoins: Int,
    onDismiss: () -> Unit,
    onClaimComplete: () -> Unit
) {
    var progress by remember { mutableFloatStateOf(0f) }
    var secondsLeft by remember { mutableIntStateOf(3) }

    LaunchedEffect(Unit) {
        val steps = 30
        repeat(steps) { idx ->
            delay(100L)
            progress = (idx + 1) / steps.toFloat()
            secondsLeft = ((steps - idx - 1) / 10) + if ((steps - idx - 1) % 10 > 0) 1 else 0
        }
        secondsLeft = 0
    }

    Dialog(
        onDismissRequest = { if (secondsLeft == 0) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = ElevatedSlate,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sponsor Spotlight",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ElectricCyan
                    )
                    if (secondsLeft == 0) {
                        IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close ad", tint = TextSecondary)
                        }
                    } else {
                        Text(
                            text = "${secondsLeft}s",
                            style = TabularNumberStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                            color = AmberGold
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderBright),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_sponsor_cricgear),
                            contentDescription = "CricGear Pro sponsor banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            MidnightSlate.copy(alpha = 0.2f),
                                            MidnightSlate.copy(alpha = 0.9f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "CRICGEAR PRO",
                                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.sp),
                                color = NeonLime
                            )
                            Text(
                                text = "Pro-Grade Willow Bats & Match-Night Kits",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    color = NeonLime,
                    trackColor = CardSlate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                )

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = onClaimComplete,
                    enabled = secondsLeft == 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonLime,
                        contentColor = MidnightSlate,
                        disabledContainerColor = CardSlate,
                        disabledContentColor = TextMuted
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("claim_ad_reward_button")
                ) {
                    Icon(Icons.Rounded.Stars, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (secondsLeft == 0) "Claim +$rewardCoins Coins" else "Reward ready in ${secondsLeft}s...",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
