package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ChannelProgramEntity
import com.example.data.model.ContentEntity
import com.example.data.model.EpisodeEntity
import com.example.data.model.RecentSearchEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.WatchStateEntity

@Database(
    entities = [
        ContentEntity::class,
        EpisodeEntity::class,
        WatchStateEntity::class,
        UserProfileEntity::class,
        RecentSearchEntity::class,
        ChannelProgramEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PopsDatabase : RoomDatabase() {
    abstract fun popsDao(): PopsDao

    companion object {
        @Volatile
        private var INSTANCE: PopsDatabase? = null

        fun getInstance(context: Context): PopsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PopsDatabase::class.java,
                    "pops_entertainment.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
