package ir.hamrahkhodro.sidemediabar.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.hamrahkhodro.sidemediabar.media.DockControlState
import ir.hamrahkhodro.sidemediabar.media.SoftwareAudioBackend
import ir.hamrahkhodro.sidemediabar.model.DockPosition
import ir.hamrahkhodro.sidemediabar.model.DockPreferences
import ir.hamrahkhodro.sidemediabar.model.DockSettings
import ir.hamrahkhodro.sidemediabar.model.VolumeControlMode
import ir.hamrahkhodro.sidemediabar.service.MediaListenerService
import ir.hamrahkhodro.sidemediabar.service.SideDockService
import ir.hamrahkhodro.sidemediabar.ui.theme.DockColors
import ir.hamrahkhodro.sidemediabar.ui.theme.SideMediaBarTheme
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {

    private lateinit var preferences: DockPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        preferences = DockPreferences(this)

        if (preferences.readSettings().enabled && Settings.canDrawOverlays(this)) {
            SideDockService.start(this)
        }

        setContent {
            SideMediaBarTheme {
                SideDockSetupScreen(preferences = preferences)
            }
        }
    }
}

private data class PermissionStatus(
    val overlayGranted: Boolean,
    val notificationListenerGranted: Boolean,
    val batteryOptimizationIgnored: Boolean,
    val notificationsGranted: Boolean
)

