package com.widget.lab.engine

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Strict full-error-list validator for `widget-spec` v1 (Section 9.7 & 9.8).
 * Collects EVERY error with a JSON Pointer path so AI models can fix files in one shot.
 */
object SpecValidator {
    private val ROOT_KEYS = setOf(
        "format", "version", "name", "description", "size", "canvas",
        "fit", "background", "opaque", "animation", "params", "data",
        "layers", "onTap",
    )

    private val COMMON_LAYER_KEYS = setOf("type", "id", "opacity", "x", "y", "scale", "rotation", "anim", "clip")
    private val VALID_EASING = setOf("linear", "ease-in", "ease-out", "ease-in-out")
    private val VALID_ANIM_LOOP = setOf("none", "repeat", "pingpong")
    private val VALID_ANIM_PROP = setOf("opacity", "x", "y", "scale", "rotation", "color")
    private val VALID_ALIGN = setOf("start", "center", "end", "left", "right")
    private val VALID_DIR = setOf("auto", "rtl", "ltr")
    private val VALID_OVERFLOW = setOf("clip", "shrink", "ellipsis")
    private val VALID_CAP = setOf("butt", "round", "square")

    fun validate(
        specJson: String,
        availableAssets: Set<String>? = null,
        maxFramesHint: Int = 24,
    ): ValidationResult {
        val errors = mutableListOf<ValidationIssue>()
        val warnings = mutableListOf<ValidationIssue>()

        val byteSize = specJson.toByteArray(Charsets.UTF_8).size
        if (specJson.isBlank()) {
            return ValidationResult(
                ok = false,
                errors = listOf(ValidationIssue("/", "empty_json", "الملف فارغ. الصق كود JSON أو اختر ملفاً.")),
                warnings = emptyList(),
            )
        }
        if (byteSize > EngineLimits.MAX_JSON_BYTES) {
            return ValidationResult(
                ok = false,
                errors = listOf(ValidationIssue("/", "json_too_large", "حجم الملف (${byteSize / 1024}KB) يتجاوز الحد الأقصى (512KB).")),
                warnings = emptyList(),
            )
        }

        val root = try {
            JSONObject(specJson)
        } catch (e: JSONException) {
            return ValidationResult(
                ok = false,
                errors = listOf(ValidationIssue("/", "invalid_json", "خطأ في صيغة JSON: ${e.message ?: "غير صالح"}")),
                warnings = emptyList(),
            )
        }

        checkUnknownKeys(root, ROOT_KEYS, "", errors)

        // format
        val format = root.opt("format") as? String
        if (format != "widget-spec") {
            errors.add(ValidationIssue("/format", "invalid_format", "يجب أن تكون قيمة format ثابتة وهي \"widget-spec\"."))
        }

        // version
        val versionAny = root.opt("version")
        val version = if (versionAny is Int || versionAny is Long) (versionAny as Number).toInt() else -1
        if (version < 1) {
            errors.add(ValidationIssue("/version", "invalid_version", "الحقل version إجباري ويجب أن يكون عدداً صحيحاً ≥ 1."))
        } else if (version > EngineLimits.SUPPORTED_SPEC_VERSION) {
            errors.add(
                ValidationIssue(
                    "/version",
                    "unsupported_version",
                    "نسخة الصيغة ($version) أحدث من النسخة المدعومة (${EngineLimits.SUPPORTED_SPEC_VERSION}).",
                )
            )
        }

        // name & description
        val name = (root.opt("name") as? String)?.trim().orEmpty()
        if (name.isEmpty()) {
            errors.add(ValidationIssue("/name", "missing_name", "الحقل name إجباري ولا يمكن أن يكون فارغاً."))
        } else if (name.length > EngineLimits.MAX_NAME_LENGTH) {
            errors.add(ValidationIssue("/name", "name_too_long", "طول name يجب ألا يتجاوز ${EngineLimits.MAX_NAME_LENGTH} حرفاً."))
        }

        val description = (root.opt("description") as? String).orEmpty()
        if (description.length > EngineLimits.MAX_DESCRIPTION_LENGTH) {
            warnings.add(ValidationIssue("/description", "description_long", "الوصف طويل، يُفضّل أقل من ${EngineLimits.MAX_DESCRIPTION_LENGTH} حرفاً."))
        }

        // size
        var size = WidgetSize(4, 2)
        val sizeObj = root.optJSONObject("size")
        if (sizeObj == null) {
            errors.add(ValidationIssue("/size", "missing_size", "الحقل size إجباري بالشكل {\"cols\": 4, \"rows\": 2}."))
        } else {
            checkUnknownKeys(sizeObj, setOf("cols", "rows"), "/size", errors)
            val cols = sizeObj.optInt("cols", -1)
            val rows = sizeObj.optInt("rows", -1)
            if (cols !in 1..6) errors.add(ValidationIssue("/size/cols", "out_of_range", "قيمة cols يجب أن تكون بين 1 و 6."))
            if (rows !in 1..6) errors.add(ValidationIssue("/size/rows", "out_of_range", "قيمة rows يجب أن تكون بين 1 و 6."))
            size = WidgetSize(cols.coerceIn(1, 6), rows.coerceIn(1, 6))
        }

        // canvas
        var canvas = WidgetCanvas(size.cols * 80f, size.rows * 80f)
        if (root.has("canvas")) {
            val canvasObj = root.optJSONObject("canvas")
            if (canvasObj == null) {
                errors.add(ValidationIssue("/canvas", "invalid_type", "الحقل canvas يجب أن يكون كائناً {\"w\": ..., \"h\": ...}."))
            } else {
                checkUnknownKeys(canvasObj, setOf("w", "h"), "/canvas", errors)
                val w = (canvasObj.opt("w") as? Number)?.toFloat() ?: -1f
                val h = (canvasObj.opt("h") as? Number)?.toFloat() ?: -1f
                if (w !in 1f..EngineLimits.MAX_CANVAS_DIM.toFloat()) {
                    errors.add(ValidationIssue("/canvas/w", "out_of_range", "العرض w يجب أن يكون بين 1 و ${EngineLimits.MAX_CANVAS_DIM}."))
                }
                if (h !in 1f..EngineLimits.MAX_CANVAS_DIM.toFloat()) {
                    errors.add(ValidationIssue("/canvas/h", "out_of_range", "الارتفاع h يجب أن يكون بين 1 و ${EngineLimits.MAX_CANVAS_DIM}."))
                }
                if (w > 0 && h > 0) canvas = WidgetCanvas(w, h)
            }
        }

        // fit
        val fit = if (root.has("fit")) {
            val raw = root.opt("fit") as? String
            FitMode.fromWire(raw) ?: run {
                errors.add(ValidationIssue("/fit", "invalid_enum", "القيمة يجب أن تكون contain أو cover أو stretch."))
                FitMode.CONTAIN
            }
        } else FitMode.CONTAIN

        // onTap
        val onTap = if (root.has("onTap")) {
            val raw = root.opt("onTap") as? String
            OnTapAction.fromWire(raw) ?: run {
                errors.add(ValidationIssue("/onTap", "invalid_enum", "القيمة يجب أن تكون open_app أو refresh أو none."))
                OnTapAction.OPEN_APP
            }
        } else OnTapAction.OPEN_APP

        // opaque
        val opaque = if (root.has("opaque")) {
            val raw = root.opt("opaque")
            if (raw is Boolean) raw else {
                errors.add(ValidationIssue("/opaque", "invalid_type", "الحقل opaque يجب أن يكون Boolean."))
                false
            }
        } else false

        // params (parsed before layers/background/data so $param checks work)
        val params = parseAndValidateParams(root.opt("params"), errors)

        // background
        val background = if (root.has("background")) {
            val raw = root.opt("background") as? String
            if (raw == null) {
                errors.add(ValidationIssue("/background", "invalid_type", "الحقل background يجب أن يكون نص لون أو \$param."))
                null
            } else {
                validateColorRef(raw, "/background", params, errors)
                raw
            }
        } else null

        // animation
        val animConfig = parseAndValidateAnimation(root.opt("animation"), errors, warnings, maxFramesHint)

        // data sources
        val dataSources = parseAndValidateDataSources(root.opt("data"), params, errors)

        // layers
        val layersArr = root.optJSONArray("layers")
        val parsedLayers = mutableListOf<LayerSpec>()
        val seenIds = mutableSetOf<String>()
        val gridIds = mutableSetOf<String>()
        val pendingSnakeEats = mutableListOf<Pair<String, String>>() // path to targetId

        if (layersArr == null) {
            errors.add(ValidationIssue("/layers", "missing_layers", "الحقل layers إجباري ويجب أن يكون مصفوفة."))
        } else {
            if (layersArr.length() == 0) {
                warnings.add(ValidationIssue("/layers", "empty_layers", "مصفوفة الطبقات فارغة."))
            }
            if (layersArr.length() > EngineLimits.MAX_LAYERS) {
                errors.add(ValidationIssue("/layers", "too_many_layers", "عدد الطبقات (${layersArr.length()}) يتجاوز الحد (${EngineLimits.MAX_LAYERS})."))
            }
            val limit = minOf(layersArr.length(), EngineLimits.MAX_LAYERS)
            for (i in 0 until limit) {
                val layerPath = "/layers/$i"
                val obj = layersArr.optJSONObject(i)
                if (obj == null) {
                    errors.add(ValidationIssue(layerPath, "invalid_type", "كل عنصر في layers يجب أن يكون كائناً."))
                    continue
                }
                val layer = parseAndValidateLayer(
                    obj = obj,
                    path = layerPath,
                    params = params,
                    declaredSources = dataSources.keys,
                    availableAssets = availableAssets,
                    seenIds = seenIds,
                    errors = errors,
                    warnings = warnings,
                    canvas = canvas,
                )
                if (layer != null) {
                    parsedLayers.add(layer)
                    val id = layer.common.id
                    if (layer is LayerSpec.Grid && !id.isNullOrBlank()) {
                        gridIds.add(id)
                    }
                    if (layer is LayerSpec.Snake) {
                        pendingSnakeEats.add("$layerPath/eats" to layer.eats)
                    }
                }
            }
        }

        // Verify snake `eats` references point to an existing grid layer
        for ((eatsPath, targetId) in pendingSnakeEats) {
            if (targetId !in seenIds) {
                errors.add(ValidationIssue(eatsPath, "invalid_eats", "الطبقة المستهدفة \"$targetId\" غير موجودة."))
            } else if (targetId !in gridIds) {
                errors.add(ValidationIssue(eatsPath, "invalid_eats", "الطبقة \"$targetId\" ليست من نوع grid."))
            }
        }

        val ok = errors.isEmpty()
        val hasSnake = parsedLayers.any { it is LayerSpec.Snake }
        val hasAnimation = parsedLayers.any { it.common.anim.isNotEmpty() || it is LayerSpec.Snake }

        val meta = if (name.isNotEmpty()) {
            SpecMeta(
                name = name,
                description = description,
                cols = size.cols,
                rows = size.rows,
                canvasW = canvas.w,
                canvasH = canvas.h,
                layerCount = parsedLayers.size,
                paramCount = params.size,
                hasAnimation = hasAnimation,
                hasSnake = hasSnake,
                dataSources = dataSources.keys.toList(),
            )
        } else null

        val spec = if (ok) {
            WidgetSpec(
                format = "widget-spec",
                version = version,
                name = name,
                description = description,
                size = size,
                canvas = canvas,
                fit = fit,
                background = background,
                opaque = opaque,
                animation = animConfig,
                params = params,
                dataSources = dataSources,
                layers = parsedLayers,
                onTap = onTap,
            )
        } else null

        return ValidationResult(ok = ok, errors = errors, warnings = warnings, meta = meta, spec = spec)
    }

