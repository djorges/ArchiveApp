package com.example.csvimport.data.repository

import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.FacebookAuthProvider
import kotlinx.coroutines.CancellationException
import com.example.csvimport.domain.UiState
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.tasks.await
import org.koin.core.annotation.Singleton


@Singleton(binds = [AuthRepository::class])
class AuthRepositoryImpl(
    private val firebaseAuth: FirebaseAuth
) : AuthRepository {

    override fun currentUserId(): String? =
        firebaseAuth.currentUser?.uid

    override suspend fun login(
        email: String,
        password: String
    ): UiState<FirebaseUser> = executeAuth {
        firebaseAuth
            .signInWithEmailAndPassword(email.trim(), password)
            .await()
            .user
    }

    override suspend fun signup(
        name: String,
        email: String,
        password: String
    ): UiState<FirebaseUser> = executeAuth {
        val user = firebaseAuth
            .createUserWithEmailAndPassword(email.trim(), password)
            .await()
            .user
            ?: error("Firebase user is null")

        user.updateProfile(
            userProfileChangeRequest {
                displayName = name.trim()
            }
        ).await()

        user
    }

    override suspend fun loginWithGoogle(
        idToken: String
    ): UiState<FirebaseUser> = executeAuth {

        require(idToken.isNotBlank()) {
            "Google ID token is empty"
        }

        val credential = GoogleAuthProvider
            .getCredential(idToken, null)

        firebaseAuth
            .signInWithCredential(credential)
            .await()
            .user
    }

    override suspend fun loginWithFacebook(
        accessToken: String
    ): UiState<FirebaseUser> = executeAuth {

        require(accessToken.isNotBlank()) {
            "Facebook access token is empty"
        }

        val credential = FacebookAuthProvider
            .getCredential(accessToken)

        firebaseAuth
            .signInWithCredential(credential)
            .await()
            .user
    }

    override suspend fun forgotPassword(
        email: String
    ): UiState<String> = try {

        require(email.isNotBlank()) {
            "Email cannot be empty"
        }

        firebaseAuth.sendPasswordResetEmail(email.trim()).await()

        UiState.Success("Password reset email sent")

    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        UiState.Failure(
            e.message ?: "Error al cambiar contraseña"
        )
    }

    override fun logout() {
        firebaseAuth.signOut()
    }

    private suspend fun executeAuth(
        action: suspend () -> FirebaseUser?
    ): UiState<FirebaseUser> = try {

        val user = action()
            ?: error("Firebase user is null")

        UiState.Success(user)

    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        UiState.Failure(
            e.message ?: "Error al autenticar"
        )
    }
}
