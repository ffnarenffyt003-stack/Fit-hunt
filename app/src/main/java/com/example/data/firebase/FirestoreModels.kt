package com.example.data.firebase

import androidx.annotation.Keep
import com.example.data.local.AchievementEntity
import com.example.data.local.ActivityRecordEntity
import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.FoodEntryEntity
import com.example.data.local.QuestEntity
import com.example.data.local.RoutineExerciseEntity
import com.example.data.local.SavedFoodEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WaterLogEntity
import com.example.data.local.WorkoutRoutineEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.XpTransactionEntity
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val hunterName: String = "",
    val email: String? = null,
    val age: Int = 24,
    val sex: String = "MALE",
    val heightCm: Double = 174.0,
    val currentWeightKg: Double = 74.0,
    val targetWeightKg: Double = 70.0,
    val experienceLevel: String = "BEGINNER",
    val primaryGoal: String = "BUILD_MUSCLE_LOSE_FAT",
    val activityLevel: String = "MODERATE",
    val gymAvailable: Boolean = true,
    val trainingDaysPerWeek: Int = 4,
    val dietaryPreference: String = "NON_VEGETARIAN",
    val allergies: String? = null,
    val preferredUnits: String = "METRIC",
    val bmr: Int = 1700,
    val tdee: Int = 2500,
    val calorieTarget: Int = 2350,
    val proteinTargetG: Int = 135,
    val carbTargetG: Int = 280,
    val fatTargetG: Int = 65,
    val waterTargetMl: Int = 2600,
    val totalXp: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastActiveDateKey: String = "",
    val activeTitle: String = "Awakened Initiate",
    val avatarIndex: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = buildMap {
        put("userId", uid)
        put("hunterName", hunterName.trim().ifBlank { "Shadow Hunter" }.take(40))
        if (!email.isNullOrBlank()) put("email", email.trim().take(120))
        put("age", age.coerceIn(13, 95))
        put("sex", sex)
        put("heightCm", heightCm.coerceIn(110.0, 240.0))
        put("currentWeightKg", currentWeightKg.coerceIn(30.0, 250.0))
        put("targetWeightKg", targetWeightKg.coerceIn(30.0, 250.0))
        put("experienceLevel", experienceLevel)
        put("primaryGoal", primaryGoal)
        put("activityLevel", activityLevel)
        put("gymAvailable", gymAvailable)
        put("trainingDaysPerWeek", trainingDaysPerWeek.coerceIn(1, 7))
        put("dietaryPreference", dietaryPreference)
        if (!allergies.isNullOrBlank()) put("allergies", allergies.trim().take(200))
        put("preferredUnits", preferredUnits)
        put("bmr", bmr.coerceIn(800, 5000))
        put("tdee", tdee.coerceIn(1000, 7500))
        put("calorieTarget", calorieTarget.coerceIn(1200, 6000))
        put("proteinTargetG", proteinTargetG.coerceIn(40, 400))
        put("carbTargetG", carbTargetG.coerceIn(30, 700))
        put("fatTargetG", fatTargetG.coerceIn(20, 250))
        put("waterTargetMl", waterTargetMl.coerceIn(1000, 7000))
        put("totalXp", totalXp.coerceIn(0, 10_000_000))
        put("currentStreak", currentStreak.coerceIn(0, 36_500))
        put("bestStreak", bestStreak.coerceIn(0, 36_500))
        put("lastActiveDateKey", lastActiveDateKey.take(20))
        put("activeTitle", activeTitle.ifBlank { "Awakened Initiate" }.take(60))
        put("avatarIndex", avatarIndex.coerceIn(0, 20))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun toUpdateMap(): Map<String, Any> = buildMap {
        put("hunterName", hunterName.trim().ifBlank { "Shadow Hunter" }.take(40))
        if (!email.isNullOrBlank()) put("email", email.trim().take(120))
        put("age", age.coerceIn(13, 95))
        put("sex", sex)
        put("heightCm", heightCm.coerceIn(110.0, 240.0))
        put("currentWeightKg", currentWeightKg.coerceIn(30.0, 250.0))
        put("targetWeightKg", targetWeightKg.coerceIn(30.0, 250.0))
        put("experienceLevel", experienceLevel)
        put("primaryGoal", primaryGoal)
        put("activityLevel", activityLevel)
        put("gymAvailable", gymAvailable)
        put("trainingDaysPerWeek", trainingDaysPerWeek.coerceIn(1, 7))
        put("dietaryPreference", dietaryPreference)
        if (!allergies.isNullOrBlank()) put("allergies", allergies.trim().take(200))
        put("preferredUnits", preferredUnits)
        put("bmr", bmr.coerceIn(800, 5000))
        put("tdee", tdee.coerceIn(1000, 7500))
        put("calorieTarget", calorieTarget.coerceIn(1200, 6000))
        put("proteinTargetG", proteinTargetG.coerceIn(40, 400))
        put("carbTargetG", carbTargetG.coerceIn(30, 700))
        put("fatTargetG", fatTargetG.coerceIn(20, 250))
        put("waterTargetMl", waterTargetMl.coerceIn(1000, 7000))
        put("totalXp", totalXp.coerceIn(0, 10_000_000))
        put("currentStreak", currentStreak.coerceIn(0, 36_500))
        put("bestStreak", bestStreak.coerceIn(0, 36_500))
        put("lastActiveDateKey", lastActiveDateKey.take(20))
        put("activeTitle", activeTitle.ifBlank { "Awakened Initiate" }.take(60))
        put("avatarIndex", avatarIndex.coerceIn(0, 20))
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun toRoomEntity(localProfileId: String): UserProfileEntity = UserProfileEntity(
        id = localProfileId,
        hunterName = hunterName.ifBlank { "Shadow Hunter" },
        email = email.orEmpty(),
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
        allergies = allergies.orEmpty(),
        preferredUnits = preferredUnits,
        bmr = bmr,
        tdee = tdee,
        calorieTarget = calorieTarget,
        proteinTargetG = proteinTargetG,
        carbTargetG = carbTargetG,
        fatTargetG = fatTargetG,
        waterTargetMl = waterTargetMl,
        totalXp = totalXp,
        currentStreak = currentStreak,
        bestStreak = bestStreak,
        lastActiveDateKey = lastActiveDateKey,
        activeTitle = activeTitle,
        avatarIndex = avatarIndex,
        isDemoProfile = false
    )

    companion object {
        fun fromRoom(entity: UserProfileEntity, uid: String): FirestoreUserProfile = FirestoreUserProfile(
            userId = uid,
            hunterName = entity.hunterName,
            email = entity.email.takeIf { it.isNotBlank() },
            age = entity.age,
            sex = entity.sex,
            heightCm = entity.heightCm,
            currentWeightKg = entity.currentWeightKg,
            targetWeightKg = entity.targetWeightKg,
            experienceLevel = entity.experienceLevel,
            primaryGoal = entity.primaryGoal,
            activityLevel = entity.activityLevel,
            gymAvailable = entity.gymAvailable,
            trainingDaysPerWeek = entity.trainingDaysPerWeek,
            dietaryPreference = entity.dietaryPreference,
            allergies = entity.allergies.takeIf { it.isNotBlank() },
            preferredUnits = entity.preferredUnits,
            bmr = entity.bmr,
            tdee = entity.tdee,
            calorieTarget = entity.calorieTarget,
            proteinTargetG = entity.proteinTargetG,
            carbTargetG = entity.carbTargetG,
            fatTargetG = entity.fatTargetG,
            waterTargetMl = entity.waterTargetMl,
            totalXp = entity.totalXp,
            currentStreak = entity.currentStreak,
            bestStreak = entity.bestStreak,
            lastActiveDateKey = entity.lastActiveDateKey,
            activeTitle = entity.activeTitle,
            avatarIndex = entity.avatarIndex
        )
    }
}

object FirestoreSyncMapper {

    fun sanitizeDocId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        return cleaned.take(128).ifBlank { "doc_${System.currentTimeMillis()}" }
    }

    fun foodCreateMap(uid: String, syncId: String, entry: FoodEntryEntity): Map<String, Any> = buildMap {
        put("userId", uid)
        put("syncId", sanitizeDocId(syncId))
        put("dateKey", entry.dateKey.take(20))
        put("foodName", entry.foodName.trim().ifBlank { "Food" }.take(120))
        put("quantity", entry.quantity.coerceIn(0.1, 100.0))
        put("servingSize", entry.servingSize.trim().ifBlank { "1 serving" }.take(80))
        put("mealCategory", entry.mealCategory.trim().ifBlank { "Other" }.take(40))
        put("calories", entry.calories.coerceIn(0, 10000))
        put("proteinG", entry.proteinG.coerceIn(0.0, 500.0))
        put("carbsG", entry.carbsG.coerceIn(0.0, 1000.0))
        put("fatG", entry.fatG.coerceIn(0.0, 500.0))
        if (entry.notes.isNotBlank()) put("notes", entry.notes.trim().take(300))
        put("aiEstimate", entry.isAiEstimate)
        if (entry.confidenceLabel.isNotBlank()) put("confidenceLabel", entry.confidenceLabel.trim().take(80))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun foodFromMap(data: Map<String, Any?>, profileId: String): FoodEntryEntity {
        return FoodEntryEntity(
            profileId = profileId,
            syncId = (data["syncId"] as? String).orEmpty(),
            dateKey = (data["dateKey"] as? String).orEmpty(),
            foodName = (data["foodName"] as? String).orEmpty(),
            quantity = (data["quantity"] as? Number)?.toDouble() ?: 1.0,
            servingSize = (data["servingSize"] as? String).orEmpty(),
            mealCategory = (data["mealCategory"] as? String) ?: "Other",
            calories = (data["calories"] as? Number)?.toInt() ?: 0,
            proteinG = (data["proteinG"] as? Number)?.toDouble() ?: 0.0,
            carbsG = (data["carbsG"] as? Number)?.toDouble() ?: 0.0,
            fatG = (data["fatG"] as? Number)?.toDouble() ?: 0.0,
            notes = (data["notes"] as? String).orEmpty(),
            isAiEstimate = (data["aiEstimate"] as? Boolean) ?: false,
            confidenceLabel = (data["confidenceLabel"] as? String).orEmpty(),
            photoUri = ""
        )
    }

    fun savedFoodCreateMap(uid: String, syncId: String, food: SavedFoodEntity): Map<String, Any> = buildMap {
        put("userId", uid)
        put("syncId", sanitizeDocId(syncId))
        put("name", food.name.trim().ifBlank { "Custom Food" }.take(120))
        put("defaultServingSize", food.defaultServingSize.trim().ifBlank { "1 serving" }.take(80))
        put("calories", food.calories.coerceIn(0, 10000))
        put("proteinG", food.proteinG.coerceIn(0.0, 500.0))
        put("carbsG", food.carbsG.coerceIn(0.0, 1000.0))
        put("fatG", food.fatG.coerceIn(0.0, 500.0))
        put("categoryHint", food.categoryHint.trim().ifBlank { "Other" }.take(40))
        put("indianFood", food.isIndianFood)
        put("customFood", food.isCustom)
        put("savedMeal", food.isSavedMeal)
        if (food.recipeIngredients.isNotBlank()) put("recipeIngredients", food.recipeIngredients.take(1000))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun waterCreateMap(uid: String, syncId: String, water: WaterLogEntity): Map<String, Any> = buildMap {
        put("userId", uid)
        put("syncId", sanitizeDocId(syncId))
        put("dateKey", water.dateKey.take(20))
        put("amountMl", water.amountMl.coerceIn(50, 2500))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun routineCreateMap(
        uid: String,
        syncId: String,
        routine: WorkoutRoutineEntity,
        exercises: List<RoutineExerciseEntity>
    ): Map<String, Any> = buildMap {
        put("userId", uid)
        put("syncId", sanitizeDocId(syncId))
        put("name", routine.name.trim().ifBlank { "Routine" }.take(100))
        put("focusArea", routine.focusArea.trim().ifBlank { "Full Body" }.take(80))
        put("estimatedMinutes", routine.estimatedMinutes.coerceIn(5, 240))
        put("difficulty", routine.difficulty.trim().ifBlank { "Intermediate" }.take(40))
        put("aiGenerated", routine.isAiGenerated)
        put("exercises", exercises.take(25).map { ex ->
            mapOf(
                "exerciseName" to ex.exerciseName.take(80),
                "category" to ex.category.take(40),
                "targetMuscle" to ex.targetMuscle.take(60),
                "targetSets" to ex.targetSets.coerceIn(1, 20),
                "targetReps" to ex.targetReps.coerceIn(1, 200),
                "targetWeightKg" to ex.targetWeightKg.coerceIn(0.0, 1000.0),
                "restSeconds" to ex.restSeconds.coerceIn(10, 600),
                "sortOrder" to ex.sortOrder
            )
        })
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun sessionCreateMap(uid: String, syncId: String, session: WorkoutSessionEntity): Map<String, Any> = buildMap {
        put("userId", uid)
        put("syncId", sanitizeDocId(syncId))
        put("dateKey", session.dateKey.take(20))
        put("routineName", session.routineName.trim().ifBlank { "Training" }.take(100))
        put("durationMinutes", session.durationMinutes.coerceIn(1, 360))
        put("totalSetsCompleted", session.totalSetsCompleted.coerceIn(0, 200))
        put("totalVolumeKg", session.totalVolumeKg.coerceIn(0.0, 500_000.0))
        put("estimatedCaloriesBurned", session.estimatedCaloriesBurned.coerceIn(0, 5000))
        put("prsBrokenCount", session.prsBrokenCount.coerceIn(0, 50))
        if (session.notes.isNotBlank()) put("notes", session.notes.trim().take(300))
        put("completedAtMs", session.completedAt.coerceAtLeast(1L))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun activityCreateMap(uid: String, syncId: String, activity: ActivityRecordEntity): Map<String, Any> = buildMap {
        put("userId", uid)
        put("syncId", sanitizeDocId(syncId))
        put("dateKey", activity.dateKey.take(20))
        put("activityType", activity.activityType.trim().ifBlank { "Walking" }.take(60))
        put("durationMinutes", activity.durationMinutes.coerceIn(1, 360))
        put("intensity", activity.intensity.trim().ifBlank { "Moderate" }.take(30))
        put("steps", activity.steps.coerceIn(0, 150_000))
        put("estimatedCaloriesBurned", activity.estimatedCaloriesBurned.coerceIn(0, 5000))
        if (activity.notes.isNotBlank()) put("notes", activity.notes.trim().take(300))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun measurementCreateMap(uid: String, syncId: String, m: BodyMeasurementEntity): Map<String, Any> = buildMap {
        put("userId", uid)
        put("syncId", sanitizeDocId(syncId))
        put("dateKey", m.dateKey.take(20))
        put("weightKg", m.weightKg.coerceIn(30.0, 250.0))
        put("bmi", m.bmi.coerceIn(10.0, 80.0))
        m.waistCm?.takeIf { it in 40.0..200.0 }?.let { put("waistCm", it) }
        m.chestCm?.takeIf { it in 50.0..200.0 }?.let { put("chestCm", it) }
        m.armCm?.takeIf { it in 15.0..80.0 }?.let { put("armCm", it) }
        m.thighCm?.takeIf { it in 30.0..120.0 }?.let { put("thighCm", it) }
        if (m.notes.isNotBlank()) put("notes", m.notes.trim().take(300))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun xpCreateMap(uid: String, tx: XpTransactionEntity): Map<String, Any> = buildMap {
        put("userId", uid)
        put("actionKey", sanitizeDocId(tx.actionKey))
        put("amount", tx.amount.coerceIn(1, 2000))
        put("reason", tx.reason.trim().ifBlank { "Quest reward" }.take(160))
        put("dateKey", tx.dateKey.take(20))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun questCreateMap(uid: String, quest: QuestEntity): Map<String, Any> = buildMap {
        put("userId", uid)
        put("periodKey", quest.periodKey.take(20))
        put("code", quest.code.take(60))
        put("title", quest.title.take(100))
        put("description", quest.description.take(250))
        put("difficulty", quest.difficulty.take(20))
        put("xpReward", quest.xpReward.coerceIn(0, 2000))
        put("targetValue", quest.targetValue.coerceIn(1, 100_000))
        put("currentValue", quest.currentValue.coerceIn(0, 100_000))
        put("completed", quest.isCompleted)
        put("weekly", quest.isWeekly)
        put("expiresAtLabel", quest.expiresAtLabel.take(60))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun questUpdateMap(quest: QuestEntity): Map<String, Any> = mapOf(
        "xpReward" to quest.xpReward.coerceIn(0, 2000),
        "currentValue" to quest.currentValue.coerceIn(0, 100_000),
        "completed" to quest.isCompleted,
        "expiresAtLabel" to quest.expiresAtLabel.take(60),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun achievementCreateMap(uid: String, ach: AchievementEntity): Map<String, Any> = buildMap {
        put("userId", uid)
        put("achievementCode", sanitizeDocId(ach.id.substringAfter("${ach.profileId}_", ach.id)))
        put("title", ach.title.take(80))
        put("description", ach.description.take(200))
        put("titleReward", ach.titleReward.take(60))
        put("xpBonus", ach.xpBonus.coerceIn(0, 2000))
        put("unlocked", ach.isUnlocked)
        ach.unlockedAt?.let { put("unlockedAtMs", it.coerceAtLeast(0L)) }
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun achievementUpdateMap(ach: AchievementEntity): Map<String, Any> = buildMap {
        put("unlocked", ach.isUnlocked)
        ach.unlockedAt?.let { put("unlockedAtMs", it.coerceAtLeast(0L)) }
        put("updatedAt", FieldValue.serverTimestamp())
    }
}
