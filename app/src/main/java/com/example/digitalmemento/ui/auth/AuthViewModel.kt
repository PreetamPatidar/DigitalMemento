package com.example.digitalmemento.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.digitalmemento.data.model.User
import com.example.digitalmemento.data.repository.AuthRepository
import com.example.digitalmemento.utils.Constants
import com.example.digitalmemento.utils.UiState
import com.example.digitalmemento.utils.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel managing authentication state, input validation, and user role routing.
 */
class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    // Authentication result state
    private val _authState = MutableStateFlow<UiState<User>>(UiState.Idle)
    val authState: StateFlow<UiState<User>> = _authState.asStateFlow()

    // Splash auto-login state
    private val _splashState = MutableStateFlow<UiState<User?>>(UiState.Loading)
    val splashState: StateFlow<UiState<User?>> = _splashState.asStateFlow()

    // Login Form State
    var loginEmail = MutableStateFlow("")
    var loginPassword = MutableStateFlow("")
    var loginEmailError = MutableStateFlow<String?>(null)
    var loginPasswordError = MutableStateFlow<String?>(null)

    // Register Form State
    var registerName = MutableStateFlow("")
    var registerEmail = MutableStateFlow("")
    var registerPassword = MutableStateFlow("")
    var registerRole = MutableStateFlow(Constants.ROLE_RECIPIENT) // Default role
    var registerNameError = MutableStateFlow<String?>(null)
    var registerEmailError = MutableStateFlow<String?>(null)
    var registerPasswordError = MutableStateFlow<String?>(null)

    init {
        checkCurrentAuthSession()
    }

    /**
     * Checks if a Firebase session is already active and resolves their role.
     */
    fun checkCurrentAuthSession() {
        viewModelScope.launch {
            _splashState.value = UiState.Loading
            val currentUid = authRepository.getCurrentUserId()
            if (currentUid == null) {
                _splashState.value = UiState.Success(null)
            } else {
                val profileResult = authRepository.getUserProfile(currentUid)
                if (profileResult.isSuccess && profileResult.getOrNull() != null) {
                    _splashState.value = UiState.Success(profileResult.getOrNull())
                } else {
                    // Fallback session without Firestore record
                    _splashState.value = UiState.Success(null)
                }
            }
        }
    }

    /**
     * Executes login after validating email and password.
     */
    fun login() {
        val email = loginEmail.value.trim()
        val password = loginPassword.value

        val emailErr = Validators.validateEmail(email)
        val passErr = Validators.validatePassword(password)

        loginEmailError.value = emailErr
        loginPasswordError.value = passErr

        if (emailErr != null || passErr != null) {
            return
        }

        viewModelScope.launch {
            _authState.value = UiState.Loading
            val result = authRepository.login(email, password)
            if (result.isSuccess) {
                _authState.value = UiState.Success(result.getOrThrow())
            } else {
                _authState.value = UiState.Error(
                    result.exceptionOrNull()?.message ?: "Login failed. Please check credentials."
                )
            }
        }
    }

    /**
     * Executes registration after validating all fields.
     */
    fun register() {
        val name = registerName.value.trim()
        val email = registerEmail.value.trim()
        val password = registerPassword.value
        val role = registerRole.value

        val nameErr = Validators.validateName(name)
        val emailErr = Validators.validateEmail(email)
        val passErr = Validators.validatePassword(password)

        registerNameError.value = nameErr
        registerEmailError.value = emailErr
        registerPasswordError.value = passErr

        if (nameErr != null || emailErr != null || passErr != null) {
            return
        }

        viewModelScope.launch {
            _authState.value = UiState.Loading
            val result = authRepository.register(name, email, password, role)
            if (result.isSuccess) {
                _authState.value = UiState.Success(result.getOrThrow())
            } else {
                _authState.value = UiState.Error(
                    result.exceptionOrNull()?.message ?: "Registration failed."
                )
            }
        }
    }

    /**
     * Resets auth submission state so screens don't trigger repeated navigation.
     */
    fun resetAuthState() {
        _authState.value = UiState.Idle
    }

    /**
     * Logs out the user and clears state.
     */
    fun logout() {
        authRepository.logout()
        _authState.value = UiState.Idle
        _splashState.value = UiState.Success(null)
    }
}
