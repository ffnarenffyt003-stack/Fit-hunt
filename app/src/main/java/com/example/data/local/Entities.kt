package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String = "local_hunter",
    val hunterName: String = "Shadow Initiate",
    val email: String = "",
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
    val allergies: String = "",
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
    val isDemoProfile: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "food_entries")
data class FoodEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String = "local_hunter",
    val dateKey: String,
    val foodName: String,
    val quantity: Double = 1.0,
    val servingSize: String,
    val mealCategory: String, // Breakfast, Lunch, Dinner, Morning snack, Evening snack, Other
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val notes: String = "",
    val isAiEstimate: Boolean = false,
    val confidenceLabel: String = "",
    val photoUri: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "")
    val syncId: String = ""
)

@Entity(tableName = "saved_foods")
data class SavedFoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val defaultServingSize: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val categoryHint: String = "Other",
    val isIndianFood: Boolean = true,
    val isCustom: Boolean = false,
    val isSavedMeal: Boolean = false,
    @ColumnInfo(defaultValue = "")
    val recipeIngredients: String = "",
    @ColumnInfo(defaultValue = "")
    val syncId: String = ""
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String = "local_hunter",
    val dateKey: String,
    val amountMl: Int,
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "")
    val syncId: String = ""
)

@Entity(tableName = "exercise_templates")
data class ExerciseTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String, // Chest, Back, Shoulders, Biceps, Triceps, Legs, Abs, Full body, Cardio
    val targetMuscle: String,
    val equipment: String,
    val defaultSets: Int = 3,
    val defaultReps: Int = 10,
    val defaultRestSeconds: Int = 75,
    val alternatives: String = "",
    val personalRecordWeightKg: Double = 0.0,
    val personalRecordReps: Int = 0,
    val isCustom: Boolean = false
)

@Entity(tableName = "workout_routines")
data class WorkoutRoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String = "local_hunter",
    val name: String,
    val focusArea: String,
    val estimatedMinutes: Int,
    val difficulty: String,
    val isAiGenerated: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "")
    val syncId: String = ""
)

@Entity(tableName = "routine_exercises")
data class RoutineExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long,
    val exerciseName: String,
    val category: String,
    val targetMuscle: String,
    val targetSets: Int,
    val targetReps: Int,
    val targetWeightKg: Double = 0.0,
    val restSeconds: Int = 75,
    val sortOrder: Int = 0
)

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String = "local_hunter",
    val dateKey: String,
    val routineName: String,
    val durationMinutes: Int,
    val totalSetsCompleted: Int,
    val totalVolumeKg: Double,
    val estimatedCaloriesBurned: Int,
    val prsBrokenCount: Int = 0,
    val notes: String = "",
    val completedAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "")
    val syncId: String = ""
)

@Entity(tableName = "exercise_set_logs")
data class ExerciseSetLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val profileId: String = "local_hunter",
    val dateKey: String,
    val exerciseName: String,
    val setNumber: Int,
    val reps: Int,
    val weightKg: Double,
    val restSeconds: Int
)

@Entity(tableName = "activity_records")
data class ActivityRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String = "local_hunter",
    val dateKey: String,
    val activityType: String, // Weight training, Walking, Running, Cycling, Cardio, Custom
    val durationMinutes: Int,
    val intensity: String, // Light, Moderate, High
    val steps: Int = 0,
    val estimatedCaloriesBurned: Int,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "")
    val syncId: String = ""
)

@Entity(tableName = "body_measurements")
data class BodyMeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String = "local_hunter",
    val dateKey: String,
    val weightKg: Double,
    val bmi: Double,
    val waistCm: Double? = null,
    val chestCm: Double? = null,
    val armCm: Double? = null,
    val thighCm: Double? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "")
    val syncId: String = ""
)

@Entity(tableName = "progress_photos")
data class ProgressPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String = "local_hunter",
    val dateKey: String,
    val uriString: String,
    val poseTag: String = "Front", // Front, Side, Back
    val weightKg: Double = 0.0,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "xp_transactions")
data class XpTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String = "local_hunter",
    val actionKey: String, // Unique per profileId + actionKey to prevent duplicate XP
    val amount: Int,
    val reason: String,
    val dateKey: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quests")
data class QuestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String = "local_hunter",
    val periodKey: String, // yyyy-MM-dd or yyyy-Www
    val code: String,
    val title: String,
    val description: String,
    val difficulty: String, // E-Rank, D-Rank, C-Rank, B-Rank, A-Rank, Boss
    val xpReward: Int,
    val targetValue: Int,
    val currentValue: Int = 0,
    val isCompleted: Boolean = false,
    val isWeekly: Boolean = false,
    val expiresAtLabel: String = ""
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val profileId: String = "local_hunter",
    val title: String,
    val description: String,
    val titleReward: String,
    val xpBonus: Int,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long? = null
)

@Entity(tableName = "ai_chat_messages")
data class AiChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String = "local_hunter",
    val channel: String, // HUNTER or DIETITIAN
    val isUser: Boolean,
    val message: String,
    val isPlaceholderResponse: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "meal_plans")
data class MealPlanEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String = "local_hunter",
    val dayOfWeek: String, // Mon, Tue, Wed, Thu, Fri, Sat, Sun
    val mealCategory: String, // Breakfast, Lunch, Evening snack, Dinner
    val foodName: String,
    val servingSize: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val isCompleted: Boolean = false
)
