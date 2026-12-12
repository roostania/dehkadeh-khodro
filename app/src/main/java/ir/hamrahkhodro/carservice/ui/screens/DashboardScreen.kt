package ir.hamrahkhodro.carservice.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import ir.hamrahkhodro.carservice.data.model.ServiceItem
import ir.hamrahkhodro.carservice.domain.NumberFormatter
import ir.hamrahkhodro.carservice.domain.ServiceEvaluation
import ir.hamrahkhodro.carservice.domain.ServiceHealthStatus
import ir.hamrahkhodro.carservice.ui.DashboardFilter
import ir.hamrahkhodro.carservice.ui.MainUiState
import ir.hamrahkhodro.carservice.ui.components.PagingFooterBar
import ir.hamrahkhodro.carservice.ui.components.ServiceStatusCard
import ir.hamrahkhodro.carservice.ui.sound.LocalBeep
import ir.hamrahkhodro.carservice.ui.theme.LocalCockpitPalette
import kotlinx.coroutines.launch
import kotlin.math.ceil

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DashboardScreen(
    uiState: MainUiState,
    onRecordService: (ServiceItem) -> Unit,
    onEditInterval: (ServiceItem) -> Unit,
    onOpenQuickBatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    val usePersianDigits = uiState.settings.usePersianDigits
    var selectedFilter by remember { mutableStateOf(DashboardFilter.ALL) }
    val coroutineScope = rememberCoroutineScope()

    val filteredEvaluations = remember(uiState.evaluations, selectedFilter) {
        when (selectedFilter) {
            DashboardFilter.ALL -> uiState.evaluations
            DashboardFilter.ATTENTION -> uiState.evaluations.filter {
                it.status == ServiceHealthStatus.OVERDUE || it.status == ServiceHealthStatus.DUE_SOON
            }
            DashboardFilter.OVERDUE -> uiState.evaluations.filter {
                it.status == ServiceHealthStatus.OVERDUE
            }
            DashboardFilter.OK -> uiState.evaluations.filter {
                it.status == ServiceHealthStatus.OK
            }
            DashboardFilter.NOT_RECORDED -> uiState.evaluations.filter {
                it.status == ServiceHealthStatus.NOT_RECORDED
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isShortScreen = maxHeight < 460.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(if (isShortScreen) 6.dp else 10.dp)
        ) {
            val hasAlerts = uiState.overdueCount > 0 || uiState.dueSoonCount > 0
            // On taller screens show full banner; on short screens integrate urgent pill into filter row so cards keep full height!
            if (hasAlerts && !isShortScreen) {
                val isCritical = uiState.overdueCount > 0
                val bannerColor = if (isCritical) palette.statusOverdue else palette.statusDueSoon
                val bannerTint = if (isCritical) palette.statusOverdueTint else palette.statusDueSoonTint
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(bannerTint)
                        .border(1.dp, bannerColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .clickable { beep(); selectedFilter = DashboardFilter.ATTENTION }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = bannerColor,
                            modifier = Modifier.size(20.dp)
                        )
                        val summaryParts = buildList {
                            if (uiState.overdueCount > 0) {
                                add("${NumberFormatter.formatNumber(uiState.overdueCount, usePersianDigits)} فوری")
                            }
                            if (uiState.dueSoonCount > 0) {
                                add("${NumberFormatter.formatNumber(uiState.dueSoonCount, usePersianDigits)} نزدیک به تعویض")
                            }
                        }
                        Text(
                            text = "توجه: ${summaryParts.joinToString(" و ")}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = bannerColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "نمایش فوری‌ها",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = bannerColor,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(bannerColor.copy(alpha = 0.16f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Filter Chips + Compact Urgent Pill (when short screen) + Quick Batch Chip in a single horizontal LazyRow
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (hasAlerts && isShortScreen) {
                    item {
                        val isCritical = uiState.overdueCount > 0
                        val alertColor = if (isCritical) palette.statusOverdue else palette.statusDueSoon
                        val alertTint = if (isCritical) palette.statusOverdueTint else palette.statusDueSoonTint
                        val alertText = if (uiState.overdueCount > 0) {
                            "${NumberFormatter.formatNumber(uiState.overdueCount, usePersianDigits)} فوری!"
                        } else {
                            "${NumberFormatter.formatNumber(uiState.dueSoonCount, usePersianDigits)} نزدیک"
                        }
                        Row(
                            modifier = Modifier
                                .height(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(alertTint)
                                .border(1.5.dp, alertColor, RoundedCornerShape(11.dp))
                                .clickable { beep(); selectedFilter = DashboardFilter.ATTENTION }
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.Warning, contentDescription = null, tint = alertColor, modifier = Modifier.size(16.dp))
                            Text(alertText, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = alertColor, maxLines = 1)
                        }
                    }
                }
                val filterItems = listOf(
                    DashboardFilter.ALL to uiState.evaluations.size,
                    DashboardFilter.ATTENTION to (uiState.overdueCount + uiState.dueSoonCount),
                    DashboardFilter.OVERDUE to uiState.overdueCount,
                    DashboardFilter.OK to uiState.okCount,
                    DashboardFilter.NOT_RECORDED to uiState.notRecordedCount
                )
                items(filterItems) { (filter, count) ->
                    val selected = selectedFilter == filter
                    val chipColor = when (filter) {
                        DashboardFilter.OVERDUE -> palette.statusOverdue
                        DashboardFilter.ATTENTION -> palette.statusDueSoon
                        DashboardFilter.OK -> palette.statusOk
                        else -> palette.accentCyan
                    }
                    Box(
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (selected) chipColor.copy(alpha = 0.22f) else palette.surface)
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) chipColor else palette.cardBorder,
                                shape = RoundedCornerShape(11.dp)
                            )
                            .clickable { beep(); selectedFilter = filter }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${filter.titleFa} (${NumberFormatter.formatNumber(count, usePersianDigits)})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) chipColor else palette.textSecondary,
                            maxLines = 1
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(palette.accentCyan.copy(alpha = 0.14f))
                            .border(1.dp, palette.accentCyan.copy(alpha = 0.6f), RoundedCornerShape(11.dp))
                            .clickable { beep(); onOpenQuickBatch() }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddCircleOutline,
                            contentDescription = null,
                            tint = palette.accentCyan,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "ثبت همزمان",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accentCyan,
                            maxLines = 1
                        )
                    }
                }
            }

            // Main Paged Card Grid Area — computes rows strictly from available height so cards are NEVER squished!
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val pagerAvailableHeight = maxHeight - 64.dp
                val columns = when {
                    maxWidth >= 900.dp -> 3
                    maxWidth >= 520.dp -> 2
                    else -> 1
                }
                val rows = when {
                    pagerAvailableHeight >= 430.dp -> 2
                    else -> 1
                }
                val cardsPerPage = (columns * rows).coerceAtLeast(1)

                if (filteredEvaluations.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.surface)
                            .border(1.dp, palette.cardBorder, RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = palette.statusOk,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "هیچ سرویسی در این دسته وجود ندارد",
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.textPrimary
                            )
                            if (selectedFilter != DashboardFilter.ALL) {
                                OutlinedButton(onClick = { beep(); selectedFilter = DashboardFilter.ALL }) {
                                    Text("نمایش همه سرویس‌ها")
                                }
                            }
                        }
                    }
                } else {
                    val pageCount = ceil(filteredEvaluations.size / cardsPerPage.toDouble()).toInt().coerceAtLeast(1)
                    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })

                    LaunchedEffect(selectedFilter, pageCount) {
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
                            val pageItems = filteredEvaluations.subList(
                                startIdx,
                                (startIdx + cardsPerPage).coerceAtMost(filteredEvaluations.size)
                            )

                            PagedCardGrid(
                                items = pageItems,
                                columns = columns,
                                rows = rows,
                                usePersianDigits = usePersianDigits,
                                onRecordService = onRecordService,
                                onEditInterval = onEditInterval
                            )
                        }

                        PagingFooterBar(
                            currentPage = pagerState.currentPage,
                            pageCount = pageCount,
                            usePersianDigits = usePersianDigits,
                            onPrevious = {
                                if (pagerState.currentPage > 0) {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                    }
                                }
                            },
                            onNext = {
                                if (pagerState.currentPage < pageCount - 1) {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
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
}

@Composable
private fun PagedCardGrid(
    items: List<ServiceEvaluation>,
    columns: Int,
    rows: Int,
    usePersianDigits: Boolean,
    onRecordService: (ServiceItem) -> Unit,
    onEditInterval: (ServiceItem) -> Unit
) {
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
                    if (idx < items.size) {
                        val eval = items[idx]
                        ServiceStatusCard(
                            evaluation = eval,
                            usePersianDigits = usePersianDigits,
                            onRecordService = { onRecordService(eval.item) },
                            onEditInterval = { onEditInterval(eval.item) },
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
