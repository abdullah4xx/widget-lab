package com.widget.lab.net

import com.widget.lab.engine.EngineLimits
import com.widget.lab.engine.GithubContributionsParser
import com.widget.lab.engine.GithubData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Lightweight HTTPS-only GitHub public contributions fetcher using HttpURLConnection (Section 4.2 & 5.4).
 * Zero third-party networking bloat, strict username validation, short timeouts, and max response cap.
 */
object GithubFetcher {
    sealed interface FetchResult {
        data class Success(val data: GithubData, val bytesRead: Int, val elapsedMs: Long) : FetchResult
        data class Failure(val code: String, val message: String, val elapsedMs: Long) : FetchResult
    }

    suspend fun fetchContributions(username: String): FetchResult = withContext(Dispatchers.IO) {
        val clean = username.trim()
        val start = System.currentTimeMillis()
        if (!GithubContributionsParser.isValidUsername(clean)) {
            return@withContext FetchResult.Failure(
                code = "invalid_username",
                message = "اسم الحساب غير صالح. استخدم حروف إنجليزية وأرقام وشرطة مفردة فقط.",
                elapsedMs = 0L,
            )
        }

        val urlStr = "https://github.com/users/$clean/contributions"
        var conn: HttpURLConnection? = null
        try {
            val url = URL(urlStr)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 10_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "WidgetLab-Android/1.0")
                setRequestProperty("Accept", "text/html")
            }

            val code = conn.responseCode
            val elapsed = System.currentTimeMillis() - start
            if (code == 404) {
                return@withContext FetchResult.Failure("http_404", "الحساب \"$clean\" غير موجود على GitHub.", elapsed)
            }
            if (code !in 200..299) {
                return@withContext FetchResult.Failure("http_$code", "خطأ من GitHub (رمز HTTP $code).", elapsed)
            }

            val baos = ByteArrayOutputStream()
            val buf = ByteArray(8192)
            var total = 0
            conn.inputStream.use { input ->
                while (true) {
                    val read = input.read(buf)
                    if (read <= 0) break
                    total += read
                    if (total > EngineLimits.MAX_RESPONSE_BYTES) {
                        return@withContext FetchResult.Failure(
                            "response_too_large",
                            "حجم استجابة GitHub تجاوز الحد الأمني (2 ميجابايت).",
                            System.currentTimeMillis() - start,
                        )
                    }
                    baos.write(buf, 0, read)
                }
            }

            val html = baos.toString(Charsets.UTF_8.name())
            when (val parsed = GithubContributionsParser.parse(html, clean)) {
                is GithubContributionsParser.ParseResult.Success -> {
                    FetchResult.Success(parsed.data, total, System.currentTimeMillis() - start)
                }
                is GithubContributionsParser.ParseResult.Failure -> {
                    FetchResult.Failure(parsed.code, parsed.message, System.currentTimeMillis() - start)
                }
            }
        } catch (e: Exception) {
            FetchResult.Failure(
                code = "network_error",
                message = "تعذر الاتصال بـ GitHub: ${e.message ?: "لا يوجد اتصال"}",
                elapsedMs = System.currentTimeMillis() - start,
            )
        } finally {
            conn?.disconnect()
        }
    }
}
