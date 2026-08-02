package com.example.battery

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "battery_logs")
data class BatteryLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessionId: Long, // timestamp of session start
    val timestamp: Long,
    val wattage: Float
)

@Dao
interface BatteryDao {
    @Insert
    suspend fun insert(log: BatteryLog)

    @Query("SELECT * FROM battery_logs WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun getLogsForSession(sessionId: Long): Flow<List<BatteryLog>>

    @Query("SELECT DISTINCT sessionId FROM battery_logs ORDER BY sessionId DESC")
    fun getAllSessions(): Flow<List<Long>>

    @Query("DELETE FROM battery_logs WHERE sessionId = :sessionId")
    suspend fun deleteSession(sessionId: Long)
}

@Database(entities = [BatteryLog::class], version = 1, exportSchema = false)
abstract class BatteryDatabase : RoomDatabase() {
    abstract fun batteryDao(): BatteryDao

    companion object {
        @Volatile
        private var INSTANCE: BatteryDatabase? = null

        fun getDatabase(context: Context): BatteryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BatteryDatabase::class.java,
                    "battery_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
