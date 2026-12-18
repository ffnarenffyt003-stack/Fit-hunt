package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ai.FoodPhotoAnalysisResult
import com.example.data.local.FoodEntryEntity
import com.example.data.local.MealPlanEntryEntity
import com.example.data.local.SavedFoodEntity
import com.example.domain.DietaryPreference
import com.example.domain.FitnessCalculators
import com.example.domain.SeedData
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiPlaceholderNoticeBanner
import com.example.ui.components.CalorieRingChart
import com.example.ui.components.HunterHudCard
import com.example.ui.components.HunterTopBar
import com.example.ui.components.MacroProgressBar
import com.example.ui.components.SimpleBarChart
import com.example.ui.theme.HunterTheme
import com.example.ui.viewmodel.HunterDashboardState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import kotlin.math.roundToInt

// 6. Food Diary Screen
@Composable
fun FoodDiaryScreen(
    state: HunterDashboardState,
    onAddManual: () -> Unit,
    onScanFood: () -> Unit,
    onNutritionDetails: () -> Unit,
    onAiDietitian: () -> Unit,
    onDeleteEntry: (Long) -> Unit
) {
    val ext = HunterTheme.extended
    val profile = state.profile
    val targetCal = profile?.calorieTarget ?: 2200

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("food_diary_list"),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HunterHudCard(highlightGlow = true) {
                Box(modifier = Modifier.fillMaxWidth().height(110.dp).clip(MaterialTheme.shapes.small)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_banner_nutrition),
                        contentDescription = "Nutrition Diary Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Food Diary", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "${state.todayCaloriesIn} / $targetCal kcal • P: ${state.todayProteinG.toInt()}g",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.accentGlow
                        )
                    }
                    OutlinedButton(onClick = onNutritionDetails, modifier = Modifier.testTag("open_nutrition_details_btn")) {
                        Icon(Icons.Default.Analytics, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Details")
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onAddManual, modifier = Modifier.weight(1f).testTag("diary_add_manual_btn")) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Food")
                    }
                    FilledTonalButton(onClick = onScanFood, modifier = Modifier.weight(1f).testTag("diary_scan_food_btn")) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("AI Photo")
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onAiDietitian, modifier = Modifier.fillMaxWidth().testTag("diary_ai_dietitian_btn")) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Open AI Dietitian & Indian Meal Planner")
                }
            }
        }

        if (state.todayFoodEntries.isEmpty()) {
            item {
                HunterHudCard {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Icon(Icons.Default.RestaurantMenu, contentDescription = null, tint = ext.accentGlow, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("No meals logged today yet", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Tap Add Food for Idli, Dosa, Paneer, Chicken & more, or use AI Photo Recognition.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            SeedData.mealCategories.forEach { category ->
                val catItems = state.todayFoodEntries.filter { it.mealCategory == category }
                if (catItems.isNotEmpty()) {
                    item(key = "header_$category") {
                        Text(
                            text = "$category (${catItems.sumOf { it.calories }} kcal)",
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.accentGlow,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(catItems, key = { it.id }) { entry ->
                        FoodEntryRow(entry = entry, onDelete = { onDeleteEntry(entry.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun FoodEntryRow(
    entry: FoodEntryEntity,
    onDelete: () -> Unit
) {
    val ext = HunterTheme.extended
    HunterHudCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(entry.foodName, style = MaterialTheme.typography.titleSmall)
                    if (entry.isAiEstimate) {
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = ext.warningColor.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "AI ESTIMATE",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.warningColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${entry.quantity} × ${entry.servingSize}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${entry.calories} kcal • P ${entry.proteinG.toInt()}g • C ${entry.carbsG.toInt()}g • F ${entry.fatG.toInt()}g",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (entry.notes.isNotBlank()) {
                    Text(entry.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_food_${entry.id}")) {
                Icon(Icons.Default.Delete, contentDescription = "Delete food entry", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

// 7. Food Photo Recognition Screen
data class EditableRecognizedItem(
    var name: String,
    var serving: String,
    var calories: String,
    var protein: String,
    var carbs: String,
    var fat: String,
    val confidence: String,
    val uncertaintyNote: String,
    var selected: Boolean = true
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FoodPhotoRecognitionScreen(
    isLoading: Boolean,
    analysisResult: FoodPhotoAnalysisResult?,
    hasPhotoConsent: Boolean = false,
    analysisError: String? = null,
    onGrantPhotoConsent: () -> Unit = {},
    onDismissError: () -> Unit = {},
    onCheckDuplicate: suspend (name: String, mealCat: String, calories: Int) -> Boolean = { _, _, _ -> false },
    onAnalyzeImage: (Context, Uri, String, String) -> Unit,
    onConfirmSaveItem: (name: String, serving: String, mealCat: String, cal: Int, p: Double, c: Double, f: Double, confidence: String, uri: String) -> Unit,
    onClearResult: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val ext = HunterTheme.extended
    val scope = rememberCoroutineScope()
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    var mealCategory by remember { mutableStateOf("Lunch") }
    var plateHint by remember { mutableStateOf("") }
    var permissionMessage by remember { mutableStateOf<String?>(null) }
    var showConsentDialog by remember { mutableStateOf(false) }
    var pendingDuplicateItems by remember { mutableStateOf<List<EditableRecognizedItem>?>(null) }

    val editableItems = remember(analysisResult) {
        mutableStateListOf<EditableRecognizedItem>().apply {
            analysisResult?.items?.forEach {
                add(
                    EditableRecognizedItem(
                        name = it.name,
                        serving = it.estimatedServing,
                        calories = it.calories.toString(),
                        protein = it.proteinG.toString(),
                        carbs = it.carbsG.toString(),
                        fat = it.fatG.toString(),
                        confidence = it.confidenceLabel,
                        uncertaintyNote = it.portionUncertaintyNote
                    )
                )
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            onClearResult()
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempCameraUri != null) {
            selectedUri = tempCameraUri
            onClearResult()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val photoDir = File(context.cacheDir, "photos").apply { mkdirs() }
            val photoFile = File(photoDir, "food_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
            tempCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            permissionMessage = "Camera permission denied. You can still pick a photo from your gallery."
        }
    }

    Scaffold(
        topBar = { HunterTopBar(title = "AI Food Photo Scan", onBack = onBack) }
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
            if (analysisError != null) {
                AiErrorBanner(message = analysisError, onDismiss = onDismissError)
            }

            HunterHudCard {
                Text("1. Capture or Select Meal Photo", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            permissionMessage = null
                            val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                val photoDir = File(context.cacheDir, "photos").apply { mkdirs() }
                                val photoFile = File(photoDir, "food_${System.currentTimeMillis()}.jpg")
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
                                tempCameraUri = uri
                                takePictureLauncher.launch(uri)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("food_scan_camera_btn")
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Camera")
                    }
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("food_scan_gallery_btn")
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Photo Picker")
                    }
                }
                if (permissionMessage != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(permissionMessage!!, style = MaterialTheme.typography.bodySmall, color = ext.warningColor)
                }

                if (selectedUri != null) {
                    Spacer(Modifier.height(12.dp))
                    AsyncImage(
                        model = selectedUri,
                        contentDescription = "Selected meal photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(MaterialTheme.shapes.small)
                    )
                }
            }

            HunterHudCard {
                Text("2. Meal Context", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SeedData.mealCategories.forEach { cat ->
                        FilterChip(
                            selected = mealCategory == cat,
                            onClick = { mealCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = plateHint,
                    onValueChange = { plateHint = it },
                    label = { Text("Optional Food Hint (e.g. dosa, idli, paneer, chicken)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("food_scan_hint_input")
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        val uri = selectedUri ?: return@Button
                        if (hasPhotoConsent) {
                            onAnalyzeImage(context, uri, mealCategory, plateHint)
                        } else {
                            showConsentDialog = true
                        }
                    },
                    enabled = selectedUri != null && !isLoading,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("food_scan_analyze_btn")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Compressing & Analyzing...")
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Analyze Food Photo")
                    }
                }
            }

            if (analysisResult != null) {
                HunterHudCard(highlightGlow = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = ext.warningColor)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Review Uncertain Estimates", style = MaterialTheme.typography.titleSmall, color = ext.warningColor)
                            Text(analysisResult.overallConfidence, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(analysisResult.disclaimer, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                editableItems.forEachIndexed { idx, item ->
                    var name by remember(idx, analysisResult) { mutableStateOf(item.name) }
                    var serving by remember(idx, analysisResult) { mutableStateOf(item.serving) }
                    var cals by remember(idx, analysisResult) { mutableStateOf(item.calories) }
                    var prot by remember(idx, analysisResult) { mutableStateOf(item.protein) }
                    var carbs by remember(idx, analysisResult) { mutableStateOf(item.carbs) }
                    var fat by remember(idx, analysisResult) { mutableStateOf(item.fat) }
                    var checked by remember(idx, analysisResult) { mutableStateOf(item.selected) }

                    HunterHudCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { checked = it; item.selected = it }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Detected Item #${idx + 1} • ${item.confidence}", style = MaterialTheme.typography.labelSmall, color = ext.warningColor)
                                Text(item.uncertaintyNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; item.name = it },
                            label = { Text("Food Name (Editable)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = serving,
                            onValueChange = { serving = it; item.serving = it },
                            label = { Text("Estimated Portion (Editable)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = cals,
                                onValueChange = { cals = it; item.calories = it },
                                label = { Text("Calories (kcal)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = prot,
                                onValueChange = { prot = it; item.protein = it },
                                label = { Text("Protein (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = carbs,
                                onValueChange = { carbs = it; item.carbs = it },
                                label = { Text("Carbs (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = fat,
                                onValueChange = { fat = it; item.fat = it },
                                label = { Text("Fat (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                val hasSelected = editableItems.any { it.selected && it.name.isNotBlank() }
                Button(
                    onClick = {
                        val chosen = editableItems.filter { it.selected && it.name.isNotBlank() }
                        scope.launch {
                            val hasDup = chosen.any { item ->
                                val calsInt = (item.calories.toIntOrNull() ?: 0).coerceAtLeast(0)
                                onCheckDuplicate(item.name, mealCategory, calsInt)
                            }
                            withContext(Dispatchers.Main.immediate) {
                                if (hasDup) {
                                    pendingDuplicateItems = chosen
                                } else {
                                    chosen.forEach { item ->
                                        onConfirmSaveItem(
                                            item.name,
                                            item.serving,
                                            mealCategory,
                                            (item.calories.toIntOrNull() ?: 0).coerceAtLeast(0),
                                            (item.protein.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                                            (item.carbs.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                                            (item.fat.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                                            item.confidence,
                                            selectedUri?.toString().orEmpty()
                                        )
                                    }
                                    onClearResult()
                                    onBack()
                                }
                            }
                        }
                    },
                    enabled = hasSelected,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("confirm_save_recognized_btn")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Save Confirmed Items to Food Diary")
                }
            }
        }
    }

    if (showConsentDialog) {
        AlertDialog(
            onDismissRequest = { showConsentDialog = false },
            title = { Text("Analyze Meal Photo with Gemini AI?") },
            text = {
                Text("Your compressed meal image is sent securely to Firebase AI Logic (Gemini) only to identify foods and estimate macros. Remember: AI meal scans are estimates — verify portions before saving.")
            },
            confirmButton = {
                Button(onClick = {
                    showConsentDialog = false
                    onGrantPhotoConsent()
                    selectedUri?.let { onAnalyzeImage(context, it, mealCategory, plateHint) }
                }) { Text("Allow & Analyze") }
            },
            dismissButton = {
                TextButton(onClick = { showConsentDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (pendingDuplicateItems != null) {
        AlertDialog(
            onDismissRequest = { pendingDuplicateItems = null },
            title = { Text("Possible Duplicate Meal") },
            text = { Text("One or more recognized items match an entry already logged for $mealCategory today. Do you still want to log them?") },
            confirmButton = {
                Button(onClick = {
                    val itemsToSave = pendingDuplicateItems.orEmpty()
                    pendingDuplicateItems = null
                    itemsToSave.forEach { item ->
                        onConfirmSaveItem(
                            item.name,
                            item.serving,
                            mealCategory,
                            (item.calories.toIntOrNull() ?: 0).coerceAtLeast(0),
                            (item.protein.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                            (item.carbs.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                            (item.fat.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                            item.confidence,
                            selectedUri?.toString().orEmpty()
                        )
                    }
                    onClearResult()
                    onBack()
                }) { Text("Log Anyway") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDuplicateItems = null }) { Text("Review") }
            }
        )
    }
}

// 8. Add Food Manually & Custom Recipe Builder Screen
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddFoodManuallyScreen(
    state: HunterDashboardState,
    onCheckDuplicate: suspend (name: String, mealCat: String, calories: Int) -> Boolean = { _, _, _ -> false },
    onSaveCustomRecipe: (recipeName: String, servingSize: String, mealCategory: String, ingredients: List<Pair<SavedFoodEntity, Double>>, alsoLogToday: Boolean) -> Unit = { _, _, _, _, _ -> },
    onSaveFood: (
        name: String,
        qty: Double,
        serving: String,
        mealCat: String,
        cal: Int,
        p: Double,
        c: Double,
        f: Double,
        notes: String,
        saveAsCustom: Boolean
    ) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var recipeMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var catalogFilter by remember { mutableStateOf("All") }
    var foodName by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var servingSize by remember { mutableStateOf("1 serving") }
    var mealCategory by remember { mutableStateOf("Lunch") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var saveAsCustom by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showDuplicateConfirm by remember { mutableStateOf(false) }

    // Recipe Builder State
    var recipeName by remember { mutableStateOf("") }
    var recipeServing by remember { mutableStateOf("1 full meal bowl") }
    val recipeQuantities = remember { mutableStateMapOf<Long, Double>() }

    val filteredCatalog = remember(state.savedFoods, searchQuery, catalogFilter) {
        state.savedFoods.filter { food ->
            val matchesFilter = when (catalogFilter) {
                "Custom" -> food.isCustom || food.isSavedMeal
                "Breakfast" -> food.categoryHint == "Breakfast"
                "Mains" -> food.categoryHint == "Lunch" || food.categoryHint == "Dinner"
                "Snacks" -> food.categoryHint.contains("snack", ignoreCase = true)
                else -> true
            }
            val matchesQuery = searchQuery.isBlank() || food.name.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    Scaffold(
        topBar = { HunterTopBar(title = if (recipeMode) "Custom Recipe Builder" else "Add Food Manually", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !recipeMode,
                    onClick = { recipeMode = false },
                    label = { Text("Single Food") },
                    modifier = Modifier.testTag("mode_single_food_chip")
                )
                FilterChip(
                    selected = recipeMode,
                    onClick = { recipeMode = true },
                    label = { Text("Recipe Builder") },
                    modifier = Modifier.testTag("mode_recipe_builder_chip")
                )
            }

            if (recipeMode) {
                val chosenIngredients = state.savedFoods.mapNotNull { sf ->
                    val q = recipeQuantities[sf.id] ?: 0.0
                    if (q > 0.0) sf to q else null
                }
                val sumCal = chosenIngredients.sumOf { (sf, q) -> (sf.calories * q).roundToInt() }
                val sumP = chosenIngredients.sumOf { (sf, q) -> sf.proteinG * q }
                val sumC = chosenIngredients.sumOf { (sf, q) -> sf.carbsG * q }
                val sumF = chosenIngredients.sumOf { (sf, q) -> sf.fatG * q }

                HunterHudCard(highlightGlow = true) {
                    Text("1. Name Your Custom Recipe", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = recipeName,
                        onValueChange = { recipeName = it },
                        label = { Text("Recipe Name (e.g., High-Protein Dal Rice Bowl)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("recipe_name_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = recipeServing,
                        onValueChange = { recipeServing = it },
                        label = { Text("Recipe Serving Size") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SeedData.mealCategories.forEach { cat ->
                            FilterChip(selected = mealCategory == cat, onClick = { mealCategory = cat }, label = { Text(cat) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Recipe Total (${chosenIngredients.size} items): $sumCal kcal • P ${sumP.roundToInt()}g • C ${sumC.roundToInt()}g • F ${sumF.roundToInt()}g",
                        style = MaterialTheme.typography.labelMedium,
                        color = HunterTheme.extended.accentGlow
                    )
                }

                HunterHudCard {
                    Text("2. Pick Ingredients", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        label = { Text("Filter ingredients...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    filteredCatalog.take(20).forEach { food ->
                        val qty = recipeQuantities[food.id] ?: 0.0
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(food.name, style = MaterialTheme.typography.bodyMedium)
                                Text("${food.calories} kcal • ${food.proteinG}g P (${food.defaultServingSize})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val next = (qty - 0.5).coerceAtLeast(0.0)
                                        if (next == 0.0) recipeQuantities.remove(food.id) else recipeQuantities[food.id] = next
                                    },
                                    enabled = qty > 0.0,
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) { Text("-") }
                                Text(if (qty == 0.0) "0" else String.format(Locale.US, "%.1f", qty), style = MaterialTheme.typography.labelMedium)
                                OutlinedButton(
                                    onClick = { recipeQuantities[food.id] = qty + 0.5 },
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) { Text("+") }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onSaveCustomRecipe(
                                recipeName.ifBlank { "Custom Recipe (${chosenIngredients.size} items)" },
                                recipeServing,
                                mealCategory,
                                chosenIngredients,
                                true
                            )
                            onBack()
                        },
                        enabled = chosenIngredients.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_recipe_btn")
                    ) {
                        Text("Save Recipe & Log Meal")
                    }
                }
            } else {
                HunterHudCard {
                Text("Quick-Pick Indian & Fitness Foods", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    label = { Text("Search Idli, Dosa, Paneer, Chicken, Dal...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("food_search_input")
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("All", "Breakfast", "Mains", "Snacks", "Custom").forEach { tab ->
                        FilterChip(
                            selected = catalogFilter == tab,
                            onClick = { catalogFilter = tab },
                            label = { Text(tab) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    filteredCatalog.forEach { preset ->
                        FilterChip(
                            selected = foodName == preset.name,
                            onClick = {
                                foodName = preset.name
                                servingSize = preset.defaultServingSize
                                quantity = "1"
                                calories = preset.calories.toString()
                                protein = preset.proteinG.toString()
                                carbs = preset.carbsG.toString()
                                fat = preset.fatG.toString()
                                mealCategory = preset.categoryHint
                                errorMsg = null
                            },
                            label = { Text("${preset.name} (${preset.calories} kcal)") }
                        )
                    }
                }
            }

            HunterHudCard {
                Text("Nutrition Entry Details", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = foodName,
                    onValueChange = { foodName = it; errorMsg = null },
                    label = { Text("Food Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("manual_food_name_input")
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("Quantity") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(0.4f).testTag("manual_food_qty_input")
                    )
                    OutlinedTextField(
                        value = servingSize,
                        onValueChange = { servingSize = it },
                        label = { Text("Serving Size") },
                        singleLine = true,
                        modifier = Modifier.weight(0.6f).testTag("manual_food_serving_input")
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("Meal Category", style = MaterialTheme.typography.bodySmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SeedData.mealCategories.forEach { cat ->
                        FilterChip(selected = mealCategory == cat, onClick = { mealCategory = cat }, label = { Text(cat) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it; errorMsg = null },
                        label = { Text("Calories") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("manual_food_calories_input")
                    )
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it },
                        label = { Text("Protein (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("manual_food_protein_input")
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it },
                        label = { Text("Carbs (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("manual_food_carbs_input")
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it },
                        label = { Text("Fat (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("manual_food_fat_input")
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Optional Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = saveAsCustom, onCheckedChange = { saveAsCustom = it })
                    Text("Save to Custom Foods / Saved Meals", style = MaterialTheme.typography.bodySmall)
                }
                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(10.dp))
                val previewQty = quantity.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 1.0
                val previewCal = ((calories.toIntOrNull() ?: 0) * previewQty).toInt()
                val previewP = ((protein.toDoubleOrNull() ?: 0.0) * previewQty).toInt()
                val previewC = ((carbs.toDoubleOrNull() ?: 0.0) * previewQty).toInt()
                val previewF = ((fat.toDoubleOrNull() ?: 0.0) * previewQty).toInt()
                if (previewCal > 0) {
                    Text(
                        text = "Scaled Total: $previewCal kcal • P ${previewP}g • C ${previewC}g • F ${previewF}g",
                        style = MaterialTheme.typography.labelMedium,
                        color = HunterTheme.extended.accentGlow
                    )
                    Spacer(Modifier.height(8.dp))
                }
                Button(
                    onClick = {
                        val qtyNum = quantity.toDoubleOrNull()
                        val calNum = calories.toIntOrNull()
                        val pNum = protein.toDoubleOrNull() ?: 0.0
                        val cNum = carbs.toDoubleOrNull() ?: 0.0
                        val fNum = fat.toDoubleOrNull() ?: 0.0
                        when {
                            foodName.isBlank() -> errorMsg = "Please enter or select a food name."
                            qtyNum == null || qtyNum <= 0.0 -> errorMsg = "Quantity must be greater than 0."
                            calNum == null || calNum < 0 -> errorMsg = "Please enter valid calories (0 or more)."
                            pNum < 0.0 || cNum < 0.0 || fNum < 0.0 -> errorMsg = "Macros cannot be negative."
                            else -> {
                                val scaledCal = (calNum * qtyNum).toInt()
                                scope.launch {
                                    val isDup = onCheckDuplicate(foodName, mealCategory, scaledCal)
                                    withContext(Dispatchers.Main.immediate) {
                                        if (isDup) {
                                            showDuplicateConfirm = true
                                        } else {
                                            onSaveFood(
                                                foodName,
                                                qtyNum,
                                                servingSize,
                                                mealCategory,
                                                scaledCal,
                                                pNum * qtyNum,
                                                cNum * qtyNum,
                                                fNum * qtyNum,
                                                notes,
                                                saveAsCustom
                                            )
                                            onBack()
                                        }
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_manual_food_btn")
                ) {
                    Text("Log Food Entry")
                }
            }
            }
        }
    }

    if (showDuplicateConfirm) {
        AlertDialog(
            onDismissRequest = { showDuplicateConfirm = false },
            title = { Text("Duplicate Meal Detected") },
            text = { Text("$foodName is already logged under $mealCategory today with the same calories. Do you want to add another serving?") },
            confirmButton = {
                Button(onClick = {
                    showDuplicateConfirm = false
                    val qtyNum = quantity.toDoubleOrNull() ?: 1.0
                    val calNum = calories.toIntOrNull() ?: 0
                    val pNum = protein.toDoubleOrNull() ?: 0.0
                    val cNum = carbs.toDoubleOrNull() ?: 0.0
                    val fNum = fat.toDoubleOrNull() ?: 0.0
                    onSaveFood(
                        foodName,
                        qtyNum,
                        servingSize,
                        mealCategory,
                        (calNum * qtyNum).toInt(),
                        pNum * qtyNum,
                        cNum * qtyNum,
                        fNum * qtyNum,
                        notes,
                        saveAsCustom
                    )
                    onBack()
                }) { Text("Log Anyway") }
            },
            dismissButton = {
                TextButton(onClick = { showDuplicateConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

// 9. Nutrition Details, Gap Analysis, Meal Planner & Indian Guide Screen
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NutritionDetailsScreen(
    state: HunterDashboardState,
    onAddMealPlanItem: (day: String, cat: String, name: String, serving: String, cal: Int, p: Double, c: Double, f: Double) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onDeleteMealPlanItem: (Long) -> Unit = {},
    onQuickLogPlannedMeal: (MealPlanEntryEntity) -> Unit = {},
    onBack: () -> Unit
) {
    val ext = HunterTheme.extended
    val profile = state.profile
    val targetCal = profile?.calorieTarget ?: 2200
    val remaining = (targetCal - state.todayCaloriesIn).coerceAtLeast(0)
    val dietPref = DietaryPreference.entries.firstOrNull { it.name == profile?.dietaryPreference }
        ?: DietaryPreference.NON_VEGETARIAN

    val gapReport = remember(profile, state.todayFoodEntries, state.todayWaterMl) {
        FitnessCalculators.analyzeNutritionGaps(profile, state.todayFoodEntries, state.todayWaterMl)
    }
    val affordableProteins = remember(dietPref) { FitnessCalculators.affordableIndianProteins(dietPref) }
    val substitutions = remember { FitnessCalculators.indianFoodSubstitutions() }

    val weekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    var selectedPlanDay by remember { mutableStateOf("Mon") }
    var showAddPlanDialog by remember { mutableStateOf(false) }

    val byDay = state.allFoodEntries.groupBy { it.dateKey }.entries.sortedBy { it.key }.takeLast(7)
    val weeklyAvgCal = if (byDay.isNotEmpty()) byDay.map { it.value.sumOf { e -> e.calories } }.average().toInt() else 0
    val weeklyAvgProt = if (byDay.isNotEmpty()) byDay.map { it.value.sumOf { e -> e.proteinG } }.average().toInt() else 0

    Scaffold(
        topBar = { HunterTopBar(title = "Nutrition & Meal Planner", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HunterHudCard(highlightGlow = true) {
                    Text("Daily Target Breakdown", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CalorieRingChart(consumed = state.todayCaloriesIn, target = targetCal)
                        Spacer(Modifier.width(16.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Target: $targetCal kcal", style = MaterialTheme.typography.bodyMedium)
                            Text("Consumed: ${state.todayCaloriesIn} kcal", style = MaterialTheme.typography.bodyMedium)
                            Text("Remaining: $remaining kcal", style = MaterialTheme.typography.titleSmall, color = ext.accentGlow)
                            Text("Weekly Avg: $weeklyAvgCal kcal • ${weeklyAvgProt}g P", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    MacroProgressBar("Protein", state.todayProteinG, (profile?.proteinTargetG ?: 130).toDouble(), "g", ext.proteinColor)
                    Spacer(Modifier.height(8.dp))
                    MacroProgressBar("Carbohydrates", state.todayCarbsG, (profile?.carbTargetG ?: 250).toDouble(), "g", ext.carbsColor)
                    Spacer(Modifier.height(8.dp))
                    MacroProgressBar("Fat", state.todayFatG, (profile?.fatTargetG ?: 65).toDouble(), "g", ext.fatColor)
                }
            }

            item {
                HunterHudCard {
                    Text("Nutrition Gap Analysis", style = MaterialTheme.typography.titleMedium, color = ext.accentGlow)
                    Spacer(Modifier.height(4.dp))
                    Text(gapReport.headline, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    gapReport.actionableSuggestions.forEach { tip ->
                        Text("• $tip", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item {
                val dayMeals = state.mealPlanEntries.filter { it.dayOfWeek.equals(selectedPlanDay, ignoreCase = true) }
                HunterHudCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Daily & Weekly Meal Planner", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { showAddPlanDialog = true }) { Text("+ Plan Meal") }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        weekDays.forEach { day ->
                            FilterChip(
                                selected = selectedPlanDay == day,
                                onClick = { selectedPlanDay = day },
                                label = { Text(day, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (dayMeals.isEmpty()) {
                        Text(
                            text = "No meals planned for $selectedPlanDay yet. Tap '+ Plan Meal' or generate a Weekly Plan in AI Dietitian.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        dayMeals.forEach { meal ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${meal.mealCategory}: ${meal.foodName}", style = MaterialTheme.typography.bodyMedium)
                                    Text("${meal.servingSize} • ${meal.calories} kcal • ${meal.proteinG.toInt()}g P", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                TextButton(onClick = { onQuickLogPlannedMeal(meal) }) { Text("Log") }
                                IconButton(onClick = { onDeleteMealPlanItem(meal.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove planned meal", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            item {
                HunterHudCard {
                    Text("Affordable Indian Protein Sources (${dietPref.label})", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    affordableProteins.forEach { opt ->
                        Text(
                            text = "• ${opt.name} (${opt.serving}) — ${opt.proteinG}g protein, ~${opt.calories} kcal",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            item {
                HunterHudCard {
                    Text("Smart Indian Food Substitutions", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    substitutions.forEach { sub ->
                        Text("Swap: ${sub.highCalorieFood}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("→ ${sub.smartSwap} (${sub.macroBenefit})", style = MaterialTheme.typography.bodySmall, color = ext.successColor)
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }

            item {
                HunterHudCard {
                    Text("Nutrition Calorie Trend (Recent Days)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    SimpleBarChart(
                        values = byDay.map { (day, list) -> day.takeLast(5) to list.sumOf { it.calories }.toFloat() },
                        barColor = ext.accentGlow
                    )
                }
            }

            item {
                Text("Recent Meal History", style = MaterialTheme.typography.titleMedium)
            }
            items(state.allFoodEntries.take(25), key = { it.id }) { entry ->
                HunterHudCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.foodName, style = MaterialTheme.typography.titleSmall)
                            Text("${entry.dateKey} • ${entry.mealCategory}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("${entry.calories} kcal", style = MaterialTheme.typography.labelMedium, color = ext.accentGlow)
                    }
                }
            }
        }
    }

    if (showAddPlanDialog) {
        var planFoodName by remember { mutableStateOf("") }
        var planCat by remember { mutableStateOf("Lunch") }
        var planCal by remember { mutableStateOf("350") }
        var planProt by remember { mutableStateOf("25") }
        AlertDialog(
            onDismissRequest = { showAddPlanDialog = false },
            title = { Text("Add Meal to $selectedPlanDay") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = planFoodName, onValueChange = { planFoodName = it }, label = { Text("Meal / Food Name") }, singleLine = true)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Breakfast", "Lunch", "Evening snack", "Dinner").forEach { c ->
                            FilterChip(selected = planCat == c, onClick = { planCat = c }, label = { Text(c, style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = planCal, onValueChange = { planCal = it }, label = { Text("kcal") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = planProt, onValueChange = { planProt = it }, label = { Text("Prot g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (planFoodName.isNotBlank()) {
                            onAddMealPlanItem(selectedPlanDay, planCat, planFoodName, "1 serving", planCal.toIntOrNull() ?: 350, planProt.toDoubleOrNull() ?: 25.0, 35.0, 10.0)
                            showAddPlanDialog = false
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddPlanDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// 10. AI Dietitian Chat Screen
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiDietitianScreen(
    state: HunterDashboardState,
    isLoading: Boolean,
    streamingReply: String? = null,
    aiError: String? = null,
    onDismissAiError: () -> Unit = {},
    generatedPlan: Pair<String, List<String>>?,
    onSendMessage: (String) -> Unit,
    onGenerateWeeklyPlan: () -> Unit,
    onClearChat: () -> Unit,
    onBack: () -> Unit
) {
    val ext = HunterTheme.extended
    var input by remember { mutableStateOf("") }
    val pref = DietaryPreference.entries.firstOrNull { it.name == state.profile?.dietaryPreference } ?: DietaryPreference.NON_VEGETARIAN

    Scaffold(
        topBar = {
            HunterTopBar(
                title = "AI Dietitian",
                onBack = onBack,
                actions = {
                    TextButton(onClick = onClearChat) { Text("Clear") }
                }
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
                Text(
                    text = "Preference: ${pref.label} • Target: ${state.profile?.calorieTarget ?: 2200} kcal / ${state.profile?.proteinTargetG ?: 130}g P",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.accentGlow
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "Analyze today's nutritional gaps",
                        "High-protein Indian dinner",
                        "Pre & post-workout meals"
                    ).forEach { chipPrompt ->
                        FilterChip(
                            selected = false,
                            onClick = { onSendMessage(chipPrompt) },
                            label = { Text(chipPrompt, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                    FilledTonalButton(
                        onClick = onGenerateWeeklyPlan,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("generate_weekly_diet_btn")
                    ) {
                        Text("Weekly Plan + Grocery", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (generatedPlan != null) {
                    item {
                        HunterHudCard(highlightGlow = true) {
                            Text("Weekly Diet Plan (Saved to Meal Planner)", style = MaterialTheme.typography.titleMedium, color = ext.accentGlow)
                            Spacer(Modifier.height(6.dp))
                            Text(generatedPlan.first, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(10.dp))
                            Text("Grocery List", style = MaterialTheme.typography.titleSmall, color = ext.secondaryGlow)
                            generatedPlan.second.forEach { g ->
                                Text("• $g", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                if (state.dietitianMessages.isEmpty() && streamingReply == null) {
                    item {
                        HunterHudCard {
                            Text("Ask your Dietitian about Indian protein meals, substitutions, macro gaps, or weekly grocery lists.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                } else {
                    items(state.dietitianMessages, key = { it.id }) { msg ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = if (msg.isUser) MaterialTheme.colorScheme.primaryContainer else ext.panelSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = if (msg.isUser) "YOU" else "AI DIETITIAN",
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
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "AI DIETITIAN (STREAMING)",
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
                            Text("Preparing nutrition guidance...", style = MaterialTheme.typography.bodySmall)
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
                    placeholder = { Text("Ask Dietitian...") },
                    modifier = Modifier.weight(1f).testTag("dietitian_chat_input")
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        onSendMessage(input)
                        input = ""
                    },
                    enabled = input.isNotBlank() && !isLoading,
                    modifier = Modifier.testTag("dietitian_send_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send dietitian prompt")
                }
            }
        }
    }
}
