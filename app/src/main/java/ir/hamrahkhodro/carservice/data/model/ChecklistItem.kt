package ir.hamrahkhodro.carservice.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "checklist_items")
data class ChecklistItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String,
    val isChecked: Boolean = false,
    val sortOrder: Int = 0
)
