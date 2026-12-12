package ir.hamrahkhodro.carservice.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ir.hamrahkhodro.carservice.domain.NumberFormatter
import ir.hamrahkhodro.carservice.ui.sound.LocalBeep
import ir.hamrahkhodro.carservice.ui.theme.LocalCockpitPalette

@Composable
fun AutomotiveKeypadDialog(
    title: String,
    subtitle: String = "",
    initialValue: Int,
    unitLabel: String = "کیلومتر",
    usePersianDigits: Boolean = true,
    minValue: Int = 0,
    maxValue: Int = 2_000_000,
    quickAddSteps: List<Int> = listOf(100, 500, 1000, 5000),
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val palette = LocalCockpitPalette.current
    var rawDigits by remember {
        mutableStateOf(if (initialValue > 0) initialValue.toString() else "")
    }
    val currentNumber = (rawDigits.toIntOrNull() ?: 0).coerceAtMost(maxValue)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val isLandscapeLayout = maxWidth >= 560.dp
            val isShortScreen = maxHeight < 430.dp

            Surface(
                modifier = Modifier
                    .widthIn(max = if (isLandscapeLayout) 740.dp else 460.dp)
                    .fillMaxWidth(0.94f)
                    .heightIn(max = maxHeight * 0.94f)
                    .border(1.dp, palette.cardBorder, RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                color = palette.surface
            ) {
                if (isLandscapeLayout) {
                    // Two-column automotive landscape keypad: zero scrolling needed!
                    Column(
                        modifier = Modifier.padding(if (isShortScreen) 12.dp else 18.dp),
                        verticalArrangement = Arrangement.spacedBy(if (isShortScreen) 8.dp else 12.dp)
                    ) {
                        KeypadHeader(title = title, subtitle = subtitle, onDismiss = onDismiss)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Right side (in RTL): Readout + Quick Add + Action Buttons
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(if (isShortScreen) 8.dp else 12.dp)
                            ) {
                                KeypadReadoutBox(
                                    currentNumber = currentNumber,
                                    unitLabel = unitLabel,
                                    usePersianDigits = usePersianDigits,
                                    isCompact = isShortScreen
                                )

                                QuickAddChipsRow(
                                    quickAddSteps = quickAddSteps,
                                    usePersianDigits = usePersianDigits,
                                    onStepClick = { step ->
                                        val next = (currentNumber + step).coerceIn(minValue, maxValue)
                                        rawDigits = next.toString()
                                    }
                                )

                                KeypadConfirmRow(
                                    btnHeight = if (isShortScreen) 44.dp else 52.dp,
                                    onDismiss = onDismiss,
                                    onConfirm = { onConfirm(currentNumber.coerceIn(minValue, maxValue)) }
                                )
                            }

                            // Left side (in RTL): Numeric Keypad Grid
                            NumericKeypadGrid(
                                keyHeight = if (isShortScreen) 46.dp else 54.dp,
                                usePersianDigits = usePersianDigits,
                                onKeyPress = { key ->
                                    when (key) {
                                        "CLEAR" -> rawDigits = ""
                                        "BACK" -> if (rawDigits.isNotEmpty()) rawDigits = rawDigits.dropLast(1)
                                        else -> if (rawDigits.length < 7) {
                                            val candidate = (rawDigits + key).toIntOrNull() ?: 0
                                            if (candidate <= maxValue) {
                                                rawDigits = if (rawDigits == "0") key else rawDigits + key
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1.05f)
                            )
                        }
                    }
                } else {
                    // Portrait layout: scrollable content + pinned confirm buttons at bottom
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KeypadHeader(title = title, subtitle = subtitle, onDismiss = onDismiss)

                        Column(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            KeypadReadoutBox(
                                currentNumber = currentNumber,
                                unitLabel = unitLabel,
                                usePersianDigits = usePersianDigits,
                                isCompact = false
                            )

                            QuickAddChipsRow(
                                quickAddSteps = quickAddSteps,
                                usePersianDigits = usePersianDigits,
                                onStepClick = { step ->
                                    val next = (currentNumber + step).coerceIn(minValue, maxValue)
                                    rawDigits = next.toString()
                                }
                            )

                            NumericKeypadGrid(
                                keyHeight = 48.dp,
                                usePersianDigits = usePersianDigits,
                                onKeyPress = { key ->
                                    when (key) {
                                        "CLEAR" -> rawDigits = ""
                                        "BACK" -> if (rawDigits.isNotEmpty()) rawDigits = rawDigits.dropLast(1)
                                        else -> if (rawDigits.length < 7) {
                                            val candidate = (rawDigits + key).toIntOrNull() ?: 0
                                            if (candidate <= maxValue) {
                                                rawDigits = if (rawDigits == "0") key else rawDigits + key
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        KeypadConfirmRow(
                            btnHeight = 50.dp,
                            onDismiss = onDismiss,
                            onConfirm = { onConfirm(currentNumber.coerceIn(minValue, maxValue)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadHeader(
    title: String,
    subtitle: String,
    onDismiss: () -> Unit
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    maxLines = 1,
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
                .clickable { beep(); onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "بستن",
                tint = palette.textSecondary
            )
        }
    }
}

@Composable
private fun KeypadReadoutBox(
    currentNumber: Int,
    unitLabel: String,
    usePersianDigits: Boolean,
    isCompact: Boolean
) {
    val palette = LocalCockpitPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.background)
            .border(1.5.dp, palette.accentCyan.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = if (isCompact) 10.dp else 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = NumberFormatter.formatNumber(currentNumber, usePersianDigits),
                fontSize = if (isCompact) 28.sp else 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.accentCyan,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = unitLabel,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textSecondary,
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }
    }
}

@Composable
private fun QuickAddChipsRow(
    quickAddSteps: List<Int>,
    usePersianDigits: Boolean,
    onStepClick: (Int) -> Unit
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        quickAddSteps.forEach { step ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.surfaceElevated)
                    .border(1.dp, palette.cardBorder, RoundedCornerShape(10.dp))
                    .clickable { beep(); onStepClick(step) }
                    .padding(horizontal = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+${NumberFormatter.formatNumber(step, usePersianDigits)}",
                    fontSize = 12.sp,
                    color = palette.accentCyan,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun NumericKeypadGrid(
    keyHeight: Dp,
    usePersianDigits: Boolean,
    onKeyPress: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("CLEAR", "0", "BACK")
            )
            rows.forEach { rowKeys ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowKeys.forEach { key ->
                        KeypadButton(
                            key = key,
                            usePersianDigits = usePersianDigits,
                            modifier = Modifier
                                .weight(1f)
                                .height(keyHeight),
                            onClick = { onKeyPress(key) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadConfirmRow(
    btnHeight: Dp,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = { beep(); onDismiss() },
            modifier = Modifier
                .weight(1f)
                .height(btnHeight),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 8.dp)
        ) {
            Text("انصراف", style = MaterialTheme.typography.titleMedium, maxLines = 1)
        }
        Button(
            onClick = { beep(); onConfirm() },
            modifier = Modifier
                .weight(1.5f)
                .height(btnHeight),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.accentCyan,
                contentColor = palette.buttonOnAccent
            )
        ) {
            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("تأیید و ثبت", style = MaterialTheme.typography.titleMedium, maxLines = 1)
        }
    }
}

@Composable
private fun KeypadButton(
    key: String,
    usePersianDigits: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    val bgColor = when (key) {
        "CLEAR" -> palette.statusOverdueTint
        "BACK" -> palette.statusDueSoonTint
        else -> palette.surfaceElevated
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(1.dp, palette.cardBorder, RoundedCornerShape(12.dp))
            .clickable { beep(); onClick() },
        contentAlignment = Alignment.Center
    ) {
        when (key) {
            "BACK" -> Icon(
                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "حذف",
                tint = palette.statusDueSoon,
                modifier = Modifier.size(22.dp)
            )
            "CLEAR" -> Text(
                text = "پاک",
                style = MaterialTheme.typography.titleMedium,
                color = palette.statusOverdue
            )
            else -> Text(
                text = NumberFormatter.formatDigits(key, usePersianDigits),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )
        }
    }
}
