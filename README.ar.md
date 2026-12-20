<div align="center" dir="rtl">

<p align="left" dir="ltr">
  <a href="README.md">English</a> · <strong>العربية</strong>
</p>

<img src="assets/brand/widget-lab-logo.svg" alt="شعار Widget Lab" width="290" />

<br />

<h3>استوديو تصميم وتخصيص ودجت أندرويد انطلاقاً من ملف JSON تعريفي</h3>

<p>
  استورد، تحقّق، خصّص بصرياً، وثبّت ودجت متحركة حقيقية على شاشة أندرويد الرئيسية من ملف <code>.widget.json</code> أو حزمة <code>.widgetpack</code> واحدة — كبيانات بحتة دون أي كود تنفيذي.
</p>

<p dir="ltr">
  <a href="https://abdullah4xx.github.io/widget-lab/?lang=ar"><img src="https://img.shields.io/badge/Website-Live%20Showcase-C5F36A?style=for-the-badge&labelColor=141617" alt="الموقع الرسمي" /></a>
  &nbsp;
  <a href="https://github.com/abdullah4xx/widget-lab/releases"><img src="https://img.shields.io/badge/Releases-Download%20APK-F2F4F3?style=for-the-badge&logo=android&logoColor=0B0C0D&labelColor=141617" alt="تحميل APK" /></a>
  &nbsp;
  <a href="#مواصفة-widget-spec-v1"><img src="https://img.shields.io/badge/Spec-widget--spec%20v1-A1AAA6?style=for-the-badge&labelColor=141617" alt="مواصفة widget-spec v1" /></a>
  &nbsp;
  <img src="https://img.shields.io/badge/Android-7.0%2B%20(SDK%2024--37)-69716D?style=for-the-badge&labelColor=141617" alt="أندرويد 7.0+" />
</p>

<br />

<a href="https://abdullah4xx.github.io/widget-lab/?lang=ar">
  <img src="assets/brand/widget-lab-banner.svg" alt="بانر Widget Lab" width="100%" />
</a>

<sub>
  معاينة SVG ثابتة متوافقة مع GitHub بالأعلى · <a href="https://abdullah4xx.github.io/widget-lab/?lang=ar">تصفّح العرض التفاعلي والمتحرك على الموقع الرسمي</a> أو استعرض ملف <a href="assets/brand/widget-lab-animated.svg"><code>widget-lab-animated.svg</code></a>.
</sub>

</div>

---

<div dir="rtl">

## المحتويات

