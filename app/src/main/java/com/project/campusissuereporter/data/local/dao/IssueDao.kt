package com.project.campusissuereporter.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.project.campusissuereporter.data.local.entity.IssueEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IssueDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIssue(issue: IssueEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(issue: List<IssueEntity>)

    @Delete
    suspend fun deleteIssue(issue: IssueEntity)

    @Query("SELECT * FROM issues ORDER BY createdAt DESC")
    fun getAllIssues(): Flow<List<IssueEntity>>

    @Query("SELECT * FROM issues WHERE reporterId= :userId ORDER BY createdAt DESC")
    fun getIssuesByReporter(userId: String): Flow<List<IssueEntity>>

    @Query("SELECT * FROM issues WHERE id = :issueId LIMIT 1")
    suspend fun getIssueById(issueId: String): IssueEntity?
    
    @Query("SELECT * FROM issues WHERE reporterId = :userId ORDER BY createdAt DESC")
    fun getIssuesForUser(userId: String): Flow<List<IssueEntity>>
}