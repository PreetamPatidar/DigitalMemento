package com.example.digitalmemento.utils

/**
 * Standard UI state wrapper for representing Loading, Success, Error, and Idle states.
 */
sealed interface UiState<out T> {

    data object Idle : UiState<Nothing>

    data object Loading : UiState<Nothing>

    data class Success<T>(
        val data: T
    ) : UiState<T>

    data class Error(
        val message: String
    ) : UiState<Nothing>
}
