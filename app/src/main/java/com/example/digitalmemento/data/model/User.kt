package com.example.digitalmemento.data.model

import com.google.firebase.firestore.IgnoreExtraProperties

/**
 * User entity stored in Firestore collection 'users'.
 * Supports ORGANIZER and RECIPIENT roles.
 */
@IgnoreExtraProperties
data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "" // "ORGANIZER" or "RECIPIENT"
)
