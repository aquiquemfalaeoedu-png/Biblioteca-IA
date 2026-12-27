package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CommandDao {
    @Query("SELECT * FROM user_commands")
    fun observeUserCommands(): Flow<List<UserCommandEntity>>

    @Query("SELECT * FROM user_commands")
    suspend fun getAllUserCommands(): List<UserCommandEntity>

    @Query("SELECT * FROM user_commands WHERE commandKey = :key LIMIT 1")
    suspend fun getUserCommand(key: String): UserCommandEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserCommand(entity: UserCommandEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserCommands(entities: List<UserCommandEntity>)

    @Query("DELETE FROM user_commands WHERE commandKey = :key")
    suspend fun deleteUserCommand(key: String)

    @Query("DELETE FROM user_commands")
    suspend fun clearUserCommands()

    @Query("SELECT * FROM command_meta")
    fun observeCommandMeta(): Flow<List<CommandMetaEntity>>

    @Query("SELECT * FROM command_meta")
    suspend fun getAllCommandMeta(): List<CommandMetaEntity>

    @Query("SELECT * FROM command_meta WHERE commandKey = :key LIMIT 1")
    suspend fun getCommandMeta(key: String): CommandMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCommandMeta(meta: CommandMetaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCommandMetas(metas: List<CommandMetaEntity>)

    @Query("DELETE FROM command_meta")
    suspend fun clearCommandMeta()
}
