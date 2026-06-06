package com.example.mithaimahima.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "level_progress")
data class LevelProgress(
    @PrimaryKey val levelId: Int,
    val stars: Int,
    val highScore: Long,
    val isUnlocked: Boolean
)
