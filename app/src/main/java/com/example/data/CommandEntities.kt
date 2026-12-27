package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Stores user-created commands, edits overriding base commands from comandos.json,
 * and soft-delete tombstones so deleted base commands stay removed after restarts.
 */
@Entity(tableName = "user_commands")
data class UserCommandEntity(
    @PrimaryKey val commandKey: String,
    val cmd: String,
    val desc: String,
    val cat: String,
    val sub: String,
    val objetivosCsv: String,
    val uso: String,
    val passosJoined: String,
    val exemplo: String,
    val prompt: String,
    val dif: String,
    val isCombo: Boolean,
    val isCustom: Boolean,
    val isDeleted: Boolean,
    val updatedAt: Long,
)

/**
 * Stores local per-command user state such as favorites and recent usage telemetry.
 */
@Entity(tableName = "command_meta")
data class CommandMetaEntity(
    @PrimaryKey val commandKey: String,
    val isFavorite: Boolean = false,
    val lastUsedAt: Long = 0L,
    val useCount: Int = 0,
)
