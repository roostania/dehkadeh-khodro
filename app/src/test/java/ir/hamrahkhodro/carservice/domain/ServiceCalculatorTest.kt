package ir.hamrahkhodro.carservice.domain

import ir.hamrahkhodro.carservice.data.model.ServiceItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ServiceCalculatorTest {

    private fun sampleItem(
        standardKm: Int = 5000,
        activeKm: Int = 5000,
        lastKm: Int? = 100_000
    ) = ServiceItem(
        id = 1L,
        vehicleId = 1L,
        key = "engine_oil",
        title = "روغن موتور",
        category = "موتور و روانکار",
        iconKey = "oil",
        standardIntervalKm = standardKm,
        activeIntervalKm = activeKm,
        lastServiceKm = lastKm
    )

    @Test
    fun evaluate_notRecorded_returnsNullDueAndNotRecordedStatus() {
        val eval = ServiceCalculator.evaluate(sampleItem(lastKm = null), currentOdometerKm = 50_000)
        assertEquals(ServiceHealthStatus.NOT_RECORDED, eval.status)
        assertNull(eval.nextDueKm)
        assertNull(eval.remainingKm)
    }

    @Test
    fun evaluate_healthyService_calculatesNextDueAndRemaining() {
        val eval = ServiceCalculator.evaluate(sampleItem(activeKm = 5000, lastKm = 120_000), currentOdometerKm = 122_000)
        assertEquals(125_000, eval.nextDueKm)
        assertEquals(3_000, eval.remainingKm)
        assertEquals(ServiceHealthStatus.OK, eval.status)
        assertFalse(eval.isCustomInterval)
    }

    @Test
    fun evaluate_dueSoonWithinThreshold_returnsDueSoon() {
        // 15% of 5000 = 750 km threshold
        val eval = ServiceCalculator.evaluate(sampleItem(activeKm = 5000, lastKm = 120_000), currentOdometerKm = 124_400)
        assertEquals(600, eval.remainingKm)
        assertEquals(ServiceHealthStatus.DUE_SOON, eval.status)
    }

    @Test
    fun evaluate_overdueService_returnsOverdueWithNegativeRemaining() {
        val eval = ServiceCalculator.evaluate(sampleItem(activeKm = 5000, lastKm = 120_000), currentOdometerKm = 125_350)
        assertEquals(-350, eval.remainingKm)
        assertEquals(ServiceHealthStatus.OVERDUE, eval.status)
    }

    @Test
    fun evaluate_customInterval_marksIsCustomTrue() {
        val eval = ServiceCalculator.evaluate(sampleItem(standardKm = 5000, activeKm = 7000, lastKm = 100_000), currentOdometerKm = 102_000)
        assertTrue(eval.isCustomInterval)
        assertEquals(107_000, eval.nextDueKm)
        assertEquals(5_000, eval.remainingKm)
    }

    @Test
    fun sortByUrgency_placesOverdueFirstThenDueSoonThenOkThenNotRecorded() {
        val ok = ServiceCalculator.evaluate(sampleItem(lastKm = 120_000).copy(id = 1), 121_000)
        val notRec = ServiceCalculator.evaluate(sampleItem(lastKm = null).copy(id = 2), 121_000)
        val overdue = ServiceCalculator.evaluate(sampleItem(lastKm = 115_000).copy(id = 3), 121_000)
        val dueSoon = ServiceCalculator.evaluate(sampleItem(lastKm = 116_500).copy(id = 4), 121_000)

        val sorted = ServiceCalculator.sortByUrgency(listOf(ok, notRec, overdue, dueSoon))
        assertEquals(listOf(3L, 4L, 1L, 2L), sorted.map { it.item.id })
    }
}
