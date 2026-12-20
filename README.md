<div align="center">

<img src="docs/assets/icon.png" alt="Widget Lab Icon" width="96" height="96" />

# Widget Lab

**استيراد وتخصيص وتثبيت ودجت أندرويد حية على الشاشة الرئيسية من ملف وصف بسيط**

[![Platform](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-1C1C1C?style=flat-square)](#)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-333333?style=flat-square)](#)
[![Spec](https://img.shields.io/badge/Format-widget--spec%20v1-525252?style=flat-square)](#صيغة-widget-spec-v1)
[![UI](https://img.shields.io/badge/UI-Arabic%20RTL%20·%20Monochrome-737373?style=flat-square)](#)

<br />

<img src="docs/assets/hero.jpg" alt="Widget Lab Showcase" width="100%" />

</div>

---

## نظرة عامة

**Widget Lab** هو تطبيق أندرويد شخصي يتيح لك تحويل ملف وصف بيانات بسيط (`.widget.json` أو `.widgetpack`) إلى **ودجت حقيقية** على الشاشة الرئيسية مع بيانات حية وحركة متصلة، دون كتابة أي كود أو تشغيل سكريبتات داخل ملف الودجت.

صُممت الواجهة بهدوء تام وبنظام ألوان أحادي مريح للعين يعتمد على درجات **الأسود المطفي والأبيض الناعم والرمادي المحايد** في الوضعين الفاتح والداكن.

---

## المزايا الأساسية

| الميزة | الوصف |
|---|---|
| **استيراد مرن وآمن** | استورد ملف `.widget.json` من منتقي الملفات، أو لصق من الحافظة، أو المشاركة من أي تطبيق آخر مع فحص فوري للأخطاء ومسارات JSON. |
| **ودجت حقيقية على الشاشة الرئيسية** | مبنية عبر `AppWidgetProvider` و`RemoteViews` مع دعم زوايا النظام المدوّرة (Android 12+) والتحجيم المرن ومعاينة حقيقية داخل منتقي الودجت. |
| **ودجت GitHub Snake المميّزة** | لوحة مساهمات GitHub بـ 24 أسبوعاً مع ثعبان أحمر من 4 مقاطع متدرجة الحجم يأكل المربعات عموداً بعمود ويعيد الدورة، بمجرد إدخال اسم الحساب العام. |
| **محرر ألوان وشفافية فوري** | توليد أدوات التحكم تلقائياً من `params` مع معاينة حية على خلفيات متعددة وتبديل شفافية دقيق دون إعادة توليد الملف. |
| **برومبت مختصر للذكاء الاصطناعي** | يولّد برومبت خفيفاً ومباشراً يذكر اللغات والصيغة المدعومة (`JSON` و`SVG paths` و`widget-spec v1`) ومصادر البيانات فقط. |
| **عمل بدون إنترنت وتشخيص** | يحتفظ بآخر بيانات محلية ويعرض شاشة تشخيص لقياس سرعة الرسم وحدود الجهاز. |

<br />

<div align="center">
  <img src="docs/assets/bento.jpg" alt="Modular Widget Layout System" width="100%" />
</div>

---

## صيغة `widget-spec` v1

ملفات الودجت هي **بيانات وصفية فقط** (لا كود تنفيذي ولا روابط خارجية):

- **اللغات والمعايير:** `JSON` قياسي · مسارات `SVG` الفرعية (`M / L / H / V / C / Q / Z`) · ألوان `#RGB / #RRGGBB / #RRGGBBAA` · نصوص UTF-8 مع دعم RTL.
- **الحقول الإلزامية:** `format` (`"widget-spec"`) · `version` (`1`) · `name` · `size` (`cols`, `rows` بين 1 و6) · `layers`.
- **الطبقات المدعومة:** `rect` · `ellipse` · `line` · `path` · `text` · `image` · `grid` · `snake`.
- **مصادر البيانات الحية:** `github.*` · `time.*` · `battery.*` · `setting.github_user`.
- **الربط:** `$param` للقيم القابلة للتعديل، و`{source.path}` للبيانات الحية.

---

## التحميل والتشغيل

### 1) تحميل APK جاهز
انتقل إلى صفحة **[Releases](../../releases)** لتحميل أحدث إصدار APK وتثبيته مباشرة على جهازك (Android 7.0+).

### 2) البناء من السورس كود
```bash
./gradlew :app:assembleDebug
```
لتشغيل الاختبارات المحلية (Robolectric + Unit Tests):
```bash
./gradlew :app:testDebugUnitTest
```

### 3) النشر التلقائي على GitHub Releases وGitHub Pages
يتضمن المستودع ملف [`.github/workflows/release-and-pages.yml`](.github/workflows/release-and-pages.yml) الذي يقوم تلقائياً بـ:
1. نشر صفحة الهبوط التفاعلية من مجلد `docs/` إلى **GitHub Pages** عند كل دفع إلى الفرع الرئيسي (`main`).
2. بناء ملف `APK` ونشره في **GitHub Releases** عند دفع وسم إصدار مثل:
```bash
git tag v1.0.0
git push origin v1.0.0
```
أو تشغيله يدوياً في أي وقت من تبويب **Actions** عبر `workflow_dispatch`.

> لتفعيل GitHub Pages لأول مرة: افتح **Settings → Pages → Source** واختر **GitHub Actions**.

---

## البنية المعمارية

```text
app/src/main/java/com/example/
├── data/       # حفظ الودجت، الإعدادات، السجل، والتخزين المؤقت
├── engine/     # محلل widget-spec v1، مدقق الأخطاء، محرك الرسم، الثعبان، GitHub parser، وباني البرومبت
├── widget/     # AppWidgetProvider، تحديث RemoteViews، التهيئة، ودعم Android 12+ sizing
├── work/       # التحديث الخلفي عبر JobScheduler
└── ui/         # واجهة Jetpack Compose (Material 3، RTL عربي، ألوان أحادية هادئة)
```

---

## الخصوصية والأمان

- لا يطلب التطبيق توكن GitHub أو تسجيل دخول — يقرأ فقط صفحة المساهمات العامة باسم المستخدم.
- أقل قدر من الصلاحيات (`INTERNET` و`ACCESS_NETWORK_STATE` فقط).
- لا يتم تنفيذ أي كود قادم من ملفات الودجت المستوردة.
