# باشگاه چی (BashgahChi) — دستیار هوشمند بدنسازی، تغذیه و پایش سلامت

<div align="center">

![Version](https://img.shields.io/badge/Version-11-FFD54F?style=for-the-badge)
![Platform](https://img.shields.io/badge/Platform-Android%20(Kotlin%20%2B%20Compose)-1565C0?style=for-the-badge&logo=android)
![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20Offline--First-00E676?style=for-the-badge)
![AI](https://img.shields.io/badge/AI-Gemini%20(Firebase%20AI)%20%2B%20OpenAI-00838F?style=for-the-badge)

**دستیار هوشمند بدنسازی با رابط سه‌بعدی مدرن، منوی یکپارچه بدون تب، تفکیک خودکار PDF و عکس برنامه مربی، کالری‌شماری علمی (MET + USDA) و آپدیت تفاضلی گوگل‌پلی.**

</div>

---

## 📸 تصاویر بخش‌های اصلی برنامه (Screenshots)

| صفحه اصلی و منوی یکپارچه (بدون تب) | برنامه ورزشی، اسکنر PDF/عکس و تایمر | برنامه غذایی و کالری‌شمار USDA |
| :---: | :---: | :---: |
| <img src="docs/screenshots/main_hub.jpg" width="240" alt="صفحه اصلی باشگاه چی" /> | <img src="docs/screenshots/workout_plan.jpg" width="240" alt="برنامه ورزشی و اسکنر PDF" /> | <img src="docs/screenshots/nutrition_diet.jpg" width="240" alt="برنامه غذایی و کالری شمار" /> |

| برنامه مکمل، دارو و ویتامین‌ها | بانک حرکات بدنسازی (عکس و فیلم آموزشی) |
| :---: | :---: |
| <img src="docs/screenshots/supplements.jpg" width="240" alt="برنامه مکمل و دارو" /> | <img src="docs/screenshots/exercise_bank.jpg" width="240" alt="بانک حرکات و فیلم آموزشی" /> |

> **یادداشت:** تصاویر بالا پیش‌نمایش‌های بصری طراحی‌شده از بخش‌های اصلی برنامه هستند (جهت حفظ حجم کم APK/AAB در پوشه `docs/screenshots/` قرار دارند و تاثیری روی حجم فایل نصبی ندارند).

---

## ✨ قابلیت‌های جدید نسخه ۱۱

- **گالری اسکرین‌شات‌های بخش‌های اصلی در `README.md`:** افزودن تصاویر معرفی ۵ بخش اصلی (منوی یکپارچه، برنامه ورزشی و اسکنر PDF/عکس، تغذیه و کالری‌شمار USDA، مکمل/دارو و بانک حرکات) به صورت خارج از `res/drawable/` برای حفظ حجم کم APK و پچ‌های تفاضلی.
- **به‌روزرسانی کامل محتوای درباره، راهنما و تنظیمات به نسخه ۱۱:** هماهنگی شماره نسخه طبیعی (`versionCode = 11` / `versionName = "11"`) در سراسر برنامه، سوالات متداول، تاریخچه تغییرات و فایل خروجی پشتیبان.
- **بهینه‌سازی مستمر و رفع خطاهای بیلد:** حفظ پایداری کامل بیلد Release (R8 Shrink) و اصلاحات امنیتی App Check برای گوشی‌های واقعی و گوگل‌پلی.

## 📜 تاریخچه نسخه‌های قبلی

### نسخه ۱۰ — حذف تب‌ها، منوی اصلی یکپارچه و تنظیمات اختصاصی هر بخش
- حذف کامل نوارهای تب پایین، کناری و تب‌های افقی داخلی (`Bottom3DNavBar`، `Side3DNavRail` و `FilterChip`).
- ایجاد `MainMenuHubScreen` با آمار زنده امروز، اسکن سریع PDF/عکس و منوی دو‌ستونه مرتب تمام بخش‌ها.
- افزودن `SectionTopHeader` با دکمه بازگشت و چرخ‌دنده (⚙) برای باز کردن تنظیمات اختصاصی هر بخش.
- تقسیم صفحه تنظیمات به ۶ دسته موضوعی مجزا و چیدمان آکاردئونی صفحه راهنما.

### نسخه ۹ — رفع خطای توکن App Check روی گوشی‌های واقعی و گوگل‌پلی
- استفاده خودکار از `RecaptchaAppCheckProviderFactory` روی گوشی‌های واقعی و بازیابی هوشمند توکن پس از اتصال اینترنت/VPN (`ensureValidAppCheckToken`).
- تقویت قوانین `proguard-rules.pro` برای کلاس‌های `firebase.appcheck` و `recaptchabase`.

### نسخه ۸ — تفکیک هوشمند برنامه کامل + چک‌لیست تعاملی + کالری‌شماری علمی
- استخراج خودکار تاریخ برنامه، نام ورزشکار، سن، وزن و قد از PDF (تا ۶ صفحه) و عکس برنامه.
- تفکیک خودکار **برنامه ورزشی**، **رژیم غذایی** و **مکمل/دارو** همراه با چک‌لیست تعاملی کنار هر حرکت، وعده و مکمل.
- محاسبه علمی کالری‌سوزی حرکات طبق **2024 Compendium of Physical Activities (MET)** و کالری غذاها طبق **USDA FoodData Central**.

### نسخه‌های ۱ تا ۷
- **نسخه ۷:** ارتقای کد نسخه و تایید بیلد Release برای گوگل‌پلی.
- **نسخه ۶:** شماره‌گذاری طبیعی نسخه‌ها (`versionName` بدون اعشار).
- **نسخه ۵:** اسکن عکس برنامه، فرم دستی پیشرفته (`ManualWorkoutBuilderDialog`) و نمایشگر عکس/فیلم حرکات (`ExerciseMediaDialog`).
- **نسخه ۴:** حذف ورود اجباری و انتقال ورود گوگل به صفحه پروفایل با پشتیبانی کامل آفلاین.
- **نسخه ۳:** آپدیت کم‌حجم تفاضلی گوگل‌پلی (`Play In-App Updates`) همراه با AAB Split (ABI + DPI) و R8 Shrink.
- **نسخه‌های ۱ و ۲:** استودیو AI دوگانه (Gemini + ChatGPT)، موتور صوتی و TTS، تقویم شمسی حضور و همگام‌سازی گام‌شمار/ساعت هوشمند.

---

## 🏗️ معماری پروژه

| پکیج | توضیح |
| :--- | :--- |
| `com.example.data.model` | مدل‌های دامنه، مسیرهای منو (`AppDestination`, `SettingsCategory`) و سندهای Firestore |
| `com.example.data.catalog` | بانک ۳۱+ حرکت (`ExerciseCatalog`) و موتور تطبیق و تخمین علمی کالری (`ProgramCatalogMatcher`) |
| `com.example.data.preferences` | ذخیره آفلاین با Jetpack DataStore Preferences و وضعیت چک‌لیست‌ها |
| `com.example.data.remote` | همگام‌سازی ابری Firestore و موتور دوگانه هوش مصنوعی (`DualAiRepository`) |
| `com.example.system` | آپدیت تفاضلی (`DeltaUpdateManager`)، موتور صوتی/TTS، رندر PDF، گام‌شمار و ناتیفیکشن |
| `com.example.ui.*` | کامپوننت‌های سه‌بعدی `Beveled3D`، صفحه اصلی یکپارچه (`MainMenuHubScreen`) و تنظیمات اختصاصی هر بخش |
| `com.example.viewmodel` | `GymViewModel` جهت مدیریت متمرکز وضعیت و جریان‌های واکنش‌گرا |

---

## 📦 اطلاعات فنی انتشار

- **Application ID:** `com.aistudio.bashgahchi.kxmpzq`
- **Namespace:** `com.example`
- **Min SDK / Target SDK:** `24` / `36`
- **Version:** `11` (`versionCode = 11`)
- **Build Optimizations:** R8 Minification + Resource Shrinking + ABI/DPI Splits (Play Delta Updates)
