package com.project.campusissuereporter.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(
    tableName = "issues",
    foreignKeys = [ForeignKey(
        entity = User::class,
        parentColumns = ["id"],
        childColumns = ["reporterId"],
        onDelete = ForeignKey.CASCADE
    )]
    )
data class Issue(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,

    val issueTitle: String,
    val issueLocation: String,
    val issueCategory: String,
    val issueDescription: String,
    val issueImage: String,
    val issueStatus: String,
    val reporterId: String,
    val createdAt: Long= System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val upvotes: Int
)

enum class IssueStatus(val display: String) {
    REPORTED("Reported"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved")
}
