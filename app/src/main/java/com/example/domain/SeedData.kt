package com.example.domain

import com.example.data.local.AchievementEntity
import com.example.data.local.ExerciseTemplateEntity
import com.example.data.local.QuestEntity
import com.example.data.local.SavedFoodEntity

object SeedData {

    val mealCategories = listOf(
        "Breakfast",
        "Morning snack",
        "Lunch",
        "Evening snack",
        "Dinner",
        "Other"
    )

    val exerciseCategories = listOf(
        "Chest",
        "Back",
        "Shoulders",
        "Biceps",
        "Triceps",
        "Legs",
        "Abs",
        "Full body",
        "Cardio"
    )

    fun initialFoods(): List<SavedFoodEntity> = listOf(
        SavedFoodEntity(name = "Idli (Steamed)", defaultServingSize = "2 pieces (120g)", calories = 156, proteinG = 4.8, carbsG = 32.0, fatG = 0.8, categoryHint = "Breakfast"),
        SavedFoodEntity(name = "Plain Dosa", defaultServingSize = "1 medium (100g)", calories = 168, proteinG = 4.2, carbsG = 28.5, fatG = 3.9, categoryHint = "Breakfast"),
        SavedFoodEntity(name = "Masala Dosa", defaultServingSize = "1 dosa (180g)", calories = 325, proteinG = 6.5, carbsG = 48.0, fatG = 11.5, categoryHint = "Breakfast"),
        SavedFoodEntity(name = "Steamed Rice", defaultServingSize = "1 bowl (150g cooked)", calories = 195, proteinG = 4.0, carbsG = 42.5, fatG = 0.4, categoryHint = "Lunch"),
        SavedFoodEntity(name = "Brown Rice", defaultServingSize = "1 bowl (150g cooked)", calories = 168, proteinG = 3.9, carbsG = 34.8, fatG = 1.4, categoryHint = "Lunch"),
        SavedFoodEntity(name = "Sambar", defaultServingSize = "1 katori (150ml)", calories = 112, proteinG = 4.6, carbsG = 16.5, fatG = 2.8, categoryHint = "Lunch"),
        SavedFoodEntity(name = "Rasam", defaultServingSize = "1 katori (150ml)", calories = 48, proteinG = 1.5, carbsG = 8.2, fatG = 1.0, categoryHint = "Lunch"),
        SavedFoodEntity(name = "Chapati (Phulka)", defaultServingSize = "1 medium (35g)", calories = 104, proteinG = 3.1, carbsG = 18.2, fatG = 1.8, categoryHint = "Dinner"),
        SavedFoodEntity(name = "Whole Wheat Roti", defaultServingSize = "1 medium (40g)", calories = 118, proteinG = 3.6, carbsG = 22.0, fatG = 1.5, categoryHint = "Dinner"),
        SavedFoodEntity(name = "Malabar Parotta", defaultServingSize = "1 piece (90g)", calories = 285, proteinG = 5.4, carbsG = 39.0, fatG = 12.0, categoryHint = "Dinner"),
        SavedFoodEntity(name = "Grilled Chicken Breast", defaultServingSize = "150g cooked", calories = 248, proteinG = 46.5, carbsG = 0.0, fatG = 5.4, categoryHint = "Lunch"),
        SavedFoodEntity(name = "Home-Style Chicken Curry", defaultServingSize = "1 bowl (200g)", calories = 310, proteinG = 28.0, carbsG = 8.5, fatG = 17.5, categoryHint = "Dinner"),
        SavedFoodEntity(name = "Boiled Whole Eggs", defaultServingSize = "2 large eggs", calories = 156, proteinG = 12.6, carbsG = 1.1, fatG = 10.6, categoryHint = "Breakfast"),
        SavedFoodEntity(name = "Egg Whites (Boiled)", defaultServingSize = "4 egg whites", calories = 68, proteinG = 14.4, carbsG = 1.0, fatG = 0.2, categoryHint = "Breakfast"),
        SavedFoodEntity(name = "Masala Omelette", defaultServingSize = "2 eggs", calories = 210, proteinG = 13.2, carbsG = 3.4, fatG = 15.8, categoryHint = "Breakfast"),
        SavedFoodEntity(name = "Grilled Fish (Rohu / Pomfret)", defaultServingSize = "150g fillet", calories = 195, proteinG = 31.0, carbsG = 1.5, fatG = 6.5, categoryHint = "Dinner"),
        SavedFoodEntity(name = "Fish Curry", defaultServingSize = "1 bowl (180g)", calories = 245, proteinG = 24.0, carbsG = 6.5, fatG = 13.2, categoryHint = "Lunch"),
        SavedFoodEntity(name = "Paneer Bhurji", defaultServingSize = "1 bowl (150g)", calories = 340, proteinG = 21.5, carbsG = 7.2, fatG = 25.0, categoryHint = "Dinner"),
        SavedFoodEntity(name = "Paneer Tikka (Grilled)", defaultServingSize = "150g (6 cubes)", calories = 315, proteinG = 22.0, carbsG = 8.0, fatG = 21.5, categoryHint = "Evening snack"),
        SavedFoodEntity(name = "Toor Dal Tadka", defaultServingSize = "1 katori (150ml)", calories = 165, proteinG = 7.8, carbsG = 22.0, fatG = 5.0, categoryHint = "Lunch"),
        SavedFoodEntity(name = "Moong Dal Chilla", defaultServingSize = "2 chillas (140g)", calories = 236, proteinG = 13.8, carbsG = 32.0, fatG = 5.4, categoryHint = "Breakfast"),
        SavedFoodEntity(name = "Curd / Dahi (Plain)", defaultServingSize = "1 katori (150g)", calories = 98, proteinG = 5.5, carbsG = 7.0, fatG = 5.2, categoryHint = "Lunch"),
        SavedFoodEntity(name = "Toned Milk", defaultServingSize = "1 glass (250ml)", calories = 150, proteinG = 7.8, carbsG = 12.0, fatG = 7.5, categoryHint = "Morning snack"),
        SavedFoodEntity(name = "Banana (Medium)", defaultServingSize = "1 banana (115g)", calories = 105, proteinG = 1.3, carbsG = 27.0, fatG = 0.4, categoryHint = "Morning snack"),
        SavedFoodEntity(name = "Apple (Medium)", defaultServingSize = "1 apple (150g)", calories = 82, proteinG = 0.4, carbsG = 21.8, fatG = 0.3, categoryHint = "Morning snack"),
        SavedFoodEntity(name = "Mixed Vegetable Sabzi", defaultServingSize = "1 bowl (150g)", calories = 135, proteinG = 3.8, carbsG = 16.5, fatG = 6.0, categoryHint = "Lunch"),
        SavedFoodEntity(name = "Kanda Poha", defaultServingSize = "1 plate (160g)", calories = 240, proteinG = 5.0, carbsG = 42.0, fatG = 5.8, categoryHint = "Breakfast"),
        SavedFoodEntity(name = "Rava Upma", defaultServingSize = "1 bowl (160g)", calories = 252, proteinG = 5.6, carbsG = 40.5, fatG = 7.2, categoryHint = "Breakfast"),
        SavedFoodEntity(name = "Moong Sprouts Salad", defaultServingSize = "1 bowl (120g)", calories = 124, proteinG = 8.8, carbsG = 20.5, fatG = 0.9, categoryHint = "Evening snack"),
        SavedFoodEntity(name = "Roasted Makhana", defaultServingSize = "30g bowl", calories = 112, proteinG = 2.9, carbsG = 22.0, fatG = 1.2, categoryHint = "Evening snack"),
        SavedFoodEntity(name = "Roasted Peanuts", defaultServingSize = "30g handful", calories = 176, proteinG = 7.5, carbsG = 5.2, fatG = 14.8, categoryHint = "Evening snack"),
        SavedFoodEntity(name = "Whey Protein Shake (Water)", defaultServingSize = "1 scoop (32g)", calories = 124, proteinG = 24.0, carbsG = 3.2, fatG = 1.6, categoryHint = "Evening snack"),
        SavedFoodEntity(name = "Samosa (Punjabi)", defaultServingSize = "1 piece (95g)", calories = 262, proteinG = 4.2, carbsG = 28.0, fatG = 14.5, categoryHint = "Evening snack")
    )

