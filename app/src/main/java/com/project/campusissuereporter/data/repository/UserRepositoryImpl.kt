package com.project.campusissuereporter.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.project.campusissuereporter.data.local.dao.UserDao
import com.project.campusissuereporter.data.local.entity.toDomain
import com.project.campusissuereporter.data.local.entity.toEntity
import com.project.campusissuereporter.domain.model.User
import com.project.campusissuereporter.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Implementation of UserRepository
 * Handles data operations for User using Firebase Firestore and Room
 */
class UserRepositoryImpl(
    private val userDao: UserDao,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : UserRepository {

    private val usersCollection = firestore.collection("users")

    override suspend fun getUserById(userId: String): Result<User> {
        return try {
            // Try to get from local cache first
            val localUser = userDao.getUserById(userId)
            if (localUser != null) {
                return Result.success(localUser.toDomain())
            }

            // If not in cache, fetch from Firestore
            val document = usersCollection.document(userId).get().await()
            if (document.exists()) {
                val user = document.toObject(User::class.java)
                if (user != null) {
                    // Save to local cache
                    userDao.insertUser(user.toEntity())
                    Result.success(user)
                } else {
                    Result.failure(Exception("Failed to parse user data"))
                }
            } else {
                Result.failure(Exception("User not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getCurrentUserFlow(userId: String): Flow<User?> {
        return userDao.getUserByIdFlow(userId).map { it?.toDomain() }
    }

    override suspend fun saveUser(user: User): Result<Unit> {
        return try {
            // Save to Firestore
            usersCollection.document(user.id).set(user).await()
            
            // Save to local cache
            userDao.insertUser(user.toEntity())
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateUser(user: User): Result<Unit> {
        return try {
            // Update in Firestore
            usersCollection.document(user.id).set(user).await()
            
            // Update local cache
            userDao.updateUser(user.toEntity())
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteUser(userId: String): Result<Unit> {
        return try {
            // Delete from Firestore
            usersCollection.document(userId).delete().await()
            
            // Delete from local cache
            userDao.deleteUserById(userId)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
