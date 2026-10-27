package com.example.digitalmemento.data.repository

import com.example.digitalmemento.data.model.Event
import com.example.digitalmemento.utils.Constants
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Repository responsible for event management in Cloud Firestore.
 */
class EventRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    /**
     * Creates and stores a new event record.
     */
    suspend fun createEvent(
        name: String,
        organizationName: String,
        description: String,
        date: String,
        organizerId: String
    ): Result<Event> {
        return try {
            val eventId = UUID.randomUUID().toString()
            val event = Event(
                id = eventId,
                name = name.trim(),
                organizationName = organizationName.trim(),
                description = description.trim(),
                date = date.trim(),
                organizerId = organizerId,
                createdAt = System.currentTimeMillis()
            )

            firestore.collection(Constants.COLLECTION_EVENTS)
                .document(eventId)
                .set(event)
                .await()

            Result.success(event)
        } catch (e: Exception) {
            Result.failure(mapFirestoreException(e))
        }
    }

    /**
     * Retrieves all events created by a specific organizer, ordered by creation date descending.
     */
    suspend fun getEventsByOrganizer(organizerId: String): Result<List<Event>> {
        return try {
            val snapshot = firestore.collection(Constants.COLLECTION_EVENTS)
                .whereEqualTo("organizerId", organizerId)
                .get()
                .await()

            // Sort in-memory: avoids requiring a Firestore composite index
            val events = snapshot.toObjects(Event::class.java)
                .sortedByDescending { it.createdAt }
            Result.success(events)
        } catch (e: Exception) {
            Result.failure(mapFirestoreException(e))
        }
    }

    /**
     * Fetches a specific event by its ID.
     */
    suspend fun getEventById(eventId: String): Result<Event?> {
        return try {
            val snapshot = firestore.collection(Constants.COLLECTION_EVENTS)
                .document(eventId)
                .get()
                .await()

            Result.success(snapshot.toObject(Event::class.java))
        } catch (e: Exception) {
            Result.failure(mapFirestoreException(e))
        }
    }

    private fun mapFirestoreException(e: Exception): Exception {
        val message = when (e) {
            is FirebaseNetworkException -> "Unable to connect. Please check your internet connection."
            else -> e.localizedMessage ?: "Failed to process event. Please try again."
        }
        return Exception(message, e)
    }
}
