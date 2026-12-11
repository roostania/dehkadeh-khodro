# Room Database
-keepattributes *Annotation*
-keepclassmembers class * {
    @androidx.room.Entity <methods>;
}
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Cafe Bazaar Poolakey & AIDL Billing
-keep class ir.cafebazaar.poolakey.** { *; }
-keep interface ir.cafebazaar.poolakey.** { *; }
-keep class com.farsitel.bazaar.** { *; }
-keep interface com.farsitel.bazaar.** { *; }
-keep class com.android.vending.billing.** { *; }
-keep interface com.android.vending.billing.** { *; }
-keepclassmembers class * implements android.os.IInterface {
    <methods>;
}
-dontwarn ir.cafebazaar.poolakey.**
