package ir.hamrahkhodro.carservice.billing

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.ComponentActivity
import ir.cafebazaar.poolakey.Connection
import ir.cafebazaar.poolakey.ConnectionState
import ir.cafebazaar.poolakey.Payment
import ir.cafebazaar.poolakey.config.PaymentConfiguration
import ir.cafebazaar.poolakey.config.SecurityCheck
import ir.cafebazaar.poolakey.request.PurchaseRequest
import ir.hamrahkhodro.carservice.data.prefs.AppPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class BazaarBillingState(
    val isBazaarInstalled: Boolean = false,
    val isConnected: Boolean = false,
    val isBusy: Boolean = false,
    val isBazaarTrialAvailable: Boolean = false,
    val bazaarTrialDays: Int = 0,
    val statusMessage: String? = null
)

class BazaarBillingManager(
    context: Context,
    private val prefs: AppPreferences
) {
    private val appContext = context.applicationContext

    private val securityCheck: SecurityCheck = if (BazaarConfig.RSA_PUBLIC_KEY.isBlank()) {
        SecurityCheck.Disable
    } else {
        SecurityCheck.Enable(rsaPublicKey = BazaarConfig.RSA_PUBLIC_KEY)
    }

    private val paymentConfig = PaymentConfiguration(
        localSecurityCheck = securityCheck,
        shouldSupportSubscription = true
    )

    private val payment = Payment(context = appContext, config = paymentConfig)
    private var connection: Connection? = null

    private val _billingState = MutableStateFlow(
        BazaarBillingState(isBazaarInstalled = checkBazaarInstalled())
    )
    val billingState: StateFlow<BazaarBillingState> = _billingState.asStateFlow()

    fun checkBazaarInstalled(): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                appContext.packageManager.getPackageInfo(
                    BazaarConfig.BAZAAR_PACKAGE_NAME,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                appContext.packageManager.getPackageInfo(BazaarConfig.BAZAAR_PACKAGE_NAME, 0)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun connectAndVerify() {
        val installed = checkBazaarInstalled()
        _billingState.value = _billingState.value.copy(isBazaarInstalled = installed)
        if (!installed) return

        val existingState = connection?.getState()
        if (existingState == ConnectionState.Connected) {
            refreshOwnership()
            return
        }

        try {
            connection = payment.connect {
                connectionSucceed {
                    _billingState.value = _billingState.value.copy(isConnected = true)
                    refreshOwnership()
                }
                connectionFailed {
                    _billingState.value = _billingState.value.copy(
                        isConnected = false,
                        isBusy = false
                    )
                }
                disconnected {
                    _billingState.value = _billingState.value.copy(isConnected = false)
                }
            }
        } catch (_: Exception) {
            _billingState.value = _billingState.value.copy(isConnected = false)
        }
    }

    fun refreshOwnership(notifyUserIfNotFound: Boolean = false) {
        if (!checkBazaarInstalled()) {
            _billingState.value = _billingState.value.copy(
                isBazaarInstalled = false,
                statusMessage = if (notifyUserIfNotFound) "اپلیکیشن کافه‌بازار روی این دستگاه نصب نیست." else null
            )
            return
        }

        if (connection?.getState() != ConnectionState.Connected) {
            connectAndVerify()
            return
        }

        _billingState.value = _billingState.value.copy(isBusy = true)

        payment.getPurchasedProducts {
            querySucceed { products ->
                val boughtPro = products.any { it.productId == BazaarConfig.PRODUCT_ID_PRO }
                prefs.setProPurchased(boughtPro)
                if (boughtPro && notifyUserIfNotFound) {
                    _billingState.value = _billingState.value.copy(
                        isBusy = false,
                        statusMessage = "خرید دائمی شما از کافه‌بازار بازیابی و فعال شد."
                    )
                } else {
                    querySubscriptions(notifyUserIfNotFound && !boughtPro)
                }
            }
            queryFailed {
                querySubscriptions(notifyUserIfNotFound)
            }
        }
    }

    private fun querySubscriptions(notifyIfEmpty: Boolean) {
        payment.getSubscribedProducts {
            querySucceed { subscriptions ->
                val subActive = subscriptions.any { it.productId == BazaarConfig.SUBSCRIPTION_ID_PRO }
                prefs.setActiveSubscription(subActive)
                checkBazaarTrialEligibility(
                    finalStatusMsg = when {
                        subActive && notifyIfEmpty -> "اشتراک فعال شما از کافه‌بازار بازیابی شد."
                        notifyIfEmpty && !prefs.settings.value.isProPurchased -> "خرید فعالی در حساب کافه‌بازار یافت نشد."
                        else -> null
                    }
                )
            }
            queryFailed {
                checkBazaarTrialEligibility(
                    finalStatusMsg = if (notifyIfEmpty) "خطا در ارتباط با کافه‌بازار؛ لطفاً اینترنت و ورود به حساب بازار را بررسی کنید." else null
                )
            }
        }
    }

    private fun checkBazaarTrialEligibility(finalStatusMsg: String?) {
        payment.checkTrialSubscription {
            checkTrialSubscriptionSucceed { info ->
                _billingState.value = _billingState.value.copy(
                    isBusy = false,
                    isBazaarTrialAvailable = info.isAvailable,
                    bazaarTrialDays = info.trialPeriodDays,
                    statusMessage = finalStatusMsg
                )
            }
            checkTrialSubscriptionFailed {
                _billingState.value = _billingState.value.copy(
                    isBusy = false,
                    statusMessage = finalStatusMsg
                )
            }
        }
    }

    fun startLifetimePurchase(activity: ComponentActivity) {
        if (!checkBazaarInstalled()) {
            _billingState.value = _billingState.value.copy(
                isBazaarInstalled = false,
                statusMessage = "برای خرید، ابتدا اپلیکیشن کافه‌بازار را نصب و وارد حساب خود شوید."
            )
            return
        }

        if (connection?.getState() != ConnectionState.Connected) {
            _billingState.value = _billingState.value.copy(
                statusMessage = "در حال اتصال به کافه‌بازار... چند لحظه دیگر مجدداً تلاش کنید."
            )
            connectAndVerify()
            return
        }

        _billingState.value = _billingState.value.copy(isBusy = true)

        payment.purchaseProduct(
            registry = activity.activityResultRegistry,
            request = PurchaseRequest(
                productId = BazaarConfig.PRODUCT_ID_PRO,
                payload = "dehkadeh_khodro_pro_${System.currentTimeMillis()}"
            )
        ) {
            purchaseFlowBegan {
                _billingState.value = _billingState.value.copy(isBusy = false)
            }
            failedToBeginFlow { err ->
                _billingState.value = _billingState.value.copy(
                    isBusy = false,
                    statusMessage = "امکان باز کردن درگاه کافه‌بازار وجود ندارد: ${err.localizedMessage ?: "لطفاً کافه‌بازار را بررسی کنید"}"
                )
            }
            purchaseSucceed {
                prefs.setProPurchased(true)
                _billingState.value = _billingState.value.copy(
                    isBusy = false,
                    statusMessage = "خرید با موفقیت انجام شد! نسخه کامل دهکده خودرو برای همیشه فعال شد."
                )
            }
            purchaseCanceled {
                _billingState.value = _billingState.value.copy(
                    isBusy = false,
                    statusMessage = "پرداخت توسط شما لغو شد."
                )
            }
            purchaseFailed { err ->
                _billingState.value = _billingState.value.copy(
                    isBusy = false,
                    statusMessage = "پرداخت ناموفق بود: ${err.localizedMessage ?: "خطای کافه‌بازار"}"
                )
            }
        }
    }

    fun startSubscriptionWithTrial(activity: ComponentActivity) {
        if (!checkBazaarInstalled() || connection?.getState() != ConnectionState.Connected) {
            connectAndVerify()
            _billingState.value = _billingState.value.copy(
                statusMessage = "ابتدا اتصال به کافه‌بازار برقرار شود؛ لطفاً دوباره بزنید."
            )
            return
        }

        _billingState.value = _billingState.value.copy(isBusy = true)
        payment.subscribeProduct(
            registry = activity.activityResultRegistry,
            request = PurchaseRequest(
                productId = BazaarConfig.SUBSCRIPTION_ID_PRO,
                payload = "dehkadeh_sub_${System.currentTimeMillis()}"
            )
        ) {
            purchaseFlowBegan {
                _billingState.value = _billingState.value.copy(isBusy = false)
            }
            failedToBeginFlow {
                _billingState.value = _billingState.value.copy(
                    isBusy = false,
                    statusMessage = "امکان باز کردن صفحه اشتراک کافه‌بازار وجود ندارد."
                )
            }
            purchaseSucceed {
                prefs.setActiveSubscription(true)
                _billingState.value = _billingState.value.copy(
                    isBusy = false,
                    statusMessage = "اشتراک / دوره آزمایشی شما در کافه‌بازار فعال شد."
                )
            }
            purchaseCanceled {
                _billingState.value = _billingState.value.copy(
                    isBusy = false,
                    statusMessage = "فرآیند اشتراک لغو شد."
                )
            }
            purchaseFailed {
                _billingState.value = _billingState.value.copy(
                    isBusy = false,
                    statusMessage = "فعال‌سازی اشتراک در کافه‌بازار انجام نشد."
                )
            }
        }
    }

    fun openCafeBazaarInstallPage(context: Context) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://cafebazaar.ir/install")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            _billingState.value = _billingState.value.copy(
                statusMessage = "مرورگر برای باز کردن cafebazaar.ir یافت نشد."
            )
        }
    }

    fun clearStatusMessage() {
        _billingState.value = _billingState.value.copy(statusMessage = null)
    }

    fun disconnect() {
        try {
            connection?.disconnect()
        } catch (_: Exception) {
        }
    }
}
