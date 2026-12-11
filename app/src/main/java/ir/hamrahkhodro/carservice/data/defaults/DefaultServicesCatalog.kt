package ir.hamrahkhodro.carservice.data.defaults

import ir.hamrahkhodro.carservice.data.model.ChecklistItem
import ir.hamrahkhodro.carservice.data.model.DocumentReminder
import ir.hamrahkhodro.carservice.data.model.ServiceItem

data class CarPreset(
    val id: String,
    val titleFa: String,
    val subtitleFa: String,
    val defaultIntervalsOverride: Map<String, Int> = emptyMap()
)

data class ServiceTemplate(
    val key: String,
    val title: String,
    val category: String,
    val iconKey: String,
    val description: String,
    val standardIntervalKm: Int,
    val standardIntervalMonths: Int? = null,
    val isCritical: Boolean = false
)

object ServiceCategories {
    const val ENGINE = "موتور و روانکار"
    const val BELTS = "تسمه و جرقه"
    const val BRAKES_TIRES = "ترمز و لاستیک"
    const val ELECTRICAL_OTHER = "برقی و عمومی"

    val all = listOf(ENGINE, BELTS, BRAKES_TIRES, ELECTRICAL_OTHER)
}

object DefaultServicesCatalog {

    val carPresets: List<CarPreset> = listOf(
        CarPreset(
            id = "general",
            titleFa = "خودروی عمومی (استاندارد)",
            subtitleFa = "مقادیر استاندارد پیشنهادی برای اکثر خودروهای سواری"
        ),
        CarPreset(
            id = "pride_tiba_quick",
            titleFa = "پراید / تیبا / ساینا / کوییک",
            subtitleFa = "موتور M13 / M15 سایپا",
            defaultIntervalsOverride = mapOf(
                "engine_oil" to 5000,
                "timing_belt" to 60000,
                "gearbox_oil" to 40000,
                "spark_plugs" to 20000
            )
        ),
        CarPreset(
            id = "peugeot_206_207_rana",
            titleFa = "پژو ۲۰۶ / ۲۰۷ / رانا",
            subtitleFa = "موتور TU3 / TU5",
            defaultIntervalsOverride = mapOf(
                "engine_oil" to 6000,
                "timing_belt" to 60000,
                "front_brake_pads" to 25000,
                "spark_plugs" to 25000
            )
        ),
        CarPreset(
            id = "peugeot_pars_samand",
            titleFa = "پژو ۴۰۵ / پارس / سمند",
            subtitleFa = "موتور XU7 / XU7P / EF7",
            defaultIntervalsOverride = mapOf(
                "engine_oil" to 5000,
                "timing_belt" to 60000,
                "coolant" to 35000,
                "spark_plugs" to 20000
            )
        ),
        CarPreset(
            id = "dena_tara",
            titleFa = "دنا / دنا پلاس / تارا",
            subtitleFa = "موتور EF7 / EF7 توربو / TU5P",
            defaultIntervalsOverride = mapOf(
                "engine_oil" to 6000,
                "timing_belt" to 60000,
                "spark_plugs" to 25000,
                "gearbox_oil" to 45000
            )
        ),
        CarPreset(
            id = "l90_sandero",
            titleFa = "تندر ۹۰ (L90) / ساندرو",
            subtitleFa = "موتور K4M رنو",
            defaultIntervalsOverride = mapOf(
                "engine_oil" to 7000,
                "timing_belt" to 60000,
                "spark_plugs" to 30000,
                "gearbox_oil" to 50000
            )
        ),
        CarPreset(
            id = "automatic_suv",
            titleFa = "خودروهای اتوماتیک / توربو / چینی",
            subtitleFa = "سرویس‌های دقیق گیربکس اتوماتیک و موتور توربو",
            defaultIntervalsOverride = mapOf(
                "engine_oil" to 5000,
                "gearbox_oil" to 50000,
                "spark_plugs" to 25000,
                "fuel_filter" to 15000
            )
        )
    )

