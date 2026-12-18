package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.domain.FitnessCalculators
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiPlaceholderNoticeBanner
import com.example.ui.components.HunterHudCard
import com.example.ui.components.HunterTopBar
import com.example.ui.components.SimpleBarChart
import com.example.ui.components.SimpleLineChart
import com.example.ui.theme.HunterTheme
import com.example.ui.viewmodel.HunterDashboardState
import java.util.Locale

// 16. Body Transformation Screen
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BodyTransformationScreen(
    state: HunterDashboardState,
    onAddMeasurement: (weightKg: Double, waist: Double?, chest: Double?, arm: Double?, thigh: Double?, notes: String) -> Unit,
    onAddProgressPhoto: (context: Context, uri: Uri, poseTag: String, weightKg: Double, notes: String) -> Unit,
    onOpenAnalytics: () -> Unit
) {
    val context = LocalContext.current
    val ext = HunterTheme.extended
    val profile = state.profile
    val currentWeight = state.measurements.firstOrNull()?.weightKg ?: profile?.currentWeightKg ?: 74.0
    val heightCm = profile?.heightCm ?: 174.0
    val bmi = FitnessCalculators.calculateBmi(currentWeight, heightCm)
    val bmiCat = FitnessCalculators.bmiCategory(bmi)

    var weightInput by remember(currentWeight) { mutableStateOf(String.format(Locale.US, "%.1f", currentWeight)) }
    var waistInput by remember { mutableStateOf("") }
    var chestInput by remember { mutableStateOf("") }
    var armInput by remember { mutableStateOf("") }
    var thighInput by remember { mutableStateOf("") }
    var notesInput by remember { mutableStateOf("") }
    var poseTag by remember { mutableStateOf("Front") }
    var measurementError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAddProgressPhoto(context, uri, poseTag, currentWeight, "Check-in photo")
        }
    }

    val oldestWeight = state.measurements.lastOrNull()?.weightKg ?: currentWeight
    val weightChange = currentWeight - oldestWeight

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("body_transformation_list"),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HunterHudCard(highlightGlow = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Body Transformation", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "Realistic Goal: ${profile?.targetWeightKg ?: 70.0} kg • Net Δ: ${String.format(Locale.US, "%+.1f kg", weightChange)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.accentGlow
                        )
                    }
                    FilledTonalButton(onClick = onOpenAnalytics, modifier = Modifier.testTag("progress_open_analytics_btn")) {
                        Icon(Icons.Default.Analytics, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Analytics")
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Weight", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${String.format(Locale.US, "%.1f", currentWeight)} kg", style = MaterialTheme.typography.titleMedium)
                    }
                    Column {
                        Text("Height", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${heightCm.toInt()} cm", style = MaterialTheme.typography.titleMedium)
                    }
                    Column {
                        Text("BMI", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${String.format(Locale.US, "%.1f", bmi)} ($bmiCat)", style = MaterialTheme.typography.titleMedium, color = ext.accentGlow)
                    }
                }
            }
        }

        item {
            HunterHudCard {
                Text("Weight Progression Curve", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                SimpleLineChart(
                    points = state.measurements.reversed().map { it.dateKey.takeLast(5) to it.weightKg.toFloat() },
                    lineColor = ext.accentGlow
                )
            }
        }

        item {
            HunterHudCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MonitorWeight, contentDescription = null, tint = ext.accentGlow)
                    Spacer(Modifier.width(8.dp))
                    Text("Log Weigh-In & Measurements (cm)", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text("Current Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("body_weight_input")
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = waistInput,
                        onValueChange = { waistInput = it },
                        label = { Text("Waist (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = chestInput,
                        onValueChange = { chestInput = it },
                        label = { Text("Chest (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = armInput,
                        onValueChange = { armInput = it },
                        label = { Text("Arm (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = thighInput,
                        onValueChange = { thighInput = it },
                        label = { Text("Thigh (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    label = { Text("Notes (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                if (measurementError != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(measurementError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        val w = weightInput.toDoubleOrNull()
                        if (w == null || w !in 30.0..250.0) {
                            measurementError = "Enter a valid weight between 30.0 and 250.0 kg."
                        } else {
                            measurementError = null
                            onAddMeasurement(
                                w,
                                waistInput.toDoubleOrNull(),
                                chestInput.toDoubleOrNull(),
                                armInput.toDoubleOrNull(),
                                thighInput.toDoubleOrNull(),
                                notesInput
                            )
                            notesInput = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_measurement_btn")
                ) {
                    Text("Save Measurement")
                }
            }
        }

        // Progress Photos & Before/After Comparison
        item {
            HunterHudCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Compare, contentDescription = null, tint = ext.secondaryGlow)
                    Spacer(Modifier.width(8.dp))
                    Text("Before & After Progress Photos", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Photos are stored locally for visual tracking only. HUNTER AI never estimates body-fat % from ordinary photos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Front", "Side", "Back").forEach { tag ->
                        FilterChip(selected = poseTag == tag, onClick = { poseTag = tag }, label = { Text(tag) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth().testTag("add_progress_photo_btn")
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Add Progress Photo (Photo Picker)")
                }

                if (state.progressPhotos.size >= 2) {
                    val before = state.progressPhotos.last()
                    val after = state.progressPhotos.first()
                    Spacer(Modifier.height(12.dp))
                    Text("Side-by-Side Comparison", style = MaterialTheme.typography.titleSmall, color = ext.accentGlow)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            AsyncImage(
                                model = before.uriString,
                                contentDescription = "Before photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(150.dp).clip(MaterialTheme.shapes.small)
                            )
                            Text("Before • ${before.dateKey} (${before.weightKg}kg)", style = MaterialTheme.typography.labelSmall)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            AsyncImage(
                                model = after.uriString,
                                contentDescription = "Latest photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(150.dp).clip(MaterialTheme.shapes.small)
                            )
                            Text("Latest • ${after.dateKey} (${after.weightKg}kg)", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                } else if (state.progressPhotos.size == 1) {
                    val only = state.progressPhotos.first()
                    Spacer(Modifier.height(10.dp))
                    AsyncImage(
                        model = only.uriString,
                        contentDescription = "Progress photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(160.dp).clip(MaterialTheme.shapes.small)
                    )
                    Text("${only.poseTag} • ${only.dateKey} (${only.weightKg}kg)", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        item {
            Text("Measurement History", style = MaterialTheme.typography.titleMedium)
        }
        items(state.measurements.take(12), key = { it.id }) { m ->
            HunterHudCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("${m.dateKey} • ${m.weightKg} kg", style = MaterialTheme.typography.titleSmall)
                        val dims = listOfNotNull(
                            m.waistCm?.let { "Waist ${it}cm" },
                            m.chestCm?.let { "Chest ${it}cm" },
                            m.armCm?.let { "Arm ${it}cm" },
                            m.thighCm?.let { "Thigh ${it}cm" }
                        ).joinToString(" • ")
                        if (dims.isNotBlank()) {
                            Text(dims, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Text("BMI ${String.format(Locale.US, "%.1f", m.bmi)}", style = MaterialTheme.typography.labelMedium, color = ext.accentGlow)
                }
            }
        }
    }
}

// 17. Analytics Screen (All 9 Charts + Daily/Weekly/Monthly Filter + AI Weekly Report)
@Composable
fun AnalyticsScreen(
    state: HunterDashboardState,
    isAiLoading: Boolean,
    weeklyAiReport: String?,
    aiError: String? = null,
    onDismissAiError: () -> Unit = {},
    onGenerateWeeklyReport: () -> Unit,
    onBack: () -> Unit
) {
    val ext = HunterTheme.extended
    var timeframe by remember { mutableStateOf("Weekly") }
    val sliceCount = when (timeframe) {
        "Daily" -> 3
        "Monthly" -> 14
        else -> 7
    }

    val foodByDay = state.allFoodEntries.groupBy { it.dateKey }.entries.sortedBy { it.key }.takeLast(sliceCount)
    val activityByDay = state.allActivities.groupBy { it.dateKey }.entries.sortedBy { it.key }.takeLast(sliceCount)
    val workoutsByDay = state.workoutSessions.groupBy { it.dateKey }.entries.sortedBy { it.key }.takeLast(sliceCount)
    val xpByDay = state.xpHistory.groupBy { it.dateKey }.entries.sortedBy { it.key }.takeLast(sliceCount)
    val weights = state.measurements.reversed().takeLast(sliceCount)
    val strengthPoints = state.workoutSessions.reversed().takeLast(sliceCount)
    val questStats = listOf(
        "Daily" to state.quests.count { !it.isWeekly && it.isCompleted }.toFloat(),
        "Weekly" to state.quests.count { it.isWeekly && it.isCompleted }.toFloat(),
        "Pending" to state.quests.count { !it.isCompleted }.toFloat()
    )

    Scaffold(
        topBar = { HunterTopBar(title = "Analytics & Reports", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Daily", "Weekly", "Monthly").forEach { tf ->
                        FilterChip(
                            selected = timeframe == tf,
                            onClick = { timeframe = tf },
                            label = { Text(tf) },
                            modifier = Modifier.testTag("analytics_filter_$tf")
                        )
                    }
                }
            }

            item { AiPlaceholderNoticeBanner() }
            if (aiError != null) {
                item { AiErrorBanner(message = aiError, onDismiss = onDismissAiError) }
            }

            item {
                HunterHudCard(highlightGlow = true) {
                    Text("Weekly AI Progress Report", style = MaterialTheme.typography.titleMedium, color = ext.accentGlow)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = onGenerateWeeklyReport,
                        enabled = !isAiLoading,
                        modifier = Modifier.fillMaxWidth().testTag("generate_weekly_report_btn")
                    ) {
                        if (isAiLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Analyzing Weekly Data...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Generate AI Weekly Progress Report")
                        }
                    }
                    if (weeklyAiReport != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(weeklyAiReport, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item {
                HunterHudCard {
                    Text("1. Daily Calorie Chart ($timeframe)", style = MaterialTheme.typography.titleSmall)
                    SimpleBarChart(foodByDay.map { it.key.takeLast(5) to it.value.sumOf { f -> f.calories }.toFloat() }, ext.accentGlow)
                }
            }
            item {
                HunterHudCard {
                    Text("2. Weekly Nutrition Chart (Total Macros g)", style = MaterialTheme.typography.titleSmall)
                    SimpleBarChart(foodByDay.map { it.key.takeLast(5) to it.value.sumOf { f -> f.proteinG + f.carbsG + f.fatG }.toFloat() }, ext.carbsColor)
                }
            }
            item {
                HunterHudCard {
                    Text("3. Protein Intake Chart (g)", style = MaterialTheme.typography.titleSmall)
                    SimpleBarChart(foodByDay.map { it.key.takeLast(5) to it.value.sumOf { f -> f.proteinG }.toFloat() }, ext.proteinColor)
                }
            }
            item {
                HunterHudCard {
                    Text("4. Workout Frequency Chart (Sessions)", style = MaterialTheme.typography.titleSmall)
                    SimpleBarChart(workoutsByDay.map { it.key.takeLast(5) to it.value.size.toFloat() }, ext.secondaryGlow)
                }
            }
            item {
                HunterHudCard {
                    Text("5. Calories Burned Chart (Est. Exercise kcal)", style = MaterialTheme.typography.titleSmall)
                    SimpleBarChart(activityByDay.map { it.key.takeLast(5) to it.value.sumOf { a -> a.estimatedCaloriesBurned }.toFloat() }, ext.warningColor)
                }
            }
            item {
                HunterHudCard {
                    Text("6. Weight Progression Chart (kg)", style = MaterialTheme.typography.titleSmall)
                    SimpleLineChart(weights.map { it.dateKey.takeLast(5) to it.weightKg.toFloat() }, ext.accentGlow)
                }
            }
            item {
                HunterHudCard {
                    Text("7. Strength Progression Chart (Session Volume kg)", style = MaterialTheme.typography.titleSmall)
                    SimpleLineChart(strengthPoints.map { it.dateKey.takeLast(5) to it.totalVolumeKg.toFloat() }, ext.successColor)
                }
            }
            item {
                HunterHudCard {
                    Text("8. Quest Completion Chart", style = MaterialTheme.typography.titleSmall)
                    SimpleBarChart(questStats, ext.successColor)
                }
            }
            item {
                HunterHudCard {
                    Text("9. XP Progression Chart", style = MaterialTheme.typography.titleSmall)
                    SimpleBarChart(xpByDay.map { it.key.takeLast(5) to it.value.sumOf { x -> x.amount }.toFloat() }, ext.xpBarEnd)
                }
            }
        }
    }
}
