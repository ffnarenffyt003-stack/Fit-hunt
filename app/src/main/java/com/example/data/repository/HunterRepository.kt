package com.example.data.repository

import com.example.data.ai.AiGeneratedWorkout
import com.example.data.ai.AiRepository
import com.example.data.firebase.FirestoreSyncMapper
import com.example.data.firebase.FirestoreSyncRepository
import com.example.data.local.AchievementEntity
import com.example.data.local.ActivityRecordEntity
import com.example.data.local.AiChatMessageEntity
import com.example.data.local.AppDatabase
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
import com.example.data.local.XpTransactionEntity
import com.example.domain.ActivityLevel
import com.example.domain.BiologicalSex
import com.example.domain.DietaryPreference
import com.example.domain.ExperienceLevel
import com.example.domain.FitnessCalculators
import com.example.domain.FitnessGoal
import com.example.domain.SeedData
import com.example.domain.UnitSystem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import kotlin.math.roundToInt

data class LevelUpEvent(
    val previousLevel: Int,
    val newLevel: Int,
    val previousRank: String,
    val newRank: String,
    val xpGained: Int,
    val reason: String
)

data class WorkoutCompletionSummary(
    val routineName: String,
    val durationMinutes: Int,
    val totalSetsCompleted: Int,
    val totalVolumeKg: Double,
    val estimatedCaloriesBurned: Int,
    val prsBrokenCount: Int,
    val recoveryRecommendations: List<String>
)

