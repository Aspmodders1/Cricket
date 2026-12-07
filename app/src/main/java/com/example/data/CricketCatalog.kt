package com.example.data

import com.example.model.CricketMatch
import com.example.model.LeaderboardEntry
import com.example.model.LiveMatchState
import com.example.model.MatchFormat
import com.example.model.MatchStatus
import com.example.model.Player
import com.example.model.PlayerRole
import com.example.model.TeamSide
import com.example.model.VirtualRewardItem

object CricketCatalog {

    val teamInd = TeamSide("IND", "India", 0xFF1D4ED8, 0xFF38BDF8)
    val teamAus = TeamSide("AUS", "Australia", 0xFFEAB308, 0xFF15803D)
    val teamMi = TeamSide("MI", "Mumbai", 0xFF0284C7, 0xFFFACC15)
    val teamCsk = TeamSide("CSK", "Chennai", 0xFFF59E0B, 0xFF1E3A8A)
    val teamRcb = TeamSide("RCB", "Bengaluru", 0xFFDC2626, 0xFF111827)
    val teamKkr = TeamSide("KKR", "Kolkata", 0xFF7C3AED, 0xFFFBBF24)
    val teamEng = TeamSide("ENG", "England", 0xFF2563EB, 0xFFEF4444)

    fun initialMatches(): List<CricketMatch> = listOf(
        CricketMatch(
            id = "ind_aus_t20",
            title = "IND vs AUS • 3rd T20I",
            seriesLabel = "Bilateral T20I Series",
            format = MatchFormat.T20I,
            status = MatchStatus.LIVE,
            teamA = teamInd,
            teamB = teamAus,
            venue = "Wankhede, Mumbai",
            pitchNote = "Batting Friendly • Dew Expected",
            avgFirstInnings = 184,
            countdownSeconds = 0L,
            liveState = LiveMatchState(
                currentOver = 15,
                ballsInOver = 2,
                totalRuns = 148,
                wickets = 4,
                striker = "S. Yadav",
                strikerScore = "46*(23)",
                nonStriker = "H. Pandya",
                nonStrikerScore = "19*(11)",
                bowler = "M. Starc",
                bowlerSpell = "3.0-0-21-2",
                countdownSeconds = 25
            )
        ),
        CricketMatch(
            id = "mi_csk_q1",
            title = "MI vs CSK • Qualifier 1",
            seriesLabel = "Premier T20 Playoffs",
            format = MatchFormat.T20,
            status = MatchStatus.LIVE,
            teamA = teamMi,
            teamB = teamCsk,
            venue = "Chepauk, Chennai",
            pitchNote = "Spin Assist • Grip on Turn",
            avgFirstInnings = 168,
            countdownSeconds = 0L,
            liveState = LiveMatchState(
                currentOver = 9,
                ballsInOver = 4,
                totalRuns = 76,
                wickets = 2,
                striker = "R. Sharma",
                strikerScore = "38*(24)",
                nonStriker = "T. Varma",
                nonStrikerScore = "14*(12)",
                bowler = "R. Jadeja",
                bowlerSpell = "2.0-0-12-1",
                countdownSeconds = 19
            )
        ),
        CricketMatch(
            id = "rcb_kkr_night",
            title = "RCB vs KKR • Night Clash",
            seriesLabel = "Premier T20 League",
            format = MatchFormat.T20,
            status = MatchStatus.UPCOMING,
            teamA = teamRcb,
            teamB = teamKkr,
            venue = "Chinnaswamy, Bengaluru",
            pitchNote = "High Scoring • Short Boundaries",
            avgFirstInnings = 196,
            countdownSeconds = 6138L,
            liveState = LiveMatchState(
                currentOver = 1,
                ballsInOver = 0,
                totalRuns = 0,
                wickets = 0,
                striker = "V. Kohli",
                strikerScore = "0*(0)",
                nonStriker = "P. Salt",
                nonStrikerScore = "0*(0)",
                bowler = "H. Rana",
                bowlerSpell = "0.0-0-0-0",
                countdownSeconds = 25
            )
        ),
        CricketMatch(
            id = "ind_eng_odi",
            title = "IND vs ENG • 2nd ODI",
            seriesLabel = "Champions ODI Cup",
            format = MatchFormat.ODI,
            status = MatchStatus.UPCOMING,
            teamA = teamInd,
            teamB = teamEng,
            venue = "Eden Gardens, Kolkata",
            pitchNote = "True Bounce • Pace Carry Early",
            avgFirstInnings = 288,
            countdownSeconds = 14895L,
            liveState = LiveMatchState(
                currentOver = 1,
                ballsInOver = 0,
                totalRuns = 0,
                wickets = 0,
                striker = "S. Gill",
                strikerScore = "0*(0)",
                nonStriker = "R. Sharma",
                nonStrikerScore = "0*(0)",
                bowler = "J. Archer",
                bowlerSpell = "0.0-0-0-0",
                countdownSeconds = 25
            )
        )
    )

