package com.project.campusissuereporter.data.repository

import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.project.campusissuereporter.data.model.AuthResult
import com.project.campusissuereporter.data.model.User
import kotlinx.coroutines.tasks.await

@Suppress("DEPRECATION")
class FirebaseAuthRepository {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()


    suspend fun signUp(username: String, email: String, password: String): AuthResult {
        // Validate inputs
        if (username.length < 3) {
            return AuthResult.Error("Username must be at least 3 characters")
        }

        if (!isValidEmail(email)) {
            return AuthResult.Error("Please enter a valid email address")
        }

        if (password.length < 6) {
            return AuthResult.Error("Password must be at least 6 characters")
        }

        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user!!

            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(username)
                .build()
            firebaseUser.updateProfile(profileUpdates).await()

            val user = User(
                id = firebaseUser.uid,
                username = username,
                email = email
            )

            AuthResult.Success(user)
        } catch (e: FirebaseAuthWeakPasswordException) {
            AuthResult.Error("Password is too weak")
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            AuthResult.Error("Invalid email format")
        } catch (e: FirebaseAuthUserCollisionException) {
            AuthResult.Error("An account with this email already exists")
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Sign up failed")
        }
    }

    suspend fun login(email: String, password: String): AuthResult {
        if (email.isBlank() || password.isBlank()) {
            return AuthResult.Error("Email and password cannot be empty")
        }

        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user!!

            val user = User(
                id = firebaseUser.uid,
                username = firebaseUser.displayName ?: "User",
                email = firebaseUser.email ?: email
            )

            AuthResult.Success(user)
        } catch (e: FirebaseAuthInvalidUserException) {
            AuthResult.Error("No account found with this email")
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            AuthResult.Error("Incorrect email or password")
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Login failed")
        }
    }

    /**
     * Sign in with Google
     */
    suspend fun signInWithGoogle(account: GoogleSignInAccount): AuthResult {
        return try {
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val firebaseUser = result.user!!

            val user = User(
                id = firebaseUser.uid,
                username = firebaseUser.displayName ?: "User",
                email = firebaseUser.email ?: ""
            )

            AuthResult.Success(user)
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Google sign-in failed")
        }
    }

    /**
     * Send password reset email
     */
    suspend fun sendPasswordResetEmail(email: String): AuthResult {
        if (!isValidEmail(email)) {
            return AuthResult.Error("Please enter a valid email address")
        }

        return try {
            auth.sendPasswordResetEmail(email).await()
            // Return a dummy user for success case
            AuthResult.Success(User("", "", email))
        } catch (e: FirebaseAuthInvalidUserException) {
            AuthResult.Error("No account found with this email")
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Failed to send reset email")
        }
    }

    /**
     * Check if user is logged in
     */
    fun isUserLoggedIn() = auth.currentUser != null

    /**
     * Get current user
     */
    fun getCurrentUser() = auth.currentUser

    /**
     * Sign out
     */
    fun signOut() {
        auth.signOut()
    }

    /**
     * Check if the current user has admin privileges
     * 
     * @return true if current user's email is in the admin list
     */
    fun isAdminUser(): Boolean {
        val email = auth.currentUser?.email
        return com.project.campusissuereporter.data.AdminConfig.isAdminEmail(email)
    }

    /**
     * Check if a specific email has admin privileges
     * 
     * @param email The email to check
     * @return true if the email is in the admin list
     */
    fun isAdminEmail(email: String?): Boolean {
        return com.project.campusissuereporter.data.AdminConfig.isAdminEmail(email)
    }

    private fun isValidEmail(email: String): Boolean {
        return email.contains("@") && email.contains(".")
    }
}