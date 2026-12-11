package ir.hamrahkhodro.carservice.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ir.hamrahkhodro.carservice.domain.NumberFormatter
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
        Surface(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(0.92f)
                .border(1.dp, palette.cardBorder, RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            color = palette.surface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.textPrimary
                        )
                        if (subtitle.isNotEmpty()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surfaceElevated)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "بستن",
                            tint = palette.textSecondary
                        )
                    }
                }

                // Giant digital readout
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.background)
                        .border(1.5.dp, palette.accentCyan.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = NumberFormatter.formatNumber(currentNumber, usePersianDigits),
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.accentCyan,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = unitLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                }

                // Quick Add Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickAddSteps.forEach { step ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.surfaceElevated)
                                .border(1.dp, palette.cardBorder, RoundedCornerShape(10.dp))
                                .clickable {
                                    val next = (currentNumber + step).coerceIn(minValue, maxValue)
                                    rawDigits = next.toString()
                                }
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

                // Numeric Keypad Grid (forced LTR so 1-2-3 order is standard)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val rows = listOf(
                            listOf("1", "2", "3"),
                            listOf("4", "5", "6"),
                            listOf("7", "8", "9"),
                            listOf("CLEAR", "0", "BACK")
                        )
                        rows.forEach { rowKeys ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowKeys.forEach { key ->
                                    KeypadButton(
                                        key = key,
                                        usePersianDigits = usePersianDigits,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp),
                                        onClick = {
                                            when (key) {
                                                "CLEAR" -> rawDigits = ""
                                                "BACK" -> if (rawDigits.isNotEmpty()) {
                                                    rawDigits = rawDigits.dropLast(1)
                                                }
                                                else -> {
                                                    if (rawDigits.length < 7) {
                                                        val candidate = (rawDigits + key).toIntOrNull() ?: 0
                                                        if (candidate <= maxValue) {
                                                            rawDigits = if (rawDigits == "0") key else rawDigits + key
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Confirm & Cancel
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("انصراف", style = MaterialTheme.typography.titleMedium)
                    }
                    Button(
                        onClick = { onConfirm(currentNumber.coerceIn(minValue, maxValue)) },
                        modifier = Modifier
                            .weight(1.6f)
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentCyan,
                            contentColor = palette.buttonOnAccent
                        )
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.padding(4.dp))
                        Text("تأیید و ثبت", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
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
    val bgColor = when (key) {
        "CLEAR" -> palette.statusOverdueTint
        "BACK" -> palette.statusDueSoonTint
        else -> palette.surfaceElevated
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, palette.cardBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        when (key) {
            "BACK" -> Icon(
                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "حذف",
                tint = palette.statusDueSoon,
                modifier = Modifier.size(24.dp)
            )
            "CLEAR" -> Text(
                text = "پاک",
                style = MaterialTheme.typography.titleMedium,
                color = palette.statusOverdue
            )
            else -> Text(
                text = NumberFormatter.formatDigits(key, usePersianDigits),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )
        }
    }
}
