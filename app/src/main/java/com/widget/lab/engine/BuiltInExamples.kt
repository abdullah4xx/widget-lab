package com.widget.lab.engine

/**
 * Validated flagship built-in widget specs + newly crafted animated widgets
 * adhering strictly to PromptBuilder's `widget-spec` v1 contract.
 * All support adjustable `bgOpacity` (0..1), `cardRadius`, and transparent outer margins.
 */
object BuiltInExamples {
    data class ExampleEntry(
        val id: String,
        val fileName: String,
        val titleAr: String,
        val subtitleAr: String,
        val json: String,
    )

    val GITHUB_SNAKE_JSON = """
{
  "format": "widget-spec",
  "version": 1,
  "name": "ستريك GitHub + الثعبان",
  "description": "شعار GitHub واسم المستخدم وزر Replay مع شبكة مساهمات كاملة العرض وثعبان أحمر من 4 مقاطع.",
  "size": { "cols": 4, "rows": 2 },
  "canvas": { "w": 400, "h": 200 },
  "fit": "contain",
  "background": "transparent",
  "opaque": false,
  "onTap": "refresh",
  "animation": { "fps": 12, "duration": 10, "loop": true },
  "params": {
    "replayLabel": { "type": "text", "default": "Replay", "maxLength": 14, "label": "نص زر الإعادة" },
    "bgOpacity": { "type": "number", "default": 0.96, "min": 0.0, "max": 1.0, "step": 0.05, "label": "شفافية الخلفية" },
    "cardRadius": { "type": "number", "default": 26, "min": 0, "max": 48, "step": 2, "label": "استدارة الزوايا" },
    "cardBg": { "type": "color", "default": "#1D1E20", "label": "لون الخلفية" },
    "accentColor": { "type": "color", "default": "#2EE555", "label": "لون الذروة" },
    "snakeColor": { "type": "color", "default": "#EE4044", "label": "لون الثعبان" },
    "weeks": { "type": "number", "default": 24, "min": 12, "max": 28, "step": 1, "label": "عدد الأعمدة" },
    "segments": { "type": "number", "default": 4, "min": 2, "max": 8, "step": 1, "label": "مقاطع الثعبان" },
    "cellSize": { "type": "number", "default": 12, "min": 8, "max": 14, "step": 0.5, "label": "حجم المربع" }
  },
  "data": {
    "github": { "user": "${'$'}setting.github_user" }
  },
  "layers": [
    {
      "id": "card_bg",
      "type": "rect",
      "x": 2,
      "y": 2,
      "w": 396,
      "h": 196,
      "radius": "${'$'}cardRadius",
      "opacity": "${'$'}bgOpacity",
      "fill": "${'$'}cardBg",
      "stroke": "#FFFFFF18",
      "strokeWidth": 1.2
    },
    {
      "id": "github_logo",
      "type": "path",
      "x": 22,
      "y": 28,
      "d": "M 12 1.5 C 6.2 1.5 1.5 6.2 1.5 12 c 0 4.64 3.01 8.58 7.18 9.97 c 0.53 0.1 0.72 -0.23 0.72 -0.51 c 0 -0.25 -0.01 -1.08 -0.01 -1.96 c -2.92 0.64 -3.54 -1.24 -3.54 -1.24 c -0.48 -1.21 -1.17 -1.54 -1.17 -1.54 c -0.95 -0.65 0.07 -0.64 0.07 -0.64 c 1.05 0.07 1.61 1.08 1.61 1.08 c 0.94 1.6 2.46 1.14 3.06 0.87 c 0.09 -0.68 0.37 -1.14 0.67 -1.4 c -2.33 -0.26 -4.78 -1.16 -4.78 -5.19 c 0 -1.15 0.41 -2.09 1.08 -2.82 c -0.11 -0.26 -0.47 -1.33 0.1 -2.78 c 0 0 0.88 -0.28 2.89 1.08 c 0.84 -0.23 1.74 -0.35 2.63 -0.35 c 0.89 0 1.79 0.12 2.63 0.35 c 2.01 -1.36 2.89 -1.08 2.89 -1.08 c 0.57 1.45 0.21 2.52 0.1 2.78 c 0.67 0.73 1.08 1.67 1.08 2.82 c 0 4.04 -2.46 4.92 -4.8 5.18 c 0.38 0.33 0.71 0.97 0.71 1.95 c 0 1.41 -0.01 2.54 -0.01 2.89 c 0 0.28 0.19 0.62 0.73 0.51 c 4.17 -1.39 7.17 -5.33 7.17 -9.97 c 0 -5.8 -4.7 -10.5 -10.5 -10.5 Z",
      "fill": "#F0F3F6"
    },
    {
      "id": "github_user_label",
      "type": "text",
      "x": 54,
      "y": 31.5,
      "text": "{github.user}",
      "font": "sans",
      "size": 16,
      "weight": "bold",
      "color": "#F0F3F6",
      "align": "left",
      "dir": "ltr",
      "maxWidth": 212,
      "overflow": "ellipsis"
    },
    {
      "id": "replay_pill",
      "type": "rect",
      "x": 282,
      "y": 22,
      "w": 96,
      "h": 36,
      "radius": 18,
      "fill": "#25272B",
      "stroke": "#44474D",
      "strokeWidth": 1.2
    },
    {
      "id": "replay_icon",
      "type": "path",
      "x": 298,
      "y": 32,
      "d": "M 2.8 7.5 C 3.0 4.5 5.3 2.7 8.0 2.7 C 10.2 2.7 12.1 3.9 12.8 5.8 M 10.1 5.6 L 12.9 6.0 L 13.3 3.2 M 13.2 8.5 C 13.0 11.5 10.7 13.3 8.0 13.3 C 5.8 13.3 3.9 12.1 3.2 10.2 M 5.9 10.4 L 3.1 10.0 L 2.7 12.8",
      "stroke": "#F0F3F6",
      "strokeWidth": 1.75
    },
    {
      "id": "replay_text",
      "type": "text",
      "x": 321,
      "y": 32,
      "text": "${'$'}replayLabel",
      "font": "sans",
      "size": 13.5,
      "weight": "bold",
      "color": "#F0F3F6",
      "align": "left",
      "dir": "ltr",
      "maxWidth": 52,
      "overflow": "shrink"
    },
    {
      "id": "contrib_grid",
      "type": "grid",
      "x": 22,
      "y": 76,
      "source": "github.days",
      "weeks": "${'$'}weeks",
      "cell": { "size": "${'$'}cellSize", "gap": 3, "radius": 2.6 },
      "colors": ["#303236", "#0E6B2E", "#169B3D", "#22C54A", "${'$'}accentColor"],
      "emptyColor": "#303236"
    },
    {
      "id": "red_snake",
      "type": "snake",
      "eats": "contrib_grid",
      "segments": "${'$'}segments",
      "color": "${'$'}snakeColor",
      "shrink": 0.14,
      "speed": 1
    }
  ]
}
""".trimIndent()

