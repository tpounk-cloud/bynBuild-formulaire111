استمارة بريد الجزائر - مشروع Android

طريقة بناء الـ APK:
1. ثبّت Android Studio (Ladybug أو أحدث).
2. File > Open ثم اختر مجلد formulaire_apk.
3. انتظر Gradle Sync حتى يخلص (أول مرة يحمّل المكتبات).
4. من القائمة: Build > Build Bundle(s) / APK(s) > Build APK(s).
5. الملف يطلع في: app/build/outputs/apk/debug/app-debug.apk
6. انقله للهاتف وثبّته (فعّل "تثبيت من مصادر غير معروفة").

ملاحظات:
- الصفحة محفوظة داخل التطبيق (assets/index.html)، تشتغل بدون تغيير.
- الخطوط الخارجية (Google Fonts) تحتاج إنترنت.
- الحد الأدنى: Android 10.
- لنشر التطبيق على Google Play تحتاج توقيع Release (Build > Generate Signed Bundle).
- اسم الحزمة dz.poste.formulaire قابل للتغيير في app/build.gradle.kts.