    private val indPlayers = listOf(
        Player("ind_pant", "Rishabh Pant", "IND", PlayerRole.WK, 9.5, 62, 68, listOf("Hot Form", "Middle Overs")),
        Player("ind_samson", "Sanju Samson", "IND", PlayerRole.WK, 8.5, 55, 42, listOf("Powerplay", "Six Hitter")),
        Player("ind_yadav", "Suryakumar Yadav", "IND", PlayerRole.BAT, 10.5, 78, 86, listOf("Hot Form", "360 Striker")),
        Player("ind_gill", "Shubman Gill", "IND", PlayerRole.BAT, 10.0, 69, 74, listOf("Anchor", "Powerplay")),
        Player("ind_jaiswal", "Yashasvi Jaiswal", "IND", PlayerRole.BAT, 9.5, 66, 71, listOf("Powerplay", "Aggressive")),
        Player("ind_rinku", "Rinku Singh", "IND", PlayerRole.BAT, 8.0, 52, 48, listOf("Finisher", "Death Overs")),
        Player("ind_pandya", "Hardik Pandya", "IND", PlayerRole.AR, 10.0, 74, 83, listOf("Hot Form", "Death Overs")),
        Player("ind_axar", "Axar Patel", "IND", PlayerRole.AR, 9.0, 60, 59, listOf("Spin Threat", "All-Phase")),
        Player("ind_jadeja", "Ravindra Jadeja", "IND", PlayerRole.AR, 8.5, 57, 46, listOf("Spin Threat", "Safe Field")),
        Player("ind_bumrah", "Jasprit Bumrah", "IND", PlayerRole.BOWL, 10.5, 81, 91, listOf("Hot Form", "Death Overs")),
        Player("ind_arshdeep", "Arshdeep Singh", "IND", PlayerRole.BOWL, 9.0, 63, 64, listOf("Powerplay", "Death Overs")),
        Player("ind_kuldeep", "Kuldeep Yadav", "IND", PlayerRole.BOWL, 8.5, 59, 53, listOf("Spin Threat", "Wicket Taker"))
    )

