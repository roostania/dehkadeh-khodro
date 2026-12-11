package ir.hamrahkhodro.carservice.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vehicles")
data class Vehicle(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val presetId: String,
    val plateNumber: String = "",
    val modelYear: String = "",
    val currentOdometerKm: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis()
)
