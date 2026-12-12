package ir.hamrahkhodro.carservice.ui

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ir.hamrahkhodro.carservice.HamrahKhodroApp
import ir.hamrahkhodro.carservice.billing.BazaarBillingState
import ir.hamrahkhodro.carservice.billing.BazaarConfig
import ir.hamrahkhodro.carservice.billing.LicenseEvaluation
import ir.hamrahkhodro.carservice.billing.LicenseEvaluator
import ir.hamrahkhodro.carservice.billing.LicenseStatus
import ir.hamrahkhodro.carservice.data.backup.BackupManager
import ir.hamrahkhodro.carservice.data.db.AppDatabase
import ir.hamrahkhodro.carservice.data.model.ChecklistItem
import ir.hamrahkhodro.carservice.data.model.DocumentReminder
import ir.hamrahkhodro.carservice.data.model.ServiceItem
import ir.hamrahkhodro.carservice.data.model.ServiceRecord
import ir.hamrahkhodro.carservice.data.model.Vehicle
import ir.hamrahkhodro.carservice.data.prefs.UserSettings
import ir.hamrahkhodro.carservice.domain.ServiceCalculator
import ir.hamrahkhodro.carservice.domain.ServiceEvaluation
import ir.hamrahkhodro.carservice.domain.ServiceHealthStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import java.util.concurrent.TimeUnit

enum class MainNavTab(val titleFa: String) {
    DASHBOARD("پنل وضعیت"),
    QUICK_SERVICE("ثبت سریع"),
    STANDARDS("پیش فرض ها"),
    TOOLS("مدارک و ابزار")
}

enum class DashboardFilter(val titleFa: String) {
    ALL("همه"),
    ATTENTION("نیازمند توجه"),
    OVERDUE("سررسید گذشته"),
    OK("سالم"),
    NOT_RECORDED("ثبت نشده")
}