@Composable
private fun SideDockSetupScreen(preferences: DockPreferences) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val settings by preferences.settings.collectAsStateWithLifecycle()
    val serviceRunning by SideDockService.isRunning.collectAsStateWithLifecycle()
    val liveControlState by SideDockService.liveControlState.collectAsStateWithLifecycle()
    var permissions by remember { mutableStateOf(readPermissionStatus(context)) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        permissions = readPermissionStatus(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val updated = readPermissionStatus(context)
                permissions = updated
                if (updated.overlayGranted && preferences.readSettings().enabled) {
                    SideDockService.start(context)
                    SideDockService.notifySessionPermissionUpdated(context)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DockColors.Background
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            val isWideScreen = maxWidth >= 720.dp

            if (isWideScreen) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HeaderSection()
                        StatusControlCard(
                            serviceRunning = serviceRunning,
                            overlayGranted = permissions.overlayGranted,
                            position = settings.position,
                            onToggle = {
                                handleMasterToggle(
                                    context = context,
                                    preferences = preferences,
                                    serviceRunning = serviceRunning,
                                    overlayGranted = permissions.overlayGranted
                                )
                            }
                        )
                        DockPreviewCard(settings = settings)
                        PermissionsCard(
                            permissions = permissions,
                            onRequestOverlay = { openOverlaySettings(context) },
                            onRequestNotificationListener = { openNotificationListenerSettings(context) },
                            onRequestBattery = { openBatteryOptimizationSettings(context) },
                            onRequestPostNotifications = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SettingsCard(
                            settings = settings,
                            liveControlState = liveControlState,
                            preferences = preferences
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HeaderSection()
                    StatusControlCard(
                        serviceRunning = serviceRunning,
                        overlayGranted = permissions.overlayGranted,
                        position = settings.position,
                        onToggle = {
                            handleMasterToggle(
                                context = context,
                                preferences = preferences,
                                serviceRunning = serviceRunning,
                                overlayGranted = permissions.overlayGranted
                            )
                        }
                    )
                    DockPreviewCard(settings = settings)
                    SettingsCard(
                        settings = settings,
                        liveControlState = liveControlState,
                        preferences = preferences
                    )
                    PermissionsCard(
                        permissions = permissions,
                        onRequestOverlay = { openOverlaySettings(context) },
                        onRequestNotificationListener = { openNotificationListenerSettings(context) },
                        onRequestBattery = { openBatteryOptimizationSettings(context) },
                        onRequestPostNotifications = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderSection() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "نوار کنترل کناری",
            style = MaterialTheme.typography.headlineSmall,
            color = DockColors.TextPrimary
        )
        Text(
            text = "نوار مینیمال و همیشه-آماده روی لبه نمایشگر برای کنترل سریع صدا و موسیقی در تمام برنامه‌ها",
            style = MaterialTheme.typography.bodyMedium,
            color = DockColors.TextSecondary
        )
    }
}

@Composable
private fun StatusControlCard(
    serviceRunning: Boolean,
    overlayGranted: Boolean,
    position: DockPosition,
    onToggle: () -> Unit
) {
    val activeColor = if (serviceRunning) DockColors.Emerald else DockColors.Amber
    val edgeLabel = when (position) {
        DockPosition.LEFT -> "چپ"
        DockPosition.RIGHT -> "راست"
        DockPosition.TOP -> "بالا"
        DockPosition.BOTTOM -> "پایین"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = DockColors.Surface),
        border = BorderStroke(
            1.dp,
            if (serviceRunning) DockColors.Emerald.copy(alpha = 0.45f) else DockColors.Border
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(activeColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = null,
                        tint = activeColor
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = when {
                            serviceRunning -> "نوار کنترل فعال است"
                            !overlayGranted -> "نیازمند مجوز نمایش روی برنامه‌ها"
                            else -> "نوار کنترل متوقف است"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = DockColors.TextPrimary
                    )
                    Text(
                        text = if (serviceRunning) {
                            "هم‌اکنون در لبه $edgeLabel نمایشگر قرار دارد"
                        } else {
                            "برای نمایش همیشگی کنار سایر اپ‌ها فعال کنید"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = DockColors.TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = onToggle,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (serviceRunning) DockColors.SurfaceElevated else DockColors.Primary,
                    contentColor = if (serviceRunning) DockColors.TextPrimary else Color(0xFF04131E)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = when {
                        !overlayGranted -> "اعطای مجوز"
                        serviceRunning -> "توقف"
                        else -> "فعال‌سازی"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun DockPreviewCard(settings: DockSettings) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DockColors.Surface),
        border = BorderStroke(1.dp, DockColors.Border),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "پیش‌نمایش جایگاه روی صفحه",
                    style = MaterialTheme.typography.titleMedium,
                    color = DockColors.TextPrimary
                )
                if (settings.autoHideEnabled) {
                    Text(
                        text = "مخفی‌شونده (${settings.autoHideDelaySeconds} ثانیه)",
                        style = MaterialTheme.typography.bodySmall,
                        color = DockColors.Primary
                    )
                }
            }

            // Force LTR inside preview so Left/Right match the physical screen sides
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF141C2B))
                        .border(1.dp, DockColors.Border, RoundedCornerShape(12.dp))
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "سایر برنامه‌ها (مسیریاب، موزیک، لانچر)",
                            style = MaterialTheme.typography.bodySmall,
                            color = DockColors.TextSecondary
                        )
                    }

                    val dockAlpha = (settings.backgroundAlphaPercent / 100f).coerceIn(0.55f, 1f)
                    val thickness = when {
                        settings.barWidthDp <= 50 -> 30.dp
                        settings.barWidthDp >= 64 -> 40.dp
                        else -> 34.dp
                    }
                    val shape = previewShape(settings.position, settings.fullHeight)
                    val dockBg = Color(0xFF0C1018).copy(alpha = dockAlpha)
                    val borderStroke = Color.White.copy(alpha = 0.16f)

                    if (settings.position.isHorizontal) {
                        val align = if (settings.position == DockPosition.TOP) {
                            Alignment.TopCenter
                        } else {
                            Alignment.BottomCenter
                        }
                        Row(
                            modifier = Modifier
                                .align(align)
                                .then(
                                    if (settings.fullHeight) Modifier.fillMaxWidth()
                                    else Modifier.padding(horizontal = 24.dp)
                                )
                                .height(thickness)
                                .clip(shape)
                                .background(dockBg)
                                .border(1.dp, borderStroke, shape)
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            PreviewIconsContent(isHorizontal = true)
                        }
                    } else {
                        val align = if (settings.position == DockPosition.LEFT) {
                            Alignment.CenterStart
                        } else {
                            Alignment.CenterEnd
                        }
                        Column(
                            modifier = Modifier
                                .align(align)
                                .then(
                                    if (settings.fullHeight) Modifier.fillMaxHeight()
                                    else Modifier.padding(vertical = 12.dp)
                                )
                                .width(thickness)
                                .clip(shape)
                                .background(dockBg)
                                .border(1.dp, borderStroke, shape)
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceEvenly
                        ) {
                            PreviewIconsContent(isHorizontal = false)
                        }
                    }
                }
            }
        }
    }
}

