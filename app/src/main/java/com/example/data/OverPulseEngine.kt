package com.example.data

import com.example.model.ActivePrediction
import com.example.model.AiBotProfile
import com.example.model.CricketMatch
import com.example.model.DuelFormat
import com.example.model.DuelOutcome
import com.example.model.DuelResult
import com.example.model.LiveMatchState
import com.example.model.OverPreset
import com.example.model.Player
import com.example.model.PlayerRole
import com.example.model.PlayerSimulationPoints
import com.example.model.PredictionOption
import com.example.model.SettledOverRecord
import com.example.model.SettledPredictionResult
import kotlin.math.roundToInt
import kotlin.random.Random

object OverPulseEngine {

    fun round1(value: Double): Double = (value * 10.0).roundToInt() / 10.0

    data class PickValidationResult(
        val allowed: Boolean,
        val reason: String? = null
    )

    fun validateAddPlayer(
        currentSelected: List<Player>,
        candidate: Player,
        teamACode: String,
        teamBCode: String,
        maxBudget: Double = 100.0
    ): PickValidationResult {
        if (currentSelected.any { it.id == candidate.id }) {
            return PickValidationResult(true)
        }
        if (currentSelected.size >= 11) {
            return PickValidationResult(false, "Squad full (11/11). Remove a player first.")
        }
        val usedCredits = round1(currentSelected.sumOf { it.credits })
        val remainingCredits = round1(maxBudget - usedCredits)
        if (candidate.credits > remainingCredits + 0.01) {
            return PickValidationResult(
                false,
                "Need ${candidate.credits} Cr, only $remainingCredits Cr left."
            )
        }
        val teamCount = currentSelected.count { it.teamCode == candidate.teamCode }
        if (teamCount >= 7) {
            return PickValidationResult(
                false,
                "Max 7 players allowed from ${candidate.teamCode}."
            )
        }
        val roleCount = currentSelected.count { it.role == candidate.role }
        if (roleCount >= candidate.role.maxCount) {
            return PickValidationResult(
                false,
                "Max ${candidate.role.maxCount} ${candidate.role.shortName} players allowed."
            )
        }

        val afterPick = currentSelected + candidate
        val slotsLeft = 11 - afterPick.size
        val missingDetails = mutableListOf<String>()
        var minRequiredRemaining = 0
        for (role in PlayerRole.entries) {
            val count = afterPick.count { it.role == role }
            val needed = (role.minCount - count).coerceAtLeast(0)
            if (needed > 0) {
                minRequiredRemaining += needed
                missingDetails += "$needed ${role.shortName}"
            }
        }
        if (slotsLeft < minRequiredRemaining) {
            return PickValidationResult(
                false,
                "Save room for ${missingDetails.joinToString(", ")}."
            )
        }

        // Also ensure enough players from other team if needed? Max 7 handles balance automatically (min 4 from other side).
        return PickValidationResult(true)
    }

    fun isSquadValid(selected: List<Player>): Boolean {
        if (selected.size != 11) return false
        if (round1(selected.sumOf { it.credits }) > 100.01) return false
        val byTeam = selected.groupingBy { it.teamCode }.eachCount()
        if (byTeam.values.any { it > 7 }) return false
        return PlayerRole.entries.all { role ->
            val count = selected.count { it.role == role }
            count in role.minCount..role.maxCount
        }
    }

    data class SmartCaptainPick(
        val captainId: String,
        val viceCaptainId: String,
        val explanation: String
    )

