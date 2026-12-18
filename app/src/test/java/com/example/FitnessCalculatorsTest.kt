package com.example

import com.example.domain.ActivityLevel
import com.example.domain.BiologicalSex
import com.example.domain.FitnessCalculators
import com.example.domain.FitnessGoal
import com.example.domain.HunterRank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FitnessCalculatorsTest {

    @Test
    fun `mifflin st jeor bmr matches expected formula`() {
        val maleBmr = FitnessCalculators.calculateBmr(
            weightKg = 75.0,
            heightCm = 175.0,
            age = 25,
            sex = BiologicalSex.MALE
        )
        // 10*75 + 6.25*175 - 5*25 + 5 = 750 + 1093.75 - 125 + 5 = 1723.75 -> 1724
        assertEquals(1724, maleBmr)

        val femaleBmr = FitnessCalculators.calculateBmr(
            weightKg = 60.0,
            heightCm = 165.0,
            age = 25,
            sex = BiologicalSex.FEMALE
        )
        // 600 + 1031.25 - 125 - 161 = 1345.25 -> 1345
        assertEquals(1345, femaleBmr)
    }

    @Test
    fun `conservative calorie target respects minimum safety floor`() {
        val targets = FitnessCalculators.calculateTargets(
            weightKg = 50.0,
            targetWeightKg = 47.0,
            heightCm = 155.0,
            age = 30,
            sex = BiologicalSex.FEMALE,
            activityLevel = ActivityLevel.SEDENTARY,
            goal = FitnessGoal.FAT_LOSS
        )
        assertTrue(targets.calorieTarget >= 1250)
        assertTrue(targets.proteinTargetG >= 80)
        assertTrue(targets.waterTargetMl in 2000..4500)
    }

    @Test
    fun `daily expenditure breakdown sums cleanly without double counting`() {
        val breakdown = FitnessCalculators.calculateDailyExpenditure(
            bmr = 1700,
            activityLevel = ActivityLevel.MODERATE,
            steps = 7500,
            exerciseCalories = 280
        )
        assertEquals(
            breakdown.bmrCalories + breakdown.dailyActivityCalories + breakdown.exerciseCalories,
            breakdown.totalEstimatedExpenditure
        )
        assertEquals(280, breakdown.exerciseCalories)
    }

    @Test
    fun `level curve and hunter rank progression advance accurately`() {
        val level1 = FitnessCalculators.calculateLevelProgress(0)
        assertEquals(1, level1.level)
        assertEquals(HunterRank.E_RANK, level1.rank)

        // Level 1->2 (120), 2->3 (160), 3->4 (200), 4->5 (240) => total 720 XP for Level 5 (D Rank)
        val level5 = FitnessCalculators.calculateLevelProgress(720)
        assertEquals(5, level5.level)
        assertEquals(HunterRank.D_RANK, level5.rank)
        assertEquals(0, level5.xpIntoCurrentLevel)
    }

    @Test
    fun `unit conversions round trip closely`() {
        val lb = FitnessCalculators.kgToLb(70.0)
        val backKg = FitnessCalculators.lbToKg(lb)
        assertEquals(70.0, backKg, 0.01)

        val (ft, inches) = FitnessCalculators.cmToFeetInches(178.0)
        assertEquals(5, ft)
        assertEquals(10, inches)
    }

    @Test
    fun `weekKeyForDateKey maps dates in same week identically and handles invalid inputs`() {
        val today = FitnessCalculators.todayDateKey()
        assertEquals(FitnessCalculators.currentWeekKey(), FitnessCalculators.weekKeyForDateKey(today))
        assertEquals("", FitnessCalculators.weekKeyForDateKey("invalid-date"))

        val w1 = FitnessCalculators.weekKeyForDateKey("2026-03-02")
        val w2 = FitnessCalculators.weekKeyForDateKey("2026-03-04")
        val nextWeek = FitnessCalculators.weekKeyForDateKey("2026-03-10")
        assertEquals(w1, w2)
        assertTrue(w1 != nextWeek)
    }

    @Test
    fun `macro calories remain aligned with calorie target on extreme inputs`() {
        val targets = FitnessCalculators.calculateTargets(
            weightKg = 140.0,
            targetWeightKg = 80.0,
            heightCm = 172.0,
            age = 35,
            sex = BiologicalSex.MALE,
            activityLevel = ActivityLevel.SEDENTARY,
            goal = FitnessGoal.FAT_LOSS
        )
        val proteinCalories = targets.proteinTargetG * 4
        val macroSum = proteinCalories + targets.fatTargetG * 9 + targets.carbTargetG * 4
        assertTrue("Protein should be capped around 42% of calorieTarget", proteinCalories <= (targets.calorieTarget * 0.43).toInt())
        assertTrue("Total macro calories ($macroSum) should stay within ~100 kcal of calorieTarget (${targets.calorieTarget})", kotlin.math.abs(macroSum - targets.calorieTarget) <= 100)
    }
}

