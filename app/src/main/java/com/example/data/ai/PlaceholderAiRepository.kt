package com.example.data.ai

import android.graphics.Bitmap
import com.example.data.local.MealPlanEntryEntity
import com.example.domain.DietaryPreference
import com.example.domain.FitnessCalculators
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.Locale
import kotlin.math.max

/**
 * Offline / test-double AI Repository used in Robolectric tests or when explicit offline simulation is chosen.
 * Production builds wire [GeminiAiRepository] via Firebase AI Logic.
 */
class PlaceholderAiRepository : AiRepository {
    override val isPlaceholderMode: Boolean = true

    override suspend fun analyzeFoodPhoto(
        imageWidth: Int,
        imageHeight: Int,
        mealCategory: String,
        hintText: String,
        bitmap: Bitmap?
    ): FoodPhotoAnalysisResult {
        delay(250)
        val normalizedHint = hintText.lowercase(Locale.US)
        val items = when {
            normalizedHint.contains("dosa") -> listOf(
                RecognizedFoodItem(
                    name = "Masala Dosa (Offline Sample)",
                    estimatedServing = "1 medium dosa (~180g) — uncertain oil amount",
                    calories = 325,
                    proteinG = 6.5,
                    carbsG = 48.0,
                    fatG = 11.5,
                    confidenceLabel = "Uncertain Estimate",
                    portionUncertaintyNote = "Cooking oil/ghee and potato filling volume cannot be measured visually."
                ),
                RecognizedFoodItem(
                    name = "Sambar",
                    estimatedServing = "1 katori (~150ml)",
                    calories = 112,
                    proteinG = 4.6,
                    carbsG = 16.5,
                    fatG = 2.8,
                    confidenceLabel = "Low-Medium Estimate",
                    portionUncertaintyNote = "Lentil thickness varies by recipe."
                )
            )
            normalizedHint.contains("idli") -> listOf(
                RecognizedFoodItem(
                    name = "Steamed Idli (Offline Sample)",
                    estimatedServing = "2 pieces (~120g)",
                    calories = 156,
                    proteinG = 4.8,
                    carbsG = 32.0,
                    fatG = 0.8,
                    confidenceLabel = "Uncertain Estimate",
                    portionUncertaintyNote = "Verify idli count and chutney oil before saving."
                ),
                RecognizedFoodItem(
                    name = "Sambar",
                    estimatedServing = "1 katori (~150ml)",
                    calories = 112,
                    proteinG = 4.6,
                    carbsG = 16.5,
                    fatG = 2.8,
                    confidenceLabel = "Low-Medium Estimate",
                    portionUncertaintyNote = "Estimated bowl depth."
                )
            )
            normalizedHint.contains("paneer") || normalizedHint.contains("roti") || normalizedHint.contains("chapati") -> listOf(
                RecognizedFoodItem(
                    name = "Paneer Bhurji (Offline Sample)",
                    estimatedServing = "1 bowl (~150g)",
                    calories = 340,
                    proteinG = 21.5,
                    carbsG = 7.2,
                    fatG = 25.0,
                    confidenceLabel = "Uncertain Estimate",
                    portionUncertaintyNote = "Paneer fat % and oil used vary widely; adjust manually if needed."
                ),
                RecognizedFoodItem(
                    name = "Chapati (Phulka)",
                    estimatedServing = "2 medium (~70g total)",
                    calories = 208,
                    proteinG = 6.2,
                    carbsG = 36.4,
                    fatG = 3.6,
                    confidenceLabel = "Low-Medium Estimate",
                    portionUncertaintyNote = "Check whether ghee was brushed on rotis."
                )
            )
            normalizedHint.contains("chicken") || normalizedHint.contains("egg") -> listOf(
                RecognizedFoodItem(
                    name = "Grilled Chicken Breast (Offline Sample)",
                    estimatedServing = "150g cooked portion",
                    calories = 248,
                    proteinG = 46.5,
                    carbsG = 0.0,
                    fatG = 5.4,
                    confidenceLabel = "Uncertain Estimate",
                    portionUncertaintyNote = "Thickness and marinade oil are estimated."
                ),
                RecognizedFoodItem(
                    name = "Steamed Rice",
                    estimatedServing = "1 bowl (~150g cooked)",
                    calories = 195,
                    proteinG = 4.0,
                    carbsG = 42.5,
                    fatG = 0.4,
                    confidenceLabel = "Low-Medium Estimate",
                    portionUncertaintyNote = "Confirm bowl size before logging."
                )
            )
            else -> listOf(
                RecognizedFoodItem(
                    name = "Chapati & Dal Bowl (Offline Sample)",
                    estimatedServing = "2 rotis + 1 katori Toor Dal (estimated)",
                    calories = 373,
                    proteinG = 14.0,
                    carbsG = 58.4,
                    fatG = 8.6,
                    confidenceLabel = "Low Confidence (Offline)",
                    portionUncertaintyNote = "Review and edit food items and portions before saving."
                )
            )
        }

        return FoodPhotoAnalysisResult(
            items = items,
            overallConfidence = "Offline Sample Estimate (${imageWidth}x${imageHeight}px)",
            disclaimer = "Estimates only — verify food names, portions, and macros before saving.",
            isPlaceholder = true
        )
    }

