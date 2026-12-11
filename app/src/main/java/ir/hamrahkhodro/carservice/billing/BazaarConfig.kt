package ir.hamrahkhodro.carservice.billing

import ir.hamrahkhodro.carservice.BuildConfig

/**
 * پیکربندی پرداخت درون‌برنامه‌ای کافه‌بازار (Poolakey)
 *
 * راهنمای تنظیم پیش از انتشار در پیشخوان کافه‌بازار (pishkhan.cafebazaar.ir):
 * 1. در پیشخوان کافه‌بازار یک محصول غیرمصرفی (Non-consumable) با شناسه [PRODUCT_ID_PRO]
 *    و قیمت 50,000 تومان (500,000 ریال) بسازید.
 * 2. در صورت نیاز به اشتراک با دوره آزمایشی کافه‌بازار، یک اشتراک با شناسه [SUBSCRIPTION_ID_PRO]
 *    و دوره آزمایشی 60 روزه نیز تعریف کنید.
 * 3. کلید عمومی RSA برنامه را از بخش «پرداخت درون‌برنامه‌ای» پیشخوان کافه‌بازار کپی کرده
 *    و در [RSA_PUBLIC_KEY] یا در فایل local.properties با کلید bazaar.rsaPublicKey=... قرار دهید.
 */
object BazaarConfig {
    const val BAZAAR_PACKAGE_NAME = "com.farsitel.bazaar"

    // شناسه محصول خرید دائمی ۵۰ هزار تومانی در کافه‌بازار
    const val PRODUCT_ID_PRO = "dehkadeh_khodro_pro"

    // شناسه اختیاری اشتراک کافه‌بازار (با پشتیبانی از دوره آزمایشی رایگان کافه‌بازار)
    const val SUBSCRIPTION_ID_PRO = "dehkadeh_khodro_sub"

    // قیمت پیشنهادی نمایش داده‌شده (تومان)
    const val PRO_PRICE_TOMAN = 50_000L

    // مدت زمان تست رایگان (۲ ماه = ۶۰ روز)
    const val FREE_TRIAL_DAYS = 60

    // کلید عمومی RSA از local.properties (bazaar.rsaPublicKey) یا به‌صورت مستقیم اینجا خوانده می‌شود
    val RSA_PUBLIC_KEY: String = BuildConfig.BAZAAR_RSA_PUBLIC_KEY
}
