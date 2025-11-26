package com.project.campusissuereporter.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.project.campusissuereporter.data.local.dao.IssueDao
import com.project.campusissuereporter.data.local.entity.toDomain
import com.project.campusissuereporter.data.local.entity.toEntity
import com.project.campusissuereporter.domain.model.Issue
import com.project.campusissuereporter.domain.repository.IssueRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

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

    // The READ operation - Fetch from Firestore with real-time updates
    override fun getAllIssues(): Flow<List<Issue>> {
        return kotlinx.coroutines.flow.callbackFlow {
            android.util.Log.d("IssueRepository", "Setting up Firestore listener for all issues")
            
            val listenerRegistration = issuesCollection.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("IssueRepository", "Error listening to Firestore: ${error.message}", error)
                    close(error)
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    android.util.Log.d("IssueRepository", "Received ${snapshot.documents.size} documents from Firestore")
                    
                    val issues = snapshot.documents.mapNotNull { doc ->
                        try {
                            val issue = doc.toObject(Issue::class.java)
                            android.util.Log.d("IssueRepository", "Parsed issue: ${issue?.id} - ${issue?.issueTitle}")
                            issue
                        } catch (e: Exception) {
                            android.util.Log.e("IssueRepository", "Error parsing document ${doc.id}: ${e.message}", e)
                            null
                        }
                    }
                    
                    android.util.Log.d("IssueRepository", "Successfully parsed ${issues.size} issues")
                    
                    // Cache to local database
                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                        try {
                            issues.forEach { issue ->
                                issueDao.insertIssue(issue.toEntity())
                            }
                            android.util.Log.d("IssueRepository", "Cached ${issues.size} issues to local database")
                        } catch (e: Exception) {
                            android.util.Log.e("IssueRepository", "Error caching issues: ${e.message}", e)
                        }
                    }
                    
                    trySend(issues)
                }
            }
            
            awaitClose { 
                android.util.Log.d("IssueRepository", "Removing Firestore listener")
                listenerRegistration.remove() 
            }
        }
    }

    // Get issues for a specific user - Fetch from Firestore with real-time updates
    override fun getIssuesForUser(userId: String): Flow<List<Issue>> {
        return kotlinx.coroutines.flow.callbackFlow {
            val listenerRegistration = issuesCollection
                .whereEqualTo("reporterId", userId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    
                    if (snapshot != null) {
                        val issues = snapshot.documents.mapNotNull { doc ->
                            try {
                                doc.toObject(Issue::class.java)
                            } catch (e: Exception) {
                                null
                            }
                        }
                        
                        // Cache to local database
                        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                            try {
                                issues.forEach { issue ->
                                    issueDao.insertIssue(issue.toEntity())
                                }
                            } catch (e: Exception) {
                                // Ignore cache errors
                            }
                        }
                        
                        trySend(issues)
                    }
                }
            
            awaitClose { listenerRegistration.remove() }
        }
    }

    // Get issue by ID - Fetch from Firestore first
    override suspend fun getIssueById(issueId: String): Flow<Issue?> = callbackFlow {
        val listener = firestore.collection("issues").document(issueId)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && snapshot.exists()) {
                    // This relies on the Issue.kt having default values
                    val issue = snapshot.toObject(Issue::class.java)
                    trySend(issue)
                } else {
                    trySend(null)
                }
            }
        awaitClose { listener.remove() }
    }

    override suspend fun toggleUpvote(issueId: String, userId: String): Result<Unit> {
        return try {
            val issueRef = firestore.collection("issues").document(issueId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(issueRef)

                @Suppress("UNCHECKED_CAST")
                val votedBy = snapshot.get("votedBy") as? List<String> ?: emptyList()
                val currentUpvotes = snapshot.getLong("upvotes") ?: 0

                if (votedBy.contains(userId)) {
                    // User already voted -> Remove vote (Toggle OFF)
                    transaction.update(issueRef, "votedBy", com.google.firebase.firestore.FieldValue.arrayRemove(userId))
                    transaction.update(issueRef, "upvotes", currentUpvotes - 1)
                } else {
                    // User hasn't voted -> Add vote (Toggle ON)
                    transaction.update(issueRef, "votedBy", com.google.firebase.firestore.FieldValue.arrayUnion(userId))
                    transaction.update(issueRef, "upvotes", currentUpvotes + 1)
                }
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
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
