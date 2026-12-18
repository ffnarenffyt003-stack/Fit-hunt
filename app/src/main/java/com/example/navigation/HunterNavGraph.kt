package com.example.navigation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.LevelUpCelebrationDialog
import com.example.ui.components.StatusSnackbarBanner
import com.example.ui.components.WorkoutSummaryDialog
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.ActiveWorkoutScreen
import com.example.ui.screens.ActivityTrackerScreen
import com.example.ui.screens.AddFoodManuallyScreen
import com.example.ui.screens.AiDietitianScreen
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BodyTransformationScreen
import com.example.ui.screens.CreateWorkoutScreen
import com.example.ui.screens.DailyQuestsScreen
import com.example.ui.screens.ExerciseLibraryScreen
import com.example.ui.screens.FoodDiaryScreen
import com.example.ui.screens.FoodPhotoRecognitionScreen
import com.example.ui.screens.HunterAiAssistantScreen
import com.example.ui.screens.HunterDashboardScreen
import com.example.ui.screens.HunterStatusScreen
import com.example.ui.screens.NutritionDetailsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PrivacyDataScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.ThemeSelectionScreen
import com.example.ui.screens.WeeklyChallengesScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.screens.WorkoutDashboardScreen
import com.example.ui.theme.HunterTheme
import com.example.ui.viewmodel.HunterViewModel

object HunterRoutes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val ONBOARDING = "onboarding"
    const val AUTH = "auth"
    const val DASHBOARD = "dashboard"
    const val FOOD_DIARY = "food_diary"
    const val FOOD_PHOTO = "food_photo"
    const val ADD_FOOD = "add_food"
    const val NUTRITION_DETAILS = "nutrition_details"
    const val AI_DIETITIAN = "ai_dietitian"
    const val WORKOUT_DASHBOARD = "workout_dashboard"
    const val EXERCISE_LIBRARY = "exercise_library"
    const val CREATE_WORKOUT = "create_workout"
    const val ACTIVE_WORKOUT = "active_workout/{routineId}"
    const val ACTIVITY_TRACKER = "activity_tracker"
    const val BODY_TRANSFORMATION = "body_transformation"
    const val ANALYTICS = "analytics"
    const val DAILY_QUESTS = "daily_quests"
    const val WEEKLY_CHALLENGES = "weekly_challenges"
    const val ACHIEVEMENTS = "achievements"
    const val HUNTER_STATUS = "hunter_status"
    const val AI_ASSISTANT = "ai_assistant"
    const val THEME_SELECTION = "theme_selection"
    const val SETTINGS = "settings"
    const val PRIVACY_DATA = "privacy_data"

    fun activeWorkout(routineId: Long): String = "active_workout/$routineId"
}

private data class TopNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

private val bottomTabs = listOf(
    TopNavTab(HunterRoutes.DASHBOARD, "Home", Icons.Default.Home, "tab_home"),
    TopNavTab(HunterRoutes.FOOD_DIARY, "Food", Icons.Default.Restaurant, "tab_nutrition"),
    TopNavTab(HunterRoutes.WORKOUT_DASHBOARD, "Train", Icons.Default.FitnessCenter, "tab_workout"),
    TopNavTab(HunterRoutes.BODY_TRANSFORMATION, "Body", Icons.Default.MonitorWeight, "tab_progress"),
    TopNavTab(HunterRoutes.DAILY_QUESTS, "Quests", Icons.Default.Assignment, "tab_quests"),
    TopNavTab(HunterRoutes.HUNTER_STATUS, "Hunter", Icons.Default.Person, "tab_profile")
)

