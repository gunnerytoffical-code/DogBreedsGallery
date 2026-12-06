package com.example.dogbreedsgallery.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [FavoriteBreedEntity::class],
    version = 1,
    exportSchema = false
)
abstract class DogBreedsDatabase : RoomDatabase() {

    abstract fun favoriteBreedDao(): FavoriteBreedDao

    companion object {
        @Volatile
        private var instance: DogBreedsDatabase? = null

        fun getDatabase(context: Context): DogBreedsDatabase {
            return instance ?: synchronized(this) {
                val database = Room.databaseBuilder(
                    context.applicationContext,
                    DogBreedsDatabase::class.java,
                    "dog_breeds_database"
                ).build()

                instance = database
                database
            }
        }
    }
}