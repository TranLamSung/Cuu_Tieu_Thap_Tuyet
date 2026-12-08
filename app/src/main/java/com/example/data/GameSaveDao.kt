package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameSaveDao {
    @Query("SELECT * FROM game_saves ORDER BY savedAtMillis DESC")
    fun observeAllSaves(): Flow<List<GameSaveEntity>>

    @Query("SELECT * FROM game_saves WHERE slotKey = :slotKey LIMIT 1")
    suspend fun getSaveBySlot(slotKey: String): GameSaveEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSave(entity: GameSaveEntity)

    @Query("DELETE FROM game_saves WHERE slotKey = :slotKey")
    suspend fun deleteSave(slotKey: String)

    @Query("DELETE FROM game_saves")
    suspend fun clearAllSaves()
}
