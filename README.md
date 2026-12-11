# Dehkadeh Khodro (دهکده خودرو)

**Smart Car Maintenance & Service Cockpit for Android 10+ Car Head Units**  
Developed by **Jam Mechatronics Dehkadeh (جم مکاترونیک دهکده)** — [villagemeg.ir](https://villagemeg.ir)

---

## Overview (English)

**Dehkadeh Khodro** is a native Android (Kotlin + Jetpack Compose + Room) automotive maintenance assistant designed specifically for **Android 10+ car multimedia head units** (`minSdk = 26`, `targetSdk = 34`, landscape-first with full adaptive support for any screen size).

### Key Features
- **Driver-First Paged Cockpit UI:** Large, high-contrast status cards (`OK`, `Due Soon`, `Overdue`, `Not Recorded`) with effortless **Next / Previous Page** controls.
- **Automotive Numeric Keypad:** Oversized touch keypad with quick `+100 / +500 / +1000 / +5000` buttons for updating odometer and service readings directly on a car touchscreen.
- **20 Standard Services + Iranian Vehicle Presets:** Pre-configured factory intervals (Engine Oil, Oil/Air/Cabin/Fuel Filters, Timing Belt, Spark Plugs, Brake Pads, Gearbox Oil, Coolant, Battery, Tires, etc.) with presets for Iranian vehicles.
- **Manual Interval Editing & Single-Item Standard Reset:** Customize any service interval manually and reset individual services (or all services) back to factory standard with one tap.
- **Quick Batch Service Entry:** Log multiple services together in one tap (e.g., full oil-change package).
- **Documents, History & Driver Tools:** Jalali (Shamsi) calendar reminders for Third-party Insurance, Body Insurance, and Technical Inspection; cost history; pre-trip checklist; dashboard warning lights guide; multi-vehicle support; Day/Night cockpit theme; JSON backup/restore.
- **Cafe Bazaar Monetization (Poolakey):** 60-day (2-month) free trial + Cafe Bazaar in-app purchase (`50,000 Toman`) and purchase restoration.

### Tech Stack
- **Language & UI:** Kotlin, Jetpack Compose, Material 3 (`Vazirmatn` Persian font)
- **Database & State:** Room (SQLite), Coroutines, `StateFlow`
- **Billing:** Cafe Bazaar Poolakey SDK (`2.2.0`)
- **Tests:** JUnit 4 unit tests (`ServiceCalculatorTest`, `JalaliCalendarTest`, `NumberFormatterTest`, `LicenseEvaluatorTest`)

---

## معرفی فارسی (دهکده خودرو)

اپلیکیشن اندرویدی **«دهکده خودرو»** یک دستیار جامع نگهداری و سرویس دوره‌ای خودرو است که به‌طور اختصاصی برای **مانیتورها و ضبط‌های اندرویدی خودرو (اندروید ۱۰ و بالاتر)** طراحی شده و با هر ابعاد نمایشگر (افقی و عمودی، با اولویت نمایشگر افقی) کاملاً سازگار است.

### امکانات کلیدی
- **پنل وضعیت در یک نگاه و صفحه‌بندی‌شده:** کارت‌های بزرگ و خوانا با دکمه‌های بزرگ **صفحه قبل / صفحه بعد** بدون نیاز به اسکرول‌های ریز هنگام رانندگی.
- **صفحه‌کلید لمسی اختصاصی خودرو:** ورود سریع کیلومتر فعلی و کیلومتر سرویس‌ها با دکمه‌های بزرگ و کلیدهای افزودن سریع.
- **۲۰ سرویس استاندارد خودرو + پروفیل خودروهای ایران:** دارای استانداردهای پیش‌فرض کارخانه برای روغن موتور، فیلترها، تسمه تایم، شمع، لنت، واسکازین، ضدیخ، لاستیک، باتری و غیره، همراه با امکان افزودن سرویس دلخواه.
- **تغییر دستی استانداردها و بازگشت تک‌به‌تک به عدد استاندارد:** امکان تغییر بازه هر سرویس به‌صورت دستی و بازگرداندن **تک‌به‌تک** یا **یکجا** به اعداد استاندارد کارخانه.
- **ثبت چند سرویس همزمان:** ثبت سریع پکیج تعویض روغن و چندین سرویس به‌صورت یکجا در یک مراجعه به تعمیرگاه.
- **یادآور بیمه و معاینه فنی با تقویم شمسی:** شمارش روزهای باقی‌مانده بیمه شخص ثالث، بیمه بدنه و معاینه فنی، به همراه تاریخچه هزینه‌ها، چک‌لیست پیش از سفر، راهنمای چراغ‌های هشدار داشبورد، پشتیبانی از چند خودرو و پشتیبان‌گیری JSON.
- **فروش و دوره آزمایشی در کافه‌بازار:** دارای **۲ ماه (۶۰ روز) تست رایگان** و خرید دائمی درون‌برنامه‌ای از طریق **کافه‌بازار (Poolakey)**.

### راهنمای انتشار در کافه‌بازار
برای تنظیم کلید RSA کافه‌بازار، فایل امضای `Release` و ساخت `AAB / APK` نهایی، فایل [`راهنمای_انتشار_کافه_بازار.md`](راهنمای_انتشار_کافه_بازار.md) را مطالعه کنید.
