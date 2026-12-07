package com.example.data.local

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

@Entity(tableName = "calculation_history")
data class CalculationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val expression: String,
    val result: String,
    val rawResult: String,
    val modeName: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface CalculationHistoryDao {
    @Query("SELECT * FROM calculation_history ORDER BY timestamp DESC LIMIT 200")
    fun observeHistory(): Flow<List<CalculationHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: CalculationHistoryEntity)

    @Query("DELETE FROM calculation_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM calculation_history")
    suspend fun clearAll()
}

@Database(
    entities = [CalculationHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AetherDatabase : RoomDatabase() {
    abstract fun historyDao(): CalculationHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AetherDatabase? = null

        fun getInstance(context: Context): AetherDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AetherDatabase::class.java,
                    "aether_calc.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class HistoryRepository(private val dao: CalculationHistoryDao) {
    val history: Flow<List<CalculationHistoryEntity>> = dao.observeHistory()

    suspend fun saveCalculation(
        expression: String,
        formattedResult: String,
        rawResult: String,
        modeName: String
    ) {
        dao.insert(
            CalculationHistoryEntity(
                expression = expression,
                result = formattedResult,
                rawResult = rawResult,
                modeName = modeName
            )
        )
    }

    suspend fun deleteItem(id: Long) = dao.deleteById(id)

    suspend fun clearAll() = dao.clearAll()
}
