package ir.hamrahkhodro.carservice.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.hamrahkhodro.carservice.BuildConfig
import ir.hamrahkhodro.carservice.billing.BazaarConfig
import ir.hamrahkhodro.carservice.billing.LicenseStatus
import ir.hamrahkhodro.carservice.data.defaults.DashboardWarningLights
import ir.hamrahkhodro.carservice.data.defaults.WarningSeverity
import ir.hamrahkhodro.carservice.data.model.DocumentReminder
import ir.hamrahkhodro.carservice.data.model.ServiceRecord
import ir.hamrahkhodro.carservice.data.model.Vehicle
import ir.hamrahkhodro.carservice.data.prefs.OrientationModes
import ir.hamrahkhodro.carservice.domain.JalaliCalendar
import ir.hamrahkhodro.carservice.domain.NumberFormatter
import ir.hamrahkhodro.carservice.ui.MainUiState
import ir.hamrahkhodro.carservice.ui.components.DehkadehKhodroLogo
import ir.hamrahkhodro.carservice.ui.components.ServiceIcons
import ir.hamrahkhodro.carservice.ui.sound.LocalBeep
import ir.hamrahkhodro.carservice.ui.theme.LocalCockpitPalette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.FilterChip
import kotlin.math.abs

enum class ToolsSubTab(val titleFa: String, val icon: ImageVector) {
    DOCUMENTS("بیمه و معاینه فنی", Icons.Rounded.Event),
    HISTORY("تاریخچه و هزینه‌ها", Icons.Rounded.History),
    CHECKLIST("چک‌لیست سفر", Icons.Rounded.Shield),
    WARNING_LIGHTS("چراغ‌های داشبورد", Icons.Rounded.Warning),
    VEHICLES_SETTINGS("خودروها و تنظیمات", Icons.Rounded.DirectionsCar)
}

@Composable
fun ToolsAndHistoryScreen(
    uiState: MainUiState,
    onEditReminder: (DocumentReminder) -> Unit,
    onDeleteRecord: (ServiceRecord) -> Unit,
    onToggleChecklist: (Long, Boolean) -> Unit,
    onResetChecklist: () -> Unit,
    onSelectVehicle: (Long) -> Unit,
    onAddVehicle: () -> Unit,
    onEditVehicle: (Vehicle) -> Unit,
    onDeleteVehicle: (Vehicle) -> Unit,
    onSetUsePersianDigits: (Boolean) -> Unit,
    onSetDayMode: (Boolean) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetAutoSort: (Boolean) -> Unit,
    onSetBeepOnTouch: (Boolean) -> Unit,
    onSetOrientationMode: (String) -> Unit,
    onOpenPurchaseGate: () -> Unit,
    onRestoreBazaar: () -> Unit,
    onDebugExpireTrial: () -> Unit,
    onDebugResetTrial: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    var activeSubTab by remember { mutableStateOf(ToolsSubTab.DOCUMENTS) }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ToolsSubTab.entries) { tab ->
                val selected = activeSubTab == tab
                Row(
                    modifier = Modifier
                        .height(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) palette.accentCyan.copy(alpha = 0.22f) else palette.surface)
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) palette.accentCyan else palette.cardBorder,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { beep(); activeSubTab = tab }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                        tint = if (selected) palette.accentCyan else palette.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = tab.titleFa,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) palette.accentCyan else palette.textPrimary,
                        maxLines = 1
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (activeSubTab) {
                ToolsSubTab.DOCUMENTS -> DocumentsTab(
                    reminders = uiState.reminders,
                    usePersianDigits = uiState.settings.usePersianDigits,
                    onEditReminder = onEditReminder
                )
                ToolsSubTab.HISTORY -> HistoryTab(
                    records = uiState.records,
                    totalSpent = uiState.totalSpentToman,
                    usePersianDigits = uiState.settings.usePersianDigits,
                    onDeleteRecord = onDeleteRecord
                )
                ToolsSubTab.CHECKLIST -> ChecklistTab(
                    uiState = uiState,
                    onToggle = onToggleChecklist,
                    onReset = onResetChecklist
                )
                ToolsSubTab.WARNING_LIGHTS -> WarningLightsTab()
                ToolsSubTab.VEHICLES_SETTINGS -> VehiclesAndSettingsTab(
                    uiState = uiState,
                    onSelectVehicle = onSelectVehicle,
                    onAddVehicle = onAddVehicle,
                    onEditVehicle = onEditVehicle,
                    onDeleteVehicle = onDeleteVehicle,
                    onSetUsePersianDigits = onSetUsePersianDigits,
                    onSetDayMode = onSetDayMode,
                    onSetKeepScreenOn = onSetKeepScreenOn,
                    onSetAutoSort = onSetAutoSort,
                    onSetBeepOnTouch = onSetBeepOnTouch,
                    onSetOrientationMode = onSetOrientationMode,
                    onOpenPurchaseGate = onOpenPurchaseGate,
                    onRestoreBazaar = onRestoreBazaar,
                    onDebugExpireTrial = onDebugExpireTrial,
                    onDebugResetTrial = onDebugResetTrial,
                    onExportBackup = onExportBackup,
                    onImportBackup = onImportBackup
                )
            }
        }
    }
}

