package com.project.campusissuereporter.domain.model

/**
 * Domain model for User
 * This is the "clean" model used in the app's business logic
 */
data class User(
    val id: String = "",
    val username: String = "",  // <--- Ensure this matches your Firestore field name
    val email: String = "",
    val profileImageUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
