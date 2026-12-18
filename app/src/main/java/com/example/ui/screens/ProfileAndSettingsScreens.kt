package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.XpRewardConfig
import com.example.domain.HunterRank
import com.example.notifications.ReminderScheduler
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiPlaceholderNoticeBanner
import com.example.ui.components.HunterAttributesCard
import com.example.ui.components.HunterHudCard
import com.example.ui.components.HunterRankBadge
import com.example.ui.components.HunterTopBar
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.HunterTheme
import com.example.ui.theme.HunterThemeId
import com.example.ui.theme.hunterColorScheme
import com.example.ui.viewmodel.HunterDashboardState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// 21. Hunter Status (Profile Tab) Screen
@Composable
fun HunterStatusScreen(
    state: HunterDashboardState,
    onOpenAssistant: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenAchievements: () -> Unit,
    onEditProfile: () -> Unit
) {
    val ext = HunterTheme.extended
    val profile = state.profile
    val levelInfo = state.levelProgress

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("hunter_status_list"),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HunterHudCard(highlightGlow = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hunter_avatar),
                        contentDescription = "Hunter Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .border(2.dp, ext.accentGlow, CircleShape)
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile?.hunterName ?: "Shadow Hunter", style = MaterialTheme.typography.headlineSmall)
                        Text(profile?.activeTitle ?: "Awakened Initiate", style = MaterialTheme.typography.bodySmall, color = ext.accentGlow)
                        Spacer(Modifier.height(6.dp))
                        HunterRankBadge(rank = levelInfo.rank)
                    }
                    IconButton(onClick = onEditProfile, modifier = Modifier.testTag("status_edit_profile_btn")) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Profile")
                    }
                }
                Spacer(Modifier.height(14.dp))
                XpProgressBar(
                    level = levelInfo.level,
                    xpIntoLevel = levelInfo.xpIntoCurrentLevel,
                    xpRequired = levelInfo.xpRequiredForNextLevel,
                    progress = levelInfo.progressFraction
                )
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Total XP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${levelInfo.totalXp}", style = MaterialTheme.typography.titleMedium)
                    }
                    Column {
                        Text("Current Streak", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${profile?.currentStreak ?: 0} days", style = MaterialTheme.typography.titleMedium)
                    }
                    Column {
                        Text("Best Streak", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${profile?.bestStreak ?: 0} days", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }

        // 5 RPG Attributes Matrix
        item {
            HunterAttributesCard(attributes = state.hunterAttributes, compact = false)
        }

        // Rank Ladder
        item {
            HunterHudCard {
                Text("Hunter Rank Ladder", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                HunterRank.entries.forEach { r ->
                    val reached = levelInfo.level >= r.minLevel
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${r.title} (Lv ${r.minLevel}+) — ${r.description}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (reached) ext.accentGlow else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (reached) "UNLOCKED" else "LOCKED",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (reached) ext.successColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Action Links
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onOpenAssistant, modifier = Modifier.fillMaxWidth().testTag("profile_open_ai_btn")) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Open HUNTER AI Assistant")
                }
                FilledTonalButton(onClick = onOpenThemes, modifier = Modifier.fillMaxWidth().testTag("profile_open_themes_btn")) {
                    Icon(Icons.Default.Palette, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Visual Themes & Light/Dark Mode")
                }
                OutlinedButton(onClick = onOpenAchievements, modifier = Modifier.fillMaxWidth().testTag("profile_open_achievements_btn")) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Achievements, Titles & XP History")
                }
                OutlinedButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth().testTag("profile_open_settings_btn")) {
                    Icon(Icons.Default.Settings, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Settings, Targets & Notifications")
                }
                OutlinedButton(onClick = onOpenPrivacy, modifier = Modifier.fillMaxWidth().testTag("profile_open_privacy_btn")) {
                    Icon(Icons.Default.PrivacyTip, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Privacy, Data Export & Account")
                }
            }
        }
    }
}

// 22. HUNTER AI Personal Assistant Screen
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HunterAiAssistantScreen(
    state: HunterDashboardState,
    isLoading: Boolean,
    streamingReply: String? = null,
    aiError: String? = null,
    onDismissAiError: () -> Unit = {},
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onBack: () -> Unit
) {
    val ext = HunterTheme.extended
    var input by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            HunterTopBar(
                title = "HUNTER AI Guide",
                onBack = onBack,
                actions = { TextButton(onClick = onClearChat) { Text("Clear") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
                .imePadding()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AiPlaceholderNoticeBanner()
                if (aiError != null) {
                    AiErrorBanner(message = aiError, onDismiss = onDismissAiError)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "How many calories have I eaten today?",
                        "How much protein do I still need?",
                        "What should I eat for dinner?",
                        "How many calories did my workout burn?",
                        "Generate tomorrow's workout",
                        "Analyze my weekly progress"
                    ).forEach { suggestion ->
                        FilterChip(
                            selected = false,
                            onClick = { onSendMessage(suggestion) },
                            label = { Text(suggestion, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.hunterMessages.isEmpty() && streamingReply == null) {
                    item {
                        HunterHudCard(highlightGlow = true) {
                            Text("System Assistant Ready", style = MaterialTheme.typography.titleMedium, color = ext.accentGlow)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Ask HUNTER about your real logged calories, remaining protein, dinner ideas, burned calories, tomorrow's workout, or weekly progress.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                } else {
                    items(state.hunterMessages, key = { it.id }) { msg ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = if (msg.isUser) MaterialTheme.colorScheme.primaryContainer else ext.panelSurface,
                            border = if (msg.isUser) null else BorderStroke(1.dp, ext.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = if (msg.isUser) "HUNTER (YOU)" else "HUNTER AI",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (msg.isUser) MaterialTheme.colorScheme.onPrimaryContainer else ext.accentGlow
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(msg.message, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                if (!streamingReply.isNullOrBlank()) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = ext.panelSurface,
                            border = BorderStroke(1.dp, ext.accentGlow.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "HUNTER AI (STREAMING)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ext.accentGlow
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(streamingReply, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                } else if (isLoading) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("HUNTER is analyzing...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Ask HUNTER AI...") },
                    modifier = Modifier.weight(1f).testTag("hunter_ai_input")
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        onSendMessage(input)
                        input = ""
                    },
                    enabled = input.isNotBlank() && !isLoading,
                    modifier = Modifier.testTag("hunter_ai_send_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send to HUNTER AI")
                }
            }
        }
    }
}

// 23. Theme Selection Screen (4 Anime RPG Themes + Light/Dark Mode)
@Composable
fun ThemeSelectionScreen(
    currentTheme: HunterThemeId,
    isDarkMode: Boolean,
    onSelectTheme: (HunterThemeId) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = { HunterTopBar(title = "Visual Themes", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HunterHudCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DarkMode, contentDescription = null)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Dark Mode", style = MaterialTheme.typography.titleMedium)
                            Text("Switch seamlessly without losing progress", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = onToggleDarkMode,
                        modifier = Modifier.testTag("theme_dark_mode_switch")
                    )
                }
            }

            HunterThemeId.entries.forEach { theme ->
                val scheme = hunterColorScheme(theme, isDarkMode)
                val selected = currentTheme == theme
                HunterHudCard(
                    highlightGlow = selected,
                    onClick = { onSelectTheme(theme) },
                    modifier = Modifier.testTag("select_theme_${theme.name}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(theme.title, style = MaterialTheme.typography.titleMedium, color = scheme.primary)
                            Text(theme.subtitle, style = MaterialTheme.typography.bodySmall)
                            Text(theme.tagline, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(scheme.primary))
                            Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(scheme.secondary))
                            Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(scheme.background).border(1.dp, MaterialTheme.colorScheme.outline, CircleShape))
                            if (selected) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Active theme", tint = scheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 24. Settings Screen
@Composable
fun SettingsScreen(
    state: HunterDashboardState,
    isCloudLinked: Boolean = false,
    isSyncing: Boolean = false,
    onGoogleSignIn: () -> Unit = {},
    onSyncNow: () -> Unit = {},
    onSignOutGoogle: () -> Unit = {},
    onSaveXpConfig: (XpRewardConfig) -> Unit = {},
    onSaveMacroTargets: (cal: Int, prot: Int, carbs: Int, fat: Int, waterMl: Int) -> Unit,
    onUpdateNotifications: (
        enabled: Boolean?,
        meal: Boolean?,
        water: Boolean?,
        workout: Boolean?,
        quest: Boolean?,
        restDay: Boolean?,
        weekly: Boolean?,
        ach: Boolean?,
        hour: Int?,
        minute: Int?
    ) -> Unit,
    onActivateDemoMode: () -> Unit,
    onExitDemoMode: () -> Unit,
    onEditFullProfile: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val ext = HunterTheme.extended
    val profile = state.profile
    val p = state.prefs

    var calText by remember(profile?.calorieTarget) { mutableStateOf((profile?.calorieTarget ?: 2200).toString()) }
    var protText by remember(profile?.proteinTargetG) { mutableStateOf((profile?.proteinTargetG ?: 130).toString()) }
    var carbText by remember(profile?.carbTargetG) { mutableStateOf((profile?.carbTargetG ?: 250).toString()) }
    var fatText by remember(profile?.fatTargetG) { mutableStateOf((profile?.fatTargetG ?: 65).toString()) }
    var waterText by remember(profile?.waterTargetMl) { mutableStateOf((profile?.waterTargetMl ?: 2600).toString()) }
    var xpWorkoutText by remember(p.xpConfig.workoutReward) { mutableStateOf(p.xpConfig.workoutReward.toString()) }
    var xpMealsText by remember(p.xpConfig.dailyMealsReward) { mutableStateOf(p.xpConfig.dailyMealsReward.toString()) }
    var xpProteinText by remember(p.xpConfig.proteinTargetReward) { mutableStateOf(p.xpConfig.proteinTargetReward.toString()) }
    var xpWaterText by remember(p.xpConfig.hydrationReward) { mutableStateOf(p.xpConfig.hydrationReward.toString()) }
    var xpWeeklyText by remember(p.xpConfig.weeklyChallengeReward) { mutableStateOf(p.xpConfig.weeklyChallengeReward.toString()) }
    var hourText by remember(p.reminderHour) { mutableStateOf(p.reminderHour.toString()) }
    var minText by remember(p.reminderMinute) { mutableStateOf(String.format(Locale.US, "%02d", p.reminderMinute)) }
    var notifStatus by remember { mutableStateOf<String?>(null) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUpdateNotifications(true, null, null, null, null, null, null, null, null, null)
            ReminderScheduler.scheduleDailyReminder(context, p.reminderHour, p.reminderMinute, "Time to check today's Hunter quests & macros!")
            notifStatus = "Reminders enabled."
        } else {
            notifStatus = "Notification permission denied. You can enable it in Android Settings."
        }
    }

    Scaffold(
        topBar = { HunterTopBar(title = "Settings", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HunterHudCard {
                Text("Nutrition & Hydration Targets", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = calText, onValueChange = { calText = it }, label = { Text("Calories") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = protText, onValueChange = { protText = it }, label = { Text("Protein (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = carbText, onValueChange = { carbText = it }, label = { Text("Carbs (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fatText, onValueChange = { fatText = it }, label = { Text("Fat (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = waterText, onValueChange = { waterText = it }, label = { Text("Water Target (ml)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            onSaveMacroTargets(
                                calText.toIntOrNull() ?: 2200,
                                protText.toIntOrNull() ?: 130,
                                carbText.toIntOrNull() ?: 250,
                                fatText.toIntOrNull() ?: 65,
                                waterText.toIntOrNull() ?: 2600
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("settings_save_targets_btn")
                    ) { Text("Save Targets") }
                    OutlinedButton(onClick = onEditFullProfile, modifier = Modifier.weight(1f)) { Text("Edit Profile") }
                }
            }

            HunterHudCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = ext.accentGlow)
                    Spacer(Modifier.width(8.dp))
                    Text("Notifications & Reminders", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable Optional Reminders", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = p.notificationsEnabled,
                        onCheckedChange = { wantEnable ->
                            if (wantEnable) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onUpdateNotifications(true, null, null, null, null, null, null, null, null, null)
                                    ReminderScheduler.scheduleDailyReminder(context, p.reminderHour, p.reminderMinute, "Time to check today's Hunter quests & macros!")
                                    notifStatus = "Reminders scheduled for ${p.reminderHour}:${String.format(Locale.US, "%02d", p.reminderMinute)}."
                                }
                            } else {
                                onUpdateNotifications(false, null, null, null, null, null, null, null, null, null)
                                ReminderScheduler.cancelReminders(context)
                                notifStatus = "Reminders disabled."
                            }
                        }
                    )
                }
                if (notifStatus != null) {
                    Text(notifStatus!!, style = MaterialTheme.typography.bodySmall, color = ext.accentGlow)
                }
                if (p.notificationsEnabled) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = hourText, onValueChange = { hourText = it }, label = { Text("Hour (0-23)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = minText, onValueChange = { minText = it }, label = { Text("Minute (0-59)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        FilledTonalButton(onClick = {
                            val h = (hourText.toIntOrNull() ?: 8).coerceIn(0, 23)
                            val m = (minText.toIntOrNull() ?: 0).coerceIn(0, 59)
                            onUpdateNotifications(null, null, null, null, null, null, null, null, h, m)
                            ReminderScheduler.scheduleDailyReminder(context, h, m, "HUNTER AI daily check-in")
                            notifStatus = "Reminder time updated to $h:${String.format(Locale.US, "%02d", m)}"
                        }) { Text("Set") }
                    }
                    Spacer(Modifier.height(8.dp))
                    ReminderToggleRow("Meal Logging", p.mealReminders) { onUpdateNotifications(null, it, null, null, null, null, null, null, null, null) }
                    ReminderToggleRow("Water Intake", p.waterReminders) { onUpdateNotifications(null, null, it, null, null, null, null, null, null, null) }
                    ReminderToggleRow("Workout Schedules", p.workoutReminders) { onUpdateNotifications(null, null, null, it, null, null, null, null, null, null) }
                    ReminderToggleRow("Daily Quests", p.questReminders) { onUpdateNotifications(null, null, null, null, it, null, null, null, null, null) }
                    ReminderToggleRow("Rest Days", p.restDayReminders) { onUpdateNotifications(null, null, null, null, null, it, null, null, null, null) }
                    ReminderToggleRow("Weekly Progress Reports", p.weeklyReportReminders) { onUpdateNotifications(null, null, null, null, null, null, it, null, null, null) }
                    ReminderToggleRow("Achievement Unlocks", p.achievementReminders) { onUpdateNotifications(null, null, null, null, null, null, null, it, null, null) }
                }
            }

            HunterHudCard(highlightGlow = isCloudLinked) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isCloudLinked) Icons.Default.CloudDone else Icons.Default.CloudOff,
                        contentDescription = null,
                        tint = if (isCloudLinked) ext.successColor else ext.accentGlow
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Cloud Account & Sync", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(6.dp))
                if (isCloudLinked) {
                    val lastSyncLabel = remember(p.lastCloudSyncMs) {
                        if (p.lastCloudSyncMs > 0L) {
                            SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(p.lastCloudSyncMs))
                        } else "Pending first sync"
                    }
                    Text(
                        text = "Signed in: ${p.cloudUserEmail.ifBlank { "Google Hunter Account" }}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Last Cloud Sync: $lastSyncLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onSyncNow,
                            enabled = !isSyncing,
                            modifier = Modifier.weight(1f).testTag("settings_sync_now_btn")
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(if (isSyncing) "Syncing..." else "Sync Now")
                        }
                        OutlinedButton(
                            onClick = onSignOutGoogle,
                            enabled = !isSyncing,
                            modifier = Modifier.weight(1f).testTag("settings_sign_out_btn")
                        ) { Text("Sign Out") }
                    }
                } else {
                    Text(
                        text = "Running offline-first on device Room database. Connect Google Sign-In to back up and sync across devices.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onGoogleSignIn,
                        enabled = !isSyncing,
                        modifier = Modifier.fillMaxWidth().testTag("settings_google_signin_btn")
                    ) {
                        Icon(Icons.Default.CloudDone, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (isSyncing) "Connecting..." else "Continue with Google")
                    }
                }
            }

            HunterHudCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = ext.accentGlow)
                    Spacer(Modifier.width(8.dp))
                    Text("Configurable RPG XP Rules", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = xpWorkoutText, onValueChange = { xpWorkoutText = it }, label = { Text("Workout XP") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = xpMealsText, onValueChange = { xpMealsText = it }, label = { Text("Daily Meals XP") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = xpProteinText, onValueChange = { xpProteinText = it }, label = { Text("Protein Goal XP") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = xpWaterText, onValueChange = { xpWaterText = it }, label = { Text("Hydration XP") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = xpWeeklyText, onValueChange = { xpWeeklyText = it }, label = { Text("Weekly Challenge XP") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                FilledTonalButton(
                    onClick = {
                        onSaveXpConfig(
                            XpRewardConfig(
                                workoutReward = xpWorkoutText.toIntOrNull() ?: 50,
                                dailyMealsReward = xpMealsText.toIntOrNull() ?: 20,
                                proteinTargetReward = xpProteinText.toIntOrNull() ?: 30,
                                hydrationReward = xpWaterText.toIntOrNull() ?: 10,
                                weeklyChallengeReward = xpWeeklyText.toIntOrNull() ?: 100
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth().testTag("settings_save_xp_btn")
                ) { Text("Save XP Rules") }
            }

            HunterHudCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Science, contentDescription = null, tint = ext.warningColor)
                    Spacer(Modifier.width(8.dp))
                    Text("Demonstration Mode", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Uses an isolated sandbox profile so demonstration records never mix with your real logs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                if (p.isDemoMode) {
                    OutlinedButton(onClick = onExitDemoMode, modifier = Modifier.fillMaxWidth()) { Text("Exit Demonstration Mode") }
                } else {
                    FilledTonalButton(onClick = onActivateDemoMode, modifier = Modifier.fillMaxWidth()) { Text("Enter Demonstration Mode") }
                }
            }
        }
    }
}

@Composable
private fun ReminderToggleRow(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Switch(checked = checked, onCheckedChange = onToggle)
    }
}

// 25. Privacy & Data Management Screen
@Composable
fun PrivacyDataScreen(
    state: HunterDashboardState,
    isCloudLinked: Boolean = false,
    exportedJson: String?,
    onToggleAiPrivacy: (Boolean) -> Unit,
    onExportJson: () -> Unit,
    onClearExport: () -> Unit,
    onDeleteAllData: (deleteCloudToo: Boolean) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val ext = HunterTheme.extended
    var confirmDelete by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { HunterTopBar(title = "Privacy & Data", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HunterHudCard {
                Text("AI Data Sharing Control", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Allow AI Assistant to Read Local Logs", style = MaterialTheme.typography.bodyMedium)
                        Text("Control whether HUNTER & AI Dietitian reference your logged meals and workouts.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = state.prefs.aiPrivacyShareLogs,
                        onCheckedChange = onToggleAiPrivacy,
                        modifier = Modifier.testTag("privacy_ai_share_switch")
                    )
                }
            }

            HunterHudCard {
                Text("Offline Storage & Cloud Status", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isCloudLinked) {
                        "Linked to Google Account (${state.prefs.cloudUserEmail.ifBlank { "active" }}). Local Room & DataStore logs sync securely with your private Cloud Firestore user collections."
                    } else {
                        "Your profile, food diary, workouts, measurements, and XP history are stored locally via Room & DataStore. Sign in with Google in Settings to sync across devices."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HunterHudCard {
                Text("Export Your Data", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onExportJson,
                    modifier = Modifier.fillMaxWidth().testTag("privacy_export_btn")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Generate JSON Export")
                }
                if (exportedJson != null) {
                    Spacer(Modifier.height(10.dp))
                    Text("Export Preview (${exportedJson.length} chars)", style = MaterialTheme.typography.labelSmall, color = ext.accentGlow)
                    Spacer(Modifier.height(4.dp))
                    Text(exportedJson.take(600), style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = {
                                try {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, exportedJson)
                                        type = "application/json"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Export HUNTER AI Data"))
                                } catch (_: Exception) {
                                    // No share handler installed on minimal test/emulator image
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Share JSON") }
                        TextButton(onClick = onClearExport) { Text("Close") }
                    }
                }
            }

            HunterHudCard {
                Text("Account & Data Deletion", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(6.dp))
                Text("Permanently erase all local meals, workouts, body measurements, progress photos metadata, and XP.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { confirmDelete = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth().testTag("privacy_delete_account_btn")
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Delete Account & Local Data")
                }
            }
        }
    }

    if (confirmDelete) {
        var alsoDeleteCloud by remember(confirmDelete, isCloudLinked) { mutableStateOf(isCloudLinked) }
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete All Data?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("This will permanently remove your local Hunter profile, food logs, workouts, and XP progress.")
                    if (isCloudLinked) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = alsoDeleteCloud, onCheckedChange = { alsoDeleteCloud = it })
                            Text("Also delete Cloud Firestore backup & sign out", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDelete = false
                        onDeleteAllData(alsoDeleteCloud)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_data_btn")
                ) { Text("Delete Everything") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }
}
