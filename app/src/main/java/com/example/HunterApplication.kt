package com.example

import android.app.Application
import com.example.data.ai.AiRepository
import com.example.data.ai.GeminiAiRepository
import com.example.data.firebase.FirestoreSyncRepository
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.repository.HunterRepository

class HunterApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(this) }
    val aiRepository: AiRepository by lazy { GeminiAiRepository() }
    val firestoreSyncRepository: FirestoreSyncRepository by lazy { FirestoreSyncRepository(this) }
    val hunterRepository: HunterRepository by lazy {
        HunterRepository(
            db = database,
            prefs = preferencesRepository,
            aiRepository = aiRepository,
            firestoreSync = firestoreSyncRepository
        )
    }
}
