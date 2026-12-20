package com.widget.lab

import android.graphics.Color
import com.widget.lab.engine.BuiltInExamples
import com.widget.lab.engine.ColorParser
import com.widget.lab.engine.ContributionDay
import com.widget.lab.engine.GithubContributionsParser
import com.widget.lab.engine.GithubData
import com.widget.lab.engine.GithubStreak
import com.widget.lab.engine.PromptBuilder
import com.widget.lab.engine.SnakeEngine
import com.widget.lab.engine.SpecValidator
import com.widget.lab.engine.WidgetPackReader
import com.widget.lab.engine.WidgetRenderer
import com.widget.lab.engine.WidgetRuntimeData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WidgetEngineUnitTest {
    @Test
    fun builtInAndPromptGeneratedWidgets_allValidateCleanly() {
        assertTrue("Expected at least 6 built-in/prompt-crafted widgets", BuiltInExamples.ALL.size >= 6)
        for (example in BuiltInExamples.ALL) {
            val result = SpecValidator.validate(example.json)
            assertTrue(
                "Example ${example.id} failed validation: ${result.errors}",
                result.ok && result.errors.isEmpty(),
            )
            assertNotNull("Expected parsed spec for ${example.id}", result.spec)
        }
    }

    @Test
    fun promptBuilder_includesSchemaSourcesAndLimits() {
        val prompt = PromptBuilder.buildModelPrompt(
            userRequest = "ودجت ساعة مدارية مع بطارية",
            maxFrames = 16,
            maxFps = 6,
            enabledSources = setOf("github", "time", "battery"),
        )
        assertTrue(prompt.contains("widget-spec"))
        assertTrue(prompt.contains("fps <= 6"))
        assertTrue(prompt.contains("at most 16 frames"))
        assertTrue(prompt.contains("github.days"))
        assertTrue(prompt.contains("battery"))
    }

    @Test
    fun colorParser_parsesRrggbbaaAlphaCorrectly() {
        assertEquals(0, Color.alpha(ColorParser.parse("#0C111800")))
        assertEquals(128, Color.alpha(ColorParser.parse("#FF4D5A80")))
        assertEquals(255, Color.alpha(ColorParser.parse("#2EE56B")))
        assertEquals(Color.TRANSPARENT, ColorParser.parse("transparent"))
    }

    @Test
    fun renderer_supportsFullBackgroundTransparency() {
        val validation = SpecValidator.validate(BuiltInExamples.GITHUB_SNAKE_JSON)
        val spec = requireNotNull(validation.spec)
        val renderer = WidgetRenderer()
        val data = WidgetRuntimeData(
            githubUser = "octocat",
            github = GithubData(
                user = "octocat",
                days = List(120) { ContributionDay("2026-12-01", it % 4, it % 5) },
                streak = GithubStreak(current = 12, longest = 30),
                total = 420,
                today = 3,
                fetchedAtMillis = 1_766_200_000_000L,
            ),
        )
        val opaqueBmp = renderer.renderFrame(spec, mapOf("bgOpacity" to 1.0), data, 400, 200, 0, 8)
        val transparentBmp = renderer.renderFrame(spec, mapOf("bgOpacity" to 0.0), data, 400, 200, 0, 8)
        try {
            // Empty background pixel at (20, 185) should be opaque in opaqueBmp and fully transparent in transparentBmp
            assertTrue("Expected solid background alpha > 200", Color.alpha(opaqueBmp.getPixel(20, 185)) > 200)
            assertEquals(0, Color.alpha(transparentBmp.getPixel(20, 185)))
        } finally {
            opaqueBmp.recycle()
            transparentBmp.recycle()
        }
    }

    @Test
    fun renderer_animatesPromptCraftedWidgetsAcrossFrames() {
        val renderer = WidgetRenderer()
        val sampleDays = List(120) { ContributionDay("2026-12-01", it % 4, it % 5) }
        val data = WidgetRuntimeData(
            githubUser = "octocat",
            github = GithubData("octocat", sampleDays, GithubStreak(7, 21), 250, 2, fetchedAtMillis = 1_766_200_000_000L),
            batteryLevel = 84,
            batteryCharging = false,
            timeEpochMillis = 1_766_200_000_000L,
        )

        for (example in BuiltInExamples.ALL) {
            val spec = requireNotNull(SpecValidator.validate(example.json).spec)
            val f0 = renderer.renderFrame(spec, emptyMap(), data, 320, 160, 0, 8)
            val f4 = renderer.renderFrame(spec, emptyMap(), data, 320, 160, 4, 8)
            var diffs = 0
            for (y in 0 until f0.height step 4) {
                for (x in 0 until f0.width step 4) {
                    if (f0.getPixel(x, y) != f4.getPixel(x, y)) diffs++
                }
            }
            f0.recycle()
            f4.recycle()
            assertTrue("Widget ${example.id} should animate visibly between frame 0 and 4", diffs > 0)
        }
    }

    @Test
    fun renderer_snakeContinuousProgressAdvancesAndPauses() {
        val spec = requireNotNull(SpecValidator.validate(BuiltInExamples.GITHUB_SNAKE_JSON).spec)
        val renderer = WidgetRenderer()
        val sampleDays = List(24 * 7) { idx ->
            val level = if ((idx * 13 + idx / 7 * 5) % 4 == 0) 0 else 1 + (idx * 7) % 4
            ContributionDay("2026-12-01", level * 2, level)
        }
        val data = WidgetRuntimeData(
            githubUser = "developer",
            github = GithubData("developer", sampleDays, GithubStreak(12, 24), 480, 3, fetchedAtMillis = 1_766_200_000_000L),
        )
        val mid = renderer.renderFrameAtProgress(spec, emptyMap(), data, 800, 400, 0.36f)
        val pause = renderer.renderFrameAtProgress(spec, emptyMap(), data, 800, 400, 0.96f)
        try {
            var diffs = 0
            for (y in 0 until mid.height step 4) {
                for (x in 0 until mid.width step 4) {
                    if (mid.getPixel(x, y) != pause.getPixel(x, y)) diffs++
                }
            }
            assertTrue("Expected visible difference between mid-sweep and empty-grid pause", diffs > 100)
        } finally {
            mid.recycle()
            pause.recycle()
        }
    }

    @Test
    fun validator_collectsAllJsonPointerErrors() {
        val badSpec = """
            {
              "format": "wrong",
              "version": 99,
              "name": "",
              "size": { "cols": 10, "rows": 2 },
              "unknownKey": 123,
              "x-note": "allowed extension note",
              "layers": [
                { "type": "rect", "w": 50, "h": 50, "fill": "not-a-color" },
                { "type": "snake", "eats": "missing_grid" }
              ]
            }
        """.trimIndent()

        val result = SpecValidator.validate(badSpec)
        assertFalse(result.ok)
        val paths = result.errors.map { it.path }.toSet()
        assertTrue("/format" in paths)
        assertTrue("/version" in paths)
        assertTrue("/name" in paths)
        assertTrue("/size/cols" in paths)
        assertTrue("/unknownKey" in paths)
        assertFalse("/x-note" in paths)
        assertTrue("/layers/0/fill" in paths)
        assertTrue("/layers/1/eats" in paths)
    }

    @Test
    fun snakeEngine_boustrophedonVisitsEveryCellExactlyOnce() {
        val cols = 14
        val rows = 7
        val path = SnakeEngine.buildBoustrophedonPath(cols, rows)
        assertEquals(cols * rows, path.size)
        assertEquals(cols * rows, path.toSet().size)
        for (i in 0 until path.lastIndex) {
            val a = path[i]
            val b = path[i + 1]
            val dist = kotlin.math.abs(a.col - b.col) + kotlin.math.abs(a.row - b.row)
            assertEquals("Step $i not adjacent: $a -> $b", 1, dist)
        }
        assertNotEquals(path.first(), path.last())
    }

    @Test
    fun githubStreak_handlesTodayZeroGracePeriod() {
        val days = listOf(
            ContributionDay("2026-12-17", 2, 1),
            ContributionDay("2026-12-18", 5, 3),
            ContributionDay("2026-12-19", 1, 1),
            ContributionDay("2026-12-20", 0, 0),
        )
        val streak = GithubContributionsParser.calculateStreak(days, todayIso = "2026-12-20")
        assertEquals(3, streak.current)
        assertEquals(3, streak.longest)
    }

    @Test
    fun githubUsername_validatesStrictly() {
        assertTrue(GithubContributionsParser.isValidUsername("octocat"))
        assertTrue(GithubContributionsParser.isValidUsername("my-user-123"))
        assertFalse(GithubContributionsParser.isValidUsername("../evil"))
        assertFalse(GithubContributionsParser.isValidUsername("bad--name"))
        assertFalse(GithubContributionsParser.isValidUsername(""))
    }

    @Test
    fun packReader_blocksZipSlipPaths() {
        assertFalse(WidgetPackReader.isSafeEntryPath("../widget.json"))
        assertFalse(WidgetPackReader.isSafeEntryPath("/etc/passwd"))
        assertFalse(WidgetPackReader.isSafeEntryPath("assets/../../secret.png"))
        assertTrue(WidgetPackReader.isSafeEntryPath("widget.json"))
        assertTrue(WidgetPackReader.isSafeEntryPath("assets/logo.png"))
    }

    @Test
    fun validator_catchesEdgeCasesForParamsImageClipAndGradients() {
        val edgeBad = """
            {
              "format": "widget-spec",
              "version": 1,
              "name": "Edge Validation",
              "size": { "cols": 2, "rows": 2 },
              "params": {
                "stepZero": { "type": "number", "default": 1, "min": 0, "max": 10, "step": 0 },
                "badLen": { "type": "text", "default": "ok", "maxLength": 0 }
              },
              "layers": [
                { "type": "rect", "w": 50, "h": 50, "clip": "invalid", "fill": { "gradient": "linear", "angle": "bad", "stops": [[1.5, "#000000"], [0.0, "#FFFFFF"]] } },
                { "type": "image", "src": "assets/icon.png", "w": 40, "h": 40, "fit": "tile" },
                { "type": "rect", "w": 20, "h": 20, "anim": [ { "prop": "color", "keys": [{ "t": 0, "v": 123 }, { "t": 1, "v": "#FFFFFF" }] } ] }
              ]
            }
        """.trimIndent()
        val result = SpecValidator.validate(edgeBad)
        assertFalse(result.ok)
        val paths = result.errors.map { it.path }.toSet()
        assertTrue("/params/stepZero/step" in paths)
        assertTrue("/params/badLen/maxLength" in paths)
        assertTrue("/layers/0/clip" in paths)
        assertTrue("/layers/0/fill/angle" in paths)
        assertTrue("/layers/0/fill/stops/0/0" in paths)
        assertTrue("/layers/1/fit" in paths)
        assertTrue("/layers/2/anim/0/keys/0/v" in paths)
    }

    @Test
    fun renderer_handlesUnsortedGradientsImageFitAndTextClipSafely() {
        val specJson = """
            {
              "format": "widget-spec",
              "version": 1,
              "name": "Gradient & Clip Test",
              "size": { "cols": 2, "rows": 2 },
              "canvas": { "w": 200, "h": 200 },
              "layers": [
                {
                  "type": "rect",
                  "x": 0, "y": 0, "w": 200, "h": 200,
                  "fill": { "gradient": "linear", "angle": 45, "stops": [[1, "#111111"], [0, "#EEEEEE"]] }
                },
                {
                  "type": "ellipse",
                  "x": 20, "y": 20, "w": 80, "h": 80,
                  "fill": { "gradient": "radial", "stops": [[1, "#FF0000"], [0.5, "#00FF00"], [0, "#0000FF"]] }
                },
                {
                  "type": "text",
                  "x": 100, "y": 120,
                  "text": "نص عربي طويل جداً لاختبار القص الدقيق",
                  "size": 16,
                  "color": "#FFFFFF",
                  "align": "center",
                  "dir": "rtl",
                  "maxWidth": 90,
                  "overflow": "clip"
                }
              ]
            }
        """.trimIndent()
        val spec = requireNotNull(SpecValidator.validate(specJson).spec)
        val renderer = WidgetRenderer()
        val bmp = renderer.renderFrame(spec, emptyMap(), WidgetRuntimeData(), 200, 200, 0, 1)
        try {
            assertEquals(200, bmp.width)
            assertEquals(200, bmp.height)
        } finally {
            bmp.recycle()
        }
    }

    @Test
    fun renderer_isolatesAssetCacheByContentHashAndFormatsFloats() {
        val bmp1 = android.graphics.Bitmap.createBitmap(10, 10, android.graphics.Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.RED)
        }
        val bmp2 = android.graphics.Bitmap.createBitmap(10, 10, android.graphics.Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.BLUE)
        }
        val bytes1 = java.io.ByteArrayOutputStream().also { bmp1.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
        val bytes2 = java.io.ByteArrayOutputStream().also { bmp2.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
        bmp1.recycle()
        bmp2.recycle()

        val specJson = """
            {
              "format": "widget-spec",
              "version": 1,
              "name": "Asset Isolation",
              "size": { "cols": 2, "rows": 2 },
              "canvas": { "w": 100, "h": 100 },
              "layers": [
                { "type": "image", "src": "assets/tile.png", "x": 0, "y": 0, "w": 100, "h": 100, "fit": "cover" }
              ]
            }
        """.trimIndent()
        val spec = requireNotNull(SpecValidator.validate(specJson, setOf("assets/tile.png")).spec)
        val renderer = WidgetRenderer()
        val out1 = renderer.renderFrame(spec, emptyMap(), WidgetRuntimeData(assets = mapOf("assets/tile.png" to bytes1)), 100, 100, 0, 1)
        val out2 = renderer.renderFrame(spec, emptyMap(), WidgetRuntimeData(assets = mapOf("assets/tile.png" to bytes2)), 100, 100, 0, 1)
        try {
            assertEquals(Color.RED, out1.getPixel(50, 50))
            assertEquals(Color.BLUE, out2.getPixel(50, 50))
        } finally {
            out1.recycle()
            out2.recycle()
        }

        val resolved = com.widget.lab.engine.ExpressionResolver.resolveText(
            template = "{github.total|number}",
            params = emptyMap(),
            overrides = emptyMap(),
            data = WidgetRuntimeData(github = GithubData("u", emptyList(), GithubStreak(0, 0), 12500, 0, 0L)),
        )
        assertEquals("12,500", resolved)
    }
}
