package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.firebase.FirestoreSyncMapper
import com.example.data.firebase.FirestoreUserProfile
import com.example.data.local.ActivityRecordEntity
import com.example.data.local.AppDatabase
import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.ExerciseSetLogEntity
import com.example.data.local.ExerciseTemplateEntity
import com.example.data.local.FoodEntryEntity
import com.example.data.local.MealPlanEntryEntity
import com.example.data.local.PreferencesRepository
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
import com.example.domain.BiologicalSex
import com.example.domain.DietaryPreference
import com.example.domain.ExperienceLevel
import com.example.domain.FitnessCalculators
import com.example.domain.FitnessGoal
import com.example.domain.UnitSystem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class HunterV2UpgradeTest {

    @Test
    fun `room migration 1 to 2 preserves all existing v1 user data and adds v2 columns and meal_plans`() = runBlocking {
        val context: Context = ApplicationProvider.getApplicationContext()
        val dbFile = File(context.cacheDir, "hunter_v1_migration_test.db")
        if (dbFile.exists()) dbFile.delete()

        // Create a genuine Room v1 SQLite schema & populate real v1 user records
        val v1Db = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        v1Db.execSQL(
            """
            CREATE TABLE user_profiles (
                id TEXT NOT NULL PRIMARY KEY,
                hunterName TEXT NOT NULL,
                email TEXT NOT NULL,
                age INTEGER NOT NULL,
                sex TEXT NOT NULL,
                heightCm REAL NOT NULL,
                currentWeightKg REAL NOT NULL,
                targetWeightKg REAL NOT NULL,
                experienceLevel TEXT NOT NULL,
                primaryGoal TEXT NOT NULL,
                activityLevel TEXT NOT NULL,
                gymAvailable INTEGER NOT NULL,
                trainingDaysPerWeek INTEGER NOT NULL,
                dietaryPreference TEXT NOT NULL,
                allergies TEXT NOT NULL,
                preferredUnits TEXT NOT NULL,
                bmr INTEGER NOT NULL,
                tdee INTEGER NOT NULL,
                calorieTarget INTEGER NOT NULL,
                proteinTargetG INTEGER NOT NULL,
                carbTargetG INTEGER NOT NULL,
                fatTargetG INTEGER NOT NULL,
                waterTargetMl INTEGER NOT NULL,
                totalXp INTEGER NOT NULL,
                currentStreak INTEGER NOT NULL,
                bestStreak INTEGER NOT NULL,
                lastActiveDateKey TEXT NOT NULL,
                activeTitle TEXT NOT NULL,
                avatarIndex INTEGER NOT NULL,
                isDemoProfile INTEGER NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            CREATE TABLE food_entries (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                profileId TEXT NOT NULL,
                dateKey TEXT NOT NULL,
                foodName TEXT NOT NULL,
                quantity REAL NOT NULL,
                servingSize TEXT NOT NULL,
                mealCategory TEXT NOT NULL,
                calories INTEGER NOT NULL,
                proteinG REAL NOT NULL,
                carbsG REAL NOT NULL,
                fatG REAL NOT NULL,
                notes TEXT NOT NULL,
                isAiEstimate INTEGER NOT NULL,
                confidenceLabel TEXT NOT NULL,
                photoUri TEXT NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            CREATE TABLE saved_foods (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                defaultServingSize TEXT NOT NULL,
                calories INTEGER NOT NULL,
                proteinG REAL NOT NULL,
                carbsG REAL NOT NULL,
                fatG REAL NOT NULL,
                categoryHint TEXT NOT NULL,
                isIndianFood INTEGER NOT NULL,
                isCustom INTEGER NOT NULL,
                isSavedMeal INTEGER NOT NULL
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            CREATE TABLE water_logs (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                profileId TEXT NOT NULL,
                dateKey TEXT NOT NULL,
                amountMl INTEGER NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            CREATE TABLE exercise_templates (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                category TEXT NOT NULL,
                targetMuscle TEXT NOT NULL,
                equipment TEXT NOT NULL,
                defaultSets INTEGER NOT NULL,
                defaultReps INTEGER NOT NULL,
                defaultRestSeconds INTEGER NOT NULL,
                alternatives TEXT NOT NULL,
                personalRecordWeightKg REAL NOT NULL,
                personalRecordReps INTEGER NOT NULL,
                isCustom INTEGER NOT NULL
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            CREATE TABLE workout_routines (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                profileId TEXT NOT NULL,
                name TEXT NOT NULL,
                focusArea TEXT NOT NULL,
                estimatedMinutes INTEGER NOT NULL,
                difficulty TEXT NOT NULL,
                isAiGenerated INTEGER NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            CREATE TABLE routine_exercises (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                routineId INTEGER NOT NULL,
                exerciseName TEXT NOT NULL,
                category TEXT NOT NULL,
                targetMuscle TEXT NOT NULL,
                targetSets INTEGER NOT NULL,
                targetReps INTEGER NOT NULL,
                targetWeightKg REAL NOT NULL,
                restSeconds INTEGER NOT NULL,
                sortOrder INTEGER NOT NULL
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            CREATE TABLE workout_sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                profileId TEXT NOT NULL,
                dateKey TEXT NOT NULL,
                routineName TEXT NOT NULL,
                durationMinutes INTEGER NOT NULL,
                totalSetsCompleted INTEGER NOT NULL,
                totalVolumeKg REAL NOT NULL,
                estimatedCaloriesBurned INTEGER NOT NULL,
                prsBrokenCount INTEGER NOT NULL,
                notes TEXT NOT NULL,
                completedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            CREATE TABLE exercise_set_logs (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                sessionId INTEGER NOT NULL,
                profileId TEXT NOT NULL,
                dateKey TEXT NOT NULL,
                exerciseName TEXT NOT NULL,
                setNumber INTEGER NOT NULL,
                reps INTEGER NOT NULL,
                weightKg REAL NOT NULL,
                restSeconds INTEGER NOT NULL
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            CREATE TABLE activity_records (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                profileId TEXT NOT NULL,
                dateKey TEXT NOT NULL,
                activityType TEXT NOT NULL,
                durationMinutes INTEGER NOT NULL,
                intensity TEXT NOT NULL,
                steps INTEGER NOT NULL,
                estimatedCaloriesBurned INTEGER NOT NULL,
                notes TEXT NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            CREATE TABLE body_measurements (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                profileId TEXT NOT NULL,
                dateKey TEXT NOT NULL,
                weightKg REAL NOT NULL,
                bmi REAL NOT NULL,
                waistCm REAL,
                chestCm REAL,
                armCm REAL,
                thighCm REAL,
                notes TEXT NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            CREATE TABLE progress_photos (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                profileId TEXT NOT NULL,
                dateKey TEXT NOT NULL,
                uriString TEXT NOT NULL,
                poseTag TEXT NOT NULL,
                weightKg REAL NOT NULL,
                notes TEXT NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            CREATE TABLE xp_transactions (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                profileId TEXT NOT NULL,
                actionKey TEXT NOT NULL,
                amount INTEGER NOT NULL,
                reason TEXT NOT NULL,
                dateKey TEXT NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            CREATE TABLE quests (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                profileId TEXT NOT NULL,
                periodKey TEXT NOT NULL,
                code TEXT NOT NULL,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                difficulty TEXT NOT NULL,
                xpReward INTEGER NOT NULL,
                targetValue INTEGER NOT NULL,
                currentValue INTEGER NOT NULL,
                isCompleted INTEGER NOT NULL,
                isWeekly INTEGER NOT NULL,
                expiresAtLabel TEXT NOT NULL
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            CREATE TABLE achievements (
                id TEXT NOT NULL PRIMARY KEY,
                profileId TEXT NOT NULL,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                titleReward TEXT NOT NULL,
                xpBonus INTEGER NOT NULL,
                isUnlocked INTEGER NOT NULL,
                unlockedAt INTEGER
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            CREATE TABLE ai_chat_messages (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                profileId TEXT NOT NULL,
                channel TEXT NOT NULL,
                isUser INTEGER NOT NULL,
                message TEXT NOT NULL,
                isPlaceholderResponse INTEGER NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )

        v1Db.execSQL(
            """
            INSERT INTO user_profiles VALUES (
                'local_hunter','Jinwoo Legacy','jinwoo@example.com',25,'MALE',176.0,75.0,71.0,
                'INTERMEDIATE','BUILD_MUSCLE_LOSE_FAT','MODERATE',1,4,'NON_VEGETARIAN','','METRIC',
                1725,2674,2424,140,290,67,2625,940,6,8,'2026-03-01','Shadow Sovereign',0,0,1700000000000
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            INSERT INTO food_entries (profileId,dateKey,foodName,quantity,servingSize,mealCategory,calories,proteinG,carbsG,fatG,notes,isAiEstimate,confidenceLabel,photoUri,createdAt)
            VALUES ('local_hunter','2026-03-01','Masala Dosa + Sambar',1.0,'1 dosa + bowl','Breakfast',410,11.0,58.0,14.0,'v1 meal',0,'','',1700000001000)
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            INSERT INTO workout_sessions (profileId,dateKey,routineName,durationMinutes,totalSetsCompleted,totalVolumeKg,estimatedCaloriesBurned,prsBrokenCount,notes,completedAt)
            VALUES ('local_hunter','2026-03-01','Shadow Upper',45,12,3200.0,310,1,'PR day',1700000002000)
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            INSERT INTO body_measurements (profileId,dateKey,weightKg,bmi,waistCm,chestCm,armCm,thighCm,notes,createdAt)
            VALUES ('local_hunter','2026-03-01',75.0,24.2,80.0,NULL,NULL,NULL,'v1 check-in',1700000003000)
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            INSERT INTO xp_transactions (profileId,actionKey,amount,reason,dateKey,createdAt)
            VALUES ('local_hunter','workout_2026-03-01',50,'Legacy workout','2026-03-01',1700000004000)
            """.trimIndent()
        )
        v1Db.version = 1
        v1Db.close()

        val migratedDb = Room.databaseBuilder(context, AppDatabase::class.java, dbFile.absolutePath)
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()

        try {
            val profile = migratedDb.userProfileDao().getProfile("local_hunter")
            assertNotNull(profile)
            assertEquals("Jinwoo Legacy", profile!!.hunterName)
            assertEquals(940, profile.totalXp)
            assertEquals(6, profile.currentStreak)

            val foods = migratedDb.foodDao().observeAllEntries("local_hunter").first()
            assertEquals(1, foods.size)
            assertEquals("Masala Dosa + Sambar", foods.first().foodName)
            assertEquals("", foods.first().syncId)

            val sessions = migratedDb.workoutDao().observeWorkoutSessions("local_hunter").first()
            assertEquals(1, sessions.size)
            assertEquals(3200.0, sessions.first().totalVolumeKg, 0.01)

            val measurements = migratedDb.bodyProgressDao().observeMeasurements("local_hunter").first()
            assertEquals(1, measurements.size)
            assertEquals(75.0, measurements.first().weightKg, 0.01)

            // Verify new v2 meal_plans table operates normally
            migratedDb.foodDao().insertMealPlanEntry(
                MealPlanEntryEntity(
                    profileId = "local_hunter",
                    dayOfWeek = "Mon",
                    mealCategory = "Lunch",
                    foodName = "Chicken Curry + 2 Chapatis",
                    servingSize = "1 bowl + 2 pcs",
                    calories = 520,
                    proteinG = 38.0,
                    carbsG = 52.0,
                    fatG = 16.0
                )
            )
            val plans = migratedDb.foodDao().observeMealPlans("local_hunter").first()
            assertEquals(1, plans.size)
            assertEquals("Chicken Curry + 2 Chapatis", plans.first().foodName)
        } finally {
            migratedDb.close()
            dbFile.delete()
        }
    }

    @Test
    fun `configurable xp rules duplicate food prevention and custom recipe aggregation work accurately`() = runBlocking {
        val context: Context = ApplicationProvider.getApplicationContext()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val prefs = PreferencesRepository(context)
        prefs.updateXpConfig(
            XpRewardConfig(
                workoutReward = 80,
                dailyMealsReward = 35,
                proteinTargetReward = 45,
                hydrationReward = 15,
                weeklyChallengeReward = 120
            )
        )
        val repo = HunterRepository(db, prefs, PlaceholderAiRepository())
        try {
            repo.saveOnboardingProfile(
                profileId = "local_hunter",
                hunterName = "Arjun",
                email = "arjun@example.com",
                age = 24,
                sex = BiologicalSex.MALE,
                heightCm = 175.0,
                currentWeightKg = 74.0,
                targetWeightKg = 70.0,
                experienceLevel = ExperienceLevel.INTERMEDIATE,
                primaryGoal = FitnessGoal.BUILD_MUSCLE_LOSE_FAT,
                activityLevel = com.example.domain.ActivityLevel.MODERATE,
                gymAvailable = true,
                trainingDaysPerWeek = 4,
                dietaryPreference = DietaryPreference.NON_VEGETARIAN,
                allergies = "",
                preferredUnits = UnitSystem.METRIC
            )

            // 1. Custom Recipe Macro Aggregation
            val chapati = SavedFoodEntity(id = 1, name = "Chapati", defaultServingSize = "1 pc", calories = 104, proteinG = 3.0, carbsG = 18.0, fatG = 2.0)
            val dal = SavedFoodEntity(id = 2, name = "Dal Tadka", defaultServingSize = "1 katori", calories = 180, proteinG = 9.0, carbsG = 22.0, fatG = 6.0)
            val recipe = repo.saveCustomRecipeMeal(
                profileId = "local_hunter",
                recipeName = "2 Chapati Dal Combo",
                servingSize = "1 thali",
                mealCategory = "Lunch",
                ingredients = listOf(chapati to 2.0, dal to 1.0)
            )
            assertEquals(388, recipe.calories)
            assertEquals(15.0, recipe.proteinG, 0.1)
            assertTrue(recipe.recipeIngredients.contains("2x Chapati"))

            // 2. Duplicate Food Check
            val today = FitnessCalculators.todayDateKey()
            repo.logFoodEntry(
                profileId = "local_hunter",
                entry = FoodEntryEntity(
                    profileId = "local_hunter",
                    dateKey = today,
                    foodName = "2 Chapati Dal Combo",
                    quantity = 1.0,
                    servingSize = "1 thali",
                    mealCategory = "Lunch",
                    calories = 388,
                    proteinG = 15.0,
                    carbsG = 58.0,
                    fatG = 10.0
                )
            )
            assertTrue(repo.hasDuplicateFoodEntry("local_hunter", today, "2 chapati dal combo", "Lunch", 388))
            assertFalse(repo.hasDuplicateFoodEntry("local_hunter", today, "2 chapati dal combo", "Dinner", 388))

            // 3. Configurable Workout XP & No-Duplicate Enforcement
            val (levelEvent, summary) = repo.completeWorkoutSessionWithSummary(
                profileId = "local_hunter",
                routineName = "Shadow Push",
                durationMinutes = 40,
                setLogs = listOf(
                    ExerciseSetLogEntity(sessionId = 0, profileId = "local_hunter", dateKey = today, exerciseName = "Barbell Bench Press", setNumber = 1, reps = 8, weightKg = 60.0, restSeconds = 90)
                ),
                intensity = "High"
            )
            assertEquals("Shadow Push", summary.routineName)
            assertTrue(summary.recoveryRecommendations.isNotEmpty())

            val xpAfterFirst = db.userProfileDao().getProfile("local_hunter")!!.totalXp
            assertTrue("Expected workout reward 80 + first workout achievement >= 80, got $xpAfterFirst", xpAfterFirst >= 80)

            // Complete another workout same day -> DAILY_WORKOUT actionKey deduplicates workout XP
            repo.completeWorkoutSessionWithSummary(
                profileId = "local_hunter",
                routineName = "Shadow Push Extra",
                durationMinutes = 20,
                setLogs = emptyList(),
                intensity = "Moderate"
            )
            val workoutTxCount = db.rpgDao().observeXpHistory("local_hunter").first()
                .count { it.actionKey == "workout_$today" }
            assertEquals(1, workoutTxCount)
        } finally {
            db.close()
        }
    }

    @Test
    fun `hunter attributes progressive overload and gap analysis produce sensible outputs`() {
        val profile = UserProfileEntity(
            calorieTarget = 2200,
            proteinTargetG = 140,
            carbTargetG = 240,
            fatTargetG = 60,
            waterTargetMl = 2600,
            totalXp = 450,
            currentStreak = 4,
            bestStreak = 6,
            dietaryPreference = DietaryPreference.VEGETARIAN.name
        )
        val attrs = FitnessCalculators.calculateHunterAttributes(
            profile = profile,
            sessions = listOf(
                WorkoutSessionEntity(profileId = "local_hunter", dateKey = "2026-03-01", routineName = "Upper", durationMinutes = 45, totalSetsCompleted = 12, totalVolumeKg = 3600.0, estimatedCaloriesBurned = 300, prsBrokenCount = 2)
            ),
            activities = listOf(
                ActivityRecordEntity(profileId = "local_hunter", dateKey = "2026-03-01", activityType = "Running", durationMinutes = 36, intensity = "High", steps = 5000, estimatedCaloriesBurned = 340)
            ),
            todayProteinG = 140.0,
            todayWaterMl = 2600,
            quests = listOf(
                QuestEntity(profileId = "local_hunter", periodKey = "2026-03-01", code = "DAILY_MEALS", title = "Log Meals", description = "", difficulty = "E-Rank", xpReward = 20, targetValue = 2, currentValue = 2, isCompleted = true)
            )
        )
        assertTrue(attrs.strength in 15..100)
        assertTrue(attrs.stamina in 15..100)
        assertTrue(attrs.vitality >= 80)
        assertTrue(attrs.discipline >= 20)
        assertTrue(attrs.consistency >= 40)

        // Overload increases weight once rep cap (defaultReps + 2 = 12) is hit
        val template = ExerciseTemplateEntity(name = "Barbell Bench Press", category = "Chest", targetMuscle = "Chest", equipment = "Barbell", defaultSets = 4, defaultReps = 10, personalRecordWeightKg = 60.0)
        val overload = FitnessCalculators.suggestProgressiveOverload(
            exerciseName = "Barbell Bench Press",
            template = template,
            recentSetLogs = listOf(
                ExerciseSetLogEntity(sessionId = 1, dateKey = "2026-03-01", exerciseName = "Barbell Bench Press", setNumber = 1, reps = 12, weightKg = 60.0, restSeconds = 90)
            )
        )
        assertEquals(62.5, overload.nextWeightKg, 0.01)
        assertEquals(10, overload.nextReps)

        // Gap Analysis recommends vegetarian Indian proteins
        val gap = FitnessCalculators.analyzeNutritionGaps(
            profile = profile,
            todayFoodEntries = listOf(
                FoodEntryEntity(dateKey = "2026-03-01", foodName = "Idli Sambar", servingSize = "3 idli", mealCategory = "Breakfast", calories = 320, proteinG = 11.0, carbsG = 58.0, fatG = 4.0)
            ),
            todayWaterMl = 500
        )
        assertTrue(gap.proteinRemainingG == 129)
        assertTrue(gap.actionableSuggestions.any { it.contains("Paneer", ignoreCase = true) || it.contains("Dal", ignoreCase = true) })
    }

    @Test
    fun `firestore mappers obey zero-trust schema rules with no id field nulls or is-prefixed keys`() {
        val profileMap = FirestoreUserProfile.fromRoom(UserProfileEntity(hunterName = "Sung"), "uid_123").toCreateMap("uid_123")
        assertFalse(profileMap.containsKey("id"))
        assertEquals("uid_123", profileMap["userId"])
        assertFalse(profileMap.containsKey("allergies"))
        assertTrue(profileMap.keys.none { it.startsWith("is") && it.length > 2 && it[2].isUpperCase() })

        val foodMap = FirestoreSyncMapper.foodCreateMap(
            "uid_123",
            "food_1",
            FoodEntryEntity(dateKey = "2026-03-01", foodName = "Masala Dosa", servingSize = "1", mealCategory = "Breakfast", calories = 320, proteinG = 8.0, carbsG = 48.0, fatG = 10.0, isAiEstimate = true)
        )
        assertFalse(foodMap.containsKey("id"))
        assertTrue(foodMap.containsKey("aiEstimate"))
        assertFalse(foodMap.containsKey("isAiEstimate"))

        val routineMap = FirestoreSyncMapper.routineCreateMap(
            "uid_123",
            "rt_1",
            WorkoutRoutineEntity(name = "Push Day", focusArea = "Chest", estimatedMinutes = 45, difficulty = "Intermediate", isAiGenerated = true),
            listOf(RoutineExerciseEntity(routineId = 1, exerciseName = "Bench Press", category = "Chest", targetMuscle = "Pectorals", targetSets = 4, targetReps = 8))
        )
        assertFalse(routineMap.containsKey("id"))
        assertTrue(routineMap.containsKey("aiGenerated"))
        assertTrue(routineMap["exercises"] is List<*>)
    }
}