private fun previewShape(position: DockPosition, fullEdge: Boolean): Shape {
    if (fullEdge) return RoundedCornerShape(0.dp)
    return when (position) {
        DockPosition.LEFT -> RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp)
        DockPosition.RIGHT -> RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)
        DockPosition.TOP -> RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)
        DockPosition.BOTTOM -> RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
    }
}

@Composable
private fun PreviewIconsContent(isHorizontal: Boolean) {
    PreviewIcon(Icons.Rounded.Add)
    PreviewIcon(Icons.AutoMirrored.Rounded.VolumeOff, tint = DockColors.Red.copy(alpha = 0.85f))
    PreviewIcon(Icons.Rounded.Remove)
    Box(
        modifier = Modifier
            .then(
                if (isHorizontal) Modifier.width(1.dp).height(14.dp)
                else Modifier.width(14.dp).height(1.dp)
            )
            .background(Color.White.copy(alpha = 0.18f))
    )
    PreviewIcon(Icons.Rounded.SkipPrevious)
    PreviewIcon(Icons.Rounded.Pause)
    PreviewIcon(Icons.Rounded.SkipNext)
}

@Composable
private fun PreviewIcon(icon: ImageVector, tint: Color = Color(0xFFE2E8F0)) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(14.dp)
    )
}