    private fun parseAndValidateParams(
        raw: Any?,
        errors: MutableList<ValidationIssue>,
    ): Map<String, ParamDefinition> {
        if (raw == null || raw == JSONObject.NULL) return emptyMap()
        val obj = raw as? JSONObject ?: run {
            errors.add(ValidationIssue("/params", "invalid_type", "الحقل params يجب أن يكون كائناً."))
            return emptyMap()
        }
        val out = LinkedHashMap<String, ParamDefinition>()
        val keys = obj.keys()
        var count = 0
        while (keys.hasNext()) {
            val key = keys.next()
            if (key.startsWith("x-")) continue
            count++
            val pPath = "/params/$key"
            if (count > EngineLimits.MAX_PARAMS) {
                errors.add(ValidationIssue("/params", "too_many_params", "عدد params يتجاوز الحد (${EngineLimits.MAX_PARAMS})."))
                break
            }
            if (!Regex("^[a-zA-Z_][a-zA-Z0-9_]*$").matches(key)) {
                errors.add(ValidationIssue(pPath, "invalid_param_name", "اسم المتغير \"$key\" يجب أن يحتوي على حروف إنجليزية وأرقام و _ فقط."))
            }
            val pObj = obj.optJSONObject(key)
            if (pObj == null) {
                errors.add(ValidationIssue(pPath, "invalid_type", "تعريف param يجب أن يكون كائناً."))
                continue
            }
            checkUnknownKeys(pObj, setOf("type", "default", "label", "min", "max", "step", "maxLength", "options"), pPath, errors)
            val type = ParamType.fromWire(pObj.opt("type") as? String)
            if (type == null) {
                errors.add(ValidationIssue("$pPath/type", "invalid_enum", "نوع param غير معروف. الأنواع: color, number, text, bool, choice."))
                continue
            }
            val label = (pObj.opt("label") as? String).orEmpty().ifBlank { key }
            val defaultRaw = pObj.opt("default")
            if (defaultRaw == null || defaultRaw == JSONObject.NULL) {
                errors.add(ValidationIssue("$pPath/default", "missing_default", "يجب تحديد قيمة default للمتغير $key."))
                continue
            }
            var min: Double? = null
            var max: Double? = null
            var step: Double? = null
            var maxLength: Int? = null
            var options = emptyList<String>()

            when (type) {
                ParamType.COLOR -> {
                    val s = defaultRaw as? String
                    if (s == null || !ColorParser.isValid(s)) {
                        errors.add(ValidationIssue("$pPath/default", "invalid_color", "لون default غير صالح: $defaultRaw"))
                    }
                }
                ParamType.NUMBER -> {
                    val d = (defaultRaw as? Number)?.toDouble()
                    min = (pObj.opt("min") as? Number)?.toDouble()
                    max = (pObj.opt("max") as? Number)?.toDouble()
                    step = (pObj.opt("step") as? Number)?.toDouble()
                    if (step != null && step <= 0.0) {
                        errors.add(ValidationIssue("$pPath/step", "out_of_range", "قيمة step يجب أن تكون > 0."))
                    }
                    if (d == null) {
                        errors.add(ValidationIssue("$pPath/default", "invalid_type", "القيمة الافتراضية لنوع number يجب أن تكون رقماً."))
                    } else {
                        if (min != null && max != null && min > max) {
                            errors.add(ValidationIssue("$pPath/min", "out_of_range", "min يجب أن يكون ≤ max."))
                        }
                        if (min != null && d < min) {
                            errors.add(ValidationIssue("$pPath/default", "out_of_range", "القيمة $d أصغر من min ($min)."))
                        }
                        if (max != null && d > max) {
                            errors.add(ValidationIssue("$pPath/default", "out_of_range", "القيمة $d أكبر من max ($max)."))
                        }
                    }
                }
                ParamType.TEXT -> {
                    val s = defaultRaw as? String
                    val rawMaxLen = (pObj.opt("maxLength") as? Number)?.toInt()
                    if (rawMaxLen != null && (rawMaxLen <= 0 || rawMaxLen > EngineLimits.MAX_TEXT_LENGTH)) {
                        errors.add(ValidationIssue("$pPath/maxLength", "out_of_range", "maxLength يجب أن يكون بين 1 و ${EngineLimits.MAX_TEXT_LENGTH}."))
                    }
                    maxLength = (rawMaxLen ?: EngineLimits.MAX_TEXT_LENGTH).coerceIn(1, EngineLimits.MAX_TEXT_LENGTH)
                    if (s == null) {
                        errors.add(ValidationIssue("$pPath/default", "invalid_type", "القيمة الافتراضية لنوع text يجب أن تكون نصاً."))
                    } else if (s.length > maxLength) {
                        errors.add(ValidationIssue("$pPath/default", "text_too_long", "طول النص يتجاوز maxLength."))
                    }
                }
                ParamType.BOOL -> {
                    if (defaultRaw !is Boolean) {
                        errors.add(ValidationIssue("$pPath/default", "invalid_type", "القيمة الافتراضية لنوع bool يجب أن تكون true أو false."))
                    }
                }
                ParamType.CHOICE -> {
                    val optArr = pObj.optJSONArray("options")
                    if (optArr == null || optArr.length() == 0) {
                        errors.add(ValidationIssue("$pPath/options", "missing_options", "يجب توفير مصفوفة options غير فارغة لنوع choice."))
                    } else {
                        options = (0 until optArr.length()).mapNotNull { optArr.opt(it) as? String }
                        if (defaultRaw !is String || defaultRaw !in options) {
                            errors.add(ValidationIssue("$pPath/default", "invalid_choice", "القيمة الافتراضية \"$defaultRaw\" غير موجودة داخل options."))
                        }
                    }
                }
            }

            out[key] = ParamDefinition(
                key = key,
                type = type,
                label = label,
                defaultRaw = defaultRaw,
                min = min,
                max = max,
                step = step,
                maxLength = maxLength,
                options = options,
            )
        }
        return out
    }

