package com.example.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.HunterApplication
import com.example.data.ai.AiGeneratedWorkout
import com.example.data.ai.FoodPhotoAnalysisResult
import com.example.data.ai.HunterContextSnapshot
import com.example.data.firebase.GoogleAuthHelper
import com.example.data.firebase.GoogleAuthResult
import com.example.data.local.AchievementEntity
import com.example.data.local.ActivityRecordEntity
import com.example.data.local.AiChatMessageEntity
import com.example.data.local.AppPreferences
import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.ExerciseSetLogEntity
import com.example.data.local.ExerciseTemplateEntity
import com.example.data.local.FoodEntryEntity
import com.example.data.local.MealPlanEntryEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.ProgressPhotoEntity
import com.example.data.local.QuestEntity
import com.example.data.local.RoutineExerciseEntity
import com.example.data.local.SavedFoodEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WaterLogEntity
import com.example.data.local.WorkoutRoutineEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.XpRewardConfig
import com.example.data.local.XpTransactionEntity
import com.example.data.repository.HunterRepository
import com.example.data.repository.LevelUpEvent
import com.example.data.repository.WorkoutCompletionSummary
import com.example.domain.ActivityLevel
import com.example.domain.BiologicalSex
import com.example.domain.DietaryPreference
import com.example.domain.ExpenditureBreakdown
import com.example.domain.ExperienceLevel
import com.example.domain.FitnessCalculators
import com.example.domain.FitnessGoal
import com.example.domain.HunterAttributes
import com.example.domain.LevelProgress
import com.example.domain.UnitSystem
import com.example.ui.theme.HunterThemeId
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class HunterDashboardState(
    val prefs: AppPreferences = AppPreferences(),
    val profile: UserProfileEntity? = null,
    val levelProgress: LevelProgress = FitnessCalculators.calculateLevelProgress(0),
    val hunterAttributes: HunterAttributes = HunterAttributes(10, 10, 10, 10, 10),
    val todayFoodEntries: List<FoodEntryEntity> = emptyList(),
    val allFoodEntries: List<FoodEntryEntity> = emptyList(),
    val savedFoods: List<SavedFoodEntity> = emptyList(),
    val mealPlanEntries: List<MealPlanEntryEntity> = emptyList(),
    val todayWaterLogs: List<WaterLogEntity> = emptyList(),
    val exerciseLibrary: List<ExerciseTemplateEntity> = emptyList(),
    val routines: List<WorkoutRoutineEntity> = emptyList(),
    val routineExercises: List<RoutineExerciseEntity> = emptyList(),
    val workoutSessions: List<WorkoutSessionEntity> = emptyList(),
    val recentSetLogs: List<ExerciseSetLogEntity> = emptyList(),
    val todayActivities: List<ActivityRecordEntity> = emptyList(),
    val allActivities: List<ActivityRecordEntity> = emptyList(),
    val measurements: List<BodyMeasurementEntity> = emptyList(),
    val progressPhotos: List<ProgressPhotoEntity> = emptyList(),
    val xpHistory: List<XpTransactionEntity> = emptyList(),
    val quests: List<QuestEntity> = emptyList(),
    val achievements: List<AchievementEntity> = emptyList(),
    val hunterMessages: List<AiChatMessageEntity> = emptyList(),
    val dietitianMessages: List<AiChatMessageEntity> = emptyList(),
    val isLoaded: Boolean = false
) {
    val todayCaloriesIn: Int get() = todayFoodEntries.sumOf { it.calories }
    val todayProteinG: Double get() = todayFoodEntries.sumOf { it.proteinG }
    val todayCarbsG: Double get() = todayFoodEntries.sumOf { it.carbsG }
    val todayFatG: Double get() = todayFoodEntries.sumOf { it.fatG }
    val todayWaterMl: Int get() = todayWaterLogs.sumOf { it.amountMl }
    val todayWorkoutMinutes: Int get() = todayActivities.sumOf { it.durationMinutes }
    val todaySteps: Int get() = todayActivities.sumOf { it.steps }
    val todayExerciseBurn: Int get() = todayActivities.sumOf { it.estimatedCaloriesBurned }
    val expenditureBreakdown: ExpenditureBreakdown
        get() {
            val bmr = profile?.bmr ?: 1700
            val act = ActivityLevel.entries.firstOrNull { it.name == profile?.activityLevel } ?: ActivityLevel.MODERATE
            return FitnessCalculators.calculateDailyExpenditure(bmr, act, todaySteps, todayExerciseBurn)
        }
    val netCalorieBalance: Int get() = todayCaloriesIn - expenditureBreakdown.totalEstimatedExpenditure
}

