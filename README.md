<div align="center">

<p align="right">
  <strong>English</strong> · <a href="README.ar.md">العربية</a>
</p>

<img src="assets/brand/widget-lab-logo.svg" alt="Widget Lab Logo" width="290" />

<br />

<h3>Declarative JSON-to-Home-Screen Android Widget Studio</h3>

<p>
  Import, validate, visually customize, and pin animated Android home-screen widgets from a single pure-data <code>.widget.json</code> or <code>.widgetpack</code> file — with zero executable script inside specs.
</p>

<p>
  <a href="https://abdullah4xx.github.io/widget-lab/"><img src="https://img.shields.io/badge/Website-Live%20Showcase-C5F36A?style=for-the-badge&labelColor=141617" alt="Live Showcase Website" /></a>
  &nbsp;
  <a href="https://github.com/abdullah4xx/widget-lab/releases"><img src="https://img.shields.io/badge/Releases-Download%20APK-F2F4F3?style=for-the-badge&logo=android&logoColor=0B0C0D&labelColor=141617" alt="Download APK Release" /></a>
  &nbsp;
  <a href="#widget-spec-v1"><img src="https://img.shields.io/badge/Spec-widget--spec%20v1-A1AAA6?style=for-the-badge&labelColor=141617" alt="widget-spec v1" /></a>
  &nbsp;
  <img src="https://img.shields.io/badge/Android-7.0%2B%20(SDK%2024--37)-69716D?style=for-the-badge&labelColor=141617" alt="Android 7.0+" />
</p>

<br />

<a href="https://abdullah4xx.github.io/widget-lab/">
  <img src="assets/brand/widget-lab-banner.svg" alt="Widget Lab — Declarative JSON to Home Screen Widget Studio Banner" width="100%" />
</a>

<sub>
  Static GitHub-compatible SVG preview above · <a href="https://abdullah4xx.github.io/widget-lab/">View the interactive & animated showcase on the official website</a> or inspect <a href="assets/brand/widget-lab-animated.svg"><code>widget-lab-animated.svg</code></a>.
</sub>

</div>

---

## Table of Contents