    fun initialExercises(): List<ExerciseTemplateEntity> = listOf(
        // Chest
        ExerciseTemplateEntity(name = "Barbell Bench Press", category = "Chest", targetMuscle = "Mid Pectorals", equipment = "Barbell", defaultSets = 4, defaultReps = 8, defaultRestSeconds = 90, alternatives = "Dumbbell Bench Press, Machine Chest Press"),
        ExerciseTemplateEntity(name = "Incline Dumbbell Press", category = "Chest", targetMuscle = "Upper Pectorals", equipment = "Dumbbells", defaultSets = 3, defaultReps = 10, defaultRestSeconds = 75, alternatives = "Incline Smith Press, Low-to-High Cable Fly"),
        ExerciseTemplateEntity(name = "Push-Ups", category = "Chest", targetMuscle = "Pectorals & Triceps", equipment = "Bodyweight", defaultSets = 3, defaultReps = 15, defaultRestSeconds = 60, alternatives = "Incline Push-Ups, Dumbbell Floor Press"),
        ExerciseTemplateEntity(name = "Cable Chest Fly", category = "Chest", targetMuscle = "Inner Pectorals", equipment = "Cable", defaultSets = 3, defaultReps = 12, defaultRestSeconds = 60, alternatives = "Pec Deck Fly, Dumbbell Fly"),
        // Back
        ExerciseTemplateEntity(name = "Lat Pulldown", category = "Back", targetMuscle = "Latissimus Dorsi", equipment = "Cable", defaultSets = 4, defaultReps = 10, defaultRestSeconds = 75, alternatives = "Pull-Ups, Assisted Pull-Ups"),
        ExerciseTemplateEntity(name = "Barbell Bent-Over Row", category = "Back", targetMuscle = "Rhomboids & Lats", equipment = "Barbell", defaultSets = 4, defaultReps = 8, defaultRestSeconds = 90, alternatives = "Chest-Supported Dumbbell Row, Seated Cable Row"),
        ExerciseTemplateEntity(name = "Seated Cable Row", category = "Back", targetMuscle = "Mid Back", equipment = "Cable", defaultSets = 3, defaultReps = 12, defaultRestSeconds = 60, alternatives = "One-Arm Dumbbell Row, Resistance Band Row"),
        ExerciseTemplateEntity(name = "Pull-Ups", category = "Back", targetMuscle = "Upper Lats & Teres", equipment = "Bodyweight", defaultSets = 3, defaultReps = 8, defaultRestSeconds = 90, alternatives = "Lat Pulldown, Inverted Rows"),
        // Shoulders
        ExerciseTemplateEntity(name = "Overhead Dumbbell Press", category = "Shoulders", targetMuscle = "Anterior Deltoid", equipment = "Dumbbells", defaultSets = 4, defaultReps = 10, defaultRestSeconds = 75, alternatives = "Barbell Overhead Press, Arnold Press"),
        ExerciseTemplateEntity(name = "Dumbbell Lateral Raise", category = "Shoulders", targetMuscle = "Lateral Deltoid", equipment = "Dumbbells", defaultSets = 4, defaultReps = 14, defaultRestSeconds = 45, alternatives = "Cable Lateral Raise, Machine Lateral Raise"),
        ExerciseTemplateEntity(name = "Face Pull", category = "Shoulders", targetMuscle = "Rear Deltoid & Traps", equipment = "Cable", defaultSets = 3, defaultReps = 15, defaultRestSeconds = 45, alternatives = "Rear Delt Pec Deck, Band Pull-Aparts"),
        // Biceps
        ExerciseTemplateEntity(name = "EZ-Bar Bicep Curl", category = "Biceps", targetMuscle = "Biceps Brachii", equipment = "Barbell", defaultSets = 3, defaultReps = 10, defaultRestSeconds = 60, alternatives = "Dumbbell Bicep Curl, Cable Curl"),
        ExerciseTemplateEntity(name = "Incline Dumbbell Curl", category = "Biceps", targetMuscle = "Long Head Biceps", equipment = "Dumbbells", defaultSets = 3, defaultReps = 12, defaultRestSeconds = 60, alternatives = "Bayesian Cable Curl, Hammer Curl"),
        ExerciseTemplateEntity(name = "Hammer Curl", category = "Biceps", targetMuscle = "Brachialis & Forearms", equipment = "Dumbbells", defaultSets = 3, defaultReps = 12, defaultRestSeconds = 45, alternatives = "Rope Hammer Curl, Cross-Body Curl"),
        // Triceps
        ExerciseTemplateEntity(name = "Rope Tricep Pushdown", category = "Triceps", targetMuscle = "Lateral & Medial Triceps", equipment = "Cable", defaultSets = 3, defaultReps = 12, defaultRestSeconds = 60, alternatives = "Bench Dips, Resistance Band Pushdown"),
        ExerciseTemplateEntity(name = "Overhead Dumbbell Extension", category = "Triceps", targetMuscle = "Long Head Triceps", equipment = "Dumbbells", defaultSets = 3, defaultReps = 12, defaultRestSeconds = 60, alternatives = "Cable Overhead Extension, Skull Crushers"),
        ExerciseTemplateEntity(name = "Close-Grip Bench Press", category = "Triceps", targetMuscle = "Triceps & Inner Chest", equipment = "Barbell", defaultSets = 3, defaultReps = 8, defaultRestSeconds = 75, alternatives = "Diamond Push-Ups, Parallel Bar Dips"),
        // Legs
        ExerciseTemplateEntity(name = "Barbell Back Squat", category = "Legs", targetMuscle = "Quadriceps & Glutes", equipment = "Barbell", defaultSets = 4, defaultReps = 8, defaultRestSeconds = 120, alternatives = "Goblet Squat, Leg Press"),
        ExerciseTemplateEntity(name = "Romanian Deadlift", category = "Legs", targetMuscle = "Hamstrings & Glutes", equipment = "Barbell", defaultSets = 4, defaultReps = 10, defaultRestSeconds = 90, alternatives = "Dumbbell RDL, Seated Leg Curl"),
        ExerciseTemplateEntity(name = "Walking Lunges", category = "Legs", targetMuscle = "Quads & Glutes", equipment = "Dumbbells", defaultSets = 3, defaultReps = 12, defaultRestSeconds = 60, alternatives = "Bulgarian Split Squat, Reverse Lunges"),
        ExerciseTemplateEntity(name = "Leg Press", category = "Legs", targetMuscle = "Quadriceps", equipment = "Machine", defaultSets = 3, defaultReps = 12, defaultRestSeconds = 90, alternatives = "Goblet Squat, Hack Squat"),
        ExerciseTemplateEntity(name = "Standing Calf Raise", category = "Legs", targetMuscle = "Gastrocnemius", equipment = "Machine", defaultSets = 4, defaultReps = 15, defaultRestSeconds = 45, alternatives = "Seated Calf Raise, Single-Leg Calf Raise"),
        // Abs
        ExerciseTemplateEntity(name = "Hanging Leg Raise", category = "Abs", targetMuscle = "Lower Rectus Abdominis", equipment = "Bodyweight", defaultSets = 3, defaultReps = 12, defaultRestSeconds = 45, alternatives = "Lying Leg Raise, Captain's Chair Knee Raise"),
        ExerciseTemplateEntity(name = "Cable Crunch", category = "Abs", targetMuscle = "Rectus Abdominis", equipment = "Cable", defaultSets = 3, defaultReps = 15, defaultRestSeconds = 45, alternatives = "Weighted Crunch, Ab Wheel Rollout"),
        ExerciseTemplateEntity(name = "Forearm Plank", category = "Abs", targetMuscle = "Transverse Abdominis", equipment = "Bodyweight", defaultSets = 3, defaultReps = 45, defaultRestSeconds = 45, alternatives = "Dead Bug, Pallof Press"),
        // Full body
        ExerciseTemplateEntity(name = "Kettlebell Swing", category = "Full body", targetMuscle = "Posterior Chain & Core", equipment = "Kettlebell", defaultSets = 4, defaultReps = 15, defaultRestSeconds = 60, alternatives = "Dumbbell Swing, Glute Bridge"),
        ExerciseTemplateEntity(name = "Burpee to Tuck", category = "Full body", targetMuscle = "Total Body Conditioning", equipment = "Bodyweight", defaultSets = 3, defaultReps = 12, defaultRestSeconds = 60, alternatives = "Step-Back Burpee, Squat Thrust"),
        ExerciseTemplateEntity(name = "Dumbbell Thruster", category = "Full body", targetMuscle = "Legs, Shoulders & Core", equipment = "Dumbbells", defaultSets = 3, defaultReps = 10, defaultRestSeconds = 75, alternatives = "Squat to Press, Wall Balls"),
        // Cardio
        ExerciseTemplateEntity(name = "Incline Treadmill Walk", category = "Cardio", targetMuscle = "Aerobic Base & Calves", equipment = "Treadmill", defaultSets = 1, defaultReps = 20, defaultRestSeconds = 30, alternatives = "Outdoor Brisk Walk, Stair Climber"),
        ExerciseTemplateEntity(name = "Stationary Cycling Intervals", category = "Cardio", targetMuscle = "Cardiorespiratory & Quads", equipment = "Bike", defaultSets = 1, defaultReps = 20, defaultRestSeconds = 30, alternatives = "Outdoor Cycling, Elliptical"),
        ExerciseTemplateEntity(name = "Jump Rope Conditioning", category = "Cardio", targetMuscle = "Agility & Endurance", equipment = "Jump Rope", defaultSets = 5, defaultReps = 60, defaultRestSeconds = 30, alternatives = "Shadow Boxing, Jumping Jacks")
    )

