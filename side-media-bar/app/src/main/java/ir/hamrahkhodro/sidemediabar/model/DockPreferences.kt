package ir.hamrahkhodro.sidemediabar.model

import android.content.Context
import android.content.SharedPreferences
import ir.hamrahkhodro.sidemediabar.media.VolumeCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Immutable configuration state for the persistent left-side media and volume dock.
 */
data class DockSettings(
    val enabled: Boolean = true,
    val barWidthDp: Int = 56,
    val backgroundAlphaPercent: Int = 92,
    val fullHeight: Boolean = true,
    val autoStartOnBoot: Boolean = true,
    val showSystemVolumeUi: Boolean = false,
    val lastNonZeroVolume: Int = -1
)

/**
 * SharedPreferences-backed settings store that publishes live updates via [StateFlow].
 */
class DockPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<DockSettings> = _settings.asStateFlow()

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        _settings.value = readSettings()
    }

    init {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    fun readSettings(): DockSettings = DockSettings(
        enabled = prefs.getBoolean(KEY_ENABLED, true),
        barWidthDp = VolumeCalculator.clampBarWidthDp(prefs.getInt(KEY_BAR_WIDTH_DP, 56)),
        backgroundAlphaPercent = VolumeCalculator.clampAlphaPercent(
            prefs.getInt(KEY_BG_ALPHA_PERCENT, 92)
        ),
        fullHeight = prefs.getBoolean(KEY_FULL_HEIGHT, true),
        autoStartOnBoot = prefs.getBoolean(KEY_AUTO_START_ON_BOOT, true),
        showSystemVolumeUi = prefs.getBoolean(KEY_SHOW_SYSTEM_VOLUME_UI, false),
        lastNonZeroVolume = prefs.getInt(KEY_LAST_NON_ZERO_VOLUME, -1)
    )

    fun setEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun setBarWidthDp(widthDp: Int) {
        prefs.edit().putInt(KEY_BAR_WIDTH_DP, VolumeCalculator.clampBarWidthDp(widthDp)).apply()
    }

    fun setBackgroundAlphaPercent(alphaPercent: Int) {
        prefs.edit()
            .putInt(KEY_BG_ALPHA_PERCENT, VolumeCalculator.clampAlphaPercent(alphaPercent))
            .apply()
    }

    fun setFullHeight(fullHeight: Boolean) {
        prefs.edit().putBoolean(KEY_FULL_HEIGHT, fullHeight).apply()
    }

    fun setAutoStartOnBoot(autoStart: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_START_ON_BOOT, autoStart).apply()
    }

    fun setShowSystemVolumeUi(showUi: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_SYSTEM_VOLUME_UI, showUi).apply()
    }

    fun saveLastNonZeroVolume(volume: Int) {
        if (volume > 0) {
            prefs.edit().putInt(KEY_LAST_NON_ZERO_VOLUME, volume).apply()
        }
    }

    companion object {
        private const val PREFS_NAME = "side_dock_prefs"
        private const val KEY_ENABLED = "dock_enabled"
        private const val KEY_BAR_WIDTH_DP = "bar_width_dp"
        private const val KEY_BG_ALPHA_PERCENT = "bg_alpha_percent"
        private const val KEY_FULL_HEIGHT = "full_height"
        private const val KEY_AUTO_START_ON_BOOT = "auto_start_on_boot"
        private const val KEY_SHOW_SYSTEM_VOLUME_UI = "show_system_volume_ui"
        private const val KEY_LAST_NON_ZERO_VOLUME = "last_non_zero_volume"
    }
}
