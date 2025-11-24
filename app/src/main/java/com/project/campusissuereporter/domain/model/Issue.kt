package com.project.campusissuereporter.domain.model

data class Issue(
    val id: String,
    val issueTitle: String,
    val issueLocation: String,
    val issueCategory: String,
    val issueDescription: String,
    val issueImage: String,
    val issueStatus: IssueStatus,
    val reporterId: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val upvotes: Int,
    val isAnonymous: Boolean
)

enum class IssueStatus(val displayName: String) {
    PENDING("Pending"),
    REPORTED("Reported"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved")
}
