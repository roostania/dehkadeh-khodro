package ir.hamrahkhodro.carservice.data.defaults

enum class WarningSeverity(val labelFa: String) {
    STOP_NOW("توقف فوری و خاموش کردن موتور"),
    CHECK_SOON("بررسی سریع در تعمیرگاه"),
    INFO("اطلاع‌رسانی و احتیاط")
}

data class DashboardWarningLight(
    val id: String,
    val title: String,
    val iconKey: String,
    val severity: WarningSeverity,
    val meaning: String,
    val driverAction: String
)

object DashboardWarningLights {
    val all: List<DashboardWarningLight> = listOf(
        DashboardWarningLight(
            id = "oil_pressure",
            title = "چراغ فشار روغن (قوری روغن قرمز)",
            iconKey = "oil",
            severity = WarningSeverity.STOP_NOW,
            meaning = "فشار روغن موتور به شدت افت کرده یا سطح روغن بسیار پایین است.",
            driverAction = "بلافاصله خودرو را در جای امن متوقف و موتور را خاموش کنید. سطح روغن را چک کنید؛ حرکت با این چراغ موتور را قفل (یاتاقان) می‌کند."
        ),
        DashboardWarningLight(
            id = "coolant_temp",
            title = "چراغ دمای آب / جوش آوردن",
            iconKey = "coolant",
            severity = WarningSeverity.STOP_NOW,
            meaning = "دمای موتور بیش از حد مجاز بالا رفته است (نقص فن، ترموستات، واترپمپ یا کمبود آب).",
            driverAction = "توقف کنید و موتور را خاموش کنید. هرگز درب رادیاتور را در حالت داغ باز نکنید! پس از خنک شدن سطح آب را بررسی کنید."
        ),
        DashboardWarningLight(
            id = "battery_alternator",
            title = "چراغ باتری / دینام",
            iconKey = "battery",
            severity = WarningSeverity.STOP_NOW,
            meaning = "سیستم شارژ (دینام یا تسمه دینام) باتری را شارژ نمی‌کند.",
            driverAction = "مصرف‌کننده‌های برقی (کولر، ضبط، چراغ اضافه) را کم کنید و سریعاً به برق‌کار مراجعه کنید؛ احتمال پاره شدن تسمه دینام وجود دارد."
        ),
        DashboardWarningLight(
            id = "brake_system",
            title = "چراغ سیستم ترمز / ترمزدستی",
            iconKey = "brake",
            severity = WarningSeverity.STOP_NOW,
            meaning = "اگر ترمزدستی خوابیده و چراغ روشن است، سطح روغن ترمز کم شده یا لنت‌ها تمام شده یا نشتی وجود دارد.",
            driverAction = "با احتیاط و سرعت بسیار کم توقف کنید و سطح روغن ترمز را بررسی نمایید."
        ),
        DashboardWarningLight(
            id = "check_engine",
            title = "چراغ چک موتور (زرد/نارنجی)",
            iconKey = "engine",
            severity = WarningSeverity.CHECK_SOON,
            meaning = "خطا در سنسورها، سیستم احتراق، انژکتور، کاتالیزور یا کیفیت سوخت.",
            driverAction = "اگر چراغ ثابت است با سرعت مطمئنه به تعمیرگاه بروید و دیاگ بزنید. اگر چشمک می‌زند فشار به موتور نیاورید و سریع توقف کنید."
        ),
        DashboardWarningLight(
            id = "abs",
            title = "چراغ سیستم ترمز ABS",
            iconKey = "abs",
            severity = WarningSeverity.CHECK_SOON,
            meaning = "سیستم ضدقفل ترمز غیرفعال شده است (ترمز عادی کار می‌کند اما در ترمز شدید چرخ قفل می‌شود).",
            driverAction = "فاصله ایمنی را بیشتر کنید و در اولین فرصت سنسورهای ABS چرخ‌ها را بررسی کنید."
        ),
        DashboardWarningLight(
            id = "airbag",
            title = "چراغ ایربگ (کیسه هوا)",
            iconKey = "airbag",
            severity = WarningSeverity.CHECK_SOON,
            meaning = "اختلال در سیستم کیسه هوا یا سنسور کمربند ایمنی.",
            driverAction = "در تصادف ممکن است ایربگ عمل نکند؛ جهت بررسی سیم‌کشی زیر صندلی و یونیت ایربگ مراجعه کنید."
        ),
        DashboardWarningLight(
            id = "tpms",
            title = "چراغ فشار باد لاستیک (TPMS)",
            iconKey = "tire",
            severity = WarningSeverity.INFO,
            meaning = "باد یکی از لاستیک‌ها کم شده یا پنچری آهسته رخ داده است.",
            driverAction = "در اولین پمپ بنزین یا آپاراتی فشار باد تمام تایرها را تنظیم و بررسی کنید."
        ),
        DashboardWarningLight(
            id = "eps_steering",
            title = "چراغ فرمان برقی (EPS)",
            iconKey = "steering",
            severity = WarningSeverity.CHECK_SOON,
            meaning = "اختلال در موتور فرمان برقی یا افت ولتاژ باتری.",
            driverAction = "فرمان سفت می‌شود؛ خودرو را خاموش و پس از ۱ دقیقه روشن کنید. در صورت باقی ماندن به تعمیرگاه مراجعه کنید."
        )
    )
}