@Composable
private fun PermissionsCard(
    permissions: PermissionStatus,
    onRequestOverlay: () -> Unit,
    onRequestNotificationListener: () -> Unit,
    onRequestBattery: () -> Unit,
    onRequestPostNotifications: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DockColors.Surface),
        border = BorderStroke(1.dp, DockColors.Border),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "مجوزهای لازم",
                style = MaterialTheme.typography.titleMedium,
                color = DockColors.TextPrimary
            )

            PermissionRow(
                icon = Icons.Rounded.Layers,
                title = "نمایش روی برنامه‌های دیگر (الزامی)",
                subtitle = "برای ثابت ماندن نوار در کنار تمام اپلیکیشن‌ها",
                granted = permissions.overlayGranted,
                required = true,
                onClick = onRequestOverlay
            )

            HorizontalDivider(color = DockColors.Border)

            PermissionRow(
                icon = Icons.Rounded.MusicNote,
                title = "تشخیص خودکار پخش و توقف (اختیاری)",
                subtitle = "آیکون پخش/توقف را با اسپاتیفای و مدیاپلیرها همگام می‌کند",
                granted = permissions.notificationListenerGranted,
                required = false,
                onClick = onRequestNotificationListener
            )

            HorizontalDivider(color = DockColors.Border)

            PermissionRow(
                icon = Icons.Rounded.BatteryChargingFull,
                title = "عدم توقف در پس‌زمینه (پیشنهادی)",
                subtitle = "جلوگیری از بسته شدن خودکار نوار توسط سیستم مدیریت باتری",
                granted = permissions.batteryOptimizationIgnored,
                required = false,
                onClick = onRequestBattery
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                HorizontalDivider(color = DockColors.Border)
                PermissionRow(
                    icon = Icons.Rounded.Notifications,
                    title = "مجوز اعلان سرویس (اندروید ۱۳+)",
                    subtitle = "برای پایداری سرویس دائمی در پس‌زمینه",
                    granted = permissions.notificationsGranted,
                    required = false,
                    onClick = onRequestPostNotifications
                )
            }
        }
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    required: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (granted) DockColors.Emerald else if (required) DockColors.Amber else DockColors.TextSecondary,
                modifier = Modifier.size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = DockColors.TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = DockColors.TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        if (granted) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = DockColors.Emerald,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "فعال",
                    style = MaterialTheme.typography.bodySmall,
                    color = DockColors.Emerald
                )
            }
        } else {
            OutlinedButton(
                onClick = onClick,
                border = BorderStroke(1.dp, if (required) DockColors.Amber else DockColors.Border),
                shape = RoundedCornerShape(10.dp)
            ) {
                if (required) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = DockColors.Amber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = "تنظیم",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (required) DockColors.Amber else DockColors.TextPrimary
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsCard(
    settings: DockSettings,
    liveControlState: DockControlState,
    preferences: DockPreferences
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DockColors.Surface),
        border = BorderStroke(1.dp, DockColors.Border),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "تنظیمات و ظاهر نوار",
                style = MaterialTheme.typography.titleMedium,
                color = DockColors.TextPrimary
            )

            // 1. Edge position selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "جایگاه نوار روی صفحه",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DockColors.TextPrimary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        DockPosition.LEFT to "چپ",
                        DockPosition.RIGHT to "راست",
                        DockPosition.TOP to "بالا",
                        DockPosition.BOTTOM to "پایین"
                    ).forEach { (pos, label) ->
                        DockChoiceChip(
                            label = label,
                            selected = settings.position == pos,
                            onClick = { preferences.setPosition(pos) }
                        )
                    }
                }
            }

            HorizontalDivider(color = DockColors.Border)

            // 2. Auto-hide / collapsible mode
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingSwitchRow(
                    title = "حالت مخفی‌شونده خودکار",
                    subtitle = "پس از چند ثانیه بدون لمس، به یک زبانه باریک در لبه صفحه جمع می‌شود و با یک لمس دوباره باز می‌شود",
                    checked = settings.autoHideEnabled,
                    onCheckedChange = { preferences.setAutoHideEnabled(it) }
                )

                if (settings.autoHideEnabled) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "زمان جمع‌شدن خودکار",
                            style = MaterialTheme.typography.bodySmall,
                            color = DockColors.TextSecondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(3, 5, 8, 12).forEach { sec ->
                                DockChoiceChip(
                                    label = "$sec ثانیه",
                                    selected = settings.autoHideDelaySeconds == sec,
                                    onClick = { preferences.setAutoHideDelaySeconds(sec) }
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = DockColors.Border)

            // 3. Volume control strategy for car head units
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "روش کنترل صدا در ضبط خودرو",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DockColors.TextPrimary
                )
                Text(
                    text = "اگر با زدن دکمه‌های صدا، ضبط دوباره سطح صدا را به حالت قبل برمی‌گرداند، حالت «هوشمند» یا «کنترل نرم‌افزاری» مشکل را حل می‌کند",
                    style = MaterialTheme.typography.bodySmall,
                    color = DockColors.TextSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        VolumeControlMode.AUTO to "هوشمند (پیشنهادی)",
                        VolumeControlMode.SYSTEM_DIRECT to "تنظیم مستقیم",
                        VolumeControlMode.SYSTEM_SUGGESTED to "سیستم اندروید",
                        VolumeControlMode.SOFTWARE_GAIN to "کنترل نرم‌افزاری"
                    ).forEach { (mode, label) ->
                        DockChoiceChip(
                            label = label,
                            selected = settings.volumeControlMode == mode,
                            onClick = { preferences.setVolumeControlMode(mode) }
                        )
                    }
                }

                // Live audio diagnostic readout for car head-unit troubleshooting
                val backendLabel = when (liveControlState.softwareBackend) {
                    SoftwareAudioBackend.DYNAMICS_PROCESSING -> "نرم‌افزاری فعال (DynamicsProcessing)"
                    SoftwareAudioBackend.EQUALIZER_FALLBACK -> "نرم‌افزاری جایگزین (Equalizer)"
                    SoftwareAudioBackend.UNSUPPORTED -> "توسط رام دستگاه مسدود شده"
                    SoftwareAudioBackend.IDLE -> if (liveControlState.usingSoftwareGain) "فعال" else "غیرفعال"
                }
                val diagnosticSummary = buildString {
                    append("صدای سیستم اندروید: ${liveControlState.streamCurrentVolume} از ${liveControlState.streamMaxVolume}")
                    if (liveControlState.mcuSnapbackDetected) {
                        append("  •  قفل MCU شناسایی شد")
                    }
                    if (liveControlState.usingSoftwareGain || liveControlState.softwareBackend != SoftwareAudioBackend.IDLE) {
                        append("\nموتور نرم‌افزاری: $backendLabel")
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(DockColors.SurfaceElevated)
                        .border(1.dp, DockColors.Border, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = diagnosticSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (liveControlState.softwareBackend == SoftwareAudioBackend.UNSUPPORTED) {
                            DockColors.Amber
                        } else {
                            DockColors.TextSecondary
                        }
                    )
                }
            }

            HorizontalDivider(color = DockColors.Border)

            // 4. Full edge vs compact capsule
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "حالت نمایش",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DockColors.TextPrimary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DockChoiceChip(
                        label = "تمام‌طول لبه (شبیه سیستم)",
                        selected = settings.fullHeight,
                        onClick = { preferences.setFullHeight(true) }
                    )
                    DockChoiceChip(
                        label = "کپسولی فشرده",
                        selected = !settings.fullHeight,
                        onClick = { preferences.setFullHeight(false) }
                    )
                }
            }

            // 5. Thickness selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "ضخامت نوار",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DockColors.TextPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(48 to "باریک", 56 to "استاندارد", 68 to "بزرگ").forEach { (widthDp, label) ->
                        DockChoiceChip(
                            label = label,
                            selected = settings.barWidthDp == widthDp,
                            onClick = { preferences.setBarWidthDp(widthDp) }
                        )
                    }
                }
            }

            // 6. Opacity slider
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "میزان تیرگی پس‌زمینه",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DockColors.TextPrimary
                    )
                    Text(
                        text = "${settings.backgroundAlphaPercent}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DockColors.Primary
                    )
                }
                Slider(
                    value = settings.backgroundAlphaPercent.toFloat(),
                    onValueChange = { preferences.setBackgroundAlphaPercent(it.roundToInt()) },
                    valueRange = 55f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = DockColors.Primary,
                        activeTrackColor = DockColors.Primary,
                        inactiveTrackColor = DockColors.SurfaceElevated
                    )
                )
            }

            HorizontalDivider(color = DockColors.Border)

            SettingSwitchRow(
                title = "کلیدهای استاندارد پخش رسانه",
                subtitle = "ارسال مستقیم دستور قبلی/بعدی/توقف برای سازگاری کامل با پخش‌کننده ضبط خودرو",
                checked = settings.preferStandardMediaKeys,
                onCheckedChange = { preferences.setPreferStandardMediaKeys(it) }
            )

            SettingSwitchRow(
                title = "اجرای خودکار با روشن شدن دستگاه",
                subtitle = "مناسب مانیتور خودرو برای فعال‌شدن فوری پس از استارت",
                checked = settings.autoStartOnBoot,
                onCheckedChange = { preferences.setAutoStartOnBoot(it) }
            )

            SettingSwitchRow(
                title = "نمایش نوار صدای سیستم اندروید",
                subtitle = "در حالت خاموش، سطح صدا فقط با خط باریک روی نوار نمایش داده می‌شود",
                checked = settings.showSystemVolumeUi,
                onCheckedChange = { preferences.setShowSystemVolumeUi(it) }
            )
        }
    }
}

