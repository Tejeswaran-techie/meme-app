package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meme_ideas")
data class MemeIdea(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val caption: String,
    val category: String, // "Instagram Reels", "X Posts", "Trend Folders"
    val mood: String, // "FUNNY", "RELATABLE", "SARCASM", "DARK", "ANIME"
    val timestamp: Long = System.currentTimeMillis(),
    val isPosted: Boolean = false,
    val likesCount: Int = 0,
    val viewsCount: Int = 0
)
