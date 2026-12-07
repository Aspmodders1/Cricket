package com.example.model

enum class AppTab(val label: String) {
    MATCHES("Matches"),
    PREDICT("Predict"),
    AI_DUEL("AI Duel"),
    WALLET("Wallet")
}

enum class MatchFormat(val label: String) {
    T20I("T20I"),
    T20("T20"),
    ODI("ODI")
}

enum class MatchStatus(val label: String) {
    LIVE("LIVE"),
    UPCOMING("UPCOMING"),
    COMPLETED("COMPLETED")
}

enum class MatchFilter(val label: String) {
    ALL("All"),
    LIVE("Live"),
    T20("T20"),
    ODI("ODI"),
    SAVED_TEAMS("Saved Teams")
}

enum class PlayerRole(
    val shortName: String,
    val fullName: String,
    val minCount: Int,
    val maxCount: Int
) {
    WK("WK", "Wicket-Keeper", 1, 4),
    BAT("BAT", "Batter", 3, 6),
    AR("AR", "All-Rounder", 1, 4),
    BOWL("BOWL", "Bowler", 3, 6)
}

data class TeamSide(
    val code: String,
    val name: String,
    val primaryHex: Long,
    val secondaryHex: Long
)

data class Player(
    val id: String,
    val name: String,
    val teamCode: String,
    val role: PlayerRole,
    val credits: Double,
    val avgPoints: Int,
    val selectionPct: Int,
    val tags: List<String>
)

data class LiveMatchState(
    val currentOver: Int,
    val ballsInOver: Int,
    val totalRuns: Int,
    val wickets: Int,
    val striker: String,
    val strikerScore: String,
    val nonStriker: String,
    val nonStrikerScore: String,
    val bowler: String,
    val bowlerSpell: String,
    val countdownSeconds: Int = 25
) {
    val overDisplay: String
        get() = if (ballsInOver == 0) "${currentOver - 1}.0" else "${currentOver - 1}.$ballsInOver"

    val runRate: Double
        get() {
            val totalOvers = (currentOver - 1) + (ballsInOver / 6.0)
            return if (totalOvers <= 0.1) 8.4 else totalRuns / totalOvers
        }
}

data class CricketMatch(
    val id: String,
    val title: String,
    val seriesLabel: String,
    val format: MatchFormat,
    val status: MatchStatus,
    val teamA: TeamSide,
    val teamB: TeamSide,
    val venue: String,
    val pitchNote: String,
    val avgFirstInnings: Int,
    val countdownSeconds: Long,
    val liveState: LiveMatchState
)

data class SavedTeam(
    val id: String,
    val matchId: String,
    val name: String,
    val playerIds: List<String>,
    val captainId: String,
    val viceCaptainId: String,
    val totalCreditsUsed: Double,
    val createdAtMillis: Long
)

enum class PredictionMarketType(val title: String) {
    RUNS_RANGE("Over Runs Range"),
    WICKET_CALL("Wicket Call"),
    BOUNDARY_BLITZ("Boundary Blitz")
}

enum class PredictionOption(
    val id: String,
    val market: PredictionMarketType,
    val label: String,
    val multiplier: Double
) {
    RUNS_0_5("runs_0_5", PredictionMarketType.RUNS_RANGE, "0–5 Runs", 2.2),
    RUNS_6_10("runs_6_10", PredictionMarketType.RUNS_RANGE, "6–10 Runs", 1.7),
    RUNS_11_15("runs_11_15", PredictionMarketType.RUNS_RANGE, "11–15 Runs", 2.0),
    RUNS_16_PLUS("runs_16_plus", PredictionMarketType.RUNS_RANGE, "16+ Runs", 2.9),
    WICKET_YES("wicket_yes", PredictionMarketType.WICKET_CALL, "Wicket Falls", 2.1),
    WICKET_NO("wicket_no", PredictionMarketType.WICKET_CALL, "No Wicket", 1.5),
    BND_0_1("bnd_0_1", PredictionMarketType.BOUNDARY_BLITZ, "0–1 Boundaries", 1.6),
    BND_2_PLUS("bnd_2_plus", PredictionMarketType.BOUNDARY_BLITZ, "2+ Boundaries", 1.9)
}

data class ActivePrediction(
    val id: String,
    val matchId: String,
    val overNumber: Int,
    val option: PredictionOption,
    val stakeCoins: Int,
    val potentialPayout: Int
)

