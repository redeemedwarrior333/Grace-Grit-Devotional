package com.example.data

import android.content.Context
import com.example.R
import com.example.model.CommunityCategory
import com.example.model.CommunityPrayer
import com.example.model.PrayerCategory
import com.example.model.PrayerEntry
import com.example.model.SubscriptionTier
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

object FirestoreProvider {
    @Volatile
    private var configuredDb: FirebaseFirestore? = null

    fun getDb(context: Context): FirebaseFirestore {
        return configuredDb ?: synchronized(this) {
            configuredDb ?: run {
                val appContext = context.applicationContext
                val databaseId = appContext.getString(R.string.firestore_database_id)
                val instance = FirebaseFirestore.getInstance(databaseId)
                try {
                    val settings = firestoreSettings {
                        setLocalCacheSettings(
                            PersistentCacheSettings.newBuilder()
                                .setSizeBytes(50L * 1024L * 1024L)
                                .build()
                        )
                    }
                    instance.firestoreSettings = settings
                } catch (_: IllegalStateException) {
                    // Settings already initialized; default persistent cache remains active.
                }
                configuredDb = instance
                instance
            }
        }
    }
}

class SelahRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(FirestoreProvider.getDb(context))

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in with Google to sync your sanctuary.")
    }

    // --- User Profile, Bookmarks, Reminders & Subscription ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        if (userId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(displayName: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val safeName = displayName.trim().ifBlank { "Sister in Christ" }.take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "subscriptionTier" to SubscriptionTier.FREE.name,
                    "subscriptionActive" to false,
                    "reminderEnabled" to true,
                    "reminderHour" to 7,
                    "reminderMinute" to 0,
                    "savedWomenIds" to emptyList<String>(),
                    "bookmarkedDevotionalIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSubscription(tier: SubscriptionTier, active: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "subscriptionTier" to tier.name,
                    "subscriptionActive" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateReminderSettings(enabled: Boolean, hour: Int, minute: Int): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            require(hour in 0..23) { "Invalid hour" }
            require(minute in 0..59) { "Invalid minute" }
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "reminderEnabled" to enabled,
                    "reminderHour" to hour,
                    "reminderMinute" to minute,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleSavedWoman(womanId: String, currentIds: List<String>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val updated = if (womanId in currentIds) {
                currentIds.filterNot { it == womanId }
            } else {
                (currentIds + womanId).distinct().take(30)
            }
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "savedWomenIds" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleBookmarkedDevotional(devotionalId: String, currentIds: List<String>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val updated = if (devotionalId in currentIds) {
                currentIds.filterNot { it == devotionalId }
            } else {
                (currentIds + devotionalId).distinct().take(60)
            }
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "bookmarkedDevotionalIds" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- Personal Prayer Journal ---

    fun observePrayers(userId: String): Flow<List<PrayerEntry>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/prayers"
        emitAll(
            db.collection("users").document(userId).collection("prayers")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PrayerEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addPrayer(
        title: String,
        content: String,
        category: PrayerCategory,
        scriptureRef: String?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/prayers"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanContent = content.trim()
            require(cleanTitle.length in 1..120) { "Prayer title must be between 1 and 120 characters." }
            require(cleanContent.length in 1..3000) { "Prayer text must be between 1 and 3000 characters." }
            val cleanRef = scriptureRef?.trim()?.takeIf { it.isNotEmpty() }?.take(100)

            val docRef = db.collection("users").document(uid).collection("prayers").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "content" to cleanContent,
                "category" to category.name,
                "scriptureRef" to cleanRef,
                "answered" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePrayer(
        prayerId: String,
        title: String,
        content: String,
        category: PrayerCategory,
        scriptureRef: String?,
        answered: Boolean,
        answeredNote: String?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/prayers/$prayerId"
        return try {
            val uid = requireUserId()
            require(prayerId.isNotBlank()) { "Prayer ID cannot be blank." }
            val cleanTitle = title.trim()
            val cleanContent = content.trim()
            require(cleanTitle.length in 1..120) { "Prayer title must be between 1 and 120 characters." }
            require(cleanContent.length in 1..3000) { "Prayer text must be between 1 and 3000 characters." }
            val cleanRef = scriptureRef?.trim()?.take(100) ?: ""
            val cleanNote = answeredNote?.trim()?.take(1000) ?: ""

            val docRef = db.collection("users").document(uid).collection("prayers").document(prayerId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "title" to cleanTitle,
                    "content" to cleanContent,
                    "category" to category.name,
                    "scriptureRef" to cleanRef,
                    "answered" to answered,
                    "answeredNote" to cleanNote,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun togglePrayerAnswered(
        prayerId: String,
        answered: Boolean,
        answeredNote: String?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/prayers/$prayerId"
        return try {
            val uid = requireUserId()
            require(prayerId.isNotBlank()) { "Prayer ID cannot be blank." }
            val docRef = db.collection("users").document(uid).collection("prayers").document(prayerId)
            docPath = docRef.path
            val payload = mutableMapOf<String, Any>(
                "answered" to answered,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (answeredNote != null) {
                payload["answeredNote"] = answeredNote.trim().take(1000)
            }
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePrayer(prayerId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/prayers/$prayerId"
        return try {
            val uid = requireUserId()
            require(prayerId.isNotBlank()) { "Prayer ID cannot be blank." }
            val docRef = db.collection("users").document(uid).collection("prayers").document(prayerId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Community Prayer Board ---

    fun observeCommunityPrayers(currentUserId: String): Flow<List<CommunityPrayer>> = flow {
        if (currentUserId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "community_prayers"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CommunityPrayer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePrayedCommunityIds(userId: String): Flow<Set<String>> = flow {
        if (userId.isBlank()) {
            emit(emptySet())
            return@flow
        }
        val path = "users/$userId/prayed_prayers"
        emitAll(
            db.collection("users").document(userId).collection("prayed_prayers")
                .snapshots()
                .map { snapshot -> snapshot.documents.map { it.id }.toSet() }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addCommunityPrayer(
        displayName: String,
        anonymousPost: Boolean,
        category: CommunityCategory,
        requestText: String
    ): Result<Unit> {
        var docPath = "community_prayers"
        return try {
            val uid = requireUserId()
            val cleanText = requestText.trim()
            require(cleanText.length in 5..1000) { "Please write between 5 and 1000 characters." }
            val shownName = if (anonymousPost) {
                "A Sister in Christ"
            } else {
                displayName.trim().ifBlank { "A Sister in Christ" }.take(60)
            }
            val docRef = db.collection("community_prayers").document()
            docPath = docRef.path
            val payload = mapOf(
                "authorId" to uid,
                "authorName" to shownName,
                "anonymousPost" to anonymousPost,
                "category" to category.name,
                "requestText" to cleanText,
                "visibility" to "PUBLIC",
                "prayerCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun prayForCommunityRequest(prayerId: String): Result<Unit> {
        val docPath = "community_prayers/$prayerId"
        return try {
            val uid = requireUserId()
            require(prayerId.isNotBlank()) { "Prayer ID cannot be blank." }
            val prayerRef = db.collection("community_prayers").document(prayerId)
            val supporterRef = prayerRef.collection("supporters").document(uid)
            val userPrayedRef = db.collection("users").document(uid)
                .collection("prayed_prayers").document(prayerId)

            val batch = db.batch()
            batch.set(
                supporterRef,
                mapOf(
                    "userId" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userPrayedRef,
                mapOf(
                    "userId" to uid,
                    "prayerId" to prayerId,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                prayerRef,
                mapOf(
                    "prayerCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCommunityPrayer(prayerId: String): Result<Unit> {
        val docPath = "community_prayers/$prayerId"
        return try {
            requireUserId()
            require(prayerId.isNotBlank()) { "Prayer ID cannot be blank." }
            db.collection("community_prayers").document(prayerId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
