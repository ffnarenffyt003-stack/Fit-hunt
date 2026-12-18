package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.QuestEntity
import com.example.ui.components.HunterHudCard
import com.example.ui.components.HunterTopBar
import com.example.ui.theme.HunterTheme
import com.example.ui.viewmodel.HunterDashboardState

// 18. Daily Quests Screen
@Composable
fun DailyQuestsScreen(
    state: HunterDashboardState,
    onOpenWeeklyChallenges: () -> Unit,
    onOpenAchievements: () -> Unit
) {
    val ext = HunterTheme.extended
    val dailyQuests = state.quests.filter { !it.isWeekly }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("daily_quests_list"),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HunterHudCard(highlightGlow = true) {
                Box(modifier = Modifier.fillMaxWidth().height(100.dp).clip(MaterialTheme.shapes.small)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_banner_quest),
                        contentDescription = "System Quest Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text("Daily Quest Board", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Consistency builds real strength. Rest days never deduct XP, and eating food never reduces XP.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = onOpenWeeklyChallenges,
                        modifier = Modifier.weight(1f).testTag("open_weekly_challenges_btn")
                    ) {
                        Icon(Icons.Default.MilitaryTech, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Boss Raids")
                    }
                    OutlinedButton(
                        onClick = onOpenAchievements,
                        modifier = Modifier.weight(1f).testTag("open_achievements_btn")
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Badges")
                    }
                }
            }
        }

        items(dailyQuests, key = { it.id }) { quest ->
            QuestCard(quest = quest, accentColor = ext.accentGlow, successColor = ext.successColor)
        }
    }
}

// 19. Weekly Challenges Screen
@Composable
fun WeeklyChallengesScreen(
    state: HunterDashboardState,
    onBack: () -> Unit
) {
    val ext = HunterTheme.extended
    val weeklyQuests = state.quests.filter { it.isWeekly }

    Scaffold(
        topBar = { HunterTopBar(title = "Weekly Boss Challenges", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HunterHudCard(highlightGlow = true) {
                    Text("Weekly Boss Gates (+100 XP Each)", style = MaterialTheme.typography.titleMedium, color = ext.secondaryGlow)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Safe, achievable milestones based on steady workouts, logging consistency, and personal records.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(weeklyQuests, key = { it.id }) { quest ->
                QuestCard(quest = quest, accentColor = ext.secondaryGlow, successColor = ext.successColor)
            }
        }
    }
}

@Composable
private fun QuestCard(
    quest: QuestEntity,
    accentColor: androidx.compose.ui.graphics.Color,
    successColor: androidx.compose.ui.graphics.Color
) {
    HunterHudCard(highlightGlow = quest.isCompleted) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.extraSmall,
                color = accentColor.copy(alpha = 0.16f)
            ) {
                Text(
                    text = quest.difficulty.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Text(
                text = if (quest.isCompleted) "COMPLETED (+${quest.xpReward} XP)" else "+${quest.xpReward} XP • ${quest.expiresAtLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = if (quest.isCompleted) successColor else accentColor
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(quest.title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(2.dp))
        Text(quest.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        val fraction = (quest.currentValue.toFloat() / quest.targetValue.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = if (quest.isCompleted) successColor else accentColor
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${quest.currentValue} / ${quest.targetValue}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// 20. Achievements & Titles Screen
@Composable
fun AchievementsScreen(
    state: HunterDashboardState,
    onEquipTitle: (String) -> Unit,
    onBack: () -> Unit
) {
    val ext = HunterTheme.extended
    val unlockedCount = state.achievements.count { it.isUnlocked }

    Scaffold(
        topBar = { HunterTopBar(title = "Achievements & Titles", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HunterHudCard(highlightGlow = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = ext.warningColor, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Unlocked Badges: $unlockedCount / ${state.achievements.size}", style = MaterialTheme.typography.titleMedium)
                            Text("Equipped Title: ${state.profile?.activeTitle ?: "Awakened Initiate"}", style = MaterialTheme.typography.bodySmall, color = ext.accentGlow)
                        }
                    }
                }
            }

            items(state.achievements, key = { it.id }) { ach ->
                val isEquipped = state.profile?.activeTitle == ach.titleReward
                HunterHudCard(highlightGlow = ach.isUnlocked) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (ach.isUnlocked) Icons.Default.CheckCircle else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (ach.isUnlocked) ext.successColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(ach.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(ach.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Title: ${ach.titleReward} • +${ach.xpBonus} XP", style = MaterialTheme.typography.labelSmall, color = ext.accentGlow)
                            }
                        }
                        if (ach.isUnlocked) {
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { onEquipTitle(ach.titleReward) },
                                enabled = !isEquipped,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(if (isEquipped) "Equipped" else "Equip", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            item {
                Text("Recent XP History", style = MaterialTheme.typography.titleMedium)
            }
            items(state.xpHistory.take(15), key = { it.id }) { tx ->
                HunterHudCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.reason, style = MaterialTheme.typography.bodyMedium)
                            Text(tx.dateKey, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("+${tx.amount} XP", style = MaterialTheme.typography.labelMedium, color = ext.successColor)
                    }
                }
            }
        }
    }
}
