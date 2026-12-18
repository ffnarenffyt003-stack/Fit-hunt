package com.example.domain

import com.example.data.local.ActivityRecordEntity
import com.example.data.local.ExerciseSetLogEntity
import com.example.data.local.ExerciseTemplateEntity
import com.example.data.local.FoodEntryEntity
import com.example.data.local.QuestEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WorkoutSessionEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

enum class BiologicalSex(val label: String) {
    MALE("Male"),
    FEMALE("Female"),
    OTHER("Other")
}

enum class ExperienceLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

enum class FitnessGoal(val label: String) {
    BUILD_MUSCLE_LOSE_FAT("Build Muscle & Lose Fat"),
    FAT_LOSS("Fat Loss"),
    MUSCLE_GAIN("Lean Muscle Gain"),
    STRENGTH_ENDURANCE("Strength & Conditioning")
}

enum class ActivityLevel(val label: String, val multiplier: Double) {
    SEDENTARY("Sedentary (Desk job)", 1.2),
    LIGHT("Lightly Active (1-3 days/wk)", 1.375),
    MODERATE("Moderately Active (3-5 days/wk)", 1.55),
    VERY_ACTIVE("Very Active (6-7 days/wk)", 1.725)
}

enum class DietaryPreference(val label: String) {
    NON_VEGETARIAN("Non-Vegetarian"),
    VEGETARIAN("Vegetarian"),
    EGGETARIAN("Eggetarian"),
    VEGAN("Vegan")
}

enum class UnitSystem(val label: String) {
    METRIC("kg / cm"),
    IMPERIAL("lb / ft")
}

enum class HunterRank(
    val title: String,
    val badgeCode: String,
    val minLevel: Int,
    val description: String
) {
    E_RANK("E Rank", "E", 1, "Awakened Initiate"),
    D_RANK("D Rank", "D", 5, "Iron-Willed Challenger"),
    C_RANK("C Rank", "C", 10, "Disciplined Vanguard"),
    B_RANK("B Rank", "B", 16, "Elite Strike Hunter"),
    A_RANK("A Rank", "A", 23, "Apex Guild Master"),
    S_RANK("S Rank", "S", 31, "Shadow Sovereign"),
    NATIONAL_LEVEL("National Level", "NAT", 45, "Transcendent Legend")
}

data class NutritionTargets(
    val bmr: Int,
    val tdee: Int,
    val calorieTarget: Int,
    val proteinTargetG: Int,
    val carbTargetG: Int,
    val fatTargetG: Int,
    val waterTargetMl: Int
)

data class LevelProgress(
    val level: Int,
    val totalXp: Int,
    val xpIntoCurrentLevel: Int,
    val xpRequiredForNextLevel: Int,
    val progressFraction: Float,
    val rank: HunterRank
)

data class ExpenditureBreakdown(
    val bmrCalories: Int,
    val dailyActivityCalories: Int,
    val exerciseCalories: Int,
    val totalEstimatedExpenditure: Int
)

/**
 * Five core Hunter RPG attributes computed transparently from real logged fitness data.
 */
data class HunterAttributes(
    val strength: Int,
    val stamina: Int,
    val vitality: Int,
    val discipline: Int,
    val consistency: Int
)

data class NutritionGapReport(
    val caloriesRemaining: Int,
    val proteinRemainingG: Int,
    val carbsRemainingG: Int,
    val fatRemainingG: Int,
    val waterRemainingMl: Int,
    val headline: String,
    val actionableSuggestions: List<String>
)

data class ProgressiveOverloadSuggestion(
    val nextWeightKg: Double,
    val nextReps: Int,
    val summary: String
)

data class IndianSubstitutionItem(
    val highCalorieFood: String,
    val smartSwap: String,
    val macroBenefit: String
)

data class AffordableProteinOption(
    val name: String,
    val serving: String,
    val proteinG: Int,
    val calories: Int,
    val dietTags: List<DietaryPreference>
)

object FitnessCalculators {

