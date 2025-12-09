package com.example.gestordetarefasandroid

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * DAO para a entidade LogEntry.
 */
@Dao
interface LogDao {

    @Insert
    suspend fun insertLog(log: LogEntry)

    @Query("SELECT * FROM logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<LogEntry>>
}