    private fun parseAndValidateAnimation(
        raw: Any?,
        errors: MutableList<ValidationIssue>,
        warnings: MutableList<ValidationIssue>,
        maxFramesHint: Int,
    ): AnimationConfig {
        if (raw == null || raw == JSONObject.NULL) return AnimationConfig()
        val obj = raw as? JSONObject ?: run {
            errors.add(ValidationIssue("/animation", "invalid_type", "الحقل animation يجب أن يكون كائناً."))
            return AnimationConfig()
        }
        checkUnknownKeys(obj, setOf("fps", "duration", "loop"), "/animation", errors)
        val fps = if (obj.has("fps")) (obj.opt("fps") as? Number)?.toInt() ?: -1 else 4
        if (fps !in 1..EngineLimits.MAX_FPS) {
            errors.add(ValidationIssue("/animation/fps", "out_of_range", "قيمة fps يجب أن تكون بين 1 و ${EngineLimits.MAX_FPS}."))
        }
        val duration = if (obj.has("duration")) (obj.opt("duration") as? Number)?.toFloat() ?: -1f else 8f
        if (duration <= 0f || duration > 120f) {
            errors.add(ValidationIssue("/animation/duration", "out_of_range", "المدة duration يجب أن تكون بين 0.5 و 120 ثانية."))
        }
        val loop = if (obj.has("loop")) obj.optBoolean("loop", true) else true

        if (fps in 1..EngineLimits.MAX_FPS && duration > 0f) {
            val expectedFrames = kotlin.math.ceil(fps * duration).toInt()
            if (expectedFrames > maxFramesHint) {
                warnings.add(
                    ValidationIssue(
                        "/animation",
                        "frame_budget_high",
                        "الحركة تتطلب $expectedFrames إطاراً، وسيتم تقليصها إلى $maxFramesHint إطاراً حسب ميزانية الجهاز.",
                    )
                )
            }
        }
        return AnimationConfig(fps = fps.coerceIn(1, EngineLimits.MAX_FPS), duration = duration.coerceIn(0.5f, 120f), loop = loop)
    }

