package com.example.digitalmemento.data.model

import com.example.digitalmemento.utils.Constants
import com.google.firebase.firestore.IgnoreExtraProperties

/**
 * Memento entity stored in Firestore collection 'mementos'.
 * Organizers create the memento with recipient info and 3D trophy type.
 * Recipients scan the QR token to claim and preserve it in their digital trophy shelf.
 */
@IgnoreExtraProperties
data class Memento(
    val id: String = "",
    val eventId: String = "",
    val organizerId: String = "",
    val recipientId: String? = null,
    val recipientName: String = "",
    val recipientDesignation: String = "",
    val eventName: String = "",
    val organizationName: String = "",
    val appreciationMessage: String = "",
    val trophyModelUrl: String = Constants.TROPHY_GOLD,
    val qrToken: String = "",
    val status: String = Constants.STATUS_ISSUED,
    val createdAt: Long = System.currentTimeMillis(),
    val claimedAt: Long? = null
)
