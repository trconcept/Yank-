package com.example.data

import com.example.data.local.PlayerProgressDao
import com.example.data.local.PlayerProgressEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Local backend repository backed by Room (SQLite).
 * Designed with a clean interface so a custom remote REST backend can be plugged in later.
 */
class GameRepository(
    private val dao: PlayerProgressDao
) {
    fun observeProgress(playerId: String = PlayerProgress.LOCAL_PLAYER_ID): Flow<PlayerProgress?> =
        dao.observeById(playerId).map { it?.toDomain() }

    suspend fun loadOrCreateProgress(
        playerId: String = PlayerProgress.LOCAL_PLAYER_ID,
        displayName: String = "Gezgin"
    ): Result<PlayerProgress> = try {
        val existing = dao.getById(playerId)
        if (existing != null) {
            Result.success(existing.toDomain())
        } else {
            val now = System.currentTimeMillis()
            val fresh = PlayerProgress(
                id = playerId,
                displayName = displayName.trim().ifBlank { "Gezgin" },
                lastActiveEpochMs = now
            )
            dao.upsert(PlayerProgressEntity.fromDomain(fresh, now))
            Result.success(fresh)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun saveProgress(progress: PlayerProgress): Result<Unit> = try {
        dao.upsert(PlayerProgressEntity.fromDomain(progress, System.currentTimeMillis()))
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun resetProgress(
        playerId: String = PlayerProgress.LOCAL_PLAYER_ID,
        displayName: String = "Gezgin"
    ): Result<PlayerProgress> = try {
        dao.deleteById(playerId)
        val now = System.currentTimeMillis()
        val fresh = PlayerProgress(
            id = playerId,
            displayName = displayName.trim().ifBlank { "Gezgin" },
            lastActiveEpochMs = now
        )
        dao.upsert(PlayerProgressEntity.fromDomain(fresh, now))
        Result.success(fresh)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
