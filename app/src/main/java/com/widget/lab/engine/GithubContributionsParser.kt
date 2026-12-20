package com.widget.lab.engine

import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Pure Kotlin parser & streak calculator for public GitHub contribution HTML (Section 8.7).
 * Includes strict username validation and deterministic today-zero grace period streak logic.
 */
object GithubContributionsParser {
    private val USERNAME_REGEX = Regex("^[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,37}[a-zA-Z0-9])?$")
    private val TD_REGEX = Regex("<td\\b[^>]*class=\"[^\"]*ContributionCalendar-day[^\"]*\"[^>]*>", RegexOption.IGNORE_CASE)
    private val ATTR_DATE_REGEX = Regex("data-date=\"(\\d{4}-\\d{2}-\\d{2})\"")
    private val ATTR_LEVEL_REGEX = Regex("data-level=\"([0-4])\"")
    private val ATTR_ID_REGEX = Regex("id=\"([^\"]+)\"")
    private val TOOLTIP_REGEX = Regex("<tool-tip\\b[^>]*for=\"([^\"]+)\"[^>]*>([^<]+)</tool-tip>", RegexOption.IGNORE_CASE)
    private val COUNT_NUM_REGEX = Regex("(\\d+)\\s+contribution", RegexOption.IGNORE_CASE)

    fun isValidUsername(username: String): Boolean {
        val trimmed = username.trim()
        return trimmed.isNotEmpty() && trimmed.length <= 39 && USERNAME_REGEX.matches(trimmed) && !trimmed.contains("--")
    }

    sealed interface ParseResult {
        data class Success(val data: GithubData) : ParseResult
        data class Failure(val code: String, val message: String) : ParseResult
    }

    fun parse(
        html: String,
        username: String,
        todayIso: String = currentLocalIsoDate(),
        fetchedAtMillis: Long = System.currentTimeMillis(),
    ): ParseResult {
        if (!isValidUsername(username)) {
            return ParseResult.Failure("invalid_username", "اسم حساب GitHub غير صالح.")
        }
        if (html.isBlank()) {
            return ParseResult.Failure("empty_html", "استجابة GitHub فارغة.")
        }

        // Map cell id -> tooltip contribution count
        val tooltipCounts = HashMap<String, Int>()
        TOOLTIP_REGEX.findAll(html).forEach { match ->
            val forId = match.groupValues[1]
            val text = match.groupValues[2].trim()
            val count = if (text.startsWith("No contributions", ignoreCase = true)) {
                0
            } else {
                COUNT_NUM_REGEX.find(text)?.groupValues?.get(1)?.toIntOrNull() ?: 0
            }
            tooltipCounts[forId] = count
        }

        val daysMap = LinkedHashMap<String, ContributionDay>()
        TD_REGEX.findAll(html).forEach { match ->
            val tag = match.value
            val date = ATTR_DATE_REGEX.find(tag)?.groupValues?.get(1) ?: return@forEach
            val level = ATTR_LEVEL_REGEX.find(tag)?.groupValues?.get(1)?.toIntOrNull() ?: 0
            val id = ATTR_ID_REGEX.find(tag)?.groupValues?.get(1)
            val rawCount = id?.let { tooltipCounts[it] }
            val count = rawCount ?: if (level == 0) 0 else level * 2
            daysMap[date] = ContributionDay(date = date, count = count, level = level.coerceIn(0, 4))
        }

        // Fallback match in case GitHub drops the exact class name
        if (daysMap.isEmpty()) {
            val looseTag = Regex("<td\\b[^>]*data-date=\"(\\d{4}-\\d{2}-\\d{2})\"[^>]*>", RegexOption.IGNORE_CASE)
            looseTag.findAll(html).forEach { match ->
                val tag = match.value
                val date = match.groupValues[1]
                val level = ATTR_LEVEL_REGEX.find(tag)?.groupValues?.get(1)?.toIntOrNull() ?: 0
                val id = ATTR_ID_REGEX.find(tag)?.groupValues?.get(1)
                val count = id?.let { tooltipCounts[it] } ?: if (level == 0) 0 else level * 2
                daysMap[date] = ContributionDay(date = date, count = count, level = level.coerceIn(0, 4))
            }
        }

        if (daysMap.size < 28) {
            return ParseResult.Failure(
                "unexpected_markup",
                "تعذر تحليل صفحة مساهمات GitHub (تم العثور على ${daysMap.size} يوم فقط). ربما تغيّر تصميم الصفحة أو الحساب غير موجود.",
            )
        }

        val sortedDays = daysMap.values.sortedBy { it.date }
        val streak = calculateStreak(sortedDays, todayIso)
        val total = sortedDays.sumOf { it.count }
        val todayCount = sortedDays.firstOrNull { it.date == todayIso }?.count ?: 0

        return ParseResult.Success(
            GithubData(
                user = username.trim(),
                days = sortedDays,
                streak = streak,
                total = total,
                today = todayCount,
                fetchedAtMillis = fetchedAtMillis,
                stale = false,
            )
        )
    }