    fun generateDailyQuests(profileId: String, dateKey: String, goal: FitnessGoal): List<QuestEntity> {
        val label = "Expires tonight"
        return listOf(
            QuestEntity(
                profileId = profileId,
                periodKey = dateKey,
                code = "DAILY_WORKOUT",
                title = "Dungeon Clear: Daily Training",
                description = "Complete at least 1 workout session today.",
                difficulty = "C-Rank",
                xpReward = 50,
                targetValue = 1,
                currentValue = 0,
                isWeekly = false,
                expiresAtLabel = label
            ),
            QuestEntity(
                profileId = profileId,
                periodKey = dateKey,
                code = "DAILY_PROTEIN",
                title = "Mana Fuel: Hit Protein Target",
                description = "Reach your daily protein gram goal to support ${goal.label.lowercase()}.",
                difficulty = "B-Rank",
                xpReward = 30,
                targetValue = 100,
                currentValue = 0,
                isWeekly = false,
                expiresAtLabel = label
            ),
            QuestEntity(
                profileId = profileId,
                periodKey = dateKey,
                code = "DAILY_MEALS",
                title = "Supply Audit: Log 3 Meals",
                description = "Record at least 3 meal entries in your Food Diary today.",
                difficulty = "D-Rank",
                xpReward = 20,
                targetValue = 3,
                currentValue = 0,
                isWeekly = false,
                expiresAtLabel = label
            ),
            QuestEntity(
                profileId = profileId,
                periodKey = dateKey,
                code = "DAILY_WATER",
                title = "Elixir Mastery: Hydration Goal",
                description = "Drink your daily water target in ml.",
                difficulty = "E-Rank",
                xpReward = 10,
                targetValue = 100,
                currentValue = 0,
                isWeekly = false,
                expiresAtLabel = label
            ),
            QuestEntity(
                profileId = profileId,
                periodKey = dateKey,
                code = "DAILY_ACTIVITY",
                title = "Scout Patrol: Active Movement",
                description = "Log a walking, cardio, or recovery movement session (20+ min).",
                difficulty = "D-Rank",
                xpReward = 25,
                targetValue = 20,
                currentValue = 0,
                isWeekly = false,
                expiresAtLabel = label
            )
        )
    }

