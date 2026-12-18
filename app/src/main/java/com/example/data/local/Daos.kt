package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE id = :profileId LIMIT 1")
    fun observeProfile(profileId: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE id = :profileId LIMIT 1")
    suspend fun getProfile(profileId: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("DELETE FROM user_profiles WHERE id = :profileId")
    suspend fun deleteProfile(profileId: String)
}

@Dao
interface FoodDao {
    @Query("SELECT * FROM food_entries WHERE profileId = :profileId AND dateKey = :dateKey ORDER BY createdAt DESC")
    fun observeEntriesForDate(profileId: String, dateKey: String): Flow<List<FoodEntryEntity>>

    @Query("SELECT * FROM food_entries WHERE profileId = :profileId ORDER BY createdAt DESC LIMIT 200")
    fun observeAllEntries(profileId: String): Flow<List<FoodEntryEntity>>

    @Query("SELECT * FROM food_entries WHERE profileId = :profileId AND dateKey >= :startDateKey ORDER BY dateKey ASC")
    fun observeEntriesSince(profileId: String, startDateKey: String): Flow<List<FoodEntryEntity>>

    @Query("SELECT * FROM food_entries WHERE id = :id LIMIT 1")
    suspend fun getFoodEntryById(id: Long): FoodEntryEntity?

    @Query("SELECT COUNT(*) FROM food_entries WHERE profileId = :profileId AND dateKey = :dateKey AND LOWER(TRIM(foodName)) = LOWER(TRIM(:foodName)) AND mealCategory = :mealCategory AND calories = :calories")
    suspend fun countDuplicateFood(profileId: String, dateKey: String, foodName: String, mealCategory: String, calories: Int): Int

    @Query("SELECT COUNT(*) FROM food_entries WHERE profileId = :profileId AND syncId = :syncId AND syncId != ''")
    suspend fun countBySyncId(profileId: String, syncId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodEntry(entry: FoodEntryEntity): Long

    @Update
    suspend fun updateFoodEntry(entry: FoodEntryEntity)

    @Query("DELETE FROM food_entries WHERE id = :id")
    suspend fun deleteFoodEntry(id: Long)

    @Query("DELETE FROM food_entries WHERE profileId = :profileId")
    suspend fun deleteAllEntriesForProfile(profileId: String)

    @Query("SELECT * FROM saved_foods ORDER BY isSavedMeal DESC, isCustom DESC, name ASC")
    fun observeSavedFoods(): Flow<List<SavedFoodEntity>>

    @Query("SELECT COUNT(*) FROM saved_foods")
    suspend fun getSavedFoodCount(): Int

    @Query("SELECT COUNT(*) FROM saved_foods WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name))")
    suspend fun countSavedFoodByName(name: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedFood(food: SavedFoodEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedFoods(foods: List<SavedFoodEntity>)

    @Query("DELETE FROM saved_foods WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustomFood(id: Long)

    @Query("SELECT * FROM meal_plans WHERE profileId = :profileId ORDER BY dayOfWeek ASC, id ASC")
    fun observeMealPlans(profileId: String): Flow<List<MealPlanEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealPlanEntry(entry: MealPlanEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealPlanEntries(entries: List<MealPlanEntryEntity>)

    @Query("DELETE FROM meal_plans WHERE id = :id")
    suspend fun deleteMealPlanEntry(id: Long)

    @Query("DELETE FROM meal_plans WHERE profileId = :profileId")
    suspend fun deleteAllMealPlansForProfile(profileId: String)
}

@Dao
interface WaterDao {
    @Query("SELECT * FROM water_logs WHERE profileId = :profileId AND dateKey = :dateKey ORDER BY createdAt DESC")
    fun observeWaterForDate(profileId: String, dateKey: String): Flow<List<WaterLogEntity>>

    @Query("SELECT * FROM water_logs WHERE profileId = :profileId ORDER BY createdAt DESC LIMIT 200")
    suspend fun getAllWater(profileId: String): List<WaterLogEntity>

    @Query("SELECT COUNT(*) FROM water_logs WHERE profileId = :profileId AND syncId = :syncId AND syncId != ''")
    suspend fun countBySyncId(profileId: String, syncId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWater(log: WaterLogEntity): Long

    @Query("DELETE FROM water_logs WHERE id = :id")
    suspend fun deleteWater(id: Long)

    @Query("DELETE FROM water_logs WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM exercise_templates ORDER BY category ASC, name ASC")
    fun observeExerciseTemplates(): Flow<List<ExerciseTemplateEntity>>

    @Query("SELECT COUNT(*) FROM exercise_templates")
    suspend fun getExerciseTemplateCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseTemplates(list: List<ExerciseTemplateEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseTemplate(exercise: ExerciseTemplateEntity): Long

    @Query("UPDATE exercise_templates SET personalRecordWeightKg = :weightKg, personalRecordReps = :reps WHERE name = :name")
    suspend fun updateExercisePr(name: String, weightKg: Double, reps: Int)

    @Query("SELECT * FROM exercise_templates WHERE name = :name LIMIT 1")
    suspend fun getExerciseByName(name: String): ExerciseTemplateEntity?

    @Query("SELECT * FROM workout_routines WHERE profileId = :profileId ORDER BY createdAt DESC")
    fun observeRoutines(profileId: String): Flow<List<WorkoutRoutineEntity>>

    @Query("SELECT COUNT(*) FROM workout_routines WHERE profileId = :profileId AND syncId = :syncId AND syncId != ''")
    suspend fun countRoutineBySyncId(profileId: String, syncId: String): Int

    @Query("SELECT * FROM routine_exercises WHERE routineId = :routineId ORDER BY sortOrder ASC")
    fun observeRoutineExercises(routineId: Long): Flow<List<RoutineExerciseEntity>>

    @Query("SELECT * FROM routine_exercises")
    fun observeAllRoutineExercises(): Flow<List<RoutineExerciseEntity>>

    @Query("SELECT * FROM routine_exercises WHERE routineId = :routineId ORDER BY sortOrder ASC")
    suspend fun getRoutineExercises(routineId: Long): List<RoutineExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: WorkoutRoutineEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineExercises(exercises: List<RoutineExerciseEntity>)

    @Query("DELETE FROM workout_routines WHERE id = :routineId")
    suspend fun deleteRoutine(routineId: Long)

    @Query("DELETE FROM routine_exercises WHERE routineId = :routineId")
    suspend fun deleteRoutineExercises(routineId: Long)

    @Query("DELETE FROM workout_routines WHERE profileId = :profileId")
    suspend fun deleteAllRoutinesForProfile(profileId: String)

    @Query("SELECT * FROM workout_sessions WHERE profileId = :profileId ORDER BY completedAt DESC")
    fun observeWorkoutSessions(profileId: String): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT COUNT(*) FROM workout_sessions WHERE profileId = :profileId AND syncId = :syncId AND syncId != ''")
    suspend fun countSessionBySyncId(profileId: String, syncId: String): Int

    @Query("SELECT * FROM workout_sessions WHERE profileId = :profileId AND dateKey = :dateKey")
    fun observeSessionsForDate(profileId: String, dateKey: String): Flow<List<WorkoutSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutSession(session: WorkoutSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetLogs(logs: List<ExerciseSetLogEntity>)

    @Query("SELECT * FROM exercise_set_logs WHERE profileId = :profileId ORDER BY id DESC LIMIT 300")
    fun observeRecentSetLogs(profileId: String): Flow<List<ExerciseSetLogEntity>>

    @Query("DELETE FROM workout_sessions WHERE profileId = :profileId")
    suspend fun deleteAllSessionsForProfile(profileId: String)

    @Query("DELETE FROM exercise_set_logs WHERE profileId = :profileId")
    suspend fun deleteAllSetLogsForProfile(profileId: String)
}

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activity_records WHERE profileId = :profileId AND dateKey = :dateKey ORDER BY createdAt DESC")
    fun observeActivitiesForDate(profileId: String, dateKey: String): Flow<List<ActivityRecordEntity>>

    @Query("SELECT * FROM activity_records WHERE profileId = :profileId ORDER BY createdAt DESC LIMIT 100")
    fun observeAllActivities(profileId: String): Flow<List<ActivityRecordEntity>>

    @Query("SELECT COUNT(*) FROM activity_records WHERE profileId = :profileId AND syncId = :syncId AND syncId != ''")
    suspend fun countBySyncId(profileId: String, syncId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: ActivityRecordEntity): Long

    @Query("DELETE FROM activity_records WHERE id = :id")
    suspend fun deleteActivity(id: Long)

    @Query("DELETE FROM activity_records WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}

@Dao
interface BodyProgressDao {
    @Query("SELECT * FROM body_measurements WHERE profileId = :profileId ORDER BY createdAt DESC")
    fun observeMeasurements(profileId: String): Flow<List<BodyMeasurementEntity>>

    @Query("SELECT COUNT(*) FROM body_measurements WHERE profileId = :profileId AND syncId = :syncId AND syncId != ''")
    suspend fun countBySyncId(profileId: String, syncId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurement(measurement: BodyMeasurementEntity): Long

    @Query("DELETE FROM body_measurements WHERE id = :id")
    suspend fun deleteMeasurement(id: Long)

    @Query("DELETE FROM body_measurements WHERE profileId = :profileId")
    suspend fun deleteAllMeasurementsForProfile(profileId: String)

    @Query("SELECT * FROM progress_photos WHERE profileId = :profileId ORDER BY createdAt DESC")
    fun observeProgressPhotos(profileId: String): Flow<List<ProgressPhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgressPhoto(photo: ProgressPhotoEntity): Long

    @Query("DELETE FROM progress_photos WHERE id = :id")
    suspend fun deleteProgressPhoto(id: Long)

    @Query("DELETE FROM progress_photos WHERE profileId = :profileId")
    suspend fun deleteAllPhotosForProfile(profileId: String)
}

@Dao
interface RpgDao {
    @Query("SELECT * FROM xp_transactions WHERE profileId = :profileId ORDER BY createdAt DESC LIMIT 100")
    fun observeXpHistory(profileId: String): Flow<List<XpTransactionEntity>>

    @Query("SELECT COUNT(*) FROM xp_transactions WHERE profileId = :profileId AND actionKey = :actionKey")
    suspend fun countByActionKey(profileId: String, actionKey: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertXpTransaction(tx: XpTransactionEntity)

    @Query("DELETE FROM xp_transactions WHERE profileId = :profileId")
    suspend fun deleteAllXpForProfile(profileId: String)

    @Query("SELECT * FROM quests WHERE profileId = :profileId AND ((isWeekly = 0 AND periodKey = :dateKey) OR (isWeekly = 1 AND periodKey = :weekKey)) ORDER BY isWeekly ASC, id ASC")
    fun observeActiveQuests(profileId: String, dateKey: String, weekKey: String): Flow<List<QuestEntity>>

    @Query("SELECT * FROM quests WHERE profileId = :profileId AND periodKey = :periodKey AND isWeekly = :isWeekly")
    suspend fun getQuestsForPeriod(profileId: String, periodKey: String, isWeekly: Boolean): List<QuestEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuests(quests: List<QuestEntity>)

    @Update
    suspend fun updateQuest(quest: QuestEntity)

    @Query("DELETE FROM quests WHERE profileId = :profileId")
    suspend fun deleteAllQuestsForProfile(profileId: String)

    @Query("SELECT * FROM achievements WHERE profileId = :profileId ORDER BY isUnlocked DESC, id ASC")
    fun observeAchievements(profileId: String): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements WHERE profileId = :profileId")
    suspend fun getAchievements(profileId: String): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)

    @Update
    suspend fun updateAchievement(achievement: AchievementEntity)

    @Query("DELETE FROM achievements WHERE profileId = :profileId")
    suspend fun deleteAllAchievementsForProfile(profileId: String)
}

@Dao
interface AiChatDao {
    @Query("SELECT * FROM ai_chat_messages WHERE profileId = :profileId AND channel = :channel ORDER BY createdAt ASC")
    fun observeMessages(profileId: String, channel: String): Flow<List<AiChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(msg: AiChatMessageEntity): Long

    @Query("DELETE FROM ai_chat_messages WHERE profileId = :profileId AND channel = :channel")
    suspend fun clearChannel(profileId: String, channel: String)

    @Query("DELETE FROM ai_chat_messages WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}
