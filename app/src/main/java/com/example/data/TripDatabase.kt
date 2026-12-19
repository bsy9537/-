package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey val id: String,
    val json: String,
    val sortOrder: Long,
)

@Entity(tableName = "app_meta")
data class AppMetaEntity(
    @PrimaryKey val key: String,
    val value: String,
)

@Dao
interface TripDao {
    @Query("SELECT * FROM trips ORDER BY sortOrder DESC")
    fun observeTrips(): Flow<List<TripEntity>>

    @Query("SELECT * FROM trips ORDER BY sortOrder DESC")
    suspend fun getTripsOnce(): List<TripEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrip(entity: TripEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<TripEntity>)

    @Query("DELETE FROM trips")
    suspend fun clearTrips()

    @Query("DELETE FROM trips WHERE id = :tripId")
    suspend fun deleteTrip(tripId: String)

    @Query("SELECT value FROM app_meta WHERE `key` = :key LIMIT 1")
    fun observeMeta(key: String): Flow<String?>

    @Query("SELECT value FROM app_meta WHERE `key` = :key LIMIT 1")
    suspend fun getMetaOnce(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setMeta(meta: AppMetaEntity)
}

@Database(
    entities = [TripEntity::class, AppMetaEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class TripMateDatabase : RoomDatabase() {
    abstract fun tripDao(): TripDao

    companion object {
        @Volatile
        private var instance: TripMateDatabase? = null

        fun getInstance(context: Context): TripMateDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TripMateDatabase::class.java,
                    "tripmate_local.db",
                ).build().also { instance = it }
            }
        }
    }
}
