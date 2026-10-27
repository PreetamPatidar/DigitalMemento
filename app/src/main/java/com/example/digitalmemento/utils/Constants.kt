package com.example.digitalmemento.utils

/**
 * Application constants for roles, collection names, statuses, and trophy types.
 * Centralizing constants prevents typo-related bugs and eliminates magic strings.
 */
object Constants {
    // User Roles
    const val ROLE_ORGANIZER = "ORGANIZER"
    const val ROLE_RECIPIENT = "RECIPIENT"

    // Firestore Collections
    const val COLLECTION_USERS = "users"
    const val COLLECTION_EVENTS = "events"
    const val COLLECTION_MEMENTOS = "mementos"

    // Memento Statuses
    const val STATUS_ISSUED = "ISSUED"
    const val STATUS_CLAIMED = "CLAIMED"

    // Predefined 3D Trophy Types
    const val TROPHY_GOLD = "gold_trophy"
    const val TROPHY_SILVER = "silver_trophy"
    const val TROPHY_APPRECIATION = "appreciation_trophy"

    // Friendly Labels for Trophy Types
    val TROPHY_OPTIONS = listOf(
        TrophyInfo(
            id = TROPHY_GOLD,
            name = "Gold Trophy",
            description = "For winners, champions, and highest honors."
        ),
        TrophyInfo(
            id = TROPHY_SILVER,
            name = "Silver Trophy",
            description = "For runners-up and outstanding contributors."
        ),
        TrophyInfo(
            id = TROPHY_APPRECIATION,
            name = "Appreciation Trophy",
            description = "For chief guests, keynote speakers, and mentors."
        )
    )
}

data class TrophyInfo(
    val id: String,
    val name: String,
    val description: String
)