@Composable
private fun DockChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = DockColors.Primary.copy(alpha = 0.20f),
            selectedLabelColor = DockColors.Primary,
            containerColor = DockColors.SurfaceElevated,
            labelColor = DockColors.TextSecondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = DockColors.Border,
            selectedBorderColor = DockColors.Primary
        )
    )
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = DockColors.TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = DockColors.TextSecondary
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = DockColors.Primary
            )
        )
    }
}

private fun handleMasterToggle(
    context: Context,
    preferences: DockPreferences,
    serviceRunning: Boolean,
    overlayGranted: Boolean
) {
    if (!overlayGranted) {
        openOverlaySettings(context)
        return
    }
    if (serviceRunning) {
        preferences.setEnabled(false)
        SideDockService.stop(context)
    } else {
        preferences.setEnabled(true)
        SideDockService.start(context)
    }
}

private fun readPermissionStatus(context: Context): PermissionStatus {
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    val notificationsOk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
    return PermissionStatus(
        overlayGranted = Settings.canDrawOverlays(context),
        notificationListenerGranted = MediaListenerService.isEnabled(context),
        batteryOptimizationIgnored = powerManager.isIgnoringBatteryOptimizations(context.packageName),
        notificationsGranted = notificationsOk
    )
}

private fun openOverlaySettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
        Uri.parse("package:${context.packageName}")
    ).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }.onFailure {
        context.startActivity(
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

private fun openNotificationListenerSettings(context: Context) {
    val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}

private fun openBatteryOptimizationSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
        Uri.parse("package:${context.packageName}")
    ).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }.onFailure {
        context.startActivity(
            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