    private val ausPlayers = listOf(
        Player("aus_inglis", "Josh Inglis", "AUS", PlayerRole.WK, 8.5, 56, 44, listOf("Hot Form", "Sweep Master")),
        Player("aus_carey", "Alex Carey", "AUS", PlayerRole.WK, 7.5, 43, 21, listOf("Middle Overs")),
        Player("aus_head", "Travis Head", "AUS", PlayerRole.BAT, 10.5, 76, 84, listOf("Hot Form", "Powerplay")),
        Player("aus_marsh", "Mitchell Marsh", "AUS", PlayerRole.BAT, 9.5, 61, 57, listOf("Powerplay", "Six Hitter")),
        Player("aus_david", "Tim David", "AUS", PlayerRole.BAT, 8.5, 49, 39, listOf("Finisher", "Death Overs")),
        Player("aus_fraser", "Jake Fraser-McGurk", "AUS", PlayerRole.BAT, 8.0, 51, 36, listOf("Powerplay")),
        Player("aus_stoinis", "Marcus Stoinis", "AUS", PlayerRole.AR, 9.0, 63, 62, listOf("Middle Overs", "Pace Option")),
        Player("aus_maxwell", "Glenn Maxwell", "AUS", PlayerRole.AR, 9.5, 68, 72, listOf("Spin Threat", "Explosive")),
        Player("aus_green", "Cameron Green", "AUS", PlayerRole.AR, 8.5, 54, 38, listOf("Bounce", "Top Order")),
        Player("aus_starc", "Mitchell Starc", "AUS", PlayerRole.BOWL, 9.5, 67, 69, listOf("Powerplay", "Yorkers")),
        Player("aus_zampa", "Adam Zampa", "AUS", PlayerRole.BOWL, 9.0, 61, 58, listOf("Spin Threat", "Middle Overs")),
        Player("aus_ellis", "Nathan Ellis", "AUS", PlayerRole.BOWL, 8.0, 53, 35, listOf("Death Overs", "Slower Ball"))
    )

    private val miPlayers = listOf(
        Player("mi_kishan", "Ryan Rickelton", "MI", PlayerRole.WK, 8.5, 54, 49, listOf("Powerplay", "Aggressive")),
        Player("mi_robin", "Robin Minz", "MI", PlayerRole.WK, 7.5, 39, 18, listOf("Finisher")),
        Player("mi_rohit", "Rohit Sharma", "MI", PlayerRole.BAT, 10.0, 68, 79, listOf("Powerplay", "Hot Form")),
        Player("mi_sky", "Suryakumar Yadav", "MI", PlayerRole.BAT, 10.5, 77, 88, listOf("Hot Form", "360 Striker")),
        Player("mi_tilak", "Tilak Varma", "MI", PlayerRole.BAT, 9.0, 62, 63, listOf("Middle Overs", "Anchor")),
        Player("mi_naman", "Naman Dhir", "MI", PlayerRole.BAT, 8.0, 47, 31, listOf("Six Hitter")),
        Player("mi_hardik", "Hardik Pandya", "MI", PlayerRole.AR, 10.0, 73, 81, listOf("Death Overs", "Hot Form")),
        Player("mi_santner", "Mitchell Santner", "MI", PlayerRole.AR, 8.5, 58, 52, listOf("Spin Threat", "Economy")),
        Player("mi_jacks", "Will Jacks", "MI", PlayerRole.AR, 9.0, 60, 56, listOf("Powerplay", "Off-Spin")),
        Player("mi_bumrah", "Jasprit Bumrah", "MI", PlayerRole.BOWL, 10.5, 82, 93, listOf("Death Overs", "Hot Form")),
        Player("mi_boult", "Trent Boult", "MI", PlayerRole.BOWL, 9.5, 66, 72, listOf("Powerplay", "Swing")),
        Player("mi_chahar", "Deepak Chahar", "MI", PlayerRole.BOWL, 8.0, 50, 34, listOf("Powerplay"))
    )

