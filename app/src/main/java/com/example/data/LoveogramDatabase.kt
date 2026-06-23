package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        PostEntity::class,
        CommentEntity::class,
        StoryEntity::class,
        ChatEntity::class,
        ChatMessageEntity::class,
        CommunityEntity::class,
        ReportEntity::class,
        UserBehaviorEntity::class,
        RecommendationFeedbackEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class LoveogramDatabase : RoomDatabase() {
    abstract fun dao(): LoveogramDao

    companion object {
        @Volatile
        private var INSTANCE: LoveogramDatabase? = null

        fun getDatabase(context: Context): LoveogramDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LoveogramDatabase::class.java,
                    "loveogram_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