    val STREAK_COMPACT_JSON = """
{
  "format": "widget-spec",
  "version": 1,
  "name": "ستريك GitHub مصغر",
  "description": "ودجت مربع 2×2 قابل للشفافية يعرض الستريك الحالي والشبكة مع الثعبان ونبض حي.",
  "size": { "cols": 2, "rows": 2 },
  "canvas": { "w": 200, "h": 200 },
  "fit": "contain",
  "background": "transparent",
  "opaque": false,
  "onTap": "refresh",
  "animation": { "fps": 8, "duration": 8, "loop": true },
  "params": {
    "bgOpacity": { "type": "number", "default": 0.90, "min": 0.0, "max": 1.0, "step": 0.05, "label": "شفافية الخلفية" },
    "cardRadius": { "type": "number", "default": 34, "min": 0, "max": 48, "step": 2, "label": "استدارة الزوايا" },
    "cardBg": { "type": "color", "default": "#0C1219", "label": "لون الخلفية" },
    "accentColor": { "type": "color", "default": "#2EE56B", "label": "لون الذروة" },
    "snakeColor": { "type": "color", "default": "#FF4D5A", "label": "لون الثعبان" },
    "weeks": { "type": "number", "default": 10, "min": 6, "max": 11, "step": 1, "label": "عدد الأسابيع" }
  },
  "data": {
    "github": { "user": "${'$'}setting.github_user" }
  },
  "layers": [
    {
      "type": "rect",
      "x": 2,
      "y": 2,
      "w": 196,
      "h": 196,
      "radius": "${'$'}cardRadius",
      "opacity": "${'$'}bgOpacity",
      "fill": "${'$'}cardBg",
      "stroke": "#FFFFFF1E",
      "strokeWidth": 1.5
    },
    {
      "type": "ellipse",
      "x": 168,
      "y": 26,
      "w": 8,
      "h": 8,
      "fill": "${'$'}accentColor",
      "anim": [
        {
          "prop": "scale",
          "keys": [{ "t": 0, "v": 0.8 }, { "t": 0.5, "v": 1.35 }, { "t": 1, "v": 0.8 }],
          "easing": "ease-in-out",
          "loop": "repeat"
        },
        {
          "prop": "opacity",
          "keys": [{ "t": 0, "v": 1 }, { "t": 0.5, "v": 0.35 }, { "t": 1, "v": 1 }],
          "easing": "ease-in-out",
          "loop": "repeat"
        }
      ]
    },
    {
      "type": "text",
      "x": 160,
      "y": 21,
      "text": "ستريك",
      "size": 12.5,
      "weight": "bold",
      "color": "#CBD5E1",
      "align": "start",
      "dir": "rtl"
    },
    {
      "type": "text",
      "x": 22,
      "y": 14,
      "text": "{github.streak.current}",
      "font": "mono",
      "size": 28,
      "weight": "bold",
      "color": "${'$'}accentColor",
      "align": "left",
      "dir": "ltr"
    },
    {
      "id": "mini_grid",
      "type": "grid",
      "x": 25,
      "y": 62,
      "source": "github.days",
      "weeks": "${'$'}weeks",
      "cell": { "size": 12, "gap": 3, "radius": 3.5 },
      "colors": ["#FFFFFF14", "#0E4429", "#006D32", "#26A641", "${'$'}accentColor"],
      "emptyColor": "#FFFFFF16"
    },
    {
      "type": "snake",
      "eats": "mini_grid",
      "segments": 4,
      "color": "${'$'}snakeColor",
      "shrink": 0.15,
      "speed": 1
    },
    {
      "type": "text",
      "x": 100,
      "y": 173,
      "text": "@{github.user}",
      "font": "mono",
      "size": 10,
      "color": "#94A3B8",
      "align": "center",
      "dir": "ltr",
      "maxWidth": 160,
      "overflow": "ellipsis"
    }
  ]
}
""".trimIndent()