    override suspend fun chatWithDietitian(
        prompt: String,
        context: HunterContextSnapshot
    ): String {
        delay(200)
        val profile = context.profile
        val dietPref = DietaryPreference.entries.firstOrNull {
            it.name == profile?.dietaryPreference
        } ?: DietaryPreference.NON_VEGETARIAN

        val consumedCals = context.todayFoodEntries.sumOf { it.calories }
        val consumedProtein = context.todayFoodEntries.sumOf { it.proteinG }
        val targetCals = profile?.calorieTarget ?: 2200
        val targetProtein = profile?.proteinTargetG ?: 130
        val remainingCals = max(0, targetCals - consumedCals)
        val remainingProtein = max(0.0, targetProtein - consumedProtein)

        if (!context.sharePersonalLogsWithAi) {
            return "Log sharing with AI is currently paused in Privacy Settings. Based on ${dietPref.label} guidance, anchor each meal with 25–35g whole-food protein."
        }
        return "Today's logged intake: $consumedCals / $targetCals kcal (${remainingCals} kcal left), " +
            "${String.format(Locale.US, "%.1f", consumedProtein)}g / ${targetProtein}g protein (${String.format(Locale.US, "%.1f", remainingProtein)}g needed). " +
            "Suggested ${dietPref.label} Indian picks: Boiled Eggs, Paneer Bhurji, Moong Dal Chilla, or Grilled Chicken."
    }

    override fun streamChatWithDietitian(prompt: String, context: HunterContextSnapshot): Flow<String> = flow {
        emit(chatWithDietitian(prompt, context))
    }

    override suspend fun generateWeeklyDietPlan(context: HunterContextSnapshot): Pair<String, List<String>> {
        val structured = generateStructuredWeeklyPlan(context.profile?.id ?: "local_hunter", context)
        return structured.planSummary to structured.groceryList
    }

    override suspend fun generateStructuredWeeklyPlan(
        profileId: String,
        context: HunterContextSnapshot
    ): WeeklyDietPlanResult {
        delay(250)
        val pref = DietaryPreference.entries.firstOrNull {
            it.name == context.profile?.dietaryPreference
        } ?: DietaryPreference.NON_VEGETARIAN
        val targetCals = context.profile?.calorieTarget ?: 2200
        val proteinG = context.profile?.proteinTargetG ?: 130
        val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val meals = days.flatMap { day ->
            listOf(
                MealPlanEntryEntity(
                    profileId = profileId,
                    dayOfWeek = day,
                    mealCategory = "Breakfast",
                    foodName = if (pref == DietaryPreference.VEGAN) "Moong Dal Chilla (2 pcs)" else "3 Boiled Eggs + 2 Idli",
                    servingSize = "1 plate",
                    calories = 390,
                    proteinG = 23.0,
                    carbsG = 49.0,
                    fatG = 11.0
                ),
                MealPlanEntryEntity(
                    profileId = profileId,
                    dayOfWeek = day,
                    mealCategory = "Lunch",
                    foodName = if (pref == DietaryPreference.NON_VEGETARIAN) "Grilled Chicken + Rice + Dal" else "Paneer Tikka + 2 Chapatis + Dal",
                    servingSize = "1 thali",
                    calories = 640,
                    proteinG = 44.0,
                    carbsG = 68.0,
                    fatG = 18.0
                ),
                MealPlanEntryEntity(
                    profileId = profileId,
                    dayOfWeek = day,
                    mealCategory = "Dinner",
                    foodName = if (pref == DietaryPreference.VEGAN) "Soya Chunks Curry + 2 Chapatis" else "Egg/Paneer Bhurji + 2 Phulkas + Curd",
                    servingSize = "1 bowl + 2 rotis",
                    calories = 520,
                    proteinG = 32.0,
                    carbsG = 52.0,
                    fatG = 17.0
                )
            )
        }
        val summary = "Daily Target ~$targetCals kcal | ${proteinG}g protein (${pref.label}). Balanced Indian meals across 7 days."
        val grocery = listOf(
            "Whole wheat atta (2 kg)",
            "Toor dal & Moong dal (1 kg each)",
            "Curd / Dahi & Toned milk",
            "Basmati or Brown rice (2 kg)",
            "Seasonal vegetables & greens",
            if (pref == DietaryPreference.NON_VEGETARIAN) "Chicken breast & Eggs" else "Paneer / Tofu / Soya chunks"
        )
        return WeeklyDietPlanResult(summary, grocery, meals)
    }

