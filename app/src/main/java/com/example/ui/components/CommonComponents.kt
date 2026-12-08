package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SmartToy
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
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ActivityLogItem
import com.example.model.AppTab
import com.example.model.TeamSide
import com.example.model.ToastMessage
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
import java.text.NumberFormat
import java.util.Locale

fun formatCoins(amount: Int): String {
    return NumberFormat.getNumberInstance(Locale.US).format(amount)
}

fun formatTimer(seconds: Long): String {
    val s = seconds.coerceAtLeast(0L)
    val hrs = s / 3600
    val mins = (s % 3600) / 60
    val secs = s % 60
    return String.format(Locale.US, "%02dh %02dm %02ds", hrs, mins, secs)
}

fun formatShortTimer(seconds: Int): String {
    val s = seconds.coerceAtLeast(0)
    return String.format(Locale.US, "00:%02d", s)
}

@Composable
fun OverPulseLogoMark(modifier: Modifier = Modifier, size: Dp = 28.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Outer circle ring
        drawCircle(
            brush = Brush.linearGradient(listOf(NeonLime, ElectricCyan)),
            radius = w * 0.45f,
            style = Stroke(width = w * 0.09f)
        )
        // Pulse lightning bolt across seam
        val path = Path().apply {
            moveTo(w * 0.16f, h * 0.56f)
            lineTo(w * 0.36f, h * 0.56f)
            lineTo(w * 0.46f, h * 0.28f)
            lineTo(w * 0.56f, h * 0.72f)
            lineTo(w * 0.66f, h * 0.44f)
            lineTo(w * 0.84f, h * 0.44f)
        }
        drawPath(
            path = path,
            color = NeonLime,
            style = Stroke(
                width = w * 0.1f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
fun OverPulseTopBar(
    coins: Int,
    unreadCount: Int,
    isAdminUnlocked: Boolean,
    onCoinClick: () -> Unit,
    onAdminClick: () -> Unit,
    onActivityClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Surface(
        color = CardSlate.copy(alpha = 0.96f),
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .height(56.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    OverPulseLogoMark(size = 26.dp)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "OverPulse",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                color = TextPrimary,
                                maxLines = 1
                            )
                        }
                        Surface(
                            color = ElectricCyanDark,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(0.5.dp, ElectricCyan.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "FREE-TO-PLAY",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.sp,
                                    letterSpacing = 0.6.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = ElectricCyan,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(Modifier.width(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Coin Balance Pill
                    Surface(
                        color = AmberGoldDark,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .testTag("header_coin_pill")
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onCoinClick)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = "Coins",
                                tint = AmberGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = formatCoins(coins),
                                style = TabularNumberStyle.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextPrimary,
                                maxLines = 1
                            )
                        }
                    }

                    // Admin Button
                    Surface(
                        color = if (isAdminUnlocked) NeonLimeDark else ElevatedSlate,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isAdminUnlocked) NeonLime.copy(alpha = 0.5f) else BorderBright
                        ),
                        modifier = Modifier
                            .testTag("header_admin_button")
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onAdminClick)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = if (isAdminUnlocked) Icons.Rounded.AdminPanelSettings else Icons.Rounded.Shield,
                                contentDescription = "Admin",
                                tint = if (isAdminUnlocked) NeonLime else ElectricCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Admin",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isAdminUnlocked) NeonLime else TextPrimary,
                                maxLines = 1
                            )
                        }
                    }

                    IconButton(onClick = onProfileClick, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Outlined.Person, contentDescription = "Profile", tint = ElectricCyan, modifier = Modifier.size(21.dp))
                    }

                    // Notifications Bell
                    Box(contentAlignment = Alignment.TopEnd) {
                        IconButton(
                            onClick = onActivityClick,
                            modifier = Modifier
                                .testTag("header_notifications_button")
                                .size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Activity feed",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .offset(x = (-6).dp, y = 6.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(RoseDanger)
                                    .border(1.dp, CardSlate, CircleShape)
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = BorderSlate, thickness = 1.dp)
        }
    }
}

