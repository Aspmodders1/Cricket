package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppTab
import com.example.model.MatchStatus
import com.example.ui.components.ActivityFeedModal
import com.example.ui.components.AdminPinLockModal
import com.example.ui.components.OverPulseBottomBar
import com.example.ui.components.OverPulseTopBar
import com.example.ui.components.ToastBanner
import com.example.ui.screens.AdminPanelModal
import com.example.ui.screens.AiDuelScreen
import com.example.ui.screens.MatchesScreen
import com.example.ui.screens.PredictScreen
import com.example.ui.screens.ProfileDialog
import com.example.ui.screens.RewardedAdModal
import com.example.ui.screens.TeamBuilderModal
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldDark
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.OverPulseTheme
import com.example.ui.theme.TextPrimary
import com.example.viewmodel.OverPulseViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(MidnightSlate.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(MidnightSlate.toArgb())
        )
        setContent {
            OverPulseTheme {
                OverPulseApp()
            }
        }
    }
}

@Composable
fun OverPulseApp(viewModel: OverPulseViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val hasLiveMatch = state.matches.any { it.status == MatchStatus.LIVE }
    var showProfile by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MidnightSlate,
            topBar = {
                Column {
                    OverPulseTopBar(
                        coins = state.coins,
                        unreadCount = state.unreadActivityCount,
                        isAdminUnlocked = state.isAdminUnlocked,
                        onCoinClick = {
                            if (!state.dailyBonusClaimed) {
                                viewModel.claimDailyBonus()
                            } else {
                                viewModel.selectTab(AppTab.WALLET)
                            }
                        },
                        onAdminClick = viewModel::openAdminEntry,
                        onActivityClick = viewModel::openActivityModal,
                        onProfileClick = { showProfile = true }
                    )
                    if (state.adminConfig.announcementEnabled) {
                        Surface(
                            color = AmberGoldDark,
                            border = BorderStroke(0.5.dp, AmberGold.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Campaign,
                                    contentDescription = null,
                                    tint = AmberGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = state.adminConfig.announcementText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                OverPulseBottomBar(
                    activeTab = state.activeTab,
                    hasLiveMatch = hasLiveMatch,
                    onSelectTab = viewModel::selectTab
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (state.activeTab) {
                    AppTab.MATCHES -> MatchesScreen(
                        matches = state.matches,
                        savedTeams = state.savedTeams,
                        selectedFilter = state.selectedFilter,
                        searchQuery = state.matchSearchQuery,
                        onSelectFilter = viewModel::selectMatchFilter,
                        onSearchChange = viewModel::updateSearchQuery,
                        onCreateOrEditTeam = viewModel::openTeamBuilder,
                        onOpenOverArena = viewModel::openOverArenaForMatch,
                        onOpenAiDuel = viewModel::openAiDuelForMatch,
                        onDeleteTeam = viewModel::deleteSavedTeam,
                        onDuplicateTeam = viewModel::duplicateSavedTeam,
                        onUseTeamInDuel = viewModel::useSavedTeamInAiDuel
                    )
                    AppTab.PREDICT -> PredictScreen(
                        matches = state.matches,
                        selectedMatch = state.selectedPredictMatch,
                        userCoins = state.coins,
                        streak = state.streak,
                        autoPlayOvers = state.autoPlayOvers,
                        selectedMarketOptions = state.selectedMarketOptions,
                        stakeCoins = state.predictStake,
                        activePredictions = state.activePredictions,
                        overHistory = state.overHistory,
                        liveGeminiTip = state.adminConfig.liveGeminiTip,
                        onSelectMatch = viewModel::selectPredictMatch,
                        onToggleAutoPlay = viewModel::toggleAutoPlayOvers,
                        onToggleOption = viewModel::togglePredictionOption,
                        onChangeStake = viewModel::setPredictStake,
                        onLockPrediction = viewModel::lockSelectedPredictions,
                        onSimulateOver = viewModel::simulateNextOverManual
                    )
                    AppTab.AI_DUEL -> AiDuelScreen(
                        matches = state.matches,
                        selectedMatch = state.selectedDuelMatch,
                        selectedBot = state.selectedBot,
                        duelFormat = state.duelFormat,
                        duelStake = state.duelStake,
                        userPower5Ids = state.userPower5Ids,
                        userPower5CaptainId = state.userPower5CaptainId,
                        savedTeams = state.savedTeams,
                        selectedFullXiTeamId = state.selectedFullXiTeamId,
                        latestResult = state.latestDuelResult,
                        recentDuels = state.recentDuels,
                        onSelectMatch = viewModel::selectDuelMatch,
                        onSelectBot = viewModel::selectBot,
                        onSelectFormat = viewModel::selectDuelFormat,
                        onSelectStake = viewModel::selectDuelStake,
                        onRefreshPower5 = { viewModel.refreshDefaultPower5ForMatch(state.selectedDuelMatchId) },
                        onSetPower5Captain = viewModel::toggleUserPower5Captain,
                        onSwapPower5Player = viewModel::swapPower5Player,
                        onSelectSavedTeam = viewModel::selectSavedTeamForDuel,
                        onQuickBuildXi = viewModel::quickBuildFullXiForDuel,
                        onOpenTeamBuilder = { matchId -> viewModel.openTeamBuilder(matchId, null) },
                        onPlayDuel = viewModel::playAiDuel
                    )
                    AppTab.WALLET -> WalletScreen(
                        coins = state.coins,
                        streak = state.streak,
                        totalPoints = state.totalPoints,
                        duelRankPoints = state.duelRankPoints,
                        dailyBonusClaimed = state.dailyBonusClaimed,
                        rewardedAdCoins = state.adminConfig.rewardedAdCoins,
                        streakShieldCount = state.streakShieldCount,
                        hasNeonProfileFrame = state.hasNeonProfileFrame,
                        proTipPassRemaining = state.proTipPassRemaining,
                        rewards = state.rewards,
                        baseLeaderboard = state.leaderboard,
                        isAdminUnlocked = state.isAdminUnlocked,
                        onClaimDailyBonus = viewModel::claimDailyBonus,
                        onWatchRewardedAd = viewModel::openRewardedAdModal,
                        onRedeemReward = viewModel::redeemVirtualReward,
                        onOpenAdminPanel = viewModel::openAdminEntry
                    )
                }

                // Non-blocking Toast Banner above bottom nav
                ToastBanner(
                    toast = state.toast,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                )
            }
        }

        if (showProfile) ProfileDialog(onDismiss = { showProfile = false })

        // 11-Player Team Builder Modal
        val builderMatchId = state.teamBuilderMatchId
        if (builderMatchId != null) {
            val match = state.matches.firstOrNull { it.id == builderMatchId }
            if (match != null) {
                val existingTeam = state.editingSavedTeamId?.let { id ->
                    state.savedTeams.firstOrNull { it.id == id }
                }
                TeamBuilderModal(
                    match = match,
                    existingTeam = existingTeam,
                    onDismiss = viewModel::closeTeamBuilder,
                    onSaveTeam = { playerIds, capId, viceId, credits ->
                        viewModel.saveTeam(
                            matchId = match.id,
                            playerIds = playerIds,
                            captainId = capId,
                            viceCaptainId = viceId,
                            totalCreditsUsed = credits,
                            editingTeamId = state.editingSavedTeamId
                        )
                    }
                )
            }
        }

        // Activity Feed Modal
        if (state.showActivityModal) {
            ActivityFeedModal(
                activities = state.activities,
                onDismiss = viewModel::closeActivityModal
            )
        }

        // Rewarded Ad Modal
        if (state.showRewardedAdModal) {
            RewardedAdModal(
                rewardCoins = state.adminConfig.rewardedAdCoins,
                onDismiss = viewModel::closeRewardedAdModal,
                onClaimComplete = viewModel::claimRewardedAdCoins
            )
        }

        // Admin PIN Lock Modal
        if (state.showAdminPinModal) {
            AdminPinLockModal(
                onDismiss = viewModel::closeAdminPinModal,
                onVerifyPin = viewModel::submitAdminPin
            )
        }

        // Full Admin Panel Modal
        if (state.showAdminPanelModal) {
            AdminPanelModal(
                adminConfig = state.adminConfig,
                matches = state.matches,
                savedTeamsCount = state.savedTeams.size,
                predictionsLockedCount = state.activePredictions.size,
                duelsPlayedCount = state.recentDuels.size,
                oversSettledCount = state.overHistory.size,
                userCoins = state.coins,
                onDismiss = viewModel::closeAdminPanelModal,
                onSaveAndTestGemini = viewModel::saveAndTestGemini,
                onSaveAndTestFeed = viewModel::saveAndTestLiveScoreFeed,
                onSaveAllKeys = viewModel::saveAllAdminKeys,
                onClearAllKeys = viewModel::clearAllAdminKeys,
                onAddMatch = viewModel::adminAddMatch,
                onUpdateMatchStatus = viewModel::adminUpdateMatchStatus,
                onAutoSim3Overs = viewModel::adminAutoSimThreeOvers,
                onSelectOverPreset = viewModel::adminSetOverPreset,
                onGrantBonusCoins = viewModel::adminGrantBonusCoins,
                onResetDemoData = viewModel::adminResetDemoData,
                onAddRewardItem = viewModel::adminAddRewardItem,
                onSetRewardedAdCoins = viewModel::adminSetRewardedAdCoins,
                onUpdateAnnouncement = viewModel::adminUpdateAnnouncement
            )
        }
    }
}