    /**
     * Prompt-crafted Widget #1 (4x2): Developer Bento Radar combining GitHub snake + live clock + sweeping scanner bar.
     */
    val DEV_RADAR_JSON = """
{
  "format": "widget-spec",
  "version": 1,
  "name": "رادار المطور الشامل",
  "description": "لوحة مجمعة مصممة بالبرومبت: مساهمات GitHub وثعبان مع الساعة والبطارية وشعاع مسح متحرك.",
  "size": { "cols": 4, "rows": 2 },
  "canvas": { "w": 400, "h": 200 },
  "fit": "contain",
  "background": "transparent",
  "opaque": false,
  "onTap": "refresh",
  "animation": { "fps": 6, "duration": 6, "loop": true },
  "params": {
    "bgOpacity": { "type": "number", "default": 0.88, "min": 0.0, "max": 1.0, "step": 0.05, "label": "شفافية الخلفية" },
    "cardRadius": { "type": "number", "default": 34, "min": 0, "max": 48, "step": 2, "label": "استدارة الزوايا" },
    "cardBg": { "type": "color", "default": "#141816", "label": "لون البطاقة" },
    "accentColor": { "type": "color", "default": "#5AD47A", "label": "لون الرادار" },
    "snakeColor": { "type": "color", "default": "#E5484D", "label": "لون الثعبان" }
  },
  "data": {
    "github": { "user": "${'$'}setting.github_user" },
    "time": {},
    "battery": {}
  },
  "layers": [
    {
      "type": "rect",
      "x": 2,
      "y": 2,
      "w": 396,
      "h": 196,
      "radius": "${'$'}cardRadius",
      "opacity": "${'$'}bgOpacity",
      "fill": "${'$'}cardBg",
      "stroke": "#FFFFFF22",
      "strokeWidth": 1.5
    },
    {
      "type": "rect",
      "x": 24,
      "y": 176,
      "w": 68,
      "h": 4,
      "radius": 2,
      "fill": "${'$'}accentColor",
      "anim": [
        {
          "prop": "x",
          "keys": [{ "t": 0, "v": 24 }, { "t": 0.5, "v": 308 }, { "t": 1, "v": 24 }],
          "easing": "ease-in-out",
          "loop": "repeat"
        },
        {
          "prop": "opacity",
          "keys": [{ "t": 0, "v": 0.35 }, { "t": 0.5, "v": 0.95 }, { "t": 1, "v": 0.35 }],
          "easing": "ease-in-out",
          "loop": "repeat"
        }
      ]
    },
    {
      "type": "text",
      "x": 24,
      "y": 18,
      "text": "{time.hour}:{time.minute}",
      "font": "mono",
      "size": 26,
      "weight": "bold",
      "color": "#F8FAFC",
      "align": "left",
      "dir": "ltr"
    },
    {
      "type": "text",
      "x": 118,
      "y": 26,
      "text": "{time.weekday}",
      "size": 12,
      "weight": "bold",
      "color": "${'$'}accentColor",
      "align": "left",
      "dir": "rtl"
    },
    {
      "type": "text",
      "x": 374,
      "y": 22,
      "text": "بطارية {battery.level}%",
      "font": "mono",
      "size": 11.5,
      "weight": "bold",
      "color": "#94A3B8",
      "align": "start",
      "dir": "rtl"
    },
    {
      "id": "radar_grid",
      "type": "grid",
      "x": 24,
      "y": 60,
      "source": "github.days",
      "weeks": 13,
      "cell": { "size": 12, "gap": 3.5, "radius": 4 },
      "colors": ["#FFFFFF14", "#113A22", "#1B5E33", "#2D9B52", "${'$'}accentColor"],
      "emptyColor": "#FFFFFF14"
    },
    {
      "type": "snake",
      "eats": "radar_grid",
      "segments": 5,
      "color": "${'$'}snakeColor",
      "shrink": 0.14,
      "speed": 1.2
    },
    {
      "type": "ellipse",
      "x": 292,
      "y": 64,
      "w": 78,
      "h": 78,
      "fill": "#FFFFFF0A",
      "stroke": "${'$'}accentColor",
      "strokeWidth": 1.5,
      "anim": [
        {
          "prop": "scale",
          "keys": [{ "t": 0, "v": 0.94 }, { "t": 0.5, "v": 1.04 }, { "t": 1, "v": 0.94 }],
          "easing": "ease-in-out",
          "loop": "repeat"
        }
      ]
    },
    {
      "type": "text",
      "x": 331,
      "y": 78,
      "text": "{github.streak.current}",
      "font": "mono",
      "size": 30,
      "weight": "bold",
      "color": "${'$'}accentColor",
      "align": "center",
      "dir": "ltr"
    },
    {
      "type": "text",
      "x": 331,
      "y": 116,
      "text": "ستريك",
      "size": 10.5,
      "weight": "bold",
      "color": "#CBD5E1",
      "align": "center",
      "dir": "rtl"
    }
  ]
}
""".trimIndent()

