package ir.hamrahkhodro.sidemediabar.model

import android.content.Context
import android.content.SharedPreferences
import ir.hamrahkhodro.sidemediabar.media.VolumeCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Physical screen edge where the dock is anchored.
 */
enum class DockPosition {
    LEFT,
    RIGHT,
    TOP,
    BOTTOM;

    val isHorizontal: Boolean
        get() = this == TOP || this == BOTTOM

    companion object {
        fun fromName(name: String?): DockPosition =
            entries.firstOrNull { it.name == name } ?: LEFT
    }
}

/**
 * Strategy used to adjust volume and mute across diverse Android car head-unit MCUs.
 */
enum class VolumeControlMode {
    /** Tries system suggested volume -> direct stream volume -> software gain if MCU reverts both. */
    AUTO,
    /** Uses AudioManager.adjustSuggestedStreamVolume with USE_DEFAULT_STREAM_TYPE. */
    SYSTEM_SUGGESTED,
    /** Uses explicit AudioManager.setStreamVolume integer steps. */
    SYSTEM_DIRECT,
    /** Uses global audio mix attenuation (DynamicsProcessing) for MCU-locked head units. */
    SOFTWARE_GAIN;

    companion object {
        fun fromName(name: String?): VolumeControlMode =
            entries.firstOrNull { it.name == name } ?: AUTO
    }
}

/**
 * Immutable configuration state for the persistent media and volume dock.
 */
data class DockSettings(
    val enabled: Boolean = true,
    val position: DockPosition = DockPosition.LEFT,
    val barWidthDp: Int = 56,
    val backgroundAlphaPercent: Int = 92,
    val fullHeight: Boolean = true,
    val autoHideEnabled: Boolean = false,
    val autoHideDelaySeconds: Int = 5,
    val autoStartOnBoot: Boolean = true,
    val showSystemVolumeUi: Boolean = false,
    val preferStandardMediaKeys: Boolean = true,
    val volumeControlMode: VolumeControlMode = VolumeControlMode.AUTO,
    val lastNonZeroVolume: Int = -1,
    val softwareVolumeStep: Int = VolumeCalculator.SOFTWARE_MAX_STEPS,
    val softwareMuted: Boolean = false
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
        position = DockPosition.fromName(prefs.getString(KEY_POSITION, DockPosition.LEFT.name)),
        barWidthDp = VolumeCalculator.clampBarWidthDp(prefs.getInt(KEY_BAR_WIDTH_DP, 56)),
        backgroundAlphaPercent = VolumeCalculator.clampAlphaPercent(
            prefs.getInt(KEY_BG_ALPHA_PERCENT, 92)
        ),
        fullHeight = prefs.getBoolean(KEY_FULL_HEIGHT, true),
        autoHideEnabled = prefs.getBoolean(KEY_AUTO_HIDE_ENABLED, false),
        autoHideDelaySeconds = VolumeCalculator.clampAutoHideDelaySeconds(
            prefs.getInt(KEY_AUTO_HIDE_DELAY_SEC, 5)
        ),
        autoStartOnBoot = prefs.getBoolean(KEY_AUTO_START_ON_BOOT, true),
        showSystemVolumeUi = prefs.getBoolean(KEY_SHOW_SYSTEM_VOLUME_UI, false),
        preferStandardMediaKeys = prefs.getBoolean(KEY_PREFER_STANDARD_MEDIA_KEYS, true),
        volumeControlMode = VolumeControlMode.fromName(
            prefs.getString(KEY_VOLUME_MODE, VolumeControlMode.AUTO.name)
        ),
        lastNonZeroVolume = prefs.getInt(KEY_LAST_NON_ZERO_VOLUME, -1),
        softwareVolumeStep = prefs.getInt(
            KEY_SOFTWARE_VOLUME_STEP,
            VolumeCalculator.SOFTWARE_MAX_STEPS
        ).coerceIn(0, VolumeCalculator.SOFTWARE_MAX_STEPS),
        softwareMuted = prefs.getBoolean(KEY_SOFTWARE_MUTED, false)
    )

    fun setEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun setPosition(position: DockPosition) {
        prefs.edit().putString(KEY_POSITION, position.name).apply()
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

    fun setAutoHideEnabled(autoHide: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_HIDE_ENABLED, autoHide).apply()
    }

    fun setAutoHideDelaySeconds(seconds: Int) {
        prefs.edit()
            .putInt(KEY_AUTO_HIDE_DELAY_SEC, VolumeCalculator.clampAutoHideDelaySeconds(seconds))
            .apply()
    }

    fun setAutoStartOnBoot(autoStart: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_START_ON_BOOT, autoStart).apply()
    }

    fun setShowSystemVolumeUi(showUi: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_SYSTEM_VOLUME_UI, showUi).apply()
    }

    fun setPreferStandardMediaKeys(preferStandard: Boolean) {
        prefs.edit().putBoolean(KEY_PREFER_STANDARD_MEDIA_KEYS, preferStandard).apply()
    }

    fun setVolumeControlMode(mode: VolumeControlMode) {
        prefs.edit().putString(KEY_VOLUME_MODE, mode.name).apply()
    }

    fun saveLastNonZeroVolume(volume: Int) {
        if (volume > 0) {
            prefs.edit().putInt(KEY_LAST_NON_ZERO_VOLUME, volume).apply()
        }
    }

    fun saveSoftwareVolumeState(step: Int, muted: Boolean) {
        prefs.edit()
            .putInt(KEY_SOFTWARE_VOLUME_STEP, step.coerceIn(0, VolumeCalculator.SOFTWARE_MAX_STEPS))
            .putBoolean(KEY_SOFTWARE_MUTED, muted)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "side_dock_prefs"
        private const val KEY_ENABLED = "dock_enabled"
        private const val KEY_POSITION = "dock_position"
        private const val KEY_BAR_WIDTH_DP = "bar_width_dp"
        private const val KEY_BG_ALPHA_PERCENT = "bg_alpha_percent"
        private const val KEY_FULL_HEIGHT = "full_height"
        private const val KEY_AUTO_HIDE_ENABLED = "auto_hide_enabled"
        private const val KEY_AUTO_HIDE_DELAY_SEC = "auto_hide_delay_sec"
        private const val KEY_AUTO_START_ON_BOOT = "auto_start_on_boot"
        private const val KEY_SHOW_SYSTEM_VOLUME_UI = "show_system_volume_ui"
        private const val KEY_PREFER_STANDARD_MEDIA_KEYS = "prefer_standard_media_keys"
        private const val KEY_VOLUME_MODE = "volume_control_mode"
        private const val KEY_LAST_NON_ZERO_VOLUME = "last_non_zero_volume"
        private const val KEY_SOFTWARE_VOLUME_STEP = "software_volume_step"
        private const val KEY_SOFTWARE_MUTED = "software_muted"
    }
}
