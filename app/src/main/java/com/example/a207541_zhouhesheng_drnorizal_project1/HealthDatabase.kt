package com.example.a207541_zhouhesheng_drnorizal_project1

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// 1. 数据表 Entity
@Entity(tableName = "health_table")
data class HealthLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val activityName: String,
    val waterAdded: Float,
    val stepsAdded: Int,
    val caloriesBurned: Int
)

// 2. 数据访问接口 DAO
@Dao
interface HealthDao {
    @Query("SELECT * FROM health_table ORDER BY id DESC")
    fun getAllLogs(): Flow<List<HealthLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: HealthLogEntity)

    @Query("DELETE FROM health_table")
    suspend fun clearAllLogs()
}

// 3. 数据库实例
@Database(entities = [HealthLogEntity::class], version = 1, exportSchema = false)
abstract class HealthDatabase : RoomDatabase() {
    abstract fun healthDao(): HealthDao

    companion object {
        @Volatile
        private var INSTANCE: HealthDatabase? = null

        fun getDatabase(context: Context): HealthDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HealthDatabase::class.java,
                    "health_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}