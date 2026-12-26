package com.example.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.core.text.HtmlCompat
import com.example.ui.theme.GfgHashtagBlueLight
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

object HtmlUtils {

    private val HASHTAG_REGEX = Regex("""data-hashtag-text=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    private val FALLBACK_HASHTAG_REGEX = Regex("""<gfg-hashtag[^>]*>\s*<a[^>]*>#?([^<]+)</a>\s*</gfg-hashtag>""", RegexOption.IGNORE_CASE)
    private val WHITESPACE_REGEX = Regex("""\n{3,}""")

    fun cleanUrl(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        var trimmed = raw.trim()
        // Handle accidental markdown-style wrappers gracefully
        if (trimmed.startsWith("[") && trimmed.contains("](") && trimmed.endsWith(")")) {
            trimmed = trimmed.substringAfter("](").removeSuffix(")").trim()
        }
        if (trimmed.startsWith("//")) {
            trimmed = "https:$trimmed"
        } else if (trimmed.startsWith("http://") &&
            (trimmed.contains("geeksforgeeks.org") ||
                trimmed.contains("gfgcdn.com") ||
                trimmed.contains("github.com") ||
                trimmed.contains("linkedin.com"))
        ) {
            trimmed = trimmed.replaceFirst("http://", "https://")
        }
        return trimmed.takeIf { it.startsWith("https://") || it.startsWith("http://") }
    }

    fun isUnsupportedAvatarUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return true
        val lower = url.lowercase()
        return lower.endsWith(".svg") ||
            lower.contains("user_web-") ||
            lower.contains("anonymous.png")
    }

    fun extractHashtags(html: String): List<String> {
        if (html.isBlank()) return emptyList()
        val found = linkedSetOf<String>()
        HASHTAG_REGEX.findAll(html).forEach { m ->
            val tag = m.groupValues[1].trim().removePrefix("#")
            if (tag.isNotBlank()) found.add(tag)
        }
        if (found.isEmpty()) {
            FALLBACK_HASHTAG_REGEX.findAll(html).forEach { m ->
                val tag = m.groupValues[1].trim().removePrefix("#")
                if (tag.isNotBlank()) found.add(tag)
            }
        }
        return found.toList()
    }

    fun htmlToPlainText(html: String): String {
        if (html.isBlank()) return ""
        val capped = if (html.length > 14_000) html.take(14_000) else html
        val cleaned = capped
            .replace(Regex("""<style[^>]*>.*?</style>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)), "")
            .replace(Regex("""<script[^>]*>.*?</script>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)), "")
        val spanned = HtmlCompat.fromHtml(cleaned, HtmlCompat.FROM_HTML_MODE_COMPACT)
        return spanned.toString()
            .replace('\u00A0', ' ')
            .replace(WHITESPACE_REGEX, "\n\n")
            .trim()
    }

    fun htmlToAnnotatedString(
        html: String,
        headingColor: Color,
        linkColor: Color = GfgHashtagBlueLight,
    ): AnnotatedString {
        if (html.isBlank()) return AnnotatedString("")
        val capped = if (html.length > 24_000) html.take(24_000) else html
        val normalized = capped
            .replace(Regex("""<style[^>]*>.*?</style>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)), "")
            .replace(Regex("""<script[^>]*>.*?</script>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)), "")
            .replace(Regex("""<li[^>]*>""", RegexOption.IGNORE_CASE), "<p>• ")
            .replace(Regex("""</li>""", RegexOption.IGNORE_CASE), "</p>")
            .replace(Regex("""<h[1-3][^>]*>""", RegexOption.IGNORE_CASE), "<p><b>")
            .replace(Regex("""</h[1-3]>""", RegexOption.IGNORE_CASE), "</b></p>")

        val spanned = HtmlCompat.fromHtml(normalized, HtmlCompat.FROM_HTML_MODE_COMPACT)
        val rawText = spanned.toString().replace('\u00A0', ' ').trimEnd()

        return buildAnnotatedString {
            append(rawText)
            val maxLen = rawText.length
            spanned.getSpans(0, spanned.length, Any::class.java).forEach { span ->
                val start = spanned.getSpanStart(span).coerceIn(0, maxLen)
                val end = spanned.getSpanEnd(span).coerceIn(start, maxLen)
                if (start >= end) return@forEach
                when (span) {
                    is android.text.style.StyleSpan -> {
                        when (span.style) {
                            android.graphics.Typeface.BOLD -> addStyle(
                                SpanStyle(fontWeight = FontWeight.Bold, color = headingColor),
                                start,
                                end,
                            )
                            android.graphics.Typeface.ITALIC -> addStyle(
                                SpanStyle(fontStyle = FontStyle.Italic),
                                start,
                                end,
                            )
                            android.graphics.Typeface.BOLD_ITALIC -> addStyle(
                                SpanStyle(fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic, color = headingColor),
                                start,
                                end,
                            )
                        }
                    }
                    is android.text.style.URLSpan -> {
                        addStyle(
                            SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline),
                            start,
                            end,
                        )
                    }
                    is android.text.style.UnderlineSpan -> {
                        addStyle(SpanStyle(textDecoration = TextDecoration.Underline), start, end)
                    }
                }
            }
            // Highlight #hashtags nicely
            val tagPattern = Regex("""#[A-Za-z][A-Za-z0-9_]*""")
            tagPattern.findAll(rawText).forEach { match ->
                addStyle(
                    SpanStyle(color = linkColor, fontWeight = FontWeight.Medium),
                    match.range.first,
                    match.range.last + 1,
                )
            }
        }
    }

    fun formatRelativeDate(dateStr: String?): String {
        if (dateStr.isNullOrBlank()) return ""
        val clean = dateStr.trim().take(19)
        val patterns = listOf("yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd")
        for (pattern in patterns) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US)
                val date = sdf.parse(clean) ?: continue
                val diffMs = System.currentTimeMillis() - date.time
                if (diffMs < 0) {
                    return SimpleDateFormat("MMM d, yyyy", Locale.US).format(date)
                }
                val mins = TimeUnit.MILLISECONDS.toMinutes(diffMs)
                val hours = TimeUnit.MILLISECONDS.toHours(diffMs)
                val days = TimeUnit.MILLISECONDS.toDays(diffMs)
                return when {
                    mins < 1 -> "just now"
                    mins < 60 -> "${mins}m ago"
                    hours < 24 -> "${hours}h ago"
                    days < 7 -> "${days}d ago"
                    else -> SimpleDateFormat("MMM d, yyyy", Locale.US).format(date)
                }
            } catch (_: Exception) {
                continue
            }
        }
        return dateStr.take(10)
    }

    fun formatShortDate(dateStr: String?): String {
        if (dateStr.isNullOrBlank()) return ""
        val clean = dateStr.trim().take(10)
        return try {
            val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val outFmt = SimpleDateFormat("MMM yyyy", Locale.US)
            val d = inFmt.parse(clean) ?: return clean
            outFmt.format(d)
        } catch (_: Exception) {
            clean
        }
    }
}
