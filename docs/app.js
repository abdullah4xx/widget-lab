(() => {
  // 1) Auto-wire GitHub Repo & Releases URLs when deployed on *.github.io/<repo>/
  const host = window.location.hostname;
  const parts = window.location.pathname.split("/").filter(Boolean);
  if (host.endsWith(".github.io") && parts.length >= 1) {
    const owner = host.replace(".github.io", "");
    const repo = parts[0];
    const repoUrl = `https://github.com/${owner}/${repo}`;
    const releaseUrl = `${repoUrl}/releases`;
    ["navReleaseLink", "ctaReleaseBtn"].forEach((id) => {
      const el = document.getElementById(id);
      if (el) el.href = releaseUrl;
    });
    const repoBtn = document.getElementById("ctaRepoBtn");
    if (repoBtn) repoBtn.href = repoUrl;
  }

  // 2) Theme Toggle (calm dark obsidian <-> alabaster light)
  const html = document.documentElement;
  const savedTheme = localStorage.getItem("wl-theme");
  if (savedTheme === "light" || savedTheme === "dark") {
    html.dataset.theme = savedTheme;
  }
  const themeBtn = document.getElementById("themeToggle");
  if (themeBtn) {
    themeBtn.addEventListener("click", () => {
      const next = html.dataset.theme === "dark" ? "light" : "dark";
      html.dataset.theme = next;
      localStorage.setItem("wl-theme", next);
    });
  }

  // 3) Scroll Reveal Animations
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
      { threshold: 0.14 }
    );
    reveals.forEach((el) => io.observe(el));
  } else {
    reveals.forEach((el) => el.classList.add("visible"));
  }

  // 4) Interactive Spec Tabs & Copy
  const SNIPPETS = {
    format: `Languages & Format (widget-spec v1)
────────────────────────────────────
• File:     .widget.json  (or .widgetpack zip)
• Language: strict JSON (declarative data only)
• Vectors:  SVG path subset (M L H V C Q Z)
• Colors:   #RGB | #RRGGBB | #RRGGBBAA | transparent
• Bindings: $param  and  {source.path}
• Text:     UTF-8 (Arabic RTL supported)

Layers:     rect · ellipse · line · path · text · image · grid · snake
Sources:    github.* · time.* · battery.* · setting.github_user`,
    sample: `{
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
      "colors": ["#303236", "#0E4429", "#006D32", "#26A641", "#39D353"]
    },
    {
      "type": "snake",
      "eats": "contrib",
      "segments": 4,
      "color": "#EE4044",
      "shrink": 0.14
    }
  ]
}`,
    prompt: `Output ONLY one valid JSON object in a single \`\`\`json code block.

# Languages & Formats
- File format: "widget-spec" version 1 (.widget.json or .widgetpack)
- Spec language: strict JSON (no JS, Kotlin, HTML, scripts, or URLs)
- Vector paths: SVG path subset (M, L, H, V, C, Q, Z)
- Colors: #RGB, #RRGGBB, #RRGGBBAA, transparent, or $param
- Bindings: $param for params, {source.path} for live data
- Text: UTF-8 (supports Arabic RTL via "dir": "rtl"|"ltr"|"auto")`,
  };

  const codeEl = document.getElementById("specCode");
  const tabs = document.querySelectorAll(".spec-tab");
  const copyBtn = document.getElementById("copySpecBtn");
  const copyLabel = document.getElementById("copySpecLabel");
  let activeTab = "format";

  if (codeEl) codeEl.textContent = SNIPPETS.format;

  tabs.forEach((tab) => {
    tab.addEventListener("click", () => {
      tabs.forEach((t) => {
        t.classList.remove("active");
        t.setAttribute("aria-selected", "false");
      });
      tab.classList.add("active");
      tab.setAttribute("aria-selected", "true");
      activeTab = tab.dataset.tab || "format";
      if (codeEl) codeEl.textContent = SNIPPETS[activeTab];
    });
  });

  if (copyBtn && copyLabel) {
    copyBtn.addEventListener("click", async () => {
      try {
        await navigator.clipboard.writeText(SNIPPETS[activeTab]);
        copyLabel.textContent = "تم النسخ ✓";
        setTimeout(() => (copyLabel.textContent = "نسخ"), 1600);
      } catch {
        copyLabel.textContent = "انسخ يدوياً";
      }
    });
  }

  // 5) Live GitHub Contributions + 4-Segment Red Snake Canvas Animation
  const canvas = document.getElementById("snakeCanvas");
  if (!canvas) return;
  const ctx = canvas.getContext("2d");
  const statusEl = document.getElementById("snakeStatus");
  const replayBtn = document.getElementById("replaySnakeBtn");

  const COLS = 24;
  const ROWS = 7;
  const PALETTE = ["#303236", "#165B2A", "#198038", "#24A148", "#34C759"];

  // Deterministic pleasant pattern resembling real contribution activity
  function seedLevel(c, r) {
    const hash = Math.sin((c + 3) * 12.9898 + (r + 5) * 78.233) * 43758.5453;
    const v = hash - Math.floor(hash);
    if (v < 0.42) return 0;
    if (v < 0.62) return 1;
    if (v < 0.78) return 2;
    if (v < 0.91) return 3;
    return 4;
  }

  const levels = [];
  const path = [];
  for (let c = 0; c < COLS; c++) {
    const col = [];
    for (let r = 0; r < ROWS; r++) {
      col.push(seedLevel(c, r));
    }
    levels.push(col);
    // Serpentine boustrophedon sweep column-by-column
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

  function drawRoundedRect(x, y, w, h, r) {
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
  const CYCLE_MS = 9500;
  const PAUSE_FRAC = 0.08;
  const reduced = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

  function render(now) {
    const elapsed = (now - startTime) % CYCLE_MS;
    const rawFrac = reduced ? 0.36 : elapsed / CYCLE_MS;
    const activeFrac = Math.min(1, rawFrac / (1 - PAUSE_FRAC));
    const headPos = activeFrac * (activeIndices.length - 1);
    const eatenSet = new Set();
    const headIdx = Math.floor(headPos);
    const showSnake = rawFrac < 1 - PAUSE_FRAC;

    for (let i = 0; i <= headIdx; i++) {
      if (i < activeIndices.length) eatenSet.add(activeIndices[i]);
    }

    const W = canvas.width;
    const H = canvas.height;
    ctx.clearRect(0, 0, W, H);

    const gap = 6;
    const cellW = (W - gap * (COLS - 1)) / COLS;
    const cellH = (H - gap * (ROWS - 1)) / ROWS;
    const cell = Math.min(cellW, cellH);
    const totalW = cell * COLS + gap * (COLS - 1);
    const totalH = cell * ROWS + gap * (ROWS - 1);
    const ox = (W - totalW) / 2;
    const oy = (H - totalH) / 2;
    const radius = cell * 0.22;

    // Draw 24x7 board
    for (let c = 0; c < COLS; c++) {
      for (let r = 0; r < ROWS; r++) {
        const pathIdx = c % 2 === 0 ? c * ROWS + r : c * ROWS + (ROWS - 1 - r);
        const eaten = eatenSet.has(pathIdx);
        const lv = eaten ? 0 : levels[c][r];
        ctx.fillStyle = PALETTE[lv];
        drawRoundedRect(ox + c * (cell + gap), oy + r * (cell + gap), cell, cell, radius);
      }
    }

    // Draw 4 crisp discrete red tapered rounded-square snake segments
    if (showSnake) {
      const segCount = 4;
      for (let s = segCount - 1; s >= 0; s--) {
        const target = headIdx - s;
        if (target < 0 || target >= activeIndices.length) continue;
        const p = path[activeIndices[target]];
        const factor = Math.max(0.46, 1 - s * 0.14);
        const size = cell * factor;
        const cx = ox + p.c * (cell + gap) + cell / 2;
        const cy = oy + p.r * (cell + gap) + cell / 2;
        ctx.fillStyle = "#EE4044";
        drawRoundedRect(cx - size / 2, cy - size / 2, size, size, size * 0.34);
      }
    }

    if (statusEl) {
      const pct = Math.round(activeFrac * 100);
      statusEl.textContent = showSnake ? `Eating: ${pct}%` : "Resetting…";
    }

    if (!reduced) {
      requestAnimationFrame(render);
    }
  }

  if (replayBtn) {
    replayBtn.addEventListener("click", () => {
      startTime = performance.now();
      replayBtn.classList.remove("spinning");
      void replayBtn.offsetWidth;
      replayBtn.classList.add("spinning");
      if (reduced) render(startTime);
    });
  }

  requestAnimationFrame(render);
})();
