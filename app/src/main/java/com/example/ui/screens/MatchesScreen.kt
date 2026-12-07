package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Stadium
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CricketCatalog
import com.example.model.CricketMatch
import com.example.model.MatchFilter
import com.example.model.MatchFormat
import com.example.model.MatchStatus
import com.example.model.SavedTeam
import com.example.ui.components.TeamBadgeCircle
import com.example.ui.components.formatTimer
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
fun MatchesScreen(
    matches: List<CricketMatch>,
    savedTeams: List<SavedTeam>,
    selectedFilter: MatchFilter,
    searchQuery: String,
    onSelectFilter: (MatchFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onCreateOrEditTeam: (String, String?) -> Unit,
    onOpenOverArena: (String) -> Unit,
    onOpenAiDuel: (String) -> Unit,
    onDeleteTeam: (String) -> Unit,
    onDuplicateTeam: (SavedTeam) -> Unit,
    onUseTeamInDuel: (SavedTeam) -> Unit
) {
    val filteredMatches = matches.filter { match ->
        val matchesTab = when (selectedFilter) {
            MatchFilter.ALL -> true
            MatchFilter.LIVE -> match.status == MatchStatus.LIVE
            MatchFilter.T20 -> match.format == MatchFormat.T20 || match.format == MatchFormat.T20I
            MatchFilter.ODI -> match.format == MatchFormat.ODI
            MatchFilter.SAVED_TEAMS -> false
        }
        val q = searchQuery.trim()
        val matchesQuery = q.isEmpty() ||
            match.title.contains(q, ignoreCase = true) ||
            match.venue.contains(q, ignoreCase = true) ||
            match.teamA.name.contains(q, ignoreCase = true) ||
            match.teamB.name.contains(q, ignoreCase = true)
        matchesTab && matchesQuery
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
            // Hero Broadcast Banner
            item {
                MatchCenterHeroBanner(
                    liveCount = matches.count { it.status == MatchStatus.LIVE },
                    savedCount = savedTeams.size
                )
            }

            // Filter Pills
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MatchFilter.entries.forEach { filter ->
                        val active = filter == selectedFilter
                        Surface(
                            color = if (active) NeonLime else CardSlate,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(
                                1.dp,
                                if (active) NeonLime else BorderSlate
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { onSelectFilter(filter) }
                                .testTag("filter_pill_${filter.name.lowercase()}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    color = if (active) MidnightSlate else TextSecondary
                                )
                                if (filter == MatchFilter.SAVED_TEAMS) {
                                    Spacer(Modifier.width(6.dp))
                                    Surface(
                                        color = if (active) MidnightSlate else ElevatedSlate,
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = "${savedTeams.size}",
                                            style = TabularNumberStyle.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (active) NeonLime else ElectricCyan,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Search Bar when more than 3 matches & not on Saved Teams
            if (selectedFilter != MatchFilter.SAVED_TEAMS && matches.size > 3) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = {
                            Text(
                                "Search match, team, or stadium...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = BorderSlate,
                            focusedContainerColor = CardSlate,
                            unfocusedContainerColor = CardSlate,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("match_search_input")
                    )
                }
            }

            if (selectedFilter == MatchFilter.SAVED_TEAMS) {
                if (savedTeams.isEmpty()) {
                    item {
                        EmptySavedTeamsCard(
                            onJumpToMatches = { onSelectFilter(MatchFilter.ALL) }
                        )
                    }
                } else {
                    items(savedTeams, key = { it.id }) { team ->
                        val match = matches.firstOrNull { it.id == team.matchId }
                        SavedTeamCard(
                            team = team,
                            match = match,
                            onEdit = { onCreateOrEditTeam(team.matchId, team.id) },
                            onDuplicate = { onDuplicateTeam(team) },
                            onDelete = { onDeleteTeam(team.id) },
                            onUseInDuel = { onUseTeamInDuel(team) }
                        )
                    }
                }
            } else {
                if (filteredMatches.isEmpty()) {
                    item {
                        Surface(
                            color = CardSlate,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, BorderSlate),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Stadium,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "No matches match this filter",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                } else {
                    items(filteredMatches, key = { it.id }) { match ->
                        val teamCount = savedTeams.count { it.matchId == match.id }
                        val latestTeamId = savedTeams.firstOrNull { it.matchId == match.id }?.id
                        MatchCard(
                            match = match,
                            savedTeamCount = teamCount,
                            onCreateOrEditTeam = {
                                if (teamCount > 0 && latestTeamId != null) {
                                    onCreateOrEditTeam(match.id, latestTeamId)
                                } else {
                                    onCreateOrEditTeam(match.id, null)
                                }
                            },
                            onCreateExtraTeam = { onCreateOrEditTeam(match.id, null) },
                            onOverArena = { onOpenOverArena(match.id) },
                            onAiDuel = { onOpenAiDuel(match.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchCenterHeroBanner(liveCount: Int, savedCount: Int) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderBright),
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_stadium_night),
                contentDescription = "Cricket stadium night floodlights",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                MidnightSlate.copy(alpha = 0.92f),
                                MidnightSlate.copy(alpha = 0.65f),
                                MidnightSlate.copy(alpha = 0.85f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MATCH CENTER",
                        style = MaterialTheme.typography.labelMedium.copy(
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = ElectricCyan
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Build XI • Call Every Over • Duel AI",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "$liveCount Live Matches • $savedCount Saved Squads",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchCard(
    match: CricketMatch,
    savedTeamCount: Int,
    onCreateOrEditTeam: () -> Unit,
    onCreateExtraTeam: () -> Unit,
    onOverArena: () -> Unit,
    onAiDuel: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "liveMatchPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "matchDot"
    )

    Surface(
        color = CardSlate,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (match.status == MatchStatus.LIVE) ElectricCyan.copy(alpha = 0.35f) else BorderSlate
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("match_card_${match.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top Row: Format + Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = ElevatedSlate,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, BorderBright)
                    ) {
                        Text(
                            text = match.format.label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ElectricCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = match.seriesLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                when (match.status) {
                    MatchStatus.LIVE -> {
                        Surface(
                            color = RoseDangerDark,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, RoseDanger.copy(alpha = 0.55f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .alpha(pulseAlpha)
                                        .clip(CircleShape)
                                        .background(RoseDanger)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "LIVE • Ov ${match.liveState.overDisplay}",
                                    style = TabularNumberStyle.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = RoseDanger
                                )
                            }
                        }
                    }
                    MatchStatus.UPCOMING -> {
                        Surface(
                            color = AmberGoldDark,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = formatTimer(match.countdownSeconds),
                                style = TabularNumberStyle.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = AmberGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    MatchStatus.COMPLETED -> {
                        Surface(
                            color = ElevatedSlate,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "COMPLETED",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Middle Row: Team A vs Venue/Score vs Team B
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Team
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    TeamBadgeCircle(team = match.teamA, size = 40.dp)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = match.teamA.code,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = match.teamA.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Center VS + Score / Venue
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 6.dp)
                ) {
                    if (match.status == MatchStatus.LIVE) {
                        Text(
                            text = "${match.liveState.totalRuns}/${match.liveState.wickets}",
                            style = TabularNumberStyle.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = NeonLime
                        )
                    } else {
                        Text(
                            text = "VS",
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.sp),
                            color = TextMuted
                        )
                    }
                    Text(
                        text = match.venue,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Right Team
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = match.teamB.code,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = match.teamB.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    TeamBadgeCircle(team = match.teamB, size = 40.dp)
                }
            }

            Spacer(Modifier.height(10.dp))

            // Pitch & Weather micro-strip
            Surface(
                color = ElevatedSlate,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Pitch: ${match.pitchNote} • Avg 1st Inn: ${match.avgFirstInnings}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            // Bottom Action Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onCreateOrEditTeam,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonLime,
                        contentColor = MidnightSlate
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(44.dp)
                        .testTag("create_team_${match.id}")
                ) {
                    Icon(
                        imageVector = if (savedTeamCount > 0) Icons.Rounded.Edit else Icons.Rounded.Groups,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (savedTeamCount > 0) "Edit Team ($savedTeamCount)" else "Create Team",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        maxLines = 1
                    )
                }

                if (savedTeamCount > 0) {
                    OutlinedButton(
                        onClick = onCreateExtraTeam,
                        border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add another team",
                            tint = NeonLime,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                OutlinedButton(
                    onClick = onOverArena,
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("over_arena_${match.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Over Arena",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = ElectricCyan,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onAiDuel,
                    border = BorderStroke(1.dp, BorderBright),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(0.85f)
                        .height(44.dp)
                        .testTag("ai_duel_${match.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SmartToy,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "AI Duel",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = TextPrimary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedTeamCard(
    team: SavedTeam,
    match: CricketMatch?,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onUseInDuel: () -> Unit
) {
    val matchPlayers = if (match != null) CricketCatalog.playersForMatch(match) else emptyList()
    val captain = matchPlayers.firstOrNull { it.id == team.captainId }
    val vice = matchPlayers.firstOrNull { it.id == team.viceCaptainId }

    Surface(
        color = CardSlate,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = team.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = match?.title ?: team.matchId,
                        style = MaterialTheme.typography.bodySmall,
                        color = ElectricCyan
                    )
                }
                Surface(
                    color = ElevatedSlate,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${team.totalCreditsUsed} Cr",
                        style = TabularNumberStyle.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = NeonLime,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = AmberGoldDark,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "C 2x",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = AmberGold
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = captain?.name ?: "Captain",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    color = ElectricCyanDark,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "VC 1.5x",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ElectricCyan
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = vice?.name ?: "Vice",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(color = BorderSlate, modifier = Modifier.padding(vertical = 10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit team", tint = TextPrimary)
                    }
                    IconButton(onClick = onDuplicate, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate team", tint = TextSecondary)
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete team", tint = RoseDanger)
                    }
                }
                Button(
                    onClick = onUseInDuel,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = MidnightSlate
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(42.dp)
                ) {
                    Icon(Icons.Rounded.SmartToy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Use in AI Duel", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp))
                }
            }
        }
    }
}

@Composable
private fun EmptySavedTeamsCard(onJumpToMatches: () -> Unit) {
    Surface(
        color = CardSlate,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderSlate),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Groups,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "No Saved Teams Yet",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Tap Create Team on any match card to build an 11-player squad within 100.0 Cr.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onJumpToMatches,
                colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = MidnightSlate),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Browse Matches", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
