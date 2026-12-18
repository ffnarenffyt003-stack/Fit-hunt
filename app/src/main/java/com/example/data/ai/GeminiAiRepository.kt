package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.local.MealPlanEntryEntity
import com.example.domain.DietaryPreference
import com.example.domain.FitnessCalculators
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.Locale
import kotlin.math.max

/**
 * Production Gemini AI implementation via Firebase AI Logic (`Firebase.ai`).
 * Uses `gemini-3.8-flash` lazily with `Schema.obj` structured JSON,
 * multimodal image inspection, `generateContentStream()`, and 60s coroutine timeouts.
 * Zero API keys stored in source or APK; authenticated via Firebase App Check.
 */
class GeminiAiRepository : AiRepository {
    override val isPlaceholderMode: Boolean = false

    companion object {
        private const val TAG = "GeminiAiRepository"
        private const val MODEL_NAME = "gemini-3.8-flash"
        private const val AI_TIMEOUT_MS = 60_000L
    }

    private val chatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                temperature = 0.55f
            }
        )
    }

    private val foodVisionSchema = Schema.obj(
        properties = mapOf(
            "overallConfidence" to Schema.string("Overall confidence summary for the meal photo"),
            "disclaimer" to Schema.string("Short reminder that nutrition figures are visual estimates"),
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string("Identified food name, prioritizing Indian dishes accurately when applicable"),
                        "estimatedServing" to Schema.string("Estimated visual serving size e.g. 2 idlis (~120g) or 1 katori (~150ml)"),
                        "calories" to Schema.integer("Estimated calories in kcal"),
                        "proteinG" to Schema.double("Estimated protein in grams"),
                        "carbsG" to Schema.double("Estimated carbohydrates in grams"),
                        "fatG" to Schema.double("Estimated fat in grams"),
                        "confidenceLabel" to Schema.string("Low, Medium, or High Estimate"),
                        "portionUncertaintyNote" to Schema.string("Note on hidden oils/ghee or bowl depth uncertainty")
                    )
                ),
                description = "All distinct food items visible on the plate"
            )
        )
    )

    private val foodVisionModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = foodVisionSchema
                temperature = 0.25f
            }
        )
    }

    private val weeklyDietSchema = Schema.obj(
        properties = mapOf(
            "planSummary" to Schema.string("Practical weekly meal strategy overview"),
            "groceryList" to Schema.array(Schema.string(), description = "Weekly grocery shopping items"),
            "meals" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "dayOfWeek" to Schema.string("Short day name: Mon, Tue, Wed, Thu, Fri, Sat, or Sun"),
                        "mealCategory" to Schema.string("Breakfast, Lunch, Evening snack, or Dinner"),
                        "foodName" to Schema.string("Specific Indian or fitness meal"),
                        "servingSize" to Schema.string("Portion description"),
                        "calories" to Schema.integer("Estimated calories"),
                        "proteinG" to Schema.double("Protein grams"),
                        "carbsG" to Schema.double("Carbs grams"),
                        "fatG" to Schema.double("Fat grams")
                    )
                ),
                description = "Daily planned meals across the week"
            )
        )
    )

    private val weeklyDietModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = weeklyDietSchema
                temperature = 0.45f
            }
        )
    }

    private val workoutProgramSchema = Schema.obj(
        properties = mapOf(
            "routineName" to Schema.string("Actionable training routine name"),
            "focusArea" to Schema.string("Muscle groups or training focus"),
            "estimatedMinutes" to Schema.integer("Session length in minutes"),
            "difficulty" to Schema.string("Beginner, Intermediate, or Advanced"),
            "progressiveOverloadTip" to Schema.string("Clear progressive overload rule"),
            "exercises" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string("Exercise name"),
                        "category" to Schema.string("Chest, Back, Shoulders, Biceps, Triceps, Legs, Abs, Full body, or Cardio"),
                        "targetMuscle" to Schema.string("Primary target muscle"),
                        "sets" to Schema.integer("Target sets"),
                        "reps" to Schema.integer("Target reps per set"),
                        "restSeconds" to Schema.integer("Rest seconds between sets"),
                        "alternative" to Schema.string("Accessible alternative exercise")
                    )
                )
            )
        )
    )

    private val workoutProgramModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = workoutProgramSchema
                temperature = 0.4f
            }
        )
    }

    override suspend fun analyzeFoodPhoto(
        imageWidth: Int,
        imageHeight: Int,
        mealCategory: String,
        hintText: String,
        bitmap: Bitmap?
    ): FoodPhotoAnalysisResult {
        if (bitmap == null) {
            throw IllegalArgumentException("Unable to read selected food image. Please choose another photo.")
        }
        return try {
            val promptText = buildString {
                appendLine("Analyze this meal photo carefully for a nutrition tracking app.")
                appendLine("Meal category: $mealCategory.")
                if (hintText.isNotBlank()) {
                    appendLine("User note / hint: \"$hintText\".")
                }
                appendLine("Prioritize accurate recognition of Indian dishes (dosa, idli, rice, sambar, chapati, parotta, dal, eggs, chicken, fish, paneer, curd, vegetables) as well as general foods.")
                appendLine("Identify multiple items separately when present on the plate.")
                appendLine("All calories/macros/portions are visual estimates—explain hidden oil, ghee, gravy, or depth uncertainty honestly.")
            }

            val response = withTimeout(AI_TIMEOUT_MS) {
                foodVisionModel.generateContent(
                    content {
                        image(bitmap)
                        text(promptText)
                    }
                )
            }
            val rawJson = response.text ?: throw IllegalStateException("Gemini returned an empty food analysis response.")
            val root = JSONObject(rawJson)
            val itemsJson = root.optJSONArray("items")
            val parsedItems = mutableListOf<RecognizedFoodItem>()
            if (itemsJson != null) {
                for (i in 0 until itemsJson.length()) {
                    val obj = itemsJson.getJSONObject(i)
                    parsedItems.add(
                        RecognizedFoodItem(
                            name = obj.optString("name", "Detected Food").ifBlank { "Detected Food" },
                            estimatedServing = obj.optString("estimatedServing", "1 serving (estimated)"),
                            calories = obj.optInt("calories", 0).coerceIn(0, 5000),
                            proteinG = obj.optDouble("proteinG", 0.0).coerceIn(0.0, 300.0),
                            carbsG = obj.optDouble("carbsG", 0.0).coerceIn(0.0, 500.0),
                            fatG = obj.optDouble("fatG", 0.0).coerceIn(0.0, 300.0),
                            confidenceLabel = obj.optString("confidenceLabel", "Visual Estimate"),
                            portionUncertaintyNote = obj.optString("portionUncertaintyNote", "Verify portion size and cooking oil before saving.")
                        )
                    )
                }
            }
            if (parsedItems.isEmpty()) {
                throw IllegalStateException("No recognizable food items were detected. Try a clearer photo or add manually.")
            }
            FoodPhotoAnalysisResult(
                items = parsedItems,
                overallConfidence = root.optString("overallConfidence", "Gemini Vision Estimate (${imageWidth}x${imageHeight}px)"),
                disclaimer = root.optString("disclaimer", "Visual AI estimate only — adjust items, portions, and macros before saving."),
                isPlaceholder = false
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Food photo analysis timed out", e)
            throw IllegalStateException("Food image analysis timed out after 60 seconds. Please check connection and retry.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Food photo analysis failed", e)
            throw IllegalStateException(e.localizedMessage ?: "Failed to analyze food photo via Gemini AI.", e)
        }
    }

    override suspend fun chatWithDietitian(
        prompt: String,
        context: HunterContextSnapshot
    ): String {
        val fullPrompt = buildDietitianPrompt(prompt, context)
        return generateUnaryText(fullPrompt)
    }

    override fun streamChatWithDietitian(
        prompt: String,
        context: HunterContextSnapshot
    ): Flow<String> = streamText(buildDietitianPrompt(prompt, context))

    override suspend fun chatWithHunter(
        prompt: String,
        context: HunterContextSnapshot
    ): String {
        val fullPrompt = buildHunterPrompt(prompt, context)
        return generateUnaryText(fullPrompt)
    }

    override fun streamChatWithHunter(
        prompt: String,
        context: HunterContextSnapshot
    ): Flow<String> = streamText(buildHunterPrompt(prompt, context))

    override suspend fun generateWeeklyDietPlan(context: HunterContextSnapshot): Pair<String, List<String>> {
        val res = generateStructuredWeeklyPlan(context.profile?.id ?: "local_hunter", context)
        return res.planSummary to res.groceryList
    }

    override suspend fun generateStructuredWeeklyPlan(
        profileId: String,
        context: HunterContextSnapshot
    ): WeeklyDietPlanResult {
        val profile = context.profile
        val pref = DietaryPreference.entries.firstOrNull { it.name == profile?.dietaryPreference }
            ?: DietaryPreference.NON_VEGETARIAN
        val prompt = buildString {
            appendLine("Create a practical 7-day Indian & fitness meal plan and grocery list.")
            appendLine("User profile targets: ~${profile?.calorieTarget ?: 2200} kcal/day, Protein ${profile?.proteinTargetG ?: 130}g, Carbs ${profile?.carbTargetG ?: 250}g, Fat ${profile?.fatTargetG ?: 65}g.")
            appendLine("Dietary preference: ${pref.label}.")
            appendLine("Allergies/restrictions: ${profile?.allergies?.takeIf { it.isNotBlank() } ?: "None"}.")
            appendLine("Prioritize affordable Indian high-protein foods (eggs, paneer, chicken, fish, dal, curd, soya, sprouts, chapati, rice, idli, dosa) and sustainable body recomposition.")
            appendLine("Include 3–4 meals per day across Mon, Tue, Wed, Thu, Fri, Sat, Sun.")
        }
        return try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                weeklyDietModel.generateContent(prompt)
            }
            val rawJson = response.text ?: throw IllegalStateException("Empty weekly diet response.")
            val root = JSONObject(rawJson)
            val summary = root.optString("planSummary", "Balanced Weekly Meal Plan")
            val groceryArr = root.optJSONArray("groceryList")
            val grocery = buildList {
                if (groceryArr != null) {
                    for (i in 0 until groceryArr.length()) {
                        add(groceryArr.getString(i))
                    }
                }
            }
            val mealsArr = root.optJSONArray("meals")
            val meals = buildList {
                if (mealsArr != null) {
                    for (i in 0 until mealsArr.length()) {
                        val m = mealsArr.getJSONObject(i)
                        add(
                            MealPlanEntryEntity(
                                profileId = profileId,
                                dayOfWeek = m.optString("dayOfWeek", "Mon").take(10),
                                mealCategory = m.optString("mealCategory", "Lunch"),
                                foodName = m.optString("foodName", "Balanced Meal"),
                                servingSize = m.optString("servingSize", "1 serving"),
                                calories = m.optInt("calories", 400).coerceIn(50, 2500),
                                proteinG = m.optDouble("proteinG", 20.0).coerceIn(0.0, 200.0),
                                carbsG = m.optDouble("carbsG", 45.0).coerceIn(0.0, 350.0),
                                fatG = m.optDouble("fatG", 12.0).coerceIn(0.0, 150.0)
                            )
                        )
                    }
                }
            }
            WeeklyDietPlanResult(summary, grocery, meals)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Weekly meal plan timed out", e)
            throw IllegalStateException("Meal plan generation timed out. Please try again.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed generating weekly meal plan", e)
            throw IllegalStateException(e.localizedMessage ?: "Failed to generate weekly meal plan.", e)
        }
    }

    override suspend fun generateWorkoutProgram(
        goal: String,
        experience: String,
        equipmentAvailable: Boolean,
        daysPerWeek: Int,
        durationMinutes: Int
    ): AiGeneratedWorkout {
        val prompt = buildString {
            appendLine("Design a safe, effective single-session workout template tailored for a structured training split.")
            appendLine("Goal: $goal")
            appendLine("Experience: $experience")
            appendLine("Equipment available: ${if (equipmentAvailable) "Full gym (barbells, dumbbells, cables, machines)" else "Bodyweight / home minimal equipment"}")
            appendLine("Schedule: $daysPerWeek days/week, ~$durationMinutes minutes per session.")
            appendLine("Include 5–7 exercises matching categories: Chest, Back, Shoulders, Biceps, Triceps, Legs, Abs, Full body, or Cardio, plus a practical progressive overload rule.")
        }
        return try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                workoutProgramModel.generateContent(prompt)
            }
            val rawJson = response.text ?: throw IllegalStateException("Empty workout response.")
            val root = JSONObject(rawJson)
            val exArr = root.optJSONArray("exercises")
            val exercises = buildList {
                if (exArr != null) {
                    for (i in 0 until exArr.length()) {
                        val o = exArr.getJSONObject(i)
                        add(
                            AiWorkoutExerciseSpec(
                                name = o.optString("name", "Compound Lift"),
                                category = o.optString("category", "Full body"),
                                targetMuscle = o.optString("targetMuscle", "Full body"),
                                sets = o.optInt("sets", 3).coerceIn(1, 8),
                                reps = o.optInt("reps", 10).coerceIn(1, 60),
                                restSeconds = o.optInt("restSeconds", 75).coerceIn(20, 240),
                                alternative = o.optString("alternative", "Bodyweight variation")
                            )
                        )
                    }
                }
            }
            if (exercises.isEmpty()) {
                throw IllegalStateException("Model returned an empty exercise list.")
            }
            AiGeneratedWorkout(
                routineName = root.optString("routineName", "Hunter Training Protocol"),
                focusArea = root.optString("focusArea", goal),
                estimatedMinutes = root.optInt("estimatedMinutes", durationMinutes).coerceIn(20, 120),
                difficulty = root.optString("difficulty", experience),
                exercises = exercises,
                progressiveOverloadTip = root.optString("progressiveOverloadTip", "Add +2.5 kg or +1 rep when all target sets are hit cleanly."),
                isPlaceholder = false
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Workout generation timed out", e)
            throw IllegalStateException("Workout program generation timed out.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Workout generation failed", e)
            throw IllegalStateException(e.localizedMessage ?: "Failed to generate workout program.", e)
        }
    }

    override suspend fun generateWeeklyProgressReport(context: HunterContextSnapshot): String {
        val prompt = buildString {
            appendLine("Write a concise, motivating, evidence-based weekly fitness & nutrition review for HUNTER AI.")
            appendLine(formatContextSummary(context))
            appendLine("Highlight wins, realistic calorie/protein adjustments, training consistency, and recovery advice. Never fabricate stats not listed above.")
        }
        return generateUnaryText(prompt)
    }

    private suspend fun generateUnaryText(prompt: String): String {
        return try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                chatModel.generateContent(prompt)
            }
            response.text?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Gemini returned an empty response.")
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini call timed out", e)
            throw IllegalStateException("AI request timed out after 60 seconds. Please retry.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini call failed", e)
            throw IllegalStateException(e.localizedMessage ?: "AI request failed.", e)
        }
    }

    private fun streamText(prompt: String): Flow<String> = flow {
        val buffer = StringBuilder()
        try {
            withTimeout(AI_TIMEOUT_MS) {
                chatModel.generateContentStream(prompt).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        buffer.append(piece)
                        emit(buffer.toString())
                    }
                }
            }
            if (buffer.isBlank()) {
                throw IllegalStateException("Gemini returned an empty response.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Streaming AI request timed out", e)
            throw IllegalStateException("AI stream timed out after 60 seconds.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Streaming AI request failed", e)
            throw IllegalStateException(e.localizedMessage ?: "Streaming AI request failed.", e)
        }
    }

    private fun buildDietitianPrompt(prompt: String, context: HunterContextSnapshot): String {
        val pref = DietaryPreference.entries.firstOrNull { it.name == context.profile?.dietaryPreference }
            ?: DietaryPreference.NON_VEGETARIAN
        return buildString {
            appendLine("You are the HUNTER AI Dietitian. Give practical, affordable Indian and fitness nutrition guidance grounded strictly in the user's real logs below.")
            appendLine("Dietary preference: ${pref.label}. Allergies: ${context.profile?.allergies?.takeIf { it.isNotBlank() } ?: "None"}.")
            appendLine("Avoid extreme deficits or unsafe crash diets. Support sustainable body recomposition.")
            appendLine(formatContextSummary(context))
            appendLine("User question: $prompt")
        }
    }

    private fun buildHunterPrompt(prompt: String, context: HunterContextSnapshot): String {
        return buildString {
            appendLine("You are HUNTER, the intelligent anime-RPG fitness system guide inside HUNTER AI.")
            appendLine("Respond concisely, encouragingly, and practically. Base any numbers strictly on the real logged data below; if a metric has 0 entries today, state that clearly instead of guessing.")
            appendLine(formatContextSummary(context))
            appendLine("User question: $prompt")
        }
    }

    private fun formatContextSummary(context: HunterContextSnapshot): String {
        if (!context.sharePersonalLogsWithAi) {
            return "PRIVACY NOTICE: User has paused sharing personal food/workout logs with AI in Privacy Settings. Provide general evidence-based guidance without claiming personal stats."
        }
        val profile = context.profile
        val levelInfo = FitnessCalculators.calculateLevelProgress(profile?.totalXp ?: 0)
        val todayCals = context.todayFoodEntries.sumOf { it.calories }
        val todayProt = context.todayFoodEntries.sumOf { it.proteinG }
        val todayCarbs = context.todayFoodEntries.sumOf { it.carbsG }
        val todayFat = context.todayFoodEntries.sumOf { it.fatG }
        val targetCals = profile?.calorieTarget ?: 2200
        val targetProt = profile?.proteinTargetG ?: 130
        val remainingCals = max(0, targetCals - todayCals)
        val remainingProt = max(0.0, targetProt - todayProt)

        return buildString {
            appendLine("--- REAL USER LOG SNAPSHOT ---")
            appendLine("Hunter: ${profile?.hunterName ?: "Hunter"}, Level ${levelInfo.level} (${levelInfo.rank.title}), Total XP ${levelInfo.totalXp}, Streak ${profile?.currentStreak ?: 0} days")
            appendLine("Goal: ${profile?.primaryGoal ?: "Recomposition"}, Experience: ${profile?.experienceLevel ?: "Beginner"}, Weight: ${profile?.currentWeightKg ?: 70.0} kg -> Target: ${profile?.targetWeightKg ?: 70.0} kg")
            appendLine("Targets: $targetCals kcal | Protein ${targetProt}g | Carbs ${profile?.carbTargetG ?: 250}g | Fat ${profile?.fatTargetG ?: 65}g | Water ${profile?.waterTargetMl ?: 2600}ml | Est BMR ${profile?.bmr ?: 1700} kcal")
            appendLine("Today's Food (${context.todayFoodEntries.size} entries): $todayCals kcal eaten ($remainingCals remaining), Protein ${String.format(Locale.US, "%.1f", todayProt)}g (${String.format(Locale.US, "%.1f", remainingProt)}g left), Carbs ${String.format(Locale.US, "%.1f", todayCarbs)}g, Fat ${String.format(Locale.US, "%.1f", todayFat)}g")
            if (context.todayFoodEntries.isNotEmpty()) {
                appendLine("Today's Logged Items: ${context.todayFoodEntries.joinToString { "${it.foodName} (${it.calories}kcal, ${it.proteinG}g P)" }}")
            }
            appendLine("Today's Water: ${context.todayWaterMl} ml | Today's Exercise Burn (estimated): ${context.todayExerciseCalories} kcal")
            appendLine("Recent Workouts (${context.recentWorkouts.size} total): ${context.recentWorkouts.take(4).joinToString { "${it.dateKey}: ${it.routineName} (${it.durationMinutes}m, ${it.totalVolumeKg.toInt()}kg vol)" }.ifBlank { "None logged yet" }}")
            appendLine("Recent Weigh-ins: ${context.recentMeasurements.take(3).joinToString { "${it.dateKey}: ${it.weightKg}kg" }.ifBlank { "None logged yet" }}")
            appendLine("Quests Completed Today: ${context.activeQuests.count { !it.isWeekly && it.isCompleted }}/${context.activeQuests.count { !it.isWeekly }}")
            appendLine("--- END SNAPSHOT ---")
        }
    }
}
