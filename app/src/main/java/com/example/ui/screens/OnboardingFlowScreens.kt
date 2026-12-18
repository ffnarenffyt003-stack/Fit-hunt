package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.ActivityLevel
import com.example.domain.BiologicalSex
import com.example.domain.DietaryPreference
import com.example.domain.ExperienceLevel
import com.example.domain.FitnessCalculators
import com.example.domain.FitnessGoal
import com.example.domain.UnitSystem
import com.example.ui.components.HunterHudCard
import com.example.ui.components.HunterTopBar
import com.example.ui.theme.HunterTheme
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt

// 1. Splash Screen
@Composable
fun SplashScreen(
    isLoaded: Boolean,
    onFinished: () -> Unit
) {
    val ext = HunterTheme.extended
    val currentOnFinished by androidx.compose.runtime.rememberUpdatedState(onFinished)
    var visible by remember { mutableStateOf(false) }
    var minDelayDone by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(550),
        label = "splash_alpha"
    )
    LaunchedEffect(Unit) {
        visible = true
        delay(1000L)
        minDelayDone = true
    }
    LaunchedEffect(minDelayDone, isLoaded) {
        if (minDelayDone && isLoaded) {
            currentOnFinished()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070B14))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_splash_hero),
            contentDescription = "HUNTER AI System Gate",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().alpha(0.55f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xAA070B14),
                            Color(0x66070B14),
                            Color(0xEE070B14)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(alpha)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .border(2.dp, ext.accentGlow, CircleShape)
                    .background(Color(0xCC0D1424)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.hunter_app_icon),
                    contentDescription = "HUNTER AI Crest",
                    modifier = Modifier.size(64.dp).clip(CircleShape)
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "HUNTER AI",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.tagline),
                style = MaterialTheme.typography.labelMedium,
                color = ext.accentGlow
            )
        }
    }
}

// 2. Welcome Screen
@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onLogin: () -> Unit,
    onTryDemoMode: () -> Unit
) {
    val ext = HunterTheme.extended
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_splash_hero),
            contentDescription = "HUNTER AI Welcome Art",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().alpha(0.32f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.94f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
                .widthIn(max = 600.dp)
                .align(Alignment.Center),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Spacer(Modifier.height(16.dp))
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = ext.accentGlow.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "SYSTEM AWAKENING",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.accentGlow,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "HUNTER AI",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.tagline),
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.accentGlow
                )
                Spacer(Modifier.height(20.dp))
                HunterHudCard(highlightGlow = true) {
                    FeatureBullet(Icons.Default.FitnessCenter, "Real Gym & Indian Nutrition Engine", "Track Idli, Dosa, Paneer, Chicken & progressive overload PRs.")
                    Spacer(Modifier.height(12.dp))
                    FeatureBullet(Icons.Default.Bolt, "Solo RPG Leveling & Quests", "Climb from E-Rank to National Level with real consistency.")
                    Spacer(Modifier.height(12.dp))
                    FeatureBullet(Icons.Default.Shield, "Offline-First Privacy", "All workouts, meals, and body logs stay fast on your device.")
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onGetStarted,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("welcome_get_started_button")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Begin Awakening")
                }
                OutlinedButton(
                    onClick = onLogin,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("welcome_login_button")
                ) {
                    Text("Sign In / Local Account")
                }
                TextButton(
                    onClick = onTryDemoMode,
                    modifier = Modifier.fillMaxWidth().testTag("welcome_demo_button")
                ) {
                    Icon(Icons.Default.Science, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Explore Optional Demo Mode")
                }
            }
        }
    }
}

