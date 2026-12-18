package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.AppDatabase
import com.example.data.local.FoodEntryEntity
import com.example.data.local.PreferencesRepository
import com.example.data.repository.HunterRepository
import com.example.domain.ActivityLevel
import com.example.domain.BiologicalSex
import com.example.domain.DietaryPreference
import com.example.domain.ExperienceLevel
import com.example.domain.FitnessCalculators
import com.example.domain.FitnessGoal
import com.example.domain.UnitSystem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var prefs: PreferencesRepository
    private lateinit var repository: HunterRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        prefs = PreferencesRepository(context)
        repository = HunterRepository(db, prefs, PlaceholderAiRepository())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `read app name from context`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("HUNTER AI", appName)
    }

    @Test
    fun `xp deduplication prevents duplicate rewards for same action key`() = runBlocking {
        repository.saveOnboardingProfile(
            profileId = "local_hunter",
            hunterName = "Test Hunter",
            email = "",
            age = 24,
            sex = BiologicalSex.MALE,
            heightCm = 175.0,
            currentWeightKg = 72.0,
            targetWeightKg = 70.0,
            experienceLevel = ExperienceLevel.BEGINNER,
            primaryGoal = FitnessGoal.BUILD_MUSCLE_LOSE_FAT,
            activityLevel = ActivityLevel.MODERATE,
            gymAvailable = true,
            trainingDaysPerWeek = 4,
            dietaryPreference = DietaryPreference.NON_VEGETARIAN,
            allergies = "",
            preferredUnits = UnitSystem.METRIC
        )

        repository.awardXpOnce("local_hunter", "test_action_1", 50, "First award")
        repository.awardXpOnce("local_hunter", "test_action_1", 50, "Duplicate award")

        val profile = db.userProfileDao().getProfile("local_hunter")
        assertNotNull(profile)
        assertEquals(50, profile?.totalXp)
        assertEquals(1, db.rpgDao().observeXpHistory("local_hunter").first().size)
    }

    @Test
    fun `logging and deleting food never deducts xp`() = runBlocking {
        repository.saveOnboardingProfile(
            profileId = "local_hunter",
            hunterName = "Nutrition Hunter",
            email = "",
            age = 26,
            sex = BiologicalSex.FEMALE,
            heightCm = 164.0,
            currentWeightKg = 60.0,
            targetWeightKg = 58.0,
            experienceLevel = ExperienceLevel.INTERMEDIATE,
            primaryGoal = FitnessGoal.FAT_LOSS,
            activityLevel = ActivityLevel.LIGHT,
            gymAvailable = false,
            trainingDaysPerWeek = 3,
            dietaryPreference = DietaryPreference.VEGETARIAN,
            allergies = "",
            preferredUnits = UnitSystem.METRIC
        )

        val dateKey = FitnessCalculators.todayDateKey()
        repository.awardXpOnce("local_hunter", "seed_xp", 40, "Baseline XP")
        repository.logFoodEntry(
            profileId = "local_hunter",
            entry = FoodEntryEntity(
                profileId = "local_hunter",
                dateKey = dateKey,
                foodName = "Idli (Steamed)",
                quantity = 3.0,
                servingSize = "3 pieces",
                mealCategory = "Breakfast",
                calories = 234,
                proteinG = 7.2,
                carbsG = 48.0,
                fatG = 1.2
            )
        )
        val entries = db.foodDao().observeEntriesForDate("local_hunter", dateKey).first()
        assertEquals(1, entries.size)
        val xpBeforeDelete = db.userProfileDao().getProfile("local_hunter")?.totalXp ?: 0

        repository.deleteFoodEntry("local_hunter", entries.first().id, dateKey)
        val xpAfterDelete = db.userProfileDao().getProfile("local_hunter")?.totalXp ?: 0
        assertEquals(xpBeforeDelete, xpAfterDelete)
    }

    @Test
    fun `demo mode isolates demo profile from local hunter data`() = runBlocking {
        repository.saveOnboardingProfile(
            profileId = "local_hunter",
            hunterName = "Real User",
            email = "",
            age = 28,
            sex = BiologicalSex.MALE,
            heightCm = 178.0,
            currentWeightKg = 76.0,
            targetWeightKg = 73.0,
            experienceLevel = ExperienceLevel.INTERMEDIATE,
            primaryGoal = FitnessGoal.BUILD_MUSCLE_LOSE_FAT,
            activityLevel = ActivityLevel.MODERATE,
            gymAvailable = true,
            trainingDaysPerWeek = 4,
            dietaryPreference = DietaryPreference.NON_VEGETARIAN,
            allergies = "",
            preferredUnits = UnitSystem.METRIC
        )

        repository.activateDemoMode()
        val demoProfile = db.userProfileDao().getProfile("demo_hunter")
        val realProfile = db.userProfileDao().getProfile("local_hunter")
        assertNotNull(demoProfile)
        assertNotNull(realProfile)
        assertEquals("Real User", realProfile?.hunterName)
        assertEquals(0, realProfile?.totalXp)

        repository.exitDemoMode()
        val session = prefs.preferencesFlow.first()
        assertEquals("local_hunter", session.activeProfileId)
        assertEquals(false, session.isDemoMode)
        assertNull(db.foodDao().observeTodayFirstOrNullCheck(session.activeProfileId))
    }

    @Test
    fun `food entries workouts body measurements and xp persist across database restart`() = runBlocking {
        val dbName = "hunter_restart_test_${System.nanoTime()}.db"
        context.deleteDatabase(dbName)

        val diskDb1 = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .build()
        val repo1 = HunterRepository(diskDb1, prefs, PlaceholderAiRepository())

        repo1.saveOnboardingProfile(
            profileId = "local_hunter",
            hunterName = "Sung Persistence",
            email = "sung@hunter.local",
            age = 25,
            sex = BiologicalSex.MALE,
            heightCm = 176.0,
            currentWeightKg = 75.0,
            targetWeightKg = 72.0,
            experienceLevel = ExperienceLevel.INTERMEDIATE,
            primaryGoal = FitnessGoal.BUILD_MUSCLE_LOSE_FAT,
            activityLevel = ActivityLevel.MODERATE,
            gymAvailable = true,
            trainingDaysPerWeek = 4,
            dietaryPreference = DietaryPreference.NON_VEGETARIAN,
            allergies = "",
            preferredUnits = UnitSystem.METRIC
        )

        val today = FitnessCalculators.todayDateKey()
        repo1.logFoodEntry(
            profileId = "local_hunter",
            entry = FoodEntryEntity(
                profileId = "local_hunter",
                dateKey = today,
                foodName = "Masala Dosa",
                quantity = 2.0,
                servingSize = "2 dosas",
                mealCategory = "Breakfast",
                calories = 420,
                proteinG = 10.0,
                carbsG = 66.0,
                fatG = 12.0
            )
        )
        repo1.addWater("local_hunter", 500)
        repo1.completeWorkoutSession(
            profileId = "local_hunter",
            routineName = "Shadow Upper Strike",
            durationMinutes = 42,
            setLogs = listOf(
                com.example.data.local.ExerciseSetLogEntity(
                    sessionId = 0,
                    profileId = "local_hunter",
                    dateKey = today,
                    exerciseName = "Barbell Bench Press",
                    setNumber = 1,
                    weightKg = 65.0,
                    reps = 8,
                    restSeconds = 90
                )
            ),
            intensity = "High"
        )
        repo1.addBodyMeasurement(
            profileId = "local_hunter",
            weightKg = 74.2,
            waistCm = 81.5,
            chestCm = 101.0,
            armCm = 36.0,
            thighCm = 56.0,
            notes = "Post-session weigh-in"
        )
        val xpBeforeRestart = diskDb1.userProfileDao().getProfile("local_hunter")?.totalXp ?: 0
        assertEquals(true, xpBeforeRestart > 0)
        diskDb1.close()

        // Simulate app process restart by opening a fresh Room instance against the same SQLite file
        val diskDb2 = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .build()
        try {
            val reloadedProfile = diskDb2.userProfileDao().getProfile("local_hunter")
            assertNotNull(reloadedProfile)
            assertEquals("Sung Persistence", reloadedProfile?.hunterName)
            assertEquals(74.2, reloadedProfile?.currentWeightKg ?: 0.0, 0.01)
            assertEquals(xpBeforeRestart, reloadedProfile?.totalXp)

            val reloadedFood = diskDb2.foodDao().observeEntriesForDate("local_hunter", today).first()
            assertEquals(1, reloadedFood.size)
            assertEquals("Masala Dosa", reloadedFood.first().foodName)

            val reloadedWater = diskDb2.waterDao().observeWaterForDate("local_hunter", today).first()
            assertEquals(500, reloadedWater.sumOf { it.amountMl })

            val reloadedWorkouts = diskDb2.workoutDao().observeWorkoutSessions("local_hunter").first()
            assertEquals(1, reloadedWorkouts.size)
            assertEquals(1, reloadedWorkouts.first().prsBrokenCount)
            assertEquals(65.0, diskDb2.workoutDao().getExerciseByName("Barbell Bench Press")?.personalRecordWeightKg ?: 0.0, 0.01)

            val reloadedMeasurements = diskDb2.bodyProgressDao().observeMeasurements("local_hunter").first()
            assertEquals(2, reloadedMeasurements.size) // Initial onboarding + post-session weigh-in
        } finally {
            diskDb2.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun `complete user journey advances from E rank to D rank and excludes prior week from weekly quests`() = runBlocking {
        repository.saveOnboardingProfile(
            profileId = "local_hunter",
            hunterName = "Jinwoo Test",
            email = "",
            age = 24,
            sex = BiologicalSex.MALE,
            heightCm = 178.0,
            currentWeightKg = 74.0,
            targetWeightKg = 74.0,
            experienceLevel = ExperienceLevel.BEGINNER,
            primaryGoal = FitnessGoal.STRENGTH_ENDURANCE,
            activityLevel = ActivityLevel.MODERATE,
            gymAvailable = true,
            trainingDaysPerWeek = 4,
            dietaryPreference = DietaryPreference.NON_VEGETARIAN,
            allergies = "",
            preferredUnits = UnitSystem.METRIC
        )

        // Seed a workout & activity 14 days ago (different week) and verify current week quests ignore them
        val twoWeeksAgo = FitnessCalculators.dateKeyDaysAgo(14)
        db.workoutDao().insertWorkoutSession(
            com.example.data.local.WorkoutSessionEntity(
                profileId = "local_hunter",
                dateKey = twoWeeksAgo,
                routineName = "Old Week Session",
                durationMinutes = 60,
                totalSetsCompleted = 10,
                totalVolumeKg = 1500.0,
                estimatedCaloriesBurned = 300,
                prsBrokenCount = 0
            )
        )
        db.activityDao().insertActivity(
            com.example.data.local.ActivityRecordEntity(
                profileId = "local_hunter",
                dateKey = twoWeeksAgo,
                activityType = "Running",
                durationMinutes = 70,
                intensity = "Moderate",
                steps = 9000,
                estimatedCaloriesBurned = 500,
                notes = "Old week run"
            )
        )

        val today = FitnessCalculators.todayDateKey()
        val weekKey = FitnessCalculators.currentWeekKey()

        // Log 3 meals reaching protein target
        repeat(3) { idx ->
            repository.logFoodEntry(
                profileId = "local_hunter",
                entry = FoodEntryEntity(
                    profileId = "local_hunter",
                    dateKey = today,
                    foodName = "Chicken Breast Bowl #$idx",
                    quantity = 1.0,
                    servingSize = "200g",
                    mealCategory = "Lunch",
                    calories = 330,
                    proteinG = 50.0,
                    carbsG = 15.0,
                    fatG = 6.0
                )
            )
        }

        // Complete 1 workout with a PR + 30 min cardio
        repository.completeWorkoutSession(
            profileId = "local_hunter",
            routineName = "Dungeon Push",
            durationMinutes = 35,
            setLogs = listOf(
                com.example.data.local.ExerciseSetLogEntity(
                    sessionId = 0,
                    profileId = "local_hunter",
                    dateKey = today,
                    exerciseName = "Barbell Bench Press",
                    setNumber = 1,
                    weightKg = 70.0,
                    reps = 5,
                    restSeconds = 90
                )
            ),
            intensity = "High"
        )
        repository.logActivityRecord("local_hunter", "Running", 30, "High", 4000, "Conditioning")

        // Verify weekly quests count ONLY this week (1 workout, not 2; 65 active min, not 135)
        val quests = db.rpgDao().observeActiveQuests("local_hunter", today, weekKey).first()
        val weeklyWorkouts = quests.first { it.code == "WEEKLY_WORKOUTS_3" }
        val weeklyCardio = quests.first { it.code == "WEEKLY_CARDIO_90" }
        assertEquals(1, weeklyWorkouts.currentValue)
        assertEquals(65, weeklyCardio.currentValue)
        assertEquals(false, weeklyCardio.isCompleted)

        // Earn remaining XP to cross 720 XP threshold for Level 5 / D Rank
        val levelEvent = repository.awardXpOnce("local_hunter", "dungeon_boss_clear", 450, "Cleared Red Gate Boss")
        assertNotNull(levelEvent)
        val profile = db.userProfileDao().getProfile("local_hunter")!!
        val progress = FitnessCalculators.calculateLevelProgress(profile.totalXp)
        assertEquals(true, progress.level >= 5)
        assertEquals(com.example.domain.HunterRank.D_RANK, progress.rank)

        // Verify D-Rank achievement unlocked automatically
        val rankDAch = db.rpgDao().getAchievements("local_hunter").first { it.id == "local_hunter_rank_d" }
        assertEquals(true, rankDAch.isUnlocked)
    }
}

private suspend fun com.example.data.local.FoodDao.observeTodayFirstOrNullCheck(profileId: String): FoodEntryEntity? {
    return observeAllEntries(profileId).first().firstOrNull()
}