    fun todayDateKey(timeMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date(timeMillis))
    }

    fun dateKeyDaysAgo(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return todayDateKey(cal.timeInMillis)
    }

    fun currentWeekKey(timeMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = timeMillis }
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        return String.format(Locale.US, "%d-W%02d", year, week)
    }

    fun weekKeyForDateKey(dateKey: String): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val parsed = sdf.parse(dateKey) ?: return ""
            currentWeekKey(parsed.time)
        } catch (_: Exception) {
            ""
        }
    }

    fun calculateBmr(
        weightKg: Double,
        heightCm: Double,
        age: Int,
        sex: BiologicalSex
    ): Int {
        val safeWeight = weightKg.coerceIn(30.0, 250.0)
        val safeHeight = heightCm.coerceIn(110.0, 240.0)
        val safeAge = age.coerceIn(13, 95)
        val sexOffset = when (sex) {
            BiologicalSex.MALE -> 5.0
            BiologicalSex.FEMALE -> -161.0
            BiologicalSex.OTHER -> -78.0
        }
        return (10.0 * safeWeight + 6.25 * safeHeight - 5.0 * safeAge + sexOffset).roundToInt()
    }

    fun calculateTargets(
        weightKg: Double,
        targetWeightKg: Double,
        heightCm: Double,
        age: Int,
        sex: BiologicalSex,
        activityLevel: ActivityLevel,
        goal: FitnessGoal
    ): NutritionTargets {
        val bmr = calculateBmr(weightKg, heightCm, age, sex)
        val tdee = (bmr * activityLevel.multiplier).roundToInt()
        val floorCalories = when (sex) {
            BiologicalSex.FEMALE -> max(bmr, 1250)
            else -> max(bmr, 1450)
        }

        val rawTarget = when (goal) {
            FitnessGoal.BUILD_MUSCLE_LOSE_FAT -> {
                when {
                    weightKg - targetWeightKg > 2.0 -> tdee - 250
                    targetWeightKg - weightKg > 2.0 -> tdee + 150
                    else -> tdee - 100
                }
            }
            FitnessGoal.FAT_LOSS -> {
                if (weightKg <= targetWeightKg) tdee else tdee - 350
            }
            FitnessGoal.MUSCLE_GAIN -> tdee + 250
            FitnessGoal.STRENGTH_ENDURANCE -> tdee
        }

        val calorieTarget = max(rawTarget, floorCalories)

        val proteinFactor = when (goal) {
            FitnessGoal.BUILD_MUSCLE_LOSE_FAT, FitnessGoal.FAT_LOSS -> 1.85
            FitnessGoal.MUSCLE_GAIN -> 1.8
            FitnessGoal.STRENGTH_ENDURANCE -> 1.6
        }
        val refWeight = if (weightKg > 110.0 && targetWeightKg < weightKg) {
            (weightKg + targetWeightKg) / 2.0
        } else {
            weightKg
        }
        val rawProteinG = (refWeight.coerceIn(35.0, 160.0) * proteinFactor).roundToInt()
        val maxSafeProteinG = ((calorieTarget * 0.42) / 4.0).roundToInt().coerceAtLeast(60)
        val proteinTargetG = minOf(rawProteinG, maxSafeProteinG)
        val fatTargetG = ((calorieTarget * 0.25) / 9.0).roundToInt().coerceAtLeast(35)
        val remainingCalories = (calorieTarget - (proteinTargetG * 4 + fatTargetG * 9)).coerceAtLeast(200)
        val carbTargetG = (remainingCalories / 4.0).roundToInt()
        val waterTargetMl = (weightKg.coerceIn(40.0, 130.0) * 35.0).roundToInt().coerceIn(2000, 4500)

        return NutritionTargets(
            bmr = bmr,
            tdee = tdee,
            calorieTarget = calorieTarget,
            proteinTargetG = proteinTargetG,
            carbTargetG = carbTargetG,
            fatTargetG = fatTargetG,
            waterTargetMl = waterTargetMl
        )
    }

    fun calculateBmi(weightKg: Double, heightCm: Double): Double {
        val heightM = (heightCm / 100.0).coerceAtLeast(1.0)
        return (weightKg / heightM.pow(2.0))
    }

    fun bmiCategory(bmi: Double): String = when {
        bmi < 18.5 -> "Underweight"
        bmi < 25.0 -> "Normal"
        bmi < 30.0 -> "Overweight"
        else -> "High BMI"
    }

    fun estimateExerciseCalories(
        weightKg: Double,
        activityType: String,
        durationMinutes: Int,
        intensity: String
    ): Int {
        val safeWeight = weightKg.coerceIn(35.0, 200.0)
        val safeDuration = durationMinutes.coerceIn(1, 360)
        val baseMet = when (activityType.lowercase(Locale.US)) {
            "weight training", "strength" -> 4.8
            "walking" -> 3.5
            "running" -> 8.5
            "cycling" -> 6.8
            "cardio", "hiit" -> 7.5
            else -> 4.5
        }
        val intensityFactor = when (intensity.lowercase(Locale.US)) {
            "light", "low" -> 0.8
            "high", "intense" -> 1.25
            else -> 1.0
        }
        val met = baseMet * intensityFactor
        return ((met * 3.5 * safeWeight / 200.0) * safeDuration).roundToInt()
    }

    fun calculateDailyExpenditure(
        bmr: Int,
        activityLevel: ActivityLevel,
        steps: Int,
        exerciseCalories: Int
    ): ExpenditureBreakdown {
        val baselineNeatMultiplier = when (activityLevel) {
            ActivityLevel.SEDENTARY -> 0.15
            ActivityLevel.LIGHT -> 0.22
            ActivityLevel.MODERATE -> 0.30
            ActivityLevel.VERY_ACTIVE -> 0.38
        }
        val baseNeat = (bmr * baselineNeatMultiplier).roundToInt()
        val extraStepCalories = ((steps - 3500).coerceAtLeast(0) * 0.035).roundToInt()
        val neat = baseNeat + extraStepCalories
        val total = bmr + neat + exerciseCalories
        return ExpenditureBreakdown(
            bmrCalories = bmr,
            dailyActivityCalories = neat,
            exerciseCalories = exerciseCalories,
            totalEstimatedExpenditure = total
        )
    }

    fun xpRequiredForLevelStep(level: Int): Int {
        return 120 + (level.coerceAtLeast(1) - 1) * 40
    }

    fun calculateLevelProgress(totalXp: Int): LevelProgress {
        var remaining = totalXp.coerceAtLeast(0)
        var level = 1
        while (remaining >= xpRequiredForLevelStep(level)) {
            remaining -= xpRequiredForLevelStep(level)
            level++
        }
        val needed = xpRequiredForLevelStep(level)
        val fraction = (remaining.toFloat() / needed.toFloat()).coerceIn(0f, 1f)
        val rank = HunterRank.entries.lastOrNull { level >= it.minLevel } ?: HunterRank.E_RANK
        return LevelProgress(
            level = level,
            totalXp = totalXp.coerceAtLeast(0),
            xpIntoCurrentLevel = remaining,
            xpRequiredForNextLevel = needed,
            progressFraction = fraction,
            rank = rank
        )
    }

    fun calculateHunterAttributes(
        profile: UserProfileEntity?,
        sessions: List<WorkoutSessionEntity>,
        activities: List<ActivityRecordEntity>,
        todayProteinG: Double,
        todayWaterMl: Int,
        quests: List<QuestEntity>
    ): HunterAttributes {
        val base = 10
        val totalVolume = sessions.sumOf { it.totalVolumeKg }
        val totalPrs = sessions.sumOf { it.prsBrokenCount }
        val strength = (base + (sessions.size * 4) + (totalVolume / 1200.0).roundToInt() + (totalPrs * 3)).coerceIn(10, 100)

        val totalCardioMins = activities.sumOf { it.durationMinutes }
        val totalSteps = activities.sumOf { it.steps }
        val stamina = (base + (totalCardioMins / 12) + (totalSteps / 2500)).coerceIn(10, 100)

        val proteinTarget = (profile?.proteinTargetG ?: 130).coerceAtLeast(1)
        val waterTarget = (profile?.waterTargetMl ?: 2600).coerceAtLeast(1)
        val protScore = ((todayProteinG / proteinTarget) * 35.0).roundToInt().coerceIn(0, 45)
        val waterScore = ((todayWaterMl.toDouble() / waterTarget) * 35.0).roundToInt().coerceIn(0, 45)
        val vitality = (base + protScore + waterScore).coerceIn(10, 100)

        val completedQuests = quests.count { it.isCompleted }
        val discipline = (base + (completedQuests * 12) + ((profile?.totalXp ?: 0) / 100)).coerceIn(10, 100)

        val streak = profile?.currentStreak ?: 0
        val bestStreak = profile?.bestStreak ?: 0
        val consistency = (base + (streak * 7) + (bestStreak * 3)).coerceIn(10, 100)

        return HunterAttributes(
            strength = strength,
            stamina = stamina,
            vitality = vitality,
            discipline = discipline,
            consistency = consistency
        )
    }

    fun analyzeNutritionGaps(
        profile: UserProfileEntity?,
        todayFoodEntries: List<FoodEntryEntity>,
        todayWaterMl: Int
    ): NutritionGapReport {
        val calTarget = profile?.calorieTarget ?: 2200
        val protTarget = profile?.proteinTargetG ?: 130
        val carbTarget = profile?.carbTargetG ?: 250
        val fatTarget = profile?.fatTargetG ?: 65
        val waterTarget = profile?.waterTargetMl ?: 2600
        val dietPref = DietaryPreference.entries.firstOrNull { it.name == profile?.dietaryPreference }
            ?: DietaryPreference.NON_VEGETARIAN

        val calIn = todayFoodEntries.sumOf { it.calories }
        val protIn = todayFoodEntries.sumOf { it.proteinG }.roundToInt()
        val carbIn = todayFoodEntries.sumOf { it.carbsG }.roundToInt()
        val fatIn = todayFoodEntries.sumOf { it.fatG }.roundToInt()

        val calRem = (calTarget - calIn).coerceAtLeast(0)
        val protRem = (protTarget - protIn).coerceAtLeast(0)
        val carbRem = (carbTarget - carbIn).coerceAtLeast(0)
        val fatRem = (fatTarget - fatIn).coerceAtLeast(0)
        val waterRem = (waterTarget - todayWaterMl).coerceAtLeast(0)

        val suggestions = mutableListOf<String>()
        if (protRem >= 20) {
            val pick = when (dietPref) {
                DietaryPreference.NON_VEGETARIAN -> "150g Grilled Chicken Breast (~46g P) or 3 Boiled Eggs + 3 Whites (~24g P)"
                DietaryPreference.EGGETARIAN -> "3 Boiled Eggs (~19g P) or Paneer Bhurji 150g (~21g P)"
                DietaryPreference.VEGETARIAN -> "150g Paneer Tikka (~22g P), Moong Dal Chilla (~14g P), or 1 scoop Whey (~24g P)"
                DietaryPreference.VEGAN -> "50g dry Soya Chunks Curry (~26g P) or 150g Tofu Bhurji (~18g P)"
            }
            suggestions.add("Protein Gap (${protRem}g left): Add $pick.")
        } else {
            suggestions.add("Protein target is on track or complete — great muscle recovery support.")
        }

        if (calRem in 150..650 && carbRem > 35) {
            suggestions.add("Clean Carb Balance (${carbRem}g left): Pair 2 Chapatis or 1 bowl Steamed Rice with Sambar/Dal.")
        } else if (calIn > calTarget + 250) {
            suggestions.add("Calories are slightly above today's target — keep dinner light with cucumber salad, dal, and lean protein without skipping meals.")
        }

        if (waterRem >= 500) {
            suggestions.add("Hydration Gap (${waterRem} ml left): Drink 2 glasses of water or plain buttermilk.")
        }

        val headline = when {
            todayFoodEntries.isEmpty() -> "No meals logged today yet — start with a protein-rich breakfast."
            protRem <= 10 && calRem <= 250 -> "Daily macros well-balanced! Maintain hydration."
            protRem >= 30 -> "Priority Gap: Need ${protRem}g more protein within $calRem remaining kcal."
            else -> "$calRem kcal budget and ${protRem}g protein remaining today."
        }

        return NutritionGapReport(
            caloriesRemaining = calRem,
            proteinRemainingG = protRem,
            carbsRemainingG = carbRem,
            fatRemainingG = fatRem,
            waterRemainingMl = waterRem,
            headline = headline,
            actionableSuggestions = suggestions
        )
    }

    fun suggestProgressiveOverload(
        exerciseName: String,
        template: ExerciseTemplateEntity?,
        recentSetLogs: List<ExerciseSetLogEntity>
    ): ProgressiveOverloadSuggestion {
        val lastSets = recentSetLogs.filter { it.exerciseName.equals(exerciseName, ignoreCase = true) }
        val latest = lastSets.firstOrNull()
        val prWeight = template?.personalRecordWeightKg ?: 0.0
        val baseWeight = latest?.weightKg ?: prWeight.takeIf { it > 0.0 } ?: 20.0
        val baseReps = latest?.reps ?: template?.defaultReps ?: 10
        val targetRepsCap = (template?.defaultReps ?: 10) + 2

        return when {
            latest == null -> ProgressiveOverloadSuggestion(
                nextWeightKg = baseWeight,
                nextReps = baseReps,
                summary = "Baseline target: ${baseWeight} kg × $baseReps reps with controlled form."
            )
            baseWeight == 0.0 -> ProgressiveOverloadSuggestion(
                nextWeightKg = 0.0,
                nextReps = baseReps + 1,
                summary = "Bodyweight overload: aim for ${baseReps + 1} clean reps (last: $baseReps)."
            )
            baseReps >= targetRepsCap -> ProgressiveOverloadSuggestion(
                nextWeightKg = baseWeight + 2.5,
                nextReps = template?.defaultReps ?: 8,
                summary = "Ready to increase load! Try ${baseWeight + 2.5} kg × ${template?.defaultReps ?: 8} reps."
            )
            else -> ProgressiveOverloadSuggestion(
                nextWeightKg = baseWeight,
                nextReps = baseReps + 1,
                summary = "Keep ${baseWeight} kg and aim for ${baseReps + 1} reps (last: ${baseWeight}kg × $baseReps)."
            )
        }
    }

    fun generateRecoveryRecommendations(
        durationMinutes: Int,
        intensity: String,
        prsBrokenCount: Int,
        proteinRemainingG: Int,
        waterRemainingMl: Int
    ): List<String> {
        val list = mutableListOf<String>()
        if (proteinRemainingG > 0) {
            list.add("Refuel within 2 hours with 25–35g protein (${proteinRemainingG}g left for today's target).")
        } else {
            list.add("Protein goal already covered — support recovery with whole grains and vegetables.")
        }
        val extraHydration = if (intensity.equals("High", true) || durationMinutes >= 45) 500 else 300
        list.add("Rehydrate with ~$extraHydration ml water + electrolytes (${waterRemainingMl} ml daily water remaining).")
        if (prsBrokenCount > 0 || intensity.equals("High", true)) {
            list.add("High CNS / muscle demand today: prioritize 7.5–8.5 hours sleep and light walking tomorrow.")
        } else {
            list.add("Maintain consistency: aim for 7+ hours sleep and gentle mobility before your next session.")
        }
        return list
    }

    fun affordableIndianProteins(pref: DietaryPreference): List<AffordableProteinOption> {
        val all = listOf(
            AffordableProteinOption("Boiled Whole Eggs (3 eggs)", "3 large eggs", 19, 234, listOf(DietaryPreference.NON_VEGETARIAN, DietaryPreference.EGGETARIAN)),
            AffordableProteinOption("Egg Whites (5 whites)", "5 boiled whites", 18, 85, listOf(DietaryPreference.NON_VEGETARIAN, DietaryPreference.EGGETARIAN)),
            AffordableProteinOption("Soya Chunks (Nutrela)", "50g dry boiled", 26, 172, listOf(DietaryPreference.NON_VEGETARIAN, DietaryPreference.EGGETARIAN, DietaryPreference.VEGETARIAN, DietaryPreference.VEGAN)),
            AffordableProteinOption("Moong Dal Chilla (2 pcs)", "140g (2 chillas)", 14, 236, listOf(DietaryPreference.NON_VEGETARIAN, DietaryPreference.EGGETARIAN, DietaryPreference.VEGETARIAN, DietaryPreference.VEGAN)),
            AffordableProteinOption("Roasted Kala Chana / Sprouts", "100g bowl", 10, 145, listOf(DietaryPreference.NON_VEGETARIAN, DietaryPreference.EGGETARIAN, DietaryPreference.VEGETARIAN, DietaryPreference.VEGAN)),
            AffordableProteinOption("Homemade Paneer / Low-Fat Paneer", "100g", 18, 250, listOf(DietaryPreference.NON_VEGETARIAN, DietaryPreference.EGGETARIAN, DietaryPreference.VEGETARIAN)),
            AffordableProteinOption("Thick Dahi / Hung Curd Bowl", "200g", 11, 130, listOf(DietaryPreference.NON_VEGETARIAN, DietaryPreference.EGGETARIAN, DietaryPreference.VEGETARIAN)),
            AffordableProteinOption("Chicken Breast / Curry Cut", "150g cooked", 42, 248, listOf(DietaryPreference.NON_VEGETARIAN)),
            AffordableProteinOption("Rohu / Sardine Fish", "150g cooked", 30, 195, listOf(DietaryPreference.NON_VEGETARIAN)),
            AffordableProteinOption("Firm Tofu Bhurji", "150g", 18, 185, listOf(DietaryPreference.NON_VEGETARIAN, DietaryPreference.EGGETARIAN, DietaryPreference.VEGETARIAN, DietaryPreference.VEGAN))
        )
        return all.filter { pref in it.dietTags }
    }

    fun indianFoodSubstitutions(): List<IndianSubstitutionItem> = listOf(
        IndianSubstitutionItem("2 Malabar Parottas (~570 kcal)", "2 Whole Wheat Phulkas (~208 kcal)", "Saves ~360 kcal & lowers refined oil"),
        IndianSubstitutionItem("Deep-fried Samosa + Chai", "Moong Sprouts Chaat or 30g Roasted Makhana", "Cuts excess trans fat & adds fiber"),
        IndianSubstitutionItem("Creamy Restaurant Paneer Makhani", "Home-style Paneer Bhurji (1 tsp oil) + Salad", "Higher protein-to-calorie ratio"),
        IndianSubstitutionItem("Large White Rice Heap (300g)", "150g Rice + 1 katori Thick Dal + Curd", "Doubles protein & improves satiety"),
        IndianSubstitutionItem("Sugary Milkshake / Cold Coffee", "Whey in Water or Spiced Chaas (Buttermilk)", "Saves 250+ kcal & boosts hydration")
    )

    fun kgToLb(kg: Double): Double = kg * 2.20462
    fun lbToKg(lb: Double): Double = lb / 2.20462
    fun cmToFeetInches(cm: Double): Pair<Int, Int> {
        val totalInches = (cm / 2.54).roundToInt()
        return (totalInches / 12) to (totalInches % 12)
    }
    fun feetInchesToCm(feet: Int, inches: Int): Double = (feet * 12 + inches) * 2.54
}