data class MainUiState(
    val isLoading: Boolean = true,
    val vehicles: List<Vehicle> = emptyList(),
    val activeVehicle: Vehicle? = null,
    val services: List<ServiceItem> = emptyList(),
    val evaluations: List<ServiceEvaluation> = emptyList(),
    val records: List<ServiceRecord> = emptyList(),
    val reminders: List<DocumentReminder> = emptyList(),
    val checklist: List<ChecklistItem> = emptyList(),
    val settings: UserSettings = UserSettings(),
    val billingState: BazaarBillingState = BazaarBillingState(),
    val license: LicenseEvaluation = LicenseEvaluation(
        status = LicenseStatus.LOCAL_TRIAL_ACTIVE,
        isUnlocked = true,
        trialDaysRemaining = BazaarConfig.FREE_TRIAL_DAYS,
        trialTotalDays = BazaarConfig.FREE_TRIAL_DAYS
    ),
    val overdueCount: Int = 0,
    val dueSoonCount: Int = 0,
    val okCount: Int = 0,
    val notRecordedCount: Int = 0,
    val totalSpentToman: Long = 0L
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as HamrahKhodroApp
    private val db = app.database
    private val dao = db.carDao()
    private val prefs = app.preferences
    private val billing = app.billingManager

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage

    init {
        viewModelScope.launch {
            val defaultId = AppDatabase.ensureInitialized(db)
            val currentId = prefs.settings.value.activeVehicleId
            if (dao.getVehicleById(currentId) == null) {
                prefs.setActiveVehicleId(defaultId)
            }
        }
        viewModelScope.launch {
            billing.billingState.collect { bState ->
                if (!bState.statusMessage.isNullOrBlank()) {
                    _snackbarMessage.value = bState.statusMessage
                    billing.clearStatusMessage()
                }
            }
        }
    }

    private val activeVehicleFlow = combine(
        dao.observeVehicles(),
        prefs.settings
    ) { vehicles, settings ->
        vehicles.find { it.id == settings.activeVehicleId } ?: vehicles.firstOrNull()
    }

    private val servicesFlow = activeVehicleFlow.flatMapLatest { vehicle ->
        if (vehicle == null) flowOf(emptyList()) else dao.observeServicesForVehicle(vehicle.id)
    }

    private val recordsFlow = activeVehicleFlow.flatMapLatest { vehicle ->
        if (vehicle == null) flowOf(emptyList()) else dao.observeRecordsForVehicle(vehicle.id)
    }

    private val remindersFlow = activeVehicleFlow.flatMapLatest { vehicle ->
        if (vehicle == null) flowOf(emptyList()) else dao.observeRemindersForVehicle(vehicle.id)
    }

    val uiState: StateFlow<MainUiState> = combine(
        dao.observeVehicles(),
        activeVehicleFlow,
        servicesFlow,
        recordsFlow,
        remindersFlow,
        dao.observeChecklist(),
        prefs.settings,
        billing.billingState
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val vehicles = values[0] as List<Vehicle>
        val activeVehicle = values[1] as Vehicle?
        @Suppress("UNCHECKED_CAST")
        val services = values[2] as List<ServiceItem>
        @Suppress("UNCHECKED_CAST")
        val records = values[3] as List<ServiceRecord>
        @Suppress("UNCHECKED_CAST")
        val reminders = values[4] as List<DocumentReminder>
        @Suppress("UNCHECKED_CAST")
        val checklist = values[5] as List<ChecklistItem>
        val settings = values[6] as UserSettings
        val billingState = values[7] as BazaarBillingState

        val odometer = activeVehicle?.currentOdometerKm ?: 0
        val rawEvaluations = services.map { ServiceCalculator.evaluate(it, odometer) }
        val sortedEvaluations = if (settings.autoSortByUrgency) {
            ServiceCalculator.sortByUrgency(rawEvaluations)
        } else {
            rawEvaluations
        }

        val overdue = sortedEvaluations.count { it.status == ServiceHealthStatus.OVERDUE }
        val dueSoon = sortedEvaluations.count { it.status == ServiceHealthStatus.DUE_SOON }
        val ok = sortedEvaluations.count { it.status == ServiceHealthStatus.OK }
        val notRecorded = sortedEvaluations.count { it.status == ServiceHealthStatus.NOT_RECORDED }
        val totalCost = records.sumOf { it.costToman }

        val license = LicenseEvaluator.evaluate(
            isProPurchased = settings.isProPurchased,
            hasActiveSubscription = settings.hasActiveSubscription,
            trialStartMillis = settings.trialStartMillis,
            lastSeenMillis = settings.lastSeenMillis,
            nowMillis = System.currentTimeMillis()
        )

        MainUiState(
            isLoading = false,
            vehicles = vehicles,
            activeVehicle = activeVehicle,
            services = services,
            evaluations = sortedEvaluations,
            records = records,
            reminders = reminders,
            checklist = checklist,
            settings = settings,
            billingState = billingState,
            license = license,
            overdueCount = overdue,
            dueSoonCount = dueSoon,
            okCount = ok,
            notRecordedCount = notRecorded,
            totalSpentToman = totalCost
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState(isLoading = true)
    )

    fun clearMessage() {
        _snackbarMessage.value = null
    }

    private fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    // Cafe Bazaar Billing Actions
    fun onAppResumed() {
        prefs.touchLastSeen()
        billing.connectAndVerify()
    }

    fun startBazaarPurchase(activity: ComponentActivity) {
        billing.startLifetimePurchase(activity)
    }

    fun startBazaarSubscriptionTrial(activity: ComponentActivity) {
        billing.startSubscriptionWithTrial(activity)
    }

    fun refreshBazaarPurchases() {
        billing.refreshOwnership(notifyUserIfNotFound = true)
    }

    fun openInstallBazaar() {
        billing.openCafeBazaarInstallPage(app)
    }

    // Debug-only helpers to preview expired/active trial states during testing
    fun debugExpireTrialNow() {
        val sixtyOneDaysAgo = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(61)
        prefs.debugSetTrialStartMillis(sixtyOneDaysAgo)
    }

    fun debugResetTrial() {
        prefs.setProPurchased(false)
        prefs.setActiveSubscription(false)
        prefs.debugSetTrialStartMillis(System.currentTimeMillis())
        showMessage("دوره تست ۶۰ روزه برای آزمایش بازنشانی شد.")
    }

    fun updateOdometer(newKm: Int) {
        val vehicle = uiState.value.activeVehicle ?: return
        val safeKm = newKm.coerceAtLeast(0)
        viewModelScope.launch {
            dao.updateOdometer(vehicle.id, safeKm)
            showMessage("کیلومتر خودرو به‌روزرسانی شد.")
        }
    }

    fun recordSingleService(
        serviceId: Long,
        odometerKm: Int,
        costToman: Long,
        note: String,
        updateOdometerIfHigher: Boolean = true
    ) {
        val vehicle = uiState.value.activeVehicle ?: return
        viewModelScope.launch {
            dao.recordServiceCompletion(
                vehicleId = vehicle.id,
                serviceId = serviceId,
                odometerKm = odometerKm.coerceAtLeast(0),
                costToman = costToman.coerceAtLeast(0L),
                note = note.trim(),
                performedAtMillis = System.currentTimeMillis(),
                updateVehicleOdometerIfHigher = updateOdometerIfHigher
            )
            showMessage("سرویس با موفقیت ثبت شد و کیلومتر بعدی محاسبه گردید.")
        }
    }

    fun recordBatchServices(
        serviceIds: List<Long>,
        odometerKm: Int,
        totalCostToman: Long,
        note: String
    ) {
        val vehicle = uiState.value.activeVehicle ?: return
        if (serviceIds.isEmpty()) return
        viewModelScope.launch {
            dao.recordBatchServices(
                vehicleId = vehicle.id,
                serviceIds = serviceIds,
                odometerKm = odometerKm.coerceAtLeast(0),
                totalCostToman = totalCostToman.coerceAtLeast(0L),
                note = note.trim(),
                performedAtMillis = System.currentTimeMillis()
            )
            showMessage("${serviceIds.size} سرویس همزمان با موفقیت ثبت شد.")
        }
    }

    fun updateServiceInterval(serviceId: Long, newIntervalKm: Int) {
        val safeInterval = newIntervalKm.coerceIn(500, 300_000)
        viewModelScope.launch {
            dao.updateServiceIntervalKm(serviceId, safeInterval)
            showMessage("بازه کیلومتر سرویس ذخیره شد.")
        }
    }

    fun resetSingleServiceToStandard(serviceId: Long) {
        viewModelScope.launch {
            dao.resetSingleServiceToStandard(serviceId)
            showMessage("این سرویس به عدد استاندارد کارخانه بازگردانده شد.")
        }
    }

    fun resetAllServicesToStandard() {
        val vehicle = uiState.value.activeVehicle ?: return
        viewModelScope.launch {
            dao.resetAllServicesToStandard(vehicle.id)
            showMessage("تمام سرویس‌ها به مقادیر استاندارد بازگردانده شدند.")
        }
    }

    fun addCustomService(
        title: String,
        category: String,
        intervalKm: Int,
        iconKey: String,
        description: String,
        isCritical: Boolean
    ) {
        val vehicle = uiState.value.activeVehicle ?: return
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val safeInterval = intervalKm.coerceIn(500, 300_000)
        val nextSort = (uiState.value.services.maxOfOrNull { it.sortOrder } ?: 0) + 1
        viewModelScope.launch {
            dao.insertService(
                ServiceItem(
                    vehicleId = vehicle.id,
                    key = "custom_${UUID.randomUUID().toString().take(8)}",
                    title = cleanTitle,
                    category = category,
                    iconKey = iconKey,
                    description = description.trim(),
                    standardIntervalKm = safeInterval,
                    activeIntervalKm = safeInterval,
                    isCustom = true,
                    isCritical = isCritical,
                    sortOrder = nextSort
                )
            )
            showMessage("سرویس «$cleanTitle» اضافه شد.")
        }
    }

    fun deleteCustomService(item: ServiceItem) {
        if (!item.isCustom) return
        viewModelScope.launch {
            dao.deleteService(item)
            showMessage("سرویس «${item.title}» حذف شد.")
        }
    }

    fun addVehicle(
        name: String,
        presetId: String,
        plateNumber: String,
        modelYear: String,
        currentOdometerKm: Int
    ) {
        val cleanName = name.trim().ifEmpty { "خودروی جدید" }
        viewModelScope.launch {
            val newId = dao.createVehicleWithDefaults(
                Vehicle(
                    name = cleanName,
                    presetId = presetId,
                    plateNumber = plateNumber.trim(),
                    modelYear = modelYear.trim(),
                    currentOdometerKm = currentOdometerKm.coerceAtLeast(0)
                )
            )
            prefs.setActiveVehicleId(newId)
            showMessage("خودروی «$cleanName» اضافه و فعال شد.")
        }
    }

    fun updateVehicle(vehicle: Vehicle) {
        viewModelScope.launch {
            dao.updateVehicle(vehicle)
            showMessage("مشخصات خودرو ذخیره شد.")
        }
    }

    fun selectVehicle(vehicleId: Long) {
        prefs.setActiveVehicleId(vehicleId)
    }

    fun deleteVehicle(vehicle: Vehicle) {
        val vehicles = uiState.value.vehicles
        if (vehicles.size <= 1) {
            showMessage("حداقل یک خودرو باید باقی بماند.")
            return
        }
        viewModelScope.launch {
            dao.deleteVehicle(vehicle)
            val remaining = dao.getAllVehiclesOnce()
            remaining.firstOrNull()?.let { prefs.setActiveVehicleId(it.id) }
            showMessage("خودرو حذف شد.")
        }
    }

    fun updateDocumentReminder(reminder: DocumentReminder) {
        viewModelScope.launch {
            dao.updateReminder(reminder)
            showMessage("یادآور «${reminder.title}» ذخیره شد.")
        }
    }

    fun toggleChecklistItem(id: Long, checked: Boolean) {
        viewModelScope.launch {
            dao.updateChecklistChecked(id, checked)
        }
    }

    fun resetChecklist() {
        viewModelScope.launch {
            dao.resetAllChecklistItems()
            showMessage("چک‌لیست ریست شد.")
        }
    }

    fun deleteServiceRecord(record: ServiceRecord) {
        viewModelScope.launch {
            dao.deleteRecord(record)
            showMessage("رکورد از تاریخچه حذف شد.")
        }
    }

    fun setUsePersianDigits(enabled: Boolean) = prefs.setUsePersianDigits(enabled)
    fun setDayMode(enabled: Boolean) = prefs.setDayMode(enabled)
    fun setKeepScreenOn(enabled: Boolean) = prefs.setKeepScreenOn(enabled)
    fun setAutoSortByUrgency(enabled: Boolean) = prefs.setAutoSortByUrgency(enabled)
    fun setBeepOnTouch(enabled: Boolean) = prefs.setBeepOnTouch(enabled)
    fun setOrientationMode(mode: String) = prefs.setOrientationMode(mode)

    suspend fun exportBackupJson(): String = BackupManager.exportToJson(dao)

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            try {
                val firstId = BackupManager.importFromJson(dao, json)
                prefs.setActiveVehicleId(firstId)
                showMessage("اطلاعات پشتیبان با موفقیت بازیابی شد.")
            } catch (e: Exception) {
                showMessage("خطا در بازیابی فایل پشتیبان: فایل معتبر نیست.")
            }
        }
    }
}