@Composable
private fun DocumentsTab(
    reminders: List<DocumentReminder>,
    usePersianDigits: Boolean,
    onEditReminder: (DocumentReminder) -> Unit
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val cols = if (maxWidth >= 600.dp) 2 else 1
        LazyVerticalGrid(
            columns = GridCells.Fixed(cols),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(reminders, key = { it.id }) { rem ->
                val expiry = rem.expiryMillis
                val daysLeft = expiry?.let { JalaliCalendar.daysRemaining(it) }
                val (statusColor, statusText) = when {
                    daysLeft == null -> palette.statusNeutral to "تاریخ ثبت نشده"
                    daysLeft <= 0 -> palette.statusOverdue to "منقضی (${NumberFormatter.formatNumber(abs(daysLeft), usePersianDigits)} روز پیش)"
                    daysLeft <= rem.notifyDaysBefore -> palette.statusDueSoon to "${NumberFormatter.formatNumber(daysLeft, usePersianDigits)} روز مانده"
                    else -> palette.statusOk to "${NumberFormatter.formatNumber(daysLeft, usePersianDigits)} روز اعتبار"
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, palette.cardBorder, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surface
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = rem.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(statusColor.copy(alpha = 0.16f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(statusText, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = statusColor, maxLines = 1)
                            }
                        }

                        if (expiry != null) {
                            val jDate = JalaliCalendar.fromMillis(expiry)
                            Text(
                                text = "سررسید: ${jDate.formatText(usePersianDigits)} (${jDate.formatNumeric(usePersianDigits)})",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.accentCyan
                            )
                        } else {
                            Text(
                                text = "برای یادآوری تمدید، تاریخ انقضا را ثبت کنید.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }

                        if (rem.note.isNotBlank()) {
                            Text(rem.note, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                        }

                        Button(
                            onClick = { beep(); onEditReminder(rem) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accentCyan,
                                contentColor = palette.buttonOnAccent
                            )
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (expiry == null) "ثبت تاریخ سررسید" else "ویرایش / تمدید تاریخ", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HistoryTab(
    records: List<ServiceRecord>,
    totalSpent: Long,
    usePersianDigits: Boolean,
    onDeleteRecord: (ServiceRecord) -> Unit
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, palette.cardBorder, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            color = palette.surface
        ) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "تعداد سرویس‌های ثبت‌شده: ${NumberFormatter.formatNumber(records.size, usePersianDigits)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Text(
                    text = "مجموع هزینه‌ها: ${NumberFormatter.formatToman(totalSpent, usePersianDigits)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.accentCyan
                )
            }
        }

        if (records.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.cardBorder, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "هنوز هیچ سرویسی در تاریخچه ثبت نشده است.",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textSecondary
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(records, key = { it.id }) { rec ->
                    val jDate = JalaliCalendar.fromMillis(rec.performedAtMillis)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, palette.cardBorder, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surface
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(rec.serviceTitle, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                Text(
                                    text = "کیلومتر: ${NumberFormatter.formatKm(rec.odometerKm, usePersianDigits)}  •  تاریخ: ${jDate.formatNumeric(usePersianDigits)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.accentCyan
                                )
                                if (rec.note.isNotBlank() || rec.costToman > 0L) {
                                    val details = buildList {
                                        if (rec.costToman > 0L) add("هزینه: ${NumberFormatter.formatToman(rec.costToman, usePersianDigits)}")
                                        if (rec.note.isNotBlank()) add("توضیح: ${rec.note}")
                                    }.joinToString("  |  ")
                                    Text(details, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                                }
                            }
                            IconButton(onClick = { beep(); onDeleteRecord(rec) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = palette.statusOverdue)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChecklistTab(
    uiState: MainUiState,
    onToggle: (Long, Boolean) -> Unit,
    onReset: () -> Unit
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    val usePersianDigits = uiState.settings.usePersianDigits
    val doneCount = uiState.checklist.count { it.isChecked }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "آمادگی سفر: ${NumberFormatter.formatNumber(doneCount, usePersianDigits)} از ${NumberFormatter.formatNumber(uiState.checklist.size, usePersianDigits)} مورد",
                style = MaterialTheme.typography.titleMedium,
                color = palette.accentCyan,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
            OutlinedButton(onClick = { beep(); onReset() }, shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("شروع مجدد چک‌لیست")
            }
        }

        BoxWithConstraints(modifier = Modifier.weight(1f)) {
            val cols = if (maxWidth >= 620.dp) 2 else 1
            LazyVerticalGrid(
                columns = GridCells.Fixed(cols),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.checklist, key = { it.id }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (item.isChecked) palette.statusOkTint else palette.surface)
                            .border(
                                1.dp,
                                if (item.isChecked) palette.statusOk else palette.cardBorder,
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { beep(); onToggle(item.id, !item.isChecked) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (item.isChecked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                            contentDescription = null,
                            tint = if (item.isChecked) palette.statusOk else palette.textSecondary,
                            modifier = Modifier.size(26.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Text(item.subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WarningLightsTab() {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val cols = if (maxWidth >= 620.dp) 2 else 1
        LazyVerticalGrid(
            columns = GridCells.Fixed(cols),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(DashboardWarningLights.all, key = { it.id }) { light ->
                val sevColor = when (light.severity) {
                    WarningSeverity.STOP_NOW -> palette.statusOverdue
                    WarningSeverity.CHECK_SOON -> palette.statusDueSoon
                    WarningSeverity.INFO -> palette.accentCyan
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, sevColor.copy(alpha = 0.6f), RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surface
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(sevColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = ServiceIcons.iconFor(light.iconKey),
                                    contentDescription = null,
                                    tint = sevColor
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(light.title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                Text(
                                    text = light.severity.labelFa,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = sevColor
                                )
                            }
                        }
                        Text(light.meaning, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(sevColor.copy(alpha = 0.12f))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "اقدام راننده: ${light.driverAction}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = sevColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VehiclesAndSettingsTab(
    uiState: MainUiState,
    onSelectVehicle: (Long) -> Unit,
    onAddVehicle: () -> Unit,
    onEditVehicle: (Vehicle) -> Unit,
    onDeleteVehicle: (Vehicle) -> Unit,
    onSetUsePersianDigits: (Boolean) -> Unit,
    onSetDayMode: (Boolean) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetAutoSort: (Boolean) -> Unit,
    onSetBeepOnTouch: (Boolean) -> Unit,
    onSetOrientationMode: (String) -> Unit,
    onOpenPurchaseGate: () -> Unit,
    onRestoreBazaar: () -> Unit,
    onDebugExpireTrial: () -> Unit,
    onDebugResetTrial: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    val context = LocalContext.current
    val usePersianDigits = uiState.settings.usePersianDigits

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Vehicles section
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "خودروهای ثبت‌شده",
                style = MaterialTheme.typography.headlineSmall,
                color = palette.textPrimary,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
            Button(
                onClick = { beep(); onAddVehicle() },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accentCyan,
                    contentColor = palette.buttonOnAccent
                )
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("افزودن خودروی جدید", maxLines = 1)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            uiState.vehicles.forEach { vehicle ->
                val isActive = vehicle.id == uiState.activeVehicle?.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isActive) palette.accentCyan.copy(alpha = 0.14f) else palette.surface)
                        .border(
                            if (isActive) 2.dp else 1.dp,
                            if (isActive) palette.accentCyan else palette.cardBorder,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { beep(); onSelectVehicle(vehicle.id) }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = vehicle.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isActive) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(palette.accentCyan)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("فعال", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.buttonOnAccent)
                                }
                            }
                        }
                        Text(
                            text = "کیلومتر: ${NumberFormatter.formatKm(vehicle.currentOdometerKm, usePersianDigits)}" +
                                if (vehicle.modelYear.isNotBlank()) "  •  مدل: ${vehicle.modelYear}" else "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                    Row {
                        IconButton(onClick = { beep(); onEditVehicle(vehicle) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "ویرایش", tint = palette.accentCyan)
                        }
                        if (uiState.vehicles.size > 1) {
                            IconButton(onClick = { beep(); onDeleteVehicle(vehicle) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = palette.statusOverdue)
                            }
                        }
                    }
                }
            }
        }

        // Display & Head-Unit Preferences
        Text("تنظیمات نمایشگر خودرو", style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, palette.cardBorder, RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            color = palette.surface
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SettingSwitchRow(
                    title = "نمایش اعداد فارسی (۱۲۵,۰۰۰)",
                    subtitle = "در صورت خاموش بودن، اعداد انگلیسی نمایش داده می‌شوند",
                    checked = uiState.settings.usePersianDigits,
                    onCheckedChange = onSetUsePersianDigits
                )
                SettingSwitchRow(
                    title = "حالت روز (تم روشن با کنتراست بالا)",
                    subtitle = "مناسب نور شدید روز؛ حالت شب به صورت پیش‌فرض فعال است",
                    checked = uiState.settings.isDayMode,
                    onCheckedChange = onSetDayMode
                )
                SettingSwitchRow(
                    title = "روشن ماندن صفحه نمایش روی داشبورد",
                    subtitle = "جلوگیری از خاموش شدن صفحه ضبط هنگام مشاهده پنل وضعیت",
                    checked = uiState.settings.keepScreenOn,
                    onCheckedChange = onSetKeepScreenOn
                )
                SettingSwitchRow(
                    title = "مرتب‌سازی هوشمند بر اساس اولویت سرویس",
                    subtitle = "سرویس‌های سررسید گذشته و نزدیک همیشه در صفحه اول نمایش داده شوند",
                    checked = uiState.settings.autoSortByUrgency,
                    onCheckedChange = onSetAutoSort
                )
                SettingSwitchRow(
                    title = "صدای بوق هنگام لمس دکمه‌ها",
                    subtitle = "پخش صدای بوق کوتاه برای تأیید لمس دکمه‌ها روی ضبط خودرو",
                    checked = uiState.settings.beepOnTouch,
                    onCheckedChange = onSetBeepOnTouch
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "اولویت جهت صفحه نمایش (پیش‌فرض افقی برای ضبط خودرو)",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val orientations = listOf(
                            OrientationModes.LANDSCAPE to "افقی (پیش‌فرض ضبط)",
                            OrientationModes.AUTO to "چرخش خودکار",
                            OrientationModes.PORTRAIT to "عمودی"
                        )
                        orientations.forEach { (mode, label) ->
                            FilterChip(
                                selected = uiState.settings.orientationMode == mode,
                                onClick = { beep(); onSetOrientationMode(mode) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        }

        // Cafe Bazaar License & 60-Day Trial Card
        Text("اشتراک و فعال‌سازی کافه‌بازار", style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, palette.accentCyan.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            color = palette.surface
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val lic = uiState.license
                val (licTitle, licColor) = when (lic.status) {
                    LicenseStatus.PRO_PURCHASED -> "نسخه کامل دائمی فعال است (خرید از کافه‌بازار)" to palette.statusOk
                    LicenseStatus.BAZAAR_SUBSCRIPTION_ACTIVE -> "اشتراک کافه‌بازار فعال است" to palette.statusOk
                    LicenseStatus.LOCAL_TRIAL_ACTIVE -> "دوره تست رایگان ۲ ماهه — ${NumberFormatter.formatNumber(lic.trialDaysRemaining, usePersianDigits)} روز باقی‌مانده" to palette.accentCyan
                    LicenseStatus.TRIAL_EXPIRED -> "دوره تست ۶۰ روزه به پایان رسیده است" to palette.statusOverdue
                }
                Text(licTitle, style = MaterialTheme.typography.titleMedium, color = licColor)
                Text(
                    text = "قیمت نسخه کامل: ${NumberFormatter.formatToman(BazaarConfig.PRO_PRICE_TOMAN, usePersianDigits)} (پرداخت از طریق درگاه کافه‌بازار)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (lic.status != LicenseStatus.PRO_PURCHASED) {
                        Button(
                            onClick = { beep(); onOpenPurchaseGate() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accentCyan,
                                contentColor = palette.buttonOnAccent
                            )
                        ) {
                            Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("خرید از کافه‌بازار (${NumberFormatter.formatToman(BazaarConfig.PRO_PRICE_TOMAN, usePersianDigits)})")
                        }
                    }

                    OutlinedButton(
                        onClick = { beep(); onRestoreBazaar() },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("استعلام / بازیابی از کافه‌بازار")
                    }

                    if (BuildConfig.DEBUG) {
                        OutlinedButton(
                            onClick = { beep(); onDebugExpireTrial() },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("تست دیباگ: پایان ۶۰ روز")
                        }
                        OutlinedButton(
                            onClick = { beep(); onDebugResetTrial() },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("تست دیباگ: ریست دوره رایگان")
                        }
                    }
                }
            }
        }

        // Backup & Restore (responsive wrapping)
        Text("پشتیبان‌گیری و انتقال اطلاعات", style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val stackButtons = maxWidth < 480.dp
            if (stackButtons) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BackupActionButton(
                        icon = Icons.Rounded.Upload,
                        label = "ذخیره فایل پشتیبان (JSON)",
                        onClick = onExportBackup,
                        modifier = Modifier.fillMaxWidth()
                    )
                    BackupActionButton(
                        icon = Icons.Rounded.Download,
                        label = "بازیابی از فایل پشتیبان",
                        onClick = onImportBackup,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BackupActionButton(
                        icon = Icons.Rounded.Upload,
                        label = "ذخیره فایل پشتیبان (JSON)",
                        onClick = onExportBackup,
                        modifier = Modifier.weight(1f)
                    )
                    BackupActionButton(
                        icon = Icons.Rounded.Download,
                        label = "بازیابی از فایل پشتیبان",
                        onClick = onImportBackup,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Company Branding Card: Jam Mechatronics Dehkadeh (villagemeg.ir)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, palette.accentCyan.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            color = palette.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.background)
                        .border(1.dp, palette.cardBorder, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    DehkadehKhodroLogo(size = 44.dp)
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "دهکده خودرو",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "توسعه‌یافته در شرکت جم مکاترونیک دهکده",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.accentCyan.copy(alpha = 0.14f))
                            .clickable {
                                beep()
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://villagemeg.ir"))
                                context.startActivity(intent)
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = palette.accentCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "villagemeg.ir",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accentCyan
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BackupActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val beep = LocalBeep.current
    OutlinedButton(
        onClick = { beep(); onClick() },
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 12.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(19.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { beep(); onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
        }
        Switch(checked = checked, onCheckedChange = { beep(); onCheckedChange(it) })
    }
}