    /**
     * Prompt-crafted Widget #2 (4x2): Digital Clock with rotating SVG orbital ring & breathing sweep.
     */
    val CLOCK_DIGITAL_JSON = """
{
  "format": "widget-spec",
  "version": 1,
  "name": "ساعة المدار الرقمية",
  "description": "ساعة زجاجية شفافة بحلقة مدارية دوّارة ونبض الثواني مع التاريخ والبطارية.",
  "size": { "cols": 4, "rows": 2 },
  "canvas": { "w": 400, "h": 200 },
  "fit": "contain",
  "background": "transparent",
  "opaque": false,
  "onTap": "open_app",
  "animation": { "fps": 6, "duration": 4, "loop": true },
  "params": {
    "bgOpacity": { "type": "number", "default": 0.85, "min": 0.0, "max": 1.0, "step": 0.05, "label": "شفافية الخلفية" },
    "cardRadius": { "type": "number", "default": 34, "min": 0, "max": 48, "step": 2, "label": "استدارة الزوايا" },
    "cardBg": { "type": "color", "default": "#131715", "label": "لون الخلفية" },
    "accent": { "type": "color", "default": "#5AD47A", "label": "لون المؤشر" },
    "textColor": { "type": "color", "default": "#F8FAFC", "label": "لون الساعة" },
    "label": { "type": "text", "default": "الوقت الآن", "maxLength": 16, "label": "العنوان" }
  },
  "data": {
    "time": {},
    "battery": {}
  },
  "layers": [
    {
      "type": "rect",
      "x": 2,
      "y": 2,
      "w": 396,
      "h": 196,
      "radius": "${'$'}cardRadius",
      "opacity": "${'$'}bgOpacity",
      "fill": "${'$'}cardBg",
      "stroke": "#FFFFFF1E",
      "strokeWidth": 1.5
    },
    {
      "type": "path",
      "x": 318,
      "y": 68,
      "d": "M 32 4 C 48 4 60 16 60 32 M 32 60 C 16 60 4 48 4 32",
      "stroke": "${'$'}accent",
      "strokeWidth": 3,
      "anim": [
        {
          "prop": "rotation",
          "keys": [{ "t": 0, "v": 0 }, { "t": 1, "v": 360 }],
          "easing": "linear",
          "loop": "repeat"
        }
      ]
    },
    {
      "type": "text",
      "x": 374,
      "y": 22,
      "text": "${'$'}label · {time.weekday}",
      "size": 14,
      "weight": "bold",
      "color": "#CBD5E1",
      "align": "start",
      "dir": "rtl"
    },
    {
      "type": "text",
      "x": 26,
      "y": 23,
      "text": "{battery.level}%",
      "font": "mono",
      "size": 12,
      "weight": "bold",
      "color": "${'$'}accent",
      "align": "left",
      "dir": "ltr"
    },
    {
      "type": "text",
      "x": 146,
      "y": 54,
      "text": "{time.hour}",
      "font": "mono",
      "size": 70,
      "weight": "bold",
      "color": "${'$'}textColor",
      "align": "right",
      "dir": "ltr"
    },
    {
      "type": "text",
      "x": 176,
      "y": 50,
      "text": ":",
      "font": "mono",
      "size": 66,
      "weight": "bold",
      "color": "${'$'}accent",
      "align": "center",
      "dir": "ltr",
      "anim": [
        {
          "prop": "opacity",
          "keys": [{ "t": 0, "v": 1 }, { "t": 0.5, "v": 0.18 }, { "t": 1, "v": 1 }],
          "easing": "ease-in-out",
          "loop": "repeat"
        }
      ]
    },
    {
      "type": "text",
      "x": 206,
      "y": 54,
      "text": "{time.minute}",
      "font": "mono",
      "size": 70,
      "weight": "bold",
      "color": "${'$'}textColor",
      "align": "left",
      "dir": "ltr"
    },
    {
      "type": "text",
      "x": 350,
      "y": 89,
      "text": "{time.second}",
      "font": "mono",
      "size": 18,
      "weight": "bold",
      "color": "${'$'}accent",
      "align": "center",
      "dir": "ltr"
    },
    {
      "type": "text",
      "x": 176,
      "y": 156,
      "text": "{time.date}",
      "font": "mono",
      "size": 12.5,
      "color": "#94A3B8",
      "align": "center",
      "dir": "ltr"
    }
  ]
}
""".trimIndent()

