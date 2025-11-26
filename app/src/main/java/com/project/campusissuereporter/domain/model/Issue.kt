package com.project.campusissuereporter.domain.model

/**
 * Issue data class
 * NOTE: Firestore requires a no-argument constructor and mutable properties
 */
data class Issue(
    var id: String = "",
    var issueTitle: String = "",
    var issueLocation: String = "",
    var issueCategory: String = "",
    var issueDescription: String = "",
    var issueImage: String = "",
    var issueStatus: IssueStatus = IssueStatus.PENDING,
    var reporterId: String = "",
    var createdAt: Long = System.currentTimeMillis(),
    var updatedAt: Long = System.currentTimeMillis(),
    var upvotes: Int = 0,
    val votedBy: List<String> = emptyList(),
    var isAnonymous: Boolean = false
) {
    // No-argument constructor for Firestore
    constructor() : this(
        id = "",
        issueTitle = "",
        issueLocation = "",
        issueCategory = "",
        issueDescription = "",
        issueImage = "",
        issueStatus = IssueStatus.PENDING,
        reporterId = "",
        createdAt = System.currentTimeMillis(),
        updatedAt = System.currentTimeMillis(),
        upvotes = 0,
        isAnonymous = false
    )
}

enum class IssueStatus(val displayName: String) {
    PENDING("Pending"),
    REPORTED("Reported"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved")
}
