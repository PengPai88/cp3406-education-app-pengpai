package au.edu.jcu.assessment.quizapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    @Insert
    suspend fun insertResult(result: ResultEntity): Long

    @Query("SELECT * FROM quiz_results ORDER BY timestamp DESC")
    fun observeResults(): Flow<List<ResultEntity>>

    @Query("SELECT * FROM quiz_results ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastResult(): ResultEntity?

    @Query("SELECT value FROM settings WHERE key = :key")
    suspend fun getSetting(key: String): String?

    @Upsert
    suspend fun upsertSetting(setting: SettingEntity)
}
