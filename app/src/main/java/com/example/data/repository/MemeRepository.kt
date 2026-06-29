package com.example.data.repository

import com.example.data.local.MemeDao
import com.example.data.model.MemeIdea
import kotlinx.coroutines.flow.Flow

class MemeRepository(private val memeDao: MemeDao) {
    val allMemes: Flow<List<MemeIdea>> = memeDao.getAllMemes()

    fun getMemesByCategory(category: String): Flow<List<MemeIdea>> {
        return memeDao.getMemesByCategory(category)
    }

    suspend fun insertMeme(meme: MemeIdea) {
        memeDao.insertMeme(meme)
    }

    suspend fun updateMeme(meme: MemeIdea) {
        memeDao.updateMeme(meme)
    }

    suspend fun deleteMemeById(id: Int) {
        memeDao.deleteMemeById(id)
    }
}
