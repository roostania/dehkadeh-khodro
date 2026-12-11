package ir.hamrahkhodro.carservice.domain

import ir.hamrahkhodro.carservice.data.model.ServiceItem
import kotlin.math.max
import kotlin.math.roundToInt

enum class ServiceHealthStatus(val priority: Int, val labelFa: String) {
    OVERDUE(0, "سررسید گذشته"),
    DUE_SOON(1, "نزدیک به تعویض"),
    OK(2, "سالم و عادی"),
    NOT_RECORDED(3, "ثبت نشده")
}

data class ServiceEvaluation(
    val item: ServiceItem,
    val currentOdometerKm: Int,
    val nextDueKm: Int?,
    val remainingKm: Int?,
    val kmSinceLastService: Int?,
    val progressUsed: Float,
    val progressRemaining: Float,
    val status: ServiceHealthStatus,
    val isCustomInterval: Boolean
)

object ServiceCalculator {

    /**
     * Computes warning threshold in km before nextDueKm:
     * 15% of active interval, clamped between 500 km and 3,000 km.
     */
    fun dueSoonThresholdKm(activeIntervalKm: Int): Int {
        val proportional = (activeIntervalKm * 0.15f).roundToInt()
        return proportional.coerceIn(500, 3000)
    }

    fun evaluate(item: ServiceItem, currentOdometerKm: Int): ServiceEvaluation {
        val interval = max(item.activeIntervalKm, 100)
        val isCustomInterval = item.activeIntervalKm != item.standardIntervalKm
        val lastKm = item.lastServiceKm

        if (lastKm == null) {
            return ServiceEvaluation(
                item = item,
                currentOdometerKm = currentOdometerKm,
                nextDueKm = null,
                remainingKm = null,
                kmSinceLastService = null,
                progressUsed = 0f,
                progressRemaining = 1f,
                status = ServiceHealthStatus.NOT_RECORDED,
                isCustomInterval = isCustomInterval
            )
        }

        val nextDueKm = lastKm + interval
        val remainingKm = nextDueKm - currentOdometerKm
        val usedKm = currentOdometerKm - lastKm
        val usedFraction = (usedKm.toFloat() / interval.toFloat()).coerceIn(0f, 1.25f)
        val remainingFraction = (remainingKm.toFloat() / interval.toFloat()).coerceIn(0f, 1f)

        val threshold = dueSoonThresholdKm(interval)
        val status = when {
            remainingKm <= 0 -> ServiceHealthStatus.OVERDUE
            remainingKm <= threshold -> ServiceHealthStatus.DUE_SOON
            else -> ServiceHealthStatus.OK
        }

        return ServiceEvaluation(
            item = item,
            currentOdometerKm = currentOdometerKm,
            nextDueKm = nextDueKm,
            remainingKm = remainingKm,
            kmSinceLastService = usedKm,
            progressUsed = usedFraction,
            progressRemaining = remainingFraction,
            status = status,
            isCustomInterval = isCustomInterval
        )
    }

    fun sortByUrgency(evaluations: List<ServiceEvaluation>): List<ServiceEvaluation> {
        return evaluations.sortedWith(
            compareBy<ServiceEvaluation> { it.status.priority }
                .thenBy { it.remainingKm ?: Int.MAX_VALUE }
                .thenBy { it.item.sortOrder }
        )
    }
}
