package com.example.csvimport.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.csvimport.data.repository.AuthRepository
import com.example.csvimport.data.repository.UserRepository
import com.example.csvimport.domain.UiState
import com.example.csvimport.domain.User
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel
import kotlin.String


@KoinViewModel
class MainViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {
private val _formState = MutableStateFlow(AuthFormState())
    val formState: StateFlow<AuthFormState> = _formState.asStateFlow()

    private val _forgotPasswordState =
        MutableStateFlow<UiState<String>>(UiState.Initial)
    val forgotPasswordState = _forgotPasswordState.asStateFlow()

    private val _signupState =
        MutableStateFlow<UiState<FirebaseUser>>(UiState.Initial)
    val signupState = _signupState.asStateFlow()

    private val _loginState =
        MutableStateFlow<UiState<FirebaseUser>>(UiState.Initial)
    val loginState = _loginState.asStateFlow()

    // Actualización del formulario

    fun onNameChange(value: String) {
        _formState.update {
            it.copy(name = value, nameError = null)
        }
    }

    fun onEmailChange(value: String) {
        _formState.update {
            it.copy(email = value, emailError = null)
        }
    }

    fun onPasswordChange(value: String) {
        _formState.update {
            it.copy(password = value, passwordError = null)
        }
    }

    fun onConfirmPasswordChange(value: String) {
        _formState.update {
            it.copy(confirmPassword = value)
        }
    }

    fun togglePasswordVisibility() {
        _formState.update {
            it.copy(isPasswordVisible = !it.isPasswordVisible)
        }
    }

    fun resetForm() {
        _formState.value = AuthFormState()
    }

    // Registro
    fun signupUser() {
        val currentName = _name.value.trim()
        val currentEmail = _email.value.trim()
        val currentPassword = _password.value

        if (!validateSignUp(currentName, currentEmail, currentPassword)) {
            return
        }

        viewModelScope.launch {
            _signupState.value = UiState.Loading

            try {
                val result = authRepository.signup(
                    currentName,
                    currentEmail,
                    currentPassword
                )

                if (result is UiState.Success) {
                    userRepository.createUser(
                        User(
                            uid = result.data.uid,
                            name = currentName,
                            role = "USER"
                        )
                    )
                }

                _signupState.value = result

            } catch (e: Exception) {
                // Adaptar al tipo de error de tu UiState
                _signupState.value = UiState.Failure(
                    e.message ?: "Error al registrarse"
                )
            }
        }
    }

    // Login
    fun loginUser() {
        val currentEmail = _email.value.trim()
        val currentPassword = _password.value

        if (!validateLogin(currentEmail, currentPassword)) {
            return
        }

        viewModelScope.launch {
            _loginState.value = UiState.Loading

            try {
                _loginState.value = authRepository.login(
                    currentEmail,
                    currentPassword
                )

            } catch (e: Exception) {
                _loginState.value = UiState.Failure(
                    e.message ?: "Error al iniciar sesión"
                )
            }
        }
    }

    // Validaciones
    private fun validateSignUp(
        name: String,
        email: String,
        password: String
    ): Boolean {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _signupState.value = UiState.Failure(
                "Todos los campos son obligatorios"
            )
            return false
        }

        return true
    }

    private fun validateLogin(
        email: String,
        password: String
    ): Boolean {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = UiState.Failure(
                "Email y contraseña son obligatorios"
            )
            return false
        }
        return true
    }

    fun forgotPassword() {
        viewModelScope.launch {
            _forgotPasswordState.value = UiState.Loading

            val currentEmail = _email.value

            if (currentEmail.isNotEmpty()) {
                val result = authRepository.forgotPassword(currentEmail)

                _forgotPasswordState.value = result
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }

    fun loginWithGoogle(idToken: String) {
        authenticate {
            authRepository.loginWithGoogle(idToken)
        }
    }

    fun loginWithFacebook(accessToken: String) {
        authenticate {
            authRepository.loginWithFacebook(accessToken)
        }
    }

    fun login(email: String, password: String) {
        authenticate {
            authRepository.login(email, password)
        }
    }

    fun signup(name: String, email: String, password: String) {
        authenticate {
            authRepository.signup(name, email, password)
        }
    }

    fun logout() {
        authRepository.logout()
        _authState.value = UiState.Initial
    }

    private fun authenticate(
        action: suspend () -> UiState<FirebaseUser>
    ) {
        viewModelScope.launch {
            _authState.value = UiState.Loading

            _authState.value = action()
        }
    }

   
    fun loginWithGoogle(idToken: String) {
        authenticate {
            authRepository.loginWithGoogle(idToken)
        }
    }

    fun loginWithFacebook(accessToken: String) {
        authenticate {
            authRepository.loginWithFacebook(accessToken)
        }
    }


    private fun authenticate(
        action: suspend () -> UiState<FirebaseUser>
    ) {
        viewModelScope.launch {
            _authState.value = UiState.Loading

            _authState.value = action()
        }
    }
}
