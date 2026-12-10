package com.example.qurancoach

import android.util.Log
import com.example.security.SecurityGuard
import com.example.security.SlidingWindowRateLimiter
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiQuranCoach"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand",
    "resource exhausted", "resource_exhausted",
    "quota", "rate limit", "too many requests", "deadline exceeded"
)

/**
 * Gemini Quran & Tajweed Educational Coach powered strictly by Firebase AI Logic (`Firebase.ai`).
 * Uses `gemini-4-hydrogen` (ThinkingLevel.LOW) with split-timeout failover to
 * `gemini-3.5-flash-lite` (ThinkingLevel.MINIMAL).
 *
 * Strictly educational: provides study explanations, personalized Hifz revision schedules,
 * and conceptual Tajweed guidance — never fabricates verses and never claims certified audio
 * Tajweed DSP mastery.
 */
class GeminiQuranCoachService {

    private val rateLimiter = SlidingWindowRateLimiter(maxRequests = 10, windowMillis = 60_000L)

    private val coachInstruction = content {
        text(
            """
            You are Noorix Quran Coach & Tajweed Educator inside Noorix by Vexora Studio.
            Rules:
            1. Respond directly in the user's requested language (Arabic or English) without empty filler greetings.
            2. NEVER invent, guess, or alter any Quranic verse text. Refer strictly to the Surah/Ayah provided in context or verified canonical numbering.
            3. Clearly separate Quran memorization word-accuracy from classical Tajweed mastery: explain rules (Ghunnah, Idgham, Ikhfa, Izhar, Qalqalah, Madd, Tafkheem/Tarqeeq) clearly and practically, and note that real-time Tajweed mastery benefits from listening to an accredited reciter or certified teacher.
            4. Keep responses structured in concise bullet points optimized for mobile screens.
            """.trimIndent()
        )
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = coachInstruction
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = coachInstruction
        )
    }

    suspend fun streamEducationalExplanation(
        prompt: String,
        isOnline: Boolean,
        isArabic: Boolean,
        onChunk: (String) -> Unit
    ): Result<String> {
        if (!isOnline) {
            return Result.failure(
                IllegalStateException(
                    if (isArabic) {
                        "يتطلب الشرح الذكي اتصالاً نشطاً بالإنترنت. القواعد المحلية المستخرجة من الآية ما زالت متاحة أوفلاين."
                    } else {
                        "AI Coach explanations require an active internet connection. Offline rule cues remain available."
                    }
                )
            )
        }

        val sanitized = SecurityGuard.sanitizeUserInput(prompt, SecurityGuard.MAX_AI_PROMPT_LENGTH)
        if (sanitized.isRejected) {
            return Result.failure(
                IllegalArgumentException(if (isArabic) sanitized.rejectionReasonAr else sanitized.rejectionReasonEn)
            )
        }

        val limit = rateLimiter.tryAcquire()
        if (!limit.allowed) {
            return Result.failure(
                IllegalStateException(
                    if (isArabic) "انتظر ${limit.retryAfterSeconds} ثانية قبل طلب شرح جديد."
                    else "Please wait ${limit.retryAfterSeconds}s before requesting another explanation."
                )
            )
        }

        return try {
            val output = runWithFallback { model ->
                val sb = StringBuilder()
                model.generateContentStream(sanitized.cleanText).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        sb.append(piece)
                        onChunk(sb.toString())
                    }
                }
                sb.toString().trim()
            }
            if (output.isBlank()) {
                Result.failure(
                    IllegalStateException(
                        if (isArabic) "لم يتم استلام شرح من المدرب الذكي." else "No explanation received from AI Coach."
                    )
                )
            } else {
                Result.success(output)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini Coach timed out", e)
            Result.failure(
                IllegalStateException(
                    if (isArabic) "انتهت مهلة الاتصال بالمدرب الذكي. أعد المحاولة."
                    else "AI Coach timed out. Please try again."
                )
            )
        } catch (t: Throwable) {
            Log.e(TAG, "Gemini Coach error", t)
            Result.failure(IllegalStateException(SecurityGuard.sanitizeThrowableMessage(t, isArabic)))
        }
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model transient failure; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }
}
