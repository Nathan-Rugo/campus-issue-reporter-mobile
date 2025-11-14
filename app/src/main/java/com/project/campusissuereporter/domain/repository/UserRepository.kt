package com.project.campusissuereporter.domain.repository

import com.project.campusissuereporter.domain.model.User
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for User operations
 * Defines the contract for data operations
 */
interface UserRepository {
    /**
     * Get user by ID
     */
    suspend fun getUserById(userId: String): Result<User>
    
    /**
     * Get current user as Flow for reactive updates
     */
    fun getCurrentUserFlow(userId: String): Flow<User?>
    
    /**
     * Save user to local cache
     */
    suspend fun saveUser(user: User): Result<Unit>
    
    /**
     * Update user profile
     */
    suspend fun updateUser(user: User): Result<Unit>
    
    /**
     * Delete user from local cache
     */
    suspend fun deleteUser(userId: String): Result<Unit>
}
