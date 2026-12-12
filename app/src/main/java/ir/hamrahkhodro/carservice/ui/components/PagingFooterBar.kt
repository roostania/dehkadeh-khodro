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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.hamrahkhodro.carservice.domain.NumberFormatter
import ir.hamrahkhodro.carservice.ui.sound.LocalBeep
import ir.hamrahkhodro.carservice.ui.theme.LocalCockpitPalette

@Composable
fun PagingFooterBar(
    currentPage: Int,
    pageCount: Int,
    usePersianDigits: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.surface)
            .border(1.dp, palette.cardBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        val isCompact = maxWidth < 430.dp
        val btnHeight = if (isCompact) 38.dp else 42.dp
        val btnFontSize = if (isCompact) 13.sp else 14.sp

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { beep(); onPrevious() },
                enabled = currentPage > 0,
                modifier = Modifier
                    .weight(1f)
                    .height(btnHeight),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isCompact) "قبل" else "صفحه قبل",
                    fontSize = btnFontSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(
                modifier = Modifier.weight(1.1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "صفحه ${NumberFormatter.formatNumber(currentPage + 1, usePersianDigits)} از ${NumberFormatter.formatNumber(pageCount, usePersianDigits)}",
                    fontSize = if (isCompact) 13.sp else 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (pageCount <= 8) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        repeat(pageCount) { idx ->
                            val active = idx == currentPage
                            Box(
                                modifier = Modifier
                                    .height(7.dp)
                                    .width(if (active) 20.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(if (active) palette.accentCyan else palette.cardBorder)
                                    .clickable { beep(); onSelectPage(idx) }
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { beep(); onNext() },
                enabled = currentPage < pageCount - 1,
                modifier = Modifier
                    .weight(1f)
                    .height(btnHeight),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accentCyan,
                    contentColor = palette.buttonOnAccent,
                    disabledContainerColor = palette.surfaceElevated,
                    disabledContentColor = palette.textSecondary
                )
            ) {
                Text(
                    text = if (isCompact) "بعد" else "صفحه بعد",
                    fontSize = btnFontSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
