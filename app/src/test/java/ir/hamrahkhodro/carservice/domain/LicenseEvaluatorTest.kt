package ir.hamrahkhodro.carservice.domain

import ir.hamrahkhodro.carservice.billing.LicenseEvaluator
import ir.hamrahkhodro.carservice.billing.LicenseStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

class LicenseEvaluatorTest {

    private val dayMillis = TimeUnit.DAYS.toMillis(1)

    @Test
    fun evaluate_whenPurchasedInBazaar_isUnlockedPro() {
        val start = 1_700_000_000_000L
        val eval = LicenseEvaluator.evaluate(
            isProPurchased = true,
            hasActiveSubscription = false,
            trialStartMillis = start,
            lastSeenMillis = start + 100 * dayMillis,
            nowMillis = start + 100 * dayMillis
        )
        assertTrue(eval.isUnlocked)
        assertEquals(LicenseStatus.PRO_PURCHASED, eval.status)
    }

    @Test
    fun evaluate_within60Days_isTrialActiveWithRemainingDays() {
        val start = 1_700_000_000_000L
        val eval = LicenseEvaluator.evaluate(
            isProPurchased = false,
            hasActiveSubscription = false,
            trialStartMillis = start,
            lastSeenMillis = start + 15 * dayMillis,
            nowMillis = start + 15 * dayMillis
        )
        assertTrue(eval.isUnlocked)
        assertEquals(LicenseStatus.LOCAL_TRIAL_ACTIVE, eval.status)
        assertEquals(45, eval.trialDaysRemaining)
    }

    @Test
    fun evaluate_after60Days_isExpiredAndLocked() {
        val start = 1_700_000_000_000L
        val eval = LicenseEvaluator.evaluate(
            isProPurchased = false,
            hasActiveSubscription = false,
            trialStartMillis = start,
            lastSeenMillis = start + 60 * dayMillis + 1000L,
            nowMillis = start + 60 * dayMillis + 1000L
        )
        assertFalse(eval.isUnlocked)
        assertEquals(LicenseStatus.TRIAL_EXPIRED, eval.status)
        assertEquals(0, eval.trialDaysRemaining)
    }

    @Test
    fun evaluate_clockRollback_usesLastSeenMillis() {
        val start = 1_700_000_000_000L
        val eval = LicenseEvaluator.evaluate(
            isProPurchased = false,
            hasActiveSubscription = false,
            trialStartMillis = start,
            lastSeenMillis = start + 65 * dayMillis,
            nowMillis = start + 5 * dayMillis
        )
        assertFalse(eval.isUnlocked)
        assertEquals(LicenseStatus.TRIAL_EXPIRED, eval.status)
    }
}