    fun smartPickCaptainAndVice(selected: List<Player>, match: CricketMatch): SmartCaptainPick {
        val ranked = selected.sortedByDescending { player ->
            val formBonus = if ("Hot Form" in player.tags) 12 else 0
            val pitchBonus = when {
                match.pitchNote.contains("Spin", ignoreCase = true) && "Spin Threat" in player.tags -> 10
                match.pitchNote.contains("Batting", ignoreCase = true) && player.role == PlayerRole.BAT -> 8
                else -> 0
            }
            player.avgPoints + (player.credits * 2.0).toInt() + formBonus + pitchBonus
        }
        val captain = ranked.first()
        val vice = ranked.drop(1).firstOrNull { it.role != captain.role } ?: ranked[1]
        return SmartCaptainPick(
            captainId = captain.id,
            viceCaptainId = vice.id,
            explanation = "C: ${captain.name} (${captain.avgPoints} avg pts) • VC: ${vice.name} balances ${match.venue.substringBefore(",")} conditions."
        )
    }

    data class SimulatedOverOutcome(
        val updatedMatch: CricketMatch,
        val settledRecord: SettledOverRecord,
        val netWonCoins: Int,
        val hadPredictions: Boolean,
        val allMissed: Boolean,
        val anyWon: Boolean
    )

    fun simulateNextOver(
        match: CricketMatch,
        activePredictions: List<ActivePrediction>,
        preset: OverPreset,
        random: Random = Random.Default
    ): SimulatedOverOutcome {
        val overNum = match.liveState.currentOver
        val balls = generateOverBalls(match, preset, random)
        val runsScored = balls.sumOf { ball ->
            when (ball) {
                "W", "0" -> 0
                "1" -> 1
                "2" -> 2
                "3" -> 3
                "4" -> 4
                "6" -> 6
                else -> 1
            }
        }
        val wicketsLost = balls.count { it == "W" }
        val boundariesHit = balls.count { it == "4" || it == "6" }

        val matchPlayers = CricketCatalog.playersForMatch(match)
        val batters = matchPlayers.filter { it.teamCode == match.teamA.code && (it.role == PlayerRole.BAT || it.role == PlayerRole.WK || it.role == PlayerRole.AR) }
        val bowlers = matchPlayers.filter { it.teamCode == match.teamB.code && (it.role == PlayerRole.BOWL || it.role == PlayerRole.AR) }

        val nextBowler = bowlers[(overNum) % bowlers.size.coerceAtLeast(1)]
        val nextStriker = if (wicketsLost > 0 && batters.isNotEmpty()) {
            batters[(overNum + wicketsLost) % batters.size].let { formatShortName(it.name) }
        } else {
            match.liveState.striker
        }

        val newTotalRuns = match.liveState.totalRuns + runsScored
        val newWickets = (match.liveState.wickets + wicketsLost).coerceAtMost(10)
        val maxOvers = if (match.format.name.startsWith("T20")) 20 else 50
        val nextOverNum = if (overNum >= maxOvers) 1 else overNum + 1

        val updatedLiveState = LiveMatchState(
            currentOver = nextOverNum,
            ballsInOver = 0,
            totalRuns = if (overNum >= maxOvers) 0 else newTotalRuns,
            wickets = if (overNum >= maxOvers) 0 else newWickets,
            striker = nextStriker,
            strikerScore = "${(18 + runsScored + random.nextInt(12))}*(${10 + random.nextInt(14)})",
            nonStriker = match.liveState.nonStriker,
            nonStrikerScore = "${(12 + random.nextInt(25))}*(${9 + random.nextInt(15)})",
            bowler = formatShortName(nextBowler.name),
            bowlerSpell = "${(1 + (overNum % 3))}.0-0-${12 + runsScored}-${wicketsLost + (overNum % 2)}",
            countdownSeconds = 25
        )

        val predictionsForThisOver = activePredictions.filter { it.matchId == match.id }
        val settledItems = predictionsForThisOver.map { pred ->
            val won = evaluatePrediction(pred.option, runsScored, wicketsLost, boundariesHit)
            SettledPredictionResult(
                optionLabel = pred.option.label,
                stake = pred.stakeCoins,
                payout = if (won) pred.potentialPayout else 0,
                won = won
            )
        }
        val totalPayout = settledItems.sumOf { it.payout }
        val totalStaked = settledItems.sumOf { it.stake }
        val anyWon = settledItems.any { it.won }
        val allMissed = settledItems.isNotEmpty() && settledItems.none { it.won }

        val record = SettledOverRecord(
            id = "over_${match.id}_${overNum}_${System.nanoTime()}",
            matchId = match.id,
            matchLabel = "${match.teamA.code} vs ${match.teamB.code}",
            overNumber = overNum,
            balls = balls,
            runsScored = runsScored,
            wicketsLost = wicketsLost,
            boundariesHit = boundariesHit,
            settledPredictions = settledItems,
            totalPayout = totalPayout,
            totalStaked = totalStaked
        )

        return SimulatedOverOutcome(
            updatedMatch = match.copy(liveState = updatedLiveState),
            settledRecord = record,
            netWonCoins = totalPayout,
            hadPredictions = settledItems.isNotEmpty(),
            allMissed = allMissed,
            anyWon = anyWon
        )
    }

