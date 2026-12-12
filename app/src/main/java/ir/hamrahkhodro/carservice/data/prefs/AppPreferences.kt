package ir.hamrahkhodro.carservice.data.prefs

import android.content.Context
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object OrientationModes {
    const val LANDSCAPE = "LANDSCAPE"
    const val AUTO = "AUTO"
    const val PORTRAIT = "PORTRAIT"
}

data class UserSettings(
    val activeVehicleId: Long = 1L,
    val usePersianDigits: Boolean = true,
    val isDayMode: Boolean = false,
    val keepScreenOn: Boolean = true,
    val autoSortByUrgency: Boolean = true,
    val beepOnTouch: Boolean = true,
    val orientationMode: String = OrientationModes.LANDSCAPE,
    val trialStartMillis: Long = System.currentTimeMillis(),
    val lastSeenMillis: Long = System.currentTimeMillis(),
    val isProPurchased: Boolean = false,
    val hasActiveSubscription: Boolean = false
)

class AppPreferences(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("hamrah_khodro_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private fun resolveInitialInstallMillis(): Long {
        val stored = prefs.getLong(KEY_TRIAL_START_MILLIS, -1L)
        if (stored > 0L) return stored

        val pkgInstallTime = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                appContext.packageManager.getPackageInfo(
                    appContext.packageName,
                    android.content.pm.PackageManager.PackageInfoFlags.of(0)
                ).firstInstallTime
            } else {
                @Suppress("DEPRECATION")
                appContext.packageManager.getPackageInfo(appContext.packageName, 0).firstInstallTime
            }
        } catch (_: Exception) {
            System.currentTimeMillis()
        }
        val initial = minOf(pkgInstallTime, System.currentTimeMillis())
        prefs.edit().putLong(KEY_TRIAL_START_MILLIS, initial).apply()
        return initial
    }

    private fun loadSettings(): UserSettings {
        val trialStart = resolveInitialInstallMillis()
        val now = System.currentTimeMillis()
        val prevLastSeen = prefs.getLong(KEY_LAST_SEEN_MILLIS, trialStart)
        val lastSeen = maxOf(prevLastSeen, now)
        if (lastSeen > prevLastSeen) {
            prefs.edit().putLong(KEY_LAST_SEEN_MILLIS, lastSeen).apply()
        }

        return UserSettings(
            activeVehicleId = prefs.getLong(KEY_ACTIVE_VEHICLE_ID, 1L),
            usePersianDigits = prefs.getBoolean(KEY_PERSIAN_DIGITS, true),
            isDayMode = prefs.getBoolean(KEY_DAY_MODE, false),
            keepScreenOn = prefs.getBoolean(KEY_KEEP_SCREEN_ON, true),
            autoSortByUrgency = prefs.getBoolean(KEY_AUTO_SORT, true),
            beepOnTouch = prefs.getBoolean(KEY_BEEP_ON_TOUCH, true),
            orientationMode = prefs.getString(KEY_ORIENTATION_MODE, OrientationModes.LANDSCAPE)
                ?: OrientationModes.LANDSCAPE,
            trialStartMillis = trialStart,
            lastSeenMillis = lastSeen,
            isProPurchased = prefs.getBoolean(KEY_PRO_PURCHASED, false),
            hasActiveSubscription = prefs.getBoolean(KEY_ACTIVE_SUBSCRIPTION, false)
        )
    }

    fun touchLastSeen() {
        val now = System.currentTimeMillis()
        val next = maxOf(_settings.value.lastSeenMillis, now)
        prefs.edit().putLong(KEY_LAST_SEEN_MILLIS, next).apply()
        _settings.value = _settings.value.copy(lastSeenMillis = next)
    }

    fun setActiveVehicleId(id: Long) {
        prefs.edit().putLong(KEY_ACTIVE_VEHICLE_ID, id).apply()
        _settings.value = _settings.value.copy(activeVehicleId = id)
    }

    fun setUsePersianDigits(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PERSIAN_DIGITS, enabled).apply()
        _settings.value = _settings.value.copy(usePersianDigits = enabled)
    }

    fun setDayMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DAY_MODE, enabled).apply()
        _settings.value = _settings.value.copy(isDayMode = enabled)
    }

    fun setKeepScreenOn(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_KEEP_SCREEN_ON, enabled).apply()
        _settings.value = _settings.value.copy(keepScreenOn = enabled)
    }

    fun setAutoSortByUrgency(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_SORT, enabled).apply()
        _settings.value = _settings.value.copy(autoSortByUrgency = enabled)
    }

    fun setBeepOnTouch(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BEEP_ON_TOUCH, enabled).apply()
        _settings.value = _settings.value.copy(beepOnTouch = enabled)
    }

    fun setOrientationMode(mode: String) {
        prefs.edit().putString(KEY_ORIENTATION_MODE, mode).apply()
        _settings.value = _settings.value.copy(orientationMode = mode)
    }

    fun setProPurchased(purchased: Boolean) {
        prefs.edit().putBoolean(KEY_PRO_PURCHASED, purchased).apply()
        _settings.value = _settings.value.copy(isProPurchased = purchased)
    }

    fun setActiveSubscription(active: Boolean) {
        prefs.edit().putBoolean(KEY_ACTIVE_SUBSCRIPTION, active).apply()
        _settings.value = _settings.value.copy(hasActiveSubscription = active)
    }

    // Debug-only helper to test trial expiration cleanly
    fun debugSetTrialStartMillis(millis: Long) {
        prefs.edit()
            .putLong(KEY_TRIAL_START_MILLIS, millis)
            .putLong(KEY_LAST_SEEN_MILLIS, System.currentTimeMillis())
            .apply()
        _settings.value = _settings.value.copy(
            trialStartMillis = millis,
            lastSeenMillis = System.currentTimeMillis()
        )
    }

    companion object {
        private const val KEY_ACTIVE_VEHICLE_ID = "active_vehicle_id"
        private const val KEY_PERSIAN_DIGITS = "use_persian_digits"
        private const val KEY_DAY_MODE = "is_day_mode"
        private const val KEY_KEEP_SCREEN_ON = "keep_screen_on"
        private const val KEY_AUTO_SORT = "auto_sort_by_urgency"
        private const val KEY_BEEP_ON_TOUCH = "beep_on_touch"
        private const val KEY_ORIENTATION_MODE = "orientation_mode"
        private const val KEY_TRIAL_START_MILLIS = "trial_start_millis"
        private const val KEY_LAST_SEEN_MILLIS = "last_seen_millis"
        private const val KEY_PRO_PURCHASED = "pro_purchased"
        private const val KEY_ACTIVE_SUBSCRIPTION = "active_subscription"
    }
}
