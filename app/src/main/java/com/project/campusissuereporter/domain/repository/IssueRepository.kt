package com.project.campusissuereporter.domain.repository

import com.project.campusissuereporter.domain.model.Issue
import kotlinx.coroutines.flow.Flow

interface IssueRepository {
    /**
     * Get all issues
     */
    fun getAllIssues(): Flow<List<Issue>>
    
    /**
     * Get issues for a specific user
     */
    fun getIssuesForUser(userId: String): Flow<List<Issue>>
    
    /**
     * Insert a new issue
     */
    suspend fun insertIssue(issue: Issue): Result<Unit>
    
    /**
     * Delete an issue
     */
    suspend fun deleteIssue(issue: Issue): Result<Unit>
    
    /**
     * Update an issue
     */
    suspend fun updateIssue(issue: Issue): Result<Unit>

    suspend fun getIssueById(issueId: String): Flow<Issue?>

    suspend fun toggleUpvote(issueId: String, userId: String): Result<Unit>
}
