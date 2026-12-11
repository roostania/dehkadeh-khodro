package ir.hamrahkhodro.carservice.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ir.hamrahkhodro.carservice.data.defaults.DefaultServicesCatalog
import ir.hamrahkhodro.carservice.data.defaults.ServiceCategories
import ir.hamrahkhodro.carservice.data.model.DocumentReminder
import ir.hamrahkhodro.carservice.data.model.ServiceItem
import ir.hamrahkhodro.carservice.data.model.Vehicle
import ir.hamrahkhodro.carservice.domain.JalaliCalendar
import ir.hamrahkhodro.carservice.domain.NumberFormatter
import ir.hamrahkhodro.carservice.ui.theme.LocalCockpitPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecordServiceDialog(
    service: ServiceItem,
    currentVehicleOdometer: Int,
    usePersianDigits: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (odometerKm: Int, costToman: Long, note: String, updateOdometer: Boolean) -> Unit
) {
    val palette = LocalCockpitPalette.current
    var odometerKm by remember { mutableIntStateOf(currentVehicleOdometer) }
    var showKeypad by remember { mutableStateOf(false) }
    var costText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var updateVehicleOdometer by remember { mutableStateOf(true) }

    val nextDueKm = odometerKm + service.activeIntervalKm
    val quickNotes = listOf("قطعه اصلی", "تعویض کامل", "بررسی و بازدید", "روغن 10W40", "روغن 5W30")

    if (showKeypad) {
        AutomotiveKeypadDialog(
            title = "کیلومتر انجام ${service.title}",
            subtitle = "کیلومتری که این سرویس در آن انجام شده را وارد کنید",
            initialValue = odometerKm,
            usePersianDigits = usePersianDigits,
            onDismiss = { showKeypad = false },
            onConfirm = {
                odometerKm = it
                showKeypad = false
            }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(0.92f)
                .border(1.dp, palette.cardBorder, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = palette.surface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.accentCyan.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = ServiceIcons.iconFor(service.iconKey),
                                contentDescription = null,
                                tint = palette.accentCyan
                            )
                        }
                        Column {
                            Text(
                                text = "ثبت سرویس: ${service.title}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "دوره سرویس: هر ${NumberFormatter.formatKm(service.activeIntervalKm, usePersianDigits)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.surfaceElevated)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = palette.textSecondary)
                    }
                }

                // Odometer Selector Box (tap to open big keypad)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "کیلومتر انجام سرویس (برای ویرایش لمس کنید):",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.background)
                            .border(1.5.dp, palette.accentCyan.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                            .clickable { showKeypad = true }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = NumberFormatter.formatKm(odometerKm, usePersianDigits),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.accentCyan
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = palette.accentCyan)
                            Text("تغییر", color = palette.accentCyan, style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    // Live next due preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.statusOkTint)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "اعلام تعویض بعدی روی پنل: ${NumberFormatter.formatKm(nextDueKm, usePersianDigits)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.statusOk
                        )
                    }
                }

                // Cost & Note
                OutlinedTextField(
                    value = costText,
                    onValueChange = { costText = it },
                    label = { Text("هزینه انجام شده به تومان (اختیاری)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("برند قطعه / روغن یا یادداشت (اختیاری)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickNotes.forEach { preset ->
                        FilterChip(
                            selected = noteText == preset,
                            onClick = { noteText = if (noteText == preset) "" else preset },
                            label = { Text(preset, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { updateVehicleOdometer = !updateVehicleOdometer }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = updateVehicleOdometer,
                        onCheckedChange = { updateVehicleOdometer = it }
                    )
                    Text(
                        text = "اگر این کیلومتر از کیلومتر فعلی بیشتر است، کیلومتر خودرو هم به‌روزرسانی شود",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("انصراف", style = MaterialTheme.typography.titleMedium)
                    }
                    Button(
                        onClick = {
                            val cost = NumberFormatter.parseLongOrNull(costText) ?: 0L
                            onConfirm(odometerKm, cost, noteText, updateVehicleOdometer)
                        },
                        modifier = Modifier
                            .weight(1.6f)
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentCyan,
                            contentColor = palette.buttonOnAccent
                        )
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ذخیره سرویس", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun IntervalSettingsDialog(
    service: ServiceItem,
    usePersianDigits: Boolean,
    onDismiss: () -> Unit,
    onSaveInterval: (Int) -> Unit,
    onResetToStandard: () -> Unit,
    onDeleteCustom: (() -> Unit)? = null
) {
    val palette = LocalCockpitPalette.current
    var intervalKm by remember { mutableIntStateOf(service.activeIntervalKm) }
    var showKeypad by remember { mutableStateOf(false) }
    val stepSmall = if (service.standardIntervalKm >= 20_000) 2000 else 500
    val stepLarge = if (service.standardIntervalKm >= 20_000) 5000 else 1000

    if (showKeypad) {
        AutomotiveKeypadDialog(
            title = "بازه دلخواه ${service.title}",
            subtitle = "عدد استاندارد: ${NumberFormatter.formatKm(service.standardIntervalKm, usePersianDigits)}",
            initialValue = intervalKm,
            usePersianDigits = usePersianDigits,
            minValue = 500,
            maxValue = 300_000,
            quickAddSteps = listOf(500, 1000, 5000, 10000),
            onDismiss = { showKeypad = false },
            onConfirm = {
                intervalKm = it.coerceIn(500, 300_000)
                showKeypad = false
            }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxWidth(0.92f)
                .border(1.dp, palette.cardBorder, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = palette.surface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "تنظیم بازه: ${service.title}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.textPrimary
                        )
                        if (service.description.isNotEmpty()) {
                            Text(
                                text = service.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.surfaceElevated)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = palette.textSecondary)
                    }
                }

                // Current vs Standard comparison card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.background)
                        .border(1.dp, palette.cardBorder, RoundedCornerShape(16.dp))
                        .clickable { showKeypad = true }
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "بازه فعلی (برای تایپ عدد لمس کنید)",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary
                        )
                        Text(
                            text = NumberFormatter.formatKm(intervalKm, usePersianDigits),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.accentCyan
                        )
                        if (!service.isCustom) {
                            Text(
                                text = "استاندارد پیشنهادی کارخانه: ${NumberFormatter.formatKm(service.standardIntervalKm, usePersianDigits)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (intervalKm == service.standardIntervalKm) palette.statusOk else palette.statusDueSoon
                            )
                        }
                    }
                }

                // Stepper Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StepperButton(
                        label = "-${NumberFormatter.formatNumber(stepLarge, usePersianDigits)}",
                        modifier = Modifier.weight(1f),
                        onClick = { intervalKm = (intervalKm - stepLarge).coerceAtLeast(500) }
                    )
                    StepperButton(
                        label = "-${NumberFormatter.formatNumber(stepSmall, usePersianDigits)}",
                        modifier = Modifier.weight(1f),
                        onClick = { intervalKm = (intervalKm - stepSmall).coerceAtLeast(500) }
                    )
                    StepperButton(
                        label = "+${NumberFormatter.formatNumber(stepSmall, usePersianDigits)}",
                        modifier = Modifier.weight(1f),
                        onClick = { intervalKm = (intervalKm + stepSmall).coerceAtMost(300_000) }
                    )
                    StepperButton(
                        label = "+${NumberFormatter.formatNumber(stepLarge, usePersianDigits)}",
                        modifier = Modifier.weight(1f),
                        onClick = { intervalKm = (intervalKm + stepLarge).coerceAtMost(300_000) }
                    )
                }

                // Single-item Reset to Standard button
                if (!service.isCustom) {
                    OutlinedButton(
                        onClick = {
                            intervalKm = service.standardIntervalKm
                            onResetToStandard()
                        },
                        enabled = intervalKm != service.standardIntervalKm || service.activeIntervalKm != service.standardIntervalKm,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "بازگشت این سرویس به استاندارد (${NumberFormatter.formatKm(service.standardIntervalKm, usePersianDigits)})",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else if (onDeleteCustom != null) {
                    OutlinedButton(
                        onClick = onDeleteCustom,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.statusOverdue)
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("حذف این سرویس دلخواه", style = MaterialTheme.typography.labelLarge)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("بستن", style = MaterialTheme.typography.titleMedium)
                    }
                    Button(
                        onClick = { onSaveInterval(intervalKm) },
                        modifier = Modifier
                            .weight(1.5f)
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentCyan,
                            contentColor = palette.buttonOnAccent
                        )
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ذخیره تغییر", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun StepperButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalCockpitPalette.current
    Box(
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surfaceElevated)
            .border(1.dp, palette.cardBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCustomServiceDialog(
    usePersianDigits: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (title: String, category: String, intervalKm: Int, iconKey: String, description: String, isCritical: Boolean) -> Unit
) {
    val palette = LocalCockpitPalette.current
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ServiceCategories.ENGINE) }
    var intervalKm by remember { mutableIntStateOf(10000) }
    var showKeypad by remember { mutableStateOf(false) }
    var iconKey by remember { mutableStateOf("wrench") }
    var description by remember { mutableStateOf("") }
    var isCritical by remember { mutableStateOf(false) }

    if (showKeypad) {
        AutomotiveKeypadDialog(
            title = "بازه کیلومتر سرویس جدید",
            initialValue = intervalKm,
            usePersianDigits = usePersianDigits,
            minValue = 500,
            maxValue = 300_000,
            onDismiss = { showKeypad = false },
            onConfirm = {
                intervalKm = it.coerceIn(500, 300_000)
                showKeypad = false
            }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(0.92f)
                .border(1.dp, palette.cardBorder, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = palette.surface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "افزودن سرویس دلخواه جدید",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.textPrimary
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("نام سرویس (مثلاً: شستشوی انژکتور یا جلوبندی)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Text("دسته‌بندی:", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ServiceCategories.all.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.background)
                        .border(1.dp, palette.accentCyan.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .clickable { showKeypad = true }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("بازه سرویس:", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Text(
                        text = NumberFormatter.formatKm(intervalKm, usePersianDigits),
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.accentCyan
                    )
                }

                Text("آیکون:", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ServiceIcons.selectableIcons.forEach { (key, _) ->
                        val selected = iconKey == key
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) palette.accentCyan.copy(alpha = 0.22f) else palette.surfaceElevated)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) palette.accentCyan else palette.cardBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { iconKey = key },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = ServiceIcons.iconFor(key),
                                contentDescription = null,
                                tint = if (selected) palette.accentCyan else palette.textSecondary
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("توضیحات کوتاه (اختیاری)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("سرویس حیاتی (نمایش هشدار جدی‌تر)", style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = isCritical, onCheckedChange = { isCritical = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("انصراف")
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onConfirm(title, category, intervalKm, iconKey, description, isCritical)
                            }
                        },
                        enabled = title.isNotBlank(),
                        modifier = Modifier
                            .weight(1.5f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentCyan,
                            contentColor = palette.buttonOnAccent
                        )
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("افزودن سرویس")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VehicleSetupDialog(
    existingVehicle: Vehicle?,
    usePersianDigits: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, presetId: String, plate: String, year: String, odometer: Int) -> Unit
) {
    val palette = LocalCockpitPalette.current
    var name by remember { mutableStateOf(existingVehicle?.name ?: "") }
    var presetId by remember { mutableStateOf(existingVehicle?.presetId ?: "general") }
    var plate by remember { mutableStateOf(existingVehicle?.plateNumber ?: "") }
    var year by remember { mutableStateOf(existingVehicle?.modelYear ?: "") }
    var odometer by remember { mutableIntStateOf(existingVehicle?.currentOdometerKm ?: 0) }
    var showKeypad by remember { mutableStateOf(false) }

    if (showKeypad) {
        AutomotiveKeypadDialog(
            title = "کیلومتر فعلی خودرو",
            initialValue = odometer,
            usePersianDigits = usePersianDigits,
            onDismiss = { showKeypad = false },
            onConfirm = {
                odometer = it
                showKeypad = false
            }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxWidth(0.92f)
                .border(1.dp, palette.cardBorder, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = palette.surface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (existingVehicle == null) "افزودن خودروی جدید" else "ویرایش مشخصات خودرو",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.textPrimary
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام خودرو (مثلاً: پژو ۲۰۶ تیپ ۵)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it },
                        label = { Text("سال ساخت (مثلاً ۱۴۰۱)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = plate,
                        onValueChange = { plate = it },
                        label = { Text("پلاک / کد (اختیاری)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.background)
                        .border(1.dp, palette.accentCyan.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .clickable { showKeypad = true }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("کیلومتر فعلی:", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Text(
                        text = NumberFormatter.formatKm(odometer, usePersianDigits),
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.accentCyan
                    )
                }

                if (existingVehicle == null) {
                    Text(
                        text = "انتخاب تیپ خودرو (تنظیم خودکار استانداردها):",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DefaultServicesCatalog.carPresets.forEach { preset ->
                            FilterChip(
                                selected = presetId == preset.id,
                                onClick = {
                                    presetId = preset.id
                                    if (name.isBlank()) name = preset.titleFa.substringBefore(" (")
                                },
                                label = { Text(preset.titleFa, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("انصراف")
                    }
                    Button(
                        onClick = { onSave(name.ifBlank { "خودروی من" }, presetId, plate, year, odometer) },
                        modifier = Modifier
                            .weight(1.5f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentCyan,
                            contentColor = palette.buttonOnAccent
                        )
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ذخیره خودرو")
                    }
                }
            }
        }
    }
}

@Composable
fun DocumentReminderDialog(
    reminder: DocumentReminder,
    usePersianDigits: Boolean,
    onDismiss: () -> Unit,
    onSave: (DocumentReminder) -> Unit
) {
    val palette = LocalCockpitPalette.current
    val initialDate = JalaliCalendar.fromMillis(reminder.expiryMillis ?: System.currentTimeMillis())
    var jYear by remember { mutableIntStateOf(initialDate.year) }
    var jMonth by remember { mutableIntStateOf(initialDate.month) }
    var jDay by remember { mutableIntStateOf(initialDate.day) }
    var note by remember { mutableStateOf(reminder.note) }

    val maxDay = JalaliCalendar.maxDaysInJalaliMonth(jYear, jMonth)
    if (jDay > maxDay) jDay = maxDay

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxWidth(0.92f)
                .border(1.dp, palette.cardBorder, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = palette.surface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "تاریخ سررسید: ${reminder.title}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.textPrimary
                )

                // Quick shortcuts from today
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val d = JalaliCalendar.fromMillis(JalaliCalendar.addMonths(System.currentTimeMillis(), 6))
                            jYear = d.year; jMonth = d.month; jDay = d.day
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("۶ ماه آینده") }
                    OutlinedButton(
                        onClick = {
                            val d = JalaliCalendar.fromMillis(JalaliCalendar.addMonths(System.currentTimeMillis(), 12))
                            jYear = d.year; jMonth = d.month; jDay = d.day
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("۱ سال آینده") }
                }

                // Jalali Date Steppers (Day / Month / Year)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DateWheelColumn(
                        label = "روز",
                        valueText = NumberFormatter.formatNumber(jDay, usePersianDigits),
                        onMinus = { jDay = if (jDay <= 1) maxDay else jDay - 1 },
                        onPlus = { jDay = if (jDay >= maxDay) 1 else jDay + 1 },
                        modifier = Modifier.weight(1f)
                    )
                    DateWheelColumn(
                        label = "ماه",
                        valueText = JalaliCalendar.monthNames[jMonth - 1],
                        onMinus = { jMonth = if (jMonth <= 1) 12 else jMonth - 1 },
                        onPlus = { jMonth = if (jMonth >= 12) 1 else jMonth + 1 },
                        modifier = Modifier.weight(1.2f)
                    )
                    DateWheelColumn(
                        label = "سال",
                        valueText = NumberFormatter.formatDigits(jYear.toString(), usePersianDigits),
                        onMinus = { jYear = (jYear - 1).coerceAtLeast(1395) },
                        onPlus = { jYear = (jYear + 1).coerceAtMost(1420) },
                        modifier = Modifier.weight(1.1f)
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("یادداشت (مثلاً نام شرکت بیمه یا کد شعبه)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("انصراف") }
                    Button(
                        onClick = {
                            val millis = JalaliCalendar.toMillis(jYear, jMonth, jDay)
                            onSave(reminder.copy(expiryMillis = millis, note = note.trim()))
                        },
                        modifier = Modifier
                            .weight(1.5f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentCyan,
                            contentColor = palette.buttonOnAccent
                        )
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ذخیره تاریخ")
                    }
                }
            }
        }
    }
}

@Composable
private fun DateWheelColumn(
    label: String,
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCockpitPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.background)
            .border(1.dp, palette.cardBorder, RoundedCornerShape(14.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(palette.surfaceElevated)
                .clickable(onClick = onPlus),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "افزایش", tint = palette.accentCyan)
        }
        Text(
            text = valueText,
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary,
            maxLines = 1
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(palette.surfaceElevated)
                .clickable(onClick = onMinus),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Remove, contentDescription = "کاهش", tint = palette.textPrimary)
        }
    }
}
