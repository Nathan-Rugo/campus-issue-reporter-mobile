package com.project.campusissuereporter.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.project.campusissuereporter.domain.model.Issue
import com.project.campusissuereporter.domain.model.IssueStatus

@Entity(tableName = "issues")
data class IssueEntity(
    @PrimaryKey
    val id: String,
    val issueTitle: String,
    val issueLocation: String,
    val issueCategory: String,
    val issueDescription: String,
    val issueImage: String,
    val issueStatus: String,
    val reporterId: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val upvotes: Int,
    val isAnonymous: Boolean
)

fun IssueEntity.toDomain(): Issue {
    return Issue(
        id = this.id,
        issueTitle = this.issueTitle,
        issueLocation = this.issueLocation,
        issueCategory = this.issueCategory,
        issueDescription = this.issueDescription,
        issueImage = this.issueImage,
        issueStatus = try {
            IssueStatus.valueOf(this.issueStatus)
        } catch (e: Exception) {
            IssueStatus.PENDING
        },
        reporterId = this.reporterId,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
        upvotes = this.upvotes,
        isAnonymous = this.isAnonymous
    )
}

fun Issue.toEntity(): IssueEntity {
    return IssueEntity(
        id = this.id,
        issueTitle = this.issueTitle,
        issueLocation = this.issueLocation,
        issueCategory = this.issueCategory,
        issueDescription = this.issueDescription,
        issueImage = this.issueImage,
        issueStatus = this.issueStatus.name,
        reporterId = this.reporterId,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
        upvotes = this.upvotes,
        isAnonymous = this.isAnonymous
    )
}