data class SettledPredictionResult(
    val optionLabel: String,
    val stake: Int,
    val payout: Int,
    val won: Boolean
) {
    val netDelta: Int get() = if (won) payout - stake else -stake
}

data class SettledOverRecord(
    val id: String,
    val matchId: String,
    val matchLabel: String,
    val overNumber: Int,
    val balls: List<String>,
    val runsScored: Int,
    val wicketsLost: Int,
    val boundariesHit: Int,
    val settledPredictions: List<SettledPredictionResult>,
    val totalPayout: Int,
    val totalStaked: Int
)

enum class AiBotProfile(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val winRatePct: Int,
    val strategyNote: String
) {
    STAT_GURU(
        id = "statguru",
        displayName = "StatGuru AI",
        subtitle = "Balanced data & matchup analyst",
        winRatePct = 61,
        strategyNote = "StatGuru AI balanced top-order anchors with high-economy wicket takers."
    ),
    CHAOS_STRIKER(
        id = "chaos",
        displayName = "ChaosStriker Bot",
        subtitle = "High-risk hitters & powerplay stack",
        winRatePct = 54,
        strategyNote = "ChaosStriker stacked explosive boundary hitters expecting a flat batting track."
    ),
    DEATH_FOX(
        id = "deathfox",
        displayName = "DeathOvers Fox",
        subtitle = "Yorker bowlers, ARs & trap picks",
        winRatePct = 66,
        strategyNote = "DeathOvers Fox loaded death-over pacers and dual-threat all-rounders."
    )
}

enum class DuelFormat(val label: String, val squadSize: Int) {
    POWER_5("Power 5", 5),
    FULL_XI("Full XI", 11)
}

data class PlayerSimulationPoints(
    val player: Player,
    val isCaptain: Boolean,
    val runs: Int,
    val fours: Int,
    val sixes: Int,
    val wickets: Int,
    val fieldingPoints: Int,
    val basePoints: Int,
    val finalPoints: Int
)

enum class DuelOutcome { YOU_WIN, AI_WINS, TIE }

data class DuelResult(
    val id: String,
    val matchId: String,
    val matchTitle: String,
    val bot: AiBotProfile,
    val format: DuelFormat,
    val stakeCoins: Int,
    val returnedCoins: Int,
    val userTotalPoints: Int,
    val aiTotalPoints: Int,
    val outcome: DuelOutcome,
    val userBreakdown: List<PlayerSimulationPoints>,
    val aiBreakdown: List<PlayerSimulationPoints>,
    val timestampMillis: Long
)

data class VirtualRewardItem(
    val id: String,
    val title: String,
    val description: String,
    val costCoins: Int,
    val categoryTag: String,
    val isRedeemed: Boolean = false,
    val generatedCode: String? = null
)

data class LeaderboardEntry(
    val rank: Int,
    val initials: String,
    val name: String,
    val streak: Int,
    val points: Int,
    val duelRankPoints: Int,
    val isCurrentUser: Boolean = false
)

data class ActivityLogItem(
    val id: String,
    val title: String,
    val detail: String,
    val coinDelta: Int,
    val timestampLabel: String,
    val isUnread: Boolean = true
)

enum class OverPreset(val label: String) {
    NORMAL("Normal (Realistic)"),
    BIG_OVER("Big Over (16+ Runs + Wicket)"),
    TIGHT_OVER("Tight Over (0–5 Runs)")
}

enum class ApiConnectionStatus(val label: String) {
    DEMO_MODE("Demo / Simulation Mode"),
    TESTING("Testing Connection..."),
    CONNECTED_LIVE("Connected (Live)"),
    ERROR_FALLBACK("Fallback: Demo Mode")
}

data class AdminConfig(
    val geminiApiKey: String = "",
    val geminiStatus: ApiConnectionStatus = ApiConnectionStatus.DEMO_MODE,
    val liveScoreApiKey: String = "",
    val liveScoreEndpoint: String = "",
    val liveScoreStatus: ApiConnectionStatus = ApiConnectionStatus.DEMO_MODE,
    val adMobAppId: String = "",
    val backendWebhookKey: String = "",
    val rewardedAdCoins: Int = 150,
    val announcementEnabled: Boolean = false,
    val announcementText: String = "T20 Finals Week: Free-to-Play Double Streak Bonus Active!",
    val nextOverPreset: OverPreset = OverPreset.NORMAL,
    val liveGeminiTip: String = ""
)

data class ToastMessage(
    val id: Long,
    val text: String,
    val isError: Boolean = false
)