- [Overview](#overview)
- [Rendered Widgets & App Showcase](#rendered-widgets--app-showcase)
- [Core Capabilities](#core-capabilities)
- [How It Works](#how-it-works)
- [`widget-spec` v1 Reference](#widget-spec-v1)
- [Installation & Building](#installation--building)
- [Architecture & Project Structure](#architecture--project-structure)
- [Privacy & Permissions](#privacy--permissions)
- [Contributing & License](#contributing--license)

---

## Overview

Most Android widget tools lock you into static built-in templates or execute heavy scripting runtimes. **Widget Lab** takes a declarative, data-only approach built in **Kotlin** and **Jetpack Compose**:

- **Pure-data widget definitions** (`widget-spec` v1): JSON schemas describe geometry, vector paths, typography, animations, customizable parameters, and live data bindings — with **zero** JavaScript, HTML, Kotlin eval, math expressions, or external URLs inside specs.
- **Built-in CPU frame renderer & Android launcher integration**: Renders deterministic frames cleanly inside Android's `RemoteViews` Binder IPC memory budget using `ViewFlipper` animation playback (`WidgetLabProvider`) and periodic background updates (`JobScheduler`).
- **Obsidian Creative Studio interface**: A dark-first (`#0B0C0D`), distraction-free Arabic RTL Android workspace with bundled local `Inter`, `IBM Plex Sans Arabic`, and `JetBrains Mono` typography.

---

## Rendered Widgets & App Showcase

> Every image below is captured directly from the app's Jetpack Compose UI and the `WidgetRenderer` engine.

### Real Rendered Built-in Widgets

<table>
  <tr>
    <td align="center" width="50%">
      <img src="assets/screenshots/widget-github-snake.png" alt="GitHub Snake 4x2 Widget rendered by WidgetRenderer" width="100%" />
      <br />
      <sub><strong>GitHub Contributions + Snake (4×2)</strong> · 24×7 public graph + 4-segment tapered snake</sub>
    </td>
    <td align="center" width="50%">
      <img src="assets/screenshots/widget-dev-radar.png" alt="Dev Radar 4x2 Widget rendered by WidgetRenderer" width="100%" />
      <br />
      <sub><strong>Developer Radar (4×2)</strong> · Time, battery, GitHub grid, snake, and streak ring</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="assets/screenshots/widget-streak-compact.png" alt="Compact GitHub Streak 2x2 Widget" width="220" />
      <br />
      <sub><strong>Compact Streak (2×2)</strong></sub>
    </td>
    <td align="center" width="33%">
      <img src="assets/screenshots/widget-orbit-pulse.png" alt="Orbit Pulse 2x2 Widget" width="220" />
      <br />
      <sub><strong>Orbit Power &amp; Time (2×2)</strong></sub>
    </td>
    <td align="center" width="33%">
      <img src="assets/screenshots/widget-focus-wave.png" alt="Focus Wave 2x2 Widget" width="220" />
      <br />
      <sub><strong>Focus Wave Card (2×2)</strong></sub>
    </td>
  </tr>
  <tr>
    <td align="center" colspan="2">
      <img src="assets/screenshots/widget-toolbar-quick.png" alt="Quick Toolbar 4x1 Widget" width="460" />
      <br />
      <sub><strong>Quick Status Toolbar (4×1)</strong> · Battery, live clock, and streak pill</sub>
    </td>
  </tr>
</table>

### Application Screens (Obsidian Creative Studio)

<table>
  <tr>
    <td align="center" width="33%">
      <img src="assets/screenshots/screen-studio.png" alt="Widget Lab Studio Library Screen" width="250" />
      <br />
      <sub><strong>Studio Library</strong> · Filter, search, live preview backdrops, and one-tap pinning</sub>
    </td>
    <td align="center" width="33%">
      <img src="assets/screenshots/screen-editor.png" alt="Widget Lab Parameter Editor Screen" width="250" />
      <br />
      <sub><strong>Parameter Editor</strong> · Frame scrubber, KB/frame readout, HSV/Alpha/HEX color picker</sub>
    </td>
    <td align="center" width="33%">
      <img src="assets/screenshots/screen-import.png" alt="Widget Lab Guided Import Screen" width="250" />
      <br />
      <sub><strong>Guided Import</strong> · 4-step workflow for <code>.widget.json</code>, <code>.widgetpack</code>, clipboard &amp; Share</sub>
    </td>
  </tr>
</table>

---

## Core Capabilities

- **Studio Library & Live Stage**: Manage all 8 built-in templates and custom imported widgets, filter by `All`, `Animated`, `GitHub`, `Pinned`, `2×2`, or `4×2`, preview transparency against `Grid`, `Dark`, `Slate`, and `Light` backdrops, and pin, duplicate, rename, or export `.widget.json` files.
- **Auto-Generated Parameter Editor**: Dynamically builds grouped controls (`Colors`, `Appearance`, `Dimensions`, `Typography`, `Effects`, `Data`, `Advanced`) directly from each widget's `params` block with HSV/Alpha/HEX fine-tuning, numeric sliders, choice pills, toggles, and real-time frame scrubbing.
- **Hardened Import & Full-Pointer Validation**: Supports system file picker (`.widget.json` and `.widgetpack` ZIP archives up to 8 MB / 64 entries with zip-slip protection), clipboard paste, and Android `ACTION_SEND` Share Intent extraction (automatically unwrapping fenced ```` ```json ```` blocks). `SpecValidator` collects **every** error with exact JSON Pointers (`/layers/0/...`) and generates a one-tap `"Copy Fix Errors for AI"` prompt.
- **Prompt Designer**: Outputs concise, limits-aware prompts scoped strictly to `widget-spec` v1, your enabled live data sources (`github`, `time`, `battery`), and your device's frame/FPS settings.
- **Public GitHub Contributions Sync**: Fetches public GitHub contribution graphs via HTTPS `HttpURLConnection` (`github.com/users/<username>/contributions`) with **no API token or sign-in required**, caching streaks and counts locally and refreshing periodically via `JobScheduler` (`15–360 min`).
- **Home-Screen Engine & Binder IPC Guard**: Supports `AppWidgetProvider`, reconfigurable `WidgetConfigActivity`, Android 12+ (`API 31+`) dynamic sizing & rounded corners, tap actions (`open_app`, `refresh`, `none`), `RGB_565` optimization for opaque widgets, and automatic downscaling to stay safely under Android's `1 MB` Binder IPC parcel limit.
- **Built-in Diagnostics & Render Benchmark**: Inspects device screen metrics, launcher details (with ColorOS background guidance where applicable), Binder memory budget (`6 × ScreenW × ScreenH × safetyFactor`), live multi-frame render latency benchmarks, and filterable runtime logs.

---

## How It Works

1. **Create or Import**: Pick a `.widget.json` file, import a `.widgetpack` archive (with `widget.json` + `assets/`), share JSON directly from an AI chat app, or generate a fresh spec prompt in **Prompt Designer**.
2. **Validate Strictly**: `SpecValidator` checks schema rules, limits, `$param` references, and SVG path commands without executing any code, reporting exact JSON Pointer errors if anything needs adjustment.
3. **Customize Visually**: Adjust colors, background opacity, corner radius, dimensions, or text right inside the live **Editor** while inspecting memory per frame.
4. **Pin to Home Screen**: Tap **Pin** (or add `Widget Lab` from your launcher's widget picker) to render and schedule crisp animated frames via `RemoteViews` and `ViewFlipper`.

---

## `widget-spec` v1

A widget specification is a strict JSON object declaring metadata, sizing, parameters, live data requests, and bottom-to-top layers.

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
    "accentColor": { "type": "color", "default": "#2EE555", "label": "Peak Color" },
    "snakeColor": { "type": "color", "default": "#EE4044", "label": "Snake Color" }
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

### Supported Primitives & Engine Limits

| Category | Supported Values / Limits |
|---|---|
| **Layer Types (8)** | `rect`, `ellipse`, `line`, `path` (SVG subset: `M L H V C Q Z`), `text` (RTL/LTR/auto, `sans`/`mono`, `clip`/`shrink`/`ellipsis`), `image` (`.widgetpack` `assets/`), `grid`, `snake` |
| **Parameter Types (5)** | `color`, `number`, `text`, `bool`, `choice` — referenced via `$paramName` |
| **Animation Properties** | `opacity`, `x`, `y`, `scale`, `rotation`, `color` · Easings: `linear`, `ease-in`, `ease-out`, `ease-in-out` · Loops: `none`, `repeat`, `pingpong` |
| **Live Data Bindings** | `{github.days}`, `{github.user}`, `{github.streak.current}`, `{github.streak.longest}`, `{github.total}`, `{github.today}`, `{github.stale}`, `{time.hour}`, `{time.minute}`, `{time.second}`, `{time.date}`, `{time.weekday}`, `{battery.level}`, `{battery.charging}`, `$setting.github_user` |
| **Tap Actions (`onTap`)** | `open_app`, `refresh`, `none` |
| **Hard Engine Limits** | JSON `≤ 512 KB` · `.widgetpack` `≤ 8 MB` & `≤ 64` entries · `≤ 200` layers · Canvas `≤ 2048 × 2048` · `≤ 50` params · `≤ 30` FPS · `≤ 2000` SVG commands |

---

## Installation & Building

### Option 1: Download Prebuilt APK
Download the latest APK directly from **[GitHub Releases](https://github.com/abdullah4xx/widget-lab/releases)** (built automatically via `.github/workflows/release.yml` on pushes to `main` and `v*` tags).

### Option 2: Build Locally from Source
Requirements: **JDK 17** and Android SDK (configured with `compileSdk 37` / `minSdk 24`).

```bash
# Build Debug APK
./gradlew :app:assembleDebug

# Run Unit & Robolectric Tests
./gradlew :app:testDebugUnitTest
```

> **Note for GitHub Pages maintainers**: `.github/workflows/pages.yml` deploys the `./docs` directory via GitHub Actions. Ensure **Settings → Pages → Build and deployment → Source** is set to **GitHub Actions** before running or pushing workflow updates.

---

## Architecture & Project Structure

```text
widget-lab/
├── app/src/main/java/com/example/
│   ├── data/        Local widget & override storage, settings, GitHub cache, runtime logs
│   ├── engine/      SpecValidator, ExpressionResolver, TimelineEvaluator, SnakeEngine,
│   │                SvgPathParser, WidgetRenderer, WidgetPackReader, PromptBuilder, BuiltInExamples
│   ├── net/         GithubFetcher (lightweight HTTPS HttpURLConnection parser, zero token)
│   ├── widget/      WidgetLabProvider, WidgetFrameUpdater (Binder IPC guard & ViewFlipper),
│   │                WidgetConfigActivity
│   ├── work/        WidgetRefreshJobService (periodic JobScheduler refresh)
│   └── ui/          Obsidian Creative Studio theme, components, navigation & Compose screens
├── assets/
│   ├── brand/       Brand logo, mark, favicon, static README banner & animated SVG showcase
│   ├── screenshots/ Real rendered widget PNGs and Android Jetpack Compose UI captures
│   └── social/      Open Graph preview image (1200×630)
├── docs/            Bilingual (EN / AR) Obsidian Studio website deployed to GitHub Pages
└── .github/workflows/
    ├── release.yml  Automated APK build & GitHub Release publishing
    └── pages.yml    Automated GitHub Pages deployment from ./docs
```

---

## Privacy & Permissions

- **Minimal install-time permissions only**: `android.permission.INTERNET` and `android.permission.ACCESS_NETWORK_STATE`.
- **No user tracking or analytics SDKs**.
- **No authentication or tokens required**: GitHub contribution charts are read strictly from public user contribution pages.
- **No arbitrary code execution**: `.widget.json` and `.widgetpack` files are strictly parsed as declarative data with zip-slip, decompression-bomb, and size guards.

---

## Contributing & License

Contributions, bug reports, and new declarative `widget-spec` v1 templates are welcome via Issues and Pull Requests on [GitHub](https://github.com/abdullah4xx/widget-lab).

Before submitting changes touching engine validation or rendering:
1. Keep specs strictly declarative (no executable expressions or external network fetches inside specs).
2. Run `./gradlew :app:testDebugUnitTest` and `./gradlew :app:assembleDebug` to verify all unit and Robolectric tests pass.

**License**: No open-source `LICENSE` file is currently included in this repository. All rights remain with the repository author unless a license file is added.
