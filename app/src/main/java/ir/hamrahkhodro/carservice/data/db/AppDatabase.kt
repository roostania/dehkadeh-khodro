package ir.hamrahkhodro.carservice.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import ir.hamrahkhodro.carservice.data.defaults.DefaultServicesCatalog
import ir.hamrahkhodro.carservice.data.model.ChecklistItem
import ir.hamrahkhodro.carservice.data.model.DocumentReminder
import ir.hamrahkhodro.carservice.data.model.ServiceItem
import ir.hamrahkhodro.carservice.data.model.ServiceRecord
import ir.hamrahkhodro.carservice.data.model.Vehicle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Vehicle::class,
        ServiceItem::class,
        ServiceRecord::class,
        DocumentReminder::class,
        ChecklistItem::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun carDao(): CarDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(appContext: Context): AppDatabase {
            return Room.databaseBuilder(
                appContext,
                AppDatabase::class.java,
                "hamrah_khodro.db"
            ).build()
        }

        suspend fun ensureInitialized(db: AppDatabase): Long {
            val dao = db.carDao()
            if (dao.getChecklistCount() == 0) {
                dao.insertChecklistItems(DefaultServicesCatalog.defaultChecklistItems())
            }
            val vehicles = dao.getAllVehiclesOnce()
            return if (vehicles.isEmpty()) {
                dao.createVehicleWithDefaults(
                    Vehicle(
                        name = "خودروی من",
                        presetId = "general",
                        plateNumber = "",
                        modelYear = "",
                        currentOdometerKm = 0
                    )
                )
            } else {
                vehicles.first().id
            }
        }

        fun prewarmAsync(db: AppDatabase) {
            CoroutineScope(Dispatchers.IO).launch {
                ensureInitialized(db)
            }
        }
    }
}
