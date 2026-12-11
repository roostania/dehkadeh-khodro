package ir.hamrahkhodro.carservice.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import ir.hamrahkhodro.carservice.data.defaults.DefaultServicesCatalog
import ir.hamrahkhodro.carservice.data.model.ChecklistItem
import ir.hamrahkhodro.carservice.data.model.DocumentReminder
import ir.hamrahkhodro.carservice.data.model.ServiceItem
import ir.hamrahkhodro.carservice.data.model.ServiceRecord
import ir.hamrahkhodro.carservice.data.model.Vehicle
import kotlinx.coroutines.flow.Flow

@Dao
interface CarDao {

    @Query("SELECT * FROM vehicles ORDER BY createdAtMillis ASC")
    fun observeVehicles(): Flow<List<Vehicle>>

    @Query("SELECT * FROM vehicles ORDER BY createdAtMillis ASC")
    suspend fun getAllVehiclesOnce(): List<Vehicle>

    @Query("SELECT * FROM vehicles WHERE id = :vehicleId")
    fun observeVehicle(vehicleId: Long): Flow<Vehicle?>

    @Query("SELECT * FROM vehicles WHERE id = :vehicleId")
    suspend fun getVehicleById(vehicleId: Long): Vehicle?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicle(vehicle: Vehicle): Long

    @Update
    suspend fun updateVehicle(vehicle: Vehicle)

    @Delete
    suspend fun deleteVehicle(vehicle: Vehicle)

    @Query("UPDATE vehicles SET currentOdometerKm = :odometerKm WHERE id = :vehicleId")
    suspend fun updateOdometer(vehicleId: Long, odometerKm: Int)

    // Service Items
    @Query("SELECT * FROM service_items WHERE vehicleId = :vehicleId ORDER BY sortOrder ASC, id ASC")
    fun observeServicesForVehicle(vehicleId: Long): Flow<List<ServiceItem>>

    @Query("SELECT * FROM service_items WHERE vehicleId = :vehicleId ORDER BY sortOrder ASC, id ASC")
    suspend fun getServicesForVehicleOnce(vehicleId: Long): List<ServiceItem>

