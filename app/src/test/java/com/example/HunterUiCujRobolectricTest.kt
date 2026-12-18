package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.repository.HunterRepository
import com.example.navigation.HunterAppScaffold
import com.example.ui.theme.HunterAiTheme
import com.example.ui.viewmodel.HunterViewModel
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h780dp-xhdpi")
class HunterUiCujRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var prefs: PreferencesRepository
    private lateinit var repository: HunterRepository
    private lateinit var viewModel: HunterViewModel

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        prefs = PreferencesRepository(context)
        repository = HunterRepository(db, prefs, PlaceholderAiRepository())
        viewModel = HunterViewModel(repository, prefs)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `complete onboarding food logging and tab navigation CUJ on 360dp screen`() {
        composeRule.setContent {
            HunterAiTheme {
                HunterAppScaffold(viewModel = viewModel)
            }
        }

        // Wait for SplashScreen 1000ms timer + state load to navigate to Welcome
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("welcome_get_started_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("welcome_get_started_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Complete Onboarding
        composeRule.onNodeWithTag("onboarding_name_input").performTextReplacement("Shadow Arjun")
        composeRule.onNodeWithTag("onboarding_complete_button").performScrollTo().performClick()

        // Wait for Dashboard
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("dashboard_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Shadow Arjun").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_add_food_button").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_scan_food_button").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_workout_button").assertIsDisplayed()

        // Log an Indian food entry manually via quick action
        composeRule.onNodeWithTag("quick_add_food_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("manual_food_name_input").performScrollTo().performTextInput("Paneer Bhurji")
        composeRule.onNodeWithTag("manual_food_calories_input").performScrollTo().performTextInput("280")
        composeRule.onNodeWithTag("manual_food_protein_input").performScrollTo().performTextInput("18")
        composeRule.onNodeWithTag("save_manual_food_btn").performScrollTo().performClick()

        // Returned to Dashboard and food calories + XP updated
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("dashboard_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        // Navigate across all bottom tabs on compact 360dp device without crash or overflow
        composeRule.onNodeWithTag("tab_nutrition").performClick()
        composeRule.waitUntil(timeoutMillis = 3000L) {
            composeRule.onAllNodesWithText("Paneer Bhurji").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("tab_workout").performClick()
        composeRule.waitUntil(timeoutMillis = 3000L) {
            composeRule.onAllNodesWithTag("workout_dashboard_list").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("tab_progress").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tab_quests").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tab_profile").performClick()
        composeRule.waitForIdle()
    }
}
