# تمرین پرداخت با AIDL در Android TV

در این تمرین کلاینت و سرویس پرداخت دو اپ جدا با دو UID مستقل‌اند. با زدن OK روی «Buy Premium»، کلاینت متد `buy("premium")` را صدا می‌زند. سرویس خرید را در حافظهٔ خودش ثبت می‌کند. با از بین رفتن سرویس این وضعیت پاک می‌شود. هیچ درخواست شبکه یا پرداخت واقعی انجام نمی‌شود.

| مسیر | نقش |
| --- | --- |
| [کلاینت](app/src/main/java/com/example/androidtvtest/MainActivity.kt) | نمایش UI، اتصال به اپ دوم و نشان دادن جواب |
| [قرارداد مشترک](shared-aidl/com/example/androidtvtest/IPaymentService.aidl) | هر دو ماژول همین فایل را کامپایل می‌کنند. |
| [سرویس لانچر](launcher/src/main/java/com/example/androidtvtest/launcher/PaymentService.kt) | بررسی مجوز فراخواننده و اجرای خرید آزمایشی |

در [مانیفست لانچر](launcher/src/main/AndroidManifest.xml) مجوز `com.example.androidtvtest.permission.PAYMENT` با سطح `signature` تعریف شده و روی سرویس اعمال می‌شود. [مانیفست کلاینت](app/src/main/AndroidManifest.xml) همان مجوز را درخواست می‌کند. در این نمونه هر دو APK با یک کلید دیباگ امضا می‌شوند. کلاینت هم پیش از اتصال امضای لانچر را بررسی می‌کند.

## اجرا روی امولاتور

در Android Studio ابتدا Gradle Sync را انجام بده. ماژول `:launcher` فقط سرویس دارد و صفحه یا آیکن مستقل ندارد. برای نصب از Android Studio در تنظیمات اجرای آن، گزینهٔ Launch را روی Nothing بگذار. سپس `:app` را در حالت `debug` اجرا کن.

برای اجرای همان مراحل از ترمینال در پوشهٔ پروژه، ابتدا شناسهٔ امولاتور TV را پیدا کن.

```bash
adb devices
./gradlew :launcher:assembleDebug :app:assembleDebug :app:assembleNoPermission
```

در دستورهای زیر شناسهٔ امولاتور TV خودت را برای `TV` بگذار.

```bash
TV=emulator-5554
adb -s "$TV" install -r launcher/build/outputs/apk/debug/launcher-debug.apk
adb -s "$TV" install -r app/build/outputs/apk/debug/app-debug.apk
adb -s "$TV" shell am start -n com.example.androidtvtest/.MainActivity
adb -s "$TV" shell pm list packages -U com.example.androidtvtest
```

پس از نمایش `Connected` دو بار روی خرید بزن. بار اول `Payment successful` و بار دوم `Already purchased` می‌بینی. در Logcat با `tag:PaymentService` شناسهٔ هر دو اپ را موقع خرید ببین.

## آزمایش رد مجوز

حالت `noPermission` همان کلاینت را با همان امضا و [بدون درخواست مجوز پرداخت](app/src/noPermission/AndroidManifest.xml) می‌سازد. روی همان امولاتور جایگزین نسخهٔ عادی می‌شود.

```bash
adb -s "$TV" install -r app/build/outputs/apk/noPermission/app-noPermission.apk
adb -s "$TV" shell am start -n com.example.androidtvtest/.MainActivity
```

باید `Permission denied` ببینی. اگر خود لانچر نصب نباشد، پیام `Launcher not installed` نمایش داده می‌شود. بعد از نصب لانچر با `Retry connection` دوباره وصل شو.

در پایان نسخهٔ مجاز کلاینت را برگردان.

```bash
adb -s "$TV" install -r app/build/outputs/apk/debug/app-debug.apk
adb -s "$TV" shell am start -n com.example.androidtvtest/.MainActivity
```
