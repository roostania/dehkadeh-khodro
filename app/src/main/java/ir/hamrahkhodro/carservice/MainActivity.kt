package ir.hamrahkhodro.carservice

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.hamrahkhodro.carservice.billing.LicenseStatus
import ir.hamrahkhodro.carservice.data.model.DocumentReminder
import ir.hamrahkhodro.carservice.data.model.ServiceItem
import ir.hamrahkhodro.carservice.data.model.Vehicle
import ir.hamrahkhodro.carservice.data.prefs.OrientationModes
import ir.hamrahkhodro.carservice.domain.NumberFormatter
import ir.hamrahkhodro.carservice.ui.MainNavTab
import ir.hamrahkhodro.carservice.ui.MainUiState
import ir.hamrahkhodro.carservice.ui.MainViewModel
import ir.hamrahkhodro.carservice.ui.components.AddCustomServiceDialog
import ir.hamrahkhodro.carservice.ui.components.AutomotiveKeypadDialog
import ir.hamrahkhodro.carservice.ui.components.DehkadehKhodroLogo
import ir.hamrahkhodro.carservice.ui.components.DocumentReminderDialog
import ir.hamrahkhodro.carservice.ui.components.IntervalSettingsDialog
import ir.hamrahkhodro.carservice.ui.components.RecordServiceDialog
import ir.hamrahkhodro.carservice.ui.components.VehicleSetupDialog
import ir.hamrahkhodro.carservice.ui.screens.DashboardScreen
import ir.hamrahkhodro.carservice.ui.screens.PurchasePaywallScreen
import ir.hamrahkhodro.carservice.ui.screens.QuickBatchServiceScreen
import ir.hamrahkhodro.carservice.ui.screens.StandardsScreen
import ir.hamrahkhodro.carservice.ui.screens.ToolsAndHistoryScreen
import ir.hamrahkhodro.carservice.ui.sound.LocalBeep
import ir.hamrahkhodro.carservice.ui.sound.SoundFeedbackManager
import ir.hamrahkhodro.carservice.ui.theme.HamrahKhodroTheme
import ir.hamrahkhodro.carservice.ui.theme.LocalCockpitPalette
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current
            val soundManager = remember { SoundFeedbackManager(applicationContext) }

            DisposableEffect(soundManager) {
                onDispose { soundManager.release() }
            }

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.onAppResumed()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            DisposableEffect(uiState.settings.orientationMode) {
                requestedOrientation = when (uiState.settings.orientationMode) {
                    OrientationModes.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    OrientationModes.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                    else -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
                onDispose {}
            }

            DisposableEffect(uiState.settings.keepScreenOn) {
                if (uiState.settings.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
                onDispose {}
            }

            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalBeep provides {
                    if (uiState.settings.beepOnTouch) {
                        soundManager.playBeep()
                    }
                }
            ) {
                HamrahKhodroTheme(isDayMode = uiState.settings.isDayMode) {
                    DehkadehKhodroCockpitApp(
                        activity = this,
                        uiState = uiState,
                        snackbarMessage = snackbarMessage,
                        onClearMessage = viewModel::clearMessage,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
private fun DehkadehKhodroCockpitApp(
    activity: ComponentActivity,
    uiState: MainUiState,
    snackbarMessage: String?,
    onClearMessage: () -> Unit,
    viewModel: MainViewModel
) {
    val palette = LocalCockpitPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by remember { mutableStateOf(MainNavTab.DASHBOARD) }
    var showUpgradePaywall by remember { mutableStateOf(false) }
    var showOdometerKeypad by remember { mutableStateOf(false) }
    var serviceToRecord by remember { mutableStateOf<ServiceItem?>(null) }
    var serviceToEditInterval by remember { mutableStateOf<ServiceItem?>(null) }
    var showAddCustomService by remember { mutableStateOf(false) }
    var showAddVehicle by remember { mutableStateOf(false) }
    var vehicleToEdit by remember { mutableStateOf<Vehicle?>(null) }
    var reminderToEdit by remember { mutableStateOf<DocumentReminder?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = viewModel.exportBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                    Toast.makeText(context, "فایل پشتیبان با موفقیت ذخیره شد.", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "خطا در ذخیره فایل پشتیبان.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    if (!json.isNullOrBlank()) {
                        viewModel.importBackupJson(json)
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "خطا در خواندن فایل پشتیبان.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            snackbarHostState.showSnackbar(snackbarMessage)
            onClearMessage()
        }
    }

    // Dialogs
    if (showOdometerKeypad && uiState.activeVehicle != null) {
        AutomotiveKeypadDialog(
            title = "ثبت کیلومتر فعلی خودرو",
            subtitle = uiState.activeVehicle.name,
            initialValue = uiState.activeVehicle.currentOdometerKm,
            usePersianDigits = uiState.settings.usePersianDigits,
            onDismiss = { showOdometerKeypad = false },
            onConfirm = { newKm ->
                viewModel.updateOdometer(newKm)
                showOdometerKeypad = false
            }
        )
    }

    serviceToRecord?.let { service ->
        RecordServiceDialog(
            service = service,
            currentVehicleOdometer = uiState.activeVehicle?.currentOdometerKm ?: 0,
            usePersianDigits = uiState.settings.usePersianDigits,
            onDismiss = { serviceToRecord = null },
            onConfirm = { km, cost, note, updateOdo ->
                viewModel.recordSingleService(service.id, km, cost, note, updateOdo)
                serviceToRecord = null
            }
        )
    }

    serviceToEditInterval?.let { service ->
        IntervalSettingsDialog(
            service = service,
            usePersianDigits = uiState.settings.usePersianDigits,
            onDismiss = { serviceToEditInterval = null },
            onSaveInterval = { newInterval ->
                viewModel.updateServiceInterval(service.id, newInterval)
                serviceToEditInterval = null
            },
            onResetToStandard = {
                viewModel.resetSingleServiceToStandard(service.id)
                serviceToEditInterval = null
            },
            onDeleteCustom = if (service.isCustom) {
                {
                    viewModel.deleteCustomService(service)
                    serviceToEditInterval = null
                }
            } else null
        )
    }

    if (showAddCustomService) {
        AddCustomServiceDialog(
            usePersianDigits = uiState.settings.usePersianDigits,
            onDismiss = { showAddCustomService = false },
            onConfirm = { title, cat, interval, icon, desc, critical ->
                viewModel.addCustomService(title, cat, interval, icon, desc, critical)
                showAddCustomService = false
            }
        )
    }

    if (showAddVehicle) {
        VehicleSetupDialog(
            existingVehicle = null,
            usePersianDigits = uiState.settings.usePersianDigits,
            onDismiss = { showAddVehicle = false },
            onSave = { name, presetId, plate, year, odo ->
                viewModel.addVehicle(name, presetId, plate, year, odo)
                showAddVehicle = false
            }
        )
    }

    vehicleToEdit?.let { veh ->
        VehicleSetupDialog(
            existingVehicle = veh,
            usePersianDigits = uiState.settings.usePersianDigits,
            onDismiss = { vehicleToEdit = null },
            onSave = { name, _, plate, year, odo ->
                viewModel.updateVehicle(
                    veh.copy(
                        name = name,
                        plateNumber = plate,
                        modelYear = year,
                        currentOdometerKm = odo
                    )
                )
                vehicleToEdit = null
            }
        )
    }

    reminderToEdit?.let { rem ->
        DocumentReminderDialog(
            reminder = rem,
            usePersianDigits = uiState.settings.usePersianDigits,
            onDismiss = { reminderToEdit = null },
            onSave = { updated ->
                viewModel.updateDocumentReminder(updated)
                reminderToEdit = null
            }
        )
    }

    Scaffold(
        containerColor = palette.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = palette.accentCyan)
            }
        } else if (!uiState.license.isUnlocked || showUpgradePaywall) {
            PurchasePaywallScreen(
                license = uiState.license,
                billingState = uiState.billingState,
                usePersianDigits = uiState.settings.usePersianDigits,
                isDismissible = uiState.license.isUnlocked,
                onDismiss = { showUpgradePaywall = false },
                onPurchasePro = { viewModel.startBazaarPurchase(activity) },
                onStartBazaarTrial = { viewModel.startBazaarSubscriptionTrial(activity) },
                onRestorePurchases = { viewModel.refreshBazaarPurchases() },
                onInstallBazaar = { viewModel.openInstallBazaar() },
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val isWideHeadUnit = maxWidth >= 660.dp
                val isShortScreen = maxHeight < 430.dp

                if (isWideHeadUnit) {
                    // Landscape / Car Head-Unit Layout: Side Navigation Rail + Top Odometer Bar + Content
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (isShortScreen) 8.dp else 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(if (isShortScreen) 8.dp else 12.dp)
                    ) {
                        CockpitNavigationRail(
                            currentTab = currentTab,
                            isDayMode = uiState.settings.isDayMode,
                            isCompactHeight = isShortScreen,
                            onSelectTab = { currentTab = it },
                            onToggleDayMode = { viewModel.setDayMode(!uiState.settings.isDayMode) }
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(if (isShortScreen) 8.dp else 12.dp)
                        ) {
                            CockpitTopHeader(
                                uiState = uiState,
                                showBrandInHeader = false,
                                isCompactHeight = isShortScreen,
                                onSelectVehicle = viewModel::selectVehicle,
                                onAddVehicle = { showAddVehicle = true },
                                onOpenOdometerKeypad = { showOdometerKeypad = true },
                                onToggleDayMode = { viewModel.setDayMode(!uiState.settings.isDayMode) },
                                onOpenPurchaseGate = { showUpgradePaywall = true }
                            )

                            Box(modifier = Modifier.weight(1f)) {
                                MainTabContent(
                                    currentTab = currentTab,
                                    uiState = uiState,
                                    onNavigateTab = { currentTab = it },
                                    onRecordService = { serviceToRecord = it },
                                    onEditInterval = { serviceToEditInterval = it },
                                    onOpenAddCustomService = { showAddCustomService = true },
                                    onOpenAddVehicle = { showAddVehicle = true },
                                    onEditVehicle = { vehicleToEdit = it },
                                    onEditReminder = { reminderToEdit = it },
                                    onExportBackup = { exportLauncher.launch("dehkadeh_khodro_backup.json") },
                                    onImportBackup = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                                    onOpenPurchaseGate = { showUpgradePaywall = true },
                                    viewModel = viewModel
                                )
                            }
                        }
                    }
                } else {
                    // Portrait / Phone Layout: Adaptive Top Header + Content + Bottom Navigation Bar
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CockpitTopHeader(
                            uiState = uiState,
                            showBrandInHeader = true,
                            isCompactHeight = isShortScreen,
                            onSelectVehicle = viewModel::selectVehicle,
                            onAddVehicle = { showAddVehicle = true },
                            onOpenOdometerKeypad = { showOdometerKeypad = true },
                            onToggleDayMode = { viewModel.setDayMode(!uiState.settings.isDayMode) },
                            onOpenPurchaseGate = { showUpgradePaywall = true }
                        )

                        Box(modifier = Modifier.weight(1f)) {
                            MainTabContent(
                                currentTab = currentTab,
                                uiState = uiState,
                                onNavigateTab = { currentTab = it },
                                onRecordService = { serviceToRecord = it },
                                onEditInterval = { serviceToEditInterval = it },
                                onOpenAddCustomService = { showAddCustomService = true },
                                onOpenAddVehicle = { showAddVehicle = true },
                                onEditVehicle = { vehicleToEdit = it },
                                onEditReminder = { reminderToEdit = it },
                                onExportBackup = { exportLauncher.launch("dehkadeh_khodro_backup.json") },
                                onImportBackup = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                                onOpenPurchaseGate = { showUpgradePaywall = true },
                                viewModel = viewModel
                            )
                        }

                        CockpitBottomNavBar(
                            currentTab = currentTab,
                            onSelectTab = { currentTab = it }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MainTabContent(
    currentTab: MainNavTab,
    uiState: MainUiState,
    onNavigateTab: (MainNavTab) -> Unit,
    onRecordService: (ServiceItem) -> Unit,
    onEditInterval: (ServiceItem) -> Unit,
    onOpenAddCustomService: () -> Unit,
    onOpenAddVehicle: () -> Unit,
    onEditVehicle: (Vehicle) -> Unit,
    onEditReminder: (DocumentReminder) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onOpenPurchaseGate: () -> Unit,
    viewModel: MainViewModel
) {
    when (currentTab) {
        MainNavTab.DASHBOARD -> DashboardScreen(
            uiState = uiState,
            onRecordService = onRecordService,
            onEditInterval = onEditInterval,
            onOpenQuickBatch = { onNavigateTab(MainNavTab.QUICK_SERVICE) }
        )
        MainNavTab.QUICK_SERVICE -> QuickBatchServiceScreen(
            uiState = uiState,
            onSubmitBatch = { ids, km, cost, note ->
                viewModel.recordBatchServices(ids, km, cost, note)
                onNavigateTab(MainNavTab.DASHBOARD)
            }
        )
        MainNavTab.STANDARDS -> StandardsScreen(
            uiState = uiState,
            onUpdateInterval = viewModel::updateServiceInterval,
            onResetSingleToStandard = viewModel::resetSingleServiceToStandard,
            onResetAllToStandard = viewModel::resetAllServicesToStandard,
            onOpenIntervalDialog = onEditInterval,
            onOpenAddCustomService = onOpenAddCustomService,
            onDeleteCustomService = viewModel::deleteCustomService
        )
        MainNavTab.TOOLS -> ToolsAndHistoryScreen(
            uiState = uiState,
            onEditReminder = onEditReminder,
            onDeleteRecord = viewModel::deleteServiceRecord,
            onToggleChecklist = viewModel::toggleChecklistItem,
            onResetChecklist = viewModel::resetChecklist,
            onSelectVehicle = viewModel::selectVehicle,
            onAddVehicle = onOpenAddVehicle,
            onEditVehicle = onEditVehicle,
            onDeleteVehicle = viewModel::deleteVehicle,
            onSetUsePersianDigits = viewModel::setUsePersianDigits,
            onSetDayMode = viewModel::setDayMode,
            onSetKeepScreenOn = viewModel::setKeepScreenOn,
            onSetBeepOnTouch = viewModel::setBeepOnTouch,
            onSetAutoSort = viewModel::setAutoSortByUrgency,
            onSetOrientationMode = viewModel::setOrientationMode,
            onOpenPurchaseGate = onOpenPurchaseGate,
            onRestoreBazaar = viewModel::refreshBazaarPurchases,
            onDebugExpireTrial = viewModel::debugExpireTrialNow,
            onDebugResetTrial = viewModel::debugResetTrial,
            onExportBackup = onExportBackup,
            onImportBackup = onImportBackup
        )
    }
}

@Composable
private fun CockpitTopHeader(
    uiState: MainUiState,
    showBrandInHeader: Boolean,
    isCompactHeight: Boolean,
    onSelectVehicle: (Long) -> Unit,
    onAddVehicle: () -> Unit,
    onOpenOdometerKeypad: () -> Unit,
    onToggleDayMode: () -> Unit,
    onOpenPurchaseGate: () -> Unit
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    val usePersianDigits = uiState.settings.usePersianDigits
    val vehicle = uiState.activeVehicle
    var showVehicleMenu by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, palette.cardBorder, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = palette.surface
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = if (isCompactHeight) 6.dp else 10.dp)
        ) {
            val isNarrowHeader = maxWidth < 540.dp

            if (isNarrowHeader) {
                // Stacked 2-row header for phones / narrow displays so nothing clips or overflows!
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showBrandInHeader) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DehkadehKhodroLogo(size = 30.dp)
                                Text(
                                    text = "دهکده خودرو",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.accentCyan,
                                    maxLines = 1
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            VehicleSelectorButton(
                                vehicleName = vehicle?.name ?: "خودروی من",
                                showMenu = showVehicleMenu,
                                vehicles = uiState.vehicles,
                                activeVehicleId = vehicle?.id,
                                usePersianDigits = usePersianDigits,
                                onOpenMenu = { showVehicleMenu = true },
                                onDismissMenu = { showVehicleMenu = false },
                                onSelectVehicle = onSelectVehicle,
                                onAddVehicle = onAddVehicle
                            )

                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.surfaceElevated)
                                    .border(1.dp, palette.cardBorder, RoundedCornerShape(10.dp))
                                    .clickable {
                                        beep()
                                        onToggleDayMode()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (uiState.settings.isDayMode) Icons.Rounded.NightlightRound else Icons.Rounded.WbSunny,
                                    contentDescription = "تغییر حالت شب/روز",
                                    tint = palette.statusDueSoon,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OdometerReadoutPill(
                            odometerKm = vehicle?.currentOdometerKm ?: 0,
                            usePersianDigits = usePersianDigits,
                            isCompact = true,
                            onClick = onOpenOdometerKeypad,
                            modifier = Modifier.weight(1f)
                        )

                        Button(
                            onClick = {
                                beep()
                                onOpenOdometerKeypad()
                            },
                            modifier = Modifier.height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accentCyan,
                                contentColor = palette.buttonOnAccent
                            )
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("ثبت کیلومتر", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            } else {
                // Single-row wide automotive cockpit header
                val showTrialBadgeInHeader = maxWidth >= 560.dp
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VehicleSelectorButton(
                        vehicleName = vehicle?.name ?: "خودروی من",
                        showMenu = showVehicleMenu,
                        vehicles = uiState.vehicles,
                        activeVehicleId = vehicle?.id,
                        usePersianDigits = usePersianDigits,
                        onOpenMenu = { showVehicleMenu = true },
                        onDismissMenu = { showVehicleMenu = false },
                        onSelectVehicle = onSelectVehicle,
                        onAddVehicle = onAddVehicle,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (uiState.license.status == LicenseStatus.LOCAL_TRIAL_ACTIVE && showTrialBadgeInHeader) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.statusDueSoonTint)
                                    .border(1.dp, palette.statusDueSoon.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                    .clickable {
                                        beep()
                                        onOpenPurchaseGate()
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "تست ${NumberFormatter.formatNumber(uiState.license.trialDaysRemaining, usePersianDigits)} روز",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.statusDueSoon,
                                    maxLines = 1
                                )
                            }
                        }

                        OdometerReadoutPill(
                            odometerKm = vehicle?.currentOdometerKm ?: 0,
                            usePersianDigits = usePersianDigits,
                            isCompact = isCompactHeight,
                            onClick = onOpenOdometerKeypad
                        )

                        Button(
                            onClick = {
                                beep()
                                onOpenOdometerKeypad()
                            },
                            modifier = Modifier.height(if (isCompactHeight) 44.dp else 50.dp),
                            shape = RoundedCornerShape(13.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accentCyan,
                                contentColor = palette.buttonOnAccent
                            )
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ثبت کیلومتر", fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VehicleSelectorButton(
    vehicleName: String,
    showMenu: Boolean,
    vehicles: List<Vehicle>,
    activeVehicleId: Long?,
    usePersianDigits: Boolean,
    onOpenMenu: () -> Unit,
    onDismissMenu: () -> Unit,
    onSelectVehicle: (Long) -> Unit,
    onAddVehicle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(palette.surfaceElevated)
                .border(1.dp, palette.cardBorder, RoundedCornerShape(12.dp))
                .clickable {
                    beep()
                    onOpenMenu()
                }
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(palette.accentCyan.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.DirectionsCar,
                    contentDescription = null,
                    tint = palette.accentCyan,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column {
                Text(
                    text = vehicleName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "تغییر خودرو ▾",
                    fontSize = 11.sp,
                    color = palette.accentCyan,
                    maxLines = 1
                )
            }
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = onDismissMenu
        ) {
            vehicles.forEach { v ->
                DropdownMenuItem(
                    text = {
                        Text(
                            "${v.name} (${NumberFormatter.formatKm(v.currentOdometerKm, usePersianDigits)})",
                            fontWeight = if (v.id == activeVehicleId) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        beep()
                        onSelectVehicle(v.id)
                        onDismissMenu()
                    }
                )
            }
            DropdownMenuItem(
                text = { Text("+ افزودن خودروی جدید", color = palette.accentCyan, fontWeight = FontWeight.Bold) },
                onClick = {
                    beep()
                    onDismissMenu()
                    onAddVehicle()
                }
            )
        }
    }
}

@Composable
private fun OdometerReadoutPill(
    odometerKm: Int,
    usePersianDigits: Boolean,
    isCompact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .background(palette.background)
            .border(1.5.dp, palette.accentCyan.copy(alpha = 0.55f), RoundedCornerShape(13.dp))
            .clickable {
                beep()
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = if (isCompact) 5.dp else 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Speed,
            contentDescription = null,
            tint = palette.accentCyan,
            modifier = Modifier.size(if (isCompact) 22.dp else 26.dp)
        )
        Column {
            Text(
                text = "کیلومتر فعلی",
                fontSize = 11.sp,
                color = palette.textSecondary,
                maxLines = 1
            )
            Text(
                text = NumberFormatter.formatKm(odometerKm, usePersianDigits),
                fontSize = if (isCompact) 16.sp else 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.accentCyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CockpitNavigationRail(
    currentTab: MainNavTab,
    isDayMode: Boolean,
    isCompactHeight: Boolean,
    onSelectTab: (MainNavTab) -> Unit,
    onToggleDayMode: () -> Unit
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    val railWidth = if (isCompactHeight) 118.dp else 124.dp

    Surface(
        modifier = Modifier
            .width(railWidth)
            .fillMaxHeight()
            .border(1.dp, palette.cardBorder, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = palette.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 7.dp, vertical = if (isCompactHeight) 6.dp else 10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 5.dp else 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(vertical = if (isCompactHeight) 2.dp else 4.dp)
                ) {
                    DehkadehKhodroLogo(size = if (isCompactHeight) 22.dp else 30.dp)
                    Text(
                        text = "دهکده خودرو",
                        fontSize = if (isCompactHeight) 11.sp else 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.accentCyan,
                        maxLines = 1
                    )
                }

                MainNavTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    if (isCompactHeight) {
                        // Compact horizontal row per rail item so all 4 tabs + day/night fit cleanly inside 360dp height!
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(if (selected) palette.accentCyan.copy(alpha = 0.2f) else palette.surfaceElevated)
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) palette.accentCyan else palette.cardBorder,
                                    shape = RoundedCornerShape(11.dp)
                                )
                                .clickable {
                                    beep()
                                    onSelectTab(tab)
                                }
                                .padding(horizontal = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = tabIcon(tab),
                                contentDescription = tab.titleFa,
                                tint = if (selected) palette.accentCyan else palette.textSecondary,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = tab.titleFa,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) palette.accentCyan else palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) palette.accentCyan.copy(alpha = 0.2f) else palette.surfaceElevated)
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) palette.accentCyan else palette.cardBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    beep()
                                    onSelectTab(tab)
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = tabIcon(tab),
                                contentDescription = tab.titleFa,
                                tint = if (selected) palette.accentCyan else palette.textSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = tab.titleFa,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) palette.accentCyan else palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isCompactHeight) 32.dp else 38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.surfaceElevated)
                    .border(1.dp, palette.cardBorder, RoundedCornerShape(10.dp))
                    .clickable {
                        beep()
                        onToggleDayMode()
                    }
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isDayMode) Icons.Rounded.NightlightRound else Icons.Rounded.WbSunny,
                    contentDescription = null,
                    tint = palette.statusDueSoon,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isDayMode) "حالت شب" else "حالت روز",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun CockpitBottomNavBar(
    currentTab: MainNavTab,
    onSelectTab: (MainNavTab) -> Unit
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, palette.cardBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = palette.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            MainNavTab.entries.forEach { tab ->
                val selected = currentTab == tab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) palette.accentCyan.copy(alpha = 0.2f) else palette.surface)
                        .clickable {
                            beep()
                            onSelectTab(tab)
                        }
                        .padding(vertical = 7.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = tabIcon(tab),
                        contentDescription = tab.titleFa,
                        tint = if (selected) palette.accentCyan else palette.textSecondary,
                        modifier = Modifier.size(21.dp)
                    )
                    Text(
                        text = tab.titleFa,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) palette.accentCyan else palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun tabIcon(tab: MainNavTab): ImageVector = when (tab) {
    MainNavTab.DASHBOARD -> Icons.Rounded.Dashboard
    MainNavTab.QUICK_SERVICE -> Icons.Rounded.AddCircle
    MainNavTab.STANDARDS -> Icons.Rounded.Tune
    MainNavTab.TOOLS -> Icons.Rounded.Build
}