    private fun generateOverBalls(
        match: CricketMatch,
        preset: OverPreset,
        random: Random
    ): List<String> {
        return when (preset) {
            OverPreset.BIG_OVER -> listOf("4", "6", "1", "W", "6", "2").shuffled(random)
            OverPreset.TIGHT_OVER -> listOf("0", "1", "0", "0", "1", "0").shuffled(random)
            OverPreset.NORMAL -> {
                val highScoring = match.pitchNote.contains("High", ignoreCase = true) ||
                    match.pitchNote.contains("Batting", ignoreCase = true)
                val spinGrip = match.pitchNote.contains("Spin", ignoreCase = true)
                List(6) {
                    val roll = random.nextInt(100)
                    when {
                        roll < (if (spinGrip) 12 else 8) -> "W"
                        roll < (if (spinGrip) 44 else 35) -> "0"
                        roll < 70 -> "1"
                        roll < 80 -> "2"
                        roll < (if (highScoring) 93 else 91) -> "4"
                        else -> "6"
                    }
                }
            }
        }
    }

    private fun evaluatePrediction(
        option: PredictionOption,
        runs: Int,
        wickets: Int,
        boundaries: Int
    ): Boolean = when (option) {
        PredictionOption.RUNS_0_5 -> runs in 0..5
        PredictionOption.RUNS_6_10 -> runs in 6..10
        PredictionOption.RUNS_11_15 -> runs in 11..15
        PredictionOption.RUNS_16_PLUS -> runs >= 16
        PredictionOption.WICKET_YES -> wickets >= 1
        PredictionOption.WICKET_NO -> wickets == 0
        PredictionOption.BND_0_1 -> boundaries <= 1
        PredictionOption.BND_2_PLUS -> boundaries >= 2
    }

    fun formatShortName(fullName: String): String {
        val parts = fullName.trim().split(" ")
        return if (parts.size >= 2) "${parts.first().first()}. ${parts.last()}" else fullName
    }

    fun buildPower5Squad(
        players: List<Player>,
        preferAggressive: Boolean = false
    ): Pair<List<Player>, String> {
        val scorer: (Player) -> Int = { p ->
            val aggBonus = if (preferAggressive && ("Six Hitter" in p.tags || "Powerplay" in p.tags)) 18 else 0
            p.avgPoints + aggBonus
        }
        val wk = players.filter { it.role == PlayerRole.WK }.maxByOrNull(scorer)
        val bats = players.filter { it.role == PlayerRole.BAT }.sortedByDescending(scorer).take(2)
        val ar = players.filter { it.role == PlayerRole.AR }.maxByOrNull(scorer)
        val bowl = players.filter { it.role == PlayerRole.BOWL }.maxByOrNull(scorer)
        val squad = listOfNotNull(wk) + bats + listOfNotNull(ar, bowl)
        val captain = squad.maxByOrNull(scorer)?.id ?: squad.firstOrNull()?.id.orEmpty()
        return squad to captain
    }

