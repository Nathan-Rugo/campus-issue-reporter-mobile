package com.project.campusissuereporter.data.manager

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

/**
 * Manages profile picture uploads to Firebase Storage
 */
class ProfilePictureManager {
    private val storage = FirebaseStorage.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    /**
     * Upload profile picture to Firebase Storage
     * @param imageUri The URI of the image to upload
     * @return The download URL of the uploaded image, or null if failed
     */
    suspend fun uploadProfilePicture(imageUri: Uri): Result<String> {
        return try {
            val userId = auth.currentUser?.uid ?: return Result.failure(Exception("User not logged in"))
            
            // Create a reference to the profile picture location
            // Path matches Firebase Storage rules: /profileImages/{userId}/{imageName}
            val storageRef = storage.reference
            val profilePicRef = storageRef.child("profileImages/$userId/profile.jpg")
            
            // Upload the file
            profilePicRef.putFile(imageUri).await()
            
            // Get the download URL
            val downloadUrl = profilePicRef.downloadUrl.await()
            
            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get the profile picture URL for the current user
     * @return The download URL of the profile picture, or null if it doesn't exist
     */
    suspend fun getProfilePictureUrl(): String? {
        return try {
            val userId = auth.currentUser?.uid ?: return null
            val storageRef = storage.reference
            val profilePicRef = storageRef.child("profileImages/$userId/profile.jpg")
            
            profilePicRef.downloadUrl.await().toString()
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Delete the profile picture for the current user
     */
    suspend fun deleteProfilePicture(): Result<Unit> {
        return try {
            val userId = auth.currentUser?.uid ?: return Result.failure(Exception("User not logged in"))
            val storageRef = storage.reference
            val profilePicRef = storageRef.child("profileImages/$userId/profile.jpg")
            
            profilePicRef.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
