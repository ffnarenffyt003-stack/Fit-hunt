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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.R
import com.example.ui.components.CalorieRingChart
import com.example.ui.components.DemoModeBanner
import com.example.ui.components.HunterAttributesCard
import com.example.ui.components.HunterHudCard
import com.example.ui.components.HunterRankBadge
import com.example.ui.components.MacroProgressBar
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.HunterTheme
import com.example.ui.viewmodel.HunterDashboardState

// 5. Hunter Dashboard Screen (v2.0 Upgrade)
@Composable
fun HunterDashboardScreen(
    state: HunterDashboardState,
    isCloudLinked: Boolean = false,
    isSyncing: Boolean = false,
    onSyncNow: () -> Unit = {},
    onAddWater: (Int) -> Unit,
    onOpenAddFood: () -> Unit,
    onOpenFoodScan: () -> Unit,
    onOpenStartWorkout: () -> Unit,
    onOpenActivityTracker: () -> Unit,
    onOpenAskAi: () -> Unit = {},
    onOpenAnalytics: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenQuests: () -> Unit,
    onExitDemo: () -> Unit
) {
    val ext = HunterTheme.extended
    val profile = state.profile
    val levelInfo = state.levelProgress
    val dailyQuests = state.quests.filter { !it.isWeekly }
    val workoutMinutesWeek = state.workoutSessions.take(7).sumOf { it.durationMinutes }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("dashboard_list"),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (state.prefs.isDemoMode) {
            item {
                DemoModeBanner(onExitDemo = onExitDemo)
            }
        }

        // Top Header + Hunter Hero Card
        item {
            HunterHudCard(highlightGlow = true) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(Brush.horizontalGradient(listOf(ext.gradientHeroStart, ext.gradientHeroEnd)))
                        .padding(14.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hunter_avatar),
                                contentDescription = "Hunter Profile Avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, ext.accentGlow, CircleShape)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile?.hunterName ?: "Shadow Hunter",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = profile?.activeTitle ?: "Awakened Initiate",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.accentGlow
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    HunterRankBadge(rank = levelInfo.rank)
                                    Text(
                                        text = "${levelInfo.totalXp} XP",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Column {
                                IconButton(
                                    onClick = onOpenThemes,
                                    modifier = Modifier.testTag("dashboard_themes_button")
                                ) {
                                    Icon(Icons.Default.Palette, contentDescription = "Themes", tint = ext.accentGlow)
                                }
                                IconButton(
                                    onClick = onOpenSettings,
                                    modifier = Modifier.testTag("dashboard_settings_button")
                                ) {
                                    Icon(Icons.Default.Settings, contentDescription = "Settings")
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.extraSmall,
                                color = (if (isCloudLinked) ext.successColor else MaterialTheme.colorScheme.surfaceVariant).copy(alpha = 0.2f),
                                border = BorderStroke(0.75.dp, if (isCloudLinked) ext.successColor.copy(alpha = 0.5f) else ext.cardBorder),
                                modifier = Modifier.clickable(enabled = isCloudLinked && !isSyncing) { onSyncNow() }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isCloudLinked) Icons.Default.CloudDone else Icons.Default.CloudOff,
                                        contentDescription = "Cloud Sync Status",
                                        tint = if (isCloudLinked) ext.successColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = when {
                                            isSyncing -> "Syncing..."
                                            isCloudLinked -> "Cloud Synced"
                                            else -> "Offline-First Mode"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isCloudLinked) ext.successColor else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "Streak: ${profile?.currentStreak ?: 0}d",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.warningColor
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        XpProgressBar(
                            level = levelInfo.level,
                            xpIntoLevel = levelInfo.xpIntoCurrentLevel,
                            xpRequired = levelInfo.xpRequiredForNextLevel,
                            progress = levelInfo.progressFraction
                        )
                    }
                }
            }
        }

        // Quick-access Food, Workout, Activity & AI Actions (5 required quick actions)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenAddFood,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1.05f).height(48.dp).testTag("quick_add_food_button")
                    ) {
                        Icon(Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Log Food", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                    FilledTonalButton(
                        onClick = onOpenFoodScan,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.weight(0.95f).height(48.dp).testTag("quick_scan_food_button")
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Scan Food", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                    FilledTonalButton(
                        onClick = onOpenStartWorkout,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.weight(0.9f).height(48.dp).testTag("quick_workout_button")
                    ) {
                        Icon(Icons.Default.FitnessCenter, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Train", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenActivityTracker,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("quick_activity_button")
                    ) {
                        Icon(Icons.Default.DirectionsRun, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Activity", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onOpenAskAi,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("quick_ask_ai_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp), tint = ext.accentGlow)
                        Spacer(Modifier.width(6.dp))
                        Text("Ask AI", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Calorie Balance & Macro HUD
        item {
            val targetCal = profile?.calorieTarget ?: 2200
            val expenditure = state.expenditureBreakdown.totalEstimatedExpenditure
            val netBalance = state.netCalorieBalance

            HunterHudCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Energy & Macro Ledger", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Net: ${if (netBalance >= 0) "+$netBalance" else "$netBalance"} kcal",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.accentGlow
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CalorieRingChart(consumed = state.todayCaloriesIn, target = targetCal)
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MacroProgressBar(
                            label = "Protein",
                            current = state.todayProteinG,
                            target = (profile?.proteinTargetG ?: 130).toDouble(),
                            unit = "g",
                            barColor = ext.proteinColor
                        )
                        MacroProgressBar(
                            label = "Carbs",
                            current = state.todayCarbsG,
                            target = (profile?.carbTargetG ?: 250).toDouble(),
                            unit = "g",
                            barColor = ext.carbsColor
                        )
                        MacroProgressBar(
                            label = "Fat",
                            current = state.todayFatG,
                            target = (profile?.fatTargetG ?: 65).toDouble(),
                            unit = "g",
                            barColor = ext.fatColor
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatMiniPill("Target", "$targetCal")
                    StatMiniPill("Intake", "${state.todayCaloriesIn}")
                    StatMiniPill("Est. Burn", "$expenditure")
                    StatMiniPill("Remaining", "${(targetCal - state.todayCaloriesIn).coerceAtLeast(0)}")
                }
            }
        }

        // 5 Core RPG Attributes Preview
        item {
            HunterAttributesCard(attributes = state.hunterAttributes, compact = true)
        }

        // Hydration + Streak + Workout Duration + Steps
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HunterHudCard(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalDrink, contentDescription = "Water", tint = ext.waterColor, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Hydration", style = MaterialTheme.typography.titleSmall)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${state.todayWaterMl} / ${profile?.waterTargetMl ?: 2600} ml",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.waterColor
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { onAddWater(250) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("add_water_250_button")
                        ) {
                            Text("+250ml", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = { onAddWater(500) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("add_water_500_button")
                        ) {
                            Text("+500ml", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                        }
                    }
                }

                HunterHudCard(modifier = Modifier.weight(1f), onClick = onOpenActivityTracker) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = "Streak", tint = ext.warningColor, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Activity & Streak", style = MaterialTheme.typography.titleSmall)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${profile?.currentStreak ?: 0} Day Streak",
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.warningColor,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Workout: ${state.todayWorkoutMinutes} min",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (state.todaySteps > 0) "Steps: ${state.todaySteps}" else "Steps: Tap to log",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Weekly Activity Summary
        item {
            HunterHudCard(onClick = onOpenAnalytics) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timeline, contentDescription = null, tint = ext.secondaryGlow)
                        Spacer(Modifier.width(8.dp))
                        Text("Weekly Performance", style = MaterialTheme.typography.titleMedium)
                    }
                    TextButton(onClick = onOpenAnalytics) {
                        Text("Analytics")
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatMiniPill("Workouts", "${state.workoutSessions.size}")
                    StatMiniPill("Train Time", "${workoutMinutesWeek}m")
                    StatMiniPill("Exercise Burn", "${state.todayExerciseBurn} kcal")
                }
            }
        }

        // Today's Quests Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Today's Quests", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onOpenQuests) {
                    Text("View All")
                }
            }
        }

        if (dailyQuests.isEmpty()) {
            item {
                HunterHudCard {
                    Text("Daily quests initializing...", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            items(dailyQuests.take(3), key = { it.id }) { quest ->
                HunterHudCard(onClick = onOpenQuests) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(quest.title, style = MaterialTheme.typography.titleSmall)
                            Text(quest.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (quest.isCompleted) "CLEARED" else "+${quest.xpReward} XP",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (quest.isCompleted) ext.successColor else ext.accentGlow
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (quest.currentValue.toFloat() / quest.targetValue.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                        color = if (quest.isCompleted) ext.successColor else ext.accentGlow
                    )
                }
            }
        }

        // Activity Tracker quick link
        item {
            OutlinedButton(
                onClick = onOpenActivityTracker,
                modifier = Modifier.fillMaxWidth().testTag("dashboard_activity_tracker_button")
            ) {
                Icon(Icons.Default.DirectionsRun, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Open Calories Burned & Activity Tracker")
            }
        }
    }
}

@Composable
private fun StatMiniPill(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}
