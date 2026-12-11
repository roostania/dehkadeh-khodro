package ir.hamrahkhodro.carservice.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "service_records",
    foreignKeys = [
        ForeignKey(
            entity = Vehicle::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("vehicleId"), Index("serviceItemId")]
)
data class ServiceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val serviceItemId: Long,
    val serviceTitle: String,
    val odometerKm: Int,
    val performedAtMillis: Long = System.currentTimeMillis(),
    val costToman: Long = 0L,
    val note: String = ""
)