    /**
     * Prompt-crafted Widget #3 (2x2): Orbit Pulse Battery + Live Clock with orbiting planet & breathing rings.
     */
    val ORBIT_PULSE_JSON = """
{
  "format": "widget-spec",
  "version": 1,
  "name": "مدار الطاقة والوقت",
  "description": "ودجت 2×2 بحلقة مدارية وكوكب متحرك يعرض نسبة البطارية والساعة بشفافية متكاملة.",
  "size": { "cols": 2, "rows": 2 },
  "canvas": { "w": 200, "h": 200 },
  "fit": "contain",
  "background": "transparent",
  "opaque": false,
  "onTap": "open_app",
  "animation": { "fps": 6, "duration": 4, "loop": true },
  "params": {
    "bgOpacity": { "type": "number", "default": 0.88, "min": 0.0, "max": 1.0, "step": 0.05, "label": "شفافية الخلفية" },
    "cardRadius": { "type": "number", "default": 36, "min": 0, "max": 48, "step": 2, "label": "استدارة الزوايا" },
    "bgColor": { "type": "color", "default": "#131715", "label": "لون الخلفية" },
    "ringColor": { "type": "color", "default": "#64748B", "label": "لون المدار" },
    "orbColor": { "type": "color", "default": "#5AD47A", "label": "لون النبض" }
  },
  "data": {
    "time": {},
    "battery": {}
  },
  "layers": [
    {
      "type": "rect",
      "x": 2,
      "y": 2,
      "w": 196,
      "h": 196,
      "radius": "${'$'}cardRadius",
      "opacity": "${'$'}bgOpacity",
      "fill": "${'$'}bgColor",
      "stroke": "#FFFFFF1E",
      "strokeWidth": 1.5
    },
    {
      "type": "ellipse",
      "x": 38,
      "y": 38,
      "w": 124,
      "h": 124,
      "stroke": "${'$'}ringColor",
      "strokeWidth": 2.5,
      "opacity": 0.45,
      "anim": [
        {
          "prop": "scale",
          "keys": [{ "t": 0, "v": 0.94 }, { "t": 0.5, "v": 1.05 }, { "t": 1, "v": 0.94 }],
          "easing": "ease-in-out",
          "loop": "repeat"
        }
      ]
    },
    {
      "type": "ellipse",
      "x": 92,
      "y": 28,
      "w": 16,
      "h": 16,
      "fill": "${'$'}orbColor",
      "anim": [
        {
          "prop": "x",
          "keys": [{ "t": 0, "v": 34 }, { "t": 0.5, "v": 150 }, { "t": 1, "v": 34 }],
          "easing": "ease-in-out",
          "loop": "repeat"
        },
        {
          "prop": "y",
          "keys": [{ "t": 0, "v": 92 }, { "t": 0.25, "v": 30 }, { "t": 0.5, "v": 92 }, { "t": 0.75, "v": 152 }, { "t": 1, "v": 92 }],
          "easing": "linear",
          "loop": "repeat"
        },
        {
          "prop": "scale",
          "keys": [{ "t": 0, "v": 0.85 }, { "t": 0.5, "v": 1.25 }, { "t": 1, "v": 0.85 }],
          "easing": "ease-in-out",
          "loop": "repeat"
        }
      ]
    },
    {
      "type": "text",
      "x": 100,
      "y": 64,
      "text": "{battery.level}%",
      "font": "mono",
      "size": 30,
      "weight": "bold",
      "color": "#F8FAFC",
      "align": "center",
      "dir": "ltr"
    },
    {
      "type": "text",
      "x": 100,
      "y": 104,
      "text": "{time.hour}:{time.minute}",
      "font": "mono",
      "size": 16,
      "weight": "bold",
      "color": "${'$'}ringColor",
      "align": "center",
      "dir": "ltr"
    },
    {
      "type": "text",
      "x": 100,
      "y": 130,
      "text": "{battery.charging}",
      "size": 11,
      "weight": "bold",
      "color": "#CBD5E1",
      "align": "center",
      "dir": "rtl"
    }
  ]
}
""".trimIndent()