class HunterRepository(
    private val db: AppDatabase,
    private val prefs: PreferencesRepository,
    val aiRepository: AiRepository,
    private val firestoreSync: FirestoreSyncRepository? = null
) {
    val preferencesFlow = prefs.preferencesFlow

    private fun safeFirebaseUser(): FirebaseUser? = try {
        FirebaseAuth.getInstance().currentUser
    } catch (_: Throwable) {
        null
    }

    private fun canSyncCloud(profileId: String): Boolean {
        return firestoreSync != null && profileId != "demo_hunter" && safeFirebaseUser() != null
    }

    private fun newSyncId(prefix: String): String {
        val raw = "${prefix}_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}"
        return FirestoreSyncMapper.sanitizeDocId(raw)
    }

    private suspend inline fun runCloudSyncNonBlocking(block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Preserve offline-first behavior when network/cloud is temporarily unavailable
        }
    }

    fun observeProfile(profileId: String): Flow<UserProfileEntity?> =
        db.userProfileDao().observeProfile(profileId)

    fun observeTodayFood(profileId: String, dateKey: String): Flow<List<FoodEntryEntity>> =
        db.foodDao().observeEntriesForDate(profileId, dateKey)

    fun observeAllFood(profileId: String): Flow<List<FoodEntryEntity>> =
        db.foodDao().observeAllEntries(profileId)

    fun observeSavedFoods(): Flow<List<SavedFoodEntity>> =
        db.foodDao().observeSavedFoods()

    fun observeMealPlans(profileId: String): Flow<List<MealPlanEntryEntity>> =
        db.foodDao().observeMealPlans(profileId)

    fun observeTodayWater(profileId: String, dateKey: String): Flow<List<WaterLogEntity>> =
        db.waterDao().observeWaterForDate(profileId, dateKey)

    fun observeExerciseTemplates(): Flow<List<ExerciseTemplateEntity>> =
        db.workoutDao().observeExerciseTemplates()

    fun observeRoutines(profileId: String): Flow<List<WorkoutRoutineEntity>> =
        db.workoutDao().observeRoutines(profileId)

    fun observeAllRoutineExercises(): Flow<List<RoutineExerciseEntity>> =
        db.workoutDao().observeAllRoutineExercises()

    fun observeWorkoutSessions(profileId: String): Flow<List<WorkoutSessionEntity>> =
        db.workoutDao().observeWorkoutSessions(profileId)

    fun observeRecentSetLogs(profileId: String): Flow<List<ExerciseSetLogEntity>> =
        db.workoutDao().observeRecentSetLogs(profileId)

    fun observeTodayActivities(profileId: String, dateKey: String): Flow<List<ActivityRecordEntity>> =
        db.activityDao().observeActivitiesForDate(profileId, dateKey)

    fun observeAllActivities(profileId: String): Flow<List<ActivityRecordEntity>> =
        db.activityDao().observeAllActivities(profileId)

    fun observeMeasurements(profileId: String): Flow<List<BodyMeasurementEntity>> =
        db.bodyProgressDao().observeMeasurements(profileId)

    fun observeProgressPhotos(profileId: String): Flow<List<ProgressPhotoEntity>> =
        db.bodyProgressDao().observeProgressPhotos(profileId)

    fun observeXpHistory(profileId: String): Flow<List<XpTransactionEntity>> =
        db.rpgDao().observeXpHistory(profileId)

    fun observeActiveQuests(profileId: String, dateKey: String, weekKey: String): Flow<List<QuestEntity>> =
        db.rpgDao().observeActiveQuests(profileId, dateKey, weekKey)

    fun observeAchievements(profileId: String): Flow<List<AchievementEntity>> =
        db.rpgDao().observeAchievements(profileId)

    fun observeChatMessages(profileId: String, channel: String): Flow<List<AiChatMessageEntity>> =
        db.aiChatDao().observeMessages(profileId, channel)

    suspend fun ensureStaticCatalogSeeded() {
        if (db.foodDao().getSavedFoodCount() == 0) {
            db.foodDao().insertSavedFoods(SeedData.initialFoods())
        }
        if (db.workoutDao().getExerciseTemplateCount() == 0) {
            db.workoutDao().insertExerciseTemplates(SeedData.initialExercises())
        }
    }

    suspend fun ensureProfileInitialized(profileId: String) {
        ensureStaticCatalogSeeded()
        val dateKey = FitnessCalculators.todayDateKey()
        val weekKey = FitnessCalculators.currentWeekKey()
        val profile = db.userProfileDao().getProfile(profileId)
        val goal = FitnessGoal.entries.firstOrNull { it.name == profile?.primaryGoal }
            ?: FitnessGoal.BUILD_MUSCLE_LOSE_FAT
        val xpConfig = prefs.preferencesFlow.first().xpConfig

        if (db.rpgDao().getQuestsForPeriod(profileId, dateKey, isWeekly = false).isEmpty()) {
            val dailyQuests = SeedData.generateDailyQuests(profileId, dateKey, goal).map { q ->
                when (q.code) {
                    "DAILY_WORKOUT" -> q.copy(xpReward = xpConfig.workoutReward)
                    "DAILY_PROTEIN" -> q.copy(xpReward = xpConfig.proteinTargetReward)
                    "DAILY_MEALS" -> q.copy(xpReward = xpConfig.dailyMealsReward)
                    "DAILY_WATER" -> q.copy(xpReward = xpConfig.hydrationReward)
                    else -> q
                }
            }
            db.rpgDao().insertQuests(dailyQuests)
        }
        if (db.rpgDao().getQuestsForPeriod(profileId, weekKey, isWeekly = true).isEmpty()) {
            val weeklyQuests = SeedData.generateWeeklyChallenges(profileId, weekKey).map { q ->
                q.copy(xpReward = xpConfig.weeklyChallengeReward)
            }
            db.rpgDao().insertQuests(weeklyQuests)
        }
        if (db.rpgDao().getAchievements(profileId).isEmpty()) {
            db.rpgDao().insertAchievements(SeedData.initialAchievements(profileId))
        }
        if (db.workoutDao().observeRoutines(profileId).first().isEmpty()) {
            seedDefaultRoutines(profileId)
        }
    }

    private suspend fun seedDefaultRoutines(profileId: String) {
        val upperSyncId = newSyncId("rt")
        val upperId = db.workoutDao().insertRoutine(
            WorkoutRoutineEntity(
                profileId = profileId,
                name = "Shadow Upper Strike",
                focusArea = "Chest, Back & Arms",
                estimatedMinutes = 45,
                difficulty = "Intermediate",
                syncId = upperSyncId
            )
        )
        db.workoutDao().insertRoutineExercises(
            listOf(
                RoutineExerciseEntity(routineId = upperId, exerciseName = "Barbell Bench Press", category = "Chest", targetMuscle = "Mid Pectorals", targetSets = 4, targetReps = 8, targetWeightKg = 40.0, restSeconds = 90, sortOrder = 0),
                RoutineExerciseEntity(routineId = upperId, exerciseName = "Lat Pulldown", category = "Back", targetMuscle = "Latissimus Dorsi", targetSets = 4, targetReps = 10, targetWeightKg = 45.0, restSeconds = 75, sortOrder = 1),
                RoutineExerciseEntity(routineId = upperId, exerciseName = "Overhead Dumbbell Press", category = "Shoulders", targetMuscle = "Anterior Deltoid", targetSets = 3, targetReps = 10, targetWeightKg = 12.5, restSeconds = 75, sortOrder = 2),
                RoutineExerciseEntity(routineId = upperId, exerciseName = "EZ-Bar Bicep Curl", category = "Biceps", targetMuscle = "Biceps Brachii", targetSets = 3, targetReps = 12, targetWeightKg = 20.0, restSeconds = 60, sortOrder = 3),
                RoutineExerciseEntity(routineId = upperId, exerciseName = "Rope Tricep Pushdown", category = "Triceps", targetMuscle = "Triceps", targetSets = 3, targetReps = 12, targetWeightKg = 20.0, restSeconds = 60, sortOrder = 4)
            )
        )

        val lowerSyncId = newSyncId("rt")
        val lowerId = db.workoutDao().insertRoutine(
            WorkoutRoutineEntity(
                profileId = profileId,
                name = "Monarch Lower & Core",
                focusArea = "Legs & Abs",
                estimatedMinutes = 45,
                difficulty = "Intermediate",
                syncId = lowerSyncId
            )
        )
        db.workoutDao().insertRoutineExercises(
            listOf(
                RoutineExerciseEntity(routineId = lowerId, exerciseName = "Barbell Back Squat", category = "Legs", targetMuscle = "Quadriceps & Glutes", targetSets = 4, targetReps = 8, targetWeightKg = 50.0, restSeconds = 120, sortOrder = 0),
                RoutineExerciseEntity(routineId = lowerId, exerciseName = "Romanian Deadlift", category = "Legs", targetMuscle = "Hamstrings & Glutes", targetSets = 3, targetReps = 10, targetWeightKg = 45.0, restSeconds = 90, sortOrder = 1),
                RoutineExerciseEntity(routineId = lowerId, exerciseName = "Walking Lunges", category = "Legs", targetMuscle = "Quads & Glutes", targetSets = 3, targetReps = 12, targetWeightKg = 10.0, restSeconds = 60, sortOrder = 2),
                RoutineExerciseEntity(routineId = lowerId, exerciseName = "Hanging Leg Raise", category = "Abs", targetMuscle = "Lower Rectus Abdominis", targetSets = 3, targetReps = 12, targetWeightKg = 0.0, restSeconds = 45, sortOrder = 3)
            )
        )
    }

    suspend fun saveOnboardingProfile(
        profileId: String = "local_hunter",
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
        preferredUnits: UnitSystem,
        existingProfile: UserProfileEntity? = null
    ) {
        val targets = FitnessCalculators.calculateTargets(
            weightKg = currentWeightKg,
            targetWeightKg = targetWeightKg,
            heightCm = heightCm,
            age = age,
            sex = sex,
            activityLevel = activityLevel,
            goal = primaryGoal
        )
        val dateKey = FitnessCalculators.todayDateKey()
        val resolvedEmail = email.trim().ifBlank { safeFirebaseUser()?.email.orEmpty() }
        val profile = UserProfileEntity(
            id = profileId,
            hunterName = hunterName.trim().ifBlank { "Shadow Hunter" },
            email = resolvedEmail,
            age = age,
            sex = sex.name,
            heightCm = heightCm,
            currentWeightKg = currentWeightKg,
            targetWeightKg = targetWeightKg,
            experienceLevel = experienceLevel.name,
            primaryGoal = primaryGoal.name,
            activityLevel = activityLevel.name,
            gymAvailable = gymAvailable,
            trainingDaysPerWeek = trainingDaysPerWeek,
            dietaryPreference = dietaryPreference.name,
            allergies = allergies.trim(),
            preferredUnits = preferredUnits.name,
            bmr = targets.bmr,
            tdee = targets.tdee,
            calorieTarget = targets.calorieTarget,
            proteinTargetG = targets.proteinTargetG,
            carbTargetG = targets.carbTargetG,
            fatTargetG = targets.fatTargetG,
            waterTargetMl = targets.waterTargetMl,
            totalXp = existingProfile?.totalXp ?: 0,
            currentStreak = existingProfile?.currentStreak ?: 1,
            bestStreak = existingProfile?.bestStreak ?: 1,
            lastActiveDateKey = existingProfile?.lastActiveDateKey?.ifBlank { dateKey } ?: dateKey,
            activeTitle = existingProfile?.activeTitle ?: "Awakened Initiate",
            avatarIndex = existingProfile?.avatarIndex ?: 0,
            isDemoProfile = existingProfile?.isDemoProfile ?: false
        )
        db.userProfileDao().upsertProfile(profile)
        var baselineMeasurement: BodyMeasurementEntity? = null
        if (existingProfile == null) {
            val bmi = FitnessCalculators.calculateBmi(currentWeightKg, heightCm)
            val mSyncId = newSyncId("meas")
            val m = BodyMeasurementEntity(
                profileId = profileId,
                dateKey = dateKey,
                weightKg = currentWeightKg,
                bmi = bmi,
                notes = "Initial onboarding baseline",
                syncId = mSyncId
            )
            db.bodyProgressDao().insertMeasurement(m)
            baselineMeasurement = m
        }
        ensureProfileInitialized(profileId)
        prefs.setSessionState(
            isSignedIn = true,
            hasOnboarded = true,
            profileId = profileId,
            isDemoMode = profile.isDemoProfile
        )
        if (canSyncCloud(profileId)) {
            runCloudSyncNonBlocking {
                firestoreSync?.upsertProfile(profile)
                baselineMeasurement?.let { firestoreSync?.pushMeasurement(it, it.syncId) }
            }
        }
    }

    suspend fun updateTargetsOverride(
        profileId: String,
        calorieTarget: Int,
        proteinTargetG: Int,
        carbTargetG: Int,
        fatTargetG: Int,
        waterTargetMl: Int
    ) {
        val current = db.userProfileDao().getProfile(profileId) ?: return
        val updated = current.copy(
            calorieTarget = calorieTarget.coerceIn(1200, 5000),
            proteinTargetG = proteinTargetG.coerceIn(40, 350),
            carbTargetG = carbTargetG.coerceIn(40, 600),
            fatTargetG = fatTargetG.coerceIn(25, 200),
            waterTargetMl = waterTargetMl.coerceIn(1200, 6000)
        )
        db.userProfileDao().upsertProfile(updated)
        if (canSyncCloud(profileId)) {
            runCloudSyncNonBlocking { firestoreSync?.upsertProfile(updated) }
        }
    }

    suspend fun setActiveTitle(profileId: String, title: String) {
        val current = db.userProfileDao().getProfile(profileId) ?: return
        val updated = current.copy(activeTitle = title)
        db.userProfileDao().upsertProfile(updated)
        if (canSyncCloud(profileId)) {
            runCloudSyncNonBlocking { firestoreSync?.upsertProfile(updated) }
        }
    }

    suspend fun hasDuplicateFoodEntry(
        profileId: String,
        dateKey: String,
        foodName: String,
        mealCategory: String,
        calories: Int
    ): Boolean {
        if (foodName.isBlank()) return false
        return db.foodDao().countDuplicateFood(
            profileId = profileId,
            dateKey = dateKey,
            foodName = foodName,
            mealCategory = mealCategory,
            calories = calories
        ) > 0
    }

    suspend fun logFoodEntry(
        profileId: String,
        entry: FoodEntryEntity,
        saveAsCustomFood: Boolean = false
    ): LevelUpEvent? {
        val foodSyncId = entry.syncId.ifBlank { newSyncId("food") }
        val normalized = entry.copy(profileId = profileId, syncId = foodSyncId)
        db.foodDao().insertFoodEntry(normalized)

        var savedCustom: SavedFoodEntity? = null
        if (saveAsCustomFood) {
            val savedSyncId = newSyncId("sf")
            val sf = SavedFoodEntity(
                name = normalized.foodName,
                defaultServingSize = normalized.servingSize,
                calories = normalized.calories,
                proteinG = normalized.proteinG,
                carbsG = normalized.carbsG,
                fatG = normalized.fatG,
                categoryHint = normalized.mealCategory,
                isIndianFood = false,
                isCustom = true,
                isSavedMeal = true,
                syncId = savedSyncId
            )
            db.foodDao().insertSavedFood(sf)
            savedCustom = sf
        }

        if (canSyncCloud(profileId)) {
            runCloudSyncNonBlocking {
                firestoreSync?.pushFoodEntry(normalized, foodSyncId)
                savedCustom?.let { firestoreSync?.pushSavedFood(it, it.syncId) }
            }
        }

        val streakEvent = updateStreakIfNeeded(profileId, normalized.dateKey)
        val achEvent = unlockAchievement(profileId, "${profileId}_first_meal")
        return evaluateDailyNutritionQuests(profileId, normalized.dateKey) ?: achEvent ?: streakEvent
    }

    suspend fun saveCustomRecipeMeal(
        profileId: String,
        recipeName: String,
        servingSize: String,
        mealCategory: String,
        ingredients: List<Pair<SavedFoodEntity, Double>>
    ): SavedFoodEntity {
        val totalCalories = ingredients.sumOf { (item, qty) -> (item.calories * qty).roundToInt() }
        val totalProtein = ingredients.sumOf { (item, qty) -> item.proteinG * qty }
        val totalCarbs = ingredients.sumOf { (item, qty) -> item.carbsG * qty }
        val totalFat = ingredients.sumOf { (item, qty) -> item.fatG * qty }
        val ingredientSummary = ingredients.joinToString("; ") { (item, qty) ->
            val qtyStr = if (qty == qty.toLong().toDouble()) "${qty.toLong()}" else String.format(java.util.Locale.US, "%.1f", qty)
            "${qtyStr}x ${item.name}"
        }
        val syncId = newSyncId("rec")
        val saved = SavedFoodEntity(
            name = recipeName.trim().ifBlank { "Custom Recipe" },
            defaultServingSize = servingSize.trim().ifBlank { "1 recipe serving" },
            calories = totalCalories.coerceAtLeast(0),
            proteinG = (totalProtein * 10.0).roundToInt() / 10.0,
            carbsG = (totalCarbs * 10.0).roundToInt() / 10.0,
            fatG = (totalFat * 10.0).roundToInt() / 10.0,
            categoryHint = mealCategory,
            isIndianFood = true,
            isCustom = true,
            isSavedMeal = true,
            recipeIngredients = ingredientSummary,
            syncId = syncId
        )
        val id = db.foodDao().insertSavedFood(saved)
        if (canSyncCloud(profileId)) {
            runCloudSyncNonBlocking { firestoreSync?.pushSavedFood(saved, syncId) }
        }
        return saved.copy(id = id)
    }

    suspend fun deleteFoodEntry(profileId: String, id: Long, dateKey: String) {
        val existing = db.foodDao().getFoodEntryById(id)
        db.foodDao().deleteFoodEntry(id)
        if (existing != null && existing.syncId.isNotBlank() && canSyncCloud(profileId)) {
            runCloudSyncNonBlocking { firestoreSync?.deleteFoodEntryBySyncId(existing.syncId) }
        }
        // Eating food or deleting food NEVER deducts XP
        evaluateDailyNutritionQuests(profileId, dateKey, allowAward = false)
    }

    suspend fun saveCustomFood(food: SavedFoodEntity, profileId: String = "local_hunter") {
        val syncId = food.syncId.ifBlank { newSyncId("sf") }
        val updated = food.copy(isCustom = true, syncId = syncId)
        db.foodDao().insertSavedFood(updated)
        if (canSyncCloud(profileId)) {
            runCloudSyncNonBlocking { firestoreSync?.pushSavedFood(updated, syncId) }
        }
    }

    suspend fun saveStructuredMealPlan(profileId: String, entries: List<MealPlanEntryEntity>) {
        db.foodDao().deleteAllMealPlansForProfile(profileId)
        if (entries.isNotEmpty()) {
            db.foodDao().insertMealPlanEntries(entries.map { it.copy(profileId = profileId) })
        }
    }

    suspend fun addMealPlanItem(entry: MealPlanEntryEntity) {
        db.foodDao().insertMealPlanEntry(entry)
    }

    suspend fun deleteMealPlanItem(id: Long) {
        db.foodDao().deleteMealPlanEntry(id)
    }

    suspend fun addWater(profileId: String, amountMl: Int): LevelUpEvent? {
        val dateKey = FitnessCalculators.todayDateKey()
        val syncId = newSyncId("wat")
        val log = WaterLogEntity(
            profileId = profileId,
            dateKey = dateKey,
            amountMl = amountMl.coerceIn(50, 2000),
            syncId = syncId
        )
        db.waterDao().insertWater(log)
        if (canSyncCloud(profileId)) {
            runCloudSyncNonBlocking { firestoreSync?.pushWaterLog(log, syncId) }
        }
        val streakEvent = updateStreakIfNeeded(profileId, dateKey)
        return evaluateHydrationQuest(profileId, dateKey) ?: streakEvent
    }

    suspend fun addCustomExercise(
        name: String,
        category: String,
        targetMuscle: String,
        equipment: String,
        defaultSets: Int,
        defaultReps: Int,
        defaultRestSeconds: Int
    ) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        db.workoutDao().insertExerciseTemplate(
            ExerciseTemplateEntity(
                name = cleanName,
                category = category,
                targetMuscle = targetMuscle.trim().ifBlank { category },
                equipment = equipment.trim().ifBlank { "Bodyweight" },
                defaultSets = defaultSets.coerceIn(1, 10),
                defaultReps = defaultReps.coerceIn(1, 100),
                defaultRestSeconds = defaultRestSeconds.coerceIn(15, 300),
                isCustom = true
            )
        )
    }

    suspend fun createCustomRoutine(
        profileId: String,
        name: String,
        focusArea: String,
        estimatedMinutes: Int,
        difficulty: String,
        exercises: List<RoutineExerciseEntity>,
        isAiGenerated: Boolean = false
    ): Long {
        val syncId = newSyncId("rt")
        val routine = WorkoutRoutineEntity(
            profileId = profileId,
            name = name.trim().ifBlank { "Custom Routine" },
            focusArea = focusArea,
            estimatedMinutes = estimatedMinutes,
            difficulty = difficulty,
            isAiGenerated = isAiGenerated,
            syncId = syncId
        )
        val routineId = db.workoutDao().insertRoutine(routine)
        val savedExercises = exercises.mapIndexed { idx, ex -> ex.copy(routineId = routineId, sortOrder = idx) }
        db.workoutDao().insertRoutineExercises(savedExercises)
        if (canSyncCloud(profileId)) {
            runCloudSyncNonBlocking { firestoreSync?.pushRoutine(routine, savedExercises, syncId) }
        }
        return routineId
    }

    suspend fun saveAiWorkoutRoutine(profileId: String, generated: AiGeneratedWorkout): Long {
        val exercises = generated.exercises.mapIndexed { index, spec ->
            RoutineExerciseEntity(
                routineId = 0,
                exerciseName = spec.name,
                category = spec.category,
                targetMuscle = spec.targetMuscle,
                targetSets = spec.sets,
                targetReps = spec.reps,
                targetWeightKg = 0.0,
                restSeconds = spec.restSeconds,
                sortOrder = index
            )
        }
        return createCustomRoutine(
            profileId = profileId,
            name = generated.routineName,
            focusArea = generated.focusArea,
            estimatedMinutes = generated.estimatedMinutes,
            difficulty = generated.difficulty,
            exercises = exercises,
            isAiGenerated = true
        )
    }

    suspend fun deleteRoutine(routineId: Long) {
        db.workoutDao().deleteRoutineExercises(routineId)
        db.workoutDao().deleteRoutine(routineId)
    }

    suspend fun completeWorkoutSession(
        profileId: String,
        routineName: String,
        durationMinutes: Int,
        setLogs: List<ExerciseSetLogEntity>,
        intensity: String = "Moderate"
    ): LevelUpEvent? {
        return completeWorkoutSessionWithSummary(profileId, routineName, durationMinutes, setLogs, intensity).first
    }

    suspend fun completeWorkoutSessionWithSummary(
        profileId: String,
        routineName: String,
        durationMinutes: Int,
        setLogs: List<ExerciseSetLogEntity>,
        intensity: String = "Moderate"
    ): Pair<LevelUpEvent?, WorkoutCompletionSummary> {
        val dateKey = FitnessCalculators.todayDateKey()
        val profile = db.userProfileDao().getProfile(profileId)
        val weightKg = profile?.currentWeightKg ?: 70.0
        val safeDuration = durationMinutes.coerceAtLeast(1)
        val estimatedBurn = FitnessCalculators.estimateExerciseCalories(
            weightKg = weightKg,
            activityType = "Weight training",
            durationMinutes = durationMinutes.coerceAtLeast(5),
            intensity = intensity
        )

        var prsBroken = 0
        for (log in setLogs) {
            val existing = db.workoutDao().getExerciseByName(log.exerciseName)
            if (existing != null && log.weightKg > existing.personalRecordWeightKg && log.reps > 0) {
                db.workoutDao().updateExercisePr(log.exerciseName, log.weightKg, log.reps)
                prsBroken++
            }
        }

        val totalVolume = setLogs.sumOf { it.weightKg * it.reps }
        val sessSyncId = newSyncId("sess")
        val session = WorkoutSessionEntity(
            profileId = profileId,
            dateKey = dateKey,
            routineName = routineName,
            durationMinutes = safeDuration,
            totalSetsCompleted = setLogs.size,
            totalVolumeKg = totalVolume,
            estimatedCaloriesBurned = estimatedBurn,
            prsBrokenCount = prsBroken,
            syncId = sessSyncId
        )
        val sessionId = db.workoutDao().insertWorkoutSession(session)
        db.workoutDao().insertSetLogs(setLogs.map { it.copy(sessionId = sessionId, profileId = profileId, dateKey = dateKey) })

        val actSyncId = newSyncId("act")
        val activity = ActivityRecordEntity(
            profileId = profileId,
            dateKey = dateKey,
            activityType = "Weight training",
            durationMinutes = safeDuration,
            intensity = intensity,
            steps = 0,
            estimatedCaloriesBurned = estimatedBurn,
            notes = routineName,
            syncId = actSyncId
        )
        db.activityDao().insertActivity(activity)

        if (canSyncCloud(profileId)) {
            runCloudSyncNonBlocking {
                firestoreSync?.pushWorkoutSession(session, sessSyncId)
                firestoreSync?.pushActivity(activity, actSyncId)
            }
        }

        val xpConfig = prefs.preferencesFlow.first().xpConfig
        val streakEvent = updateStreakIfNeeded(profileId, dateKey)
        val firstWorkoutAch = unlockAchievement(profileId, "${profileId}_first_workout")
        val prAch = if (prsBroken > 0) {
            unlockAchievement(profileId, "${profileId}_pr_breaker")
        } else null

        val dailyEvent = updateQuestProgressAndAward(
            profileId = profileId,
            periodKey = dateKey,
            isWeekly = false,
            code = "DAILY_WORKOUT",
            newProgress = 1,
            xpActionKey = "workout_$dateKey",
            xpAmount = xpConfig.workoutReward,
            xpReason = "Completed workout: $routineName"
        )

        val weekKey = FitnessCalculators.currentWeekKey()
        val weekEvent = updateWeeklyWorkoutChallenges(profileId, weekKey, prsBroken, xpConfig.weeklyChallengeReward)
        val topEvent = weekEvent ?: dailyEvent ?: prAch ?: firstWorkoutAch ?: streakEvent

        val todayProt = db.foodDao().observeEntriesForDate(profileId, dateKey).first().sumOf { it.proteinG }
        val todayWater = db.waterDao().observeWaterForDate(profileId, dateKey).first().sumOf { it.amountMl }
        val protRem = ((profile?.proteinTargetG ?: 130) - todayProt.roundToInt()).coerceAtLeast(0)
        val waterRem = ((profile?.waterTargetMl ?: 2600) - todayWater).coerceAtLeast(0)
        val recovery = FitnessCalculators.generateRecoveryRecommendations(
            durationMinutes = safeDuration,
            intensity = intensity,
            prsBrokenCount = prsBroken,
            proteinRemainingG = protRem,
            waterRemainingMl = waterRem
        )
        val summary = WorkoutCompletionSummary(
            routineName = routineName,
            durationMinutes = safeDuration,
            totalSetsCompleted = setLogs.size,
            totalVolumeKg = totalVolume,
            estimatedCaloriesBurned = estimatedBurn,
            prsBrokenCount = prsBroken,
            recoveryRecommendations = recovery
        )
        return topEvent to summary
    }

    suspend fun logActivityRecord(
        profileId: String,
        activityType: String,
        durationMinutes: Int,
        intensity: String,
        steps: Int,
        notes: String
    ): LevelUpEvent? {
        val dateKey = FitnessCalculators.todayDateKey()
        val profile = db.userProfileDao().getProfile(profileId)
        val weightKg = profile?.currentWeightKg ?: 70.0
        val calories = FitnessCalculators.estimateExerciseCalories(weightKg, activityType, durationMinutes, intensity)
        val syncId = newSyncId("act")
        val record = ActivityRecordEntity(
            profileId = profileId,
            dateKey = dateKey,
            activityType = activityType,
            durationMinutes = durationMinutes,
            intensity = intensity,
            steps = steps,
            estimatedCaloriesBurned = calories,
            notes = notes,
            syncId = syncId
        )
        db.activityDao().insertActivity(record)
        if (canSyncCloud(profileId)) {
            runCloudSyncNonBlocking { firestoreSync?.pushActivity(record, syncId) }
        }

        val xpConfig = prefs.preferencesFlow.first().xpConfig
        val streakEvent = updateStreakIfNeeded(profileId, dateKey)

        val todayActivities = db.activityDao().observeActivitiesForDate(profileId, dateKey).first()
        val totalMinutesToday = todayActivities.sumOf { it.durationMinutes }
        val dailyEvent = updateQuestProgressAndAward(
            profileId = profileId,
            periodKey = dateKey,
            isWeekly = false,
            code = "DAILY_ACTIVITY",
            newProgress = totalMinutesToday,
            xpActionKey = "activity_$dateKey",
            xpAmount = 25,
            xpReason = "Daily active movement goal"
        )

        val weekKey = FitnessCalculators.currentWeekKey()
        val allActivities = db.activityDao().observeAllActivities(profileId).first()
        val weekMinutes = allActivities
            .filter { FitnessCalculators.weekKeyForDateKey(it.dateKey) == weekKey }
            .sumOf { it.durationMinutes }
        val weeklyEvent = updateQuestProgressAndAward(
            profileId = profileId,
            periodKey = weekKey,
            isWeekly = true,
            code = "WEEKLY_CARDIO_90",
            newProgress = weekMinutes,
            xpActionKey = "weekly_${weekKey}_cardio90",
            xpAmount = xpConfig.weeklyChallengeReward,
            xpReason = "Weekly Challenge: Stamina Gate (90+ min)"
        )
        return weeklyEvent ?: dailyEvent ?: streakEvent
    }

    suspend fun addBodyMeasurement(
        profileId: String,
        weightKg: Double,
        waistCm: Double?,
        chestCm: Double?,
        armCm: Double?,
        thighCm: Double?,
        notes: String
    ) {
        val dateKey = FitnessCalculators.todayDateKey()
        val profile = db.userProfileDao().getProfile(profileId)
        val heightCm = profile?.heightCm ?: 170.0
        val bmi = FitnessCalculators.calculateBmi(weightKg, heightCm)
        val syncId = newSyncId("meas")
        val measurement = BodyMeasurementEntity(
            profileId = profileId,
            dateKey = dateKey,
            weightKg = weightKg,
            bmi = bmi,
            waistCm = waistCm,
            chestCm = chestCm,
            armCm = armCm,
            thighCm = thighCm,
            notes = notes,
            syncId = syncId
        )
        db.bodyProgressDao().insertMeasurement(measurement)
        var updatedProfile: UserProfileEntity? = null
        if (profile != null) {
            val sex = BiologicalSex.entries.firstOrNull { it.name == profile.sex } ?: BiologicalSex.MALE
            val act = ActivityLevel.entries.firstOrNull { it.name == profile.activityLevel } ?: ActivityLevel.MODERATE
            val goal = FitnessGoal.entries.firstOrNull { it.name == profile.primaryGoal } ?: FitnessGoal.BUILD_MUSCLE_LOSE_FAT
            val newTargets = FitnessCalculators.calculateTargets(
                weightKg = weightKg,
                targetWeightKg = profile.targetWeightKg,
                heightCm = profile.heightCm,
                age = profile.age,
                sex = sex,
                activityLevel = act,
                goal = goal
            )
            updatedProfile = profile.copy(
                currentWeightKg = weightKg,
                bmr = newTargets.bmr,
                tdee = newTargets.tdee,
                calorieTarget = newTargets.calorieTarget,
                proteinTargetG = newTargets.proteinTargetG,
                carbTargetG = newTargets.carbTargetG,
                fatTargetG = newTargets.fatTargetG,
                waterTargetMl = newTargets.waterTargetMl
            )
            db.userProfileDao().upsertProfile(updatedProfile)
        }
        if (canSyncCloud(profileId)) {
            runCloudSyncNonBlocking {
                firestoreSync?.pushMeasurement(measurement, syncId)
                updatedProfile?.let { firestoreSync?.upsertProfile(it) }
            }
        }
    }

    suspend fun addProgressPhoto(
        profileId: String,
        uriString: String,
        poseTag: String,
        weightKg: Double,
        notes: String
    ) {
        db.bodyProgressDao().insertProgressPhoto(
            ProgressPhotoEntity(
                profileId = profileId,
                dateKey = FitnessCalculators.todayDateKey(),
                uriString = uriString,
                poseTag = poseTag,
                weightKg = weightKg,
                notes = notes
            )
        )
    }

    suspend fun saveChatMessage(
        profileId: String,
        channel: String,
        isUser: Boolean,
        message: String,
        isPlaceholder: Boolean = false
    ) {
        db.aiChatDao().insertMessage(
            AiChatMessageEntity(
                profileId = profileId,
                channel = channel,
                isUser = isUser,
                message = message,
                isPlaceholderResponse = isPlaceholder
            )
        )
    }

    suspend fun clearChatChannel(profileId: String, channel: String) {
        db.aiChatDao().clearChannel(profileId, channel)
    }

    private suspend fun evaluateDailyNutritionQuests(
        profileId: String,
        dateKey: String,
        allowAward: Boolean = true
    ): LevelUpEvent? {
        val entries = db.foodDao().observeEntriesForDate(profileId, dateKey).first()
        val profile = db.userProfileDao().getProfile(profileId) ?: return null
        val mealCount = entries.size
        val proteinConsumed = entries.sumOf { it.proteinG }
        val proteinPct = ((proteinConsumed / profile.proteinTargetG.coerceAtLeast(1)) * 100.0).toInt()
        val xpConfig = prefs.preferencesFlow.first().xpConfig

        var event: LevelUpEvent? = null
        if (allowAward) {
            event = updateQuestProgressAndAward(
                profileId = profileId,
                periodKey = dateKey,
                isWeekly = false,
                code = "DAILY_MEALS",
                newProgress = mealCount,
                xpActionKey = "meals_$dateKey",
                xpAmount = xpConfig.dailyMealsReward,
                xpReason = "Logged all daily meals (3+ entries)"
            )
            val proteinEvent = updateQuestProgressAndAward(
                profileId = profileId,
                periodKey = dateKey,
                isWeekly = false,
                code = "DAILY_PROTEIN",
                newProgress = proteinPct,
                xpActionKey = "protein_$dateKey",
                xpAmount = xpConfig.proteinTargetReward,
                xpReason = "Reached daily protein target"
            )
            if (proteinPct >= 100) {
                val protAch = unlockAchievement(profileId, "${profileId}_protein_master")
                if (protAch != null) event = protAch
            }
            if (proteinEvent != null) event = proteinEvent

            val weekKey = FitnessCalculators.currentWeekKey()
            val allEntries = db.foodDao().observeAllEntries(profileId).first()
            val distinctLoggedDays = allEntries
                .filter { FitnessCalculators.weekKeyForDateKey(it.dateKey) == weekKey }
                .map { it.dateKey }
                .distinct()
                .size
            val weeklyLogEvent = updateQuestProgressAndAward(
                profileId = profileId,
                periodKey = weekKey,
                isWeekly = true,
                code = "WEEKLY_LOGGING_5",
                newProgress = distinctLoggedDays,
                xpActionKey = "weekly_${weekKey}_logging5",
                xpAmount = xpConfig.weeklyChallengeReward,
                xpReason = "Weekly Challenge: Consistent Nutrition Logging"
            )
            if (weeklyLogEvent != null) event = weeklyLogEvent
        }
        return event
    }

    private suspend fun evaluateHydrationQuest(profileId: String, dateKey: String): LevelUpEvent? {
        val logs = db.waterDao().observeWaterForDate(profileId, dateKey).first()
        val profile = db.userProfileDao().getProfile(profileId) ?: return null
        val totalMl = logs.sumOf { it.amountMl }
        val pct = ((totalMl.toDouble() / profile.waterTargetMl.coerceAtLeast(1)) * 100.0).toInt()
        val xpConfig = prefs.preferencesFlow.first().xpConfig
        val achEvent = if (pct >= 100) {
            unlockAchievement(profileId, "${profileId}_hydration_hero")
        } else null
        return updateQuestProgressAndAward(
            profileId = profileId,
            periodKey = dateKey,
            isWeekly = false,
            code = "DAILY_WATER",
            newProgress = pct,
            xpActionKey = "water_$dateKey",
            xpAmount = xpConfig.hydrationReward,
            xpReason = "Completed daily hydration goal"
        ) ?: achEvent
    }

    private suspend fun updateWeeklyWorkoutChallenges(
        profileId: String,
        weekKey: String,
        prsBroken: Int,
        weeklyReward: Int
    ): LevelUpEvent? {
        val sessionsThisWeek = db.workoutDao().observeWorkoutSessions(profileId).first()
            .count { FitnessCalculators.weekKeyForDateKey(it.dateKey) == weekKey }
        var event = updateQuestProgressAndAward(
            profileId = profileId,
            periodKey = weekKey,
            isWeekly = true,
            code = "WEEKLY_WORKOUTS_3",
            newProgress = sessionsThisWeek,
            xpActionKey = "weekly_${weekKey}_workouts3",
            xpAmount = weeklyReward,
            xpReason = "Weekly Challenge: 3 Workouts Cleared"
        )
        if (prsBroken > 0) {
            val prEvent = updateQuestProgressAndAward(
                profileId = profileId,
                periodKey = weekKey,
                isWeekly = true,
                code = "WEEKLY_PR",
                newProgress = 1,
                xpActionKey = "weekly_${weekKey}_pr",
                xpAmount = weeklyReward,
                xpReason = "Weekly Challenge: Personal Record Broken"
            )
            if (prEvent != null) event = prEvent
        }
        return event
    }

    private suspend fun updateQuestProgressAndAward(
        profileId: String,
        periodKey: String,
        isWeekly: Boolean,
        code: String,
        newProgress: Int,
        xpActionKey: String,
        xpAmount: Int,
        xpReason: String
    ): LevelUpEvent? {
        val quests = db.rpgDao().getQuestsForPeriod(profileId, periodKey, isWeekly)
        val quest = quests.firstOrNull { it.code == code } ?: return null
        val clamped = newProgress.coerceAtMost(quest.targetValue)
        val nowCompleted = clamped >= quest.targetValue
        val updatedQuest = quest.copy(
            currentValue = clamped,
            isCompleted = nowCompleted,
            xpReward = xpAmount
        )
        if (updatedQuest != quest) {
            db.rpgDao().updateQuest(updatedQuest)
            if (canSyncCloud(profileId)) {
                runCloudSyncNonBlocking { firestoreSync?.pushQuest(updatedQuest) }
            }
        }
        return if (nowCompleted) {
            awardXpOnce(profileId, xpActionKey, xpAmount, xpReason)
        } else null
    }

    suspend fun awardXpOnce(
        profileId: String,
        actionKey: String,
        amount: Int,
        reason: String
    ): LevelUpEvent? {
        if (amount <= 0) return null
        val existingCount = db.rpgDao().countByActionKey(profileId, actionKey)
        if (existingCount > 0) return null // Prevent duplicate XP rewards!

        val profile = db.userProfileDao().getProfile(profileId) ?: return null
        val before = FitnessCalculators.calculateLevelProgress(profile.totalXp)
        val newTotalXp = profile.totalXp + amount
        val after = FitnessCalculators.calculateLevelProgress(newTotalXp)

        val tx = XpTransactionEntity(
            profileId = profileId,
            actionKey = actionKey,
            amount = amount,
            reason = reason,
            dateKey = FitnessCalculators.todayDateKey()
        )
        db.rpgDao().insertXpTransaction(tx)
        val updatedProfile = profile.copy(totalXp = newTotalXp)
        db.userProfileDao().upsertProfile(updatedProfile)

        if (canSyncCloud(profileId)) {
            runCloudSyncNonBlocking {
                firestoreSync?.pushXpTransaction(tx)
                firestoreSync?.upsertProfile(updatedProfile)
            }
        }

        if (after.level >= 5) unlockAchievement(profileId, "${profileId}_rank_d")
        if (after.level >= 10) unlockAchievement(profileId, "${profileId}_rank_c")

        return if (after.level > before.level || after.rank != before.rank) {
            LevelUpEvent(
                previousLevel = before.level,
                newLevel = after.level,
                previousRank = before.rank.title,
                newRank = after.rank.title,
                xpGained = amount,
                reason = reason
            )
        } else null
    }

    private suspend fun unlockAchievement(profileId: String, achievementId: String): LevelUpEvent? {
        val list = db.rpgDao().getAchievements(profileId)
        val target = list.firstOrNull { it.id == achievementId && !it.isUnlocked } ?: return null
        val unlocked = target.copy(isUnlocked = true, unlockedAt = System.currentTimeMillis())
        db.rpgDao().updateAchievement(unlocked)
        if (canSyncCloud(profileId)) {
            runCloudSyncNonBlocking { firestoreSync?.pushAchievement(unlocked) }
        }
        return awardXpOnce(
            profileId = profileId,
            actionKey = "ach_${achievementId}",
            amount = target.xpBonus,
            reason = "Achievement Unlocked: ${target.title}"
        )
    }

    private suspend fun updateStreakIfNeeded(profileId: String, dateKey: String): LevelUpEvent? {
        val profile = db.userProfileDao().getProfile(profileId) ?: return null
        if (profile.lastActiveDateKey == dateKey) return null
        val yesterday = FitnessCalculators.dateKeyDaysAgo(1)
        val newStreak = if (profile.lastActiveDateKey == yesterday) {
            profile.currentStreak + 1
        } else {
            1
        }
        val best = maxOf(profile.bestStreak, newStreak)
        val updated = profile.copy(
            currentStreak = newStreak,
            bestStreak = best,
            lastActiveDateKey = dateKey
        )
        db.userProfileDao().upsertProfile(updated)
        if (canSyncCloud(profileId)) {
            runCloudSyncNonBlocking { firestoreSync?.upsertProfile(updated) }
        }
        return if (newStreak >= 3) {
            unlockAchievement(profileId, "${profileId}_streak_3")
        } else null
    }

    suspend fun syncWithCloud(profileId: String = "local_hunter"): String {
        val syncRepo = firestoreSync ?: return "Cloud sync unavailable."
        val fbUser = safeFirebaseUser() ?: return "Sign in with Google first to sync."
        if (profileId == "demo_hunter") return "Demo Mode stays isolated and does not sync to cloud."

        val cloudBundle = syncRepo.pullAllUserData(profileId)
        val localProfile = db.userProfileDao().getProfile(profileId)
        val cloudProfile = cloudBundle?.profile

        // Merge profile without wiping existing local XP or user history
        val mergedProfile = when {
            localProfile != null && cloudProfile != null -> {
                localProfile.copy(
                    email = localProfile.email.ifBlank { cloudProfile.email.ifBlank { fbUser.email.orEmpty() } },
                    totalXp = maxOf(localProfile.totalXp, cloudProfile.totalXp),
                    currentStreak = maxOf(localProfile.currentStreak, cloudProfile.currentStreak),
                    bestStreak = maxOf(localProfile.bestStreak, cloudProfile.bestStreak)
                )
            }
            localProfile != null -> {
                localProfile.copy(email = localProfile.email.ifBlank { fbUser.email.orEmpty() })
            }
            cloudProfile != null -> {
                cloudProfile.copy(id = profileId, email = cloudProfile.email.ifBlank { fbUser.email.orEmpty() })
            }
            else -> null
        }

        if (mergedProfile != null) {
            db.userProfileDao().upsertProfile(mergedProfile)
            syncRepo.upsertProfile(mergedProfile)
            ensureProfileInitialized(profileId)
            prefs.setSessionState(
                isSignedIn = true,
                hasOnboarded = true,
                profileId = profileId,
                isDemoMode = false
            )
        }

        // Pull missing cloud records into Room (deduplicated by syncId / actionKey)
        if (cloudBundle != null) {
            for (food in cloudBundle.foods) {
                if (food.syncId.isNotBlank() && db.foodDao().countBySyncId(profileId, food.syncId) == 0) {
                    db.foodDao().insertFoodEntry(food.copy(id = 0L, profileId = profileId))
                }
            }
            for (sf in cloudBundle.savedFoods) {
                if (db.foodDao().countSavedFoodByName(sf.name) == 0) {
                    db.foodDao().insertSavedFood(sf.copy(id = 0L))
                }
            }
            for (w in cloudBundle.waters) {
                if (w.syncId.isNotBlank() && db.waterDao().countBySyncId(profileId, w.syncId) == 0) {
                    db.waterDao().insertWater(w.copy(id = 0L, profileId = profileId))
                }
            }
            for ((routine, exs) in cloudBundle.routines) {
                if (routine.syncId.isNotBlank() && db.workoutDao().countRoutineBySyncId(profileId, routine.syncId) == 0) {
                    val rid = db.workoutDao().insertRoutine(routine.copy(id = 0L, profileId = profileId))
                    db.workoutDao().insertRoutineExercises(exs.map { it.copy(id = 0L, routineId = rid) })
                }
            }
            for (sess in cloudBundle.sessions) {
                if (sess.syncId.isNotBlank() && db.workoutDao().countSessionBySyncId(profileId, sess.syncId) == 0) {
                    db.workoutDao().insertWorkoutSession(sess.copy(id = 0L, profileId = profileId))
                }
            }
            for (act in cloudBundle.activities) {
                if (act.syncId.isNotBlank() && db.activityDao().countBySyncId(profileId, act.syncId) == 0) {
                    db.activityDao().insertActivity(act.copy(id = 0L, profileId = profileId))
                }
            }
            for (meas in cloudBundle.measurements) {
                if (meas.syncId.isNotBlank() && db.bodyProgressDao().countBySyncId(profileId, meas.syncId) == 0) {
                    db.bodyProgressDao().insertMeasurement(meas.copy(id = 0L, profileId = profileId))
                }
            }
            for (tx in cloudBundle.xpTransactions) {
                if (db.rpgDao().countByActionKey(profileId, tx.actionKey) == 0) {
                    db.rpgDao().insertXpTransaction(tx.copy(id = 0L, profileId = profileId))
                }
            }
        }

        // Push local records (including upgraded v1 records with empty syncId)
        val cloudFoodIds = cloudBundle?.foods?.map { it.syncId }?.toSet().orEmpty()
        for (food in db.foodDao().observeAllEntries(profileId).first()) {
            val sid = food.syncId.ifBlank {
                val gen = FirestoreSyncMapper.sanitizeDocId("v1f_${food.id}_${food.createdAt}")
                db.foodDao().updateFoodEntry(food.copy(syncId = gen))
                gen
            }
            if (sid !in cloudFoodIds) {
                syncRepo.pushFoodEntry(food.copy(syncId = sid), sid)
            }
        }

        val cloudWaterIds = cloudBundle?.waters?.map { it.syncId }?.toSet().orEmpty()
        for (w in db.waterDao().getAllWater(profileId)) {
            val sid = w.syncId.ifBlank {
                val gen = FirestoreSyncMapper.sanitizeDocId("v1w_${w.id}_${w.createdAt}")
                db.waterDao().insertWater(w.copy(syncId = gen))
                gen
            }
            if (sid !in cloudWaterIds) {
                syncRepo.pushWaterLog(w.copy(syncId = sid), sid)
            }
        }

        val cloudRoutineIds = cloudBundle?.routines?.map { it.first.syncId }?.toSet().orEmpty()
        for (r in db.workoutDao().observeRoutines(profileId).first()) {
            val sid = r.syncId.ifBlank {
                val gen = FirestoreSyncMapper.sanitizeDocId("v1r_${r.id}_${r.createdAt}")
                db.workoutDao().insertRoutine(r.copy(syncId = gen))
                gen
            }
            if (sid !in cloudRoutineIds) {
                val exs = db.workoutDao().getRoutineExercises(r.id)
                syncRepo.pushRoutine(r.copy(syncId = sid), exs, sid)
            }
        }

        val cloudSessionIds = cloudBundle?.sessions?.map { it.syncId }?.toSet().orEmpty()
        for (s in db.workoutDao().observeWorkoutSessions(profileId).first()) {
            val sid = s.syncId.ifBlank {
                val gen = FirestoreSyncMapper.sanitizeDocId("v1s_${s.id}_${s.completedAt}")
                db.workoutDao().insertWorkoutSession(s.copy(syncId = gen))
                gen
            }
            if (sid !in cloudSessionIds) {
                syncRepo.pushWorkoutSession(s.copy(syncId = sid), sid)
            }
        }

        val cloudActivityIds = cloudBundle?.activities?.map { it.syncId }?.toSet().orEmpty()
        for (a in db.activityDao().observeAllActivities(profileId).first()) {
            val sid = a.syncId.ifBlank {
                val gen = FirestoreSyncMapper.sanitizeDocId("v1a_${a.id}_${a.createdAt}")
                db.activityDao().insertActivity(a.copy(syncId = gen))
                gen
            }
            if (sid !in cloudActivityIds) {
                syncRepo.pushActivity(a.copy(syncId = sid), sid)
            }
        }

        val cloudMeasIds = cloudBundle?.measurements?.map { it.syncId }?.toSet().orEmpty()
        for (m in db.bodyProgressDao().observeMeasurements(profileId).first()) {
            val sid = m.syncId.ifBlank {
                val gen = FirestoreSyncMapper.sanitizeDocId("v1m_${m.id}_${m.createdAt}")
                db.bodyProgressDao().insertMeasurement(m.copy(syncId = gen))
                gen
            }
            if (sid !in cloudMeasIds) {
                syncRepo.pushMeasurement(m.copy(syncId = sid), sid)
            }
        }

        val cloudXpKeys = cloudBundle?.xpTransactions?.map { it.actionKey }?.toSet().orEmpty()
        for (tx in db.rpgDao().observeXpHistory(profileId).first()) {
            if (tx.actionKey !in cloudXpKeys) {
                syncRepo.pushXpTransaction(tx)
            }
        }

        for (q in db.rpgDao().observeActiveQuests(profileId, FitnessCalculators.todayDateKey(), FitnessCalculators.currentWeekKey()).first()) {
            syncRepo.pushQuest(q)
        }
        for (a in db.rpgDao().getAchievements(profileId)) {
            syncRepo.pushAchievement(a)
        }

        val now = System.currentTimeMillis()
        prefs.setCloudAccountState(fbUser.uid, fbUser.email.orEmpty(), now)
        return "Cloud sync complete (${fbUser.email ?: fbUser.uid})."
    }

    /**
     * Activates isolated Demonstration Mode under a separate `demo_hunter` profile ID,
     * ensuring demo records never mix with the user's real `local_hunter` records.
     */
    suspend fun activateDemoMode() {
        val demoId = "demo_hunter"
        ensureStaticCatalogSeeded()
        clearProfileData(demoId)

        val today = FitnessCalculators.todayDateKey()
        val yesterday = FitnessCalculators.dateKeyDaysAgo(1)
        val twoDaysAgo = FitnessCalculators.dateKeyDaysAgo(2)

        val targets = FitnessCalculators.calculateTargets(
            weightKg = 73.5,
            targetWeightKg = 70.0,
            heightCm = 175.0,
            age = 25,
            sex = BiologicalSex.MALE,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoal.BUILD_MUSCLE_LOSE_FAT
        )

        db.userProfileDao().upsertProfile(
            UserProfileEntity(
                id = demoId,
                hunterName = "Arjun Sung (Demo)",
                email = "demo@hunterai.local",
                age = 25,
                sex = BiologicalSex.MALE.name,
                heightCm = 175.0,
                currentWeightKg = 73.5,
                targetWeightKg = 70.0,
                experienceLevel = ExperienceLevel.INTERMEDIATE.name,
                primaryGoal = FitnessGoal.BUILD_MUSCLE_LOSE_FAT.name,
                activityLevel = ActivityLevel.MODERATE.name,
                gymAvailable = true,
                trainingDaysPerWeek = 4,
                dietaryPreference = DietaryPreference.NON_VEGETARIAN.name,
                allergies = "",
                preferredUnits = UnitSystem.METRIC.name,
                bmr = targets.bmr,
                tdee = targets.tdee,
                calorieTarget = targets.calorieTarget,
                proteinTargetG = targets.proteinTargetG,
                carbTargetG = targets.carbTargetG,
                fatTargetG = targets.fatTargetG,
                waterTargetMl = targets.waterTargetMl,
                totalXp = 740,
                currentStreak = 4,
                bestStreak = 6,
                lastActiveDateKey = today,
                activeTitle = "Gate Striker",
                isDemoProfile = true
            )
        )

        ensureProfileInitialized(demoId)

        db.foodDao().insertFoodEntry(FoodEntryEntity(profileId = demoId, dateKey = today, foodName = "Idli (Steamed)", quantity = 3.0, servingSize = "3 pieces", mealCategory = "Breakfast", calories = 234, proteinG = 7.2, carbsG = 48.0, fatG = 1.2))
        db.foodDao().insertFoodEntry(FoodEntryEntity(profileId = demoId, dateKey = today, foodName = "Boiled Whole Eggs", quantity = 3.0, servingSize = "3 eggs", mealCategory = "Breakfast", calories = 234, proteinG = 18.9, carbsG = 1.6, fatG = 15.9))
        db.foodDao().insertFoodEntry(FoodEntryEntity(profileId = demoId, dateKey = today, foodName = "Grilled Chicken Breast", quantity = 1.0, servingSize = "150g cooked", mealCategory = "Lunch", calories = 248, proteinG = 46.5, carbsG = 0.0, fatG = 5.4))
        db.foodDao().insertFoodEntry(FoodEntryEntity(profileId = demoId, dateKey = today, foodName = "Steamed Rice & Toor Dal", quantity = 1.0, servingSize = "1 bowl + 1 katori", mealCategory = "Lunch", calories = 360, proteinG = 11.8, carbsG = 64.5, fatG = 5.4))
        db.foodDao().insertFoodEntry(FoodEntryEntity(profileId = demoId, dateKey = today, foodName = "Whey Protein Shake", quantity = 1.0, servingSize = "1 scoop", mealCategory = "Evening snack", calories = 124, proteinG = 24.0, carbsG = 3.2, fatG = 1.6))

        db.waterDao().insertWater(WaterLogEntity(profileId = demoId, dateKey = today, amountMl = 1750))

        db.workoutDao().insertWorkoutSession(WorkoutSessionEntity(profileId = demoId, dateKey = today, routineName = "Shadow Upper Strike", durationMinutes = 48, totalSetsCompleted = 17, totalVolumeKg = 4820.0, estimatedCaloriesBurned = 290, prsBrokenCount = 1))
        db.workoutDao().insertWorkoutSession(WorkoutSessionEntity(profileId = demoId, dateKey = twoDaysAgo, routineName = "Monarch Lower & Core", durationMinutes = 45, totalSetsCompleted = 13, totalVolumeKg = 5100.0, estimatedCaloriesBurned = 310, prsBrokenCount = 0))

        db.activityDao().insertActivity(ActivityRecordEntity(profileId = demoId, dateKey = today, activityType = "Weight training", durationMinutes = 48, intensity = "Moderate", steps = 6400, estimatedCaloriesBurned = 290, notes = "Shadow Upper Strike"))
        db.activityDao().insertActivity(ActivityRecordEntity(profileId = demoId, dateKey = yesterday, activityType = "Walking", durationMinutes = 35, intensity = "Moderate", steps = 8200, estimatedCaloriesBurned = 155, notes = "Evening brisk walk"))

        db.bodyProgressDao().insertMeasurement(BodyMeasurementEntity(profileId = demoId, dateKey = FitnessCalculators.dateKeyDaysAgo(14), weightKg = 75.2, bmi = 24.6, waistCm = 84.0, chestCm = 98.0, armCm = 35.0, thighCm = 55.0))
        db.bodyProgressDao().insertMeasurement(BodyMeasurementEntity(profileId = demoId, dateKey = FitnessCalculators.dateKeyDaysAgo(7), weightKg = 74.3, bmi = 24.3, waistCm = 83.2, chestCm = 98.5, armCm = 35.3, thighCm = 55.2))
        db.bodyProgressDao().insertMeasurement(BodyMeasurementEntity(profileId = demoId, dateKey = today, weightKg = 73.5, bmi = 24.0, waistCm = 82.4, chestCm = 99.0, armCm = 35.6, thighCm = 55.5))

        db.rpgDao().insertXpTransaction(XpTransactionEntity(profileId = demoId, actionKey = "demo_1", amount = 50, reason = "Completed Shadow Upper Strike", dateKey = today))
        db.rpgDao().insertXpTransaction(XpTransactionEntity(profileId = demoId, actionKey = "demo_2", amount = 20, reason = "Logged all daily meals", dateKey = today))

        prefs.setSessionState(isSignedIn = true, hasOnboarded = true, profileId = demoId, isDemoMode = true)
    }

    suspend fun exitDemoMode(): Boolean {
        val realProfile = db.userProfileDao().getProfile("local_hunter")
        prefs.setSessionState(
            isSignedIn = realProfile != null,
            hasOnboarded = realProfile != null,
            profileId = "local_hunter",
            isDemoMode = false
        )
        return realProfile != null
    }

    suspend fun exportProfileJson(profileId: String): String {
        val profile = db.userProfileDao().getProfile(profileId)
        val foods = db.foodDao().observeAllEntries(profileId).first()
        val workouts = db.workoutDao().observeWorkoutSessions(profileId).first()
        val measurements = db.bodyProgressDao().observeMeasurements(profileId).first()
        val xp = db.rpgDao().observeXpHistory(profileId).first()

        return JSONObject().apply {
            put("app", "HUNTER AI")
            put("version", "2.0")
            put("exportedAt", System.currentTimeMillis())
            put("profile", JSONObject().apply {
                put("hunterName", profile?.hunterName ?: "")
                put("age", profile?.age ?: 0)
                put("heightCm", profile?.heightCm ?: 0.0)
                put("currentWeightKg", profile?.currentWeightKg ?: 0.0)
                put("calorieTarget", profile?.calorieTarget ?: 0)
                put("totalXp", profile?.totalXp ?: 0)
            })
            put("foodEntriesCount", foods.size)
            put("foodEntries", JSONArray(foods.map {
                JSONObject().apply {
                    put("date", it.dateKey)
                    put("name", it.foodName)
                    put("meal", it.mealCategory)
                    put("calories", it.calories)
                    put("proteinG", it.proteinG)
                    put("carbsG", it.carbsG)
                    put("fatG", it.fatG)
                }
            }))
            put("workoutsCount", workouts.size)
            put("measurementsCount", measurements.size)
            put("xpTransactionsCount", xp.size)
        }.toString(2)
    }

    suspend fun clearProfileData(profileId: String) {
        db.foodDao().deleteAllEntriesForProfile(profileId)
        db.foodDao().deleteAllMealPlansForProfile(profileId)
        db.waterDao().deleteAllForProfile(profileId)
        db.workoutDao().deleteAllRoutinesForProfile(profileId)
        db.workoutDao().deleteAllSessionsForProfile(profileId)
        db.workoutDao().deleteAllSetLogsForProfile(profileId)
        db.activityDao().deleteAllForProfile(profileId)
        db.bodyProgressDao().deleteAllMeasurementsForProfile(profileId)
        db.bodyProgressDao().deleteAllPhotosForProfile(profileId)
        db.rpgDao().deleteAllXpForProfile(profileId)
        db.rpgDao().deleteAllQuestsForProfile(profileId)
        db.rpgDao().deleteAllAchievementsForProfile(profileId)
        db.aiChatDao().deleteAllForProfile(profileId)
        db.userProfileDao().deleteProfile(profileId)
    }

    suspend fun deleteAccountAndAllLocalData(profileId: String) {
        deleteAccountAndAllData(profileId, deleteCloudToo = false)
    }

    suspend fun deleteAccountAndAllData(profileId: String, deleteCloudToo: Boolean) {
        if (deleteCloudToo && canSyncCloud(profileId)) {
            runCloudSyncNonBlocking { firestoreSync?.deleteAllUserCloudData() }
        }
        clearProfileData(profileId)
        prefs.clearAllPreferences()
    }
}
