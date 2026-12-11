package ir.hamrahkhodro.carservice

import android.app.Application
import ir.hamrahkhodro.carservice.billing.BazaarBillingManager
import ir.hamrahkhodro.carservice.data.db.AppDatabase
import ir.hamrahkhodro.carservice.data.prefs.AppPreferences

class HamrahKhodroApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val preferences: AppPreferences by lazy { AppPreferences(this) }
    val billingManager: BazaarBillingManager by lazy { BazaarBillingManager(this, preferences) }

    override fun onCreate() {
        super.onCreate()
        AppDatabase.prewarmAsync(database)
    }
}
