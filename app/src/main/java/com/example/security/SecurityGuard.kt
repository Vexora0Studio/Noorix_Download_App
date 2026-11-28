package com.example.security

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.ArrayDeque

/**
 * Security utilities for NOORIX v2.0 (Vexora Studio).
 * Provides input validation/sanitization, sliding-window rate limiting,
 * strict HTTPS/repository allowlisting, private storage confinement,
 * and safe error formatting so internal tokens or paths never leak to UI.
 */
object SecurityGuard {

    const val MAX_AI_PROMPT_LENGTH = 600
    const val MAX_CUSTOM_TASK_LENGTH = 90
    const val PRIVATE_RECORDINGS_DIR = "noorix_private_recordings"

    private val htmlTagRegex = Regex("<[^>]*>")
    private val scriptPayloadRegex = Regex("(?i)(<script|javascript:|onerror\\s*=|onload\\s*=|data:text/html)")
    private val sqlPayloadRegex = Regex("(?i)(\\bunion\\s+select\\b|\\bdrop\\s+table\\b|\\bdelete\\s+from\\b|;\\s*--)")
    private val controlCharsRegex = Regex("[\\p{Cntrl}&&[^\n\t]]")
    private val safeRepoSlugRegex = Regex("^[A-Za-z0-9_.-]{1,64}/[A-Za-z0-9_.-]{1,100}$")
    private val safeFileNameRegex = Regex("^[A-Za-z0-9_.-]{1,80}$")

    data class SanitizationResult(
        val cleanText: String,
        val isRejected: Boolean,
        val rejectionReasonAr: String = "",
        val rejectionReasonEn: String = ""
    )

    fun sanitizeUserInput(raw: String, maxLength: Int = MAX_AI_PROMPT_LENGTH): SanitizationResult {
        val trimmed = raw.replace(controlCharsRegex, "").trim()
        if (trimmed.isEmpty()) {
            return SanitizationResult(
                cleanText = "",
                isRejected = true,
                rejectionReasonAr = "يرجى إدخال نص صالح قبل الإرسال.",
                rejectionReasonEn = "Please enter valid text before submitting."
            )
        }
        if (scriptPayloadRegex.containsMatchIn(trimmed) || sqlPayloadRegex.containsMatchIn(trimmed)) {
            return SanitizationResult(
                cleanText = "",
                isRejected = true,
                rejectionReasonAr = "تم رفض الإدخال لاحتوائه على أنماط نصية غير مسموح بها أمنياً.",
                rejectionReasonEn = "Input was blocked by Noorix security validation."
            )
        }
        val stripped = htmlTagRegex.replace(trimmed, "")
            .replace("\u0000", "")
            .take(maxLength)
            .trim()
        if (stripped.isEmpty()) {
            return SanitizationResult(
                cleanText = "",
                isRejected = true,
                rejectionReasonAr = "يرجى إدخال نص واضح بدون وسوم.",
                rejectionReasonEn = "Please enter plain text without HTML tags."
            )
        }
        return SanitizationResult(cleanText = stripped, isRejected = false)
    }

    fun classifySuspiciousInputReason(raw: String): Pair<String, String>? {
        val trimmed = raw.replace(controlCharsRegex, "").trim()
        return when {
            scriptPayloadRegex.containsMatchIn(trimmed) -> Pair(
                "محاولة إدخال نص برمجي (XSS / Script)",
                "Suspicious script / XSS pattern blocked"
            )
            sqlPayloadRegex.containsMatchIn(trimmed) -> Pair(
                "محاولة إدخال استعلام غير مصرح به (SQL Pattern)",
                "Suspicious SQL injection pattern blocked"
            )
            else -> null
        }
    }

    fun sanitizeRepoSlug(raw: String): String? {
        val cleaned = raw.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .trim('/')
        return if (safeRepoSlugRegex.matches(cleaned)) cleaned else null
    }

    fun isSafeExternalHttpsUrl(url: String): Boolean {
        return try {
            val uri = Uri.parse(url.trim())
            val scheme = uri.scheme?.lowercase() ?: return false
            val host = uri.host?.lowercase() ?: return false
            scheme == "https" && (
                host == "github.com" ||
                    host.endsWith(".github.com") ||
                    host.endsWith(".githubusercontent.com") ||
                    host == "vexora0studio.github.io"
                )
        } catch (_: Exception) {
            false
        }
    }

