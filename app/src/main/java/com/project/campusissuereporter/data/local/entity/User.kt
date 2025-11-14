package com.project.campusissuereporter.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.project.campusissuereporter.domain.model.User

/**
 * Room entity for User
 * This is the database representation
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val username: String,
    val email: String,
    val profileImageUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Mapper: Entity to Domain
 */
fun UserEntity.toDomain(): User {
    return User(
        id = this.id,
        username = this.username,
        email = this.email,
        profileImageUrl = this.profileImageUrl,
        createdAt = this.createdAt
    )
}

/**
 * Mapper: Domain to Entity
 */
fun User.toEntity(): UserEntity {
    return UserEntity(
        id = this.id,
        username = this.username,
        email = this.email,
        profileImageUrl = this.profileImageUrl,
        createdAt = this.createdAt
    )
}