    private val cskPlayers = listOf(
        Player("csk_dhoni", "MS Dhoni", "CSK", PlayerRole.WK, 9.0, 51, 78, listOf("Finisher", "Death Overs")),
        Player("csk_conway", "Devon Conway", "CSK", PlayerRole.WK, 9.0, 61, 58, listOf("Powerplay", "Anchor")),
        Player("csk_gaikwad", "Ruturaj Gaikwad", "CSK", PlayerRole.BAT, 10.0, 71, 82, listOf("Hot Form", "Anchor")),
        Player("csk_dube", "Shivam Dube", "CSK", PlayerRole.BAT, 9.0, 63, 66, listOf("Spin Basher", "Six Hitter")),
        Player("csk_rachin", "Rachin Ravindra", "CSK", PlayerRole.BAT, 8.5, 56, 47, listOf("Powerplay")),
        Player("csk_tripathi", "Rahul Tripathi", "CSK", PlayerRole.BAT, 8.0, 46, 29, listOf("Intent")),
        Player("csk_jadeja", "Ravindra Jadeja", "CSK", PlayerRole.AR, 9.5, 68, 76, listOf("Spin Threat", "Chepauk Ace")),
        Player("csk_curran", "Sam Curran", "CSK", PlayerRole.AR, 9.0, 61, 59, listOf("Death Overs", "All-Phase")),
        Player("csk_ashwin", "R. Ashwin", "CSK", PlayerRole.AR, 8.5, 55, 48, listOf("Spin Threat", "Powerplay")),
        Player("csk_pathirana", "Matheesha Pathirana", "CSK", PlayerRole.BOWL, 9.5, 70, 74, listOf("Death Overs", "Hot Form")),
        Player("csk_noor", "Noor Ahmad", "CSK", PlayerRole.BOWL, 9.0, 64, 65, listOf("Spin Threat", "Wicket Taker")),
        Player("csk_khaleel", "Khaleel Ahmed", "CSK", PlayerRole.BOWL, 8.0, 52, 37, listOf("Powerplay"))
    )

    private val rcbPlayers = listOf(
        Player("rcb_salt", "Phil Salt", "RCB", PlayerRole.WK, 9.5, 67, 73, listOf("Powerplay", "Hot Form")),
        Player("rcb_jitesh", "Jitesh Sharma", "RCB", PlayerRole.WK, 8.0, 48, 33, listOf("Finisher")),
        Player("rcb_kohli", "Virat Kohli", "RCB", PlayerRole.BAT, 11.0, 81, 92, listOf("Hot Form", "Chinnaswamy King")),
        Player("rcb_patidar", "Rajat Patidar", "RCB", PlayerRole.BAT, 9.0, 61, 64, listOf("Spin Basher")),
        Player("rcb_david", "Tim David", "RCB", PlayerRole.BAT, 8.5, 51, 41, listOf("Death Overs")),
        Player("rcb_padikkal", "Devdutt Padikkal", "RCB", PlayerRole.BAT, 8.0, 45, 25, listOf("Top Order")),
        Player("rcb_livingstone", "Liam Livingstone", "RCB", PlayerRole.AR, 9.5, 65, 69, listOf("Six Hitter", "Spin Threat")),
        Player("rcb_krunal", "Krunal Pandya", "RCB", PlayerRole.AR, 8.5, 56, 49, listOf("Economy", "Middle Overs")),
        Player("rcb_shepherd", "Romario Shepherd", "RCB", PlayerRole.AR, 8.0, 50, 32, listOf("Death Overs")),
        Player("rcb_hazlewood", "Josh Hazlewood", "RCB", PlayerRole.BOWL, 9.5, 68, 70, listOf("Powerplay", "Accuracy")),
        Player("rcb_bhuvneshwar", "Bhuvneshwar Kumar", "RCB", PlayerRole.BOWL, 8.5, 55, 44, listOf("Swing", "Death Overs")),
        Player("rcb_suyash", "Suyash Sharma", "RCB", PlayerRole.BOWL, 7.5, 47, 29, listOf("Spin Threat"))
    )

