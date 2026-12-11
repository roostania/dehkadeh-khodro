package ir.hamrahkhodro.carservice.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "service_items",
    foreignKeys = [
        ForeignKey(
            entity = Vehicle::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("vehicleId")]
)
data class ServiceItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val key: String,
    val title: String,
    val category: String,
    val iconKey: String,
    val description: String = "",
    val standardIntervalKm: Int,
    val activeIntervalKm: Int,
    val standardIntervalMonths: Int? = null,
    val activeIntervalMonths: Int? = null,
    val lastServiceKm: Int? = null,
    val lastServiceMillis: Long? = null,
    val lastNote: String = "",
    val isCustom: Boolean = false,
    val isCritical: Boolean = false,
    val sortOrder: Int = 0
)
