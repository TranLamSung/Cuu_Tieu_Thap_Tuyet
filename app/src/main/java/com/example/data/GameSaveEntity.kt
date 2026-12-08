package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_saves")
data class GameSaveEntity(
    @PrimaryKey val slotKey: String,
    val characterName: String,
    val realmLabel: String,
    val totalCopper: Long,
    val payloadJson: String,
    val savedAtMillis: Long
)
