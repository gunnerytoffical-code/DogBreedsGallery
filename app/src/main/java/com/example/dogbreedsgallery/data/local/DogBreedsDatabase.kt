package com.example.dogbreedsgallery.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        FavoriteBreedEntity::class,
        CachedBreedEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class DogBreedsDatabase : RoomDatabase() {

    abstract fun favoriteBreedDao(): FavoriteBreedDao

    abstract fun cachedBreedDao(): CachedBreedDao

    companion object {
        @Volatile
        private var instance: DogBreedsDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cached_breeds` (
                        `id` INTEGER NOT NULL,
                        `name` TEXT NOT NULL,
                        `temperament` TEXT,
                        `lifeSpan` TEXT,
                        `origin` TEXT,
                        `bredFor` TEXT,
                        `imageUrl` TEXT,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getDatabase(context: Context): DogBreedsDatabase {
            return instance ?: synchronized(this) {
                val database = Room.databaseBuilder(
                    context.applicationContext,
                    DogBreedsDatabase::class.java,
                    "dog_breeds_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()

                instance = database
                database
            }
        }
    }
}