    private val kkrPlayers = listOf(
        Player("kkr_decock", "Quinton de Kock", "KKR", PlayerRole.WK, 9.5, 64, 67, listOf("Powerplay", "Lefty")),
        Player("kkr_gurbaz", "Rahmanullah Gurbaz", "KKR", PlayerRole.WK, 8.0, 49, 28, listOf("Powerplay")),
        Player("kkr_iyer", "Venkatesh Iyer", "KKR", PlayerRole.BAT, 9.0, 61, 60, listOf("Middle Overs", "Hot Form")),
        Player("kkr_rinku", "Rinku Singh", "KKR", PlayerRole.BAT, 9.0, 59, 63, listOf("Finisher", "Death Overs")),
        Player("kkr_rahane", "Ajinkya Rahane", "KKR", PlayerRole.BAT, 8.5, 53, 42, listOf("Anchor")),
        Player("kkr_angkrish", "Angkrish Raghuvanshi", "KKR", PlayerRole.BAT, 7.5, 44, 24, listOf("Top Order")),
        Player("kkr_narine", "Sunil Narine", "KKR", PlayerRole.AR, 10.5, 79, 89, listOf("Hot Form", "Powerplay")),
        Player("kkr_russell", "Andre Russell", "KKR", PlayerRole.AR, 10.0, 74, 84, listOf("Death Overs", "Six Hitter")),
        Player("kkr_ramandeep", "Ramandeep Singh", "KKR", PlayerRole.AR, 8.0, 48, 31, listOf("Finisher")),
        Player("kkr_varun", "Varun Chakaravarthy", "KKR", PlayerRole.BOWL, 9.5, 69, 75, listOf("Spin Threat", "Hot Form")),
        Player("kkr_rana", "Harshit Rana", "KKR", PlayerRole.BOWL, 8.5, 58, 54, listOf("Death Overs", "Hit the Deck")),
        Player("kkr_nortje", "Anrich Nortje", "KKR", PlayerRole.BOWL, 8.5, 56, 46, listOf("Express Pace"))
    )

    private val engPlayers = listOf(
        Player("eng_buttler", "Jos Buttler", "ENG", PlayerRole.WK, 10.0, 72, 82, listOf("Hot Form", "Powerplay")),
        Player("eng_salt", "Phil Salt", "ENG", PlayerRole.WK, 9.0, 60, 55, listOf("Aggressive")),
        Player("eng_root", "Joe Root", "ENG", PlayerRole.BAT, 9.5, 66, 65, listOf("Anchor", "Spin Player")),
        Player("eng_brook", "Harry Brook", "ENG", PlayerRole.BAT, 9.0, 62, 59, listOf("Middle Overs", "Hot Form")),
        Player("eng_duckett", "Ben Duckett", "ENG", PlayerRole.BAT, 8.5, 55, 44, listOf("Powerplay")),
        Player("eng_bethell", "Jacob Bethell", "ENG", PlayerRole.BAT, 8.0, 49, 30, listOf("Lefty")),
        Player("eng_livingstone", "Liam Livingstone", "ENG", PlayerRole.AR, 9.0, 59, 53, listOf("Six Hitter")),
        Player("eng_overton", "Jamie Overton", "ENG", PlayerRole.AR, 8.0, 48, 27, listOf("All-Phase")),
        Player("eng_curran", "Sam Curran", "ENG", PlayerRole.AR, 8.5, 54, 41, listOf("Death Overs")),
        Player("eng_archer", "Jofra Archer", "ENG", PlayerRole.BOWL, 9.5, 65, 68, listOf("Express Pace", "Powerplay")),
        Player("eng_rashid", "Adil Rashid", "ENG", PlayerRole.BOWL, 9.0, 61, 57, listOf("Spin Threat", "Middle Overs")),
        Player("eng_wood", "Mark Wood", "ENG", PlayerRole.BOWL, 8.5, 56, 43, listOf("Express Pace"))
    )

    fun playersForTeam(teamCode: String): List<Player> {
        return when (teamCode.uppercase()) {
            "IND" -> indPlayers
            "AUS" -> ausPlayers
            "MI" -> miPlayers
            "CSK" -> cskPlayers
            "RCB" -> rcbPlayers
            "KKR" -> kkrPlayers
            "ENG" -> engPlayers
            else -> generateGenericSquad(teamCode.uppercase())
        }
    }

