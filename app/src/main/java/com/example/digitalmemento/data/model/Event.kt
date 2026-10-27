package com.example.digitalmemento.data.model

import com.google.firebase.firestore.IgnoreExtraProperties

/**
 * Event entity stored in Firestore collection 'events'.
 * Created and managed by organizers.
 */
@IgnoreExtraProperties
data class Event(
    val id: String = "",
    val name: String = "",
    val organizationName: String = "",
    val description: String = "",
    val date: String = "",
    val organizerId: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
