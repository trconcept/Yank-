package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerProgressDao {
    @Query("SELECT * FROM player_progress WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<PlayerProgressEntity?>

    @Query("SELECT * FROM player_progress WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): PlayerProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: PlayerProgressEntity)

    @Query("DELETE FROM player_progress WHERE id = :id")
    suspend fun deleteById(id: String)
}