    fun buildValidFullXISquad(
        players: List<Player>,
        match: CricketMatch,
        scorer: (Player) -> Double
    ): Pair<List<Player>, String> {
        val sorted = players.sortedByDescending(scorer)
        val picked = mutableListOf<Player>()

        fun canAffordWithReserve(candidate: Player): Boolean {
            val valid = validateAddPlayer(picked, candidate, match.teamA.code, match.teamB.code)
            if (!valid.allowed) return false
            val afterCredits = round1(100.0 - (picked.sumOf { it.credits } + candidate.credits))
            val slotsLeft = 11 - (picked.size + 1)
            if (slotsLeft == 0) return afterCredits >= -0.01
            val pickedIds = picked.map { it.id }.toSet() + candidate.id
            val minPossibleForRest = players
                .filter { it.id !in pickedIds }
                .sortedBy { it.credits }
                .take(slotsLeft)
                .sumOf { it.credits }
            return afterCredits + 0.01 >= minPossibleForRest
        }

        // Pick mandatory minimums first
        val mins = mapOf(
            PlayerRole.WK to 1,
            PlayerRole.BAT to 3,
            PlayerRole.AR to 1,
            PlayerRole.BOWL to 3
        )
        for ((role, minCount) in mins) {
            val candidates = sorted.filter { it.role == role }
            for (c in candidates) {
                if (picked.count { it.role == role } >= minCount) break
                if (canAffordWithReserve(c)) picked.add(c)
            }
        }
        // Fill remaining up to 11 with highest-scoring affordable picks
        for (c in sorted) {
            if (picked.size >= 11) break
            if (picked.any { it.id == c.id }) continue
            if (canAffordWithReserve(c)) picked.add(c)
        }
        // Fallback: fill with cheapest valid players
        if (picked.size < 11) {
            val cheapest = players.sortedBy { it.credits }
            for (c in cheapest) {
                if (picked.size >= 11) break
                if (picked.any { it.id == c.id }) continue
                if (canAffordWithReserve(c)) picked.add(c)
            }
        }
        val captain = picked.maxByOrNull(scorer)?.id ?: picked.firstOrNull()?.id.orEmpty()
        return picked to captain
    }

    fun buildBotSquad(
        players: List<Player>,
        match: CricketMatch,
        bot: AiBotProfile,
        format: DuelFormat
    ): Pair<List<Player>, String> {
        val scorer: (Player) -> Double = { p ->
            when (bot) {
                AiBotProfile.STAT_GURU -> p.avgPoints.toDouble() + (p.selectionPct * 0.15)
                AiBotProfile.CHAOS_STRIKER -> {
                    val agg = if ("Six Hitter" in p.tags || "Powerplay" in p.tags || "Hot Form" in p.tags) 22.0 else 0.0
                    val batWeight = if (p.role == PlayerRole.BAT || p.role == PlayerRole.WK) 12.0 else 0.0
                    p.avgPoints + agg + batWeight
                }
                AiBotProfile.DEATH_FOX -> {
                    val trap = if ("Death Overs" in p.tags || "Spin Threat" in p.tags || "Yorkers" in p.tags) 24.0 else 0.0
                    val bowlWeight = if (p.role == PlayerRole.BOWL || p.role == PlayerRole.AR) 14.0 else 0.0
                    p.avgPoints + trap + bowlWeight
                }
            }
        }

        if (format == DuelFormat.POWER_5) {
            val wk = players.filter { it.role == PlayerRole.WK }.maxByOrNull(scorer)
            val bats = players.filter { it.role == PlayerRole.BAT }.sortedByDescending(scorer).take(2)
            val ar = players.filter { it.role == PlayerRole.AR }.maxByOrNull(scorer)
            val bowl = players.filter { it.role == PlayerRole.BOWL }.maxByOrNull(scorer)
            val squad = listOfNotNull(wk) + bats + listOfNotNull(ar, bowl)
            val captain = squad.maxByOrNull(scorer)?.id ?: squad.firstOrNull()?.id.orEmpty()
            return squad to captain
        }
        return buildValidFullXISquad(players, match, scorer)
    }

