package ir.hamrahkhodro.carservice.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.hamrahkhodro.carservice.domain.NumberFormatter
import ir.hamrahkhodro.carservice.domain.ServiceEvaluation
import ir.hamrahkhodro.carservice.domain.ServiceHealthStatus
import ir.hamrahkhodro.carservice.ui.sound.LocalBeep
import ir.hamrahkhodro.carservice.ui.theme.LocalCockpitPalette
import kotlin.math.abs

@Composable
fun ServiceStatusCard(
    evaluation: ServiceEvaluation,
    usePersianDigits: Boolean,
    onRecordService: () -> Unit,
    onEditInterval: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    val item = evaluation.item

    val (statusColor, statusTint) = when (evaluation.status) {
        ServiceHealthStatus.OVERDUE -> palette.statusOverdue to palette.statusOverdueTint
        ServiceHealthStatus.DUE_SOON -> palette.statusDueSoon to palette.statusDueSoonTint
        ServiceHealthStatus.OK -> palette.statusOk to palette.statusOkTint
        ServiceHealthStatus.NOT_RECORDED -> palette.statusNeutral to palette.statusNeutralTint
    }

    val borderColor = when (evaluation.status) {
        ServiceHealthStatus.OVERDUE -> palette.statusOverdue.copy(alpha = 0.7f)
        ServiceHealthStatus.DUE_SOON -> palette.statusDueSoon.copy(alpha = 0.65f)
        else -> palette.cardBorder
    }

    Surface(
        modifier = modifier
            .border(1.5.dp, borderColor, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp)),
        color = palette.surface,
        shape = RoundedCornerShape(18.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isCompactWidth = maxWidth < 305.dp
            val isUltraShort = maxHeight < 185.dp
            val isCompactHeight = maxHeight < 225.dp

            val cardPad = when {
                isUltraShort -> 9.dp
                isCompactWidth || isCompactHeight -> 12.dp
                else -> 16.dp
            }
            val iconBoxSize = when {
                isUltraShort -> 32.dp
                isCompactHeight -> 36.dp
                else -> 44.dp
            }
            val btnHeight = when {
                isUltraShort -> 36.dp
                isCompactHeight -> 42.dp
                else -> 48.dp
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(cardPad),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row: Icon + Title + Status Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(iconBoxSize)
                                .clip(RoundedCornerShape(10.dp))
                                .background(statusTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = ServiceIcons.iconFor(item.iconKey),
                                contentDescription = item.title,
                                tint = statusColor,
                                modifier = Modifier.size(if (isUltraShort) 19.dp else 24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                fontSize = if (isUltraShort || isCompactWidth) 14.sp else 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!isUltraShort) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = item.category,
                                        fontSize = 11.sp,
                                        color = palette.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (evaluation.isCustomInterval) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(palette.accentCyan.copy(alpha = 0.16f))
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "سفارشی",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.accentCyan,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(statusTint)
                            .border(1.dp, statusColor.copy(alpha = 0.5f), RoundedCornerShape(50))
                            .padding(horizontal = if (isUltraShort || isCompactWidth) 7.dp else 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = evaluation.status.labelFa,
                            fontSize = if (isUltraShort || isCompactWidth) 10.sp else 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusColor,
                            maxLines = 1
                        )
                    }
                }

                // Middle: Glanceable Km Readout + Progress Bar
                if (evaluation.nextDueKm != null && evaluation.remainingKm != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(if (isUltraShort) 3.dp else 5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "تعویض بعدی",
                                    fontSize = if (isUltraShort) 10.sp else 12.sp,
                                    color = palette.textSecondary,
                                    maxLines = 1
                                )
                                Text(
                                    text = NumberFormatter.formatNumber(evaluation.nextDueKm, usePersianDigits),
                                    fontSize = when {
                                        isUltraShort -> 18.sp
                                        isCompactWidth || isCompactHeight -> 21.sp
                                        else -> 25.sp
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.End
                            ) {
                                val rem = evaluation.remainingKm
                                Text(
                                    text = if (rem <= 0) "تأخیر" else "باقی‌مانده",
                                    fontSize = if (isUltraShort) 10.sp else 12.sp,
                                    color = palette.textSecondary,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (rem <= 0) {
                                        "${NumberFormatter.formatNumber(abs(rem), usePersianDigits)} ک‌م گذشته"
                                    } else {
                                        "${NumberFormatter.formatNumber(rem, usePersianDigits)} ک‌م"
                                    },
                                    fontSize = when {
                                        isUltraShort -> 13.sp
                                        isCompactWidth || isCompactHeight -> 15.sp
                                        else -> 17.sp
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    color = statusColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Progress Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isUltraShort) 6.dp else 9.dp)
                                .clip(CircleShape)
                                .background(palette.surfaceElevated)
                        ) {
                            val fillFraction = if (evaluation.status == ServiceHealthStatus.OVERDUE) {
                                1f
                            } else {
                                evaluation.progressRemaining.coerceIn(0.04f, 1f)
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fillFraction)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(statusColor)
                            )
                        }

                        if (!isUltraShort) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "قبلی: ${NumberFormatter.formatNumber(item.lastServiceKm ?: 0, usePersianDigits)}",
                                    fontSize = 11.sp,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "دوره: ${NumberFormatter.formatNumber(item.activeIntervalKm, usePersianDigits)} ک‌م",
                                    fontSize = 11.sp,
                                    color = palette.textSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                } else {
                    // Not Recorded State
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.surfaceElevated)
                            .padding(horizontal = 10.dp, vertical = if (isUltraShort) 6.dp else 10.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "هنوز سابقه سرویس ثبت نشده",
                                fontSize = if (isUltraShort || isCompactWidth) 13.sp else 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "استاندارد: هر ${NumberFormatter.formatKm(item.activeIntervalKm, usePersianDigits)}",
                                fontSize = if (isUltraShort) 11.sp else 13.sp,
                                color = palette.accentCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Bottom Action Buttons (Always visible!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = { beep(); onRecordService() },
                        modifier = Modifier
                            .weight(1.3f)
                            .height(btnHeight),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (evaluation.status == ServiceHealthStatus.OVERDUE) {
                                palette.statusOverdue
                            } else {
                                palette.accentCyan
                            },
                            contentColor = if (evaluation.status == ServiceHealthStatus.OVERDUE) {
                                Color.White
                            } else {
                                palette.buttonOnAccent
                            }
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddCircleOutline,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isCompactWidth || isUltraShort) "ثبت سرویس" else if (item.lastServiceKm == null) "ثبت سرویس" else "ثبت تعویض",
                            fontSize = if (isUltraShort || isCompactWidth) 12.sp else 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = { beep(); onEditInterval() },
                        modifier = Modifier
                            .weight(1f)
                            .height(btnHeight),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = palette.textPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isCompactWidth || isUltraShort) "بازه" else "تنظیم بازه",
                            fontSize = if (isUltraShort || isCompactWidth) 12.sp else 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