    /**
     * Prompt-crafted Widget #4 (2x2): Flat monochrome Focus Wave card with subtle animated SVG bezier waves.
     */
    val FOCUS_WAVE_JSON = """
{
  "format": "widget-spec",
  "version": 1,
  "name": "بطاقة التركيز والأمواج",
  "description": "بطاقة 2×2 مسطحة بلون غرافيت وأمواج SVG هادئة متحركة مع الوقت واليوم.",
  "size": { "cols": 2, "rows": 2 },
  "canvas": { "w": 200, "h": 200 },
  "fit": "contain",
  "background": "transparent",
  "opaque": false,
  "onTap": "open_app",
  "animation": { "fps": 6, "duration": 4, "loop": true },
  "params": {
    "title": { "type": "text", "default": "تركيز اليوم", "maxLength": 20, "label": "العنوان" },
    "bgOpacity": { "type": "number", "default": 0.92, "min": 0.0, "max": 1.0, "step": 0.05, "label": "شفافية الخلفية" },
    "cardRadius": { "type": "number", "default": 36, "min": 0, "max": 48, "step": 2, "label": "استدارة الزوايا" },
    "cardBg": { "type": "color", "default": "#131815", "label": "لون الخلفية" },
    "waveColor": { "type": "color", "default": "#5AD47A", "label": "لون الموجة" }
  },
  "data": {
    "time": {},
    "battery": {}
  },
  "layers": [
    {
      "type": "rect",
      "x": 2,
      "y": 2,
      "w": 196,
      "h": 196,
      "radius": "${'$'}cardRadius",
      "opacity": "${'$'}bgOpacity",
      "fill": "${'$'}cardBg",
      "stroke": "#FFFFFF24",
      "strokeWidth": 1.5
    },
    {
      "type": "path",
      "x": 0,
      "y": 116,
      "clip": { "x": 2, "y": 2, "w": 196, "h": 196, "radius": 34 },
      "d": "M 0 36 Q 50 6 100 32 Q 150 58 200 26 L 200 96 L 0 96 Z",
      "fill": "#5AD47A24",
      "anim": [
        {
          "prop": "y",
          "keys": [{ "t": 0, "v": 112 }, { "t": 0.5, "v": 124 }, { "t": 1, "v": 112 }],
          "easing": "ease-in-out",
          "loop": "repeat"
        }
      ]
    },
    {
      "type": "path",
      "x": 0,
      "y": 134,
      "clip": { "x": 2, "y": 2, "w": 196, "h": 196, "radius": 34 },
      "d": "M 0 28 Q 60 56 120 22 Q 165 2 200 30 L 200 90 L 0 90 Z",
      "fill": "#94A3B822",
      "anim": [
        {
          "prop": "y",
          "keys": [{ "t": 0, "v": 138 }, { "t": 0.5, "v": 126 }, { "t": 1, "v": 138 }],
          "easing": "ease-in-out",
          "loop": "repeat"
        }
      ]
    },
    {
      "type": "ellipse",
      "x": 24,
      "y": 24,
      "w": 14,
      "h": 14,
      "fill": "${'$'}waveColor",
      "anim": [
        {
          "prop": "scale",
          "keys": [{ "t": 0, "v": 0.85 }, { "t": 0.5, "v": 1.28 }, { "t": 1, "v": 0.85 }],
          "easing": "ease-in-out",
          "loop": "repeat"
        },
        {
          "prop": "opacity",
          "keys": [{ "t": 0, "v": 1 }, { "t": 0.5, "v": 0.45 }, { "t": 1, "v": 1 }],
          "easing": "ease-in-out",
          "loop": "repeat"
        }
      ]
    },
    {
      "type": "text",
      "x": 174,
      "y": 24,
      "text": "${'$'}title",
      "size": 14,
      "weight": "bold",
      "color": "#F4F6F8",
      "align": "start",
      "dir": "rtl"
    },
    {
      "type": "text",
      "x": 100,
      "y": 72,
      "text": "{time.hour}:{time.minute}",
      "font": "mono",
      "size": 34,
      "weight": "bold",
      "color": "#FFFFFF",
      "align": "center",
      "dir": "ltr"
    },
    {
      "type": "text",
      "x": 100,
      "y": 116,
      "text": "{time.weekday} · {battery.level}%",
      "size": 12,
      "weight": "bold",
      "color": "#CBD5E1",
      "align": "center",
      "dir": "rtl"
    }
  ]
}
""".trimIndent()

