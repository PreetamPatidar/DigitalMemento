package com.example.digitalmemento.data.repository

import com.example.digitalmemento.data.model.User
import com.example.digitalmemento.utils.Constants
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Handles Firebase Authentication and User profile synchronization with Cloud Firestore.
 */
class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    /**
     * Returns the currently authenticated Firebase user's UID or null.
     */
    fun getCurrentUserId(): String? = auth.currentUser?.uid

    /**
     * Signs out the current user session.
     */
    fun logout() {
        auth.signOut()
    }

    /**
     * Registers a new user with email and password, then creates their profile in Firestore.
     */
    suspend fun register(
        name: String,
        email: String,
        password: String,
        role: String
    ): Result<User> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            val firebaseUser = authResult.user
                ?: return Result.failure(Exception("Registration failed: could not create user."))

            val newUser = User(
                uid = firebaseUser.uid,
                name = name.trim(),
                email = email.trim(),
                role = role.trim()
            )

            // Save user profile to Firestore
            firestore.collection(Constants.COLLECTION_USERS)
                .document(newUser.uid)
                .set(newUser)
                .await()

            Result.success(newUser)
        } catch (e: Exception) {
            Result.failure(mapAuthException(e))
        }
    }

    /**
     * Authenticates existing user and loads their profile from Firestore.
     */
    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val authResult = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val firebaseUser = authResult.user
                ?: return Result.failure(Exception("Authentication failed: user not found."))

            val userSnapshot = firestore.collection(Constants.COLLECTION_USERS)
                .document(firebaseUser.uid)
                .get()
                .await()

            val user = userSnapshot.toObject(User::class.java)
            if (user != null) {
                Result.success(user)
            } else {
                // Fallback if firestore document was not initialized
                val fallbackUser = User(
                    uid = firebaseUser.uid,
                    name = firebaseUser.displayName ?: "User",
                    email = firebaseUser.email ?: email,
                    role = Constants.ROLE_RECIPIENT
                )
                Result.success(fallbackUser)
            }
        } catch (e: Exception) {
            Result.failure(mapAuthException(e))
        }
    }

    /**
     * Fetches user profile by UID from Firestore.
     */
    suspend fun getUserProfile(uid: String): Result<User?> {
        return try {
            val snapshot = firestore.collection(Constants.COLLECTION_USERS)
                .document(uid)
                .get()
                .await()
            Result.success(snapshot.toObject(User::class.java))
        } catch (e: Exception) {
            Result.failure(mapAuthException(e))
        }
    }

    /**
     * Converts raw Firebase exceptions into friendly human-readable messages.
     */
    private fun mapAuthException(e: Exception): Exception {
        val friendlyMessage = when (e) {
            is FirebaseAuthInvalidUserException -> "No account found with this email address."
            is FirebaseAuthInvalidCredentialsException -> "Invalid email or password. Please check your credentials."
            is FirebaseAuthUserCollisionException -> "An account with this email address already exists."
            is FirebaseNetworkException -> "Unable to connect. Please check your internet connection."
            else -> e.localizedMessage ?: "Something went wrong. Please try again."
        }
        return Exception(friendlyMessage, e)
    }
}