@Composable
fun HunterAppScaffold(
    viewModel: HunterViewModel,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentFirebaseUser by viewModel.currentFirebaseUser.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val levelUpEvent by viewModel.levelUpEvent.collectAsStateWithLifecycle()
    val lastWorkoutSummary by viewModel.lastWorkoutSummary.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val foodAnalysisLoading by viewModel.foodAnalysisLoading.collectAsStateWithLifecycle()
    val foodAnalysisResult by viewModel.foodAnalysisResult.collectAsStateWithLifecycle()
    val foodAnalysisError by viewModel.foodAnalysisError.collectAsStateWithLifecycle()
    val aiLoading by viewModel.aiLoading.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()
    val streamingHunterReply by viewModel.streamingHunterReply.collectAsStateWithLifecycle()
    val streamingDietitianReply by viewModel.streamingDietitianReply.collectAsStateWithLifecycle()
    val generatedDietPlan by viewModel.generatedDietPlan.collectAsStateWithLifecycle()
    val generatedWorkout by viewModel.generatedWorkout.collectAsStateWithLifecycle()
    val weeklyReport by viewModel.weeklyAiReport.collectAsStateWithLifecycle()
    val exportedJson by viewModel.exportedJson.collectAsStateWithLifecycle()
    val isCloudLinked = currentFirebaseUser != null

    var pendingAuthName by remember { mutableStateOf("") }
    var pendingAuthEmail by remember { mutableStateOf("") }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDayIfNeeded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showMainChrome = currentRoute in bottomTabs.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp
        val ext = HunterTheme.extended

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showMainChrome && !useRail) {
                    NavigationBar(
                        modifier = Modifier.navigationBarsPadding(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = navBackStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(navController, tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (showMainChrome) {
                    FloatingActionButton(
                        onClick = { navController.navigate(HunterRoutes.AI_ASSISTANT) },
                        containerColor = ext.accentGlow,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_hunter_ai")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Open HUNTER AI Assistant")
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .then(if (showMainChrome) Modifier.statusBarsPadding() else Modifier)
            ) {
                if (showMainChrome && useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        bottomTabs.forEach { tab ->
                            val selected = navBackStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(navController, tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = HunterRoutes.SPLASH,
                        enterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 16 } },
                        exitTransition = { fadeOut(tween(180)) },
                        popEnterTransition = { fadeIn(tween(220)) },
                        popExitTransition = { fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { it / 16 } }
                    ) {
                        // 1. Splash Screen
                        composable(HunterRoutes.SPLASH) {
                            SplashScreen(
                                isLoaded = state.isLoaded,
                                onFinished = {
                                    val dest = when {
                                        state.prefs.hasCompletedOnboarding && state.profile != null -> HunterRoutes.DASHBOARD
                                        else -> HunterRoutes.WELCOME
                                    }
                                    navController.navigate(dest) {
                                        popUpTo(HunterRoutes.SPLASH) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 2. Welcome Screen
                        composable(HunterRoutes.WELCOME) {
                            WelcomeScreen(
                                onGetStarted = { navController.navigate(HunterRoutes.ONBOARDING) },
                                onLogin = { navController.navigate(HunterRoutes.AUTH) },
                                onTryDemoMode = {
                                    viewModel.activateDemoMode()
                                    navController.navigate(HunterRoutes.DASHBOARD) {
                                        popUpTo(HunterRoutes.WELCOME) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 4. Login & Registration Screen
                        composable(HunterRoutes.AUTH) {
                            AuthScreen(
                                isSyncing = isSyncing,
                                authError = authError,
                                onGoogleSignIn = {
                                    viewModel.signInWithGoogle(context.findActivity()) { hasProfile, name, email ->
                                        pendingAuthName = name
                                        pendingAuthEmail = email
                                        val dest = if (hasProfile) HunterRoutes.DASHBOARD else HunterRoutes.ONBOARDING
                                        navController.navigate(dest) {
                                            popUpTo(HunterRoutes.WELCOME) { inclusive = false }
                                        }
                                    }
                                },
                                onDismissAuthError = { viewModel.clearAuthError() },
                                onAuthComplete = { name, email ->
                                    pendingAuthName = name
                                    pendingAuthEmail = email
                                    viewModel.completeLocalSignIn(name, email)
                                    val dest = if (state.profile != null && state.prefs.hasCompletedOnboarding) {
                                        HunterRoutes.DASHBOARD
                                    } else {
                                        HunterRoutes.ONBOARDING
                                    }
                                    navController.navigate(dest) {
                                        popUpTo(HunterRoutes.WELCOME) { inclusive = false }
                                    }
                                },
                                onDemoMode = {
                                    viewModel.activateDemoMode()
                                    navController.navigate(HunterRoutes.DASHBOARD) {
                                        popUpTo(HunterRoutes.WELCOME) { inclusive = true }
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 3. Onboarding Screen
                        composable(HunterRoutes.ONBOARDING) {
                            OnboardingScreen(
                                existingProfile = state.profile,
                                initialEmail = pendingAuthEmail.ifBlank { state.profile?.email.orEmpty() },
                                initialName = pendingAuthName.ifBlank { state.profile?.hunterName.orEmpty() },
                                onSaveOnboarding = { name, email, age, sex, height, weight, targetW, exp, goal, act, gym, days, diet, allergies, units ->
                                    viewModel.saveOnboarding(
                                        name, email, age, sex, height, weight, targetW, exp, goal, act, gym, days, diet, allergies, units
                                    )
                                    navController.navigate(HunterRoutes.DASHBOARD) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                onBack = if (navController.previousBackStackEntry != null) {
                                    { navController.popBackStack() }
                                } else null
                            )
                        }

                        // 5. Hunter Dashboard
                        composable(HunterRoutes.DASHBOARD) {
                            HunterDashboardScreen(
                                state = state,
                                isCloudLinked = isCloudLinked,
                                isSyncing = isSyncing,
                                onSyncNow = { viewModel.syncCloudNow() },
                                onAddWater = { viewModel.addWater(it) },
                                onOpenAddFood = { navController.navigate(HunterRoutes.ADD_FOOD) },
                                onOpenFoodScan = { navController.navigate(HunterRoutes.FOOD_PHOTO) },
                                onOpenStartWorkout = { navigateTab(navController, HunterRoutes.WORKOUT_DASHBOARD) },
                                onOpenActivityTracker = { navController.navigate(HunterRoutes.ACTIVITY_TRACKER) },
                                onOpenAskAi = { navController.navigate(HunterRoutes.AI_ASSISTANT) },
                                onOpenAnalytics = { navController.navigate(HunterRoutes.ANALYTICS) },
                                onOpenThemes = { navController.navigate(HunterRoutes.THEME_SELECTION) },
                                onOpenSettings = { navController.navigate(HunterRoutes.SETTINGS) },
                                onOpenQuests = { navigateTab(navController, HunterRoutes.DAILY_QUESTS) },
                                onExitDemo = {
                                    viewModel.exitDemoMode {
                                        navController.navigate(HunterRoutes.WELCOME) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }

                        // 6. Food Diary
                        composable(HunterRoutes.FOOD_DIARY) {
                            FoodDiaryScreen(
                                state = state,
                                onAddManual = { navController.navigate(HunterRoutes.ADD_FOOD) },
                                onScanFood = { navController.navigate(HunterRoutes.FOOD_PHOTO) },
                                onNutritionDetails = { navController.navigate(HunterRoutes.NUTRITION_DETAILS) },
                                onAiDietitian = { navController.navigate(HunterRoutes.AI_DIETITIAN) },
                                onDeleteEntry = { viewModel.deleteFood(it) }
                            )
                        }

                        // 7. Food Photo Recognition
                        composable(HunterRoutes.FOOD_PHOTO) {
                            FoodPhotoRecognitionScreen(
                                isLoading = foodAnalysisLoading,
                                analysisResult = foodAnalysisResult,
                                hasPhotoConsent = state.prefs.aiPhotoUploadConsent,
                                analysisError = foodAnalysisError,
                                onGrantPhotoConsent = { viewModel.setAiPhotoUploadConsent(true) },
                                onDismissError = { viewModel.clearFoodAnalysis() },
                                onCheckDuplicate = { name, cat, cal -> viewModel.checkDuplicateFood(name, cat, cal) },
                                onAnalyzeImage = { ctx, uri, cat, hint -> viewModel.analyzeFoodPhoto(ctx, uri, cat, hint) },
                                onConfirmSaveItem = { name, serving, cat, cal, p, c, f, conf, uri ->
                                    viewModel.logFood(
                                        foodName = name,
                                        quantity = 1.0,
                                        servingSize = serving,
                                        mealCategory = cat,
                                        calories = cal,
                                        proteinG = p,
                                        carbsG = c,
                                        fatG = f,
                                        notes = "Reviewed AI photo estimate",
                                        isAiEstimate = true,
                                        confidenceLabel = conf,
                                        photoUri = uri
                                    )
                                },
                                onClearResult = { viewModel.clearFoodAnalysis() },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 8. Add Food Manually & Custom Recipe Builder
                        composable(HunterRoutes.ADD_FOOD) {
                            AddFoodManuallyScreen(
                                state = state,
                                onCheckDuplicate = { name, cat, cal -> viewModel.checkDuplicateFood(name, cat, cal) },
                                onSaveCustomRecipe = { rn, serv, cat, ings, alsoLog ->
                                    viewModel.saveCustomRecipeMeal(rn, serv, cat, ings, alsoLog)
                                },
                                onSaveFood = { name, qty, serving, cat, cal, p, c, f, notes, saveCustom ->
                                    viewModel.logFood(name, qty, serving, cat, cal, p, c, f, notes, isAiEstimate = false, saveAsCustom = saveCustom)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 9. Nutrition Details
                        composable(HunterRoutes.NUTRITION_DETAILS) {
                            NutritionDetailsScreen(
                                state = state,
                                onAddMealPlanItem = { day, cat, name, serving, cal, p, c, f ->
                                    viewModel.addMealPlanItem(day, cat, name, serving, cal, p, c, f)
                                },
                                onDeleteMealPlanItem = { viewModel.deleteMealPlanItem(it) },
                                onQuickLogPlannedMeal = { meal ->
                                    viewModel.logFood(
                                        foodName = meal.foodName,
                                        quantity = 1.0,
                                        servingSize = meal.servingSize,
                                        mealCategory = meal.mealCategory,
                                        calories = meal.calories,
                                        proteinG = meal.proteinG,
                                        carbsG = meal.carbsG,
                                        fatG = meal.fatG,
                                        notes = "Logged from ${meal.dayOfWeek} meal plan"
                                    )
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 10. AI Dietitian Chat
                        composable(HunterRoutes.AI_DIETITIAN) {
                            AiDietitianScreen(
                                state = state,
                                isLoading = aiLoading,
                                streamingReply = streamingDietitianReply,
                                aiError = aiError,
                                onDismissAiError = { viewModel.clearAiError() },
                                generatedPlan = generatedDietPlan,
                                onSendMessage = { viewModel.sendAiMessage("DIETITIAN", it) },
                                onGenerateWeeklyPlan = { viewModel.generateWeeklyDietPlan() },
                                onClearChat = { viewModel.clearChat("DIETITIAN") },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 11. Workout Dashboard
                        composable(HunterRoutes.WORKOUT_DASHBOARD) {
                            WorkoutDashboardScreen(
                                state = state,
                                onOpenLibrary = { navController.navigate(HunterRoutes.EXERCISE_LIBRARY) },
                                onOpenCreateWorkout = { navController.navigate(HunterRoutes.CREATE_WORKOUT) },
                                onStartRoutine = { id -> navController.navigate(HunterRoutes.activeWorkout(id)) },
                                onDeleteRoutine = { viewModel.deleteRoutine(it) },
                                onOpenActivityTracker = { navController.navigate(HunterRoutes.ACTIVITY_TRACKER) }
                            )
                        }

                        // 12. Exercise Library
                        composable(HunterRoutes.EXERCISE_LIBRARY) {
                            ExerciseLibraryScreen(
                                state = state,
                                onAddCustomExercise = { name, cat, muscle, eq, sets, reps, rest ->
                                    viewModel.addCustomExercise(name, cat, muscle, eq, sets, reps, rest)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 13. Create Workout
                        composable(HunterRoutes.CREATE_WORKOUT) {
                            CreateWorkoutScreen(
                                state = state,
                                isAiLoading = aiLoading,
                                generatedWorkout = generatedWorkout,
                                aiError = aiError,
                                onDismissAiError = { viewModel.clearAiError() },
                                onGenerateAiProgram = { g, e, eq, d, m -> viewModel.generateAiWorkout(g, e, eq, d, m) },
                                onSaveAiProgram = { viewModel.saveGeneratedWorkout() },
                                onSaveCustomRoutine = { n, f, m, d, ex -> viewModel.createCustomRoutine(n, f, m, d, ex) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 14. Active Workout
                        composable(
                            route = HunterRoutes.ACTIVE_WORKOUT,
                            arguments = listOf(navArgument("routineId") { type = NavType.LongType })
                        ) { entry ->
                            val rid = entry.arguments?.getLong("routineId") ?: 0L
                            ActiveWorkoutScreen(
                                routineId = rid,
                                state = state,
                                onFinishWorkout = { name, mins, logs, intensity ->
                                    viewModel.finishWorkout(name, mins, logs, intensity)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 15. Activity Tracker
                        composable(HunterRoutes.ACTIVITY_TRACKER) {
                            ActivityTrackerScreen(
                                state = state,
                                onLogActivity = { type, mins, intensity, steps, notes ->
                                    viewModel.logActivity(type, mins, intensity, steps, notes)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 16. Body Transformation
                        composable(HunterRoutes.BODY_TRANSFORMATION) {
                            BodyTransformationScreen(
                                state = state,
                                onAddMeasurement = { w, wa, ch, ar, th, n -> viewModel.addBodyMeasurement(w, wa, ch, ar, th, n) },
                                onAddProgressPhoto = { ctx, uri, tag, w, n -> viewModel.addProgressPhoto(ctx, uri, tag, w, n) },
                                onOpenAnalytics = { navController.navigate(HunterRoutes.ANALYTICS) }
                            )
                        }

                        // 17. Analytics
                        composable(HunterRoutes.ANALYTICS) {
                            AnalyticsScreen(
                                state = state,
                                isAiLoading = aiLoading,
                                weeklyAiReport = weeklyReport,
                                aiError = aiError,
                                onDismissAiError = { viewModel.clearAiError() },
                                onGenerateWeeklyReport = { viewModel.generateWeeklyReport() },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 18. Daily Quests
                        composable(HunterRoutes.DAILY_QUESTS) {
                            DailyQuestsScreen(
                                state = state,
                                onOpenWeeklyChallenges = { navController.navigate(HunterRoutes.WEEKLY_CHALLENGES) },
                                onOpenAchievements = { navController.navigate(HunterRoutes.ACHIEVEMENTS) }
                            )
                        }

                        // 19. Weekly Challenges
                        composable(HunterRoutes.WEEKLY_CHALLENGES) {
                            WeeklyChallengesScreen(state = state, onBack = { navController.popBackStack() })
                        }

                        // 20. Achievements
                        composable(HunterRoutes.ACHIEVEMENTS) {
                            AchievementsScreen(
                                state = state,
                                onEquipTitle = { viewModel.setActiveTitle(it) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 21. Hunter Status
                        composable(HunterRoutes.HUNTER_STATUS) {
                            HunterStatusScreen(
                                state = state,
                                onOpenAssistant = { navController.navigate(HunterRoutes.AI_ASSISTANT) },
                                onOpenThemes = { navController.navigate(HunterRoutes.THEME_SELECTION) },
                                onOpenSettings = { navController.navigate(HunterRoutes.SETTINGS) },
                                onOpenPrivacy = { navController.navigate(HunterRoutes.PRIVACY_DATA) },
                                onOpenAchievements = { navController.navigate(HunterRoutes.ACHIEVEMENTS) },
                                onEditProfile = { navController.navigate(HunterRoutes.ONBOARDING) }
                            )
                        }

                        // 22. HUNTER AI Assistant
                        composable(HunterRoutes.AI_ASSISTANT) {
                            HunterAiAssistantScreen(
                                state = state,
                                isLoading = aiLoading,
                                streamingReply = streamingHunterReply,
                                aiError = aiError,
                                onDismissAiError = { viewModel.clearAiError() },
                                onSendMessage = { viewModel.sendAiMessage("HUNTER", it) },
                                onClearChat = { viewModel.clearChat("HUNTER") },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 23. Theme Selection
                        composable(HunterRoutes.THEME_SELECTION) {
                            ThemeSelectionScreen(
                                currentTheme = state.prefs.themeId,
                                isDarkMode = state.prefs.isDarkMode,
                                onSelectTheme = { viewModel.setTheme(it) },
                                onToggleDarkMode = { viewModel.setDarkMode(it) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 24. Settings
                        composable(HunterRoutes.SETTINGS) {
                            SettingsScreen(
                                state = state,
                                isCloudLinked = isCloudLinked,
                                isSyncing = isSyncing,
                                onGoogleSignIn = { viewModel.signInWithGoogle(context.findActivity()) },
                                onSyncNow = { viewModel.syncCloudNow() },
                                onSignOutGoogle = { viewModel.signOutGoogle(context) },
                                onSaveXpConfig = { viewModel.updateXpRewardConfig(it) },
                                onSaveMacroTargets = { c, p, cb, f, w -> viewModel.updateMacroTargets(c, p, cb, f, w) },
                                onUpdateNotifications = { en, m, w, wk, q, r, wr, a, h, min ->
                                    viewModel.updateNotificationPrefs(en, m, w, wk, q, r, wr, a, h, min)
                                },
                                onActivateDemoMode = { viewModel.activateDemoMode() },
                                onExitDemoMode = {
                                    viewModel.exitDemoMode {
                                        navController.navigate(HunterRoutes.WELCOME) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                },
                                onEditFullProfile = { navController.navigate(HunterRoutes.ONBOARDING) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 25. Privacy & Data Management
                        composable(HunterRoutes.PRIVACY_DATA) {
                            PrivacyDataScreen(
                                state = state,
                                isCloudLinked = isCloudLinked,
                                exportedJson = exportedJson,
                                onToggleAiPrivacy = { viewModel.setAiPrivacyShareLogs(it) },
                                onExportJson = { viewModel.exportDataJson() },
                                onClearExport = { viewModel.clearExportedJson() },
                                onDeleteAllData = { deleteCloud ->
                                    viewModel.deleteAllUserData(context, deleteCloud)
                                    navController.navigate(HunterRoutes.WELCOME) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }

                    if (statusBanner != null) {
                        StatusSnackbarBanner(
                            message = statusBanner!!,
                            onDismiss = { viewModel.clearStatusBanner() },
                            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding()
                        )
                    }
                }
            }
        }
    }

    if (levelUpEvent != null) {
        LevelUpCelebrationDialog(
            event = levelUpEvent!!,
            onDismiss = { viewModel.dismissLevelUp() }
        )
    } else if (lastWorkoutSummary != null) {
        WorkoutSummaryDialog(
            summary = lastWorkoutSummary!!,
            onDismiss = { viewModel.dismissWorkoutSummary() }
        )
    }
}

private fun navigateTab(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

private tailrec fun Context.findActivity(): Context = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> this
}