    /**
     * Canonical Android Widget Layout: Standard Toolbar (4x1) following developer.android.com/design/ui/mobile/guides/widgets/layouts.
     */
    val TOOLBAR_QUICK_JSON = """
{
  "format": "widget-spec",
  "version": 1,
  "name": "شريط أدوات سريع",
  "description": "تخطيط Toolbar رسمي 4×1 يعرض الوقت والبطارية وستريك GitHub في شريط أفقي متوازن.",
  "size": { "cols": 4, "rows": 1 },
  "canvas": { "w": 400, "h": 92 },
  "fit": "contain",
  "background": "transparent",
  "opaque": false,
  "onTap": "refresh",
  "animation": { "fps": 4, "duration": 4, "loop": true },
  "params": {
    "bgOpacity": { "type": "number", "default": 0.96, "min": 0.0, "max": 1.0, "step": 0.05, "label": "شفافية الخلفية" },
    "cardRadius": { "type": "number", "default": 28, "min": 0, "max": 46, "step": 2, "label": "استدارة الزوايا" },
    "cardBg": { "type": "color", "default": "#1D1E20", "label": "لون الخلفية" },
    "accentColor": { "type": "color", "default": "#5AD47A", "label": "اللون الأساسي" }
  },
  "data": {
    "github": { "user": "${'$'}setting.github_user" },
    "time": {},
    "battery": {}
  },
  "layers": [
    {
      "type": "rect",
      "x": 2,
      "y": 2,
      "w": 396,
      "h": 88,
      "radius": "${'$'}cardRadius",
      "opacity": "${'$'}bgOpacity",
      "fill": "${'$'}cardBg",
      "stroke": "#FFFFFF18",
      "strokeWidth": 1.2
    },
    {
      "type": "rect",
      "x": 16,
      "y": 20,
      "w": 92,
      "h": 52,
      "radius": 26,
      "fill": "#25272B",
      "stroke": "#3C3F44",
      "strokeWidth": 1
    },
    {
      "type": "text",
      "x": 62,
      "y": 36,
      "text": "{battery.level}%",
      "font": "mono",
      "size": 15,
      "weight": "bold",
      "color": "#F0F3F6",
      "align": "center",
      "dir": "ltr"
    },
    {
      "type": "text",
      "x": 200,
      "y": 26,
      "text": "{time.hour}:{time.minute}",
      "font": "mono",
      "size": 24,
      "weight": "bold",
      "color": "#F0F3F6",
      "align": "center",
      "dir": "ltr"
    },
    {
      "type": "text",
      "x": 200,
      "y": 57,
      "text": "{time.weekday}",
      "size": 11,
      "weight": "bold",
      "color": "#94A3B8",
      "align": "center",
      "dir": "rtl"
    },
    {
      "type": "rect",
      "x": 276,
      "y": 20,
      "w": 108,
      "h": 52,
      "radius": 26,
      "fill": "#193022",
      "stroke": "${'$'}accentColor",
      "strokeWidth": 1.2
    },
    {
      "type": "ellipse",
      "x": 292,
      "y": 41,
      "w": 10,
      "h": 10,
      "fill": "${'$'}accentColor",
      "anim": [
        {
          "prop": "opacity",
          "keys": [{ "t": 0, "v": 1 }, { "t": 0.5, "v": 0.35 }, { "t": 1, "v": 1 }],
          "easing": "ease-in-out",
          "loop": "repeat"
        }
      ]
    },
    {
      "type": "text",
      "x": 338,
      "y": 36,
      "text": "{github.streak.current} يوم",
      "size": 14,
      "weight": "bold",
      "color": "${'$'}accentColor",
      "align": "center",
      "dir": "rtl"
    }
  ]
}
""".trimIndent()

