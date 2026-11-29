package com.ondeviceaistudio.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ondeviceaistudio.core.database.entity.SavedAiResultEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedAiResultDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(
        result: SavedAiResultEntity
    ): Long

    @Update
    suspend fun updateResult(
        result: SavedAiResultEntity
    )

    @Delete
    suspend fun deleteResult(
        result: SavedAiResultEntity
    )

    @Query("SELECT * FROM saved_ai_results ORDER BY createdAt DESC")
    fun getAllResults(): Flow<List<SavedAiResultEntity>>

    @Query("SELECT * FROM saved_ai_results WHERE id = :id")
    suspend fun getResultById(id: Long): SavedAiResultEntity?

    @Query("SELECT * FROM saved_ai_results WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun getFavoriteResults(): Flow<List<SavedAiResultEntity>>

    @Query("DELETE FROM saved_ai_results WHERE id = :id")
    suspend fun deleteResultById(id: Long)

    @Query("UPDATE saved_ai_results SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(
        id: Long,
        isFavorite: Boolean
    )
}