package com.project.campusissuereporter.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.project.campusissuereporter.data.local.dao.IssueDao
import com.project.campusissuereporter.data.local.entity.toDomain
import com.project.campusissuereporter.data.local.entity.toEntity
import com.project.campusissuereporter.domain.model.Issue
import com.project.campusissuereporter.domain.repository.IssueRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class IssueRepositoryImpl(
    private val issueDao: IssueDao,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : IssueRepository {

    private val issuesCollection = firestore.collection("issues")

    // The WRITE operation
    override suspend fun insertIssue(issue: Issue): Result<Unit> {
        return try {
            val user = auth.currentUser ?: return Result.failure(Exception("User not logged in"))

            // Create a new document in Firestore to get a unique ID
            val document = issuesCollection.document()

            // Create a final issue object with the generated ID and user's info
            val finalIssue = issue.copy(
                id = document.id, // Using Firestore's generated ID
                reporterId = user.uid,
            )

            // 1. Write to Firestore first (the master source)
            document.set(finalIssue).await()

            // 2. If successful, write to the local Room database (the cache)
            issueDao.insertIssue(finalIssue.toEntity())

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // The READ operation
    override fun getAllIssues(): Flow<List<Issue>> {
        // For now, we'll just read from the local database.
        // We'll add the Firestore real-time sync later.
        return issueDao.getAllIssues().map { entityList ->
            entityList.map { it.toDomain() }
        }
    }

    // ... implement other functions like getIssuesForUser later
    override fun getIssuesForUser(userId: String): Flow<List<Issue>> {
        return issueDao.getIssuesForUser(userId).map { entityList ->
            entityList.map { it.toDomain() }
        }
    }

    override suspend fun getIssueById(id: String): Issue? {
        return issueDao.getIssueById(id)?.toDomain()
    }

    override suspend fun deleteIssue(issue: Issue): Result<Unit> {
        return try {
            // Delete from Firestore
            issuesCollection.document(issue.id).delete().await()
            
            // Delete from local cache
            issueDao.deleteIssue(issue.toEntity())
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun updateIssue(issue: Issue): Result<Unit> {
        return try {
            // Update in Firestore
            issuesCollection.document(issue.id).set(issue).await()
            
            // Update local cache
            issueDao.insertIssue(issue.toEntity())
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
