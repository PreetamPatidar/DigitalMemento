package com.example.digitalmemento.utils

import android.util.Patterns

/**
 * Validation utility for forms across authentication, event creation, and memento generation.
 * Returns null if valid, or a descriptive user-friendly error message if invalid.
 */
object Validators {

    fun validateName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Name is required."
            trimmed.length < 2 -> "Name must be at least 2 characters."
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Email address is required."
            !Patterns.EMAIL_ADDRESS.matcher(trimmed).matches() -> "Please enter a valid email address."
            else -> null
        }
    }

    fun validatePassword(password: String): String? {
        return when {
            password.isEmpty() -> "Password is required."
            password.length < 6 -> "Password must be at least 6 characters."
            else -> null
        }
    }

    fun validateEventName(eventName: String): String? {
        val trimmed = eventName.trim()
        return when {
            trimmed.isEmpty() -> "Event name is required."
            trimmed.length < 3 -> "Event name must be at least 3 characters."
            else -> null
        }
    }

    fun validateOrganization(organization: String): String? {
        val trimmed = organization.trim()
        return when {
            trimmed.isEmpty() -> "Organization name is required."
            trimmed.length < 2 -> "Organization name must be at least 2 characters."
            else -> null
        }
    }

    fun validateEventDate(date: String): String? {
        val trimmed = date.trim()
        return when {
            trimmed.isEmpty() -> "Event date is required."
            else -> null
        }
    }

    fun validateEventDescription(description: String): String? {
        val trimmed = description.trim()
        return when {
            trimmed.isEmpty() -> "Event description is required."
            else -> null
        }
    }

    fun validateRecipientName(recipientName: String): String? {
        val trimmed = recipientName.trim()
        return when {
            trimmed.isEmpty() -> "Recipient name is required."
            trimmed.length < 2 -> "Recipient name must be at least 2 characters."
            else -> null
        }
    }

    fun validateDesignation(designation: String): String? {
        val trimmed = designation.trim()
        return when {
            trimmed.isEmpty() -> "Recipient designation/role is required."
            else -> null
        }
    }

    fun validateAppreciationMessage(message: String): String? {
        val trimmed = message.trim()
        return when {
            trimmed.isEmpty() -> "Appreciation message is required."
            trimmed.length < 10 -> "Message should be at least 10 characters."
            else -> null
        }
    }
}
