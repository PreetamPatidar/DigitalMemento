package com.example.digitalmemento.data.repository

import com.example.digitalmemento.data.model.Memento
import com.example.digitalmemento.utils.Constants
import com.example.digitalmemento.utils.QrCodeGenerator
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Repository handling Memento creation, QR token lookup, verification, and claiming.
 */
class MementoRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    /**
     * Creates a new Memento record with an assigned unique Memento ID & QR token.
     */
    suspend fun createMemento(
        eventId: String,
        eventName: String,
        organizationName: String,
        organizerId: String,
        recipientName: String,
        recipientDesignation: String,
        appreciationMessage: String,
        trophyModelUrl: String
    ): Result<Memento> {
        return try {
            val mementoId = QrCodeGenerator.generateMementoId()
            val memento = Memento(
                id = mementoId,
                eventId = eventId,
                organizerId = organizerId,
                recipientId = null,
                recipientName = recipientName.trim(),
                recipientDesignation = recipientDesignation.trim(),
                eventName = eventName.trim(),
                organizationName = organizationName.trim(),
                appreciationMessage = appreciationMessage.trim(),
                trophyModelUrl = trophyModelUrl,
                qrToken = mementoId, // Only unique ID/token is stored in QR
                status = Constants.STATUS_ISSUED,
                createdAt = System.currentTimeMillis(),
                claimedAt = null
            )

            firestore.collection(Constants.COLLECTION_MEMENTOS)
                .document(mementoId)
                .set(memento)
                .await()

            Result.success(memento)
        } catch (e: Exception) {
            Result.failure(mapMementoException(e))
        }
    }

    /**
     * Finds a memento by its document ID.
     */
    suspend fun getMementoById(mementoId: String): Result<Memento> {
        return try {
            val snapshot = firestore.collection(Constants.COLLECTION_MEMENTOS)
                .document(mementoId)
                .get()
                .await()

            val memento = snapshot.toObject(Memento::class.java)
            if (memento != null) {
                Result.success(memento)
            } else {
                Result.failure(Exception("Memento not found."))
            }
        } catch (e: Exception) {
            Result.failure(mapMementoException(e))
        }
    }

    /**
     * Finds and verifies a memento by scanned QR token.
     */
    suspend fun verifyMementoByToken(token: String): Result<Memento> {
        val cleanToken = token.trim()
        if (cleanToken.isEmpty()) {
            return Result.failure(Exception("Invalid memento QR code."))
        }

        return try {
            // First check direct document lookup (ID == token)
            val docSnapshot = firestore.collection(Constants.COLLECTION_MEMENTOS)
                .document(cleanToken)
                .get()
                .await()

            var memento = docSnapshot.toObject(Memento::class.java)

            // If not found by doc id, query where qrToken == token
            if (memento == null) {
                val querySnapshot = firestore.collection(Constants.COLLECTION_MEMENTOS)
                .whereEqualTo("qrToken", cleanToken)
                .limit(1)
                .get()
                .await()

                memento = querySnapshot.documents.firstOrNull()?.toObject(Memento::class.java)
            }

            if (memento != null) {
                Result.success(memento)
            } else {
                Result.failure(Exception("Memento not found."))
            }
        } catch (e: Exception) {
            Result.failure(mapMementoException(e))
        }
    }

    /**
     * Claims an issued memento for a recipient.
     */
    suspend fun claimMemento(mementoId: String, recipientId: String): Result<Memento> {
        return try {
            val docRef = firestore.collection(Constants.COLLECTION_MEMENTOS).document(mementoId)
            val snapshot = docRef.get().await()

            val memento = snapshot.toObject(Memento::class.java)
                ?: return Result.failure(Exception("Memento not found."))

            // Check claim status
            if (memento.status == Constants.STATUS_CLAIMED) {
                if (memento.recipientId == recipientId) {
                    // Already claimed by this same recipient
                    return Result.success(memento)
                } else {
                    return Result.failure(Exception("This memento has already been claimed."))
                }
            }

            val now = System.currentTimeMillis()
            val updatedMemento = memento.copy(
                recipientId = recipientId,
                status = Constants.STATUS_CLAIMED,
                claimedAt = now
            )

            docRef.update(
                mapOf(
                    "recipientId" to recipientId,
                    "status" to Constants.STATUS_CLAIMED,
                    "claimedAt" to now
                )
            ).await()

            Result.success(updatedMemento)
        } catch (e: Exception) {
            Result.failure(mapMementoException(e))
        }
    }

    /**
     * Retrieves all mementos created by a specific organizer.
     */
    suspend fun getMementosByOrganizer(organizerId: String): Result<List<Memento>> {
        return try {
            val snapshot = firestore.collection(Constants.COLLECTION_MEMENTOS)
                .whereEqualTo("organizerId", organizerId)
                .get()
                .await()

            // Sort in-memory: avoids requiring a Firestore composite index
            val list = snapshot.toObjects(Memento::class.java)
                .sortedByDescending { it.createdAt }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(mapMementoException(e))
        }
    }

    /**
     * Retrieves all claimed mementos belonging to a recipient (for "My Mementos" cabinet).
     */
    suspend fun getClaimedMementosByRecipient(recipientId: String): Result<List<Memento>> {
        return try {
            val snapshot = firestore.collection(Constants.COLLECTION_MEMENTOS)
                .whereEqualTo("recipientId", recipientId)
                .whereEqualTo("status", Constants.STATUS_CLAIMED)
                .get()
                .await()

            val list = snapshot.toObjects(Memento::class.java)
                .sortedByDescending { it.claimedAt ?: it.createdAt }

            Result.success(list)
        } catch (e: Exception) {
            Result.failure(mapMementoException(e))
        }
    }

    private fun mapMementoException(e: Exception): Exception {
        val friendlyMessage = when (e) {
            is FirebaseNetworkException -> "Unable to connect. Please check your internet connection."
            else -> e.localizedMessage ?: "Something went wrong. Please try again."
        }
        return Exception(friendlyMessage, e)
    }
}
