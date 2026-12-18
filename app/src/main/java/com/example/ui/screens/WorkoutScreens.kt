package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.ai.AiGeneratedWorkout
import com.example.data.local.ExerciseSetLogEntity
import com.example.data.local.RoutineExerciseEntity
import com.example.domain.FitnessCalculators
import com.example.domain.SeedData
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiPlaceholderNoticeBanner
import com.example.ui.components.HunterHudCard
import com.example.ui.components.HunterTopBar
import com.example.ui.theme.HunterTheme
import com.example.ui.viewmodel.HunterDashboardState
import kotlinx.coroutines.delay
import java.util.Locale

// 11. Workout Dashboard Screen
@Composable
fun WorkoutDashboardScreen(
    state: HunterDashboardState,
    onOpenLibrary: () -> Unit,
    onOpenCreateWorkout: () -> Unit,
    onStartRoutine: (Long) -> Unit,
    onDeleteRoutine: (Long) -> Unit,
    onOpenActivityTracker: () -> Unit
) {
    val ext = HunterTheme.extended

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("workout_dashboard_list"),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HunterHudCard(highlightGlow = true) {
                Text("AI Gym Trainer", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Plan routines, track progressive overload PRs, and clear daily training gates.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onOpenCreateWorkout,
                        modifier = Modifier.weight(1f).testTag("workout_create_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Create / AI Plan")
                    }
                    FilledTonalButton(
                        onClick = onOpenLibrary,
                        modifier = Modifier.weight(1f).testTag("workout_library_btn")
                    ) {
                        Icon(Icons.Default.FitnessCenter, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Exercises")
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenActivityTracker,
                    modifier = Modifier.fillMaxWidth().testTag("workout_activity_tracker_btn")
                ) {
                    Icon(Icons.Default.DirectionsRun, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Calories Burned & Cardio Activity Tracker")
                }
            }
        }

        item {
            Text("Your Workout Routines", style = MaterialTheme.typography.titleLarge)
        }

        if (state.routines.isEmpty()) {
            item {
                HunterHudCard {
                    Text("No routines yet. Tap 'Create / AI Plan' to build or generate your custom routine.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            items(state.routines, key = { it.id }) { routine ->
                val exCount = state.routineExercises.count { it.routineId == routine.id }
                HunterHudCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(routine.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${routine.focusArea} • $exCount exercises • ~${routine.estimatedMinutes} min",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteRoutine(routine.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete routine", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { onStartRoutine(routine.id) },
                        modifier = Modifier.fillMaxWidth().testTag("start_routine_${routine.id}")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Start Active Workout")
                    }
                }
            }
        }

        item {
            Text("Recent Completed Sessions", style = MaterialTheme.typography.titleLarge)
        }

        if (state.workoutSessions.isEmpty()) {
            item {
                HunterHudCard {
                    Text("Complete a workout to earn +50 XP and record your volume & Personal Records.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            items(state.workoutSessions.take(8), key = { it.id }) { session ->
                HunterHudCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(session.routineName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${session.dateKey} • ${session.durationMinutes} min • ${session.totalSetsCompleted} sets • ${session.totalVolumeKg.toInt()} kg vol",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("~${session.estimatedCaloriesBurned} kcal", style = MaterialTheme.typography.labelMedium, color = ext.accentGlow)
                            if (session.prsBrokenCount > 0) {
                                Text("${session.prsBrokenCount} PR!", style = MaterialTheme.typography.labelSmall, color = ext.warningColor)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 12. Exercise Library Screen
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseLibraryScreen(
    state: HunterDashboardState,
    onAddCustomExercise: (name: String, category: String, muscle: String, equipment: String, sets: Int, reps: Int, restSec: Int) -> Unit,
    onBack: () -> Unit
) {
    val ext = HunterTheme.extended
    var selectedCategory by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val categories = remember { listOf("All") + SeedData.exerciseCategories }
    val filtered = remember(state.exerciseLibrary, selectedCategory, search) {
        state.exerciseLibrary.filter { ex ->
            (selectedCategory == "All" || ex.category == selectedCategory) &&
                (search.isBlank() || ex.name.contains(search, ignoreCase = true) || ex.targetMuscle.contains(search, ignoreCase = true))
        }
    }

    Scaffold(
        topBar = {
            HunterTopBar(
                title = "Exercise Library",
                onBack = onBack,
                actions = {
                    TextButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.testTag("add_custom_exercise_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Custom")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                label = { Text("Search exercises or muscles") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).testTag("exercise_search_input")
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { ex ->
                    HunterHudCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ex.name, style = MaterialTheme.typography.titleMedium)
                                Text("${ex.category} • ${ex.targetMuscle} • ${ex.equipment}", style = MaterialTheme.typography.bodySmall, color = ext.accentGlow)
                                Spacer(Modifier.height(4.dp))
                                Text("Default: ${ex.defaultSets} sets × ${ex.defaultReps} reps • Rest ${ex.defaultRestSeconds}s", style = MaterialTheme.typography.bodySmall)
                                if (ex.alternatives.isNotBlank()) {
                                    Text("Alternatives: ${ex.alternatives}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (ex.personalRecordWeightKg > 0.0) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.EmojiEvents, contentDescription = "PR", tint = ext.warningColor, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${ex.personalRecordWeightKg}kg", style = MaterialTheme.typography.labelMedium, color = ext.warningColor)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var customName by remember { mutableStateOf("") }
        var customCategory by remember { mutableStateOf("Chest") }
        var customMuscle by remember { mutableStateOf("") }
        var customEquipment by remember { mutableStateOf("Dumbbells") }
        var customSets by remember { mutableStateOf("3") }
        var customReps by remember { mutableStateOf("10") }
        var customError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Custom Exercise") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it; customError = null },
                        label = { Text("Exercise Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SeedData.exerciseCategories.forEach { cat ->
                            FilterChip(
                                selected = customCategory == cat,
                                onClick = { customCategory = cat },
                                label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = customMuscle,
                        onValueChange = { customMuscle = it },
                        label = { Text("Target Muscle") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customEquipment,
                        onValueChange = { customEquipment = it },
                        label = { Text("Equipment") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = customSets,
                            onValueChange = { customSets = it },
                            label = { Text("Sets") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = customReps,
                            onValueChange = { customReps = it },
                            label = { Text("Reps") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (customError != null) {
                        Text(customError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (customName.trim().length < 2) {
                        customError = "Enter an exercise name."
                    } else {
                        onAddCustomExercise(
                            customName,
                            customCategory,
                            customMuscle,
                            customEquipment,
                            customSets.toIntOrNull() ?: 3,
                            customReps.toIntOrNull() ?: 10,
                            75
                        )
                        showAddDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// 13. Create Workout & AI Gym Program Generator Screen
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateWorkoutScreen(
    state: HunterDashboardState,
    isAiLoading: Boolean,
    generatedWorkout: AiGeneratedWorkout?,
    aiError: String? = null,
    onDismissAiError: () -> Unit = {},
    onGenerateAiProgram: (goal: String, exp: String, eq: Boolean, days: Int, mins: Int) -> Unit,
    onSaveAiProgram: () -> Unit,
    onSaveCustomRoutine: (name: String, focus: String, mins: Int, diff: String, exercises: List<RoutineExerciseEntity>) -> Unit,
    onBack: () -> Unit
) {
    val ext = HunterTheme.extended
    var routineName by remember { mutableStateOf("") }
    var focusArea by remember { mutableStateOf("Full Body") }
    var durationText by remember { mutableStateOf("45") }
    var difficulty by remember { mutableStateOf("Intermediate") }
    var equipmentAvailable by remember { mutableStateOf(state.profile?.gymAvailable ?: true) }
    val selectedExercises = remember { mutableStateListOf<String>() }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = { HunterTopBar(title = "Create / Generate Workout", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AiPlaceholderNoticeBanner()
            if (aiError != null) {
                AiErrorBanner(message = aiError, onDismiss = onDismissAiError)
            }

            HunterHudCard(highlightGlow = true) {
                Text("AI Personalized Gym Program", style = MaterialTheme.typography.titleMedium, color = ext.accentGlow)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Uses your goal, experience, days/week (${state.profile?.trainingDaysPerWeek ?: 4}), and equipment preference.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Gym Equipment Available", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = equipmentAvailable, onCheckedChange = { equipmentAvailable = it })
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        onGenerateAiProgram(
                            focusArea,
                            difficulty,
                            equipmentAvailable,
                            state.profile?.trainingDaysPerWeek ?: 4,
                            durationText.toIntOrNull() ?: 45
                        )
                    },
                    enabled = !isAiLoading,
                    modifier = Modifier.fillMaxWidth().testTag("generate_ai_workout_btn")
                ) {
                    if (isAiLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Generating...")
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Generate Personalized Program")
                    }
                }

                if (generatedWorkout != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(generatedWorkout.routineName, style = MaterialTheme.typography.titleSmall, color = ext.accentGlow)
                    Text(generatedWorkout.progressiveOverloadTip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    generatedWorkout.exercises.forEach { ex ->
                        Text("• ${ex.name} (${ex.sets}×${ex.reps}, rest ${ex.restSeconds}s) — Alt: ${ex.alternative}", style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(10.dp))
                    FilledTonalButton(
                        onClick = {
                            onSaveAiProgram()
                            onBack()
                        },
                        modifier = Modifier.fillMaxWidth().testTag("save_ai_workout_btn")
                    ) {
                        Text("Save AI Program to Routines")
                    }
                }
            }

            HunterHudCard {
                Text("Or Build Custom Routine", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = routineName,
                    onValueChange = { routineName = it; errorMsg = null },
                    label = { Text("Routine Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("custom_routine_name_input")
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = focusArea,
                        onValueChange = { focusArea = it },
                        label = { Text("Focus Area") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it },
                        label = { Text("Minutes") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.5f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Beginner", "Intermediate", "Advanced").forEach { d ->
                        FilterChip(selected = difficulty == d, onClick = { difficulty = d }, label = { Text(d) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                var exerciseCategoryFilter by remember { mutableStateOf("All") }
                Text("Select Exercises (${selectedExercises.size} chosen)", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (listOf("All") + SeedData.exerciseCategories).forEach { cat ->
                        FilterChip(
                            selected = exerciseCategoryFilter == cat,
                            onClick = { exerciseCategoryFilter = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                val selectableExercises = remember(state.exerciseLibrary, exerciseCategoryFilter) {
                    if (exerciseCategoryFilter == "All") state.exerciseLibrary
                    else state.exerciseLibrary.filter { it.category == exerciseCategoryFilter }
                }
                selectableExercises.forEach { ex ->
                    val checked = selectedExercises.contains(ex.name)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                if (isChecked) selectedExercises.add(ex.name) else selectedExercises.remove(ex.name)
                            }
                        )
                        Column {
                            Text(ex.name, style = MaterialTheme.typography.bodyMedium)
                            Text("${ex.category} • ${ex.defaultSets}×${ex.defaultReps}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (routineName.isBlank()) {
                            errorMsg = "Enter a routine name."
                        } else if (selectedExercises.isEmpty()) {
                            errorMsg = "Select at least one exercise."
                        } else {
                            val specs = selectedExercises.mapIndexed { idx, name ->
                                val t = state.exerciseLibrary.firstOrNull { it.name == name }
                                RoutineExerciseEntity(
                                    routineId = 0,
                                    exerciseName = name,
                                    category = t?.category ?: "Full body",
                                    targetMuscle = t?.targetMuscle ?: "Full body",
                                    targetSets = t?.defaultSets ?: 3,
                                    targetReps = t?.defaultReps ?: 10,
                                    restSeconds = t?.defaultRestSeconds ?: 60,
                                    sortOrder = idx
                                )
                            }
                            onSaveCustomRoutine(routineName, focusArea, durationText.toIntOrNull() ?: 45, difficulty, specs)
                            onBack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_custom_routine_btn")
                ) {
                    Text("Save Custom Routine")
                }
            }
        }
    }
}

// 14. Active Workout Screen (Live Workout Timer + Rest Timer + Set/Rep/Weight Logging)
data class EditableSetRow(
    val exerciseName: String,
    val setNumber: Int,
    var reps: String,
    var weightKg: String,
    val restSeconds: Int,
    var completed: Boolean = false
)

@Composable
fun ActiveWorkoutScreen(
    routineId: Long,
    state: HunterDashboardState,
    onFinishWorkout: (routineName: String, durationMinutes: Int, logs: List<ExerciseSetLogEntity>, intensity: String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val ext = HunterTheme.extended
    val routine = state.routines.firstOrNull { it.id == routineId } ?: state.routines.firstOrNull()
    val routineExercises = remember(routine?.id, state.routineExercises) {
        if (routine != null) state.routineExercises.filter { it.routineId == routine.id }
        else emptyList()
    }

    val setRows = remember(routine?.id, routineExercises) {
        mutableStateListOf<EditableSetRow>().apply {
            if (routineExercises.isEmpty()) {
                add(EditableSetRow("Free Training", 1, "10", "20", 60))
            } else {
                routineExercises.forEach { ex ->
                    val defaultWeight = if (ex.targetWeightKg > 0) ex.targetWeightKg.toString() else "20"
                    repeat(ex.targetSets) { idx ->
                        add(
                            EditableSetRow(
                                exerciseName = ex.exerciseName,
                                setNumber = idx + 1,
                                reps = ex.targetReps.toString(),
                                weightKg = defaultWeight,
                                restSeconds = ex.restSeconds
                            )
                        )
                    }
                }
            }
        }
    }

    var elapsedSeconds by rememberSaveable { mutableIntStateOf(0) }
    var restSecondsLeft by rememberSaveable { mutableIntStateOf(0) }
    var intensity by rememberSaveable { mutableStateOf("Moderate") }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            elapsedSeconds++
            if (restSecondsLeft > 0) {
                restSecondsLeft--
                if (restSecondsLeft == 0) {
                    vibrateAlert(context)
                }
            }
        }
    }

    Scaffold(
        topBar = { HunterTopBar(title = routine?.name ?: "Active Workout", onBack = onBack) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            HunterHudCard(
                highlightGlow = true,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Workout Timer", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = String.format(Locale.US, "%02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60),
                            style = MaterialTheme.typography.headlineMedium,
                            color = ext.accentGlow
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Rest Timer", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = ext.warningColor, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${restSecondsLeft}s",
                                style = MaterialTheme.typography.headlineSmall,
                                color = if (restSecondsLeft > 0) ext.warningColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (restSecondsLeft > 0) {
                                TextButton(onClick = { restSecondsLeft = 0 }) { Text("Skip") }
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val grouped = setRows.groupBy { it.exerciseName }
                grouped.forEach { (exerciseName, rows) ->
                    val template = state.exerciseLibrary.firstOrNull { it.name == exerciseName }
                    item(key = "hdr_$exerciseName") {
                        HunterHudCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(exerciseName, style = MaterialTheme.typography.titleMedium)
                                    val overload = FitnessCalculators.suggestProgressiveOverload(
                                        exerciseName = exerciseName,
                                        template = template,
                                        recentSetLogs = state.recentSetLogs
                                    )
                                    val prPrefix = if ((template?.personalRecordWeightKg ?: 0.0) > 0.0) {
                                        "PR: ${template!!.personalRecordWeightKg}kg × ${template.personalRecordReps} • "
                                    } else ""
                                    Text("$prPrefix${overload.summary}", style = MaterialTheme.typography.bodySmall, color = ext.accentGlow)
                                }
                                TextButton(onClick = {
                                    val last = rows.lastOrNull()
                                    setRows.add(
                                        EditableSetRow(
                                            exerciseName = exerciseName,
                                            setNumber = rows.size + 1,
                                            reps = last?.reps ?: "10",
                                            weightKg = last?.weightKg ?: "20",
                                            restSeconds = last?.restSeconds ?: 60
                                        )
                                    )
                                }) {
                                    Text("+ Set")
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            rows.forEachIndexed { _, row ->
                                val globalIdx = setRows.indexOf(row)
                                var repsVal by remember(globalIdx) { mutableStateOf(row.reps) }
                                var weightVal by remember(globalIdx) { mutableStateOf(row.weightKg) }
                                var done by remember(globalIdx) { mutableStateOf(row.completed) }

                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("S${row.setNumber}", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(26.dp))
                                    OutlinedTextField(
                                        value = weightVal,
                                        onValueChange = { weightVal = it; row.weightKg = it },
                                        label = { Text("kg") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = repsVal,
                                        onValueChange = { repsVal = it; row.reps = it },
                                        label = { Text("reps") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilledTonalButton(
                                        onClick = {
                                            done = !done
                                            row.completed = done
                                            if (done) {
                                                restSecondsLeft = row.restSeconds
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp),
                                        modifier = Modifier.height(48.dp).testTag("complete_set_${exerciseName}_${row.setNumber}")
                                    ) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = "Complete set",
                                            tint = if (done) ext.successColor else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Light", "Moderate", "High").forEach { lvl ->
                        FilterChip(selected = intensity == lvl, onClick = { intensity = lvl }, label = { Text(lvl) })
                    }
                }
                Button(
                    onClick = {
                        val completedLogs = setRows.filter { it.completed }.ifEmpty { setRows.toList() }.map {
                            ExerciseSetLogEntity(
                                sessionId = 0,
                                dateKey = FitnessCalculators.todayDateKey(),
                                exerciseName = it.exerciseName,
                                setNumber = it.setNumber,
                                reps = it.reps.toIntOrNull() ?: 8,
                                weightKg = it.weightKg.toDoubleOrNull() ?: 0.0,
                                restSeconds = it.restSeconds
                            )
                        }
                        val mins = (elapsedSeconds / 60).coerceAtLeast(1)
                        onFinishWorkout(routine?.name ?: "Free Training", mins, completedLogs, intensity)
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("finish_workout_btn")
                ) {
                    Text("Complete Workout & Claim XP")
                }
            }
        }
    }
}

private fun vibrateAlert(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v?.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    } catch (_: Exception) {}
}

// 15. Calories Burned & Activity Tracker Screen
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActivityTrackerScreen(
    state: HunterDashboardState,
    onLogActivity: (type: String, mins: Int, intensity: String, steps: Int, notes: String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val ext = HunterTheme.extended
    val breakdown = state.expenditureBreakdown
    var activityType by remember { mutableStateOf("Walking") }
    var durationText by remember { mutableStateOf("30") }
    var intensity by remember { mutableStateOf("Moderate") }
    var stepsText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var sensorStepsDetected by remember { mutableIntStateOf(0) }
    var stepSensorAvailable by remember { mutableStateOf(false) }
    var stepPermStatus by remember { mutableStateOf<String?>(null) }

    val activityPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        stepPermStatus = if (granted) "Step sensor permission granted." else "Permission denied — manual step logging remains available."
    }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val stepSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        stepSensorAvailable = stepSensor != null
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val totalSinceBoot = event?.values?.firstOrNull()?.toInt() ?: 0
                if (totalSinceBoot > 0) sensorStepsDetected = totalSinceBoot
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        val hasPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED
        } else true

        if (stepSensor != null && hasPerm) {
            sensorManager.registerListener(listener, stepSensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
        onDispose { sensorManager?.unregisterListener(listener) }
    }

    val previewBurn = FitnessCalculators.estimateExerciseCalories(
        weightKg = state.profile?.currentWeightKg ?: 70.0,
        activityType = activityType,
        durationMinutes = durationText.toIntOrNull() ?: 30,
        intensity = intensity
    )

    Scaffold(
        topBar = { HunterTopBar(title = "Calories Burned & Activity", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HunterHudCard(highlightGlow = true) {
                    Text("Estimated Daily Expenditure", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${breakdown.totalEstimatedExpenditure} kcal (Estimated)",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ext.accentGlow
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("• Basal Metabolic Rate (BMR): ${breakdown.bmrCalories} kcal", style = MaterialTheme.typography.bodySmall)
                    Text("• Daily Activity (NEAT + Steps): ${breakdown.dailyActivityCalories} kcal", style = MaterialTheme.typography.bodySmall)
                    Text("• Logged Exercise Sessions: ${breakdown.exerciseCalories} kcal", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Note: Calorie burn values are MET-based physiological estimates, separated cleanly to avoid double-counting.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                HunterHudCard {
                    Text("Step Sensor Integration", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (stepSensorAvailable) "Hardware step counter ready (${if (sensorStepsDetected > 0) "$sensorStepsDetected since reboot" else "grant permission to read"})."
                        else "Step sensor unavailable on this device — manual step entry active.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && stepSensorAvailable) {
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(onClick = {
                            activityPermLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                        }) {
                            Text("Enable Step Counter Permission")
                        }
                    }
                    if (stepPermStatus != null) {
                        Text(stepPermStatus!!, style = MaterialTheme.typography.labelSmall, color = ext.accentGlow)
                    }
                }
            }

            item {
                HunterHudCard {
                    Text("Log Exercise / Activity Session", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Walking", "Running", "Cycling", "Weight training", "Cardio", "Custom").forEach { type ->
                            FilterChip(selected = activityType == type, onClick = { activityType = type }, label = { Text(type) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = durationText,
                            onValueChange = { durationText = it },
                            label = { Text("Duration (min)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("activity_duration_input")
                        )
                        OutlinedTextField(
                            value = stepsText,
                            onValueChange = { stepsText = it },
                            label = { Text("Steps (optional)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("activity_steps_input")
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Light", "Moderate", "High").forEach { lvl ->
                            FilterChip(selected = intensity == lvl, onClick = { intensity = lvl }, label = { Text(lvl) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Activity Notes (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Estimated Exercise Burn: ~$previewBurn kcal", style = MaterialTheme.typography.labelMedium, color = ext.accentGlow)
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onLogActivity(
                                activityType,
                                (durationText.toIntOrNull() ?: 30).coerceIn(1, 360),
                                intensity,
                                stepsText.toIntOrNull() ?: 0,
                                notes
                            )
                            notes = ""
                            stepsText = ""
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("log_activity_btn")
                    ) {
                        Text("Log Activity Session")
                    }
                }
            }

            item {
                Text("Today & Recent Activity Log", style = MaterialTheme.typography.titleMedium)
            }
            items(state.allActivities.take(15), key = { it.id }) { act ->
                HunterHudCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("${act.activityType} (${act.intensity})", style = MaterialTheme.typography.titleSmall)
                            Text("${act.dateKey} • ${act.durationMinutes} min" + if (act.steps > 0) " • ${act.steps} steps" else "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("~${act.estimatedCaloriesBurned} kcal", style = MaterialTheme.typography.labelMedium, color = ext.accentGlow)
                    }
                }
            }
        }
    }
}