    fun playersForMatch(match: CricketMatch): List<Player> {
        return playersForTeam(match.teamA.code) + playersForTeam(match.teamB.code)
    }

    private fun generateGenericSquad(code: String): List<Player> = listOf(
        Player("${code}_1", "$code Keeper A", code, PlayerRole.WK, 9.0, 58, 52, listOf("Powerplay")),
        Player("${code}_2", "$code Keeper B", code, PlayerRole.WK, 7.5, 42, 22, listOf("Finisher")),
        Player("${code}_3", "$code Opener X", code, PlayerRole.BAT, 10.0, 72, 78, listOf("Hot Form")),
        Player("${code}_4", "$code Anchor Y", code, PlayerRole.BAT, 9.5, 64, 61, listOf("Anchor")),
        Player("${code}_5", "$code Striker Z", code, PlayerRole.BAT, 8.5, 54, 45, listOf("Middle Overs")),
        Player("${code}_6", "$code Finisher F", code, PlayerRole.BAT, 8.0, 49, 33, listOf("Death Overs")),
        Player("${code}_7", "$code All-Rounder 1", code, PlayerRole.AR, 9.5, 67, 70, listOf("Hot Form")),
        Player("${code}_8", "$code All-Rounder 2", code, PlayerRole.AR, 8.5, 57, 48, listOf("Spin Threat")),
        Player("${code}_9", "$code All-Rounder 3", code, PlayerRole.AR, 8.0, 50, 31, listOf("All-Phase")),
        Player("${code}_10", "$code Pace Ace", code, PlayerRole.BOWL, 9.5, 68, 72, listOf("Death Overs")),
        Player("${code}_11", "$code Spin Maestro", code, PlayerRole.BOWL, 9.0, 61, 59, listOf("Spin Threat")),
        Player("${code}_12", "$code Swing Pacer", code, PlayerRole.BOWL, 8.0, 52, 37, listOf("Powerplay"))
    )

    fun initialRewards(): List<VirtualRewardItem> = listOf(
        VirtualRewardItem(
            id = "rew_tip_pass",
            title = "AI Captain Pro Tip Pass (3 Matches)",
            description = "Unlocks priority tactical Captain & Vice-Captain breakdown badges.",
            costCoins = 300,
            categoryTag = "BOOST"
        ),
        VirtualRewardItem(
            id = "rew_neon_frame",
            title = "Custom Neon Profile Frame",
            description = "Equips an electric cyan & lime pulse frame on your Leaderboard badge.",
            costCoins = 450,
            categoryTag = "COSMETIC"
        ),
        VirtualRewardItem(
            id = "rew_streak_shield",
            title = "VIP Streak Shield (1 Protection)",
            description = "Automatically protects your OverPulse win streak on a missed call.",
            costCoins = 600,
            categoryTag = "SHIELD"
        ),
        VirtualRewardItem(
            id = "rew_snack_50",
            title = "₹50 Partner Snack Voucher (Demo Code)",
            description = "Free-to-play promotional demo voucher code for match-night snacks.",
            costCoins = 1200,
            categoryTag = "DEMO VOUCHER"
        )
    )

    fun baseLeaderboard(): List<LeaderboardEntry> = listOf(
        LeaderboardEntry(1, "AK", "Aarav_King18", 9, 4850, 2410),
        LeaderboardEntry(2, "RS", "RiyaStriker", 7, 4120, 2180),
        LeaderboardEntry(3, "VP", "VikramPulse", 6, 3690, 1940),
        LeaderboardEntry(4, "NS", "NehaSixers", 5, 2940, 1620),
        LeaderboardEntry(5, "DK", "Dev_Keeper", 4, 2280, 1390),
        LeaderboardEntry(6, "SM", "SamarthYorker", 2, 1610, 980)
    )
}