    fun resolvePrivateRecordingFile(context: Context, fileName: String): File {
        require(safeFileNameRegex.matches(fileName) && !fileName.contains("..")) {
            "Unsafe recording filename rejected"
        }
        val baseDir = File(context.filesDir, PRIVATE_RECORDINGS_DIR).apply {
            if (!exists()) mkdirs()
        }
        val target = File(baseDir, fileName).canonicalFile
        val canonicalBase = baseDir.canonicalFile
        require(target.path.startsWith(canonicalBase.path + File.separator)) {
            "Path traversal attempt rejected"
        }
        return target
    }

    fun listPrivateRecordings(context: Context): List<File> {
        val baseDir = File(context.filesDir, PRIVATE_RECORDINGS_DIR)
        if (!baseDir.exists()) return emptyList()
        return baseDir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".m4a") }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    fun deleteAllPrivateRecordings(context: Context): Int {
        val files = listPrivateRecordings(context)
        var deleted = 0
        files.forEach { if (it.delete()) deleted++ }
        return deleted
    }

    fun sanitizeThrowableMessage(throwable: Throwable, isArabic: Boolean): String {
        val msg = throwable.message.orEmpty().lowercase()
        return when {
            msg.contains("app check") || msg.contains("403") -> if (isArabic) {
                "تعذر التحقق الأمني (Firebase App Check). تأكد من الاتصال بالإنترنت وإعدادات الأمان."
            } else {
                "Security attestation check (Firebase App Check) failed. Please verify connectivity."
            }
            msg.contains("timeout") -> if (isArabic) {
                "انتهت مهلة الاتصال بالخادم. يرجى المحاولة مرة أخرى."
            } else {
                "The request timed out. Please try again."
            }
            msg.contains("network") || msg.contains("unable to resolve host") -> if (isArabic) {
                "يتطلب هذا الإجراء اتصالاً بالإنترنت."
            } else {
                "An active internet connection is required for this feature."
            }
            else -> if (isArabic) {
                "حدث خطأ أثناء معالجة الطلب. تمت حماية بياناتك ولم تُرسل معلومات إضافية."
            } else {
                "Unable to complete the request safely. Please try again."
            }
        }
    }
}

/**
 * Thread-safe sliding-window rate limiter to protect AI endpoints from accidental spam or abuse.
 */
class SlidingWindowRateLimiter(
    private val maxRequests: Int = 10,
    private val windowMillis: Long = 60_000L
) {
    private val timestamps = ArrayDeque<Long>()

    @Synchronized
    fun tryAcquire(nowMillis: Long = System.currentTimeMillis()): RateLimitDecision {
        while (timestamps.isNotEmpty() && nowMillis - timestamps.first() >= windowMillis) {
            timestamps.removeFirst()
        }
        return if (timestamps.size < maxRequests) {
            timestamps.addLast(nowMillis)
            RateLimitDecision(
                allowed = true,
                remainingInWindow = maxRequests - timestamps.size,
                retryAfterSeconds = 0
            )
        } else {
            val oldest = timestamps.first()
            val retryMillis = (windowMillis - (nowMillis - oldest)).coerceAtLeast(1000L)
            RateLimitDecision(
                allowed = false,
                remainingInWindow = 0,
                retryAfterSeconds = ((retryMillis + 999L) / 1000L).toInt()
            )
        }
    }

    @Synchronized
    fun remainingRequests(nowMillis: Long = System.currentTimeMillis()): Int {
        while (timestamps.isNotEmpty() && nowMillis - timestamps.first() >= windowMillis) {
            timestamps.removeFirst()
        }
        return (maxRequests - timestamps.size).coerceAtLeast(0)
    }

    @Synchronized
    fun reset() {
        timestamps.clear()
    }
}

data class RateLimitDecision(
    val allowed: Boolean,
    val remainingInWindow: Int,
    val retryAfterSeconds: Int
)