- [نظرة عامة](#نظرة-عامة)
- [معرض الودجت وشاشات التطبيق الحقيقية](#معرض-الودجت-وشاشات-التطبيق-الحقيقية)
- [الإمكانات الأساسية](#الإمكانات-الأساسية)
- [كيف يعمل التطبيق](#كيف-يعمل-التطبيق)
- [مواصفة `widget-spec` v1](#مواصفة-widget-spec-v1)
- [التثبيت والبناء من المصدر](#التثبيت-والبناء-من-المصدر)
- [البنية الهندسية للمشروع](#البنية-الهندسية-للمشروع)
- [الخصوصية والصلاحيات](#الخصوصية-والصلاحيات)
- [المساهمة والترخيص](#المساهمة-والترخيص)

---

## نظرة عامة

تقيّد معظم تطبيقات الودجت المستخدم بقوالب جامدة أو تعتمد على بيئات تشغيل ثقيلة. يقدم **Widget Lab** منهجاً مختلفاً مبنياً بالكامل بلغة **Kotlin** و**Jetpack Compose**:

- **مواصفات بيانات بحتة (`widget-spec` v1)**: تصف ملفات JSON الأشكال الهندسية ومسارات SVG والنصوص والحركات والمتغيرات والربط بالبيانات الحية — بدون أي JavaScript أو HTML أو Kotlin أو تعبيرات حسابية أو روابط خارجية داخل ملفات الوصف.
- **محرك رسم حتمي ومتوافق مع نظام أندرويد**: يولّد الإطارات محلياً على المعالج ويديرها ضمن حد ذاكرة `Binder IPC` في أندرويد عبر `RemoteViews` و`ViewFlipper` (`WidgetLabProvider`) مع جدولة التحديث الدوري عبر `JobScheduler`.
- **واجهة استوديو داكنة احترافية (`Obsidian Creative Studio`)**: تصميم داكن دائم (`#0B0C0D`) مريح للعين باللغة العربية `RTL` مع خطوط محلية مضمّنة (`IBM Plex Sans Arabic` و`Inter` و`JetBrains Mono`).

---

## معرض الودجت وشاشات التطبيق الحقيقية

> جميع الصور التالية ملتقطة ومولّدة مباشرةً من واجهة التطبيق ومحرك الرسم الفعلي `WidgetRenderer`.

### نماذج ودجت مولّدة مباشرةً من المحرك

<table dir="rtl">
  <tr>
    <td align="center" width="50%">
      <img src="assets/screenshots/widget-github-snake.png" alt="ودجت ستريك GitHub والثعبان 4×2" width="100%" />
      <br />
      <sub><strong>ستريك GitHub + الثعبان (4×2)</strong> · شبكة 24×7 حقيقية مع ثعبان أحمر من 4 مقاطع متدرجة</sub>
    </td>
    <td align="center" width="50%">
      <img src="assets/screenshots/widget-dev-radar.png" alt="رادار المطور الشامل 4×2" width="100%" />
      <br />
      <sub><strong>رادار المطور الشامل (4×2)</strong> · ساعة، بطارية، شبكة مساهمات، ثعبان، وحلقة الستريك</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="assets/screenshots/widget-streak-compact.png" alt="ستريك GitHub مصغر 2×2" width="220" />
      <br />
      <sub><strong>ستريك GitHub مصغر (2×2)</strong></sub>
    </td>
    <td align="center" width="33%">
      <img src="assets/screenshots/widget-orbit-pulse.png" alt="مدار الطاقة والوقت 2×2" width="220" />
      <br />
      <sub><strong>مدار الطاقة والوقت (2×2)</strong></sub>
    </td>
    <td align="center" width="33%">
      <img src="assets/screenshots/widget-focus-wave.png" alt="بطاقة التركيز والأمواج 2×2" width="220" />
      <br />
      <sub><strong>بطاقة التركيز والأمواج (2×2)</strong></sub>
    </td>
  </tr>
  <tr>
    <td align="center" colspan="2">
      <img src="assets/screenshots/widget-toolbar-quick.png" alt="شريط أدوات سريع 4×1" width="460" />
      <br />
      <sub><strong>شريط أدوات سريع (4×1)</strong> · حالة البطارية والساعة والستريك الحالي</sub>
    </td>
  </tr>
</table>

### شاشات التطبيق (Obsidian Creative Studio)

<table dir="rtl">
  <tr>
    <td align="center" width="33%">
      <img src="assets/screenshots/screen-studio.png" alt="شاشة الاستوديو الرئيسية في Widget Lab" width="250" />
      <br />
      <sub><strong>مكتبة الاستوديو</strong> · بحث، فلاتر ذكية، معاينة على خلفيات متعددة، وتثبيت مباشر</sub>
    </td>
    <td align="center" width="33%">
      <img src="assets/screenshots/screen-editor.png" alt="شاشة محرر المتغيرات في Widget Lab" width="250" />
      <br />
      <sub><strong>محرر الخصائص الحي</strong> · شريط إطارات، قراءة حجم الإطار، ومنتقي ألوان HSV/Alpha/HEX</sub>
    </td>
    <td align="center" width="33%">
      <img src="assets/screenshots/screen-import.png" alt="شاشة الاستيراد والفحص في Widget Lab" width="250" />
      <br />
      <sub><strong>معالج الاستيراد الموجّه</strong> · 4 خطوات لملفات <code>.widget.json</code> و<code>.widgetpack</code> والحافظة والمشاركة</sub>
    </td>
  </tr>
</table>

---

## الإمكانات الأساسية

- **استوديو المكتبة والمعاينة الحية**: استعراض القوالب الثمانية المدمجة والودجت المستوردة، التصفية حسب (`الكل`، `متحرك`، `GitHub`، `مثبّت`، `2×2`، `4×2`)، فحص الشفافية على خلفيات (`شبكة`، `داكن`، `رمادي`، `فاتح`)، وتثبيت أو نسخ أو إعادة تسمية أو تصدير الملفات.
- **محرر خصائص ذكي وتلقائي**: يبني أدوات التحكم تلقائياً من حقل `params` ويصنفها في مجموعات (`الألوان`، `المظهر`، `الأبعاد`، `الخطوط`، `التأثيرات`، `البيانات`، `متقدم`) مع منتقي ألوان دقيق بالشفافية والصيغة الست عشرية وزر تشغيل/إيقاف الإطارات.
- **استيراد مرن وفحص صارم للأخطاء**: يدعم اختيار ملفات `.widget.json` وحزم `.widgetpack` (بحد أقصى 8 ميجابايت / 64 ملفاً وحماية من ثغرات `zip-slip`)، واللصق من الحافظة، واستقبال نصوص المشاركة `ACTION_SEND` مع استخراج كتل ```` ```json ```` تلقائياً. ويجمع `SpecValidator` **جميع** الأخطاء مع مسارات `JSON Pointer` الدقيقة ويوفر زر **«نسخ إصلاح الأخطاء للذكاء الاصطناعي»**.
- **مصمم البرومبت (`Prompt Designer`)**: يولّد برومبت مختصراً ودقيقاً مقيّداً بمواصفة `widget-spec` v1 ومصادر البيانات المفعّلة وحدود الإطارات الخاصة بجهازك.
- **مزامنة GitHub بدون توكن**: يجلب مساهمات GitHub العامة عبر `HttpURLConnection` فقط باستخدام اسم المستخدم العام (`github.com/users/<username>/contributions`) دون تسجيل دخول أو مفاتيح سرية، مع تحديث دوري بالخلفية عبر `JobScheduler` (`15–360 دقيقة`).
- **التكامل الأصلي مع شاشة أندرويد الرئيسية**: يعتمد على `AppWidgetProvider` وشاشة إعداد قابلة لإعادة التهيئة (`WidgetConfigActivity`)، ويدعم زوايا النظام المدوّرة (Android 12+)، وأفعال النقر (`open_app`، `refresh`، `none`)، وخفض استهلاك الذاكرة عبر `RGB_565` للودجت المعتمة ضمن حدود `Binder IPC` (`1 MB`).
- **التشخيص وقياس الأداء**: يعرض مقاييس الشاشة واللانشر، ومعادلة ميزانية الإطارات (`6 × ScreenW × ScreenH × safetyFactor`)، واختبار سرعة رسم حي، وسجل أحداث قابل للبحث والتصفية.

---

## كيف يعمل التطبيق

1. **أنشئ أو استورد**: اختر ملف `.widget.json` أو حزمة `.widgetpack`، أو الصق الكود، أو شاركه مباشرةً من أي تطبيق ذكاء اصطناعي، أو جهّز برومبت متوافقاً من قسم **المصمم**.
2. **تحقّق بدقة**: يفحص `SpecValidator` البنية والحدود ومعرفات `$param` ومسارات SVG دون أي تنفيذ برمجي، ويوضح كل خطأ بموضعه الدقيق.
3. **خصّص بصرياً**: عدّل الألوان والشفافية واستدارة الزوايا والأبعاد من **المحرر** مع متابعة استهلاك الذاكرة لكل إطار.
4. **ثبّت على الشاشة الرئيسية**: اضغط **تثبيت** أو أضف **Widget Lab** من منتقي الودجت لعرض الإطارات عبر `RemoteViews` و`ViewFlipper`.

---

## مواصفة `widget-spec` v1

ملف المواصفة هو كائن JSON صارم يصف البيانات والطبقات بترتيب الرسم من الأسفل إلى الأعلى:

</div>

```json
{
  "format": "widget-spec",
  "version": 1,
  "name": "GitHub Snake",
  "size": { "cols": 4, "rows": 2 },
  "canvas": { "w": 400, "h": 200 },
  "fit": "contain",
  "background": "transparent",
  "opaque": false,
  "onTap": "refresh",
  "animation": { "fps": 12, "duration": 10, "loop": true },
  "params": {
    "accentColor": { "type": "color", "default": "#2EE555", "label": "لون الذروة" },
    "snakeColor": { "type": "color", "default": "#EE4044", "label": "لون الثعبان" }
  },
  "data": { "github": { "user": "$setting.github_user" } },
  "layers": [
    {
      "id": "contrib",
      "type": "grid",
      "x": 22,
      "y": 76,
      "source": "github.days",
      "weeks": 24,
      "cell": { "size": 12, "gap": 3, "radius": 2.6 },
      "emptyColor": "#303236",
      "colors": ["#303236", "#0E6B2E", "#169B3D", "#22C54A", "$accentColor"]
    },
    {
      "type": "snake",
      "eats": "contrib",
      "segments": 4,
      "color": "$snakeColor",
      "shrink": 0.14
    }
  ]
}
```

<div dir="rtl">

### العناصر والحدود المدعومة

| الفئة | المدعوم فعلياً في المحرك |
|---|---|
| **أنواع الطبقات (8)** | `rect`، `ellipse`، `line`، `path` (أوامر SVG: `M L H V C Q Z`)، `text` (`rtl`/`ltr`/`auto`، خط `sans`/`mono`، قص/تصغير/نقاط)، `image` (من مجلد `assets/` في `.widgetpack`)، `grid`، `snake` |
| **أنواع المتغيرات (5)** | `color`، `number`، `text`، `bool`، `choice` — تُربط عبر `$paramName` |
| **خصائص الحركة** | `opacity`، `x`، `y`، `scale`، `rotation`، `color` · التدرج: `linear`، `ease-in`، `ease-out`، `ease-in-out` · التكرار: `none`، `repeat`، `pingpong` |
| **البيانات الحية** | `{github.days}`، `{github.user}`، `{github.streak.current}`، `{github.streak.longest}`، `{github.total}`، `{github.today}`، `{github.stale}`، `{time.hour}`، `{time.minute}`، `{time.second}`، `{time.date}`، `{time.weekday}`، `{battery.level}`، `{battery.charging}`، `$setting.github_user` |
| **أفعال النقر (`onTap`)** | `open_app`، `refresh`، `none` |
| **الحدود الأمنية للمحرك** | حجم JSON `≤ 512 KB` · حزمة `.widgetpack` `≤ 8 MB` و`≤ 64` ملفاً · `≤ 200` طبقة · أبعاد `≤ 2048 × 2048` · `≤ 50` متغير · `≤ 30 FPS` · `≤ 2000` أمر SVG |

---

## التثبيت والبناء من المصدر

### الخيار الأول: تحميل ملف APK الجاهز
يمكنك تنزيل أحدث نسخة APK مباشرةً من قسم **[GitHub Releases](https://github.com/abdullah4xx/widget-lab/releases)** (يُبنى ويُنشر تلقائياً عبر `.github/workflows/release.yml` عند الدفع إلى `main` أو عند وسم `v*`).

### الخيار الثاني: البناء محلياً
المتطلبات: **JDK 17** مع Android SDK (`compileSdk 37` / `minSdk 24`).

</div>

```bash
# بناء ملف APK للتجربة
./gradlew :app:assembleDebug

# تشغيل اختبارات الوحدة وRobolectric
./gradlew :app:testDebugUnitTest
```

<div dir="rtl">

> **ملاحظة لإعداد GitHub Pages**: ينشر ملف `.github/workflows/pages.yml` مجلد `./docs` عبر GitHub Actions. تأكد من ضبط **Settings → Pages → Build and deployment → Source** على خيار **GitHub Actions** في إعدادات المستودع.

---

## البنية الهندسية للمشروع

</div>

```text
widget-lab/
├── app/src/main/java/com/example/
│   ├── data/        التخزين المحلي للودجت والإعدادات وذاكرة GitHub وسجل الأحداث
│   ├── engine/      SpecValidator، ExpressionResolver، TimelineEvaluator، SnakeEngine،
│   │                SvgPathParser، WidgetRenderer، WidgetPackReader، PromptBuilder، BuiltInExamples
│   ├── net/         GithubFetcher (جلب صفحة مساهمات GitHub العامة عبر HttpURLConnection)
│   ├── widget/      WidgetLabProvider، WidgetFrameUpdater، WidgetConfigActivity
│   ├── work/        WidgetRefreshJobService (التحديث الخلفي عبر JobScheduler)
│   └── ui/          نظام Obsidian Creative Studio ومكونات الواجهة والشاشات الكاملة
├── assets/
│   ├── brand/       الشعار والأيقونة والبانر الثابت والنسخة المتحركة SVG
│   ├── screenshots/ لقطات حقيقية لشاشات التطبيق والودجت المولّدة من المحرك
│   └── social/      صورة المشاركة الاجتماعية Open Graph (1200×630)
├── docs/            الموقع الرسمي ثنائي اللغة (العربية / الإنجليزية) على GitHub Pages
└── .github/workflows/
    ├── release.yml  بناء APK ونشره تلقائياً في Releases
    └── pages.yml    نشر الموقع من مجلد ./docs عبر GitHub Actions
```

<div dir="rtl">

---

## الخصوصية والصلاحيات

- **أقل صلاحيات ممكنة**: يستخدم التطبيق صلاحيتي `INTERNET` و`ACCESS_NETWORK_STATE` فقط وقت التثبيت.
- **بدون تتبع أو تحليلات**: لا يحتوي التطبيق على أي حزم إعلانية أو تحليلات سلوكية.
- **بدون تسجيل دخول أو مفاتيح سرية**: بيانات GitHub تُقرأ من الصفحة العامة فقط.
- **لا تنفيذ برمجي من الملفات**: جميع ملفات `.widget.json` و`.widgetpack` تُعامل كبيانات خام مع فحص `zip-slip` وحدود الحجم.

---

## المساهمة والترخيص

نرحب بالمساهمات وتقارير الأخطاء واقتراحات قوالب `widget-spec` v1 جديدة عبر Issues وPull Requests على [GitHub](https://github.com/abdullah4xx/widget-lab).

قبل إرسال تعديلات على المحرك أو التحقق:
1. حافظ على الطبيعة التصريحية البحتة للمواصفة (دون أي كود قابل للتنفيذ).
2. شغّل `./gradlew :app:testDebugUnitTest` و`./gradlew :app:assembleDebug` للتأكد من سلامة البناء والاختبارات.

**الترخيص**: لا يتضمن المستودع حالياً ملف `LICENSE` معلناً؛ وتبقى حقوق المشروع لصاحب المستودع ما لم يُضف ملف ترخيص صريح.

</div>