    val templates: List<ServiceTemplate> = listOf(
        ServiceTemplate(
            key = "engine_oil",
            title = "روغن موتور",
            category = ServiceCategories.ENGINE,
            iconKey = "oil",
            description = "تعویض به‌موقع روغن موتور از سایش قطعات و افت راندمان موتور جلوگیری می‌کند.",
            standardIntervalKm = 5000,
            standardIntervalMonths = 6,
            isCritical = true
        ),
        ServiceTemplate(
            key = "oil_filter",
            title = "فیلتر روغن",
            category = ServiceCategories.ENGINE,
            iconKey = "filter",
            description = "بهتر است در هر بار تعویض روغن موتور، فیلتر روغن نیز تعویض شود.",
            standardIntervalKm = 5000,
            standardIntervalMonths = 6
        ),
        ServiceTemplate(
            key = "air_filter",
            title = "فیلتر هوای موتور",
            category = ServiceCategories.ENGINE,
            iconKey = "air",
            description = "گرفتگی فیلتر هوا باعث افزایش مصرف سوخت و کاهش شتاب خودرو می‌شود.",
            standardIntervalKm = 5000,
            standardIntervalMonths = 6
        ),
        ServiceTemplate(
            key = "timing_belt",
            title = "تسمه تایم و هرزگردها",
            category = ServiceCategories.BELTS,
            iconKey = "belt",
            description = "پاره شدن تسمه تایم می‌تواند خسارت سنگینی به سوپاپ‌ها و سرسیلندر وارد کند.",
            standardIntervalKm = 60000,
            standardIntervalMonths = 48,
            isCritical = true
        ),
        ServiceTemplate(
            key = "cabin_filter",
            title = "فیلتر کابین (تهویه)",
            category = ServiceCategories.ENGINE,
            iconKey = "ac",
            description = "تصفیه هوای ورودی کولر و بخاری و جلوگیری از بوی نامطبوع داخل کابین.",
            standardIntervalKm = 10000,
            standardIntervalMonths = 6
        ),
        ServiceTemplate(
            key = "fuel_filter",
            title = "صافی بنزین (فیلتر سوخت)",
            category = ServiceCategories.ENGINE,
            iconKey = "fuel",
            description = "جلوگیری از ورود ناخالصی بنزین به انژکتورها و پمپ بنزین.",
            standardIntervalKm = 10000,
            standardIntervalMonths = 12
        ),
        ServiceTemplate(
            key = "spark_plugs",
            title = "شمع موتور",
            category = ServiceCategories.BELTS,
            iconKey = "spark",
            description = "جرقه ضعیف باعث بد کار کردن موتور، ریپ زدن و افزایش مصرف بنزین می‌شود.",
            standardIntervalKm = 20000,
            standardIntervalMonths = 24
        ),
        ServiceTemplate(
            key = "front_brake_pads",
            title = "لنت ترمز جلو",
            category = ServiceCategories.BRAKES_TIRES,
            iconKey = "brake",
            description = "لنت‌های جلو بیشترین فشار ترمزگیری را تحمل می‌کنند؛ صدا دادن نشانه اتمام است.",
            standardIntervalKm = 25000,
            standardIntervalMonths = 24,
            isCritical = true
        ),
        ServiceTemplate(
            key = "rear_brake_pads",
            title = "لنت ترمز عقب",
            category = ServiceCategories.BRAKES_TIRES,
            iconKey = "brake",
            description = "بازدید دوره‌ای و تعویض به‌موقع لنت‌های عقب برای تعادل ترمزگیری.",
            standardIntervalKm = 45000,
            standardIntervalMonths = 36
        ),
        ServiceTemplate(
            key = "alternator_belt",
            title = "تسمه دینام و کولر",
            category = ServiceCategories.BELTS,
            iconKey = "belt",
            description = "چرخاندن دینام، کمپرسور کولر و پمپ هیدرولیک؛ ترک‌خوردگی را جدی بگیرید.",
            standardIntervalKm = 50000,
            standardIntervalMonths = 36
        ),
        ServiceTemplate(
            key = "gearbox_oil",
            title = "روغن گیربکس (واسکازین)",
            category = ServiceCategories.ENGINE,
            iconKey = "gearbox",
            description = "روان‌کاری دنده‌ها و جلوگیری از سایش و زوزه کشیدن گیربکس.",
            standardIntervalKm = 40000,
            standardIntervalMonths = 36
        ),
        ServiceTemplate(
            key = "coolant",
            title = "ضدیخ و مایع خنک‌کننده",
            category = ServiceCategories.ENGINE,
            iconKey = "coolant",
            description = "جلوگیری از جوش آوردن، یخ‌زدگی و زنگ‌زدگی رادیاتور و واترپمپ.",
            standardIntervalKm = 40000,
            standardIntervalMonths = 24,
            isCritical = true
        ),
        ServiceTemplate(
            key = "brake_fluid",
            title = "روغن ترمز",
            category = ServiceCategories.BRAKES_TIRES,
            iconKey = "brake_fluid",
            description = "روغن ترمز رطوبت جذب می‌کند و کاهش کیفیت آن باعث افت قدرت ترمز می‌شود.",
            standardIntervalKm = 40000,
            standardIntervalMonths = 24
        ),
        ServiceTemplate(
            key = "tire_rotation",
            title = "بالانس و جابه‌جایی لاستیک",
            category = ServiceCategories.BRAKES_TIRES,
            iconKey = "tire",
            description = "جابه‌جایی ضربدری یا جلو به عقب و تنظیم باد/بالانس برای سایش یکنواخت.",
            standardIntervalKm = 10000,
            standardIntervalMonths = 12
        ),
        ServiceTemplate(
            key = "tires_replace",
            title = "تعویض لاستیک‌ها",
            category = ServiceCategories.BRAKES_TIRES,
            iconKey = "tire",
            description = "بررسی عمق آج (حداقل ۱.۶ میلی‌متر) و تاریخ تولید لاستیک‌ها.",
            standardIntervalKm = 50000,
            standardIntervalMonths = 48,
            isCritical = true
        ),
        ServiceTemplate(
            key = "power_steering_oil",
            title = "روغن هیدرولیک فرمان",
            category = ServiceCategories.ENGINE,
            iconKey = "steering",
            description = "حفظ نرمی فرمان و جلوگیری از آسیب به پمپ و جعبه فرمان هیدرولیک.",
            standardIntervalKm = 50000,
            standardIntervalMonths = 36
        ),
        ServiceTemplate(
            key = "ignition_wires",
            title = "وایر شمع و کوئل",
            category = ServiceCategories.BELTS,
            iconKey = "spark",
            description = "بررسی برق‌دزدی وایرها و تعویض دوره‌ای برای احتراق کامل موتور.",
            standardIntervalKm = 40000,
            standardIntervalMonths = 36
        ),
        ServiceTemplate(
            key = "battery",
            title = "باتری خودرو",
            category = ServiceCategories.ELECTRICAL_OTHER,
            iconKey = "battery",
            description = "تست ولتاژ دینام و سلامت باتری به‌ویژه پیش از شروع فصل سرما و گرما.",
            standardIntervalKm = 50000,
            standardIntervalMonths = 24
        ),
        ServiceTemplate(
            key = "wiper_blades",
            title = "تیغه برف‌پاک‌کن",
            category = ServiceCategories.ELECTRICAL_OTHER,
            iconKey = "wiper",
            description = "تیغه سالم در بارندگی دید واضح ایجاد می‌کند و از خط افتادن شیشه جلوگیری می‌کند.",
            standardIntervalKm = 20000,
            standardIntervalMonths = 12
        ),
        ServiceTemplate(
            key = "ac_service",
            title = "سرویس کولر و شارژ گاز",
            category = ServiceCategories.ELECTRICAL_OTHER,
            iconKey = "ac",
            description = "بررسی نشتی گاز، روغن کمپرسور و شستشوی کندانسور پیش از تابستان.",
            standardIntervalKm = 30000,
            standardIntervalMonths = 24
        )
    )

