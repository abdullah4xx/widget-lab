<div align="center">

<img src="docs/assets/icon.png" alt="Widget Lab" width="84" height="84" />

# Widget Lab

**حوّل ملف `JSON` بسيط إلى ودجت أندرويد حقيقية على الشاشة الرئيسية.**

<br />

<img src="docs/assets/github-snake-demo.svg" alt="معاينة حية لودجت مساهمات GitHub مع الثعبان" width="600" />

<br /><br />

<a href="../../releases/latest"><img src="https://img.shields.io/badge/Download-APK%20Release-181818?style=for-the-badge&logo=android&logoColor=white" alt="تحميل APK" /></a>
&nbsp;
<a href="#widget-spec-v1"><img src="https://img.shields.io/badge/Spec-widget--spec%20v1-333333?style=for-the-badge" alt="صيغة الملف" /></a>
&nbsp;
<img src="https://img.shields.io/badge/UI-Arabic%20RTL-525252?style=for-the-badge" alt="عربي RTL" />

</div>

---

### لماذا Widget Lab؟

معظم تطبيقات الودجت تجبرك على قوالب جامدة أو محرر معقد. **Widget Lab** يبقي الأمر أبسط:

1. تكتب أو تستورد ملف **`.widget.json`** (بيانات فقط، بلا كود).
2. التطبيق يتحقق من الملف، ويعرض لك **معاينة حية** على خلفيات متعددة.
3. تعدّل الألوان والشفافية والأحجام من داخل التطبيق.
4. تثبّت الودجت **حقيقية** على الشاشة الرئيسية عبر `AppWidgetProvider` و`RemoteViews`.

---

### أبرز ما يقدمه التطبيق

- **ودجت مساهمات GitHub + الثعبان** — شبكة `24×7` حقيقية باسم المستخدم العام فقط (بدون توكن أو تسجيل دخول) مع ثعبان أحمر من 4 مقاطع متدرجة الحجم يأكل المربعات ويعيد الدورة.
- **استيراد مرن وآمن** — من منتقي الملفات، أو الحافظة، أو المشاركة من أي تطبيق آخر، مع أخطاء واضحة بمسار JSON.
- **تحكم كامل بالشفافية والألوان** — ألوان جاهزة + شريط شفافية مباشر + معاينة على خلفيات فاتحة وداكنة وشبكية.
- **متوافق مع إرشادات أندرويد** — معاينة حقيقية في منتقي الودجت، زوايا مدوّرة للنظام (Android 12+)، ودعم التحجيم (`4×1`، `2×2`، `4×2`).
- **برومبت مختصر** — ينسخ لك وصف اللغات والصيغة المدعومة فقط لإنتاج ملفات متوافقة من أي نموذج ذكاء اصطناعي.
- **هادئ ومريح للعين** — واجهة عربية RTL بنظام ألوان أحادي (أسود مطفي، أبيض ناعم، وتدرجات رمادي محايدة) في الوضعين الفاتح والداكن.

---

### `widget-spec` v1

ملفات الودجت **وصف بيانات فقط** (لا JavaScript، لا Kotlin، لا HTML، لا روابط خارجية).

```json
{
  "format": "widget-spec",
  "version": 1,
  "name": "GitHub Snake",
  "size": { "cols": 4, "rows": 2 },
  "canvas": { "w": 400, "h": 200 },
  "background": "#1D1E20",
  "opaque": true,
  "data": { "github": { "user": "$setting.github_user" } },
  "layers": [
    {
      "id": "contrib",
      "type": "grid",
      "source": "github.days",
      "weeks": 24,
      "cell": { "size": 12, "gap": 3, "radius": 2.6 },
      "emptyColor": "#303236",
      "colors": ["#303236", "#165B2A", "#198038", "#24A148", "#34C759"]
    },
    { "type": "snake", "eats": "contrib", "segments": 4, "color": "#EE4044", "shrink": 0.14 }
  ]
}
```

| العنصر | المدعوم |
|---|---|
| **اللغات / الصيغ** | `JSON` · مسارات `SVG` (`M L H V C Q Z`) · `#RGB` / `#RRGGBB` / `#RRGGBBAA` · UTF-8 RTL |
| **الطبقات** | `rect` · `ellipse` · `line` · `path` · `text` · `image` · `grid` · `snake` |
| **البيانات الحية** | `github.*` · `time.*` · `battery.*` · `setting.github_user` |
| **التخزين والربط** | `$param` للقيم القابلة للتعديل · `{source.path}` للبيانات الحية |

---

### التثبيت والتشغيل

**تحميل APK مباشرة**  
من تبويب **[Releases](../../releases)** — يُبنى التطبيق ويُنشر تلقائياً عند كل تحديث عبر GitHub Actions.

**بناء محلي**
```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

**تفعيل صفحة العرض (GitHub Pages)**  
افتح **Settings → Pages → Build and deployment → Source** واختر **GitHub Actions** (أو `Deploy from a branch` → `main` / `/docs`).

---

### هيكل المشروع

```text
app/src/main/java/com/example/
├── data/      التخزين المحلي، الإعدادات، والسجل
├── engine/    تحليل widget-spec، التحقق، محرك الرسم، الثعبان، GitHub، وباني البرومبت
├── widget/    AppWidgetProvider، RemoteViews، والتحجيم (Android 12+)
├── work/      التحديث الخلفي عبر JobScheduler
└── ui/        Jetpack Compose (Material 3 · Arabic RTL · Monochrome)

docs/          صفحة الهبوط التفاعلية (GitHub Pages)
.github/       سير عمل البناء والنشر التلقائي (APK Release + Pages)
```

---

### الخصوصية والصلاحيات

- الصلاحيات المستخدمة فقط: `INTERNET` و`ACCESS_NETWORK_STATE`.
- لا تسجيل دخول، لا مفاتيح سرية، لا تنفيذ كود خارجي من ملفات الودجت.
