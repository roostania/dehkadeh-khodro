package ir.hamrahkhodro.carservice.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ir.hamrahkhodro.carservice.R

val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_extrabold, FontWeight.ExtraBold)
)

@Immutable
data class CockpitPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val cardBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentCyan: Color,
    val accentBlue: Color,
    val statusOk: Color,
    val statusOkTint: Color,
    val statusDueSoon: Color,
    val statusDueSoonTint: Color,
    val statusOverdue: Color,
    val statusOverdueTint: Color,
    val statusNeutral: Color,
    val statusNeutralTint: Color,
    val buttonOnAccent: Color
)

val DarkCockpitPalette = CockpitPalette(
    isDark = true,
    background = Color(0xFF080C14),
    surface = Color(0xFF111827),
    surfaceElevated = Color(0xFF1A2336),
    cardBorder = Color(0xFF28354D),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8),
    accentCyan = Color(0xFF06B6D4),
    accentBlue = Color(0xFF3B82F6),
    statusOk = Color(0xFF10B981),
    statusOkTint = Color(0x2210B981),
    statusDueSoon = Color(0xFFF59E0B),
    statusDueSoonTint = Color(0x28F59E0B),
    statusOverdue = Color(0xFFEF4444),
    statusOverdueTint = Color(0x2CEF4444),
    statusNeutral = Color(0xFF64748B),
    statusNeutralTint = Color(0x2464748B),
    buttonOnAccent = Color(0xFF04131A)
)

val DayCockpitPalette = CockpitPalette(
    isDark = false,
    background = Color(0xFFEEF2F7),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFF8FAFC),
    cardBorder = Color(0xFFCBD5E1),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    accentCyan = Color(0xFF0284C7),
    accentBlue = Color(0xFF2563EB),
    statusOk = Color(0xFF059669),
    statusOkTint = Color(0x1D059669),
    statusDueSoon = Color(0xFFD97706),
    statusDueSoonTint = Color(0x22D97706),
    statusOverdue = Color(0xFFDC2626),
    statusOverdueTint = Color(0x22DC2626),
    statusNeutral = Color(0xFF64748B),
    statusNeutralTint = Color(0x1E64748B),
    buttonOnAccent = Color(0xFFFFFFFF)
)

val LocalCockpitPalette = staticCompositionLocalOf { DarkCockpitPalette }

private val CockpitTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        lineHeight = 38.sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        fontFeatureSettings = "tnum"
    ),
    headlineSmall = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        fontFeatureSettings = "tnum"
    ),
    titleLarge = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        fontFeatureSettings = "tnum"
    ),
    titleMedium = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontFeatureSettings = "tnum"
    ),
    bodyLarge = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontFeatureSettings = "tnum"
    ),
    bodyMedium = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        fontFeatureSettings = "tnum"
    ),
    labelLarge = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontFeatureSettings = "tnum"
    ),
    labelMedium = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontFeatureSettings = "tnum"
    )
)

@Composable
fun HamrahKhodroTheme(
    isDayMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (isDayMode) DayCockpitPalette else DarkCockpitPalette
    val colorScheme = if (isDayMode) {
        lightColorScheme(
            primary = palette.accentCyan,
            onPrimary = Color.White,
            secondary = palette.accentBlue,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.cardBorder,
            error = palette.statusOverdue
        )
    } else {
        darkColorScheme(
            primary = palette.accentCyan,
            onPrimary = palette.buttonOnAccent,
            secondary = palette.accentBlue,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.cardBorder,
            error = palette.statusOverdue
        )
    }

    CompositionLocalProvider(LocalCockpitPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CockpitTypography,
            content = content
        )
    }
}
