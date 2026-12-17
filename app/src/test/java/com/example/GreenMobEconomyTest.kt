package com.example

import com.example.data.model.GreenMobEconomy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GreenMobEconomyTest {

    @Test
    fun currencyConversionsMatchSpecification() {
        assertEquals(1.0, GreenMobEconomy.coinsToInr(21.4), 0.0001)
        assertEquals(1.0, GreenMobEconomy.coinsToUsd(1862.0), 0.0001)
    }

    @Test
    fun dailyStreakStartsAt2AddsHalfEachDayAndResetsAfter14() {
        val (d1, r1) = GreenMobEconomy.nextStreakDayAndReward(0L)
        assertEquals(1, d1)
        assertEquals(2.0, r1, 0.0001)

        val (d2, r2) = GreenMobEconomy.nextStreakDayAndReward(1L)
        assertEquals(2, d2)
        assertEquals(2.5, r2, 0.0001)

        val (d14, r14) = GreenMobEconomy.nextStreakDayAndReward(13L)
        assertEquals(14, d14)
        assertEquals(8.5, r14, 0.0001)

        val (resetDay, resetReward) = GreenMobEconomy.nextStreakDayAndReward(14L)
        assertEquals(1, resetDay)
        assertEquals(2.0, resetReward, 0.0001)
    }

    @Test
    fun referralMultiplierScalesProportionallyWithActiveFriends() {
        assertEquals(1.0, GreenMobEconomy.computeMultiplier(0), 0.0001)
        assertEquals(1.5, GreenMobEconomy.computeMultiplier(1), 0.0001)
        assertEquals(2.0, GreenMobEconomy.computeMultiplier(2), 0.0001)
        assertEquals(2.5, GreenMobEconomy.computeMultiplier(3), 0.0001)
    }

    @Test
    fun spinWheelProbabilitiesFollowWeightedDistribution() {
        val counts = mutableMapOf<Double, Int>()
        val trials = 20_000
        repeat(trials) {
            val slice = GreenMobEconomy.rollSpinSlice()
            counts[slice.coins] = (counts[slice.coins] ?: 0) + 1
        }
        val p2 = (counts[2.0] ?: 0) / trials.toDouble()
        val p225 = (counts[2.25] ?: 0) / trials.toDouble()
        val p25 = (counts[2.5] ?: 0) / trials.toDouble()
        val p45 = (counts[4.5] ?: 0) / trials.toDouble()
        val p5 = (counts[5.0] ?: 0) / trials.toDouble()

        assertTrue("Expected ~50% for 2 coins, got $p2", p2 in 0.47..0.53)
        assertTrue("Expected ~25% for 2.25 coins, got $p225", p225 in 0.22..0.28)
        assertTrue("Expected ~17% for 2.5 coins, got $p25", p25 in 0.14..0.20)
        assertTrue("Expected ~5% for 4.5 coins, got $p45", p45 in 0.035..0.065)
        assertTrue("Expected ~2.5% for 5 coins, got $p5", p5 in 0.015..0.035)
    }
}
