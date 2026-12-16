# CrowWire

استوديو عربي لتصميم واجهات التطبيقات ومخططات التدفق على Android، مبني أصليًا بـ Kotlin وJetpack Compose.

## المزايا
- إدارة مشاريع محلية مع بحث ونسخ عميق وحذف آمن.
- معالج إنشاء مشروع من ثلاث خطوات.
- محرر Wireframe مع عناصر قابلة للتعديل وحفظ تلقائي.
- مخطط تدفق تفاعلي مع سحب الشاشات وربط سريع.
- معاينة تفاعلية مع سجل تنقل ومحاكاة API.
- تصدير Markdown + Mermaid وJSON وUser Stories.
- واجهة عربية RTL وتصميم داكن متوافق مع الهواتف.

## التقنية
- Kotlin 2.0.20 وJetpack Compose BOM 2024.09.03.
- MVVM وHilt وRoom وNavigation Compose type-safe.
- minSdk 26 وtargetSdk 35 وJava 17.

## البناء محليًا
يتطلب Android SDK 35 وJDK 17 وGradle 8.9:

```bash
gradle :app:assembleDebug
```

ملف APK يظهر في:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## البناء عبر GitHub Actions
ارفع المشروع إلى GitHub. عند كل push أو تشغيل يدوي من `workflow_dispatch` سيبني الـ workflow ملف APK ويرفعه كـ artifact باسم `CrowWire-debug`.

## الاختبارات
```bash
gradle :app:testDebugUnitTest
gradle :app:connectedDebugAndroidTest
```

اختبارات DAO تحتاج جهازًا أو محاكيًا متصلًا.

## ملاحظات
- التطبيق يعمل دون إنترنت ولا يطلب صلاحية `INTERNET`.
- لا توجد مفاتيح API أو ملفات توقيع مطلوبة للبناءDebug.
- لإصدار Release للإنتاج، أضف keystore خاصًا بك ووقّع الحزمة.
