package com.example.data.firebase

import android.content.Context
import com.example.R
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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.tasks.await

data class CloudSyncPullBundle(
    val profile: UserProfileEntity?,
    val foods: List<FoodEntryEntity>,
    val savedFoods: List<SavedFoodEntity>,
    val waters: List<WaterLogEntity>,
    val routines: List<Pair<WorkoutRoutineEntity, List<RoutineExerciseEntity>>>,
    val sessions: List<WorkoutSessionEntity>,
    val activities: List<ActivityRecordEntity>,
    val measurements: List<BodyMeasurementEntity>,
    val xpTransactions: List<XpTransactionEntity>,
    val quests: List<QuestEntity>,
    val achievements: List<AchievementEntity>
)

class FirestoreSyncRepository(
    context: Context,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
    }

    private fun requireUid(): String? = auth.currentUser?.uid?.takeIf { it.isNotBlank() }

    fun observeCloudProfile(): Flow<FirestoreUserProfile?> {
        val uid = requireUid() ?: return callbackFlow {
            trySend(null)
            close()
        }
        val path = "users/$uid"
        return callbackFlow {
            val reg = firestore.collection("users").document(uid)
                .addSnapshotListener { snap, err ->
                    if (err != null) {
                        close(err)
                        return@addSnapshotListener
                    }
                    trySend(snap?.toObject(FirestoreUserProfile::class.java))
                }
            awaitClose { reg.remove() }
        }.catch { e ->
            if (e is CancellationException) throw e
            val ffe = e as? FirebaseFirestoreException
            if (ffe?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                FirestoreErrorHandler.logNonFatal(ffe, OperationType.GET, path, auth)
            }
            emit(null)
        }
    }

    suspend fun upsertProfile(profile: UserProfileEntity) {
        val uid = requireUid() ?: return
        val path = "users/$uid"
        try {
            val docRef = firestore.collection("users").document(uid)
            val snap = docRef.get().await()
            val model = FirestoreUserProfile.fromRoom(profile, uid)
            if (snap.exists()) {
                docRef.update(model.toUpdateMap()).await()
            } else {
                docRef.set(model.toCreateMap(uid)).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logNonFatal(e, OperationType.WRITE, path, auth)
        }
    }

    suspend fun pushFoodEntry(entry: FoodEntryEntity, syncId: String) {
        val uid = requireUid() ?: return
        val docId = FirestoreSyncMapper.sanitizeDocId(syncId)
        val path = "users/$uid/foodEntries/$docId"
        try {
            val docRef = firestore.collection("users").document(uid).collection("foodEntries").document(docId)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                docRef.set(FirestoreSyncMapper.foodCreateMap(uid, docId, entry)).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logNonFatal(e, OperationType.CREATE, path, auth)
        }
    }

    suspend fun deleteFoodEntryBySyncId(syncId: String) {
        val uid = requireUid() ?: return
        if (syncId.isBlank()) return
        val docId = FirestoreSyncMapper.sanitizeDocId(syncId)
        try {
            firestore.collection("users").document(uid).collection("foodEntries").document(docId).delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logNonFatal(e, OperationType.DELETE, "users/$uid/foodEntries/$docId", auth)
        }
    }

    suspend fun pushSavedFood(food: SavedFoodEntity, syncId: String) {
        val uid = requireUid() ?: return
        val docId = FirestoreSyncMapper.sanitizeDocId(syncId)
        try {
            val docRef = firestore.collection("users").document(uid).collection("savedFoods").document(docId)
            if (!docRef.get().await().exists()) {
                docRef.set(FirestoreSyncMapper.savedFoodCreateMap(uid, docId, food)).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logNonFatal(e, OperationType.CREATE, "users/$uid/savedFoods/$docId", auth)
        }
    }

    suspend fun pushWaterLog(water: WaterLogEntity, syncId: String) {
        val uid = requireUid() ?: return
        val docId = FirestoreSyncMapper.sanitizeDocId(syncId)
        try {
            val docRef = firestore.collection("users").document(uid).collection("waterLogs").document(docId)
            if (!docRef.get().await().exists()) {
                docRef.set(FirestoreSyncMapper.waterCreateMap(uid, docId, water)).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logNonFatal(e, OperationType.CREATE, "users/$uid/waterLogs/$docId", auth)
        }
    }

    suspend fun pushRoutine(routine: WorkoutRoutineEntity, exercises: List<RoutineExerciseEntity>, syncId: String) {
        val uid = requireUid() ?: return
        val docId = FirestoreSyncMapper.sanitizeDocId(syncId)
        try {
            val docRef = firestore.collection("users").document(uid).collection("workoutRoutines").document(docId)
            if (!docRef.get().await().exists()) {
                docRef.set(FirestoreSyncMapper.routineCreateMap(uid, docId, routine, exercises)).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logNonFatal(e, OperationType.CREATE, "users/$uid/workoutRoutines/$docId", auth)
        }
    }

    suspend fun pushWorkoutSession(session: WorkoutSessionEntity, syncId: String) {
        val uid = requireUid() ?: return
        val docId = FirestoreSyncMapper.sanitizeDocId(syncId)
        try {
            val docRef = firestore.collection("users").document(uid).collection("workoutSessions").document(docId)
            if (!docRef.get().await().exists()) {
                docRef.set(FirestoreSyncMapper.sessionCreateMap(uid, docId, session)).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logNonFatal(e, OperationType.CREATE, "users/$uid/workoutSessions/$docId", auth)
        }
    }

    suspend fun pushActivity(activity: ActivityRecordEntity, syncId: String) {
        val uid = requireUid() ?: return
        val docId = FirestoreSyncMapper.sanitizeDocId(syncId)
        try {
            val docRef = firestore.collection("users").document(uid).collection("activities").document(docId)
            if (!docRef.get().await().exists()) {
                docRef.set(FirestoreSyncMapper.activityCreateMap(uid, docId, activity)).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logNonFatal(e, OperationType.CREATE, "users/$uid/activities/$docId", auth)
        }
    }

    suspend fun pushMeasurement(m: BodyMeasurementEntity, syncId: String) {
        val uid = requireUid() ?: return
        val docId = FirestoreSyncMapper.sanitizeDocId(syncId)
        try {
            val docRef = firestore.collection("users").document(uid).collection("measurements").document(docId)
            if (!docRef.get().await().exists()) {
                docRef.set(FirestoreSyncMapper.measurementCreateMap(uid, docId, m)).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logNonFatal(e, OperationType.CREATE, "users/$uid/measurements/$docId", auth)
        }
    }

    suspend fun pushXpTransaction(tx: XpTransactionEntity) {
        val uid = requireUid() ?: return
        val docId = FirestoreSyncMapper.sanitizeDocId(tx.actionKey)
        try {
            val docRef = firestore.collection("users").document(uid).collection("xpTransactions").document(docId)
            // xpTransactions is append-only in firestore.rules (allow update: if false)
            if (!docRef.get().await().exists()) {
                docRef.set(FirestoreSyncMapper.xpCreateMap(uid, tx)).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logNonFatal(e, OperationType.CREATE, "users/$uid/xpTransactions/$docId", auth)
        }
    }

    suspend fun pushQuest(quest: QuestEntity) {
        val uid = requireUid() ?: return
        val docId = FirestoreSyncMapper.sanitizeDocId("${quest.periodKey}_${quest.code}")
        try {
            val docRef = firestore.collection("users").document(uid).collection("quests").document(docId)
            if (docRef.get().await().exists()) {
                docRef.update(FirestoreSyncMapper.questUpdateMap(quest)).await()
            } else {
                docRef.set(FirestoreSyncMapper.questCreateMap(uid, quest)).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logNonFatal(e, OperationType.WRITE, "users/$uid/quests/$docId", auth)
        }
    }

    suspend fun pushAchievement(ach: AchievementEntity) {
        val uid = requireUid() ?: return
        val code = FirestoreSyncMapper.sanitizeDocId(ach.id.substringAfter("${ach.profileId}_", ach.id))
        try {
            val docRef = firestore.collection("users").document(uid).collection("achievements").document(code)
            if (docRef.get().await().exists()) {
                docRef.update(FirestoreSyncMapper.achievementUpdateMap(ach)).await()
            } else {
                docRef.set(FirestoreSyncMapper.achievementCreateMap(uid, ach)).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logNonFatal(e, OperationType.WRITE, "users/$uid/achievements/$code", auth)
        }
    }

    suspend fun pullAllUserData(localProfileId: String): CloudSyncPullBundle? {
        val uid = requireUid() ?: return null
        val userDocRef = firestore.collection("users").document(uid)
        return try {
            val profileSnap = userDocRef.get().await()
            val profile = profileSnap.toObject(FirestoreUserProfile::class.java)?.toRoomEntity(localProfileId)

            val foods = userDocRef.collection("foodEntries").get().await().documents.mapNotNull { doc ->
                doc.data?.let { FirestoreSyncMapper.foodFromMap(it, localProfileId).copy(syncId = doc.id) }
            }

            val savedFoods = userDocRef.collection("savedFoods").get().await().documents.mapNotNull { doc ->
                val d = doc.data ?: return@mapNotNull null
                SavedFoodEntity(
                    syncId = doc.id,
                    name = (d["name"] as? String).orEmpty(),
                    defaultServingSize = (d["defaultServingSize"] as? String) ?: "1 serving",
                    calories = (d["calories"] as? Number)?.toInt() ?: 0,
                    proteinG = (d["proteinG"] as? Number)?.toDouble() ?: 0.0,
                    carbsG = (d["carbsG"] as? Number)?.toDouble() ?: 0.0,
                    fatG = (d["fatG"] as? Number)?.toDouble() ?: 0.0,
                    categoryHint = (d["categoryHint"] as? String) ?: "Other",
                    isIndianFood = (d["indianFood"] as? Boolean) ?: true,
                    isCustom = (d["customFood"] as? Boolean) ?: true,
                    isSavedMeal = (d["savedMeal"] as? Boolean) ?: false,
                    recipeIngredients = (d["recipeIngredients"] as? String).orEmpty()
                )
            }

            val waters = userDocRef.collection("waterLogs").get().await().documents.mapNotNull { doc ->
                val d = doc.data ?: return@mapNotNull null
                WaterLogEntity(
                    profileId = localProfileId,
                    syncId = doc.id,
                    dateKey = (d["dateKey"] as? String).orEmpty(),
                    amountMl = (d["amountMl"] as? Number)?.toInt() ?: 0
                )
            }

            val routines = userDocRef.collection("workoutRoutines").get().await().documents.mapNotNull { doc ->
                val d = doc.data ?: return@mapNotNull null
                val routine = WorkoutRoutineEntity(
                    profileId = localProfileId,
                    syncId = doc.id,
                    name = (d["name"] as? String).orEmpty(),
                    focusArea = (d["focusArea"] as? String) ?: "Full Body",
                    estimatedMinutes = (d["estimatedMinutes"] as? Number)?.toInt() ?: 45,
                    difficulty = (d["difficulty"] as? String) ?: "Intermediate",
                    isAiGenerated = (d["aiGenerated"] as? Boolean) ?: false
                )
                @Suppress("UNCHECKED_CAST")
                val rawExercises = d["exercises"] as? List<Map<String, Any?>> ?: emptyList()
                val exList = rawExercises.mapIndexed { idx, ex ->
                    RoutineExerciseEntity(
                        routineId = 0L,
                        exerciseName = (ex["exerciseName"] as? String).orEmpty(),
                        category = (ex["category"] as? String) ?: "Full body",
                        targetMuscle = (ex["targetMuscle"] as? String) ?: "Full body",
                        targetSets = (ex["targetSets"] as? Number)?.toInt() ?: 3,
                        targetReps = (ex["targetReps"] as? Number)?.toInt() ?: 10,
                        targetWeightKg = (ex["targetWeightKg"] as? Number)?.toDouble() ?: 0.0,
                        restSeconds = (ex["restSeconds"] as? Number)?.toInt() ?: 60,
                        sortOrder = (ex["sortOrder"] as? Number)?.toInt() ?: idx
                    )
                }
                routine to exList
            }

            val sessions = userDocRef.collection("workoutSessions").get().await().documents.mapNotNull { doc ->
                val d = doc.data ?: return@mapNotNull null
                WorkoutSessionEntity(
                    profileId = localProfileId,
                    syncId = doc.id,
                    dateKey = (d["dateKey"] as? String).orEmpty(),
                    routineName = (d["routineName"] as? String).orEmpty(),
                    durationMinutes = (d["durationMinutes"] as? Number)?.toInt() ?: 30,
                    totalSetsCompleted = (d["totalSetsCompleted"] as? Number)?.toInt() ?: 0,
                    totalVolumeKg = (d["totalVolumeKg"] as? Number)?.toDouble() ?: 0.0,
                    estimatedCaloriesBurned = (d["estimatedCaloriesBurned"] as? Number)?.toInt() ?: 0,
                    prsBrokenCount = (d["prsBrokenCount"] as? Number)?.toInt() ?: 0,
                    notes = (d["notes"] as? String).orEmpty(),
                    completedAt = (d["completedAtMs"] as? Number)?.toLong() ?: System.currentTimeMillis()
                )
            }

            val activities = userDocRef.collection("activities").get().await().documents.mapNotNull { doc ->
                val d = doc.data ?: return@mapNotNull null
                ActivityRecordEntity(
                    profileId = localProfileId,
                    syncId = doc.id,
                    dateKey = (d["dateKey"] as? String).orEmpty(),
                    activityType = (d["activityType"] as? String) ?: "Walking",
                    durationMinutes = (d["durationMinutes"] as? Number)?.toInt() ?: 20,
                    intensity = (d["intensity"] as? String) ?: "Moderate",
                    steps = (d["steps"] as? Number)?.toInt() ?: 0,
                    estimatedCaloriesBurned = (d["estimatedCaloriesBurned"] as? Number)?.toInt() ?: 0,
                    notes = (d["notes"] as? String).orEmpty()
                )
            }

            val measurements = userDocRef.collection("measurements").get().await().documents.mapNotNull { doc ->
                val d = doc.data ?: return@mapNotNull null
                BodyMeasurementEntity(
                    profileId = localProfileId,
                    syncId = doc.id,
                    dateKey = (d["dateKey"] as? String).orEmpty(),
                    weightKg = (d["weightKg"] as? Number)?.toDouble() ?: 70.0,
                    bmi = (d["bmi"] as? Number)?.toDouble() ?: 22.0,
                    waistCm = (d["waistCm"] as? Number)?.toDouble(),
                    chestCm = (d["chestCm"] as? Number)?.toDouble(),
                    armCm = (d["armCm"] as? Number)?.toDouble(),
                    thighCm = (d["thighCm"] as? Number)?.toDouble(),
                    notes = (d["notes"] as? String).orEmpty()
                )
            }

            val xpList = userDocRef.collection("xpTransactions").get().await().documents.mapNotNull { doc ->
                val d = doc.data ?: return@mapNotNull null
                XpTransactionEntity(
                    profileId = localProfileId,
                    actionKey = (d["actionKey"] as? String) ?: doc.id,
                    amount = (d["amount"] as? Number)?.toInt() ?: 0,
                    reason = (d["reason"] as? String).orEmpty(),
                    dateKey = (d["dateKey"] as? String).orEmpty()
                )
            }

            val quests = userDocRef.collection("quests").get().await().documents.mapNotNull { doc ->
                val d = doc.data ?: return@mapNotNull null
                QuestEntity(
                    profileId = localProfileId,
                    periodKey = (d["periodKey"] as? String).orEmpty(),
                    code = (d["code"] as? String).orEmpty(),
                    title = (d["title"] as? String).orEmpty(),
                    description = (d["description"] as? String).orEmpty(),
                    difficulty = (d["difficulty"] as? String) ?: "D-Rank",
                    xpReward = (d["xpReward"] as? Number)?.toInt() ?: 20,
                    targetValue = (d["targetValue"] as? Number)?.toInt() ?: 1,
                    currentValue = (d["currentValue"] as? Number)?.toInt() ?: 0,
                    isCompleted = (d["completed"] as? Boolean) ?: false,
                    isWeekly = (d["weekly"] as? Boolean) ?: false,
                    expiresAtLabel = (d["expiresAtLabel"] as? String).orEmpty()
                )
            }

            val achievements = userDocRef.collection("achievements").get().await().documents.mapNotNull { doc ->
                val d = doc.data ?: return@mapNotNull null
                val achCode = (d["achievementCode"] as? String) ?: doc.id
                AchievementEntity(
                    id = "${localProfileId}_$achCode",
                    profileId = localProfileId,
                    title = (d["title"] as? String).orEmpty(),
                    description = (d["description"] as? String).orEmpty(),
                    titleReward = (d["titleReward"] as? String).orEmpty(),
                    xpBonus = (d["xpBonus"] as? Number)?.toInt() ?: 20,
                    isUnlocked = (d["unlocked"] as? Boolean) ?: false,
                    unlockedAt = (d["unlockedAtMs"] as? Number)?.toLong()
                )
            }

            CloudSyncPullBundle(
                profile = profile,
                foods = foods,
                savedFoods = savedFoods,
                waters = waters,
                routines = routines,
                sessions = sessions,
                activities = activities,
                measurements = measurements,
                xpTransactions = xpList,
                quests = quests,
                achievements = achievements
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logNonFatal(e, OperationType.LIST, "users/$uid", auth)
            null
        }
    }

    suspend fun deleteAllUserCloudData() {
        val uid = requireUid() ?: return
        val userDoc = firestore.collection("users").document(uid)
        val subcollections = listOf(
            "foodEntries", "savedFoods", "waterLogs", "workoutRoutines",
            "workoutSessions", "activities", "measurements", "xpTransactions",
            "quests", "achievements"
        )
        try {
            for (sub in subcollections) {
                val docs = userDoc.collection(sub).get().await().documents
                for (chunk in docs.chunked(400)) {
                    val batch = firestore.batch()
                    chunk.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }
            userDoc.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logNonFatal(e, OperationType.DELETE, "users/$uid", auth)
        }
    }
}