    private fun parseAndValidateDataSources(
        raw: Any?,
        params: Map<String, ParamDefinition>,
        errors: MutableList<ValidationIssue>,
    ): Map<String, Map<String, String>> {
        if (raw == null || raw == JSONObject.NULL) return emptyMap()
        val obj = raw as? JSONObject ?: run {
            errors.add(ValidationIssue("/data", "invalid_type", "الحقل data يجب أن يكون كائناً."))
            return emptyMap()
        }
        val result = LinkedHashMap<String, Map<String, String>>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val source = keys.next()
            if (source.startsWith("x-")) continue
            val sPath = "/data/$source"
            if (!ExpressionResolver.isKnownSourceName(source)) {
                errors.add(ValidationIssue(sPath, "unknown_source", "مصدر البيانات \"$source\" غير مدعوم. المتاح: github, setting, time, battery."))
                continue
            }
            val cfg = obj.optJSONObject(source)
            val cfgMap = LinkedHashMap<String, String>()
            if (cfg != null) {
                val cKeys = cfg.keys()
                while (cKeys.hasNext()) {
                    val ck = cKeys.next()
                    val cv = cfg.optString(ck, "")
                    if (cv.startsWith("$") && cv != "\$setting.github_user") {
                        val ref = ExpressionResolver.paramName(cv)
                        if (ref !in params) {
                            errors.add(ValidationIssue("$sPath/$ck", "undefined_param", "المتغير $cv غير معرّف في params."))
                        }
                    }
                    cfgMap[ck] = cv
                }
            }
            result[source] = cfgMap
        }
        return result
    }

    private fun parseAndValidateLayer(
        obj: JSONObject,
        path: String,
        params: Map<String, ParamDefinition>,
        declaredSources: Set<String>,
        availableAssets: Set<String>?,
        seenIds: MutableSet<String>,
        errors: MutableList<ValidationIssue>,
        warnings: MutableList<ValidationIssue>,
        canvas: WidgetCanvas,
    ): LayerSpec? {
        val type = obj.opt("type") as? String
        if (type == null) {
            errors.add(ValidationIssue("$path/type", "missing_type", "كل طبقة يجب أن تحتوي على الحقل type."))
            return null
        }

        val specificKeys = when (type) {
            "rect" -> setOf("w", "h", "radius", "fill", "stroke", "strokeWidth")
            "ellipse" -> setOf("w", "h", "fill", "stroke", "strokeWidth")
            "line" -> setOf("x2", "y2", "stroke", "strokeWidth", "cap")
            "path" -> setOf("d", "fill", "stroke", "strokeWidth")
            "text" -> setOf("text", "font", "size", "weight", "color", "align", "dir", "overflow", "maxWidth")
            "image" -> setOf("src", "w", "h", "fit")
            "grid" -> setOf("source", "weeks", "cell", "colors", "emptyColor")
            "snake" -> setOf("eats", "segments", "color", "colors", "shrink", "speed")
            else -> {
                errors.add(ValidationIssue("$path/type", "unknown_layer_type", "نوع الطبقة \"$type\" غير معروف."))
                return null
            }
        }

        checkUnknownKeys(obj, COMMON_LAYER_KEYS + specificKeys, path, errors)

        val id = if (obj.has("id")) (obj.opt("id") as? String)?.takeIf { it.isNotBlank() } else null
        if (id != null && !seenIds.add(id)) {
            errors.add(ValidationIssue("$path/id", "duplicate_id", "معرّف الطبقة \"$id\" مكرر."))
        }

        val opacity = validateNumberRef(obj.opt("opacity"), "$path/opacity", params, errors, defaultVal = 1.0, min = 0.0, max = 1.0)
        val x = validateNumberRef(obj.opt("x"), "$path/x", params, errors, defaultVal = 0.0)
        val y = validateNumberRef(obj.opt("y"), "$path/y", params, errors, defaultVal = 0.0)
        val scale = validateNumberRef(obj.opt("scale"), "$path/scale", params, errors, defaultVal = 1.0, min = 0.0, max = 10.0)
        val rotation = validateNumberRef(obj.opt("rotation"), "$path/rotation", params, errors, defaultVal = 0.0)
        val anims = parseAndValidateLayerAnims(obj.opt("anim"), "$path/anim", params, errors)
        val clip = if (obj.has("clip")) parseClip(obj.opt("clip"), "$path/clip", errors) else null

        if (x is Number && y is Number && (x.toFloat() > canvas.w * 2 || y.toFloat() > canvas.h * 2 || x.toFloat() < -canvas.w || y.toFloat() < -canvas.h)) {
            warnings.add(ValidationIssue(path, "outside_canvas", "هذه الطبقة تقع بعيداً عن حدود اللوحة."))
        }

        val common = LayerCommon(id, opacity, x, y, scale, rotation, anims, clip)

        return when (type) {
            "rect" -> {
                val w = validateNumberRef(obj.opt("w"), "$path/w", params, errors, required = true, min = 0.0)
                val h = validateNumberRef(obj.opt("h"), "$path/h", params, errors, required = true, min = 0.0)
                val radius = validateNumberRef(obj.opt("radius"), "$path/radius", params, errors, defaultVal = 0.0, min = 0.0)
                val fill = parseFill(obj.opt("fill"), "$path/fill", params, errors)
                val stroke = (obj.opt("stroke") as? String)?.also { validateColorRef(it, "$path/stroke", params, errors) }
                val strokeWidth = validateNumberRef(obj.opt("strokeWidth"), "$path/strokeWidth", params, errors, defaultVal = 0.0, min = 0.0)
                LayerSpec.Rect(common, w, h, radius, fill, stroke, strokeWidth)
            }
            "ellipse" -> {
                val w = validateNumberRef(obj.opt("w"), "$path/w", params, errors, required = true, min = 0.0)
                val h = validateNumberRef(obj.opt("h"), "$path/h", params, errors, required = true, min = 0.0)
                val fill = parseFill(obj.opt("fill"), "$path/fill", params, errors)
                val stroke = (obj.opt("stroke") as? String)?.also { validateColorRef(it, "$path/stroke", params, errors) }
                val strokeWidth = validateNumberRef(obj.opt("strokeWidth"), "$path/strokeWidth", params, errors, defaultVal = 0.0, min = 0.0)
                LayerSpec.Ellipse(common, w, h, fill, stroke, strokeWidth)
            }
            "line" -> {
                val x2 = validateNumberRef(obj.opt("x2"), "$path/x2", params, errors, required = true)
                val y2 = validateNumberRef(obj.opt("y2"), "$path/y2", params, errors, required = true)
                val stroke = obj.opt("stroke") as? String ?: run {
                    errors.add(ValidationIssue("$path/stroke", "missing_field", "طبقة line تحتاج الحقل stroke."))
                    "#FFFFFF"
                }
                validateColorRef(stroke, "$path/stroke", params, errors)
                val strokeWidth = validateNumberRef(obj.opt("strokeWidth"), "$path/strokeWidth", params, errors, defaultVal = 1.0, min = 0.1)
                val cap = (obj.opt("cap") as? String) ?: "butt"
                if (cap !in VALID_CAP) errors.add(ValidationIssue("$path/cap", "invalid_enum", "القيمة يجب أن تكون butt أو round أو square."))
                LayerSpec.Line(common, x2, y2, stroke, strokeWidth, cap)
            }
            "path" -> {
                val d = obj.opt("d") as? String ?: run {
                    errors.add(ValidationIssue("$path/d", "missing_field", "طبقة path تحتاج الحقل d."))
                    ""
                }
                val cmdCount = SvgPathParser.countCommands(d)
                if (cmdCount > EngineLimits.MAX_SVG_COMMANDS) {
                    errors.add(ValidationIssue("$path/d", "path_too_complex", "عدد أوامر المسار ($cmdCount) يتجاوز الحد (${EngineLimits.MAX_SVG_COMMANDS})."))
                }
                val fill = parseFill(obj.opt("fill"), "$path/fill", params, errors)
                val stroke = (obj.opt("stroke") as? String)?.also { validateColorRef(it, "$path/stroke", params, errors) }
                val strokeWidth = validateNumberRef(obj.opt("strokeWidth"), "$path/strokeWidth", params, errors, defaultVal = 0.0, min = 0.0)
                LayerSpec.Path(common, d, fill, stroke, strokeWidth)
            }
            "text" -> {
                val text = obj.opt("text") as? String ?: run {
                    errors.add(ValidationIssue("$path/text", "missing_field", "طبقة text تحتاج الحقل text."))
                    ""
                }
                if (text.length > EngineLimits.MAX_TEXT_LENGTH) {
                    errors.add(ValidationIssue("$path/text", "text_too_long", "طول النص (${text.length}) يتجاوز الحد (${EngineLimits.MAX_TEXT_LENGTH})."))
                }
                if (text.startsWith("$") && !text.contains(" ")) {
                    val p = ExpressionResolver.paramName(text)
                    if (p !in params) errors.add(ValidationIssue("$path/text", "undefined_param", "المتغير $text غير معرّف في params."))
                }
                // Check inline {bindings}
                ExpressionResolver.BINDING_REGEX.findAll(text).forEach { match ->
                    val bPath = match.groupValues[1]
                    if (!ExpressionResolver.isKnownBinding(bPath)) {
                        errors.add(ValidationIssue("$path/text", "undefined_binding", "الربط {$bPath} غير معروف."))
                    } else {
                        val rootSrc = ExpressionResolver.bindingRootSource(bPath)
                        if (rootSrc != "setting" && rootSrc !in declaredSources) {
                            errors.add(ValidationIssue("$path/text", "undeclared_source", "مصدر البيانات \"$rootSrc\" غير معلن عنه في القسم data."))
                        }
                    }
                }
                val font = (obj.opt("font") as? String) ?: "sans"
                val sizeVal = validateNumberRef(obj.opt("size"), "$path/size", params, errors, defaultVal = 14.0, min = 4.0, max = 256.0)
                val weight = (obj.opt("weight") as? String) ?: "normal"
                val color = (obj.opt("color") as? String) ?: "#FFFFFF"
                validateColorRef(color, "$path/color", params, errors)
                val align = (obj.opt("align") as? String) ?: "start"
                if (align !in VALID_ALIGN) errors.add(ValidationIssue("$path/align", "invalid_enum", "align غير صالح."))
                val dir = (obj.opt("dir") as? String) ?: "auto"
                if (dir !in VALID_DIR) errors.add(ValidationIssue("$path/dir", "invalid_enum", "dir يجب أن يكون auto أو rtl أو ltr."))
                val overflow = (obj.opt("overflow") as? String) ?: "ellipsis"
                if (overflow !in VALID_OVERFLOW) errors.add(ValidationIssue("$path/overflow", "invalid_enum", "overflow يجب أن يكون clip أو shrink أو ellipsis."))
                val maxWidth = if (obj.has("maxWidth")) validateNumberRef(obj.opt("maxWidth"), "$path/maxWidth", params, errors, min = 1.0) else null
                LayerSpec.Text(common, text, font, sizeVal, weight, color, align, dir, overflow, maxWidth)
            }
            "image" -> {
                val src = (obj.opt("src") as? String).orEmpty()
                if (src.isBlank()) {
                    errors.add(ValidationIssue("$path/src", "missing_field", "طبقة image تحتاج المسار النسبي src."))
                } else if (!WidgetPackReader.isSafeEntryPath(src) || !src.startsWith("assets/")) {
                    errors.add(ValidationIssue("$path/src", "unsafe_src", "المسار src يجب أن يبدأ بـ assets/ وبدون .."))
                } else if (availableAssets != null && src !in availableAssets) {
                    errors.add(ValidationIssue("$path/src", "missing_asset", "الملف \"$src\" غير موجود داخل الحزمة."))
                } else if (availableAssets == null) {
                    warnings.add(ValidationIssue("$path/src", "asset_requires_pack", "ملف JSON منفرد لا يحتوي على assets — استورده كـ .widgetpack لعرض الصورة."))
                }
                val w = validateNumberRef(obj.opt("w"), "$path/w", params, errors, required = true, min = 1.0)
                val h = validateNumberRef(obj.opt("h"), "$path/h", params, errors, required = true, min = 1.0)
                val imgFit = if (obj.has("fit")) {
                    val rawFit = obj.opt("fit") as? String
                    FitMode.fromWire(rawFit) ?: run {
                        errors.add(ValidationIssue("$path/fit", "invalid_enum", "القيمة يجب أن تكون contain أو cover أو stretch."))
                        FitMode.CONTAIN
                    }
                } else FitMode.CONTAIN
                LayerSpec.Image(common, src, w, h, imgFit)
            }
            "grid" -> {
                val source = (obj.opt("source") as? String).orEmpty()
                if (source != "github.days") {
                    errors.add(ValidationIssue("$path/source", "invalid_source", "المصدر المدعوم للشبكة حالياً هو \"github.days\"."))
                } else if ("github" !in declaredSources) {
                    errors.add(ValidationIssue("$path/source", "undeclared_source", "يجب إعلان \"github\" داخل القسم data."))
                }
                val weeks = validateNumberRef(obj.opt("weeks"), "$path/weeks", params, errors, defaultVal = 14.0, min = 1.0, max = 54.0)
                val cellObj = obj.optJSONObject("cell")
                val cellCfg = if (cellObj != null) {
                    checkUnknownKeys(cellObj, setOf("size", "gap", "radius"), "$path/cell", errors)
                    GridCellConfig(
                        size = validateNumberRef(cellObj.opt("size"), "$path/cell/size", params, errors, defaultVal = 12.0, min = 2.0, max = 64.0),
                        gap = validateNumberRef(cellObj.opt("gap"), "$path/cell/gap", params, errors, defaultVal = 3.0, min = 0.0, max = 24.0),
                        radius = validateNumberRef(cellObj.opt("radius"), "$path/cell/radius", params, errors, defaultVal = 2.5, min = 0.0, max = 32.0),
                    )
                } else GridCellConfig()
                val colorsArr = obj.optJSONArray("colors")
                val colors = if (colorsArr != null) {
                    if (colorsArr.length() != 5) {
                        errors.add(ValidationIssue("$path/colors", "invalid_length", "مصفوفة colors يجب أن تحتوي على 5 ألوان بالضبط (المستويات 0..4)."))
                    }
                    (0 until colorsArr.length()).mapNotNull { idx ->
                        val c = colorsArr.opt(idx) as? String
                        if (c != null) validateColorRef(c, "$path/colors/$idx", params, errors)
                        c
                    }
                } else listOf("#161B22", "#0E4429", "#006D32", "#26A641", "#39D353")
                val emptyColor = (obj.opt("emptyColor") as? String)?.also {
                    validateColorRef(it, "$path/emptyColor", params, errors)
                }
                LayerSpec.Grid(common, source, weeks, cellCfg, colors, emptyColor)
            }
            "snake" -> {
                val eats = (obj.opt("eats") as? String).orEmpty()
                if (eats.isBlank()) {
                    errors.add(ValidationIssue("$path/eats", "missing_field", "طبقة snake تحتاج الحقل eats (معرّف الشبكة)."))
                }
                val segments = validateNumberRef(obj.opt("segments"), "$path/segments", params, errors, defaultVal = 4.0, min = 1.0, max = 12.0)
                val color = (obj.opt("color") as? String)?.also { validateColorRef(it, "$path/color", params, errors) }
                val colorsArr = obj.optJSONArray("colors")
                val colors = if (colorsArr != null) {
                    (0 until colorsArr.length()).mapNotNull { idx ->
                        val c = colorsArr.opt(idx) as? String
                        if (c != null) validateColorRef(c, "$path/colors/$idx", params, errors)
                        c
                    }
                } else emptyList()
                val shrink = validateNumberRef(obj.opt("shrink"), "$path/shrink", params, errors, defaultVal = 0.15, min = 0.0, max = 0.45)
                val speed = validateNumberRef(obj.opt("speed"), "$path/speed", params, errors, defaultVal = 1.0, min = 0.1, max = 8.0)
                LayerSpec.Snake(common, eats, segments, color ?: "#E5484D", colors, shrink, speed)
            }
            else -> null
        }
    }

    private fun parseFill(
        raw: Any?,
        path: String,
        params: Map<String, ParamDefinition>,
        errors: MutableList<ValidationIssue>,
    ): FillSpec? {
        if (raw == null || raw == JSONObject.NULL) return null
        if (raw is String) {
            validateColorRef(raw, path, params, errors)
            return FillSpec.Solid(raw)
        }
        if (raw is JSONObject) {
            val kind = raw.optString("gradient", "")
            val stopsArr = raw.optJSONArray("stops")
            if (kind != "linear" && kind != "radial") {
                errors.add(ValidationIssue("$path/gradient", "invalid_gradient", "نوع التدرج يجب أن يكون linear أو radial."))
                return null
            }
            if (stopsArr == null || stopsArr.length() < 2) {
                errors.add(ValidationIssue("$path/stops", "invalid_stops", "التدرج يحتاج نقطتي لون على الأقل."))
                return null
            }
            val stops = mutableListOf<GradientStop>()
            for (i in 0 until stopsArr.length()) {
                val pair = stopsArr.optJSONArray(i)
                if (pair == null || pair.length() != 2) {
                    errors.add(ValidationIssue("$path/stops/$i", "invalid_stop", "كل stop يجب أن يكون [offset, color]."))
                    continue
                }
                val rawOffset = pair.opt(0) as? Number
                if (rawOffset == null || rawOffset.toFloat() !in 0f..1f) {
                    errors.add(ValidationIssue("$path/stops/$i/0", "out_of_range", "موقع التوقف offset يجب أن يكون رقماً بين 0 و 1."))
                }
                val rawColor = pair.opt(1) as? String
                if (rawColor == null) {
                    errors.add(ValidationIssue("$path/stops/$i/1", "invalid_type", "لون التوقف يجب أن يكون نصاً."))
                } else {
                    validateColorRef(rawColor, "$path/stops/$i/1", params, errors)
                }
                stops.add(GradientStop((rawOffset?.toFloat() ?: 0f).coerceIn(0f, 1f), rawColor ?: "#000000"))
            }
            return if (kind == "linear") {
                val angle = if (raw.has("angle")) {
                    val a = raw.opt("angle") as? Number
                    if (a == null) {
                        errors.add(ValidationIssue("$path/angle", "invalid_type", "قيمة angle يجب أن تكون رقماً."))
                        0f
                    } else a.toFloat()
                } else 0f
                FillSpec.LinearGradient(angle = angle, stops = stops.sortedBy { it.offset })
            } else {
                FillSpec.RadialGradient(stops = stops.sortedBy { it.offset })
            }
        }
        errors.add(ValidationIssue(path, "invalid_type", "قيمة fill يجب أن تكون لوناً أو كائن gradient."))
        return null
    }

    private fun parseAndValidateLayerAnims(
        raw: Any?,
        path: String,
        params: Map<String, ParamDefinition>,
        errors: MutableList<ValidationIssue>,
    ): List<LayerAnimation> {
        if (raw == null || raw == JSONObject.NULL) return emptyList()
        val arr = raw as? JSONArray ?: run {
            errors.add(ValidationIssue(path, "invalid_type", "الحقل anim يجب أن يكون مصفوفة."))
            return emptyList()
        }
        val out = mutableListOf<LayerAnimation>()
        for (i in 0 until arr.length()) {
            val aPath = "$path/$i"
            val obj = arr.optJSONObject(i) ?: run {
                errors.add(ValidationIssue(aPath, "invalid_type", "كل عنصر في anim يجب أن يكون كائناً."))
                continue
            }
            checkUnknownKeys(obj, setOf("prop", "keys", "easing", "loop"), aPath, errors)
            val prop = obj.optString("prop", "")
            if (prop !in VALID_ANIM_PROP) {
                errors.add(ValidationIssue("$aPath/prop", "invalid_anim_prop", "خاصية الحركة \"$prop\" غير مدعومة."))
                continue
            }
            val easing = obj.optString("easing", "linear")
            if (easing !in VALID_EASING) {
                errors.add(ValidationIssue("$aPath/easing", "invalid_easing", "easing يجب أن يكون linear, ease-in, ease-out, أو ease-in-out."))
            }
            val loop = obj.optString("loop", "repeat")
            if (loop !in VALID_ANIM_LOOP) {
                errors.add(ValidationIssue("$aPath/loop", "invalid_loop", "loop يجب أن يكون none أو repeat أو pingpong."))
            }
            val keysArr = obj.optJSONArray("keys")
            if (keysArr == null || keysArr.length() < 2) {
                errors.add(ValidationIssue("$aPath/keys", "invalid_keys", "الحركة تحتاج مفتاحين على الأقل (keys)."))
                continue
            }
            val keyframes = mutableListOf<AnimKeyframe>()
            for (k in 0 until keysArr.length()) {
                val kPath = "$aPath/keys/$k"
                val kObj = keysArr.optJSONObject(k) ?: run {
                    errors.add(ValidationIssue(kPath, "invalid_type", "كل مفتاح في keys يجب أن يكون كائناً."))
                    continue
                }
                val t = (kObj.opt("t") as? Number)?.toFloat()
                if (t == null || t !in 0f..1f) {
                    errors.add(ValidationIssue("$kPath/t", "out_of_range", "الوقت t يجب أن يكون بين 0 و 1."))
                    continue
                }
                val v = kObj.opt("v")
                if (v == null || v == JSONObject.NULL) {
                    errors.add(ValidationIssue("$kPath/v", "missing_value", "المفتاح يحتاج قيمة v."))
                    continue
                }
                if (prop == "color") {
                    if (v is String) {
                        validateColorRef(v, "$kPath/v", params, errors)
                    } else {
                        errors.add(ValidationIssue("$kPath/v", "invalid_type", "قيمة v لحركة color يجب أن تكون نص لون أو \$param."))
                    }
                }
                keyframes.add(AnimKeyframe(t, v))
            }
            if (keyframes.size >= 2) {
                out.add(LayerAnimation(prop, keyframes.sortedBy { it.t }, easing, loop))
            }
        }
        return out
    }

    private fun parseClip(raw: Any?, path: String, errors: MutableList<ValidationIssue>): ClipSpec? {
        if (raw == null || raw == JSONObject.NULL) return null
        val obj = raw as? JSONObject ?: run {
            errors.add(ValidationIssue(path, "invalid_type", "الحقل clip يجب أن يكون كائناً."))
            return null
        }
        checkUnknownKeys(obj, setOf("x", "y", "w", "h", "radius"), path, errors)
        val w = (obj.opt("w") as? Number)?.toFloat() ?: 100f
        val h = (obj.opt("h") as? Number)?.toFloat() ?: 100f
        if (w <= 0f) errors.add(ValidationIssue("$path/w", "out_of_range", "عرض clip يجب أن يكون > 0."))
        if (h <= 0f) errors.add(ValidationIssue("$path/h", "out_of_range", "ارتفاع clip يجب أن يكون > 0."))
        return ClipSpec(
            x = (obj.opt("x") as? Number)?.toFloat() ?: 0f,
            y = (obj.opt("y") as? Number)?.toFloat() ?: 0f,
            w = w,
            h = h,
            radius = ((obj.opt("radius") as? Number)?.toFloat() ?: 0f).coerceAtLeast(0f),
        )
    }

    private fun validateColorRef(
        raw: String,
        path: String,
        params: Map<String, ParamDefinition>,
        errors: MutableList<ValidationIssue>,
    ) {
        if (raw.startsWith("$")) {
            val key = ExpressionResolver.paramName(raw)
            val def = params[key]
            if (def == null) {
                errors.add(ValidationIssue(path, "undefined_param", "المتغير $raw غير معرّف في params."))
            } else if (def.type != ParamType.COLOR) {
                errors.add(ValidationIssue(path, "wrong_param_type", "المتغير $raw ليس من نوع color."))
            }
        } else if (!ColorParser.isValid(raw)) {
            errors.add(ValidationIssue(path, "invalid_color", "لون غير مدعوم \"$raw\". استخدم #RGB أو #RRGGBB أو #RRGGBBAA."))
        }
    }

    private fun validateNumberRef(
        raw: Any?,
        path: String,
        params: Map<String, ParamDefinition>,
        errors: MutableList<ValidationIssue>,
        required: Boolean = false,
        defaultVal: Double = 0.0,
        min: Double? = null,
        max: Double? = null,
    ): Any {
        if (raw == null || raw == JSONObject.NULL) {
            if (required) errors.add(ValidationIssue(path, "missing_field", "هذا الحقل الرقمي إجباري."))
            return defaultVal
        }
        if (raw is Number) {
            val d = raw.toDouble()
            if (min != null && d < min) errors.add(ValidationIssue(path, "out_of_range", "القيمة $d أصغر من الحد ($min)."))
            if (max != null && d > max) errors.add(ValidationIssue(path, "out_of_range", "القيمة $d أكبر من الحد ($max)."))
            return raw
        }
        if (raw is String && raw.startsWith("$")) {
            val key = ExpressionResolver.paramName(raw)
            val def = params[key]
            if (def == null) {
                errors.add(ValidationIssue(path, "undefined_param", "المتغير $raw غير معرّف في params."))
            } else if (def.type != ParamType.NUMBER) {
                errors.add(ValidationIssue(path, "wrong_param_type", "المتغير $raw ليس من نوع number."))
            }
            return raw
        }
        errors.add(ValidationIssue(path, "invalid_type", "يجب أن يكون رقماً أو مرجع \$param من نوع number."))
        return defaultVal
    }

    private fun checkUnknownKeys(
        obj: JSONObject,
        allowed: Set<String>,
        basePath: String,
        errors: MutableList<ValidationIssue>,
    ) {
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            if (key.startsWith("x-")) continue // extension notes allowed per Section 9.7
            if (key !in allowed) {
                val ptr = if (basePath.isEmpty()) "/$key" else "$basePath/$key"
                errors.add(ValidationIssue(ptr, "unknown_field", "حقل غير معروف \"$key\". (الحقول المخصصة يجب أن تبدأ بـ x-)"))
            }
        }
    }
}
