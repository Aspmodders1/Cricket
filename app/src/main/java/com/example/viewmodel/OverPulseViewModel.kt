package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminApiTester
import com.example.data.CricketCatalog
import com.example.data.OverPulseEngine
import com.example.model.ActivePrediction
import com.example.model.ActivityLogItem
import com.example.model.AdminConfig
import com.example.model.AiBotProfile
import com.example.model.ApiConnectionStatus
import com.example.model.AppTab
import com.example.model.CricketMatch
import com.example.model.DuelFormat
import com.example.model.DuelOutcome
import com.example.model.DuelResult
import com.example.model.LeaderboardEntry
import com.example.model.LiveMatchState
import com.example.model.MatchFilter
import com.example.model.MatchFormat
import com.example.model.MatchStatus
import com.example.model.OverPreset
import com.example.model.Player
import com.example.model.PredictionMarketType
import com.example.model.PredictionOption
import com.example.model.SavedTeam
import com.example.model.SettledOverRecord
import com.example.model.TeamSide
import com.example.model.ToastMessage
import com.example.model.VirtualRewardItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class OverPulseUiState(
    val activeTab: AppTab = AppTab.MATCHES,
    val coins: Int = 1500,
    val streak: Int = 3,
    val totalPoints: Int = 1840,
    val duelRankPoints: Int = 1480,
    val dailyBonusClaimed: Boolean = false,
    val streakShieldCount: Int = 0,
    val hasNeonProfileFrame: Boolean = false,
    val proTipPassRemaining: Int = 0,
    val matches: List<CricketMatch> = CricketCatalog.initialMatches(),
    val selectedFilter: MatchFilter = MatchFilter.ALL,
    val matchSearchQuery: String = "",
    val savedTeams: List<SavedTeam> = emptyList(),
    val selectedPredictMatchId: String = "ind_aus_t20",
    val autoPlayOvers: Boolean = false,
    val selectedMarketOptions: Map<PredictionMarketType, PredictionOption> = mapOf(
        PredictionMarketType.RUNS_RANGE to PredictionOption.RUNS_11_15
    ),
    val predictStake: Int = 50,
    val activePredictions: List<ActivePrediction> = emptyList(),
    val overHistory: List<SettledOverRecord> = listOf(
        SettledOverRecord(
            id = "seed_over_14",
            matchId = "ind_aus_t20",
            matchLabel = "IND vs AUS",
            overNumber = 14,
            balls = listOf("1", "4", "0", "2", "4", "0"),
            runsScored = 11,
            wicketsLost = 0,
            boundariesHit = 2,
            settledPredictions = listOf(
                com.example.model.SettledPredictionResult("11–15 Runs", 100, 200, true)
            ),
            totalPayout = 200,
            totalStaked = 100
        )
    ),
    val selectedDuelMatchId: String = "ind_aus_t20",
    val selectedBot: AiBotProfile = AiBotProfile.STAT_GURU,
    val duelFormat: DuelFormat = DuelFormat.POWER_5,
    val duelStake: Int = 100,
    val userPower5Ids: List<String> = emptyList(),
    val userPower5CaptainId: String = "",
    val selectedFullXiTeamId: String? = null,
    val latestDuelResult: DuelResult? = null,
    val recentDuels: List<DuelResult> = emptyList(),
    val rewards: List<VirtualRewardItem> = CricketCatalog.initialRewards(),
    val leaderboard: List<LeaderboardEntry> = CricketCatalog.baseLeaderboard(),
    val activities: List<ActivityLogItem> = listOf(
        ActivityLogItem(
            id = "act_1",
            title = "Welcome Bonus Credited",
            detail = "1,500 Free-to-Play Coins ready for Over Arena & AI Duels",
            coinDelta = 1500,
            timestampLabel = "Just now",
            isUnread = true
        ),
        ActivityLogItem(
            id = "act_2",
            title = "Over 14 Settled (IND vs AUS)",
            detail = "11–15 Runs hit! +200 Coins added",
            coinDelta = 200,
            timestampLabel = "2m ago",
            isUnread = true
        )
    ),
    val adminConfig: AdminConfig = AdminConfig(),
    val isAdminUnlocked: Boolean = false,
    val showAdminPinModal: Boolean = false,
    val showAdminPanelModal: Boolean = false,
    val showActivityModal: Boolean = false,
    val showRewardedAdModal: Boolean = false,
    val teamBuilderMatchId: String? = null,
    val editingSavedTeamId: String? = null,
    val toast: ToastMessage? = null
) {
    val unreadActivityCount: Int
        get() = activities.count { it.isUnread }

    val selectedPredictMatch: CricketMatch
        get() = matches.firstOrNull { it.id == selectedPredictMatchId } ?: matches.first()

    val selectedDuelMatch: CricketMatch
        get() = matches.firstOrNull { it.id == selectedDuelMatchId } ?: matches.first()
}

class OverPulseViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(OverPulseUiState())
    val uiState: StateFlow<OverPulseUiState> = _uiState.asStateFlow()

    init {
        // Seed initial Power 5 squad for the default duel match
        refreshDefaultPower5ForMatch("ind_aus_t20")
        startTimers()
    }

    private fun startTimers() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                var overReachedZeroMatchId: String? = null
                _uiState.update { state ->
                    val updatedMatches = state.matches.map { match ->
                        when (match.status) {
                            MatchStatus.UPCOMING -> {
                                val nextCountdown = (match.countdownSeconds - 1L).coerceAtLeast(0L)
                                match.copy(countdownSeconds = nextCountdown)
                            }
                            MatchStatus.LIVE -> {
                                val isSelectedInPredict = match.id == state.selectedPredictMatchId
                                if (isSelectedInPredict) {
                                    val nextOverTimer = match.liveState.countdownSeconds - 1
                                    if (nextOverTimer <= 0) {
                                        overReachedZeroMatchId = match.id
                                        match.copy(liveState = match.liveState.copy(countdownSeconds = 25))
                                    } else {
                                        match.copy(liveState = match.liveState.copy(countdownSeconds = nextOverTimer))
                                    }
                                } else {
                                    match
                                }
                            }
                            MatchStatus.COMPLETED -> match
                        }
                    }
                    state.copy(matches = updatedMatches)
                }

                val matchIdToSettle = overReachedZeroMatchId
                if (matchIdToSettle != null) {
                    val state = _uiState.value
                    val hasActivePicks = state.activePredictions.any { it.matchId == matchIdToSettle }
                    if (state.autoPlayOvers || hasActivePicks) {
                        simulateOverForMatch(matchIdToSettle, silentIfNoPicks = !state.autoPlayOvers)
                    }
                }
            }
        }
    }

    fun showToast(text: String, isError: Boolean = false) {
        val id = System.nanoTime()
        _uiState.update { it.copy(toast = ToastMessage(id, text, isError)) }
        viewModelScope.launch {
            delay(2800L)
            _uiState.update { state ->
                if (state.toast?.id == id) state.copy(toast = null) else state
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectMatchFilter(filter: MatchFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(matchSearchQuery = query) }
    }

    fun openOverArenaForMatch(matchId: String) {
        _uiState.update {
            it.copy(
                selectedPredictMatchId = matchId,
                activeTab = AppTab.PREDICT
            )
        }
    }

    fun openAiDuelForMatch(matchId: String) {
        _uiState.update {
            it.copy(
                selectedDuelMatchId = matchId,
                activeTab = AppTab.AI_DUEL,
                latestDuelResult = null
            )
        }
        refreshDefaultPower5ForMatch(matchId)
    }

    fun openTeamBuilder(matchId: String, editingTeamId: String? = null) {
        _uiState.update {
            it.copy(
                teamBuilderMatchId = matchId,
                editingSavedTeamId = editingTeamId
            )
        }
    }

    fun closeTeamBuilder() {
        _uiState.update {
            it.copy(
                teamBuilderMatchId = null,
                editingSavedTeamId = null
            )
        }
    }

    fun saveTeam(
        matchId: String,
        playerIds: List<String>,
        captainId: String,
        viceCaptainId: String,
        totalCreditsUsed: Double,
        editingTeamId: String?
    ) {
        val match = _uiState.value.matches.firstOrNull { it.id == matchId } ?: return
        val existingCount = _uiState.value.savedTeams.count { it.matchId == matchId }
        val team = SavedTeam(
            id = editingTeamId ?: "team_${System.nanoTime()}",
            matchId = matchId,
            name = "${match.teamA.code}v${match.teamB.code} XI #${if (editingTeamId != null) 1 else existingCount + 1}",
            playerIds = playerIds,
            captainId = captainId,
            viceCaptainId = viceCaptainId,
            totalCreditsUsed = totalCreditsUsed,
            createdAtMillis = System.currentTimeMillis()
        )
        _uiState.update { state ->
            val updated = if (editingTeamId != null) {
                state.savedTeams.map { if (it.id == editingTeamId) team else it }
            } else {
                listOf(team) + state.savedTeams
            }
            state.copy(
                savedTeams = updated,
                teamBuilderMatchId = null,
                editingSavedTeamId = null,
                selectedFullXiTeamId = if (state.selectedDuelMatchId == matchId) team.id else state.selectedFullXiTeamId
            )
        }
        addActivity("Team Saved (${match.teamA.code} vs ${match.teamB.code})", "${team.name} • ${team.totalCreditsUsed} Cr", 0)
        showToast("Team Saved!")
    }

    fun deleteSavedTeam(teamId: String) {
        _uiState.update { state ->
            state.copy(
                savedTeams = state.savedTeams.filterNot { it.id == teamId },
                selectedFullXiTeamId = if (state.selectedFullXiTeamId == teamId) null else state.selectedFullXiTeamId
            )
        }
        showToast("Saved team deleted")
    }

    fun duplicateSavedTeam(team: SavedTeam) {
        val copy = team.copy(
            id = "team_${System.nanoTime()}",
            name = "${team.name} (Copy)",
            createdAtMillis = System.currentTimeMillis()
        )
        _uiState.update { it.copy(savedTeams = listOf(copy) + it.savedTeams) }
        showToast("Team duplicated!")
    }

    fun useSavedTeamInAiDuel(team: SavedTeam) {
        _uiState.update {
            it.copy(
                selectedDuelMatchId = team.matchId,
                duelFormat = DuelFormat.FULL_XI,
                selectedFullXiTeamId = team.id,
                activeTab = AppTab.AI_DUEL,
                latestDuelResult = null
            )
        }
        showToast("Loaded ${team.name} into AI Duel!")
    }

    // ==================== PREDICT TAB ====================

    fun selectPredictMatch(matchId: String) {
        _uiState.update { it.copy(selectedPredictMatchId = matchId) }
    }

    fun toggleAutoPlayOvers(enabled: Boolean) {
        _uiState.update { it.copy(autoPlayOvers = enabled) }
        showToast(if (enabled) "Auto-Play Overs ON" else "Auto-Play Overs OFF")
    }

    fun togglePredictionOption(option: PredictionOption) {
        _uiState.update { state ->
            val current = state.selectedMarketOptions.toMutableMap()
            if (current[option.market] == option) {
                current.remove(option.market)
            } else {
                current[option.market] = option
            }
            state.copy(selectedMarketOptions = current)
        }
    }

    fun setPredictStake(stake: Int) {
        _uiState.update { it.copy(predictStake = stake.coerceAtLeast(1)) }
    }

    fun lockSelectedPredictions() {
        val state = _uiState.value
        val picks = state.selectedMarketOptions.values.toList()
        if (picks.isEmpty()) {
            showToast("Select at least one prediction market", isError = true)
            return
        }
        val stakePerPick = state.predictStake
        val totalCost = stakePerPick * picks.size
        if (state.coins < totalCost) {
            showToast("Insufficient Coins (Need $totalCost)", isError = true)
            return
        }
        val match = state.selectedPredictMatch
        val overNumber = match.liveState.currentOver
        val newActive = picks.map { opt ->
            ActivePrediction(
                id = "pred_${opt.id}_${System.nanoTime()}",
                matchId = match.id,
                overNumber = overNumber,
                option = opt,
                stakeCoins = stakePerPick,
                potentialPayout = (stakePerPick * opt.multiplier).roundToInt()
            )
        }
        _uiState.update { s ->
            s.copy(
                coins = s.coins - totalCost,
                activePredictions = s.activePredictions + newActive,
                selectedMarketOptions = emptyMap()
            )
        }
        addActivity(
            "Prediction Locked (Over $overNumber)",
            "${picks.joinToString(", ") { it.label }} • -$totalCost Coins",
            -totalCost
        )
        showToast("Prediction Locked for Over $overNumber!")
    }

    fun simulateNextOverManual() {
        simulateOverForMatch(_uiState.value.selectedPredictMatchId, silentIfNoPicks = false)
    }

    fun simulateOverForMatch(matchId: String, silentIfNoPicks: Boolean = false) {
        val state = _uiState.value
        val match = state.matches.firstOrNull { it.id == matchId } ?: return
        val outcome = OverPulseEngine.simulateNextOver(
            match = match,
            activePredictions = state.activePredictions,
            preset = state.adminConfig.nextOverPreset
        )

        var shieldConsumed = false
        var newStreak = state.streak
        if (outcome.hadPredictions) {
            if (outcome.anyWon) {
                newStreak += 1
            } else if (outcome.allMissed) {
                if (state.streakShieldCount > 0) {
                    shieldConsumed = true
                } else {
                    newStreak = 0
                }
            }
        }

        val pointsEarned = if (outcome.anyWon) 45 else if (outcome.hadPredictions) 10 else 0
        val record = outcome.settledRecord

        _uiState.update { s ->
            s.copy(
                coins = s.coins + outcome.netWonCoins,
                streak = newStreak,
                streakShieldCount = if (shieldConsumed) (s.streakShieldCount - 1).coerceAtLeast(0) else s.streakShieldCount,
                totalPoints = s.totalPoints + pointsEarned,
                matches = s.matches.map { if (it.id == matchId) outcome.updatedMatch else it },
                activePredictions = s.activePredictions.filterNot { it.matchId == matchId },
                overHistory = listOf(record) + s.overHistory.take(24),
                adminConfig = s.adminConfig.copy(nextOverPreset = OverPreset.NORMAL)
            )
        }

        if (outcome.hadPredictions) {
            val detail = buildString {
                append("Over ${record.overNumber}: ${record.runsScored} runs, ${record.wicketsLost} wkts")
                if (shieldConsumed) append(" • Streak Shield Saved!")
            }
            addActivity(
                title = if (outcome.netWonCoins > 0) "Over ${record.overNumber} Won!" else "Over ${record.overNumber} Settled",
                detail = detail,
                coinDelta = outcome.netWonCoins
            )
            if (!silentIfNoPicks) {
                if (outcome.netWonCoins > 0) {
                    showToast("Over ${record.overNumber}: +${outcome.netWonCoins} Coins Won!")
                } else if (shieldConsumed) {
                    showToast("Over ${record.overNumber} missed — Streak Shield protected your streak!")
                } else {
                    showToast("Over ${record.overNumber}: ${record.runsScored} runs • Better luck next over")
                }
            }
        } else if (!silentIfNoPicks) {
            showToast("Over ${record.overNumber}: ${record.runsScored} Runs, ${record.wicketsLost} Wkt")
        }
    }

    // ==================== AI DUEL TAB ====================

    fun selectDuelMatch(matchId: String) {
        _uiState.update {
            it.copy(
                selectedDuelMatchId = matchId,
                latestDuelResult = null
            )
        }
        refreshDefaultPower5ForMatch(matchId)
    }

    fun selectBot(bot: AiBotProfile) {
        _uiState.update { it.copy(selectedBot = bot, latestDuelResult = null) }
    }

    fun selectDuelFormat(format: DuelFormat) {
        _uiState.update { it.copy(duelFormat = format, latestDuelResult = null) }
    }

    fun selectDuelStake(stake: Int) {
        _uiState.update { it.copy(duelStake = stake) }
    }

    fun selectSavedTeamForDuel(teamId: String) {
        _uiState.update { it.copy(selectedFullXiTeamId = teamId) }
    }

    fun refreshDefaultPower5ForMatch(matchId: String) {
        val match = _uiState.value.matches.firstOrNull { it.id == matchId } ?: return
        val players = CricketCatalog.playersForMatch(match)
        val (squad, captainId) = OverPulseEngine.buildPower5Squad(players, preferAggressive = true)
        _uiState.update {
            it.copy(
                userPower5Ids = squad.map { p -> p.id },
                userPower5CaptainId = captainId
            )
        }
    }

    fun toggleUserPower5Captain(playerId: String) {
        _uiState.update { it.copy(userPower5CaptainId = playerId) }
    }

    fun swapPower5Player(oldPlayerId: String, newPlayer: Player) {
        _uiState.update { state ->
            val updated = state.userPower5Ids.map { if (it == oldPlayerId) newPlayer.id else it }
            val cap = if (state.userPower5CaptainId == oldPlayerId) newPlayer.id else state.userPower5CaptainId
            state.copy(userPower5Ids = updated, userPower5CaptainId = cap)
        }
    }

    fun quickBuildFullXiForDuel() {
        val match = _uiState.value.selectedDuelMatch
        val players = CricketCatalog.playersForMatch(match)
        val (squad, capId) = OverPulseEngine.buildValidFullXISquad(players, match) { p ->
            p.avgPoints.toDouble() + (if ("Hot Form" in p.tags) 10.0 else 0.0)
        }
        val viceId = squad.firstOrNull { it.id != capId }?.id ?: capId
        val credits = OverPulseEngine.round1(squad.sumOf { it.credits })
        saveTeam(
            matchId = match.id,
            playerIds = squad.map { it.id },
            captainId = capId,
            viceCaptainId = viceId,
            totalCreditsUsed = credits,
            editingTeamId = null
        )
    }

    fun playAiDuel() {
        val state = _uiState.value
        if (state.coins < state.duelStake) {
            showToast("Insufficient Coins for ${state.duelStake} Coin Duel", isError = true)
            return
        }
        val match = state.selectedDuelMatch
        val allPlayers = CricketCatalog.playersForMatch(match)

        val userSquadAndCap: Pair<List<Player>, String> = if (state.duelFormat == DuelFormat.POWER_5) {
            val mapped = state.userPower5Ids.mapNotNull { id -> allPlayers.firstOrNull { it.id == id } }
            val validMapped = if (mapped.size == 5) mapped else OverPulseEngine.buildPower5Squad(allPlayers).first
            val cap = if (validMapped.any { it.id == state.userPower5CaptainId }) state.userPower5CaptainId else validMapped.first().id
            validMapped to cap
        } else {
            val saved = state.savedTeams.firstOrNull { it.id == state.selectedFullXiTeamId && it.matchId == match.id }
                ?: state.savedTeams.firstOrNull { it.matchId == match.id }
            if (saved != null) {
                val mapped = saved.playerIds.mapNotNull { id -> allPlayers.firstOrNull { it.id == id } }
                mapped to saved.captainId
            } else {
                OverPulseEngine.buildValidFullXISquad(allPlayers, match) { it.avgPoints.toDouble() }
            }
        }

        val (aiSquad, aiCap) = OverPulseEngine.buildBotSquad(allPlayers, match, state.selectedBot, state.duelFormat)
        val result = OverPulseEngine.simulateDuel(
            match = match,
            bot = state.selectedBot,
            format = state.duelFormat,
            stakeCoins = state.duelStake,
            userSquad = userSquadAndCap.first,
            userCaptainId = userSquadAndCap.second,
            aiSquad = aiSquad,
            aiCaptainId = aiCap
        )

        val netCoinChange = result.returnedCoins - result.stakeCoins
        val rankDelta = when (result.outcome) {
            DuelOutcome.YOU_WIN -> 45
            DuelOutcome.TIE -> 10
            DuelOutcome.AI_WINS -> -10
        }

        _uiState.update { s ->
            s.copy(
                coins = s.coins - result.stakeCoins + result.returnedCoins,
                totalPoints = s.totalPoints + (result.userTotalPoints / 10),
                duelRankPoints = (s.duelRankPoints + rankDelta).coerceAtLeast(100),
                streak = when (result.outcome) {
                    DuelOutcome.YOU_WIN -> s.streak + 1
                    DuelOutcome.AI_WINS -> if (s.streakShieldCount > 0) s.streak else 0
                    DuelOutcome.TIE -> s.streak
                },
                latestDuelResult = result,
                recentDuels = listOf(result) + s.recentDuels.take(15)
            )
        }

        val outcomeLabel = when (result.outcome) {
            DuelOutcome.YOU_WIN -> "YOU WIN vs ${result.bot.displayName}!"
            DuelOutcome.AI_WINS -> "${result.bot.displayName} Won Duel"
            DuelOutcome.TIE -> "Duel Tied!"
        }
        addActivity(
            title = outcomeLabel,
            detail = "${result.userTotalPoints} vs ${result.aiTotalPoints} pts (${result.format.label})",
            coinDelta = netCoinChange
        )
        showToast(
            when (result.outcome) {
                DuelOutcome.YOU_WIN -> "YOU WIN! +${result.returnedCoins} Coins!"
                DuelOutcome.TIE -> "TIE! ${result.stakeCoins} Coins returned"
                DuelOutcome.AI_WINS -> "${result.bot.displayName} edged it (${result.aiTotalPoints} vs ${result.userTotalPoints})"
            },
            isError = result.outcome == DuelOutcome.AI_WINS
        )
    }

    // ==================== WALLET & REWARDS ====================

    fun claimDailyBonus() {
        val state = _uiState.value
        if (state.dailyBonusClaimed) {
            showToast("Daily bonus already claimed today!")
            return
        }
        _uiState.update {
            it.copy(
                coins = it.coins + 100,
                dailyBonusClaimed = true,
                streak = it.streak + 1
            )
        }
        addActivity("Daily Bonus Claimed", "Streak boosted! +100 Coins added", 100)
        showToast("+100 Daily Bonus Coins Added!")
    }

    fun openRewardedAdModal() {
        _uiState.update { it.copy(showRewardedAdModal = true) }
    }

    fun closeRewardedAdModal() {
        _uiState.update { it.copy(showRewardedAdModal = false) }
    }

    fun claimRewardedAdCoins() {
        val rewardAmount = _uiState.value.adminConfig.rewardedAdCoins
        _uiState.update {
            it.copy(
                coins = it.coins + rewardAmount,
                showRewardedAdModal = false
            )
        }
        addActivity("Rewarded Sponsor Ad", "CricGear Pro Spotlight completed", rewardAmount)
        showToast("+$rewardAmount Coins Added!")
    }

    fun redeemVirtualReward(rewardId: String) {
        val state = _uiState.value
        val item = state.rewards.firstOrNull { it.id == rewardId } ?: return
        if (item.isRedeemed && item.id != "rew_streak_shield") {
            showToast("Already redeemed!")
            return
        }
        if (state.coins < item.costCoins) {
            showToast("Insufficient Coins (Need ${item.costCoins})", isError = true)
            return
        }
        val demoCode = if (item.id == "rew_snack_50") "PULSE50-DEMO" else "OP-${item.categoryTag.take(4)}-${(1000..9999).random()}"
        _uiState.update { s ->
            s.copy(
                coins = s.coins - item.costCoins,
                hasNeonProfileFrame = s.hasNeonProfileFrame || item.id == "rew_neon_frame",
                streakShieldCount = if (item.id == "rew_streak_shield") s.streakShieldCount + 1 else s.streakShieldCount,
                proTipPassRemaining = if (item.id == "rew_tip_pass") s.proTipPassRemaining + 3 else s.proTipPassRemaining,
                rewards = s.rewards.map {
                    if (it.id == rewardId) {
                        it.copy(
                            isRedeemed = item.id != "rew_streak_shield",
                            generatedCode = demoCode
                        )
                    } else it
                }
            )
        }
        addActivity("Reward Redeemed: ${item.title}", "Demo code: $demoCode", -item.costCoins)
        showToast("Redeemed ${item.title}!")
    }

    // ==================== ACTIVITY & ADMIN ====================

    fun openActivityModal() {
        _uiState.update { state ->
            state.copy(
                showActivityModal = true,
                activities = state.activities.map { it.copy(isUnread = false) }
            )
        }
    }

    fun closeActivityModal() {
        _uiState.update { it.copy(showActivityModal = false) }
    }

    fun openAdminEntry() {
        if (_uiState.value.isAdminUnlocked) {
            _uiState.update { it.copy(showAdminPanelModal = true) }
        } else {
            _uiState.update { it.copy(showAdminPinModal = true) }
        }
    }

    fun closeAdminPinModal() {
        _uiState.update { it.copy(showAdminPinModal = false) }
    }

    fun closeAdminPanelModal() {
        _uiState.update { it.copy(showAdminPanelModal = false) }
    }

    fun submitAdminPin(pin: String): Boolean {
        return if (pin.trim() == "@Bhiraj1234") {
            _uiState.update {
                it.copy(
                    isAdminUnlocked = true,
                    showAdminPinModal = false,
                    showAdminPanelModal = true
                )
            }
            addActivity("Admin Panel Unlocked", "Session verified with PIN", 0)
            showToast("Admin Unlocked")
            true
        } else {
            false
        }
    }

    fun saveAndTestGemini(apiKey: String) {
        val match = _uiState.value.selectedPredictMatch
        _uiState.update {
            it.copy(
                adminConfig = it.adminConfig.copy(
                    geminiApiKey = apiKey.trim(),
                    geminiStatus = ApiConnectionStatus.TESTING
                )
            )
        }
        viewModelScope.launch {
            val result = AdminApiTester.testGeminiKey(apiKey, match)
            _uiState.update {
                it.copy(
                    adminConfig = it.adminConfig.copy(
                        geminiApiKey = apiKey.trim(),
                        geminiStatus = result.status,
                        liveGeminiTip = result.tipText
                    )
                )
            }
            addActivity("Admin: Gemini Key Tested", result.message, 0)
            showToast(result.message)
        }
    }

    fun saveAndTestLiveScoreFeed(apiKey: String, endpointUrl: String) {
        _uiState.update {
            it.copy(
                adminConfig = it.adminConfig.copy(
                    liveScoreApiKey = apiKey.trim(),
                    liveScoreEndpoint = endpointUrl.trim(),
                    liveScoreStatus = ApiConnectionStatus.TESTING
                )
            )
        }
        viewModelScope.launch {
            val result = AdminApiTester.testCricketFeed(apiKey, endpointUrl)
            _uiState.update {
                it.copy(
                    adminConfig = it.adminConfig.copy(
                        liveScoreStatus = result.status
                    )
                )
            }
            addActivity("Admin: Score Feed Checked", result.message, 0)
            showToast(result.message)
        }
    }

    fun saveAllAdminKeys(
        geminiKey: String,
        liveScoreKey: String,
        liveScoreUrl: String,
        adMobId: String,
        webhookKey: String
    ) {
        _uiState.update {
            it.copy(
                adminConfig = it.adminConfig.copy(
                    geminiApiKey = geminiKey.trim(),
                    liveScoreApiKey = liveScoreKey.trim(),
                    liveScoreEndpoint = liveScoreUrl.trim(),
                    adMobAppId = adMobId.trim(),
                    backendWebhookKey = webhookKey.trim()
                )
            )
        }
        showToast("All API keys saved to session!")
    }

    fun clearAllAdminKeys() {
        _uiState.update {
            it.copy(
                adminConfig = it.adminConfig.copy(
                    geminiApiKey = "",
                    geminiStatus = ApiConnectionStatus.DEMO_MODE,
                    liveScoreApiKey = "",
                    liveScoreEndpoint = "",
                    liveScoreStatus = ApiConnectionStatus.DEMO_MODE,
                    adMobAppId = "",
                    backendWebhookKey = "",
                    liveGeminiTip = ""
                )
            )
        }
        showToast("API keys cleared — Demo Mode active")
    }

    fun adminAddMatch(
        teamACode: String,
        teamBCode: String,
        format: MatchFormat,
        venue: String,
        pitchNote: String,
        status: MatchStatus
    ) {
        val codeA = teamACode.trim().uppercase().take(4).ifBlank { "IND" }
        val codeB = teamBCode.trim().uppercase().take(4).ifBlank { "AUS" }
        val newMatch = CricketMatch(
            id = "custom_${codeA}_${codeB}_${System.nanoTime()}",
            title = "$codeA vs $codeB • Custom Clash",
            seriesLabel = "Admin Added Fixture",
            format = format,
            status = status,
            teamA = TeamSide(codeA, codeA, 0xFF0284C7, 0xFF38BDF8),
            teamB = TeamSide(codeB, codeB, 0xFFEAB308, 0xFF15803D),
            venue = venue.ifBlank { "Narendra Modi Stadium, Ahmedabad" },
            pitchNote = pitchNote.ifBlank { "Batting Friendly • Dew Expected" },
            avgFirstInnings = if (format == MatchFormat.ODI) 285 else 182,
            countdownSeconds = if (status == MatchStatus.UPCOMING) 3600L else 0L,
            liveState = LiveMatchState(
                currentOver = 1,
                ballsInOver = 0,
                totalRuns = 0,
                wickets = 0,
                striker = "${codeA} Opener",
                strikerScore = "0*(0)",
                nonStriker = "${codeA} #2",
                nonStrikerScore = "0*(0)",
                bowler = "${codeB} Spearhead",
                bowlerSpell = "0.0-0-0-0"
            )
        )
        _uiState.update { it.copy(matches = listOf(newMatch) + it.matches) }
        addActivity("Admin: Match Added", newMatch.title, 0)
        showToast("Added ${newMatch.title}")
    }

    fun adminUpdateMatchStatus(matchId: String, newStatus: MatchStatus) {
        _uiState.update { state ->
            state.copy(
                matches = state.matches.map { m ->
                    if (m.id == matchId) {
                        m.copy(
                            status = newStatus,
                            countdownSeconds = if (newStatus == MatchStatus.UPCOMING && m.countdownSeconds == 0L) 4200L else m.countdownSeconds
                        )
                    } else m
                }
            )
        }
        showToast("Match marked ${newStatus.label}")
    }

    fun adminAutoSimThreeOvers() {
        val matchId = _uiState.value.selectedPredictMatchId
        repeat(3) {
            simulateOverForMatch(matchId, silentIfNoPicks = true)
        }
        showToast("Simulated 3 overs for ${_uiState.value.selectedPredictMatch.teamA.code} vs ${_uiState.value.selectedPredictMatch.teamB.code}!")
    }

    fun adminSetOverPreset(preset: OverPreset) {
        _uiState.update {
            it.copy(adminConfig = it.adminConfig.copy(nextOverPreset = preset))
        }
        showToast("Next over preset: ${preset.label}")
    }

    fun adminGrantBonusCoins(amount: Int = 1000) {
        _uiState.update { it.copy(coins = it.coins + amount) }
        addActivity("Admin Bonus Granted", "Test coins added via Admin Controls", amount)
        showToast("+$amount Test Coins Granted!")
    }

    fun adminResetDemoData() {
        val currentAdminUnlocked = _uiState.value.isAdminUnlocked
        val currentPanelOpen = _uiState.value.showAdminPanelModal
        _uiState.value = OverPulseUiState(
            isAdminUnlocked = currentAdminUnlocked,
            showAdminPanelModal = currentPanelOpen
        )
        refreshDefaultPower5ForMatch("ind_aus_t20")
        showToast("Demo data reset to defaults!")
    }

    fun adminAddRewardItem(title: String, cost: Int, description: String) {
        if (title.isBlank() || cost <= 0) {
            showToast("Enter valid reward title & cost", isError = true)
            return
        }
        val item = VirtualRewardItem(
            id = "rew_custom_${System.nanoTime()}",
            title = title.trim(),
            description = description.ifBlank { "Admin custom free-to-play promotional reward." },
            costCoins = cost,
            categoryTag = "PROMO"
        )
        _uiState.update { it.copy(rewards = listOf(item) + it.rewards) }
        addActivity("Admin: Reward Added", "${item.title} (${item.costCoins} Coins)", 0)
        showToast("Reward added to Wallet Store!")
    }

    fun adminSetRewardedAdCoins(coins: Int) {
        _uiState.update {
            it.copy(adminConfig = it.adminConfig.copy(rewardedAdCoins = coins.coerceIn(25, 1000)))
        }
        showToast("Rewarded Ad payout set to $coins Coins")
    }

    fun adminUpdateAnnouncement(enabled: Boolean, text: String) {
        _uiState.update {
            it.copy(
                adminConfig = it.adminConfig.copy(
                    announcementEnabled = enabled,
                    announcementText = text.ifBlank { it.adminConfig.announcementText }
                )
            )
        }
        showToast(if (enabled) "Announcement banner ON" else "Announcement banner OFF")
    }

    private fun addActivity(title: String, detail: String, coinDelta: Int) {
        val item = ActivityLogItem(
            id = "act_${System.nanoTime()}",
            title = title,
            detail = detail,
            coinDelta = coinDelta,
            timestampLabel = "Now",
            isUnread = true
        )
        _uiState.update {
            it.copy(activities = listOf(item) + it.activities.take(29))
        }
    }
}
