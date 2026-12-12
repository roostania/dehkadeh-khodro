package ir.hamrahkhodro.carservice.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.hamrahkhodro.carservice.billing.BazaarBillingState
import ir.hamrahkhodro.carservice.billing.BazaarConfig
import ir.hamrahkhodro.carservice.billing.LicenseEvaluation
import ir.hamrahkhodro.carservice.billing.LicenseStatus
import ir.hamrahkhodro.carservice.domain.NumberFormatter
import ir.hamrahkhodro.carservice.ui.components.DehkadehKhodroLogo
import ir.hamrahkhodro.carservice.ui.sound.LocalBeep
import ir.hamrahkhodro.carservice.ui.theme.LocalCockpitPalette

@Composable
fun PurchasePaywallScreen(
    license: LicenseEvaluation,
    billingState: BazaarBillingState,
    usePersianDigits: Boolean,
    isDismissible: Boolean,
    onDismiss: () -> Unit,
    onPurchasePro: () -> Unit,
    onStartBazaarTrial: () -> Unit,
    onRestorePurchases: () -> Unit,
    onInstallBazaar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current
    val isExpired = license.status == LicenseStatus.TRIAL_EXPIRED

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(if (/* outer pad */ true) 10.dp else 14.dp),
        contentAlignment = Alignment.Center
    ) {
        val isShortScreen = maxHeight < 420.dp
        val isWide = maxWidth >= 580.dp

        Surface(
            modifier = Modifier
                .widthIn(max = 900.dp)
                .fillMaxWidth()
                .border(1.5.dp, palette.accentCyan.copy(alpha = 0.55f), RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            color = palette.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(if (isShortScreen) 12.dp else 18.dp),
                verticalArrangement = Arrangement.spacedBy(if (isShortScreen) 8.dp else 12.dp)
            ) {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        DehkadehKhodroLogo(size = if (isShortScreen) 34.dp else 44.dp)
                        Column {
                            Text(
                                text = "دهکده خودرو — نسخه کامل",
                                fontSize = if (isShortScreen) 16.sp else 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "جم مکاترونیک دهکده • پرداخت امن از کافه‌بازار",
                                fontSize = if (isShortScreen) 12.sp else 13.sp,
                                color = palette.accentCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (isDismissible) {
                        Box(
                            modifier = Modifier
                                .size(if (isShortScreen) 36.dp else 42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.surfaceElevated)
                                .clickable { beep(); onDismiss() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = palette.textSecondary)
                        }
                    }
                }

                // Trial Status Banner
                val statusBg = if (isExpired) palette.statusOverdueTint else palette.statusOkTint
                val statusFg = if (isExpired) palette.statusOverdue else palette.statusOk
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(statusBg)
                        .border(1.dp, statusFg.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = if (isShortScreen) 6.dp else 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = statusFg,
                        modifier = Modifier.size(if (isShortScreen) 18.dp else 22.dp)
                    )
                    Text(
                        text = if (isExpired) {
                            "دوره تست ۲ ماهه (${NumberFormatter.formatNumber(license.trialTotalDays, usePersianDigits)} روزه) به پایان رسید؛ برای ادامه نسخه کامل را فعال کنید."
                        } else {
                            "دوره تست رایگان ۲ ماهه فعال است — ${NumberFormatter.formatNumber(license.trialDaysRemaining, usePersianDigits)} روز باقی‌مانده"
                        },
                        fontSize = if (isShortScreen) 12.sp else 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusFg,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        FeaturesHighlightBox(
                            isCompact = isShortScreen,
                            modifier = Modifier.weight(1.05f)
                        )
                        PurchaseActionBox(
                            billingState = billingState,
                            usePersianDigits = usePersianDigits,
                            isCompact = isShortScreen,
                            onPurchasePro = onPurchasePro,
                            onStartBazaarTrial = onStartBazaarTrial,
                            onRestorePurchases = onRestorePurchases,
                            onInstallBazaar = onInstallBazaar,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    FeaturesHighlightBox(
                        isCompact = isShortScreen,
                        modifier = Modifier.fillMaxWidth()
                    )
                    PurchaseActionBox(
                        billingState = billingState,
                        usePersianDigits = usePersianDigits,
                        isCompact = isShortScreen,
                        onPurchasePro = onPurchasePro,
                        onStartBazaarTrial = onStartBazaarTrial,
                        onRestorePurchases = onRestorePurchases,
                        onInstallBazaar = onInstallBazaar,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturesHighlightBox(
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalCockpitPalette.current
    val features = if (isCompact) {
        listOf(
            "۲۰ سرویس استاندارد + سرویس دلخواه با بازگشت تکی به استاندارد",
            "کیبورد عددی بزرگ مخصوص نمایشگر لمسی ضبط خودرو",
            "بیمه و معاینه فنی شمسی، ثبت همزمان، چند خودرو و پشتیبان‌گیری"
        )
    } else {
        listOf(
            "مدیریت ۲۰ سرویس استاندارد خودرو و افزودن سرویس دلخواه",
            "کیبورد عددی بزرگ مخصوص نمایشگر لمسی ضبط خودرو",
            "تغییر دستی بازه استاندارد و بازگشت تکی به عدد کارخانه",
            "ثبت همزمان چند سرویس، تاریخچه هزینه‌ها و پشتیبان‌گیری",
            "یادآور بیمه شخص ثالث، بیمه بدنه و معاینه فنی با تقویم شمسی"
        )
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(palette.background)
            .border(1.dp, palette.cardBorder, RoundedCornerShape(16.dp))
            .padding(if (isCompact) 10.dp else 14.dp),
        verticalArrangement = Arrangement.spacedBy(if (isCompact) 5.dp else 8.dp)
    ) {
        Text(
            text = "امکانات نسخه کامل:",
            fontSize = if (isCompact) 13.sp else 15.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary
        )
        features.forEach { feat ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = palette.statusOk,
                    modifier = Modifier.size(if (isCompact) 15.dp else 18.dp)
                )
                Text(
                    text = feat,
                    fontSize = if (isCompact) 12.sp else 13.sp,
                    lineHeight = if (isCompact) 17.sp else 20.sp,
                    color = palette.textSecondary
                )
            }
        }
    }
}

@Composable
private fun PurchaseActionBox(
    billingState: BazaarBillingState,
    usePersianDigits: Boolean,
    isCompact: Boolean,
    onPurchasePro: () -> Unit,
    onStartBazaarTrial: () -> Unit,
    onRestorePurchases: () -> Unit,
    onInstallBazaar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCockpitPalette.current
    val beep = LocalBeep.current

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(palette.surfaceElevated)
            .border(1.dp, palette.accentCyan.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(if (isCompact) 10.dp else 14.dp),
        verticalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "فعالسازی دائمی:",
                fontSize = if (isCompact) 13.sp else 15.sp,
                color = palette.textSecondary
            )
            Text(
                text = NumberFormatter.formatToman(BazaarConfig.PRO_PRICE_TOMAN, usePersianDigits),
                fontSize = if (isCompact) 20.sp else 25.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.accentCyan
            )
        }

        if (!isCompact) {
            Text(
                text = "پرداخت فقط یک بار • بدون محدودیت زمانی • از طریق کافه‌بازار",
                fontSize = 12.sp,
                color = palette.textSecondary
            )
        }

        if (billingState.isBusy) {
            CircularProgressIndicator(color = palette.accentCyan, modifier = Modifier.size(24.dp))
        }

        Button(
            onClick = { beep(); onPurchasePro() },
            enabled = !billingState.isBusy,
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isCompact) 42.dp else 48.dp),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.accentCyan,
                contentColor = palette.buttonOnAccent
            )
        ) {
            Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "خرید از کافه‌بازار (${NumberFormatter.formatToman(BazaarConfig.PRO_PRICE_TOMAN, usePersianDigits)})",
                fontSize = if (isCompact) 13.sp else 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (billingState.isBazaarTrialAvailable) {
            OutlinedButton(
                onClick = { beep(); onStartBazaarTrial() },
                enabled = !billingState.isBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isCompact) 38.dp else 44.dp),
                shape = RoundedCornerShape(11.dp),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Text(
                    text = "شروع اشتراک آزمایشی در کافه‌بازار",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }

        OutlinedButton(
            onClick = { beep(); onRestorePurchases() },
            enabled = !billingState.isBusy,
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isCompact) 38.dp else 44.dp),
            shape = RoundedCornerShape(11.dp),
            contentPadding = PaddingValues(horizontal = 8.dp)
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("قبلاً خریده‌ام (بازیابی از کافه‌بازار)", fontSize = 12.sp, maxLines = 1)
        }

        if (!billingState.isBazaarInstalled) {
            OutlinedButton(
                onClick = { beep(); onInstallBazaar() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isCompact) 36.dp else 42.dp),
                shape = RoundedCornerShape(11.dp),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("نصب اپلیکیشن کافه‌بازار", fontSize = 12.sp, maxLines = 1)
            }
        }
    }
}