    fun generateWeeklyChallenges(profileId: String, weekKey: String): List<QuestEntity> {
        val label = "Ends Sunday 23:59"
        return listOf(
            QuestEntity(
                profileId = profileId,
                periodKey = weekKey,
                code = "WEEKLY_WORKOUTS_3",
                title = "Boss Raid: Iron Vanguard (3 Workouts)",
                description = "Complete 3 strength or conditioning sessions this week.",
                difficulty = "Boss",
                xpReward = 100,
                targetValue = 3,
                currentValue = 0,
                isWeekly = true,
                expiresAtLabel = label
            ),
            QuestEntity(
                profileId = profileId,
                periodKey = weekKey,
                code = "WEEKLY_LOGGING_5",
                title = "Boss Raid: Precision Ledger",
                description = "Log food on at least 5 days this week for reliable trend tracking.",
                difficulty = "A-Rank",
                xpReward = 100,
                targetValue = 5,
                currentValue = 0,
                isWeekly = true,
                expiresAtLabel = label
            ),
            QuestEntity(
                profileId = profileId,
                periodKey = weekKey,
                code = "WEEKLY_PR",
                title = "Boss Raid: Break One Limit",
                description = "Set a new personal record in any tracked exercise.",
                difficulty = "Boss",
                xpReward = 100,
                targetValue = 1,
                currentValue = 0,
                isWeekly = true,
                expiresAtLabel = label
            ),
            QuestEntity(
                profileId = profileId,
                periodKey = weekKey,
                code = "WEEKLY_CARDIO_90",
                title = "Boss Raid: Stamina Gate",
                description = "Accumulate 90+ minutes of total activity or cardio this week.",
                difficulty = "A-Rank",
                xpReward = 100,
                targetValue = 90,
                currentValue = 0,
                isWeekly = true,
                expiresAtLabel = label
            )
        )
    }

