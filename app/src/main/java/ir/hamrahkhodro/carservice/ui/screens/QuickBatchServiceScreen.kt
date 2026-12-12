package ir.hamrahkhodro.carservice.ui.screens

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import ir.hamrahkhodro.carservice.domain.NumberFormatter
import ir.hamrahkhodro.carservice.ui.MainUiState
import ir.hamrahkhodro.carservice.ui.components.AutomotiveKeypadDialog
import ir.hamrahkhodro.carservice.ui.components.ServiceIcons
import ir.hamrahkhodro.carservice.ui.sound.LocalBeep
import ir.hamrahkhodro.carservice.ui.theme.LocalCockpitPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickBatchServiceScreen(
    uiState: MainUiState,
    onSubmitBatch: (serviceIds: List<Long>, odometerKm: Int, totalCostToman: Long, note: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    val usePersianDigits = uiState.settings.usePersianDigits
    val vehicleOdometer = uiState.activeVehicle?.currentOdometerKm ?: 0

    var selectedOdometer by remember(vehicleOdometer) { mutableIntStateOf(vehicleOdometer) }
    var showKeypad by remember { mutableStateOf(false) }
    var costText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    val selectedIds = remember { mutableStateListOf<Long>() }

    if (showKeypad) {
        AutomotiveKeypadDialog(
            title = "کیلومتر انجام سرویس‌ها",
            initialValue = selectedOdometer,
            usePersianDigits = usePersianDigits,
            onDismiss = { showKeypad = false },
            onConfirm = {
                selectedOdometer = it
                showKeypad = false
            }
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isCompactWidth = maxWidth < 520.dp
        val cols = when {
            maxWidth >= 900.dp -> 3
            maxWidth >= 500.dp -> 2
            else -> 1
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(cols),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Full-width adaptive control header inside grid so small screens never get squeezed!
                item(span = { GridItemSpan(cols) }) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, palette.cardBorder, RoundedCornerShape(18.dp)),
                        shape = RoundedCornerShape(18.dp),
                        color = palette.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (isCompactWidth) {
                                BatchOdometerSelector(
                                    selectedOdometer = selectedOdometer,
                                    usePersianDigits = usePersianDigits,
                                    onClick = { showKeypad = true },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = costText,
                                        onValueChange = { costText = it },
                                        label = { Text("هزینه کل (تومان)", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    OutlinedTextField(
                                        value = noteText,
                                        onValueChange = { noteText = it },
                                        label = { Text("برند / یادداشت", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    BatchOdometerSelector(
                                        selectedOdometer = selectedOdometer,
                                        usePersianDigits = usePersianDigits,
                                        onClick = { showKeypad = true },
                                        modifier = Modifier.weight(1.2f)
                                    )
                                    OutlinedTextField(
                                        value = costText,
                                        onValueChange = { costText = it },
                                        label = { Text("هزینه کل (تومان)", maxLines = 1) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    OutlinedTextField(
                                        value = noteText,
                                        onValueChange = { noteText = it },
                                        label = { Text("برند / یادداشت (اختیاری)", maxLines = 1) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1.2f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                }
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        beep()
                                        val oilKeys = setOf("engine_oil", "oil_filter", "air_filter", "cabin_filter")
                                        selectedIds.clear()
                                        uiState.services.filter { it.key in oilKeys }.forEach { selectedIds.add(it.id) }
                                    },
                                    modifier = Modifier.height(44.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp)
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("انتخاب پکیج تعویض روغن", fontSize = 13.sp, maxLines = 1)
                                }

                                if (selectedIds.isNotEmpty()) {
                                    OutlinedButton(
                                        onClick = { beep(); selectedIds.clear() },
                                        modifier = Modifier.height(44.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp)
                                    ) {
                                        Text(
                                            "پاک کردن (${NumberFormatter.formatNumber(selectedIds.size, usePersianDigits)})",
                                            fontSize = 13.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                items(uiState.services, key = { it.id }) { service ->
                    val isSelected = service.id in selectedIds
                    val nextKm = selectedOdometer + service.activeIntervalKm
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) palette.accentCyan.copy(alpha = 0.16f) else palette.surface)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) palette.accentCyan else palette.cardBorder,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                beep()
                                if (isSelected) selectedIds.remove(service.id) else selectedIds.add(service.id)
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isSelected) palette.accentCyan else palette.textSecondary,
                            modifier = Modifier.size(26.dp)
                        )
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.surfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = ServiceIcons.iconFor(service.iconKey),
                                contentDescription = null,
                                tint = if (isSelected) palette.accentCyan else palette.textPrimary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = service.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isSelected) {
                                    "بعدی: ${NumberFormatter.formatKm(nextKm, usePersianDigits)}"
                                } else {
                                    "هر ${NumberFormatter.formatKm(service.activeIntervalKm, usePersianDigits)}"
                                },
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) palette.statusOk else palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Sticky Submit Bar at bottom (always visible, never clips!)
            Button(
                onClick = {
                    beep()
                    val ids = selectedIds.toList()
                    val cost = NumberFormatter.parseLongOrNull(costText) ?: 0L
                    onSubmitBatch(ids, selectedOdometer, cost, noteText)
                    selectedIds.clear()
                    costText = ""
                    noteText = ""
                },
                enabled = selectedIds.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accentCyan,
                    contentColor = palette.buttonOnAccent,
                    disabledContainerColor = palette.surface,
                    disabledContentColor = palette.textSecondary
                )
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (selectedIds.isEmpty()) {
                        "سرویس‌های انجام‌شده را انتخاب کنید"
                    } else {
                        "ثبت همزمان ${NumberFormatter.formatNumber(selectedIds.size, usePersianDigits)} سرویس"
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BatchOdometerSelector(
    selectedOdometer: Int,
    usePersianDigits: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    Row(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.background)
            .border(1.5.dp, palette.accentCyan.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .clickable { beep(); onClick() }
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "کیلومتر انجام سرویس",
                fontSize = 12.sp,
                color = palette.textSecondary,
                maxLines = 1
            )
            Text(
                text = NumberFormatter.formatKm(selectedOdometer, usePersianDigits),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = palette.accentCyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(Icons.Rounded.Edit, contentDescription = null, tint = palette.accentCyan)
    }
}
