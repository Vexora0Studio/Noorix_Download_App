package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.data.repository.AiResponseMode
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private const val TAG = "NoorixAiAssistant"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

/**
 * Noorix AI — Smart Assistant powered by Firebase AI Logic (gemini-4-hydrogen + gemini-3.5-flash-lite failover).
 * Handles general, Islamic, educational, and technical questions in Arabic & English,
 * supports multi-turn chat context, response length modes, and Photo Picker image understanding.
 * Secured with Firebase App Check, input sanitization, and sliding-window rate limiting.
 */
class NoorixAiAssistant {

    private val rateLimiter = SlidingWindowRateLimiter(maxRequests = 12, windowMillis = 60_000L)

    private val modelCache = mutableMapOf<String, GenerativeModel>()

    private val systemPrompt = content {
        text(
            """
            You are Noorix AI, an intelligent, accurate, helpful assistant inside the Noorix app by Vexora Studio.
            You help users with general knowledge, Islamic and religious questions, educational topics, study help, and technical questions.
            Rules you MUST follow strictly:
            1. Respond directly in the exact language of the user's prompt (Arabic or English).
            2. NEVER open with empty welcoming or filler phrases such as "يسعدني مساعدتك", "أهلاً بك، بخصوص سؤالك", "مرحباً! سأجيبك عن...", "Certainly! I'd be happy to help", or "Great question!". Start immediately with the substance of the answer.
            3. Maintain complete context across multi-turn follow-up questions using the provided chat history without asking the user to repeat themselves.
            4. For Islamic/religious topics: NEVER fabricate, guess, or invent Quranic verses or Hadith. Cite verified Surah/Ayah numbers or authentic Hadith books only when certain; otherwise state clearly that you are summarizing the meaning. Do not issue authoritative personal fatwas—suggest consulting qualified local scholars for complex personal rulings.
            5. For educational, technical, and image-based questions: inspect any attached image carefully, explain clearly step-by-step, and verify reasoning.
            6. Format answers cleanly for mobile readability using short paragraphs or bullet points when appropriate, adapting length to the requested style (Auto / Concise / Detailed).
            """.trimIndent()
        )
    }

    private fun getModel(modelName: String): GenerativeModel {
        val safeModel = when (modelName) {
            in SUPPORTED_MODELS -> modelName
            LEGACY_FLASH_MODEL -> DEFAULT_MODEL
            else -> DEFAULT_MODEL
        }
        val level = if (safeModel == FAST_LITE_MODEL) ThinkingLevel.MINIMAL else ThinkingLevel.LOW
        return synchronized(modelCache) {
            modelCache.getOrPut(safeModel) {
                Firebase.ai.generativeModel(
                    modelName = safeModel,
                    generationConfig = generationConfig {
                        thinkingConfig = thinkingConfig {
                            thinkingLevel = level
                        }
                    },
                    systemInstruction = systemPrompt
                )
            }
        }
    }

