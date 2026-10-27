package com.example.digitalmemento.ui.recipient

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.digitalmemento.data.model.Memento
import com.example.digitalmemento.data.repository.AuthRepository
import com.example.digitalmemento.data.repository.MementoRepository
import com.example.digitalmemento.utils.Constants
import com.example.digitalmemento.utils.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel managing recipient operations: scanning, memento verification, claiming,
 * and fetching the personal memento collection.
 */
class RecipientViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val mementoRepository: MementoRepository = MementoRepository()
) : ViewModel() {

    // Claimed Mementos Cabinet State
    private val _myMementosState = MutableStateFlow<UiState<List<Memento>>>(UiState.Loading)
    val myMementosState: StateFlow<UiState<List<Memento>>> = _myMementosState.asStateFlow()

    // Verification State (from Scan QR screen)
    private val _verificationState = MutableStateFlow<UiState<Memento>>(UiState.Idle)
    val verificationState: StateFlow<UiState<Memento>> = _verificationState.asStateFlow()

    // Active Memento Detail State (for MementoScreen)
    private val _mementoDetailState = MutableStateFlow<UiState<Memento>>(UiState.Loading)
    val mementoDetailState: StateFlow<UiState<Memento>> = _mementoDetailState.asStateFlow()

    // Claim operation state
    private val _claimState = MutableStateFlow<UiState<Memento>>(UiState.Idle)
    val claimState: StateFlow<UiState<Memento>> = _claimState.asStateFlow()

    // Manual token entry input
    var manualTokenInput = MutableStateFlow("")

    init {
        loadMyMementos()
    }

    /**
     * Loads all mementos claimed by the logged in recipient.
     */
    fun loadMyMementos() {
        val recipientId = authRepository.getCurrentUserId() ?: return
        viewModelScope.launch {
            _myMementosState.value = UiState.Loading
            val result = mementoRepository.getClaimedMementosByRecipient(recipientId)
            if (result.isSuccess) {
                _myMementosState.value = UiState.Success(result.getOrDefault(emptyList()))
            } else {
                _myMementosState.value = UiState.Error(
                    result.exceptionOrNull()?.message ?: "Failed to load mementos."
                )
            }
        }
    }

    /**
     * Verifies a scanned or typed QR token against Firestore.
     */
    fun verifyMementoToken(token: String, onVerified: (String) -> Unit) {
        val cleanToken = token.trim()
        if (cleanToken.isEmpty()) {
            _verificationState.value = UiState.Error("Invalid memento QR code.")
            return
        }

        viewModelScope.launch {
            _verificationState.value = UiState.Loading
            val result = mementoRepository.verifyMementoByToken(cleanToken)
            if (result.isSuccess) {
                val memento = result.getOrThrow()
                val currentUserId = authRepository.getCurrentUserId()

                // Check claim status: If claimed by another user, show friendly error
                if (memento.status == Constants.STATUS_CLAIMED && memento.recipientId != currentUserId) {
                    _verificationState.value = UiState.Error("This memento has already been claimed.")
                    return@launch
                }

                _verificationState.value = UiState.Success(memento)
                onVerified(memento.id)
            } else {
                _verificationState.value = UiState.Error(
                    result.exceptionOrNull()?.message ?: "Memento not found."
                )
            }
        }
    }

    /**
     * Resets verification state when opening or leaving the scanner screen.
     */
    fun resetVerificationState() {
        _verificationState.value = UiState.Idle
        manualTokenInput.value = ""
    }

    /**
     * Loads a specific memento by its document ID for full viewing.
     */
    fun loadMementoDetail(mementoId: String) {
        viewModelScope.launch {
            _mementoDetailState.value = UiState.Loading
            val result = mementoRepository.getMementoById(mementoId)
            if (result.isSuccess) {
                _mementoDetailState.value = UiState.Success(result.getOrThrow())
            } else {
                _mementoDetailState.value = UiState.Error(
                    result.exceptionOrNull()?.message ?: "Memento not found."
                )
            }
        }
    }

    /**
     * Claims the active memento and links it permanently to the recipient's account.
     */
    fun claimMemento(mementoId: String) {
        val recipientId = authRepository.getCurrentUserId() ?: run {
            _claimState.value = UiState.Error("Recipient session expired.")
            return
        }

        viewModelScope.launch {
            _claimState.value = UiState.Loading
            val result = mementoRepository.claimMemento(mementoId, recipientId)
            if (result.isSuccess) {
                val claimed = result.getOrThrow()
                _claimState.value = UiState.Success(claimed)
                _mementoDetailState.value = UiState.Success(claimed)
                // Refresh recipient's collection
                loadMyMementos()
            } else {
                _claimState.value = UiState.Error(
                    result.exceptionOrNull()?.message ?: "Could not claim memento."
                )
            }
        }
    }

    fun resetClaimState() {
        _claimState.value = UiState.Idle
    }
}
