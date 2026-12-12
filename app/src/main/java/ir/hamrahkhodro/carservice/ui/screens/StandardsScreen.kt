package ir.hamrahkhodro.carservice.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.hamrahkhodro.carservice.data.defaults.ServiceCategories
import ir.hamrahkhodro.carservice.data.model.ServiceItem
import ir.hamrahkhodro.carservice.domain.NumberFormatter
import ir.hamrahkhodro.carservice.ui.MainUiState
import ir.hamrahkhodro.carservice.ui.components.PagingFooterBar
import ir.hamrahkhodro.carservice.ui.components.ServiceIcons
import ir.hamrahkhodro.carservice.ui.sound.LocalBeep
import ir.hamrahkhodro.carservice.ui.theme.LocalCockpitPalette
import kotlinx.coroutines.launch
import kotlin.math.ceil

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun StandardsScreen(
    uiState: MainUiState,
    onUpdateInterval: (serviceId: Long, newIntervalKm: Int) -> Unit,
    onResetSingleToStandard: (serviceId: Long) -> Unit,
    onResetAllToStandard: () -> Unit,
    onOpenIntervalDialog: (ServiceItem) -> Unit,
    onOpenAddCustomService: () -> Unit,
    onDeleteCustomService: (ServiceItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    val usePersianDigits = uiState.settings.usePersianDigits
    val coroutineScope = rememberCoroutineScope()

    var selectedCategory by remember { mutableStateOf("همه") }
    var showResetAllConfirm by remember { mutableStateOf(false) }

    val categories = remember { listOf("همه") + ServiceCategories.all }
    val filteredServices = remember(uiState.services, selectedCategory) {
        if (selectedCategory == "همه") uiState.services else uiState.services.filter { it.category == selectedCategory }
    }

    val customizedCount = uiState.services.count { !it.isCustom && it.activeIntervalKm != it.standardIntervalKm }

    if (showResetAllConfirm) {
        AlertDialog(
            onDismissRequest = { showResetAllConfirm = false },
            title = { Text("بازنشانی همه به استاندارد") },
            text = {
                Text(
                    "آیا مطمئن هستید که می‌خواهید بازه کیلومتر تمام سرویس‌های خودرو را به مقادیر استاندارد کارخانه برگردانید؟",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        beep()
                        onResetAllToStandard()
                        showResetAllConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentCyan, contentColor = palette.buttonOnAccent)
                ) {
                    Text("بله، بازنشانی شود")
                }
            },
            dismissButton = {
                TextButton(onClick = { beep(); showResetAllConfirm = false }) {
                    Text("انصراف")
                }
            }
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isShortScreen = maxHeight < 460.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(if (isShortScreen) 6.dp else 10.dp)
        ) {
            // Single-row LazyRow for Categories + Add Custom + Reset All so cards always have maximum vertical space!
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(categories) { cat ->
                    CategoryFilterChip(
                        title = cat,
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat }
                    )
                }

                item {
                    Button(
                        onClick = { beep(); onOpenAddCustomService() },
                        modifier = Modifier.height(38.dp),
                        shape = RoundedCornerShape(11.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentCyan,
                            contentColor = palette.buttonOnAccent
                        )
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("سرویس دلخواه", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }

                if (customizedCount > 0) {
                    item {
                        OutlinedButton(
                            onClick = { beep(); showResetAllConfirm = true },
                            modifier = Modifier.height(38.dp),
                            shape = RoundedCornerShape(11.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "بازنشانی همه (${NumberFormatter.formatNumber(customizedCount, usePersianDigits)})",
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Paged Standards Grid
            BoxWithConstraints(modifier = Modifier.weight(1f)) {
                val pagerAvailableHeight = maxHeight - 64.dp
                val columns = when {
                    maxWidth >= 900.dp -> 3
                    maxWidth >= 520.dp -> 2
                    else -> 1
                }
                val rows = when {
                    pagerAvailableHeight >= 410.dp -> 2
                    else -> 1
                }
                val cardsPerPage = (columns * rows).coerceAtLeast(1)
                val pageCount = ceil(filteredServices.size / cardsPerPage.toDouble()).toInt().coerceAtLeast(1)
                val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })

                LaunchedEffect(selectedCategory, pageCount) {
                    if (pagerState.currentPage >= pageCount) {
                        pagerState.scrollToPage(0)
                    }
                }

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        pageSpacing = 10.dp
                    ) { pageIndex ->
                        val startIdx = pageIndex * cardsPerPage
                        val pageItems = filteredServices.subList(
                            startIdx,
                            (startIdx + cardsPerPage).coerceAtMost(filteredServices.size)
                        )

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (r in 0 until rows) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    for (c in 0 until columns) {
                                        val idx = r * columns + c
                                        if (idx < pageItems.size) {
                                            val item = pageItems[idx]
                                            StandardIntervalCard(
                                                service = item,
                                                usePersianDigits = usePersianDigits,
                                                onStepChange = { delta ->
                                                    val next = (item.activeIntervalKm + delta).coerceIn(500, 300_000)
                                                    onUpdateInterval(item.id, next)
                                                },
                                                onOpenKeypad = { onOpenIntervalDialog(item) },
                                                onResetSingle = { onResetSingleToStandard(item.id) },
                                                onDeleteCustom = { onDeleteCustomService(item) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    PagingFooterBar(
                        currentPage = pagerState.currentPage,
                        pageCount = pageCount,
                        usePersianDigits = usePersianDigits,
                        onPrevious = {
                            if (pagerState.currentPage > 0) {
                                coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                            }
                        },
                        onNext = {
                            if (pagerState.currentPage < pageCount - 1) {
                                coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            }
                        },
                        onSelectPage = { target ->
                            coroutineScope.launch { pagerState.animateScrollToPage(target) }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterChip(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    Box(
        modifier = Modifier
            .height(38.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) palette.accentCyan.copy(alpha = 0.22f) else palette.surface)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) palette.accentCyan else palette.cardBorder,
                shape = RoundedCornerShape(11.dp)
            )
            .clickable { beep(); onClick() }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) palette.accentCyan else palette.textSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun StandardIntervalCard(
    service: ServiceItem,
    usePersianDigits: Boolean,
    onStepChange: (deltaKm: Int) -> Unit,
    onOpenKeypad: () -> Unit,
    onResetSingle: () -> Unit,
    onDeleteCustom: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    val isModified = !service.isCustom && service.activeIntervalKm != service.standardIntervalKm
    val step = if (service.standardIntervalKm >= 20_000) 2000 else 500

    Surface(
        modifier = modifier
            .border(
                width = if (isModified) 1.5.dp else 1.dp,
                color = if (isModified) palette.accentCyan.copy(alpha = 0.7f) else palette.cardBorder,
                shape = RoundedCornerShape(18.dp)
            ),
        shape = RoundedCornerShape(18.dp),
        color = palette.surface
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isUltraShort = maxHeight < 175.dp
            val isCompactHeight = maxHeight < 205.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (isUltraShort) 7.dp else if (isCompactHeight) 10.dp else 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isUltraShort) 30.dp else 38.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(palette.surfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = ServiceIcons.iconFor(service.iconKey),
                            contentDescription = null,
                            tint = palette.accentCyan,
                            modifier = Modifier.size(if (isUltraShort) 17.dp else 22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = service.title,
                            fontSize = if (isUltraShort) 13.sp else 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (service.isCustom) {
                                "سرویس دلخواه"
                            } else {
                                "استاندارد: ${NumberFormatter.formatKm(service.standardIntervalKm, usePersianDigits)}"
                            },
                            fontSize = if (isUltraShort) 11.sp else 12.sp,
                            color = if (isModified) palette.statusDueSoon else palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Stepper Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val stepperSize = if (isUltraShort) 34.dp else 42.dp
                    Box(
                        modifier = Modifier
                            .size(stepperSize)
                            .clip(RoundedCornerShape(9.dp))
                            .background(palette.surfaceElevated)
                            .border(1.dp, palette.cardBorder, RoundedCornerShape(9.dp))
                            .clickable { beep(); onStepChange(-step) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "کاهش", tint = palette.textPrimary, modifier = Modifier.size(17.dp))
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(if (isUltraShort) 34.dp else 44.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(palette.background)
                            .border(1.dp, palette.accentCyan.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
                            .clickable { beep(); onOpenKeypad() }
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = NumberFormatter.formatKm(service.activeIntervalKm, usePersianDigits),
                                fontSize = if (isUltraShort) 12.sp else 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.accentCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = palette.textSecondary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(stepperSize)
                            .clip(RoundedCornerShape(9.dp))
                            .background(palette.surfaceElevated)
                            .border(1.dp, palette.cardBorder, RoundedCornerShape(9.dp))
                            .clickable { beep(); onStepChange(+step) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "افزایش", tint = palette.accentCyan, modifier = Modifier.size(17.dp))
                    }
                }

                if (!service.isCustom) {
                    OutlinedButton(
                        onClick = { beep(); onResetSingle() },
                        enabled = isModified,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isUltraShort) 32.dp else 40.dp),
                        shape = RoundedCornerShape(9.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isModified) {
                                "بازگشت به استاندارد (${NumberFormatter.formatNumber(service.standardIntervalKm, usePersianDigits)})"
                            } else {
                                "تنظیم روی استاندارد"
                            },
                            fontSize = if (isUltraShort) 11.sp else 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = { beep(); onDeleteCustom() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isUltraShort) 32.dp else 40.dp),
                        shape = RoundedCornerShape(9.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.statusOverdue)
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("حذف سرویس دلخواه", fontSize = if (isUltraShort) 11.sp else 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
    }
}
