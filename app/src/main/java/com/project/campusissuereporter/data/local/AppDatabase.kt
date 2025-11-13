package com.project.campusissuereporter.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.project.campusissuereporter.data.local.dao.IssueDao
import com.project.campusissuereporter.data.local.dao.UserDao
import com.project.campusissuereporter.data.local.entity.IssueEntity
import com.project.campusissuereporter.data.local.entity.UserEntity

@Database(entities = [IssueEntity::class, UserEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase: RoomDatabase() {
    abstract fun issueDao(): IssueDao
    abstract fun userDao(): UserDao

    companion object{
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase{
            return INSTANCE ?: synchronized(this){
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "campus_issue_reporter_db"
                )
                    .fallbackToDestructiveMigration(false)
                    .build()
                    INSTANCE = instance
                    instance
            }
        }
    }
}