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

    // Validaciones

    private fun validateSignUp(): Boolean {
        val form = _formState.value

        val nameError = if (form.name.isBlank()) {
            "El nombre es obligatorio"
        } else null

        val emailError = if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(form.email.trim()).matches()
        ) {
            "Email inválido"
        } else null

        val passwordError = when {
            form.password.length < 8 ->
                "La contraseña debe tener al menos 8 caracteres"

            form.password != form.confirmPassword ->
                "Las contraseñas no coinciden"

            else -> null
        }

        _formState.update {
            it.copy(
                nameError = nameError,
                emailError = emailError,
                passwordError = passwordError
            )
        }

        return nameError == null &&
                emailError == null &&
                passwordError == null
    }

    private fun validateLogin(): Boolean {
        val form = _formState.value

        val emailError = if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(form.email.trim()).matches()
        ) {
            "Email inválido"
        } else null

        val passwordError = if (form.password.isBlank()) {
            "La contraseña es obligatoria"
        } else null

        _formState.update {
            it.copy(
                emailError = emailError,
                passwordError = passwordError
            )
        }

        return emailError == null && passwordError == null
    }

    // Registro

    fun signupUser() {
        if (!validateSignUp()) return

        val form = _formState.value

        viewModelScope.launch {
            _signupState.value = UiState.Loading

            try {
                val result = authRepository.signup(
                    name = form.name.trim(),
                    email = form.email.trim(),
                    password = form.password
                )

                if (result is UiState.Success) {
                    userRepository.createUser(
                        User(
                            uid = result.data.uid,
                            name = form.name.trim(),
                            role = "USER"
                        )
                    )
                }

                _signupState.value = result

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _signupState.value = UiState.Failure(
                    e.message ?: "Error al registrarse"
                )
            }
        }
    }

    // Login

    fun loginUser() {
        if (!validateLogin()) return

        val form = _formState.value

        viewModelScope.launch {
            _loginState.value = UiState.Loading

            try {
                _loginState.value = authRepository.login(
                    email = form.email.trim(),
                    password = form.password
                )

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _loginState.value = UiState.Failure(
                    e.message ?: "Error al iniciar sesión"
                )
            }
        }
    }

    // Recuperación de contraseña

    fun forgotPassword() {
        val email = _formState.value.email.trim()

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email).matches()
        ) {
            _formState.update {
                it.copy(emailError = "Email inválido")
            }
            return
        }

        viewModelScope.launch {
            _forgotPasswordState.value = UiState.Loading

            _forgotPasswordState.value =
                authRepository.forgotPassword(email)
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
}