@Composable
private fun FeatureBullet(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    val ext = HunterTheme.extended
    Row(verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, tint = ext.accentGlow, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// 4. Login & Registration Screen (Google Sign-In + Offline-First Local Profile)
@Composable
fun AuthScreen(
    isSyncing: Boolean = false,
    authError: String? = null,
    onGoogleSignIn: () -> Unit = {},
    onDismissAuthError: () -> Unit = {},
    onAuthComplete: (name: String, email: String) -> Unit,
    onDemoMode: () -> Unit,
    onBack: () -> Unit
) {
    val ext = HunterTheme.extended
    var isRegister by remember { mutableStateOf(true) }
    var hunterName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = { HunterTopBar(title = if (isRegister) "Register Hunter" else "Hunter Login", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .widthIn(max = 560.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = ext.accentGlow.copy(alpha = 0.14f)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CloudDone, contentDescription = null, tint = ext.accentGlow)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.cloud_disabled_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            HunterHudCard(highlightGlow = true) {
                Text("Cloud Sync Account", style = MaterialTheme.typography.titleMedium, color = ext.accentGlow)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Back up XP, meals, workouts, and body logs securely with Google Sign-In.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        onDismissAuthError()
                        onGoogleSignIn()
                    },
                    enabled = !isSyncing,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("auth_google_signin_button")
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Connecting Google Account...")
                    } else {
                        Icon(Icons.Default.CloudDone, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Continue with Google")
                    }
                }
                if (authError != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = authError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            HunterHudCard {
                Text("Or Use Offline-First Local Profile", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isRegister,
                        onClick = { isRegister = true; errorMsg = null },
                        label = { Text("Register") },
                        modifier = Modifier.testTag("auth_tab_register")
                    )
                    FilterChip(
                        selected = !isRegister,
                        onClick = { isRegister = false; errorMsg = null },
                        label = { Text("Sign In") },
                        modifier = Modifier.testTag("auth_tab_login")
                    )
                }
                Spacer(Modifier.height(12.dp))
                if (isRegister) {
                    OutlinedTextField(
                        value = hunterName,
                        onValueChange = { hunterName = it; errorMsg = null },
                        label = { Text("Hunter Nickname") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("auth_name_input")
                    )
                    Spacer(Modifier.height(10.dp))
                }
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorMsg = null },
                    label = { Text("Email (Local Profile ID)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errorMsg = null },
                    label = { Text("Passcode (6+ chars)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
                )
                if (errorMsg != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(Modifier.height(16.dp))
                OutlinedButton(
                    onClick = {
                        when {
                            isRegister && hunterName.trim().length < 2 -> errorMsg = "Enter a hunter name (2+ characters)."
                            !email.contains("@") || email.trim().length < 5 -> errorMsg = "Enter a valid email address."
                            password.length < 6 -> errorMsg = "Passcode must be at least 6 characters."
                            else -> onAuthComplete(hunterName.trim(), email.trim())
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("auth_submit_button")
                ) {
                    Text(if (isRegister) "Create Local Hunter Profile" else "Enter System")
                }
            }

            OutlinedButton(
                onClick = onDemoMode,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("auth_demo_button")
            ) {
                Icon(Icons.Default.Science, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Try Demonstration Mode Instead")
            }
        }
    }
}

// 3. Onboarding Profile Setup Screen
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    existingProfile: com.example.data.local.UserProfileEntity? = null,
    initialEmail: String = "",
    initialName: String = "",
    onSaveOnboarding: (
        name: String,
        email: String,
        age: Int,
        sex: BiologicalSex,
        heightCm: Double,
        currentWeightKg: Double,
        targetWeightKg: Double,
        experience: ExperienceLevel,
        goal: FitnessGoal,
        activity: ActivityLevel,
        gymAvailable: Boolean,
        trainingDays: Int,
        dietaryPreference: DietaryPreference,
        allergies: String,
        units: UnitSystem
    ) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val ext = HunterTheme.extended
    val initialUnits = existingProfile?.let { p ->
        UnitSystem.entries.firstOrNull { it.name == p.preferredUnits }
    } ?: UnitSystem.METRIC
    val initHeightCm = existingProfile?.heightCm ?: 174.0
    val initWeightKg = existingProfile?.currentWeightKg ?: 74.0
    val initTargetKg = existingProfile?.targetWeightKg ?: 70.0
    val (initFt, initIn) = FitnessCalculators.cmToFeetInches(initHeightCm)

    var name by remember(existingProfile?.id, initialName) {
        mutableStateOf(initialName.ifBlank { existingProfile?.hunterName.orEmpty() })
    }
    var ageText by remember(existingProfile?.id) {
        mutableStateOf((existingProfile?.age ?: 24).toString())
    }
    var sex by remember(existingProfile?.id) {
        mutableStateOf(
            BiologicalSex.entries.firstOrNull { it.name == existingProfile?.sex } ?: BiologicalSex.MALE
        )
    }
    var units by remember(existingProfile?.id) { mutableStateOf(initialUnits) }
    var heightInput by remember(existingProfile?.id) {
        mutableStateOf(initHeightCm.roundToInt().toString())
    }
    var feetInput by remember(existingProfile?.id) { mutableStateOf(initFt.toString()) }
    var inchesInput by remember(existingProfile?.id) { mutableStateOf(initIn.toString()) }
    var currentWeightInput by remember(existingProfile?.id) {
        val displayed = if (initialUnits == UnitSystem.METRIC) initWeightKg else FitnessCalculators.kgToLb(initWeightKg)
        mutableStateOf(String.format(Locale.US, "%.1f", displayed))
    }
    var targetWeightInput by remember(existingProfile?.id) {
        val displayed = if (initialUnits == UnitSystem.METRIC) initTargetKg else FitnessCalculators.kgToLb(initTargetKg)
        mutableStateOf(String.format(Locale.US, "%.1f", displayed))
    }
    var experience by remember(existingProfile?.id) {
        mutableStateOf(
            ExperienceLevel.entries.firstOrNull { it.name == existingProfile?.experienceLevel } ?: ExperienceLevel.BEGINNER
        )
    }
    var goal by remember(existingProfile?.id) {
        mutableStateOf(
            FitnessGoal.entries.firstOrNull { it.name == existingProfile?.primaryGoal } ?: FitnessGoal.BUILD_MUSCLE_LOSE_FAT
        )
    }
    var activity by remember(existingProfile?.id) {
        mutableStateOf(
            ActivityLevel.entries.firstOrNull { it.name == existingProfile?.activityLevel } ?: ActivityLevel.MODERATE
        )
    }
    var gymAvailable by remember(existingProfile?.id) {
        mutableStateOf(existingProfile?.gymAvailable ?: true)
    }
    var trainingDays by remember(existingProfile?.id) {
        mutableFloatStateOf((existingProfile?.trainingDaysPerWeek ?: 4).toFloat())
    }
    var dietPref by remember(existingProfile?.id) {
        mutableStateOf(
            DietaryPreference.entries.firstOrNull { it.name == existingProfile?.dietaryPreference } ?: DietaryPreference.NON_VEGETARIAN
        )
    }
    var allergies by remember(existingProfile?.id) {
        mutableStateOf(existingProfile?.allergies.orEmpty())
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val resolvedHeightCm = if (units == UnitSystem.METRIC) {
        heightInput.toDoubleOrNull()?.coerceIn(110.0, 240.0) ?: 174.0
    } else {
        FitnessCalculators.feetInchesToCm(
            feetInput.toIntOrNull()?.coerceIn(3, 8) ?: 5,
            inchesInput.toIntOrNull()?.coerceIn(0, 11) ?: 8
        )
    }
    val resolvedWeightKg = (currentWeightInput.toDoubleOrNull() ?: 74.0).let {
        if (units == UnitSystem.METRIC) it else FitnessCalculators.lbToKg(it)
    }.coerceIn(30.0, 250.0)
    val resolvedTargetKg = (targetWeightInput.toDoubleOrNull() ?: 70.0).let {
        if (units == UnitSystem.METRIC) it else FitnessCalculators.lbToKg(it)
    }.coerceIn(30.0, 250.0)
    val resolvedAge = (ageText.toIntOrNull() ?: 24).coerceIn(13, 95)

    val previewTargets = FitnessCalculators.calculateTargets(
        weightKg = resolvedWeightKg,
        targetWeightKg = resolvedTargetKg,
        heightCm = resolvedHeightCm,
        age = resolvedAge,
        sex = sex,
        activityLevel = activity,
        goal = goal
    )

    Scaffold(
        topBar = { HunterTopBar(title = "Hunter Awakening Setup", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HunterHudCard(highlightGlow = true) {
                Text("Mifflin-St Jeor Live Estimate", style = MaterialTheme.typography.titleSmall, color = ext.accentGlow)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "BMR: ${previewTargets.bmr} kcal • TDEE: ${previewTargets.tdee} kcal",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Target: ${previewTargets.calorieTarget} kcal • ${previewTargets.proteinTargetG}g P • ${previewTargets.carbTargetG}g C • ${previewTargets.fatTargetG}g F",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Conservative, adjustable recomposition targets — never extreme restriction.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HunterHudCard {
                Text("1. Identity & Units", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("Hunter Name / Nickname") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input")
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UnitSystem.entries.forEach { u ->
                        FilterChip(
                            selected = units == u,
                            onClick = {
                                if (units != u) {
                                    if (u == UnitSystem.IMPERIAL) {
                                        val cm = heightInput.toDoubleOrNull() ?: 174.0
                                        val (ft, inc) = FitnessCalculators.cmToFeetInches(cm)
                                        feetInput = ft.toString()
                                        inchesInput = inc.toString()
                                        currentWeightInput.toDoubleOrNull()?.let {
                                            currentWeightInput = String.format(Locale.US, "%.1f", FitnessCalculators.kgToLb(it))
                                        }
                                        targetWeightInput.toDoubleOrNull()?.let {
                                            targetWeightInput = String.format(Locale.US, "%.1f", FitnessCalculators.kgToLb(it))
                                        }
                                    } else {
                                        val ft = feetInput.toIntOrNull() ?: 5
                                        val inc = inchesInput.toIntOrNull() ?: 9
                                        heightInput = FitnessCalculators.feetInchesToCm(ft, inc).roundToInt().toString()
                                        currentWeightInput.toDoubleOrNull()?.let {
                                            currentWeightInput = String.format(Locale.US, "%.1f", FitnessCalculators.lbToKg(it))
                                        }
                                        targetWeightInput.toDoubleOrNull()?.let {
                                            targetWeightInput = String.format(Locale.US, "%.1f", FitnessCalculators.lbToKg(it))
                                        }
                                    }
                                    units = u
                                }
                            },
                            label = { Text(u.label) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it },
                        label = { Text("Age") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("onboarding_age_input")
                    )
                    if (units == UnitSystem.METRIC) {
                        OutlinedTextField(
                            value = heightInput,
                            onValueChange = { heightInput = it },
                            label = { Text("Height (cm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("onboarding_height_input")
                        )
                    } else {
                        OutlinedTextField(
                            value = feetInput,
                            onValueChange = { feetInput = it },
                            label = { Text("Ft") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.5f)
                        )
                        OutlinedTextField(
                            value = inchesInput,
                            onValueChange = { inchesInput = it },
                            label = { Text("In") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.5f)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                val weightUnitLabel = if (units == UnitSystem.METRIC) "kg" else "lb"
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = currentWeightInput,
                        onValueChange = { currentWeightInput = it },
                        label = { Text("Current Weight ($weightUnitLabel)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("onboarding_weight_input")
                    )
                    OutlinedTextField(
                        value = targetWeightInput,
                        onValueChange = { targetWeightInput = it },
                        label = { Text("Target Weight ($weightUnitLabel)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("onboarding_target_weight_input")
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text("Sex (for BMR calculation)", style = MaterialTheme.typography.bodySmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BiologicalSex.entries.forEach { s ->
                        FilterChip(selected = sex == s, onClick = { sex = s }, label = { Text(s.label) })
                    }
                }
            }

            HunterHudCard {
                Text("2. Training & Goal", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text("Primary Goal", style = MaterialTheme.typography.bodySmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FitnessGoal.entries.forEach { g ->
                        FilterChip(selected = goal == g, onClick = { goal = g }, label = { Text(g.label) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Fitness Experience", style = MaterialTheme.typography.bodySmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExperienceLevel.entries.forEach { e ->
                        FilterChip(selected = experience == e, onClick = { experience = e }, label = { Text(e.label) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Activity Level", style = MaterialTheme.typography.bodySmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActivityLevel.entries.forEach { a ->
                        FilterChip(selected = activity == a, onClick = { activity = a }, label = { Text(a.label) })
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Gym Equipment Available", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = gymAvailable, onCheckedChange = { gymAvailable = it })
                }
                Spacer(Modifier.height(6.dp))
                Text("Training Days / Week: ${trainingDays.roundToInt()} days", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = trainingDays,
                    onValueChange = { trainingDays = it },
                    valueRange = 1f..7f,
                    steps = 5
                )
            }

            HunterHudCard {
                Text("3. Dietary Preference & Allergies", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DietaryPreference.entries.forEach { d ->
                        FilterChip(selected = dietPref == d, onClick = { dietPref = d }, label = { Text(d.label) })
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = allergies,
                    onValueChange = { allergies = it },
                    label = { Text("Food Allergies / Restrictions (optional)") },
                    placeholder = { Text("e.g., peanuts, lactose, shellfish") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Button(
                onClick = {
                    if (name.trim().length < 2) {
                        errorMsg = "Please enter your Hunter Name (at least 2 characters)."
                    } else {
                        onSaveOnboarding(
                            name.trim(),
                            initialEmail,
                            resolvedAge,
                            sex,
                            resolvedHeightCm,
                            resolvedWeightKg,
                            resolvedTargetKg,
                            experience,
                            goal,
                            activity,
                            gymAvailable,
                            trainingDays.roundToInt(),
                            dietPref,
                            allergies,
                            units
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("onboarding_complete_button")
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Awaken Hunter Status")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