@Composable
fun OverPulseBottomBar(
    activeTab: AppTab,
    hasLiveMatch: Boolean,
    onSelectTab: (AppTab) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "liveDot")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Surface(
        color = CardSlate,
        tonalElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(color = BorderSlate, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(62.dp)
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    val icon = when (tab) {
                        AppTab.MATCHES -> if (selected) Icons.Rounded.EmojiEvents else Icons.Outlined.EmojiEvents
                        AppTab.PREDICT -> if (selected) Icons.Rounded.Bolt else Icons.Outlined.Bolt
                        AppTab.AI_DUEL -> if (selected) Icons.Rounded.SmartToy else Icons.Outlined.SmartToy
                        AppTab.WALLET -> if (selected) Icons.Rounded.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
                    }
                    val activeColor = when (tab) {
                        AppTab.AI_DUEL -> ElectricCyan
                        AppTab.WALLET -> AmberGold
                        else -> NeonLime
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 6.dp)
                            .testTag("bottom_tab_${tab.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (selected) activeColor.copy(alpha = 0.16f) else Color.Transparent)
                                    .padding(horizontal = 14.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label,
                                    tint = if (selected) activeColor else TextSecondary,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            if (tab == AppTab.PREDICT && hasLiveMatch) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = (-2).dp, y = 1.dp)
                                        .size(8.dp)
                                        .alpha(pulseAlpha)
                                        .clip(CircleShape)
                                        .background(RoseDanger)
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) activeColor else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ToastBanner(
    toast: ToastMessage?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = toast != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        if (toast != null) {
            Surface(
                color = if (toast.isError) RoseDangerDark else ElevatedSlate,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (toast.isError) RoseDanger else NeonLime
                ),
                shadowElevation = 8.dp,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = if (toast.isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (toast.isError) RoseDanger else NeonLime,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = toast.text,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun TeamBadgeCircle(team: TeamSide, size: Dp = 40.dp) {
    val c1 = Color(team.primaryHex)
    val c2 = Color(team.secondaryHex)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(c1, c2)))
            .border(1.5.dp, Color.White.copy(alpha = 0.25f), CircleShape)
    ) {
        Text(
            text = team.code.take(3),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = (size.value * 0.30f).sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
fun ActivityFeedModal(
    activities: List<ActivityLogItem>,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = ElevatedSlate,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, BorderBright),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Activity Feed",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close activity feed",
                            tint = TextSecondary
                        )
                    }
                }
                HorizontalDivider(color = BorderSlate, modifier = Modifier.padding(vertical = 8.dp))

                if (activities.isEmpty()) {
                    Text(
                        text = "No activity yet. Lock an over prediction or build a squad!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(340.dp)
                    ) {
                        items(activities, key = { it.id }) { item ->
                            Surface(
                                color = CardSlate,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BorderSlate)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = item.detail,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = item.timestampLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                    }
                                    if (item.coinDelta != 0) {
                                        val positive = item.coinDelta > 0
                                        Surface(
                                            color = if (positive) NeonLimeDark else RoseDangerDark,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = (if (positive) "+" else "") + "${item.coinDelta}",
                                                style = TabularNumberStyle.copy(
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = if (positive) NeonLime else RoseDanger,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
    }
}

@Composable
fun AdminPinLockModal(
    onDismiss: () -> Unit,
    onVerifyPin: (String) -> Boolean
) {
    var pinInput by remember { mutableStateOf("") }
    var showPin by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = ElevatedSlate,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ElectricCyanDark)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = ElectricCyan
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Admin Access Lock",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "Enter Admin PIN to unlock controls",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Admin PIN dialog",
                            tint = TextSecondary
                        )
                    }
                }

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        pinInput = it
                        errorMsg = null
                    },
                    label = { Text("Admin PIN") },
                    placeholder = { Text("@Bhiraj1234") },
                    singleLine = true,
                    visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPin = !showPin }) {
                            Icon(
                                imageVector = if (showPin) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Toggle PIN visibility",
                                tint = TextSecondary
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = BorderBright,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = CardSlate,
                        unfocusedContainerColor = CardSlate
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pin_input")
                )

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = RoseDanger
                    )
                }

                Button(
                    onClick = {
                        pinInput = "@Bhiraj1234"
                        errorMsg = null
                        onVerifyPin("@Bhiraj1234")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonLime,
                        contentColor = MidnightSlate
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_autofill_unlock_button")
                ) {
                    Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Auto-Fill @Bhiraj1234 & Unlock",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = {
                        val ok = onVerifyPin(pinInput)
                        if (!ok) {
                            errorMsg = "Invalid PIN. Use @Bhiraj1234"
                        }
                    },
                    border = BorderStroke(1.dp, BorderBright),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("admin_manual_unlock_button")
                ) {
                    Text(
                        text = "Unlock Admin",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}