@OptIn(ExperimentalCoroutinesApi::class)
class HunterViewModel(
    private val repository: HunterRepository,
    private val prefsRepo: PreferencesRepository
) : ViewModel() {

    private val currentPeriodFlow = MutableStateFlow(
        FitnessCalculators.todayDateKey() to FitnessCalculators.currentWeekKey()
    )
    private val currentDateKey: String
        get() {
            refreshDayIfNeeded()
            return currentPeriodFlow.value.first
        }

    fun refreshDayIfNeeded() {
        val today = FitnessCalculators.todayDateKey()
        val week = FitnessCalculators.currentWeekKey()
        if (currentPeriodFlow.value.first != today || currentPeriodFlow.value.second != week) {
            currentPeriodFlow.value = today to week
            val pid = state.value.prefs.activeProfileId
            viewModelScope.launch { repository.ensureProfileInitialized(pid) }
        }
    }

    private val firebaseAuth: FirebaseAuth? = try {
        FirebaseAuth.getInstance()
    } catch (_: Throwable) {
        null
    }

    private val _currentFirebaseUser = MutableStateFlow<FirebaseUser?>(firebaseAuth?.currentUser)
    val currentFirebaseUser: StateFlow<FirebaseUser?> = _currentFirebaseUser.asStateFlow()

    private val authListener = FirebaseAuth.AuthStateListener { auth ->
        _currentFirebaseUser.value = auth.currentUser
    }

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _levelUpEvent = MutableStateFlow<LevelUpEvent?>(null)
    val levelUpEvent: StateFlow<LevelUpEvent?> = _levelUpEvent.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _foodAnalysisLoading = MutableStateFlow(false)
    val foodAnalysisLoading: StateFlow<Boolean> = _foodAnalysisLoading.asStateFlow()

    private val _foodAnalysisResult = MutableStateFlow<FoodPhotoAnalysisResult?>(null)
    val foodAnalysisResult: StateFlow<FoodPhotoAnalysisResult?> = _foodAnalysisResult.asStateFlow()

    private val _foodAnalysisError = MutableStateFlow<String?>(null)
    val foodAnalysisError: StateFlow<String?> = _foodAnalysisError.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _streamingHunterReply = MutableStateFlow<String?>(null)
    val streamingHunterReply: StateFlow<String?> = _streamingHunterReply.asStateFlow()

    private val _streamingDietitianReply = MutableStateFlow<String?>(null)
    val streamingDietitianReply: StateFlow<String?> = _streamingDietitianReply.asStateFlow()

    private val _generatedDietPlan = MutableStateFlow<Pair<String, List<String>>?>(null)
    val generatedDietPlan: StateFlow<Pair<String, List<String>>?> = _generatedDietPlan.asStateFlow()

    private val _generatedWorkout = MutableStateFlow<AiGeneratedWorkout?>(null)
    val generatedWorkout: StateFlow<AiGeneratedWorkout?> = _generatedWorkout.asStateFlow()

    private val _weeklyAiReport = MutableStateFlow<String?>(null)
    val weeklyAiReport: StateFlow<String?> = _weeklyAiReport.asStateFlow()

    private val _lastWorkoutSummary = MutableStateFlow<WorkoutCompletionSummary?>(null)
    val lastWorkoutSummary: StateFlow<WorkoutCompletionSummary?> = _lastWorkoutSummary.asStateFlow()

    private val _exportedJson = MutableStateFlow<String?>(null)
    val exportedJson: StateFlow<String?> = _exportedJson.asStateFlow()

    init {
        firebaseAuth?.addAuthStateListener(authListener)
        viewModelScope.launch {
            repository.ensureStaticCatalogSeeded()
        }
    }

    override fun onCleared() {
        firebaseAuth?.removeAuthStateListener(authListener)
        super.onCleared()
    }

    val state: StateFlow<HunterDashboardState> = combine(prefsRepo.preferencesFlow, currentPeriodFlow) { prefs, period ->
        prefs to period
    }.flatMapLatest { (prefs, period) ->
        val pid = prefs.activeProfileId
        val activeDateKey = period.first
        val activeWeekKey = period.second
        val coreFlow = combine(
            repository.observeProfile(pid),
            repository.observeTodayFood(pid, activeDateKey),
            repository.observeAllFood(pid),
            repository.observeSavedFoods(),
            repository.observeTodayWater(pid, activeDateKey)
        ) { profile, todayFood, allFood, savedFoods, water ->
            CoreBundle(profile, todayFood, allFood, savedFoods, water)
        }

        val workoutFlow = combine(
            repository.observeExerciseTemplates(),
            repository.observeRoutines(pid),
            repository.observeAllRoutineExercises(),
            repository.observeWorkoutSessions(pid),
            repository.observeRecentSetLogs(pid)
        ) { templates, routines, routineExercises, sessions, setLogs ->
            WorkoutBundle(templates, routines, routineExercises, sessions, setLogs)
        }

        val progressFlow = combine(
            repository.observeTodayActivities(pid, activeDateKey),
            repository.observeAllActivities(pid),
            repository.observeMeasurements(pid),
            repository.observeProgressPhotos(pid),
            repository.observeXpHistory(pid)
        ) { todayAct, allAct, measurements, photos, xp ->
            ProgressBundle(todayAct, allAct, measurements, photos, xp)
        }

        val rpgChatFlow = combine(
            repository.observeActiveQuests(pid, activeDateKey, activeWeekKey),
            repository.observeAchievements(pid),
            repository.observeChatMessages(pid, "HUNTER"),
            repository.observeChatMessages(pid, "DIETITIAN"),
            repository.observeMealPlans(pid)
        ) { quests, achievements, hunterMsgs, dietMsgs, mealPlans ->
            RpgChatBundle(quests, achievements, hunterMsgs, dietMsgs, mealPlans)
        }

        combine(coreFlow, workoutFlow, progressFlow, rpgChatFlow) { core, workout, prog, rpg ->
            val attrs = FitnessCalculators.calculateHunterAttributes(
                profile = core.profile,
                sessions = workout.sessions,
                activities = prog.allAct,
                todayProteinG = core.todayFood.sumOf { it.proteinG },
                todayWaterMl = core.water.sumOf { it.amountMl },
                quests = rpg.quests
            )
            HunterDashboardState(
                prefs = prefs,
                profile = core.profile,
                levelProgress = FitnessCalculators.calculateLevelProgress(core.profile?.totalXp ?: 0),
                hunterAttributes = attrs,
                todayFoodEntries = core.todayFood,
                allFoodEntries = core.allFood,
                savedFoods = core.savedFoods,
                mealPlanEntries = rpg.mealPlans,
                todayWaterLogs = core.water,
                exerciseLibrary = workout.templates,
                routines = workout.routines,
                routineExercises = workout.routineExercises,
                workoutSessions = workout.sessions,
                recentSetLogs = workout.setLogs,
                todayActivities = prog.todayAct,
                allActivities = prog.allAct,
                measurements = prog.measurements,
                progressPhotos = prog.photos,
                xpHistory = prog.xp,
                quests = rpg.quests,
                achievements = rpg.achievements,
                hunterMessages = rpg.hunterMsgs,
                dietitianMessages = rpg.dietMsgs,
                isLoaded = true
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = HunterDashboardState()
    )

    fun dismissLevelUp() { _levelUpEvent.value = null }
    fun clearStatusBanner() { _statusBanner.value = null }
    fun clearFoodAnalysis() { _foodAnalysisResult.value = null; _foodAnalysisError.value = null }
    fun clearAiError() { _aiError.value = null }
    fun clearAuthError() { _authError.value = null }
    fun dismissWorkoutSummary() { _lastWorkoutSummary.value = null }
    fun clearExportedJson() { _exportedJson.value = null }

    fun setTheme(themeId: HunterThemeId) {
        viewModelScope.launch { prefsRepo.setTheme(themeId) }
    }

    fun setDarkMode(isDark: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkMode(isDark) }
    }

    fun setAiPrivacyShareLogs(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAiPrivacyShareLogs(enabled) }
    }

    fun setAiPhotoUploadConsent(granted: Boolean) {
        viewModelScope.launch { prefsRepo.setAiPhotoUploadConsent(granted) }
    }

    fun updateXpRewardConfig(config: XpRewardConfig) {
        viewModelScope.launch {
            prefsRepo.updateXpConfig(config)
            _statusBanner.value = "XP reward rules updated."
        }
    }

    fun updateNotificationPrefs(
        enabled: Boolean? = null,
        meal: Boolean? = null,
        water: Boolean? = null,
        workout: Boolean? = null,
        quest: Boolean? = null,
        restDay: Boolean? = null,
        weeklyReport: Boolean? = null,
        achievement: Boolean? = null,
        hour: Int? = null,
        minute: Int? = null
    ) {
        viewModelScope.launch {
            prefsRepo.updateNotificationSettings(
                enabled, meal, water, workout, quest, restDay, weeklyReport, achievement, hour, minute
            )
        }
    }

    fun completeLocalSignIn(name: String, email: String) {
        viewModelScope.launch {
            val current = state.value.profile
            if (current != null && current.id == "local_hunter") {
                prefsRepo.setSessionState(isSignedIn = true, hasOnboarded = true, profileId = "local_hunter")
            } else {
                prefsRepo.setSessionState(isSignedIn = true, hasOnboarded = false, profileId = "local_hunter")
            }
            if (name.isNotBlank() || email.isNotBlank()) {
                _statusBanner.value = "Local Hunter session active for ${name.ifBlank { email }}."
            }
        }
    }

    fun attemptAutoGoogleSignIn(context: Context, onSynced: (hasProfile: Boolean) -> Unit = {}) {
        if (firebaseAuth?.currentUser != null) return
        viewModelScope.launch {
            when (val res = GoogleAuthHelper.attemptAutoSignIn(context)) {
                is GoogleAuthResult.Success -> {
                    prefsRepo.setCloudAccountState(res.user.uid, res.user.email.orEmpty())
                    val pid = state.value.prefs.activeProfileId.takeIf { it != "demo_hunter" } ?: "local_hunter"
                    repository.syncWithCloud(pid)
                    val refreshed = state.value.profile != null
                    onSynced(refreshed)
                }
                else -> Unit
            }
        }
    }

    fun signInWithGoogle(
        activityContext: Context,
        onComplete: (hasProfile: Boolean, displayName: String, email: String) -> Unit = { _, _, _ -> }
    ) {
        viewModelScope.launch {
            _authError.value = null
            _isSyncing.value = true
            try {
                when (val res = GoogleAuthHelper.signInWithGoogle(activityContext)) {
                    is GoogleAuthResult.Success -> {
                        val user = res.user
                        prefsRepo.setCloudAccountState(user.uid, user.email.orEmpty())
                        val pid = "local_hunter"
                        val syncMsg = repository.syncWithCloud(pid)
                        val hasProfile = state.value.profile != null
                        _statusBanner.value = syncMsg
                        onComplete(hasProfile, user.displayName.orEmpty(), user.email.orEmpty())
                    }
                    is GoogleAuthResult.Cancelled -> {
                        _authError.value = "Google Sign-In was cancelled."
                    }
                    is GoogleAuthResult.NoCredential -> {
                        _authError.value = "No Google account credential available on this device."
                    }
                    is GoogleAuthResult.Error -> {
                        _authError.value = res.message
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _authError.value = e.localizedMessage ?: "Google Sign-In failed."
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun signOutGoogle(context: Context) {
        viewModelScope.launch {
            _isSyncing.value = true
            try {
                GoogleAuthHelper.signOut(context)
                prefsRepo.setCloudAccountState("", "", null)
                _statusBanner.value = "Signed out of Google. Local offline records remain intact."
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun syncCloudNow() {
        viewModelScope.launch {
            _isSyncing.value = true
            _authError.value = null
            try {
                val msg = repository.syncWithCloud(state.value.prefs.activeProfileId)
                _statusBanner.value = msg
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _authError.value = e.localizedMessage ?: "Cloud sync failed."
                _statusBanner.value = _authError.value
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun saveOnboarding(
        hunterName: String,
        email: String,
        age: Int,
        sex: BiologicalSex,
        heightCm: Double,
        currentWeightKg: Double,
        targetWeightKg: Double,
        experienceLevel: ExperienceLevel,
        primaryGoal: FitnessGoal,
        activityLevel: ActivityLevel,
        gymAvailable: Boolean,
        trainingDaysPerWeek: Int,
        dietaryPreference: DietaryPreference,
        allergies: String,
        preferredUnits: UnitSystem
    ) {
        viewModelScope.launch {
            val pid = state.value.prefs.activeProfileId
            repository.saveOnboardingProfile(
                profileId = pid,
                hunterName = hunterName,
                email = email,
                age = age,
                sex = sex,
                heightCm = heightCm,
                currentWeightKg = currentWeightKg,
                targetWeightKg = targetWeightKg,
                experienceLevel = experienceLevel,
                primaryGoal = primaryGoal,
                activityLevel = activityLevel,
                gymAvailable = gymAvailable,
                trainingDaysPerWeek = trainingDaysPerWeek,
                dietaryPreference = dietaryPreference,
                allergies = allergies,
                preferredUnits = preferredUnits,
                existingProfile = state.value.profile
            )
            _statusBanner.value = "Hunter profile & calorie targets updated."
        }
    }

    fun updateMacroTargets(cal: Int, protein: Int, carbs: Int, fat: Int, waterMl: Int) {
        viewModelScope.launch {
            repository.updateTargetsOverride(state.value.prefs.activeProfileId, cal, protein, carbs, fat, waterMl)
            _statusBanner.value = "Nutrition targets updated."
        }
    }

    fun setActiveTitle(title: String) {
        viewModelScope.launch {
            repository.setActiveTitle(state.value.prefs.activeProfileId, title)
            _statusBanner.value = "Equipped title: $title"
        }
    }

    suspend fun checkDuplicateFood(foodName: String, mealCategory: String, calories: Int): Boolean {
        return repository.hasDuplicateFoodEntry(
            profileId = state.value.prefs.activeProfileId,
            dateKey = currentDateKey,
            foodName = foodName,
            mealCategory = mealCategory,
            calories = calories
        )
    }

    fun logFood(
        foodName: String,
        quantity: Double,
        servingSize: String,
        mealCategory: String,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatG: Double,
        notes: String,
        isAiEstimate: Boolean = false,
        confidenceLabel: String = "",
        photoUri: String = "",
        saveAsCustom: Boolean = false
    ) {
        viewModelScope.launch {
            val pid = state.value.prefs.activeProfileId
            val event = repository.logFoodEntry(
                profileId = pid,
                entry = FoodEntryEntity(
                    profileId = pid,
                    dateKey = currentDateKey,
                    foodName = foodName.trim(),
                    quantity = quantity,
                    servingSize = servingSize.trim().ifBlank { "1 serving" },
                    mealCategory = mealCategory,
                    calories = calories.coerceAtLeast(0),
                    proteinG = proteinG.coerceAtLeast(0.0),
                    carbsG = carbsG.coerceAtLeast(0.0),
                    fatG = fatG.coerceAtLeast(0.0),
                    notes = notes.trim(),
                    isAiEstimate = isAiEstimate,
                    confidenceLabel = confidenceLabel,
                    photoUri = photoUri
                ),
                saveAsCustomFood = saveAsCustom
            )
            if (event != null) _levelUpEvent.value = event
            _statusBanner.value = "Logged $foodName ($calories kcal)"
        }
    }

    fun saveCustomRecipeMeal(
        recipeName: String,
        servingSize: String,
        mealCategory: String,
        ingredients: List<Pair<SavedFoodEntity, Double>>,
        alsoLogToday: Boolean = true
    ) {
        if (ingredients.isEmpty()) return
        viewModelScope.launch {
            val pid = state.value.prefs.activeProfileId
            val saved = repository.saveCustomRecipeMeal(pid, recipeName, servingSize, mealCategory, ingredients)
            if (alsoLogToday) {
                val event = repository.logFoodEntry(
                    profileId = pid,
                    entry = FoodEntryEntity(
                        profileId = pid,
                        dateKey = currentDateKey,
                        foodName = saved.name,
                        quantity = 1.0,
                        servingSize = saved.defaultServingSize,
                        mealCategory = mealCategory,
                        calories = saved.calories,
                        proteinG = saved.proteinG,
                        carbsG = saved.carbsG,
                        fatG = saved.fatG,
                        notes = "Recipe: ${saved.recipeIngredients}"
                    ),
                    saveAsCustomFood = false
                )
                if (event != null) _levelUpEvent.value = event
            }
            _statusBanner.value = "Saved custom recipe '${saved.name}' (${saved.calories} kcal)."
        }
    }

    fun addMealPlanItem(
        dayOfWeek: String,
        mealCategory: String,
        foodName: String,
        servingSize: String,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatG: Double
    ) {
        viewModelScope.launch {
            repository.addMealPlanItem(
                MealPlanEntryEntity(
                    profileId = state.value.prefs.activeProfileId,
                    dayOfWeek = dayOfWeek,
                    mealCategory = mealCategory,
                    foodName = foodName.trim(),
                    servingSize = servingSize.trim().ifBlank { "1 serving" },
                    calories = calories.coerceAtLeast(0),
                    proteinG = proteinG.coerceAtLeast(0.0),
                    carbsG = carbsG.coerceAtLeast(0.0),
                    fatG = fatG.coerceAtLeast(0.0)
                )
            )
            _statusBanner.value = "Added to $dayOfWeek meal plan."
        }
    }

    fun deleteMealPlanItem(id: Long) {
        viewModelScope.launch { repository.deleteMealPlanItem(id) }
    }

    fun deleteFood(id: Long) {
        viewModelScope.launch {
            repository.deleteFoodEntry(state.value.prefs.activeProfileId, id, currentDateKey)
        }
    }

    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            val event = repository.addWater(state.value.prefs.activeProfileId, amountMl)
            if (event != null) _levelUpEvent.value = event
        }
    }

    fun analyzeFoodPhoto(context: Context, uri: Uri, mealCategory: String, hintText: String) {
        viewModelScope.launch {
            _foodAnalysisLoading.value = true
            _foodAnalysisError.value = null
            var bitmap: Bitmap? = null
            try {
                // Downsample safely for Android 10 / 4 GB RAM devices
                bitmap = withContext(Dispatchers.IO) {
                    decodeDownsampledBitmap(context, uri)
                }
                val w = bitmap?.width ?: 800
                val h = bitmap?.height ?: 600
                val result = repository.aiRepository.analyzeFoodPhoto(w, h, mealCategory, hintText, bitmap)
                _foodAnalysisResult.value = result
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "Food photo analysis failed. Check internet connection."
                _foodAnalysisError.value = msg
                _statusBanner.value = msg
            } finally {
                bitmap?.recycle()
                _foodAnalysisLoading.value = false
            }
        }
    }

    private fun decodeDownsampledBitmap(context: Context, uri: Uri): Bitmap? {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        if (options.outWidth <= 0 || options.outHeight <= 0) return null
        val maxDim = 1024
        var sampleSize = 1
        while (options.outWidth / sampleSize > maxDim || options.outHeight / sampleSize > maxDim) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        return context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOpts)
        }
    }

    fun sendAiMessage(channel: String, message: String) {
        val trimmed = message.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            val pid = state.value.prefs.activeProfileId
            repository.saveChatMessage(pid, channel, isUser = true, message = trimmed, isPlaceholder = false)
            _aiLoading.value = true
            _aiError.value = null
            val acc = StringBuilder()
            try {
                val snapshot = buildSnapshot()
                val flow = if (channel == "DIETITIAN") {
                    repository.aiRepository.streamChatWithDietitian(trimmed, snapshot)
                } else {
                    repository.aiRepository.streamChatWithHunter(trimmed, snapshot)
                }
                flow.collect { chunk ->
                    acc.append(chunk)
                    if (channel == "DIETITIAN") {
                        _streamingDietitianReply.value = acc.toString()
                    } else {
                        _streamingHunterReply.value = acc.toString()
                    }
                }
                val finalReply = acc.toString().trim()
                if (finalReply.isNotBlank()) {
                    repository.saveChatMessage(
                        pid,
                        channel,
                        isUser = false,
                        message = finalReply,
                        isPlaceholder = repository.aiRepository.isPlaceholderMode
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "AI Coach request failed. Please try again."
                _aiError.value = msg
                _statusBanner.value = msg
            } finally {
                if (channel == "DIETITIAN") _streamingDietitianReply.value = null
                else _streamingHunterReply.value = null
                _aiLoading.value = false
            }
        }
    }

    fun clearChat(channel: String) {
        viewModelScope.launch {
            repository.clearChatChannel(state.value.prefs.activeProfileId, channel)
        }
    }

    fun generateWeeklyDietPlan() {
        viewModelScope.launch {
            _aiLoading.value = true
            _aiError.value = null
            try {
                val pid = state.value.prefs.activeProfileId
                val plan = repository.aiRepository.generateStructuredWeeklyPlan(pid, buildSnapshot())
                _generatedDietPlan.value = plan.planSummary to plan.groceryList
                if (plan.structuredMeals.isNotEmpty()) {
                    repository.saveStructuredMealPlan(pid, plan.structuredMeals)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "Failed to generate weekly diet plan."
                _aiError.value = msg
                _statusBanner.value = msg
            } finally {
                _aiLoading.value = false
            }
        }
    }

    fun generateAiWorkout(
        goal: String,
        experience: String,
        equipment: Boolean,
        daysPerWeek: Int,
        durationMinutes: Int
    ) {
        viewModelScope.launch {
            _aiLoading.value = true
            _aiError.value = null
            try {
                _generatedWorkout.value = repository.aiRepository.generateWorkoutProgram(
                    goal, experience, equipment, daysPerWeek, durationMinutes
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "Failed to generate workout plan."
                _aiError.value = msg
                _statusBanner.value = msg
            } finally {
                _aiLoading.value = false
            }
        }
    }

    fun saveGeneratedWorkout() {
        val gen = _generatedWorkout.value ?: return
        viewModelScope.launch {
            repository.saveAiWorkoutRoutine(state.value.prefs.activeProfileId, gen)
            _generatedWorkout.value = null
            _statusBanner.value = "Saved AI workout routine: ${gen.routineName}"
        }
    }

    fun createCustomRoutine(
        name: String,
        focusArea: String,
        minutes: Int,
        difficulty: String,
        exercises: List<RoutineExerciseEntity>
    ) {
        viewModelScope.launch {
            repository.createCustomRoutine(
                profileId = state.value.prefs.activeProfileId,
                name = name,
                focusArea = focusArea,
                estimatedMinutes = minutes,
                difficulty = difficulty,
                exercises = exercises
            )
            _statusBanner.value = "Routine '$name' saved."
        }
    }

    fun deleteRoutine(id: Long) {
        viewModelScope.launch { repository.deleteRoutine(id) }
    }

    fun addCustomExercise(
        name: String,
        category: String,
        targetMuscle: String,
        equipment: String,
        defaultSets: Int,
        defaultReps: Int,
        defaultRestSeconds: Int
    ) {
        viewModelScope.launch {
            repository.addCustomExercise(
                name = name,
                category = category,
                targetMuscle = targetMuscle,
                equipment = equipment,
                defaultSets = defaultSets,
                defaultReps = defaultReps,
                defaultRestSeconds = defaultRestSeconds
            )
            _statusBanner.value = "Added custom exercise: $name"
        }
    }

    fun finishWorkout(
        routineName: String,
        durationMinutes: Int,
        logs: List<ExerciseSetLogEntity>,
        intensity: String
    ) {
        viewModelScope.launch {
            val (event, summary) = repository.completeWorkoutSessionWithSummary(
                profileId = state.value.prefs.activeProfileId,
                routineName = routineName,
                durationMinutes = durationMinutes,
                setLogs = logs,
                intensity = intensity
            )
            _lastWorkoutSummary.value = summary
            if (event != null) _levelUpEvent.value = event
            val reward = state.value.prefs.xpConfig.workoutReward
            _statusBanner.value = "Dungeon cleared! Logged $routineName (+$reward XP daily bonus if first today)."
        }
    }

    fun logActivity(
        activityType: String,
        durationMinutes: Int,
        intensity: String,
        steps: Int,
        notes: String
    ) {
        viewModelScope.launch {
            val event = repository.logActivityRecord(
                profileId = state.value.prefs.activeProfileId,
                activityType = activityType,
                durationMinutes = durationMinutes,
                intensity = intensity,
                steps = steps,
                notes = notes
            )
            if (event != null) _levelUpEvent.value = event
            _statusBanner.value = "Logged $activityType ($durationMinutes min)."
        }
    }

    fun addBodyMeasurement(
        weightKg: Double,
        waistCm: Double?,
        chestCm: Double?,
        armCm: Double?,
        thighCm: Double?,
        notes: String
    ) {
        viewModelScope.launch {
            repository.addBodyMeasurement(
                state.value.prefs.activeProfileId,
                weightKg, waistCm, chestCm, armCm, thighCm, notes
            )
            _statusBanner.value = "Body measurement recorded."
        }
    }

    fun addProgressPhoto(context: Context, uri: Uri, poseTag: String, weightKg: Double, notes: String) {
        viewModelScope.launch {
            val persistedUri = withContext(Dispatchers.IO) {
                persistCompressedPhoto(context, uri, "progress_photos")
            }
            repository.addProgressPhoto(
                state.value.prefs.activeProfileId,
                persistedUri ?: uri.toString(),
                poseTag,
                weightKg,
                notes
            )
            _statusBanner.value = "Progress photo saved locally."
        }
    }

    private fun persistCompressedPhoto(context: Context, uri: Uri, folderName: String): String? {
        return try {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            if (options.outWidth <= 0 || options.outHeight <= 0) return null
            val maxDim = 1024
            var sampleSize = 1
            while (options.outWidth / sampleSize > maxDim || options.outHeight / sampleSize > maxDim) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bmp = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return null
            val dir = java.io.File(context.filesDir, folderName).apply { mkdirs() }
            val outFile = java.io.File(dir, "img_${System.currentTimeMillis()}.jpg")
            java.io.FileOutputStream(outFile).use { fos ->
                bmp.compress(Bitmap.CompressFormat.JPEG, 82, fos)
            }
            bmp.recycle()
            outFile.toURI().toString()
        } catch (_: Exception) {
            null
        }
    }

    fun generateWeeklyReport() {
        viewModelScope.launch {
            _aiLoading.value = true
            _aiError.value = null
            try {
                _weeklyAiReport.value = repository.aiRepository.generateWeeklyProgressReport(buildSnapshot())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "Failed to generate weekly report."
                _aiError.value = msg
                _statusBanner.value = msg
            } finally {
                _aiLoading.value = false
            }
        }
    }

    fun activateDemoMode() {
        viewModelScope.launch {
            repository.activateDemoMode()
            _statusBanner.value = "Demonstration Mode active (isolated from your personal logs)."
        }
    }

    fun exitDemoMode(onNoRealProfile: () -> Unit = {}) {
        viewModelScope.launch {
            val hasReal = repository.exitDemoMode()
            _statusBanner.value = "Exited Demonstration Mode."
            if (!hasReal) {
                onNoRealProfile()
            }
        }
    }

    fun exportDataJson() {
        viewModelScope.launch {
            _exportedJson.value = repository.exportProfileJson(state.value.prefs.activeProfileId)
        }
    }

    fun deleteAllUserData(context: Context? = null, deleteCloudToo: Boolean = false) {
        viewModelScope.launch {
            repository.deleteAccountAndAllData(state.value.prefs.activeProfileId, deleteCloudToo)
            if (deleteCloudToo && context != null) {
                GoogleAuthHelper.signOut(context)
            }
            _statusBanner.value = if (deleteCloudToo) "All local and cloud Hunter data deleted." else "All local Hunter data deleted."
        }
    }

    private fun buildSnapshot(): HunterContextSnapshot {
        val s = state.value
        return HunterContextSnapshot(
            profile = s.profile,
            todayFoodEntries = s.todayFoodEntries,
            todayWaterMl = s.todayWaterMl,
            recentWorkouts = s.workoutSessions,
            recentMeasurements = s.measurements,
            activeQuests = s.quests,
            todayExerciseCalories = s.todayExerciseBurn,
            sharePersonalLogsWithAi = s.prefs.aiPrivacyShareLogs
        )
    }

    private data class CoreBundle(
        val profile: UserProfileEntity?,
        val todayFood: List<FoodEntryEntity>,
        val allFood: List<FoodEntryEntity>,
        val savedFoods: List<SavedFoodEntity>,
        val water: List<WaterLogEntity>
    )

    private data class WorkoutBundle(
        val templates: List<ExerciseTemplateEntity>,
        val routines: List<WorkoutRoutineEntity>,
        val routineExercises: List<RoutineExerciseEntity>,
        val sessions: List<WorkoutSessionEntity>,
        val setLogs: List<ExerciseSetLogEntity>
    )

    private data class ProgressBundle(
        val todayAct: List<ActivityRecordEntity>,
        val allAct: List<ActivityRecordEntity>,
        val measurements: List<BodyMeasurementEntity>,
        val photos: List<ProgressPhotoEntity>,
        val xp: List<XpTransactionEntity>
    )

    private data class RpgChatBundle(
        val quests: List<QuestEntity>,
        val achievements: List<AchievementEntity>,
        val hunterMsgs: List<AiChatMessageEntity>,
        val dietMsgs: List<AiChatMessageEntity>,
        val mealPlans: List<MealPlanEntryEntity>
    )

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val app = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) as HunterApplication
                return HunterViewModel(app.hunterRepository, app.preferencesRepository) as T
            }
        }
    }
}
