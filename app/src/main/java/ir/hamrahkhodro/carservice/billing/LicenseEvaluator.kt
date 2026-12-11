package ir.hamrahkhodro.carservice.billing

import java.util.concurrent.TimeUnit
import kotlin.math.ceil

enum class LicenseStatus {
    PRO_PURCHASED,
    BAZAAR_SUBSCRIPTION_ACTIVE,
    LOCAL_TRIAL_ACTIVE,
    TRIAL_EXPIRED
}

data class LicenseEvaluation(
    val status: LicenseStatus,
    val isUnlocked: Boolean,
    val trialDaysRemaining: Int,
    val trialTotalDays: Int
)

object LicenseEvaluator {

    fun evaluate(
        isProPurchased: Boolean,
        hasActiveSubscription: Boolean,
        trialStartMillis: Long,
        lastSeenMillis: Long,
        nowMillis: Long,
        trialDays: Int = BazaarConfig.FREE_TRIAL_DAYS
    ): LicenseEvaluation {
        if (isProPurchased) {
            return LicenseEvaluation(
                status = LicenseStatus.PRO_PURCHASED,
                isUnlocked = true,
                trialDaysRemaining = 0,
                trialTotalDays = trialDays
            )
        }

        if (hasActiveSubscription) {
            return LicenseEvaluation(
                status = LicenseStatus.BAZAAR_SUBSCRIPTION_ACTIVE,
                isUnlocked = true,
                trialDaysRemaining = 0,
                trialTotalDays = trialDays
            )
        }

        val effectiveNow = maxOf(nowMillis, lastSeenMillis)
        val trialDurationMillis = TimeUnit.DAYS.toMillis(trialDays.toLong())
        val elapsedMillis = (effectiveNow - trialStartMillis).coerceAtLeast(0L)
        val remainingMillis = (trialDurationMillis - elapsedMillis).coerceAtLeast(0L)

        if (remainingMillis > 0L) {
            val daysLeft = ceil(remainingMillis.toDouble() / TimeUnit.DAYS.toMillis(1).toDouble()).toInt()
                .coerceIn(1, trialDays)
            return LicenseEvaluation(
                status = LicenseStatus.LOCAL_TRIAL_ACTIVE,
                isUnlocked = true,
                trialDaysRemaining = daysLeft,
                trialTotalDays = trialDays
            )
        }

        return LicenseEvaluation(
            status = LicenseStatus.TRIAL_EXPIRED,
            isUnlocked = false,
            trialDaysRemaining = 0,
            trialTotalDays = trialDays
        )
    }
}
