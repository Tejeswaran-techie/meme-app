package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.MemeIdea
import kotlinx.coroutines.flow.Flow

@Dao
interface MemeDao {
    @Query("SELECT * FROM meme_ideas ORDER BY timestamp DESC")
    fun getAllMemes(): Flow<List<MemeIdea>>

    @Query("SELECT * FROM meme_ideas WHERE category = :category ORDER BY timestamp DESC")
    fun getMemesByCategory(category: String): Flow<List<MemeIdea>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeme(meme: MemeIdea)

    @Update
    suspend fun updateMeme(meme: MemeIdea)

    @Query("DELETE FROM meme_ideas WHERE id = :id")
    suspend fun deleteMemeById(id: Int)
}