    fun simulateDuel(
        match: CricketMatch,
        bot: AiBotProfile,
        format: DuelFormat,
        stakeCoins: Int,
        userSquad: List<Player>,
        userCaptainId: String,
        aiSquad: List<Player>,
        aiCaptainId: String,
        random: Random = Random.Default
    ): DuelResult {
        // Generate consistent simulated match performance per unique player ID so shared players get identical base points!
        val allPlayerIds = (userSquad + aiSquad).associateBy { it.id }
        val basePerfById = allPlayerIds.mapValues { (_, player) ->
            simulatePlayerPerf(player, random)
        }

        val userBreakdown = userSquad.map { p ->
            val perf = basePerfById.getValue(p.id)
            val isCap = p.id == userCaptainId
            perf.copy(
                isCaptain = isCap,
                finalPoints = if (isCap) perf.basePoints * 2 else perf.basePoints
            )
        }
        val aiBreakdown = aiSquad.map { p ->
            val perf = basePerfById.getValue(p.id)
            val isCap = p.id == aiCaptainId
            perf.copy(
                isCaptain = isCap,
                finalPoints = if (isCap) perf.basePoints * 2 else perf.basePoints
            )
        }

        val userTotal = userBreakdown.sumOf { it.finalPoints }
        val aiTotal = aiBreakdown.sumOf { it.finalPoints }

        val outcome = when {
            userTotal > aiTotal -> DuelOutcome.YOU_WIN
            aiTotal > userTotal -> DuelOutcome.AI_WINS
            else -> DuelOutcome.TIE
        }
        val returnedCoins = when (outcome) {
            DuelOutcome.YOU_WIN -> stakeCoins * 2
            DuelOutcome.TIE -> stakeCoins
            DuelOutcome.AI_WINS -> 0
        }

        return DuelResult(
            id = "duel_${System.nanoTime()}",
            matchId = match.id,
            matchTitle = "${match.teamA.code} vs ${match.teamB.code}",
            bot = bot,
            format = format,
            stakeCoins = stakeCoins,
            returnedCoins = returnedCoins,
            userTotalPoints = userTotal,
            aiTotalPoints = aiTotal,
            outcome = outcome,
            userBreakdown = userBreakdown,
            aiBreakdown = aiBreakdown,
            timestampMillis = System.currentTimeMillis()
        )
    }

    private fun simulatePlayerPerf(player: Player, random: Random): PlayerSimulationPoints {
        val formShift = if ("Hot Form" in player.tags) 10 else 0
        val runs = when (player.role) {
            PlayerRole.BAT -> (12 + random.nextInt(58) + formShift / 2)
            PlayerRole.WK -> (10 + random.nextInt(48) + formShift / 2)
            PlayerRole.AR -> (8 + random.nextInt(36))
            PlayerRole.BOWL -> random.nextInt(14)
        }
        val fours = (runs / 9).coerceAtLeast(0)
        val sixes = if (runs >= 25) random.nextInt(1, 4) else if (runs >= 12) random.nextInt(0, 2) else 0
        val wickets = when (player.role) {
            PlayerRole.BOWL -> random.nextInt(0, 4)
            PlayerRole.AR -> random.nextInt(0, 3)
            else -> 0
        }
        val fielding = listOf(0, 4, 8, 12).random(random)
        val srBonus = if (runs >= 30) 6 else 0
        val basePoints = runs + fours + (sixes * 2) + (wickets * 25) + fielding + srBonus + 4 // +4 starting XI
        return PlayerSimulationPoints(
            player = player,
            isCaptain = false,
            runs = runs,
            fours = fours,
            sixes = sixes,
            wickets = wickets,
            fieldingPoints = fielding,
            basePoints = basePoints,
            finalPoints = basePoints
        )
    }
}
