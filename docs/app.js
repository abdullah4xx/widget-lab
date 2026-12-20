(() => {
  "use strict";

  const I18N = {
    en: {
      _title: "Widget Lab — Declarative Android Home-Screen Widget Studio",
      _desc: "Import, validate, visually customize, and pin animated Android home-screen widgets from a single pure-data widget-spec v1 JSON or .widgetpack archive.",
      skip_to_content: "Skip to main content",
      nav_showcase: "Showcase",
      nav_capabilities: "Capabilities",
      nav_workflow: "How It Works",
      nav_spec: "Widget Spec",
      nav_start: "Get Started",
      nav_download: "Download APK",
      lang_switch_label: "العربية",
      lang_pill: "AR",
      hero_pill: "Android 7.0+ · Kotlin · Jetpack Compose · widget-spec v1",
      hero_title: 'Declarative Android widgets,<br /><span class="title-muted">engineered from pure JSON.</span>',
      hero_lead: "Import <code>.widget.json</code> or <code>.widgetpack</code> archives, validate every pointer strictly with zero script execution, tune parameters visually in dark studio precision, and pin live animated widgets to your Android home screen.",
      cta_download: "Download APK Release",
      cta_explore_spec: "Explore widget-spec v1",
      cta_github: "View on GitHub",
      fact_1: "Zero JavaScript or external URLs inside specs",
      fact_2: "Public GitHub contributions without API tokens",
      fact_3: "RemoteViews ViewFlipper + Binder IPC budget guard",
      hero_svg_label: "LIVE DECLARATIVE PIPELINE",
      showcase_kicker: "AUTHENTIC OUTPUTS & STUDIO UI",
      showcase_title: "Built-in renderer outputs & real Obsidian Studio screens",
      showcase_desc: "Every widget and screenshot below comes straight from Widget Lab's Kotlin engine and Jetpack Compose interface. Click any screen or widget to inspect it full-size.",
      sim_title: "Interactive GitHub Snake Preview",
      sim_desc: "Preview how Widget Lab sweeps a 24×7 contribution grid with a 4-segment tapered snake across different launcher wallpapers.",
      bg_grid: "Grid",
      bg_dark: "Dark",
      bg_slate: "Slate",
      btn_replay: "Replay",
      gallery_screens_title: "Real Android App Screens (Obsidian Creative Studio)",
      gallery_zoom_hint: "Click any visual to zoom",
      cap_studio_t: "Studio Library",
      cap_studio_d: "Filter, search & live stage",
      cap_editor_t: "Parameter Editor",
      cap_editor_d: "Live scrubber & HSV controls",
      cap_import_t: "Guided Import",
      cap_import_d: "4-step validation workflow",
      gallery_widgets_title: "Built-in Templates Rendered by WidgetRenderer",
      w_snake_t: "GitHub Snake · 4×2",
      w_radar_t: "Dev Radar · 4×2",
      w_compact_t: "Compact Streak · 2×2",
      w_orbit_t: "Orbit Pulse · 2×2",
      w_focus_t: "Focus Wave · 2×2",
      w_toolbar_t: "Quick Toolbar · 4×1",
      cap_kicker: "ENGINEERING CAPABILITIES",
      cap_title: "Built for predictable rendering, not template lock-in",
      cap_desc: "Every feature below maps directly to verified Kotlin modules in the repository.",
      c1_t: "Declarative JSON & Hardened Packs",
      c1_d: "Accepts strict <code>.widget.json</code> files (≤ 512 KB) and <code>.widgetpack</code> ZIP archives (≤ 8 MB, ≤ 64 entries) with zip-slip checks, zero JavaScript, zero HTML, and zero external URL fetches inside specs.",
      c2_t: "Auto-Generated Parameter Studio",
      c2_d: "Every <code>params</code> key generates grouped sliders, switches, choice pills, text fields, and HSV/Alpha pickers alongside a multi-backdrop live stage and frame scrubber.",
      c3_t: "Full-List Validator & AI Fix Prompt",
      c3_d: "<code>SpecValidator</code> collects every issue in one pass with exact paths like <code>/layers/2/fill</code> and formats a ready-to-paste repair prompt for any LLM.",
      c4_t: "Public GitHub + Time & Battery Data",
      c4_d: "Reads public GitHub contribution graphs via HTTPS <code>HttpURLConnection</code> without OAuth tokens, paired with live local time and battery bindings refreshed by <code>JobScheduler</code>.",
      c5_t: "Real Home-Screen RemoteViews + Memory Budget",
      c5_d: "Computes safe frame counts using <code>6 × ScreenW × ScreenH × safety</code>, switches opaque widgets to <code>RGB_565</code> to halve RAM, scales dimensions proportionally inside Android's 1 MB Binder cap, and plays smooth <code>ViewFlipper</code> animations with Android 12+ rounded corners.",
      c6_t: "Diagnostics & Render Benchmark",
      c6_d: "Includes live device screen metrics, N2 render timing benchmarks, launcher/ColorOS background hints, and searchable runtime logs.",
      wf_kicker: "WORKFLOW",
      wf_title: "Four steps from spec to Android home screen",
      s1_t: "Create or Import",
      s1_d: "Open a <code>.widget.json</code> or <code>.widgetpack</code>, paste clipboard JSON, share directly from another app, or copy a scoped prompt from Prompt Designer.",
      s2_t: "Validate Strictly",
      s2_d: "Verify syntax, supported layers, <code>$param</code> bindings, and SVG commands cleanly before saving to your library.",
      s3_t: "Customize Live",
      s3_d: "Tune colors, corner radius, background opacity, and animation playback speed with real KB-per-frame telemetry.",
      s4_t: "Pin & Sync",
      s4_d: "Pin through <code>WidgetLabProvider</code> with configurable <code>onTap</code> behavior and automatic background sync via <code>JobScheduler</code>.",
      spec_kicker: "ARCHITECTURE & SCHEMA",
      spec_title: "Inside the widget-spec v1 pipeline",
      spec_desc: "Strict declarative parsing, deterministic frame synthesis, and safe Android Binder IPC delivery.",
      tab_sample: "JSON Example",
      tab_primitives: "Layers & Bindings",
      tab_prompt: "AI Prompt Contract",
      tab_limits: "Engine Limits",
      btn_copy: "Copy",
      btn_copied: "Copied",
      start_title: "Install Widget Lab or build from source",
      start_desc: "Download the APK published by GitHub Actions in Releases, read the full bilingual documentation, or build locally with Gradle and JDK 17.",
      start_btn_release: "Open GitHub Releases",
      start_btn_readme_en: "English README",
      start_btn_readme_ar: "الوثائق العربية",
      footer_summary: "Declarative Android home-screen widget studio built with Kotlin, Jetpack Compose, and widget-spec v1.",
      footer_repo: "Repository",
      footer_releases: "Releases",
      footer_license: "No open-source LICENSE file is currently declared in this repository.",
      sim_eating: "Eating",
      sim_reset: "Resetting...",
    },
    ar: {
      _title: "Widget Lab — استوديو تصميم ودجت أندرويد من ملف JSON تعريفي",
      _desc: "استورد، تحقّق، خصّص بصرياً، وثبّت ودجت متحركة حقيقية على شاشة أندرويد الرئيسية من ملف widget-spec v1 أو حزمة .widgetpack دون أي كود تنفيذي.",
      skip_to_content: "تخطي إلى المحتوى الرئيسي",
      nav_showcase: "المعرض",
      nav_capabilities: "الإمكانات",
      nav_workflow: "كيف يعمل",
      nav_spec: "صيغة المواصفة",
      nav_start: "التثبيت",
      nav_download: "تحميل APK",
      lang_switch_label: "English",
      lang_pill: "EN",
      hero_pill: "Android 7.0+ · Kotlin · Jetpack Compose · widget-spec v1",
      hero_title: 'ودجت أندرويد حقيقية،<br /><span class="title-muted">مبنية من ملف JSON نقي.</span>',
      hero_lead: "استورد ملفات <code>.widget.json</code> أو حزم <code>.widgetpack</code>، تحقّق من كل مسار بدقة دون تنفيذ أي كود برمجي، عدّل المتغيرات بصرياً داخل استوديو داكن مريح للعين، وثبّتها على شاشة أندرويد الرئيسية.",
      cta_download: "تحميل APK من Releases",
      cta_explore_spec: "استعراض widget-spec v1",
      cta_github: "المستودع على GitHub",
      fact_1: "بيانات بحتة: لا JavaScript ولا روابط خارجية داخل المواصفات",
      fact_2: "جلب مساهمات GitHub العامة بدون توكن أو تسجيل دخول",
      fact_3: "تشغيل على الشاشة عبر RemoteViews ViewFlipper ضمن حد Binder IPC",
      hero_svg_label: "خط المعالجة التعريفي الحي",
      showcase_kicker: "مخرجات المحرك وشاشات التطبيق",
      showcase_title: "ودجت مولّدة فعلياً وشاشات واجهة Obsidian Studio",
      showcase_desc: "جميع نماذج الودجت ولقطات الشاشة أدناه ناتجة مباشرةً من محرك الرسم Kotlin وواجهة Jetpack Compose الفعلية. انقر على أي عنصر للتكبير.",
      sim_title: "معاينة تفاعلية لمحرك GitHub Snake",
      sim_desc: "شاهد كيف يمسح الثعبان ذو المقاطع الأربعة المتدرجة شبكة 24×7 على خلفيات مختلفة قبل التثبيت.",
      bg_grid: "شبكة",
      bg_dark: "داكن",
      bg_slate: "رمادي",
      btn_replay: "إعادة التشغيل",
      gallery_screens_title: "شاشات التطبيق الحقيقية (Obsidian Creative Studio)",
      gallery_zoom_hint: "اضغط على أي صورة للتكبير",
      cap_studio_t: "مكتبة الاستوديو",
      cap_studio_d: "بحث وفلاتر ومعاينة حية",
      cap_editor_t: "محرر الخصائص",
      cap_editor_d: "شريط إطارات ومنتقي HSV",
      cap_import_t: "معالج الاستيراد",
      cap_import_d: "استيراد وفحص في 4 خطوات",
      gallery_widgets_title: "القوالب المدمجة المرسومة عبر WidgetRenderer",
      w_snake_t: "ستريك GitHub والثعبان · 4×2",
      w_radar_t: "رادار المطور · 4×2",
      w_compact_t: "ستريك مصغر · 2×2",
      w_orbit_t: "مدار الطاقة · 2×2",
      w_focus_t: "بطاقة التركيز · 2×2",
      w_toolbar_t: "شريط سريع · 4×1",
      cap_kicker: "القدرات الهندسية",
      cap_title: "مصمم لحتمية الرسم لا لتقييد القوالب",
      cap_desc: "كل ميزة في القائمة التالية تطابق وحدات Kotlin موجودة ومختبرة فعلياً في المستودع.",
      c1_t: "ملفات JSON نقية وحزم محصّنة",
      c1_d: "يدعم ملفات <code>.widget.json</code> (≤ 512 KB) وحزم ZIP بصيغة <code>.widgetpack</code> (≤ 8 MB و≤ 64 ملفاً) مع حماية <code>zip-slip</code>، ودون JavaScript أو HTML.",
      c2_t: "محرر خصائص يُبنى تلقائياً",
      c2_d: "كل مفتاح داخل <code>params</code> يولّد أداة تحكم مناسبة (منزلق، مفتاح تبديل، اختيارات، نص، ومنتقي ألوان HSV/Alpha) مع معاينة حية للإطارات.",
      c3_t: "مدقق شامل وبرومبت إصلاح فوري",
      c3_d: "يجمع <code>SpecValidator</code> كل الأخطاء دفعةً واحدة مع مسارات <code>JSON Pointer</code> مثل <code>/layers/2/fill</code> ويجهز رسالة إصلاح جاهزة للنسخ.",
      c4_t: "مزامنة GitHub بدون توكن + الساعة والبطارية",
      c4_d: "يقرأ صفحة مساهمات GitHub العامة عبر <code>HttpURLConnection</code> دون أي مفاتيح سرية، مع ربط حي للوقت والبطارية وجدولة خلفية عبر <code>JobScheduler</code>.",
      c5_t: "RemoteViews حقيقية مع حارس ذاكرة Binder",
      c5_d: "يحسب حد الإطارات عبر <code>6 × ScreenW × ScreenH × safety</code>، ويستخدم <code>RGB_565</code> للودجت المعتمة لتقليل الذاكرة للنصف داخل حد 1 MB مع زوايا Android 12+.",
      c6_t: "تشخيص الجهاز وقياس سرعة الرسم",
      c6_d: "يعرض أبعاد الشاشة ومعلومات اللانشر وتنبيهات ColorOS مع اختبار توقيت الرسم N2 وسجل أحداث قابل للتصفية والنسخ.",
      wf_kicker: "آلية العمل",
      wf_title: "أربع خطوات من المواصفة إلى الشاشة الرئيسية",
      s1_t: "أنشئ أو استورد",
      s1_d: "اختر <code>.widget.json</code> أو <code>.widgetpack</code>، أو الصق الكود أو شاركه من تطبيق آخر، أو انسخ برومبت مضبوط من المصمم.",
      s2_t: "تحقق بصرامة",
      s2_d: "فحص البنية والطبقات ومراجع <code>$param</code> وأوامر SVG بأمان قبل الحفظ.",
      s3_t: "خصّص بصرياً",
      s3_d: "اضبط الألوان والشفافية واستدارة الزوايا وسرعة الحركة مع متابعة حجم الذاكرة لكل إطار.",
      s4_t: "ثبّت وزامن",
      s4_d: "ثبّت الودجت عبر <code>WidgetLabProvider</code> مع تخصيص فعل النقر <code>onTap</code> والمزامنة التلقائية.",
      spec_kicker: "المعمارية والمواصفة",
      spec_title: "رحلة المعالجة داخل widget-spec v1",
      spec_desc: "تحليل بيانات آمن، رسم حتمي للإطارات، وتسليم متوافق مع قيود Binder IPC في أندرويد.",
      tab_sample: "نموذج JSON",
      tab_primitives: "الطبقات والربط",
      tab_prompt: "عقد البرومبت",
      tab_limits: "حدود المحرك",
      btn_copy: "نسخ",
      btn_copied: "تم النسخ",
      start_title: "ثبّت Widget Lab أو ابنِه من المصدر",
      start_desc: "نزّل ملف APK المبني تلقائياً من صفحة Releases على GitHub، أو تصفّح الوثائق الكاملة، أو ابنِ المشروع محلياً عبر Gradle وJDK 17.",
      start_btn_release: "فتح GitHub Releases",
      start_btn_readme_en: "English README",
      start_btn_readme_ar: "الوثائق العربية",
      footer_summary: "استوديو تصميم ودجت أندرويد التعريفية باستخدام Kotlin وJetpack Compose ومواصفة widget-spec v1.",
      footer_repo: "المستودع",
      footer_releases: "الإصدارات",
      footer_license: "لا يتضمن المستودع حالياً ملف ترخيص (LICENSE) معلناً.",
      sim_eating: "التقدم",
      sim_reset: "إعادة الدورة...",
    },
  };

  const SNIPPETS = {
    sample: `{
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
    "accentColor": { "type": "color", "default": "#2EE555", "label": "Peak" },
    "snakeColor": { "type": "color", "default": "#EE4044", "label": "Snake" }
  },
  "data": { "github": { "user": "$setting.github_user" } },
  "layers": [
    {
      "id": "contrib",
      "type": "grid",
      "x": 22, "y": 76,
      "source": "github.days",
      "weeks": 24,
      "cell": { "size": 12, "gap": 3, "radius": 2.6 },
      "emptyColor": "#303236",
      "colors": ["#303236", "#0E6B2E", "#169B3D", "#22C54A", "$accentColor"]
    },
    { "type": "snake", "eats": "contrib", "segments": 4, "color": "$snakeColor", "shrink": 0.14 }
  ]
}`,
    primitives: `Layer Types (8)
──────────────────────────────────────────────────────────
• rect       Rounded rectangle with solid/linear/radial fill & stroke
• ellipse    Circles / ovals with fill, stroke & timeline animation
• line       2-point stroke with butt | round | square caps
• path       SVG path subset (M, L, H, V, C, Q, Z)
• text       UTF-8 (dir: auto|rtl|ltr, sans|mono, clip|shrink|ellipsis)
• image      Embedded .widgetpack assets/ (png, jpg, webp, max 8MB pack)
• grid       GitHub contribution heatmap (1..54 weeks x 7 days)
• snake      Multi-segment animated snake eating a target grid ID

Live Data Bindings ({source.path}) & Params ($key)
──────────────────────────────────────────────────────────
• github.*   days, user, streak.current, streak.longest, total, today, stale
• time.*     hour, minute, second, date, weekday
• battery.*  level, charging
• setting    $setting.github_user
• params     color, number, text, bool, choice`,
    prompt: `Output ONLY one valid JSON object in a single \`\`\`json code block.

# Languages & Formats
- File format: "widget-spec" version 1 (.widget.json or .widgetpack zip)
- Spec language: strict JSON (declarative data only — no JS, Kotlin, HTML, URLs)
- Vector paths: SVG path subset (M, L, H, V, C, Q, Z)
- Colors: #RGB, #RRGGBB, #RRGGBBAA, transparent, or $param
- Bindings: $param for params, {source.path} for live data (no math expressions)
- Text: UTF-8 (supports Arabic RTL via "dir": "rtl"|"ltr"|"auto")`,
    limits: `EngineLimits (Verified from WidgetSpecModels.kt)
──────────────────────────────────────────────────────────
SUPPORTED_SPEC_VERSION     = 1
MAX_JSON_BYTES             = 512 KB
MAX_PACK_UNCOMPRESSED      = 8 MB
MAX_PACK_ENTRIES           = 64 files
MAX_LAYERS                 = 200
MAX_CANVAS_DIM             = 2048 px
MAX_PARAMS                 = 50
MAX_FPS                    = 30
MAX_SVG_COMMANDS           = 2000
MAX_NAME_LENGTH            = 60 chars
MAX_RESPONSE_BYTES         = 2 MB (HTTPS GitHub fetch guard)
Binder IPC Formula         = 6 * ScreenW * ScreenH * safetyFactor`,
  };

  let currentLang = document.documentElement.lang === "ar" ? "ar" : "en";
  let activeTab = "sample";

  function applyLanguage(lang) {
    currentLang = lang === "ar" ? "ar" : "en";
    const dict = I18N[currentLang];
    document.documentElement.lang = currentLang;
    document.documentElement.dir = currentLang === "ar" ? "rtl" : "ltr";
    document.title = dict._title;
    const descMeta = document.querySelector('meta[name="description"]');
    if (descMeta) descMeta.setAttribute("content", dict._desc);

    document.querySelectorAll("[data-i18n]").forEach((el) => {
      const key = el.getAttribute("data-i18n");
      if (key && dict[key] !== undefined) {
        if (dict[key].includes("<")) {
          el.innerHTML = dict[key];
        } else {
          el.textContent = dict[key];
        }
      }
    });

    const langBadge = document.getElementById("langBadge");
    if (langBadge) langBadge.textContent = dict.lang_pill;

    try {
      localStorage.setItem("wl-lang", currentLang);
    } catch {}
  }

  applyLanguage(currentLang);

  const langToggle = document.getElementById("langToggle");
  if (langToggle) {
    langToggle.addEventListener("click", () => {
      applyLanguage(currentLang === "en" ? "ar" : "en");
    });
  }

  // Mobile Menu Drawer
  const menuBtn = document.getElementById("menuToggle");
  const mobileDrawer = document.getElementById("mobileDrawer");
  if (menuBtn && mobileDrawer) {
    menuBtn.addEventListener("click", () => {
      const open = mobileDrawer.hasAttribute("hidden");
      if (open) {
        mobileDrawer.removeAttribute("hidden");
        menuBtn.setAttribute("aria-expanded", "true");
      } else {
        mobileDrawer.setAttribute("hidden", "");
        menuBtn.setAttribute("aria-expanded", "false");
      }
    });
    mobileDrawer.querySelectorAll("a").forEach((link) => {
      link.addEventListener("click", () => {
        mobileDrawer.setAttribute("hidden", "");
        menuBtn.setAttribute("aria-expanded", "false");
      });
    });
  }

  // Scroll Reveal
  const reveals = document.querySelectorAll(".reveal");
  if ("IntersectionObserver" in window) {
    const io = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("visible");
            io.unobserve(entry.target);
          }
        });
      },
      { threshold: 0.12 }
    );
    reveals.forEach((el) => io.observe(el));
  } else {
    reveals.forEach((el) => el.classList.add("visible"));
  }

  // Spec Tabs & Copy
  const codeEl = document.getElementById("specCode");
  const tabs = document.querySelectorAll(".spec-tab");
  const copySpecBtn = document.getElementById("copySpecBtn");
  const copySpecLabel = document.getElementById("copySpecLabel");

  if (codeEl) codeEl.textContent = SNIPPETS[activeTab];

  tabs.forEach((tab) => {
    tab.addEventListener("click", () => {
      tabs.forEach((t) => {
        t.classList.remove("active");
        t.setAttribute("aria-selected", "false");
      });
      tab.classList.add("active");
      tab.setAttribute("aria-selected", "true");
      activeTab = tab.dataset.tab || "sample";
      if (codeEl) codeEl.textContent = SNIPPETS[activeTab];
    });
  });

  async function flashCopy(labelEl, text) {
    try {
      await navigator.clipboard.writeText(text);
      labelEl.textContent = I18N[currentLang].btn_copied;
      setTimeout(() => {
        labelEl.textContent = I18N[currentLang].btn_copy;
      }, 1500);
    } catch {
      // Fallback noop if clipboard denied
    }
  }

  if (copySpecBtn && copySpecLabel) {
    copySpecBtn.addEventListener("click", () => {
      flashCopy(copySpecLabel, SNIPPETS[activeTab]);
    });
  }

  const copyCliBtn = document.getElementById("copyCliBtn");
  if (copyCliBtn) {
    copyCliBtn.addEventListener("click", () => {
      flashCopy(copyCliBtn, "./gradlew :app:assembleDebug\n./gradlew :app:testDebugUnitTest");
    });
  }

  // Preview Backdrop Switcher
  const previewWell = document.getElementById("previewWell");
  const bgPills = document.querySelectorAll(".bg-pill");
  bgPills.forEach((pill) => {
    pill.addEventListener("click", () => {
      bgPills.forEach((p) => p.classList.remove("active"));
      pill.classList.add("active");
      if (!previewWell) return;
      previewWell.classList.remove("backdrop-grid", "backdrop-dark", "backdrop-slate");
      const mode = pill.dataset.backdrop || "grid";
      previewWell.classList.add(`backdrop-${mode}`);
    });
  });

  // Lightbox Modal
  const lightbox = document.getElementById("lightbox");
  const lightboxImg = document.getElementById("lightboxImg");
  const lightboxCaption = document.getElementById("lightboxCaption");
  const lightboxClose = document.getElementById("lightboxClose");
  const lightboxBackdrop = document.getElementById("lightboxBackdrop");
  let lastFocusedEl = null;

  function closeLightbox() {
    if (!lightbox) return;
    lightbox.setAttribute("hidden", "");
    if (lightboxImg) lightboxImg.src = "";
    if (lastFocusedEl && typeof lastFocusedEl.focus === "function") {
      lastFocusedEl.focus();
    }
  }

  document.querySelectorAll(".lightbox-trigger").forEach((trigger) => {
    trigger.addEventListener("click", () => {
      if (!lightbox || !lightboxImg || !lightboxCaption) return;
      lastFocusedEl = document.activeElement;
      const src = trigger.getAttribute("data-full") || "";
      const caption =
        currentLang === "ar"
          ? trigger.getAttribute("data-caption-ar") || ""
          : trigger.getAttribute("data-caption-en") || "";
      lightboxImg.src = src;
      lightboxImg.alt = caption;
      lightboxCaption.textContent = caption;
      lightbox.removeAttribute("hidden");
      if (lightboxClose) lightboxClose.focus();
    });
  });

  if (lightboxClose) lightboxClose.addEventListener("click", closeLightbox);
  if (lightboxBackdrop) lightboxBackdrop.addEventListener("click", closeLightbox);
  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape" && lightbox && !lightbox.hasAttribute("hidden")) {
      closeLightbox();
    }
  });

  // Interactive 24x7 GitHub Snake Canvas Engine Simulation
  const canvas = document.getElementById("snakeCanvas");
  if (!canvas) return;
  const ctx = canvas.getContext("2d");
  const statusEl = document.getElementById("snakeStatus");
  const replayBtn = document.getElementById("replaySnakeBtn");
  const replayIcon = replayBtn ? replayBtn.querySelector(".replay-icon") : null;

  const COLS = 24;
  const ROWS = 7;
  const PALETTE = ["#303236", "#0E6B2E", "#169B3D", "#22C54A", "#2EE555"];

  function seedLevel(c, r) {
    const hash = Math.sin((c + 3) * 12.9898 + (r + 5) * 78.233) * 43758.5453;
    const v = hash - Math.floor(hash);
    if (v < 0.40) return 0;
    if (v < 0.58) return 1;
    if (v < 0.76) return 2;
    if (v < 0.90) return 3;
    return 4;
  }

  const levels = [];
  const path = [];
  for (let c = 0; c < COLS; c++) {
    const col = [];
    for (let r = 0; r < ROWS; r++) col.push(seedLevel(c, r));
    levels.push(col);
    if (c % 2 === 0) {
      for (let r = 0; r < ROWS; r++) path.push({ c, r });
    } else {
      for (let r = ROWS - 1; r >= 0; r--) path.push({ c, r });
    }
  }

  const activeIndices = [];
  path.forEach((p, idx) => {
    if (levels[p.c][p.r] > 0) activeIndices.push(idx);
  });

  function roundedRect(x, y, w, h, r) {
    const rr = Math.min(r, w / 2, h / 2);
    ctx.beginPath();
    ctx.moveTo(x + rr, y);
    ctx.lineTo(x + w - rr, y);
    ctx.quadraticCurveTo(x + w, y, x + w, y + rr);
    ctx.lineTo(x + w, y + h - rr);
    ctx.quadraticCurveTo(x + w, y + h, x + w - rr, y + h);
    ctx.lineTo(x + rr, y + h);
    ctx.quadraticCurveTo(x, y + h, x, y + h - rr);
    ctx.lineTo(x, y + rr);
    ctx.quadraticCurveTo(x, y, x + rr, y);
    ctx.closePath();
    ctx.fill();
  }

  let startTime = performance.now();
  const CYCLE_MS = 9600;
  const PAUSE_FRAC = 0.08;
  const reduced = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

  function render(now) {
    const elapsed = (now - startTime) % CYCLE_MS;
    const rawFrac = reduced ? 0.42 : elapsed / CYCLE_MS;
    const activeFrac = Math.min(1, rawFrac / (1 - PAUSE_FRAC));
    const headIdx = Math.floor(activeFrac * (activeIndices.length - 1));
    const showSnake = rawFrac < 1 - PAUSE_FRAC;
    const eatenSet = new Set();

    for (let i = 0; i <= headIdx; i++) {
      if (i < activeIndices.length) eatenSet.add(activeIndices[i]);
    }

    const W = canvas.width;
    const H = canvas.height;
    ctx.clearRect(0, 0, W, H);

    const gap = 6;
    const cell = Math.min((W - gap * (COLS - 1)) / COLS, (H - gap * (ROWS - 1)) / ROWS);
    const totalW = cell * COLS + gap * (COLS - 1);
    const totalH = cell * ROWS + gap * (ROWS - 1);
    const ox = (W - totalW) / 2;
    const oy = (H - totalH) / 2;
    const radius = cell * 0.22;

    for (let c = 0; c < COLS; c++) {
      for (let r = 0; r < ROWS; r++) {
        const pathIdx = c % 2 === 0 ? c * ROWS + r : c * ROWS + (ROWS - 1 - r);
        const eaten = eatenSet.has(pathIdx);
        const lv = eaten ? 0 : levels[c][r];
        ctx.fillStyle = PALETTE[lv];
        roundedRect(ox + c * (cell + gap), oy + r * (cell + gap), cell, cell, radius);
      }
    }

    if (showSnake) {
      const segs = 4;
      for (let s = segs - 1; s >= 0; s--) {
        const target = headIdx - s;
        if (target < 0 || target >= activeIndices.length) continue;
        const p = path[activeIndices[target]];
        const factor = Math.max(0.46, 1 - s * 0.14);
        const size = cell * factor;
        const cx = ox + p.c * (cell + gap) + cell / 2;
        const cy = oy + p.r * (cell + gap) + cell / 2;
        ctx.fillStyle = "#EE4044";
        roundedRect(cx - size / 2, cy - size / 2, size, size, size * 0.34);
      }
    }

    if (statusEl) {
      const pct = Math.round(activeFrac * 100);
      statusEl.textContent = showSnake
        ? `${I18N[currentLang].sim_eating}: ${pct}%`
        : I18N[currentLang].sim_reset;
    }

    if (!reduced) {
      requestAnimationFrame(render);
    }
  }

  if (replayBtn) {
    replayBtn.addEventListener("click", () => {
      startTime = performance.now();
      if (replayIcon) {
        replayIcon.classList.remove("spinning");
        void replayIcon.offsetWidth;
        replayIcon.classList.add("spinning");
      }
      if (reduced) render(startTime);
    });
  }

  requestAnimationFrame(render);
})();
