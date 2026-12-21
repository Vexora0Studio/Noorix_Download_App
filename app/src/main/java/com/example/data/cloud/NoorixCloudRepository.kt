package com.example.data.cloud

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.util.UUID

enum class OperationType {
    CREATE, UPDATE, DELETE, LIST, GET, WRITE
}

enum class CommunityCategory(val id: String, val titleAr: String, val titleEn: String) {
    REFLECTION("reflection", "تأمل قرآني", "Quran Reflection"),
    HADITH("hadith", "فائدة حديثية", "Hadith Benefit"),
    DUA("dua", "دعاء", "Dua"),
    QUESTION("question", "سؤال مفيد", "Helpful Question"),
    ACHIEVEMENT("achievement", "إنجاز", "Achievement")
}

data class CommunityPost(
    val id: String,
    val authorId: String,
    val authorName: String,
    val category: String,
    val title: String,
    val body: String,
    val status: String,
    val likesCount: Int,
    val commentsCount: Int,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

data class CommunityComment(
    val id: String,
    val postId: String,
    val authorId: String,
    val authorName: String,
    val body: String,
    val status: String,
    val createdAtMillis: Long
)

enum class CloudSyncStatus {
    OFFLINE,
    LOCAL_ONLY,
    SYNCING,
    SYNCED,
    ERROR
}

data class V7SavedAiConversation(
    val id: String,
    val title: String,
    val messagesJson: String,
    val isFavorite: Boolean,
    val modelUsed: String,
    val updatedAtMillis: Long
)

data class CloudAiConfig(
    val defaultModel: String = "gemini-4-hydrogen",
    val maxRequestsPerMinute: Int = 12,
    val communityEnabled: Boolean = true,
    val maintenanceMode: Boolean = false,
    val ramadanSectionEnabled: Boolean = true,
    val ramadanBannerMessageAr: String = "",
    val ramadanBannerMessageEn: String = "",
    val bannerMessageAr: String = "",
    val bannerMessageEn: String = "",
    val updatedBy: String = ""
)

data class CloudUserRecord(
    val uid: String,
    val displayName: String,
    val email: String,
    val role: String,
    val banned: Boolean,
    val khatmahPct: Int,
    val totalXp: Int,
    val streakDays: Int,
    val activeGoal: String
)

data class CloudReleaseRecord(
    val id: String,
    val versionName: String,
    val versionCode: Int,
    val titleAr: String,
    val titleEn: String,
    val notesAr: String,
    val notesEn: String,
    val downloadUrl: String,
    val isMandatory: Boolean,
    val publishedBy: String,
    val createdAtMillis: Long
)

data class CloudContentReport(
    val id: String,
    val reporterId: String,
    val targetPostId: String,
    val reason: String,
    val status: String,
    val resolutionNote: String,
    val createdAtMillis: Long
)

data class CloudAuditLog(
    val id: String,
    val actorId: String,
    val eventType: String,
    val summary: String,
    val latencyMs: Long,
    val createdAtMillis: Long
)

class NoorixCloudRepository(private val context: Context) {

    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
    }

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val activeListeners = mutableListOf<ListenerRegistration>()

    fun clearAllListeners() {
        activeListeners.forEach { reg -> runCatching { reg.remove() } }
        activeListeners.clear()
    }

    private fun handleFirestoreError(
        error: Exception,
        operation: OperationType,
        path: String
    ): IllegalStateException {
        val currentUser = runCatching { auth.currentUser }.getOrNull()
        val diag = "Firestore $operation failed at [$path], uid=${currentUser?.uid ?: "none"}: ${error.message}"
        Log.e(TAG, diag, error)
        return IllegalStateException(diag, error)
    }

    // ---------------- Admin Verification ----------------

    suspend fun checkHasAdminAccess(uid: String, email: String, isEmailVerified: Boolean): Boolean {
        if (uid.isBlank()) return false
        if (isEmailVerified && email.equals(PRIMARY_ADMIN_EMAIL, ignoreCase = true)) {
            return true
        }
        return try {
            val snap = db.collection("admins").document(uid).get().await()
            snap.exists()
        } catch (_: Exception) {
            false
        }
    }

    // ---------------- Profile & Cloud Sync ----------------

    suspend fun syncUserProfile(
        uid: String,
        displayName: String,
        email: String,
        photoUrl: String,
        preferredLanguage: String,
        khatmahPct: Int,
        totalXp: Int,
        streakDays: Int,
        activeGoal: String = ""
    ): Result<Unit> {
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            val cleanName = displayName.trim().ifBlank { "Noorix Member" }.take(80)
            val safeLang = if (preferredLanguage == "en") "en" else "ar"
            if (snap.exists()) {
                val updateMap = mutableMapOf<String, Any>(
                    "displayName" to cleanName,
                    "preferredLanguage" to safeLang,
                    "khatmahPct" to khatmahPct.coerceIn(0, 100),
                    "totalXp" to totalXp.coerceAtLeast(0),
                    "streakDays" to streakDays.coerceAtLeast(0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (email.isNotBlank()) updateMap["email"] = email.trim().take(120)
                if (photoUrl.isNotBlank()) updateMap["photoUrl"] = photoUrl.trim().take(400)
                if (activeGoal.isNotBlank()) updateMap["activeGoal"] = activeGoal.trim().take(180)
                docRef.update(updateMap).await()
            } else {
                val createMap = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "preferredLanguage" to safeLang,
                    "role" to "user",
                    "khatmahPct" to khatmahPct.coerceIn(0, 100),
                    "totalXp" to totalXp.coerceAtLeast(0),
                    "streakDays" to streakDays.coerceAtLeast(0),
                    "banned" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (email.isNotBlank()) createMap["email"] = email.trim().take(120)
                if (photoUrl.isNotBlank()) createMap["photoUrl"] = photoUrl.trim().take(400)
                if (activeGoal.isNotBlank()) createMap["activeGoal"] = activeGoal.trim().take(180)
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.WRITE, path))
        }
    }

    suspend fun syncDailyLifeLog(
        uid: String,
        dateKey: String,
        prayersCompletedCount: Int,
        adhkarCompletedCount: Int,
        quranPagesRead: Int,
        fastingObserved: Boolean
    ): Result<Unit> {
        val path = "users/$uid/life_logs/$dateKey"
        return try {
            val docRef = db.collection("users").document(uid).collection("life_logs").document(dateKey)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "dateKey" to dateKey,
                        "prayersCompletedCount" to prayersCompletedCount.coerceIn(0, 5),
                        "adhkarCompletedCount" to adhkarCompletedCount.coerceIn(0, 200),
                        "quranPagesRead" to quranPagesRead.coerceIn(0, 604),
                        "fastingObserved" to fastingObserved,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "dateKey" to dateKey,
                        "prayersCompletedCount" to prayersCompletedCount.coerceIn(0, 5),
                        "adhkarCompletedCount" to adhkarCompletedCount.coerceIn(0, 200),
                        "quranPagesRead" to quranPagesRead.coerceIn(0, 604),
                        "fastingObserved" to fastingObserved,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.WRITE, path))
        }
    }

    suspend fun syncSadaqahEntry(
        uid: String,
        entryId: String,
        amount: Double,
        currency: String,
        category: String,
        dateKey: String,
        note: String
    ): Result<Unit> {
        val path = "users/$uid/sadaqah/$entryId"
        return try {
            val docRef = db.collection("users").document(uid).collection("sadaqah").document(entryId)
            val map = mutableMapOf<String, Any>(
                "userId" to uid,
                "amount" to amount.coerceAtLeast(0.01),
                "currency" to currency.trim().take(12),
                "category" to category.trim().take(48),
                "dateKey" to dateKey.trim().take(16),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (note.isNotBlank()) map["note"] = note.trim().take(180)
            docRef.set(map).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.CREATE, path))
        }
    }

    suspend fun syncV7UserState(
        uid: String,
        stateId: String,
        payloadJson: String
    ): Result<Unit> {
        val allowed = setOf("quran_progress", "memorization", "favorites", "prayer_settings", "user_settings")
        if (stateId !in allowed) {
            return Result.failure(IllegalArgumentException("Unsupported V7 state slice: $stateId"))
        }
        val path = "users/$uid/v7_state/$stateId"
        return try {
            val safePayload = payloadJson.take(15_800).ifBlank { "{}" }
            val docRef = db.collection("users").document(uid).collection("v7_state").document(stateId)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "payloadJson" to safePayload,
                        "version" to 7,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "payloadJson" to safePayload,
                        "version" to 7,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.WRITE, path))
        }
    }

    suspend fun fetchAllV7UserStates(uid: String): Result<Map<String, String>> {
        val path = "users/$uid/v7_state"
        return try {
            val snap = db.collection("users").document(uid).collection("v7_state").get().await()
            val out = mutableMapOf<String, String>()
            snap.documents.forEach { doc ->
                val payload = doc.getString("payloadJson")
                if (!payload.isNullOrBlank()) {
                    out[doc.id] = payload
                }
            }
            Result.success(out)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.LIST, path))
        }
    }

    suspend fun syncSavedAiConversation(
        uid: String,
        conversationId: String,
        title: String,
        messagesJson: String,
        isFavorite: Boolean,
        modelUsed: String
    ): Result<Unit> {
        val safeId = conversationId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100).ifBlank {
            "conv_${System.currentTimeMillis()}"
        }
        val path = "users/$uid/ai_conversations/$safeId"
        return try {
            val docRef = db.collection("users").document(uid).collection("ai_conversations").document(safeId)
            val snap = docRef.get().await()
            val cleanTitle = title.trim().ifBlank { "Noorix AI Chat" }.take(135)
            val cleanJson = messagesJson.take(29_500).ifBlank { "[]" }
            val cleanModel = modelUsed.trim().ifBlank { "gemini-4-hydrogen" }.take(55)
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "title" to cleanTitle,
                        "messagesJson" to cleanJson,
                        "isFavorite" to isFavorite,
                        "modelUsed" to cleanModel,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to cleanTitle,
                        "messagesJson" to cleanJson,
                        "isFavorite" to isFavorite,
                        "modelUsed" to cleanModel,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.WRITE, path))
        }
    }

    suspend fun fetchSavedAiConversations(uid: String): Result<List<V7SavedAiConversation>> {
        val path = "users/$uid/ai_conversations"
        return try {
            val snap = db.collection("users").document(uid)
                .collection("ai_conversations")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(30)
                .get()
                .await()
            val list = snap.documents.map { doc ->
                val d = doc.data.orEmpty()
                V7SavedAiConversation(
                    id = doc.id,
                    title = (d["title"] as? String).orEmpty().ifBlank { "Saved Chat" },
                    messagesJson = (d["messagesJson"] as? String).orEmpty(),
                    isFavorite = d["isFavorite"] as? Boolean ?: false,
                    modelUsed = (d["modelUsed"] as? String).orEmpty().ifBlank { "gemini-4-hydrogen" },
                    updatedAtMillis = doc.getTimestamp(
                        "updatedAt",
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toDate()?.time ?: 0L
                )
            }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.LIST, path))
        }
    }

    suspend fun deleteSavedAiConversation(uid: String, conversationId: String): Result<Unit> {
        val path = "users/$uid/ai_conversations/$conversationId"
        return try {
            db.collection("users").document(uid).collection("ai_conversations").document(conversationId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.DELETE, path))
        }
    }

    suspend fun deleteUserCloudData(uid: String): Result<Unit> {
        val path = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            listOf("bookmarks", "sadaqah", "life_logs", "v7_state", "ai_conversations").forEach { sub ->
                val docs = userRef.collection(sub).get().await()
                if (!docs.isEmpty) {
                    val batch = db.batch()
                    docs.documents.forEach { d -> batch.delete(d.reference) }
                    batch.commit().await()
                }
            }
            userRef.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.DELETE, path))
        }
    }

    // ---------------- AI Remote Config & Releases ----------------

    fun listenToAiConfig(onUpdate: (CloudAiConfig) -> Unit) {
        val reg = db.collection("app_config").document("ai_settings")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.w(TAG, "ai_settings listener warning: ${err.message}")
                    return@addSnapshotListener
                }
                if (snap != null && snap.exists()) {
                    val data = snap.data ?: return@addSnapshotListener
                    onUpdate(
                        CloudAiConfig(
                            defaultModel = (data["defaultModel"] as? String).orEmpty()
                                .ifBlank { "gemini-4-hydrogen" },
                            maxRequestsPerMinute = (data["maxRequestsPerMinute"] as? Number)?.toInt() ?: 12,
                            communityEnabled = data["communityEnabled"] as? Boolean ?: true,
                            maintenanceMode = data["maintenanceMode"] as? Boolean ?: false,
                            ramadanSectionEnabled = data["ramadanSectionEnabled"] as? Boolean ?: true,
                            ramadanBannerMessageAr = (data["ramadanBannerMessageAr"] as? String).orEmpty(),
                            ramadanBannerMessageEn = (data["ramadanBannerMessageEn"] as? String).orEmpty(),
                            bannerMessageAr = (data["bannerMessageAr"] as? String).orEmpty(),
                            bannerMessageEn = (data["bannerMessageEn"] as? String).orEmpty(),
                            updatedBy = (data["updatedBy"] as? String).orEmpty()
                        )
                    )
                }
            }
        activeListeners.add(reg)
    }

    suspend fun fetchCloudReleases(): Result<List<CloudReleaseRecord>> {
        val path = "app_releases"
        return try {
            val snap = db.collection("app_releases")
                .orderBy("versionCode", Query.Direction.DESCENDING)
                .limit(20)
                .get()
                .await()
            val list = snap.documents.map { doc ->
                val d = doc.data.orEmpty()
                CloudReleaseRecord(
                    id = doc.id,
                    versionName = (d["versionName"] as? String).orEmpty(),
                    versionCode = (d["versionCode"] as? Number)?.toInt() ?: 0,
                    titleAr = (d["titleAr"] as? String).orEmpty(),
                    titleEn = (d["titleEn"] as? String).orEmpty(),
                    notesAr = (d["notesAr"] as? String).orEmpty(),
                    notesEn = (d["notesEn"] as? String).orEmpty(),
                    downloadUrl = (d["downloadUrl"] as? String).orEmpty(),
                    isMandatory = d["isMandatory"] as? Boolean ?: false,
                    publishedBy = (d["publishedBy"] as? String).orEmpty(),
                    createdAtMillis = doc.getTimestamp(
                        "createdAt",
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toDate()?.time ?: 0L
                )
            }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.LIST, path))
        }
    }

    // ---------------- Noorix Community ----------------

    fun listenToCommunityPosts(
        onPosts: (List<CommunityPost>) -> Unit,
        onError: (String) -> Unit
    ) {
        val reg = db.collection("community_posts")
            .whereEqualTo("status", "approved")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(40)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    val e = handleFirestoreError(err, OperationType.LIST, "community_posts")
                    onError(e.message ?: "Failed loading community posts")
                    return@addSnapshotListener
                }
                val list = snap?.documents?.map { doc -> docToPost(doc) }.orEmpty()
                onPosts(list)
            }
        activeListeners.add(reg)
    }

    suspend fun createCommunityPost(
        authorId: String,
        authorName: String,
        category: CommunityCategory,
        title: String,
        body: String
    ): Result<String> {
        val postId = "post_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "community_posts/$postId"
        return try {
            db.collection("community_posts").document(postId).set(
                mapOf(
                    "authorId" to authorId,
                    "authorName" to authorName.trim().ifBlank { "Noorix Member" }.take(80),
                    "category" to category.id,
                    "title" to title.trim().take(140),
                    "body" to body.trim().take(1500),
                    "status" to "approved",
                    "likesCount" to 0,
                    "commentsCount" to 0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(postId)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.CREATE, path))
        }
    }

    suspend fun updateOwnCommunityPost(
        postId: String,
        category: CommunityCategory,
        title: String,
        body: String
    ): Result<Unit> {
        val path = "community_posts/$postId"
        return try {
            db.collection("community_posts").document(postId).update(
                mapOf(
                    "category" to category.id,
                    "title" to title.trim().take(140),
                    "body" to body.trim().take(1500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, path))
        }
    }

    suspend fun deleteCommunityPost(postId: String): Result<Unit> {
        val path = "community_posts/$postId"
        return try {
            db.collection("community_posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.DELETE, path))
        }
    }

    suspend fun isPostLikedByUser(postId: String, uid: String): Boolean {
        return try {
            db.collection("community_posts").document(postId)
                .collection("likes").document(uid)
                .get().await().exists()
        } catch (_: Exception) {
            false
        }
    }

    suspend fun toggleLikeCommunityPost(postId: String, uid: String): Result<Boolean> {
        val path = "community_posts/$postId/likes/$uid"
        return try {
            val postRef = db.collection("community_posts").document(postId)
            val likeRef = postRef.collection("likes").document(uid)
            val alreadyLiked = likeRef.get().await().exists()
            val batch = db.batch()
            if (alreadyLiked) {
                batch.delete(likeRef)
                batch.update(
                    postRef,
                    mapOf(
                        "likesCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.set(
                    likeRef,
                    mapOf(
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    postRef,
                    mapOf(
                        "likesCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(!alreadyLiked)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.WRITE, path))
        }
    }

    suspend fun fetchPostComments(postId: String): Result<List<CommunityComment>> {
        val path = "community_posts/$postId/comments"
        return try {
            val snap = db.collection("community_posts").document(postId)
                .collection("comments")
                .whereEqualTo("status", "approved")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limit(50)
                .get()
                .await()
            val comments = snap.documents.map { doc ->
                val d = doc.data.orEmpty()
                CommunityComment(
                    id = doc.id,
                    postId = postId,
                    authorId = (d["authorId"] as? String).orEmpty(),
                    authorName = (d["authorName"] as? String).orEmpty(),
                    body = (d["body"] as? String).orEmpty(),
                    status = (d["status"] as? String).orEmpty(),
                    createdAtMillis = doc.getTimestamp(
                        "createdAt",
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toDate()?.time ?: 0L
                )
            }
            Result.success(comments)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.LIST, path))
        }
    }

    suspend fun addPostComment(
        postId: String,
        authorId: String,
        authorName: String,
        body: String
    ): Result<Unit> {
        val commentId = "c_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "community_posts/$postId/comments/$commentId"
        return try {
            val postRef = db.collection("community_posts").document(postId)
            val commentRef = postRef.collection("comments").document(commentId)
            val batch = db.batch()
            batch.set(
                commentRef,
                mapOf(
                    "authorId" to authorId,
                    "authorName" to authorName.trim().ifBlank { "Noorix Member" }.take(80),
                    "body" to body.trim().take(600),
                    "status" to "approved",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                postRef,
                mapOf(
                    "commentsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.CREATE, path))
        }
    }

    suspend fun submitContentReport(
        reporterId: String,
        targetPostId: String,
        reason: String
    ): Result<Unit> {
        val reportId = "rep_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "content_reports/$reportId"
        return try {
            db.collection("content_reports").document(reportId).set(
                mapOf(
                    "reporterId" to reporterId,
                    "targetPostId" to targetPostId,
                    "reason" to reason.trim().take(400),
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.CREATE, path))
        }
    }

    suspend fun appendAuditLog(
        actorId: String,
        eventType: String,
        summary: String,
        latencyMs: Long? = null
    ) {
        val logId = "log_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        runCatching {
            val map = mutableMapOf<String, Any>(
                "actorId" to actorId,
                "eventType" to eventType.take(40),
                "summary" to summary.take(300),
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (latencyMs != null && latencyMs >= 0L) {
                map["latencyMs"] = latencyMs
            }
            db.collection("audit_logs").document(logId).set(map).await()
        }
    }

    // ---------------- Admin Control Panel V4 ----------------

    suspend fun adminFetchAllUsers(): Result<List<CloudUserRecord>> {
        return try {
            val snap = db.collection("users").limit(80).get().await()
            val list = snap.documents.map { doc ->
                val d = doc.data.orEmpty()
                CloudUserRecord(
                    uid = doc.id,
                    displayName = (d["displayName"] as? String).orEmpty(),
                    email = (d["email"] as? String).orEmpty(),
                    role = (d["role"] as? String).orEmpty().ifBlank { "user" },
                    banned = d["banned"] as? Boolean ?: false,
                    khatmahPct = (d["khatmahPct"] as? Number)?.toInt() ?: 0,
                    totalXp = (d["totalXp"] as? Number)?.toInt() ?: 0,
                    streakDays = (d["streakDays"] as? Number)?.toInt() ?: 0,
                    activeGoal = (d["activeGoal"] as? String).orEmpty()
                )
            }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.LIST, "users"))
        }
    }

    suspend fun adminUpdateUserModeration(
        targetUid: String,
        newRole: String,
        banned: Boolean
    ): Result<Unit> {
        val safeRole = if (newRole == "moderator" || newRole == "admin") newRole else "user"
        return try {
            db.collection("users").document(targetUid).update(
                mapOf(
                    "role" to safeRole,
                    "banned" to banned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, "users/$targetUid"))
        }
    }

    suspend fun adminSaveAiConfig(
        config: CloudAiConfig,
        adminUid: String
    ): Result<Unit> {
        val docRef = db.collection("app_config").document("ai_settings")
        val safeModel = when (config.defaultModel) {
            "gemini-3.5-flash-lite", "gemini-3.8-flash", "gemini-4-hydrogen" -> config.defaultModel
            else -> "gemini-4-hydrogen"
        }
        return try {
            val snap = docRef.get().await()
            val map = mutableMapOf<String, Any>(
                "defaultModel" to safeModel,
                "maxRequestsPerMinute" to config.maxRequestsPerMinute.coerceIn(1, 60),
                "communityEnabled" to config.communityEnabled,
                "maintenanceMode" to config.maintenanceMode,
                "ramadanSectionEnabled" to config.ramadanSectionEnabled,
                "ramadanBannerMessageAr" to config.ramadanBannerMessageAr.trim().take(280),
                "ramadanBannerMessageEn" to config.ramadanBannerMessageEn.trim().take(280),
                "updatedBy" to adminUid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (config.bannerMessageAr.isNotBlank()) map["bannerMessageAr"] = config.bannerMessageAr.trim().take(280)
            if (config.bannerMessageEn.isNotBlank()) map["bannerMessageEn"] = config.bannerMessageEn.trim().take(280)
            if (snap.exists()) {
                docRef.update(map).await()
            } else {
                map["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(map).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.WRITE, "app_config/ai_settings"))
        }
    }

    suspend fun adminPublishAppRelease(
        versionName: String,
        versionCode: Int,
        titleAr: String,
        titleEn: String,
        notesAr: String,
        notesEn: String,
        downloadUrl: String,
        isMandatory: Boolean,
        adminUid: String
    ): Result<Unit> {
        val releaseId = "rel_${versionCode}_${System.currentTimeMillis()}"
        return try {
            val map = mutableMapOf<String, Any>(
                "versionName" to versionName.trim().take(24),
                "versionCode" to versionCode.coerceAtLeast(1),
                "titleAr" to titleAr.trim().take(120),
                "titleEn" to titleEn.trim().take(120),
                "notesAr" to notesAr.trim().take(1200),
                "notesEn" to notesEn.trim().take(1200),
                "isMandatory" to isMandatory,
                "publishedBy" to adminUid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (downloadUrl.trim().startsWith("https://")) {
                map["downloadUrl"] = downloadUrl.trim().take(400)
            }
            db.collection("app_releases").document(releaseId).set(map).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.CREATE, "app_releases/$releaseId"))
        }
    }

    suspend fun adminFetchReports(): Result<List<CloudContentReport>> {
        return try {
            val snap = db.collection("content_reports")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .await()
            val list = snap.documents.map { doc ->
                val d = doc.data.orEmpty()
                CloudContentReport(
                    id = doc.id,
                    reporterId = (d["reporterId"] as? String).orEmpty(),
                    targetPostId = (d["targetPostId"] as? String).orEmpty(),
                    reason = (d["reason"] as? String).orEmpty(),
                    status = (d["status"] as? String).orEmpty(),
                    resolutionNote = (d["resolutionNote"] as? String).orEmpty(),
                    createdAtMillis = doc.getTimestamp(
                        "createdAt",
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toDate()?.time ?: 0L
                )
            }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.LIST, "content_reports"))
        }
    }

    suspend fun adminResolveReport(
        reportId: String,
        targetPostId: String,
        hideTargetPost: Boolean,
        newStatus: String,
        resolutionNote: String
    ): Result<Unit> {
        val safeStatus = if (newStatus == "dismissed") "dismissed" else "resolved"
        return try {
            db.collection("content_reports").document(reportId).update(
                mapOf(
                    "status" to safeStatus,
                    "resolutionNote" to resolutionNote.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (hideTargetPost && targetPostId.isNotBlank()) {
                db.collection("community_posts").document(targetPostId).update(
                    mapOf(
                        "status" to "hidden",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, "content_reports/$reportId"))
        }
    }

    suspend fun adminFetchAllPosts(): Result<List<CommunityPost>> {
        return try {
            val snap = db.collection("community_posts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .await()
            Result.success(snap.documents.map { docToPost(it) })
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.LIST, "community_posts"))
        }
    }

    suspend fun adminSetPostStatus(postId: String, status: String): Result<Unit> {
        val normalized = if (status == "published" || status == "pending") "approved" else status
        val safe = if (normalized in setOf("approved", "hidden", "flagged")) normalized else "hidden"
        return try {
            db.collection("community_posts").document(postId).update(
                mapOf("status" to safe, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.UPDATE, "community_posts/$postId"))
        }
    }

    suspend fun adminFetchAuditLogs(): Result<List<CloudAuditLog>> {
        return try {
            val snap = db.collection("audit_logs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .await()
            val list = snap.documents.map { doc ->
                val d = doc.data.orEmpty()
                CloudAuditLog(
                    id = doc.id,
                    actorId = (d["actorId"] as? String).orEmpty(),
                    eventType = (d["eventType"] as? String).orEmpty(),
                    summary = (d["summary"] as? String).orEmpty(),
                    latencyMs = (d["latencyMs"] as? Number)?.toLong() ?: 0L,
                    createdAtMillis = doc.getTimestamp(
                        "createdAt",
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toDate()?.time ?: 0L
                )
            }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(handleFirestoreError(e, OperationType.LIST, "audit_logs"))
        }
    }

    private fun docToPost(doc: DocumentSnapshot): CommunityPost {
        val d = doc.data.orEmpty()
        return CommunityPost(
            id = doc.id,
            authorId = (d["authorId"] as? String).orEmpty(),
            authorName = (d["authorName"] as? String).orEmpty(),
            category = (d["category"] as? String).orEmpty(),
            title = (d["title"] as? String).orEmpty(),
            body = (d["body"] as? String).orEmpty(),
            status = (d["status"] as? String).orEmpty(),
            likesCount = (d["likesCount"] as? Number)?.toInt() ?: 0,
            commentsCount = (d["commentsCount"] as? Number)?.toInt() ?: 0,
            createdAtMillis = doc.getTimestamp(
                "createdAt",
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )?.toDate()?.time ?: 0L,
            updatedAtMillis = doc.getTimestamp(
                "updatedAt",
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )?.toDate()?.time ?: 0L
        )
    }

    companion object {
        private const val TAG = "NoorixCloudRepository"
        const val PRIMARY_ADMIN_EMAIL = "omarmotaz.develepor@gmail.com"
    }
}
