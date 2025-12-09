package com.example.gestordetarefasandroid

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidade que representa uma entrada de log na base de dados.
 */
@Entity(tableName = "logs")
data class LogEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)