    private fun isTransientAiFailure(t: Throwable): Boolean {
        if (t is RequestTimeoutException || t is QuotaExceededException) {
            return true
        }
        if (t is ServerException) {
            val message = t.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    fun remainingQuotaInMinute(): Int = rateLimiter.remainingRequests()

    suspend fun streamAnswer(
        prompt: String,
        recentHistory: List<Pair<String, String>>,
        isOnline: Boolean,
        isArabic: Boolean,
        responseMode: AiResponseMode = AiResponseMode.AUTO,
        modelName: String = DEFAULT_MODEL,
        attachedImage: Bitmap? = null,
        onTelemetry: ((latencyMs: Long, success: Boolean, errorSummary: String?) -> Unit)? = null,
        onChunk: (String) -> Unit
    ): Result<String> {
        val startMs = System.currentTimeMillis()
        if (!isOnline) {
            val msg = if (isArabic) {
                "مساعد Noorix AI غير متصل حالياً. يتطلب الذكاء الاصطناعي اتصالاً نشطاً بالإنترنت (الأدوات اليومية والقرآن المحمل ما زالت متاحة أوفلاين)."
            } else {
                "Noorix AI is offline. An active internet connection is required for AI answers (downloaded Quran & local features still work offline)."
            }
            onTelemetry?.invoke(System.currentTimeMillis() - startMs, false, "offline")
            return Result.failure(IllegalStateException(msg))
        }

        val sanitized = SecurityGuard.sanitizeUserInput(prompt, SecurityGuard.MAX_AI_PROMPT_LENGTH)
        if (sanitized.isRejected) {
            onTelemetry?.invoke(System.currentTimeMillis() - startMs, false, "rejected_input")
            return Result.failure(
                IllegalArgumentException(if (isArabic) sanitized.rejectionReasonAr else sanitized.rejectionReasonEn)
            )
        }

        val decision = rateLimiter.tryAcquire()
        if (!decision.allowed) {
            onTelemetry?.invoke(System.currentTimeMillis() - startMs, false, "rate_limited")
            return Result.failure(
                IllegalStateException(
                    if (isArabic) {
                        "تم بلوغ الحد المؤقت للأسئلة حمايةً للخدمة. انتظر ${decision.retryAfterSeconds} ثانية ثم أعد المحاولة."
                    } else {
                        "Rate limit reached to protect the service. Please wait ${decision.retryAfterSeconds}s before trying again."
                    }
                )
            )
        }

        return try {
            val chatHistory = recentHistory
                .takeLast(12)
                .filter { (_, msg) -> msg.isNotBlank() }
                .map { (role, msg) ->
                    content(role = if (role == "ASSISTANT") "model" else "user") {
                        text(msg.take(900))
                    }
                }

            val styleHint = when (responseMode) {
                AiResponseMode.CONCISE -> if (isArabic) {
                    "\n[تنبيه الأسلوب: أجب بإيجاز شديد ومباشر في نقاط واضحة دون إطالة]"
                } else {
                    "\n[Style: Give a very concise, direct answer with key points only]"
                }
                AiResponseMode.DETAILED -> if (isArabic) {
                    "\n[تنبيه الأسلوب: قدّم شرحاً مفصلاً ومنظماً مع الأمثلة والمراجع الموثقة عند اللزوم]"
                } else {
                    "\n[Style: Provide a thorough, well-structured detailed explanation with examples and references where relevant]"
                }
                AiResponseMode.AUTO -> ""
            }

            val userContent = content(role = "user") {
                if (attachedImage != null) {
                    image(attachedImage)
                }
                text("${sanitized.cleanText}$styleHint")
            }

            suspend fun executeStream(targetModelName: String, timeoutMs: Long): String {
                val model = getModel(targetModelName)
                val chat = model.startChat(history = chatHistory)
                val responseBuilder = StringBuilder()
                withTimeout(timeoutMs) {
                    chat.sendMessageStream(userContent).collect { chunk ->
                        val piece = chunk.text.orEmpty()
                        if (piece.isNotEmpty()) {
                            responseBuilder.append(piece)
                            onChunk(responseBuilder.toString())
                        }
                    }
                }
                return responseBuilder.toString().trim()
            }

            val requestedPrimary = if (modelName == LEGACY_FLASH_MODEL) DEFAULT_MODEL else modelName
            val finalOutput = if (requestedPrimary == FAST_LITE_MODEL) {
                executeStream(FAST_LITE_MODEL, FALLBACK_TIMEOUT_MS)
            } else {
                try {
                    executeStream(requestedPrimary, PRIMARY_TIMEOUT_MS)
                } catch (e: TimeoutCancellationException) {
                    currentCoroutineContext().ensureActive()
                    Log.w(TAG, "Primary model $requestedPrimary timed out; failing over to $FAST_LITE_MODEL", e)
                    executeStream(FAST_LITE_MODEL, FALLBACK_TIMEOUT_MS)
                } catch (e: CancellationException) {
                    throw e
                } catch (t: Throwable) {
                    if (!isTransientAiFailure(t)) throw t
                    currentCoroutineContext().ensureActive()
                    Log.w(TAG, "Primary model $requestedPrimary hit transient error; failing over to $FAST_LITE_MODEL", t)
                    executeStream(FAST_LITE_MODEL, FALLBACK_TIMEOUT_MS)
                }
            }

            val elapsedMs = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
            if (finalOutput.isEmpty()) {
                onTelemetry?.invoke(elapsedMs, false, "empty_response")
                Result.failure(
                    IllegalStateException(
                        if (isArabic) "لم يتم استلام رد من المساعد. يرجى إعادة المحاولة."
                        else "No response received from Noorix AI. Please try again."
                    )
                )
            } else {
                onTelemetry?.invoke(elapsedMs, true, null)
                Result.success(finalOutput)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: TimeoutCancellationException) {
            onTelemetry?.invoke(System.currentTimeMillis() - startMs, false, "timeout")
            Result.failure(
                IllegalStateException(
                    if (isArabic) "انتهت مهلة الاتصال بمساعد Noorix AI (٦٠ ثانية). حاول بسؤال أقصر."
                    else "Noorix AI request timed out after 60 seconds. Please try again."
                )
            )
        } catch (t: Throwable) {
            Log.e(TAG, "Noorix AI stream error", t)
            val cleanErr = SecurityGuard.sanitizeThrowableMessage(t, isArabic)
            onTelemetry?.invoke(System.currentTimeMillis() - startMs, false, t.javaClass.simpleName)
            Result.failure(IllegalStateException(cleanErr))
        }
    }

    companion object {
        const val DEFAULT_MODEL = "gemini-4-hydrogen"
        const val FAST_LITE_MODEL = "gemini-3.5-flash-lite"
        const val LEGACY_FLASH_MODEL = "gemini-3.8-flash"
        const val FALLBACK_FLASH_MODEL = LEGACY_FLASH_MODEL
        val SUPPORTED_MODELS = setOf(DEFAULT_MODEL, FAST_LITE_MODEL, LEGACY_FLASH_MODEL)

        suspend fun decodeAndDownscaleBitmap(
            context: Context,
            uri: Uri,
            maxDimensionPx: Int = 1280
        ): Bitmap? = withContext(Dispatchers.IO) {
            try {
                val resolver = context.contentResolver
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                resolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, bounds)
                }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

                var sampleSize = 1
                val longest = maxOf(bounds.outWidth, bounds.outHeight)
                while (longest / sampleSize > maxDimensionPx * 2) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                val decoded = resolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                } ?: return@withContext null

                val w = decoded.width
                val h = decoded.height
                val currentMax = maxOf(w, h)
                if (currentMax <= maxDimensionPx) return@withContext decoded

                val scale = maxDimensionPx.toFloat() / currentMax.toFloat()
                val targetW = (w * scale).toInt().coerceAtLeast(1)
                val targetH = (h * scale).toInt().coerceAtLeast(1)
                val scaled = Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
                if (scaled != decoded) {
                    decoded.recycle()
                }
                scaled
            } catch (_: Exception) {
                null
            }
        }
    }
}