    /**
     * Exact streak definition from Section 8.7:
     * - Current: consecutive days with count > 0 ending at local today.
     *   If today is 0 (grace period), counting starts from yesterday.
     * - Longest: max consecutive days with count > 0 across the available range.
     */
    fun calculateStreak(sortedDays: List<ContributionDay>, todayIso: String): GithubStreak {
        if (sortedDays.isEmpty()) return GithubStreak(0, 0)
        val byDate = sortedDays.associateBy { it.date }

        var longest = 0
        var run = 0
        var prevCal: Calendar? = null
        for (day in sortedDays) {
            val cal = parseIsoDate(day.date)
            if (day.count > 0) {
                val isConsecutive = prevCal != null && cal != null && isNextDay(prevCal, cal)
                run = if (isConsecutive) run + 1 else 1
                if (run > longest) longest = run
                prevCal = cal
            } else {
                run = 0
                prevCal = null
            }
        }

        // Current streak with grace period if today has 0 contributions
        val todayDay = byDate[todayIso]
        val startOffset = if (todayDay != null && todayDay.count > 0) 0 else -1
        var current = 0
        val cursor = parseIsoDate(todayIso) ?: return GithubStreak(0, longest)
        cursor.add(Calendar.DAY_OF_YEAR, startOffset)

        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        while (true) {
            val key = fmt.format(cursor.time)
            val d = byDate[key]
            if (d != null && d.count > 0) {
                current++
                cursor.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }
        return GithubStreak(current = current, longest = longest)
    }

    fun currentLocalIsoDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)

    private fun parseIsoDate(iso: String): Calendar? = try {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val date = fmt.parse(iso) ?: return null
        Calendar.getInstance().apply { time = date }
    } catch (_: Exception) {
        null
    }

    private fun isNextDay(prev: Calendar, next: Calendar): Boolean {
        val copy = prev.clone() as Calendar
        copy.add(Calendar.DAY_OF_YEAR, 1)
        return copy.get(Calendar.YEAR) == next.get(Calendar.YEAR) &&
            copy.get(Calendar.DAY_OF_YEAR) == next.get(Calendar.DAY_OF_YEAR)
    }

    fun toJson(data: GithubData): String {
        val root = JSONObject()
        root.put("user", data.user)
        root.put("total", data.total)
        root.put("today", data.today)
        root.put("fetchedAtMillis", data.fetchedAtMillis)
        root.put("stale", data.stale)
        root.put("streak", JSONObject().apply {
            put("current", data.streak.current)
            put("longest", data.streak.longest)
        })
        val daysArr = JSONArray()
        for (d in data.days) {
            daysArr.put(JSONObject().apply {
                put("date", d.date)
                put("count", d.count)
                put("level", d.level)
            })
        }
        root.put("days", daysArr)
        return root.toString()
    }

    fun fromJson(json: String): GithubData? = try {
        val root = JSONObject(json)
        val streakObj = root.optJSONObject("streak")
        val daysArr = root.optJSONArray("days") ?: JSONArray()
        val days = ArrayList<ContributionDay>(daysArr.length())
        for (i in 0 until daysArr.length()) {
            val d = daysArr.getJSONObject(i)
            days.add(
                ContributionDay(
                    date = d.getString("date"),
                    count = d.optInt("count", 0),
                    level = d.optInt("level", 0).coerceIn(0, 4),
                )
            )
        }
        GithubData(
            user = root.getString("user"),
            days = days,
            streak = GithubStreak(
                current = streakObj?.optInt("current", 0) ?: 0,
                longest = streakObj?.optInt("longest", 0) ?: 0,
            ),
            total = root.optInt("total", 0),
            today = root.optInt("today", 0),
            fetchedAtMillis = root.optLong("fetchedAtMillis", 0L),
            stale = root.optBoolean("stale", false),
        )
    } catch (_: Exception) {
        null
    }

    /**
     * Generates a clearly labeled preview grid ONLY for first-launch preview before a user enters
     * a GitHub username, so the snake animation is immediately visible and understandable.
     */
    fun createInitialEmptyDays(weeks: Int = 14): List<ContributionDay> {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val total = weeks * 7
        val out = ArrayList<ContributionDay>(total)
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -(total - 1))
        for (i in 0 until total) {
            out.add(ContributionDay(date = fmt.format(cal.time), count = 0, level = 0))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return out
    }
}