    fun initialAchievements(profileId: String): List<AchievementEntity> = listOf(
        AchievementEntity(id = "${profileId}_first_meal", profileId = profileId, title = "First Ration Logged", description = "Record your very first meal in the Food Diary.", titleReward = "Supply Scout", xpBonus = 20),
        AchievementEntity(id = "${profileId}_first_workout", profileId = profileId, title = "First Gate Cleared", description = "Complete your first logged workout session.", titleReward = "Gate Striker", xpBonus = 40),
        AchievementEntity(id = "${profileId}_protein_master", profileId = profileId, title = "Protein Alchemist", description = "Hit 100% of your daily protein target.", titleReward = "Anabolic Sage", xpBonus = 30),
        AchievementEntity(id = "${profileId}_hydration_hero", profileId = profileId, title = "Aqua Breathing", description = "Meet your daily hydration goal.", titleReward = "Flow Keeper", xpBonus = 20),
        AchievementEntity(id = "${profileId}_pr_breaker", profileId = profileId, title = "Limit Breaker", description = "Set a new Personal Record on an exercise.", titleReward = "Limit Breaker", xpBonus = 50),
        AchievementEntity(id = "${profileId}_streak_3", profileId = profileId, title = "Unbroken Will", description = "Maintain a 3-day active logging or training streak.", titleReward = "Iron Disciple", xpBonus = 50),
        AchievementEntity(id = "${profileId}_rank_d", profileId = profileId, title = "D-Rank Awakening", description = "Reach Level 5 and earn D-Rank promotion.", titleReward = "D-Rank Vanguard", xpBonus = 75),
        AchievementEntity(id = "${profileId}_rank_c", profileId = profileId, title = "C-Rank Ascension", description = "Reach Level 10 and earn C-Rank promotion.", titleReward = "Shadow Commander", xpBonus = 120)
    )
}
