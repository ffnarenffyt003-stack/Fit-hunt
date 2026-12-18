package com.example.data.ai

import android.graphics.Bitmap
import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.FoodEntryEntity
import com.example.data.local.MealPlanEntryEntity
import com.example.data.local.QuestEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WorkoutSessionEntity
import kotlinx.coroutines.flow.Flow

data class RecognizedFoodItem(
    val name: String,
    val estimatedServing: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val confidenceLabel: String,
    val portionUncertaintyNote: String
)

data class FoodPhotoAnalysisResult(
    val items: List<RecognizedFoodItem>,
    val overallConfidence: String,
    val disclaimer: String,
    val isPlaceholder: Boolean = false
)

data class AiGeneratedWorkout(
    val routineName: String,
    val focusArea: String,
    val estimatedMinutes: Int,
    val difficulty: String,
    val exercises: List<AiWorkoutExerciseSpec>,
    val progressiveOverloadTip: String,
    val isPlaceholder: Boolean = false
)

data class AiWorkoutExerciseSpec(
    val name: String,
    val category: String,
    val targetMuscle: String,
    val sets: Int,
    val reps: Int,
    val restSeconds: Int,
    val alternative: String
)

data class WeeklyDietPlanResult(
    val planSummary: String,
    val groceryList: List<String>,
    val structuredMeals: List<MealPlanEntryEntity> = emptyList()
)

data class HunterContextSnapshot(
    val profile: UserProfileEntity?,
    val todayFoodEntries: List<FoodEntryEntity>,
    val todayWaterMl: Int,
    val recentWorkouts: List<WorkoutSessionEntity>,
    val recentMeasurements: List<BodyMeasurementEntity>,
    val activeQuests: List<QuestEntity>,
    val todayExerciseCalories: Int,
    val sharePersonalLogsWithAi: Boolean
)

interface AiRepository {
    val isPlaceholderMode: Boolean

    suspend fun analyzeFoodPhoto(
        imageWidth: Int,
        imageHeight: Int,
        mealCategory: String,
        hintText: String,
        bitmap: Bitmap? = null
    ): FoodPhotoAnalysisResult

    suspend fun chatWithDietitian(
        prompt: String,
        context: HunterContextSnapshot
    ): String

    fun streamChatWithDietitian(
        prompt: String,
        context: HunterContextSnapshot
    ): Flow<String>

    suspend fun generateWeeklyDietPlan(
        context: HunterContextSnapshot
    ): Pair<String, List<String>>

    suspend fun generateStructuredWeeklyPlan(
        profileId: String,
        context: HunterContextSnapshot
    ): WeeklyDietPlanResult

    suspend fun generateWorkoutProgram(
        goal: String,
        experience: String,
        equipmentAvailable: Boolean,
        daysPerWeek: Int,
        durationMinutes: Int
    ): AiGeneratedWorkout

    suspend fun chatWithHunter(
        prompt: String,
        context: HunterContextSnapshot
    ): String

    fun streamChatWithHunter(
        prompt: String,
        context: HunterContextSnapshot
    ): Flow<String>

    suspend fun generateWeeklyProgressReport(
        context: HunterContextSnapshot
    ): String
}
