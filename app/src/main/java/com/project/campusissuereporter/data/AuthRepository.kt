package com.project.campusissuereporter.data

import java.security.MessageDigest

class AuthRepository(private val userDao: UserDao) {
    
    // Hash password using SHA-256
    private fun hashPassword(password: String): String {
        val bytes = password.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }
    
    // Sign up a new user
    suspend fun signUp(username: String, email: String, password: String): AuthResult {
        // Check if email already exists
        val existingUserByEmail = userDao.getUserByEmail(email)
        if (existingUserByEmail != null) {
            return AuthResult.Error("Email already registered")
        }
        
        // Check if username already exists
        val existingUserByUsername = userDao.getUserByUsername(username)
        if (existingUserByUsername != null) {
            return AuthResult.Error("Username already taken")
        }
        
        // Validate inputs
        if (username.isBlank() || username.length < 3) {
            return AuthResult.Error("Username must be at least 3 characters")
        }
        
        if (!isValidEmail(email)) {
            return AuthResult.Error("Invalid email format")
        }
        
        if (password.length < 6) {
            return AuthResult.Error("Password must be at least 6 characters")
        }
        
        // Create and insert user
        val user = User(
            username = username,
            email = email,
            passwordHash = hashPassword(password)
        )
        
        return try {
            val userId = userDao.insertUser(user)
            val newUser = userDao.getUserById(userId.toInt())
            AuthResult.Success(newUser!!)
        } catch (e: Exception) {
            AuthResult.Error("Failed to create account: ${e.message}")
        }
    }
    
    // Login user
    suspend fun login(email: String, password: String): AuthResult {
        if (email.isBlank() || password.isBlank()) {
            return AuthResult.Error("Email and password are required")
        }
        
        val user = userDao.getUserByEmail(email)
            ?: return AuthResult.Error("Invalid email or password")
        
        val passwordHash = hashPassword(password)
        if (user.passwordHash != passwordHash) {
            return AuthResult.Error("Invalid email or password")
        }
        
        return AuthResult.Success(user)
    }
    
    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}

sealed class AuthResult {
    data class Success(val user: User) : AuthResult()
    data class Error(val message: String) : AuthResult()
}
