package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AppCustomization
import com.example.model.StudioPreset
import com.example.model.sanitizePackageDocId
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class CloudCustomizationRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeCustomizations(userId: String): Flow<List<AppCustomization>> = flow {
        require(userId.isNotBlank()) { "Authenticated userId is required." }
        val path = "users/$userId/appCustomizations"
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("appCustomizations")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AppCustomization::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePresets(userId: String): Flow<List<StudioPreset>> = flow {
        require(userId.isNotBlank()) { "Authenticated userId is required." }
        val path = "users/$userId/studioPresets"
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("studioPresets")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudioPreset::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveCustomization(
        userId: String,
        customization: AppCustomization,
        knownExisting: Boolean
    ): Result<Unit> {
        val docId = sanitizePackageDocId(customization.packageName)
        var docPath = "users/$userId/appCustomizations/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(customization.packageName.isNotBlank()) { "Package name is required." }
            require(customization.customLabel.trim().length in 1..40) {
                "App label must be 1 to 40 characters."
            }
            require(customization.iconScale in 0.4..1.2) {
                "Icon scale must be between 0.4 and 1.2."
            }

            val docRef = db.collection("users")
                .document(uid)
                .collection("appCustomizations")
                .document(docId)
            docPath = docRef.path

            val alreadyExists = if (knownExisting) {
                true
            } else {
                docRef.get().await().exists()
            }

            if (alreadyExists) {
                docRef.update(customization.toUpdateMap()).await()
            } else {
                docRef.set(customization.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (knownExisting) OperationType.UPDATE else OperationType.CREATE,
                docPath
            )
            Result.failure(e)
        }
    }

    suspend fun deleteCustomization(userId: String, packageName: String): Result<Unit> {
        val docId = sanitizePackageDocId(packageName)
        val docPath = "users/$userId/appCustomizations/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user delete." }
            db.collection("users")
                .document(uid)
                .collection("appCustomizations")
                .document(docId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun savePreset(userId: String, preset: StudioPreset): Result<Unit> {
        val presetId = "preset_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val docPath = "users/$userId/studioPresets/$presetId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(preset.name.trim().length in 1..40) { "Preset name must be 1 to 40 characters." }

            db.collection("users")
                .document(uid)
                .collection("studioPresets")
                .document(presetId)
                .set(preset.toCreateMap(uid))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePreset(userId: String, presetId: String): Result<Unit> {
        val docPath = "users/$userId/studioPresets/$presetId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user delete." }
            require(presetId.isNotBlank()) { "Preset ID is required." }

            db.collection("users")
                .document(uid)
                .collection("studioPresets")
                .document(presetId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
