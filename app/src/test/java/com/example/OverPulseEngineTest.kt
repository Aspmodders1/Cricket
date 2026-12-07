package com.example

import com.example.data.CricketCatalog
import com.example.data.OverPulseEngine
import com.example.model.ActivePrediction
import com.example.model.AiBotProfile
import com.example.model.DuelFormat
import com.example.model.OverPreset
import com.example.model.PlayerRole
import com.example.model.PredictionOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OverPulseEngineTest {

    @Test
    fun `team builder enforces max 7 players from one team`() {
        val match = CricketCatalog.initialMatches().first()
        val indPlayers = CricketCatalog.playersForTeam("IND")
        val picked = indPlayers.take(7)
        val eighthInd = indPlayers[7]
        val result = OverPulseEngine.validateAddPlayer(
            currentSelected = picked,
            candidate = eighthInd,
            teamACode = match.teamA.code,
            teamBCode = match.teamB.code
        )
        assertFalse(result.allowed)
    }

    @Test
    fun `team builder blocks pick that prevents fulfilling minimum roles`() {
        val match = CricketCatalog.initialMatches().first()
        val all = CricketCatalog.playersForMatch(match)
        // Pick 6 BAT and 3 BOWL = 9 players, 2 slots left, still need 1 WK and 1 AR
        val bats = all.filter { it.role == PlayerRole.BAT }.take(6)
        val bowls = all.filter { it.role == PlayerRole.BOWL }.take(3)
        val extraBowl = all.filter { it.role == PlayerRole.BOWL }[3]
        val check = OverPulseEngine.validateAddPlayer(
            currentSelected = bats + bowls,
            candidate = extraBowl,
            teamACode = match.teamA.code,
            teamBCode = match.teamB.code
        )
        assertFalse(check.allowed)
    }

    @Test
    fun `auto full XI builder produces valid 11-player squad within budget`() {
        val match = CricketCatalog.initialMatches().first()
        val players = CricketCatalog.playersForMatch(match)
        val (squad, cap) = OverPulseEngine.buildValidFullXISquad(players, match) { it.avgPoints.toDouble() }
        assertEquals(11, squad.size)
        assertTrue(OverPulseEngine.isSquadValid(squad))
        assertTrue(squad.any { it.id == cap })
        assertTrue(squad.count { it.role == PlayerRole.WK } >= 1)
        assertTrue(squad.count { it.role == PlayerRole.BAT } >= 3)
        assertTrue(squad.count { it.role == PlayerRole.AR } >= 1)
        assertTrue(squad.count { it.role == PlayerRole.BOWL } >= 3)
    }

    @Test
    fun `over simulator settles big over preset accurately`() {
        val match = CricketCatalog.initialMatches().first()
        val active = listOf(
            ActivePrediction(
                id = "p1",
                matchId = match.id,
                overNumber = match.liveState.currentOver,
                option = PredictionOption.RUNS_16_PLUS,
                stakeCoins = 100,
                potentialPayout = 290
            ),
            ActivePrediction(
                id = "p2",
                matchId = match.id,
                overNumber = match.liveState.currentOver,
                option = PredictionOption.WICKET_YES,
                stakeCoins = 100,
                potentialPayout = 210
            )
        )
        val outcome = OverPulseEngine.simulateNextOver(match, active, OverPreset.BIG_OVER)
        assertTrue(outcome.settledRecord.runsScored >= 16)
        assertTrue(outcome.settledRecord.wicketsLost >= 1)
        assertEquals(500, outcome.netWonCoins)
    }

    @Test
    fun `ai duel simulator returns valid breakdown and totals`() {
        val match = CricketCatalog.initialMatches().first()
        val players = CricketCatalog.playersForMatch(match)
        val (userSquad, userCap) = OverPulseEngine.buildPower5Squad(players)
        val (aiSquad, aiCap) = OverPulseEngine.buildBotSquad(players, match, AiBotProfile.CHAOS_STRIKER, DuelFormat.POWER_5)
        val duel = OverPulseEngine.simulateDuel(
            match = match,
            bot = AiBotProfile.CHAOS_STRIKER,
            format = DuelFormat.POWER_5,
            stakeCoins = 100,
            userSquad = userSquad,
            userCaptainId = userCap,
            aiSquad = aiSquad,
            aiCaptainId = aiCap
        )
        assertEquals(5, duel.userBreakdown.size)
        assertEquals(5, duel.aiBreakdown.size)
        assertEquals(duel.userBreakdown.sumOf { it.finalPoints }, duel.userTotalPoints)
    }
}
