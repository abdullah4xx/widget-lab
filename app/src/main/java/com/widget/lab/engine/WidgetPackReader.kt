package com.widget.lab.engine

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

/**
 * Hardened `.widgetpack` ZIP reader (Section 9.1 & Section 12).
 * Prevents zip-slip (`..`, absolute paths), symlinks, entry count bombs, and >8MB decompression bombs.
 */
object WidgetPackReader {
    data class PackContents(
        val specJson: String,
        val assets: Map<String, ByteArray>,
    )

    sealed interface ReadResult {
        data class Success(val contents: PackContents) : ReadResult
        data class Failure(val errors: List<ValidationIssue>) : ReadResult
    }

    private val ALLOWED_ASSET_EXTENSIONS = setOf("png", "jpg", "jpeg", "webp", "ttf", "otf")

    fun read(zipBytes: ByteArray): ReadResult {
        val errors = mutableListOf<ValidationIssue>()
        if (zipBytes.isEmpty()) {
            return ReadResult.Failure(listOf(ValidationIssue("/", "empty_pack", "ملف الحزمة فارغ.")))
        }
        if (zipBytes.size > EngineLimits.MAX_PACK_UNCOMPRESSED_BYTES) {
            return ReadResult.Failure(
                listOf(ValidationIssue("/", "pack_too_large", "حجم ملف .widgetpack يتجاوز الحد المسموح (8 ميجابايت)."))
            )
        }

        var specJson: String? = null
        val assets = LinkedHashMap<String, ByteArray>()
        var totalBytes = 0L
        var entryCount = 0

        try {
            ZipInputStream(ByteArrayInputStream(zipBytes)).use { zis ->
                while (true) {
                    val entry = zis.nextEntry ?: break
                    entryCount++
                    if (entryCount > EngineLimits.MAX_PACK_ENTRIES) {
                        errors.add(ValidationIssue("/", "too_many_entries", "الحزمة تحتوي على عدد ملفات أكبر من المسموح (${EngineLimits.MAX_PACK_ENTRIES})."))
                        break
                    }

                    val rawName = entry.name.replace('\\', '/')
                    if (!isSafeEntryPath(rawName)) {
                        errors.add(ValidationIssue("/pack/$rawName", "zip_slip", "مسار غير آمن داخل الحزمة: $rawName"))
                        zis.closeEntry()
                        continue
                    }
                    if (entry.isDirectory) {
                        zis.closeEntry()
                        continue
                    }

                    val baos = ByteArrayOutputStream()
                    val buf = ByteArray(8192)
                    while (true) {
                        val read = zis.read(buf)
                        if (read <= 0) break
                        totalBytes += read
                        if (totalBytes > EngineLimits.MAX_PACK_UNCOMPRESSED_BYTES) {
                            errors.add(ValidationIssue("/", "zip_bomb", "إجمالي حجم الملفات بعد الفك يتجاوز 8 ميجابايت."))
                            return ReadResult.Failure(errors)
                        }
                        baos.write(buf, 0, read)
                    }
                    val bytes = baos.toByteArray()
                    zis.closeEntry()

                    when {
                        rawName == "widget.json" -> {
                            if (bytes.size > EngineLimits.MAX_JSON_BYTES) {
                                errors.add(ValidationIssue("/widget.json", "json_too_large", "حجم widget.json يتجاوز 512 كيلوبايت."))
                            } else {
                                specJson = bytes.toString(Charsets.UTF_8)
                            }
                        }
                        rawName.startsWith("assets/") -> {
                            val ext = rawName.substringAfterLast('.', "").lowercase()
                            if (ext !in ALLOWED_ASSET_EXTENSIONS) {
                                errors.add(ValidationIssue("/pack/$rawName", "unsupported_asset", "نوع الملف غير مدعوم في assets/: .$ext"))
                            } else {
                                assets[rawName] = bytes
                            }
                        }
                        else -> {
                            errors.add(ValidationIssue("/pack/$rawName", "unexpected_file", "يُسمح فقط بملف widget.json في الجذر ومجلد assets/."))
                        }
                    }
                }
            }
        } catch (e: Exception) {
            errors.add(ValidationIssue("/", "corrupt_zip", "تعذر قراءة ملف ZIP: ${e.message ?: "ملف تالف"}"))
            return ReadResult.Failure(errors)
        }

        if (specJson == null) {
            errors.add(ValidationIssue("/widget.json", "missing_spec", "لم يُعثر على widget.json في جذر الحزمة."))
        }
        if (errors.isNotEmpty()) {
            return ReadResult.Failure(errors)
        }
        return ReadResult.Success(PackContents(specJson = specJson!!, assets = assets))
    }

    fun isSafeEntryPath(path: String): Boolean {
        if (path.isBlank()) return false
        if (path.startsWith("/") || path.contains('\u0000')) return false
        if (Regex("^[a-zA-Z]:").containsMatchIn(path)) return false
        val segments = path.split('/')
        return segments.none { it == ".." || it == "." }
    }
}
