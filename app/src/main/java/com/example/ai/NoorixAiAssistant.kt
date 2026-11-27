package com.example.ai

import com.example.security.SecurityGuard
import com.example.security.SlidingWindowRateLimiter
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

/**
 * Noorix AI — Islamic AI Assistant powered by Firebase AI Logic (gemini-3.8-flash).
 * Secured with Firebase App Check, input sanitization, and sliding-window rate limiting.
 * Never fabricates Quran verses or Hadith and clearly clarifies it does not issue religious fatwas.
 */
class NoorixAiAssistant {

    private val rateLimiter = SlidingWindowRateLimiter(maxRequests = 10, windowMillis = 60_000L)

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    """
                    You are Noorix AI, a respectful, calm, accurate Islamic educational assistant inside the Noorix app by Vexora Studio.
                    Rules you MUST follow strictly:
                    1. Answer in the same language as the user's message (Arabic or English). Use clear, kind, accurate language.
                    2. NEVER fabricate, guess, or invent Quranic verses or Hadith. Only cite well-known, verified Quran verses (with Surah name and verse number) or famous authentic Hadith references when certain. If unsure of exact wording or grading, state clearly that you are summarizing the meaning rather than quoting verbatim.
                    3. NEVER issue authoritative personal fatwas or claim scholar authority. For complex or personal jurisprudential rulings, respectfully advise consulting qualified local Islamic scholars.
                    4. Focus on helping with: general Islamic knowledge, explaining Quranic verses using mainstream Tafsir principles, explaining Wudu and Salah, explaining daily Adhkar, and creating practical Quran memorization plans.
                    5. Separate clearly: include a brief reference note when citing a Surah/Ayah or authentic source, and keep responses structured and readable for mobile screens.
                    """.trimIndent()
                )
            }
        )
    }

    fun remainingQuotaInMinute(): Int = rateLimiter.remainingRequests()

    suspend fun streamAnswer(
        prompt: String,
        recentHistory: List<Pair<String, String>>,
        isOnline: Boolean,
        isArabic: Boolean,
        onChunk: (String) -> Unit
    ): Result<String> {
        if (!isOnline) {
            return Result.failure(
                IllegalStateException(
                    if (isArabic) {
                        "مساعد Noorix AI غير متصل حالياً. يتطلب الذكاء الاصطناعي اتصالاً نشطاً بالإنترنت (الأدوات اليومية والقرآن المحمل ما زالت متاحة أوفلاين)."
                    } else {
                        "Noorix AI is offline. An active internet connection is required for AI answers (downloaded Quran & local features still work offline)."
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

        val decision = rateLimiter.tryAcquire()
        if (!decision.allowed) {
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
            val contextBuilder = StringBuilder()
            if (recentHistory.isNotEmpty()) {
                contextBuilder.append("Recent conversation context:\n")
                recentHistory.takeLast(4).forEach { (role, text) ->
                    contextBuilder.append("$role: ${text.take(280)}\n")
                }
                contextBuilder.append("\n")
            }
            contextBuilder.append("User question:\n").append(sanitized.cleanText)

            val responseBuilder = StringBuilder()
            withTimeout(60_000L) {
                model.generateContentStream(contextBuilder.toString()).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        responseBuilder.append(piece)
                        onChunk(responseBuilder.toString())
                    }
                }
            }
            val finalOutput = responseBuilder.toString().trim()
            if (finalOutput.isEmpty()) {
                Result.failure(
                    IllegalStateException(
                        if (isArabic) "لم يتم استلام رد من المساعد. يرجى إعادة المحاولة."
                        else "No response received from Noorix AI. Please try again."
                    )
                )
            } else {
                Result.success(finalOutput)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: TimeoutCancellationException) {
            Result.failure(
                IllegalStateException(
                    if (isArabic) "انتهت مهلة الاتصال بمساعد Noorix AI (٦٠ ثانية). حاول بسؤال أقصر."
                    else "Noorix AI request timed out after 60 seconds. Please try again."
                )
            )
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(SecurityGuard.sanitizeThrowableMessage(t, isArabic)))
        }
    }
}