    @Query("SELECT * FROM service_items WHERE id = :serviceId")
    suspend fun getServiceById(serviceId: Long): ServiceItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServices(items: List<ServiceItem>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(item: ServiceItem): Long

    @Update
    suspend fun updateService(item: ServiceItem)

    @Delete
    suspend fun deleteService(item: ServiceItem)

    @Query("UPDATE service_items SET activeIntervalKm = :intervalKm WHERE id = :serviceId")
    suspend fun updateServiceIntervalKm(serviceId: Long, intervalKm: Int)

    @Query("UPDATE service_items SET activeIntervalKm = standardIntervalKm, activeIntervalMonths = standardIntervalMonths WHERE id = :serviceId")
    suspend fun resetSingleServiceToStandard(serviceId: Long)

    @Query("UPDATE service_items SET activeIntervalKm = standardIntervalKm, activeIntervalMonths = standardIntervalMonths WHERE vehicleId = :vehicleId")
    suspend fun resetAllServicesToStandard(vehicleId: Long)

    // Service Records
    @Query("SELECT * FROM service_records WHERE vehicleId = :vehicleId ORDER BY performedAtMillis DESC, id DESC")
    fun observeRecordsForVehicle(vehicleId: Long): Flow<List<ServiceRecord>>

    @Query("SELECT * FROM service_records WHERE vehicleId = :vehicleId ORDER BY performedAtMillis DESC, id DESC")
    suspend fun getRecordsForVehicleOnce(vehicleId: Long): List<ServiceRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: ServiceRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecords(records: List<ServiceRecord>)

    @Delete
    suspend fun deleteRecord(record: ServiceRecord)

    // Document Reminders
    @Query("SELECT * FROM document_reminders WHERE vehicleId = :vehicleId ORDER BY id ASC")
    fun observeRemindersForVehicle(vehicleId: Long): Flow<List<DocumentReminder>>

    @Query("SELECT * FROM document_reminders WHERE vehicleId = :vehicleId ORDER BY id ASC")
    suspend fun getRemindersForVehicleOnce(vehicleId: Long): List<DocumentReminder>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminders(reminders: List<DocumentReminder>)

    @Update
    suspend fun updateReminder(reminder: DocumentReminder)

    // Checklist
    @Query("SELECT * FROM checklist_items ORDER BY sortOrder ASC, id ASC")
    fun observeChecklist(): Flow<List<ChecklistItem>>

    @Query("SELECT COUNT(*) FROM checklist_items")
    suspend fun getChecklistCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChecklistItems(items: List<ChecklistItem>)

    @Query("UPDATE checklist_items SET isChecked = :checked WHERE id = :id")
    suspend fun updateChecklistChecked(id: Long, checked: Boolean)

    @Query("UPDATE checklist_items SET isChecked = 0")
    suspend fun resetAllChecklistItems()

    @Transaction
    suspend fun createVehicleWithDefaults(vehicle: Vehicle): Long {
        val id = insertVehicle(vehicle)
        val services = DefaultServicesCatalog.createServicesForVehicle(id, vehicle.presetId)
        insertServices(services)
        val reminders = DefaultServicesCatalog.createDefaultRemindersForVehicle(id)
        insertReminders(reminders)
        return id
    }

    @Transaction
    suspend fun recordServiceCompletion(
        vehicleId: Long,
        serviceId: Long,
        odometerKm: Int,
        costToman: Long,
        note: String,
        performedAtMillis: Long,
        updateVehicleOdometerIfHigher: Boolean = true
    ) {
        val service = getServiceById(serviceId) ?: return
        val updated = service.copy(
            lastServiceKm = odometerKm,
            lastServiceMillis = performedAtMillis,
            lastNote = note
        )
        updateService(updated)
        insertRecord(
            ServiceRecord(
                vehicleId = vehicleId,
                serviceItemId = serviceId,
                serviceTitle = service.title,
                odometerKm = odometerKm,
                performedAtMillis = performedAtMillis,
                costToman = costToman,
                note = note
            )
        )
        if (updateVehicleOdometerIfHigher) {
            val vehicle = getVehicleById(vehicleId)
            if (vehicle != null && odometerKm > vehicle.currentOdometerKm) {
                updateOdometer(vehicleId, odometerKm)
            }
        }
    }

    @Transaction
    suspend fun recordBatchServices(
        vehicleId: Long,
        serviceIds: List<Long>,
        odometerKm: Int,
        totalCostToman: Long,
        note: String,
        performedAtMillis: Long
    ) {
        if (serviceIds.isEmpty()) return
        val perItemCost = if (totalCostToman > 0L) totalCostToman / serviceIds.size else 0L
        serviceIds.forEachIndexed { idx, sid ->
            val service = getServiceById(sid) ?: return@forEachIndexed
            updateService(
                service.copy(
                    lastServiceKm = odometerKm,
                    lastServiceMillis = performedAtMillis,
                    lastNote = note
                )
            )
            // Put remainder cost on first item so sum matches totalCostToman
            val itemCost = if (idx == 0 && totalCostToman > 0L) {
                perItemCost + (totalCostToman % serviceIds.size)
            } else {
                perItemCost
            }
            insertRecord(
                ServiceRecord(
                    vehicleId = vehicleId,
                    serviceItemId = sid,
                    serviceTitle = service.title,
                    odometerKm = odometerKm,
                    performedAtMillis = performedAtMillis,
                    costToman = itemCost,
                    note = note
                )
            )
        }
        val vehicle = getVehicleById(vehicleId)
        if (vehicle != null && odometerKm > vehicle.currentOdometerKm) {
            updateOdometer(vehicleId, odometerKm)
        }
    }

    @Query("DELETE FROM vehicles")
    suspend fun clearAllVehicles()
}