    override suspend fun generateWorkoutProgram(
        goal: String,
        experience: String,
        equipmentAvailable: Boolean,
        daysPerWeek: Int,
        durationMinutes: Int
    ): AiGeneratedWorkout {
        delay(250)
        val sets = if (experience.equals("Beginner", ignoreCase = true)) 3 else 4
        val exercises = if (equipmentAvailable) {
            listOf(
                AiWorkoutExerciseSpec("Barbell Bench Press", "Chest", "Mid Pectorals", sets, 8, 90, "Dumbbell Bench Press"),
                AiWorkoutExerciseSpec("Lat Pulldown", "Back", "Latissimus Dorsi", sets, 10, 75, "Pull-Ups"),
                AiWorkoutExerciseSpec("Barbell Back Squat", "Legs", "Quadriceps & Glutes", sets, 8, 120, "Leg Press"),
                AiWorkoutExerciseSpec("Overhead Dumbbell Press", "Shoulders", "Anterior Deltoid", 3, 10, 75, "Arnold Press"),
                AiWorkoutExerciseSpec("Hanging Leg Raise", "Abs", "Lower Core", 3, 12, 45, "Forearm Plank")
            )
        } else {
            listOf(
                AiWorkoutExerciseSpec("Push-Ups", "Chest", "Pectorals & Triceps", sets, 15, 60, "Incline Push-Ups"),
                AiWorkoutExerciseSpec("Pull-Ups", "Back", "Upper Lats", sets, 8, 90, "Inverted Rows"),
                AiWorkoutExerciseSpec("Walking Lunges", "Legs", "Quads & Glutes", sets, 12, 60, "Bodyweight Squats"),
                AiWorkoutExerciseSpec("Forearm Plank", "Abs", "Transverse Abdominis", 3, 45, 45, "Dead Bug")
            )
        }
        return AiGeneratedWorkout(
            routineName = if (equipmentAvailable) "Hunter Strength Protocol ($daysPerWeek-Day)" else "Shadow Bodyweight Protocol",
            focusArea = goal,
            estimatedMinutes = durationMinutes.coerceIn(25, 90),
            difficulty = experience,
            exercises = exercises,
            progressiveOverloadTip = "Add +2.5 kg or +1 rep once all target sets are completed cleanly.",
            isPlaceholder = true
        )
    }

    override suspend fun chatWithHunter(prompt: String, context: HunterContextSnapshot): String {
        delay(200)
        val profile = context.profile
        if (!context.sharePersonalLogsWithAi) {
            return "Personal log sharing is paused in Privacy Settings."
        }
        val todayCals = context.todayFoodEntries.sumOf { it.calories }
        val todayProtein = context.todayFoodEntries.sumOf { it.proteinG }
        val levelInfo = FitnessCalculators.calculateLevelProgress(profile?.totalXp ?: 0)
        return "Hunter Status Ready (Level ${levelInfo.level}, ${levelInfo.rank.title}). Today: $todayCals/${profile?.calorieTarget ?: 2200} kcal, ${String.format(Locale.US, "%.1f", todayProtein)}g protein, ${context.todayWaterMl}ml water, ${context.todayExerciseCalories} kcal exercise burn."
    }

    override fun streamChatWithHunter(prompt: String, context: HunterContextSnapshot): Flow<String> = flow {
        emit(chatWithHunter(prompt, context))
    }

    override suspend fun generateWeeklyProgressReport(context: HunterContextSnapshot): String {
        delay(200)
        val levelInfo = FitnessCalculators.calculateLevelProgress(context.profile?.totalXp ?: 0)
        return "Rank: ${levelInfo.rank.title} (Level ${levelInfo.level}) • Workouts logged: ${context.recentWorkouts.size} • Keep hitting daily protein and hydration consistently."
    }
}