    fun createServicesForVehicle(vehicleId: Long, presetId: String): List<ServiceItem> {
        val preset = carPresets.find { it.id == presetId } ?: carPresets.first()
        return templates.mapIndexed { index, template ->
            val standardKm = preset.defaultIntervalsOverride[template.key] ?: template.standardIntervalKm
            ServiceItem(
                vehicleId = vehicleId,
                key = template.key,
                title = template.title,
                category = template.category,
                iconKey = template.iconKey,
                description = template.description,
                standardIntervalKm = standardKm,
                activeIntervalKm = standardKm,
                standardIntervalMonths = template.standardIntervalMonths,
                activeIntervalMonths = template.standardIntervalMonths,
                lastServiceKm = null,
                lastServiceMillis = null,
                lastNote = "",
                isCustom = false,
                isCritical = template.isCritical,
                sortOrder = index
            )
        }
    }

    fun createDefaultRemindersForVehicle(vehicleId: Long): List<DocumentReminder> {
        return listOf(
            DocumentReminder(
                vehicleId = vehicleId,
                docType = "third_party_insurance",
                title = "بیمه شخص ثالث",
                expiryMillis = null,
                notifyDaysBefore = 30,
                note = "جریمه دیرکرد روزانه دارد؛ پیش از انقضا تمدید کنید."
            ),
            DocumentReminder(
                vehicleId = vehicleId,
                docType = "body_insurance",
                title = "بیمه بدنه",
                expiryMillis = null,
                notifyDaysBefore = 30,
                note = "تمدید با تخفیف عدم خسارت"
            ),
            DocumentReminder(
                vehicleId = vehicleId,
                docType = "technical_inspection",
                title = "معاینه فنی خودرو",
                expiryMillis = null,
                notifyDaysBefore = 20,
                note = "جلوگیری از جریمه دوربین‌های شهری"
            )
        )
    }

    fun defaultChecklistItems(): List<ChecklistItem> = listOf(
        ChecklistItem(title = "فشار باد ۴ چرخ و زاپاس", subtitle = "بررسی باد تایرها در حالت سرد پیش از حرکت", sortOrder = 0),
        ChecklistItem(title = "سطح روغن موتور و آب رادیاتور", subtitle = "بازدید مخزن انبساط و گیج روغن", sortOrder = 1),
        ChecklistItem(title = "مایع شیشه‌شوی و برف‌پاک‌کن", subtitle = "پر بودن مخزن شیشه‌شوی برای مسیرهای بین‌شهری", sortOrder = 2),
        ChecklistItem(title = "چراغ‌های جلو، عقب، ترمز و راهنما", subtitle = "اطمینان از سلامت همه چراغ‌ها در شب و مه‌گرفتگی", sortOrder = 3),
        ChecklistItem(title = "جک، آچار چرخ، مثلث خطر و کپسول آتش‌نشانی", subtitle = "تجهیزات ایمنی ضروری داخل صندوق عقب", sortOrder = 4),
        ChecklistItem(title = "مدارک خودرو (کارت ماشین، بیمه‌نامه، گواهینامه)", subtitle = "همراه داشتن مدارک معتبر پیش از سفر", sortOrder = 5)
    )
}
