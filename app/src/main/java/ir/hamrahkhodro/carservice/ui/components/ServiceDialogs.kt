package ir.hamrahkhodro.carservice.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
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
import ir.hamrahkhodro.carservice.ui.sound.LocalBeep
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
    val beep = LocalBeep.current
    var odometerKm by remember { mutableIntStateOf(currentVehicleOdometer) }
    var showKeypad by remember { mutableStateOf(false) }
    var costText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var updateVehicleOdometer by remember { mutableStateOf(true) }

    val nextDueKm = odometerKm + service.activeIntervalKm
    val quickNotes = listOf("قطعه اصلی", "تعویض کامل", "روغن 10W40", "روغن 5W30")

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
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val isLandscape = maxWidth >= 580.dp
            val isShortScreen = maxHeight < 430.dp

            Surface(
                modifier = Modifier
                    .widthIn(max = if (isLandscape) 780.dp else 520.dp)
                    .fillMaxWidth(0.94f)
                    .heightIn(max = maxHeight * 0.94f)
                    .border(1.dp, palette.cardBorder, RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                color = palette.surface
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header (pinned at top)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = if (isShortScreen) 8.dp else 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (isShortScreen) 36.dp else 42.dp)
                                    .clip(RoundedCornerShape(10.dp))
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
                                    fontSize = if (isShortScreen) 16.sp else 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "دوره سرویس: هر ${NumberFormatter.formatKm(service.activeIntervalKm, usePersianDigits)}",
                                    fontSize = 12.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.surfaceElevated)
                                .clickable {
                                    beep()
                                    onDismiss()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = palette.textSecondary)
                        }
                    }

                    HorizontalDivider(color = palette.cardBorder)

                    // Body (2 columns in landscape so NO scroll is needed; scrollable fallback on tiny heights)
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = if (isShortScreen) 10.dp else 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isLandscape) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                // Column 1: Odometer + Next Due Preview + Auto-update Checkbox
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    RecordOdometerBox(
                                        odometerKm = odometerKm,
                                        nextDueKm = nextDueKm,
                                        usePersianDigits = usePersianDigits,
                                        isCompact = isShortScreen,
                                        onClick = { showKeypad = true }
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                beep()
                                                updateVehicleOdometer = !updateVehicleOdometer
                                            }
                                            .padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = updateVehicleOdometer,
                                            onCheckedChange = {
                                                beep()
                                                updateVehicleOdometer = it
                                            }
                                        )
                                        Text(
                                            text = "به‌روزرسانی خودکار کیلومتر خودرو در صورت بیشتر بودن",
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            color = palette.textPrimary
                                        )
                                    }
                                }

                                // Column 2: Cost + Note + Quick Presets
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = costText,
                                            onValueChange = { costText = it },
                                            label = { Text("هزینه (تومان)", maxLines = 1) },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        OutlinedTextField(
                                            value = noteText,
                                            onValueChange = { noteText = it },
                                            label = { Text("برند / یادداشت", maxLines = 1) },
                                            singleLine = true,
                                            modifier = Modifier.weight(1.1f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                    }

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        quickNotes.forEach { preset ->
                                            FilterChip(
                                                selected = noteText == preset,
                                                onClick = {
                                                    beep()
                                                    noteText = if (noteText == preset) "" else preset
                                                },
                                                label = { Text(preset, fontSize = 12.sp) }
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // Portrait compact stack
                            RecordOdometerBox(
                                odometerKm = odometerKm,
                                nextDueKm = nextDueKm,
                                usePersianDigits = usePersianDigits,
                                isCompact = false,
                                onClick = { showKeypad = true }
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = costText,
                                    onValueChange = { costText = it },
                                    label = { Text("هزینه (تومان)", maxLines = 1) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                OutlinedTextField(
                                    value = noteText,
                                    onValueChange = { noteText = it },
                                    label = { Text("یادداشت / برند", maxLines = 1) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1.1f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                quickNotes.forEach { preset ->
                                    FilterChip(
                                        selected = noteText == preset,
                                        onClick = {
                                            beep()
                                            noteText = if (noteText == preset) "" else preset
                                        },
                                        label = { Text(preset, fontSize = 12.sp) }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        beep()
                                        updateVehicleOdometer = !updateVehicleOdometer
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = updateVehicleOdometer,
                                    onCheckedChange = {
                                        beep()
                                        updateVehicleOdometer = it
                                    }
                                )
                                Text(
                                    text = "به‌روزرسانی خودکار کیلومتر فعلی خودرو",
                                    fontSize = 13.sp,
                                    color = palette.textPrimary
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = palette.cardBorder)

                    // Pinned Bottom Save / Cancel Bar (ALWAYS visible without scrolling!)
                    DialogBottomButtons(
                        confirmLabel = "ذخیره سرویس",
                        btnHeight = if (isShortScreen) 44.dp else 50.dp,
                        onDismiss = onDismiss,
                        onConfirm = {
                            val cost = NumberFormatter.parseLongOrNull(costText) ?: 0L
                            onConfirm(odometerKm, cost, noteText, updateVehicleOdometer)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun RecordOdometerBox(
    odometerKm: Int,
    nextDueKm: Int,
    usePersianDigits: Boolean,
    isCompact: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "کیلومتر انجام سرویس (برای تغییر لمس کنید):",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.background)
                .border(1.5.dp, palette.accentCyan.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                .clickable {
                    beep()
                    onClick()
                }
                .padding(horizontal = 14.dp, vertical = if (isCompact) 10.dp else 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = NumberFormatter.formatKm(odometerKm, usePersianDigits),
                fontSize = if (isCompact) 19.sp else 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.accentCyan
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, tint = palette.accentCyan, modifier = Modifier.size(18.dp))
                Text("تغییر", color = palette.accentCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(palette.statusOkTint)
                .padding(horizontal = 12.dp, vertical = if (isCompact) 7.dp else 9.dp)
        ) {
            Text(
                text = "تعویض بعدی روی پنل: ${NumberFormatter.formatKm(nextDueKm, usePersianDigits)}",
                fontSize = if (isCompact) 13.sp else 14.sp,
                fontWeight = FontWeight.Bold,
                color = palette.statusOk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DialogBottomButtons(
    confirmLabel: String,
    confirmEnabled: Boolean = true,
    btnHeight: androidx.compose.ui.unit.Dp = 48.dp,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = {
                beep()
                onDismiss()
            },
            modifier = Modifier
                .weight(1f)
                .height(btnHeight),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 8.dp)
        ) {
            Text("انصراف", style = MaterialTheme.typography.titleMedium, maxLines = 1)
        }
        Button(
            onClick = {
                beep()
                onConfirm()
            },
            enabled = confirmEnabled,
            modifier = Modifier
                .weight(1.6f)
                .height(btnHeight),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.accentCyan,
                contentColor = palette.buttonOnAccent
            )
        ) {
            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(19.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(confirmLabel, style = MaterialTheme.typography.titleMedium, maxLines = 1)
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
    val beep = LocalBeep.current
    var intervalKm by remember { mutableIntStateOf(service.activeIntervalKm) }
    var showKeypad by remember { mutableStateOf(false) }
    val stepSmall = if (service.standardIntervalKm >= 20_000) 2000 else 500
    val stepLarge = if (service.standardIntervalKm >= 20_000) 5000 else 1000

    if (showKeypad) {
        AutomotiveKeypadDialog(
            title = "بازه دلخواه ${service.title}",
            subtitle = "عدد پیش‌فرض استاندارد: ${NumberFormatter.formatKm(service.standardIntervalKm, usePersianDigits)}",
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
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val isShortScreen = maxHeight < 430.dp

            Surface(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxWidth(0.94f)
                    .heightIn(max = maxHeight * 0.94f)
                    .border(1.dp, palette.cardBorder, RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                color = palette.surface
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = if (isShortScreen) 8.dp else 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تنظیم بازه: ${service.title}",
                                fontSize = if (isShortScreen) 16.sp else 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (service.description.isNotEmpty() && !isShortScreen) {
                                Text(
                                    text = service.description,
                                    fontSize = 12.sp,
                                    color = palette.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.surfaceElevated)
                                .clickable {
                                    beep()
                                    onDismiss()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = palette.textSecondary)
                        }
                    }

                    HorizontalDivider(color = palette.cardBorder)

                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = if (isShortScreen) 8.dp else 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.background)
                                .border(1.dp, palette.cardBorder, RoundedCornerShape(14.dp))
                                .clickable {
                                    beep()
                                    showKeypad = true
                                }
                                .padding(if (isShortScreen) 10.dp else 14.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "بازه فعلی (برای تایپ عدد لمس کنید)",
                                    fontSize = 12.sp,
                                    color = palette.textSecondary
                                )
                                Text(
                                    text = NumberFormatter.formatKm(intervalKm, usePersianDigits),
                                    fontSize = if (isShortScreen) 22.sp else 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.accentCyan
                                )
                                if (!service.isCustom) {
                                    Text(
                                        text = "پیش‌فرض استاندارد کارخانه: ${NumberFormatter.formatKm(service.standardIntervalKm, usePersianDigits)}",
                                        fontSize = 12.sp,
                                        color = if (intervalKm == service.standardIntervalKm) palette.statusOk else palette.statusDueSoon
                                    )
                                }
                            }
                        }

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

                        if (!service.isCustom) {
                            OutlinedButton(
                                onClick = {
                                    beep()
                                    intervalKm = service.standardIntervalKm
                                    onResetToStandard()
                                },
                                enabled = intervalKm != service.standardIntervalKm || service.activeIntervalKm != service.standardIntervalKm,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "بازگشت این سرویس به پیش‌فرض (${NumberFormatter.formatKm(service.standardIntervalKm, usePersianDigits)})",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else if (onDeleteCustom != null) {
                            OutlinedButton(
                                onClick = {
                                    beep()
                                    onDeleteCustom()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.statusOverdue)
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("حذف این سرویس دلخواه", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    HorizontalDivider(color = palette.cardBorder)

                    DialogBottomButtons(
                        confirmLabel = "ذخیره تغییر",
                        btnHeight = if (isShortScreen) 44.dp else 50.dp,
                        onDismiss = onDismiss,
                        onConfirm = { onSaveInterval(intervalKm) }
                    )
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
    val beep = LocalBeep.current
    Box(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(palette.surfaceElevated)
            .border(1.dp, palette.cardBorder, RoundedCornerShape(11.dp))
            .clickable {
                beep()
                onClick()
            }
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
    val beep = LocalBeep.current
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
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val isShortScreen = maxHeight < 430.dp
            Surface(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(0.94f)
                    .heightIn(max = maxHeight * 0.94f)
                    .border(1.dp, palette.cardBorder, RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                color = palette.surface
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "افزودن سرویس دلخواه جدید",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.surfaceElevated)
                                .clickable {
                                    beep()
                                    onDismiss()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = palette.textSecondary)
                        }
                    }

                    HorizontalDivider(color = palette.cardBorder)

                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("نام سرویس (مثلاً: شستشوی انژکتور یا جلوبندی)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Text("دسته‌بندی:", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ServiceCategories.all.forEach { cat ->
                                FilterChip(
                                    selected = category == cat,
                                    onClick = {
                                        beep()
                                        category = cat
                                    },
                                    label = { Text(cat) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.background)
                                .border(1.dp, palette.accentCyan.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .clickable {
                                    beep()
                                    showKeypad = true
                                }
                                .padding(12.dp),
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
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) palette.accentCyan.copy(alpha = 0.22f) else palette.surfaceElevated)
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) palette.accentCyan else palette.cardBorder,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            beep()
                                            iconKey = key
                                        },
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
                            shape = RoundedCornerShape(12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("سرویس حیاتی (نمایش هشدار جدی‌تر)", style = MaterialTheme.typography.bodyLarge)
                            Switch(
                                checked = isCritical,
                                onCheckedChange = {
                                    beep()
                                    isCritical = it
                                }
                            )
                        }
                    }

                    HorizontalDivider(color = palette.cardBorder)

                    DialogBottomButtons(
                        confirmLabel = "افزودن سرویس",
                        confirmEnabled = title.isNotBlank(),
                        btnHeight = if (isShortScreen) 44.dp else 48.dp,
                        onDismiss = onDismiss,
                        onConfirm = {
                            if (title.isNotBlank()) {
                                onConfirm(title, category, intervalKm, iconKey, description, isCritical)
                            }
                        }
                    )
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
    val beep = LocalBeep.current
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
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val isShortScreen = maxHeight < 430.dp
            Surface(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(0.94f)
                    .heightIn(max = maxHeight * 0.94f)
                    .border(1.dp, palette.cardBorder, RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                color = palette.surface
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (existingVehicle == null) "افزودن خودروی جدید" else "ویرایش مشخصات خودرو",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.surfaceElevated)
                                .clickable {
                                    beep()
                                    onDismiss()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = palette.textSecondary)
                        }
                    }

                    HorizontalDivider(color = palette.cardBorder)

                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("نام خودرو (مثلاً: پژو ۲۰۶ تیپ ۵)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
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
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = plate,
                                onValueChange = { plate = it },
                                label = { Text("پلاک / کد (اختیاری)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.background)
                                .border(1.dp, palette.accentCyan.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .clickable {
                                    beep()
                                    showKeypad = true
                                }
                                .padding(12.dp),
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
                                text = "انتخاب تیپ خودرو (تنظیم خودکار پیش‌فرض‌ها):",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.textSecondary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                DefaultServicesCatalog.carPresets.forEach { preset ->
                                    FilterChip(
                                        selected = presetId == preset.id,
                                        onClick = {
                                            beep()
                                            presetId = preset.id
                                            if (name.isBlank()) name = preset.titleFa.substringBefore(" (")
                                        },
                                        label = { Text(preset.titleFa, style = MaterialTheme.typography.labelMedium) }
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = palette.cardBorder)

                    DialogBottomButtons(
                        confirmLabel = "ذخیره خودرو",
                        btnHeight = if (isShortScreen) 44.dp else 48.dp,
                        onDismiss = onDismiss,
                        onConfirm = { onSave(name.ifBlank { "خودروی من" }, presetId, plate, year, odometer) }
                    )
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
    val beep = LocalBeep.current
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
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val isShortScreen = maxHeight < 430.dp
            Surface(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(0.94f)
                    .heightIn(max = maxHeight * 0.94f)
                    .border(1.dp, palette.cardBorder, RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                color = palette.surface
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تاریخ سررسید: ${reminder.title}",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.surfaceElevated)
                                .clickable {
                                    beep()
                                    onDismiss()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = palette.textSecondary)
                        }
                    }

                    HorizontalDivider(color = palette.cardBorder)

                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    beep()
                                    val d = JalaliCalendar.fromMillis(JalaliCalendar.addMonths(System.currentTimeMillis(), 6))
                                    jYear = d.year; jMonth = d.month; jDay = d.day
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("۶ ماه آینده") }
                            OutlinedButton(
                                onClick = {
                                    beep()
                                    val d = JalaliCalendar.fromMillis(JalaliCalendar.addMonths(System.currentTimeMillis(), 12))
                                    jYear = d.year; jMonth = d.month; jDay = d.day
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("۱ سال آینده") }
                        }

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
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    HorizontalDivider(color = palette.cardBorder)

                    DialogBottomButtons(
                        confirmLabel = "ذخیره تاریخ",
                        btnHeight = if (isShortScreen) 44.dp else 48.dp,
                        onDismiss = onDismiss,
                        onConfirm = {
                            val millis = JalaliCalendar.toMillis(jYear, jMonth, jDay)
                            onSave(reminder.copy(expiryMillis = millis, note = note.trim()))
                        }
                    )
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
    val beep = LocalBeep.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.background)
            .border(1.dp, palette.cardBorder, RoundedCornerShape(12.dp))
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(palette.surfaceElevated)
                .clickable {
                    beep()
                    onPlus()
                },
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
                .height(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(palette.surfaceElevated)
                .clickable {
                    beep()
                    onMinus()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Remove, contentDescription = "کاهش", tint = palette.textPrimary)
        }
    }
}