    /**
     * Canonical Android Widget Layout: Text & Hero Summary (4x2) following developer.android.com/design/ui/mobile/guides/widgets/layouts.
     */
    val TEXT_STATUS_JSON = """
{
  "format": "widget-spec",
  "version": 1,
  "name": "ملخص النشاط الرسمي",
  "description": "تخطيط Text Summary رسمي 4×2 بهيكلية Android القياسية: عنوان، رقم بارز، إحصاءات وشريط حالة.",
  "size": { "cols": 4, "rows": 2 },
  "canvas": { "w": 400, "h": 200 },
  "fit": "contain",
  "background": "transparent",
  "opaque": false,
  "onTap": "open_app",
  "animation": { "fps": 4, "duration": 6, "loop": true },
  "params": {
    "title": { "type": "text", "default": "ملخص النشاط", "maxLength": 22, "label": "العنوان" },
    "bgOpacity": { "type": "number", "default": 0.96, "min": 0.0, "max": 1.0, "step": 0.05, "label": "شفافية الخلفية" },
    "cardRadius": { "type": "number", "default": 26, "min": 0, "max": 48, "step": 2, "label": "استدارة الزوايا" },
    "cardBg": { "type": "color", "default": "#1D1E20", "label": "لون الخلفية" },
    "accentColor": { "type": "color", "default": "#5AD47A", "label": "لون التمييز" }
  },
  "data": {
    "github": { "user": "${'$'}setting.github_user" },
    "battery": {},
    "time": {}
  },
  "layers": [
    {
      "type": "rect",
      "x": 2,
      "y": 2,
      "w": 396,
      "h": 196,
      "radius": "${'$'}cardRadius",
      "opacity": "${'$'}bgOpacity",
      "fill": "${'$'}cardBg",
      "stroke": "#FFFFFF18",
      "strokeWidth": 1.2
    },
    {
      "type": "text",
      "x": 376,
      "y": 20,
      "text": "${'$'}title",
      "size": 15,
      "weight": "bold",
      "color": "#F0F3F6",
      "align": "start",
      "dir": "rtl"
    },
    {
      "type": "text",
      "x": 24,
      "y": 22,
      "text": "{github.user}",
      "font": "mono",
      "size": 12,
      "color": "#94A3B8",
      "align": "left",
      "dir": "ltr",
      "maxWidth": 150,
      "overflow": "ellipsis"
    },
    {
      "type": "text",
      "x": 376,
      "y": 54,
      "text": "{github.streak.current}",
      "font": "mono",
      "size": 54,
      "weight": "bold",
      "color": "${'$'}accentColor",
      "align": "start",
      "dir": "ltr"
    },
    {
      "type": "text",
      "x": 24,
      "y": 64,
      "text": "إجمالي: {github.total|number}",
      "size": 14,
      "weight": "bold",
      "color": "#F0F3F6",
      "align": "left",
      "dir": "rtl"
    },
    {
      "type": "text",
      "x": 24,
      "y": 90,
      "text": "أطول سلسلة: {github.streak.longest} يوم",
      "size": 12,
      "color": "#94A3B8",
      "align": "left",
      "dir": "rtl"
    },
    {
      "type": "rect",
      "x": 20,
      "y": 136,
      "w": 360,
      "h": 44,
      "radius": 22,
      "fill": "#25272B",
      "stroke": "#3C3F44",
      "strokeWidth": 1
    },
    {
      "type": "rect",
      "x": 28,
      "y": 170,
      "w": 78,
      "h": 6,
      "radius": 3,
      "fill": "${'$'}accentColor",
      "anim": [
        {
          "prop": "x",
          "keys": [{ "t": 0, "v": 28 }, { "t": 0.5, "v": 294 }, { "t": 1, "v": 28 }],
          "easing": "ease-in-out",
          "loop": "repeat"
        }
      ]
    },
    {
      "type": "text",
      "x": 200,
      "y": 147,
      "text": "اليوم: {github.today} مساهمة · بطارية {battery.level}%",
      "size": 12.5,
      "weight": "bold",
      "color": "#E2E8F0",
      "align": "center",
      "dir": "rtl"
    }
  ]
}
""".trimIndent()

    val MINIMAL_FLAT_JSON = FOCUS_WAVE_JSON

    val ALL = listOf(
        ExampleEntry(
            id = "builtin_github_snake",
            fileName = "github-snake.widget.json",
            titleAr = "ستريك GitHub + الثعبان",
            subtitleAr = "4×2 · شعار GitHub + زر Replay + ثعبان من 4 مقاطع",
            json = GITHUB_SNAKE_JSON,
        ),
        ExampleEntry(
            id = "builtin_toolbar_quick",
            fileName = "toolbar-quick.widget.json",
            titleAr = "شريط أدوات سريع",
            subtitleAr = "4×1 · تخطيط Toolbar رسمي من Android",
            json = TOOLBAR_QUICK_JSON,
        ),
        ExampleEntry(
            id = "builtin_text_status",
            fileName = "text-status.widget.json",
            titleAr = "ملخص النشاط الرسمي",
            subtitleAr = "4×2 · تخطيط Text Summary رسمي من Android",
            json = TEXT_STATUS_JSON,
        ),
        ExampleEntry(
            id = "builtin_dev_radar",
            fileName = "dev-radar.widget.json",
            titleAr = "رادار المطور الشامل",
            subtitleAr = "4×2 · مولّد بالبرومبت: GitHub + ساعة + شعاع متحرك",
            json = DEV_RADAR_JSON,
        ),
        ExampleEntry(
            id = "builtin_clock_digital",
            fileName = "clock-orbit.widget.json",
            titleAr = "ساعة المدار الرقمية",
            subtitleAr = "4×2 · مولّد بالبرومبت: حلقة دوارة + ثواني + بطارية",
            json = CLOCK_DIGITAL_JSON,
        ),
        ExampleEntry(
            id = "builtin_streak_compact",
            fileName = "github-streak-compact.widget.json",
            titleAr = "ستريك GitHub مصغر",
            subtitleAr = "2×2 · بطاقة مربعة مدمجة مع الثعبان",
            json = STREAK_COMPACT_JSON,
        ),
        ExampleEntry(
            id = "builtin_orbit_pulse",
            fileName = "orbit-pulse.widget.json",
            titleAr = "مدار الطاقة والوقت",
            subtitleAr = "2×2 · مولّد بالبرومبت: كوكب مداري + بطارية + ساعة",
            json = ORBIT_PULSE_JSON,
        ),
        ExampleEntry(
            id = "builtin_focus_wave",
            fileName = "focus-wave.widget.json",
            titleAr = "بطاقة التركيز والأمواج",
            subtitleAr = "2×2 · مولّد بالبرومبت: أمواج SVG هادئة",
            json = FOCUS_WAVE_JSON,
        ),
    )
}
