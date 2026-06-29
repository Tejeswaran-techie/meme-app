package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.api.Content
import com.example.data.api.GenerateContentRequest
import com.example.data.api.Part
import com.example.data.api.RetrofitClient
import com.example.data.local.MemeDatabase
import com.example.data.model.MemeIdea
import com.example.data.repository.MemeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class AiState {
    object Idle : AiState()
    object Loading : AiState()
    data class Success(val captions: List<String>) : AiState()
    data class Error(val message: String) : AiState()
}

class MemeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MemeRepository

    init {
        val database = MemeDatabase.getDatabase(application)
        repository = MemeRepository(database.memeDao())
    }

    val allMemes: StateFlow<List<MemeIdea>> = repository.allMemes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _currentUser = MutableStateFlow("")
    val currentUser: StateFlow<String> = _currentUser.asStateFlow()

    private val _aiState = MutableStateFlow<AiState>(AiState.Idle)
    val aiState: StateFlow<AiState> = _aiState.asStateFlow()

    fun login(email: String) {
        _isLoggedIn.value = true
        _currentUser.value = email
    }

    fun logout() {
        _isLoggedIn.value = false
        _currentUser.value = ""
    }

    fun addMemeIdea(title: String, caption: String, category: String, mood: String) {
        viewModelScope.launch {
            val randomViews = (1000..95000).random()
            val randomLikes = (randomViews * (1..15).random() / 100)
            val idea = MemeIdea(
                title = title,
                caption = caption,
                category = category,
                mood = mood,
                viewsCount = randomViews,
                likesCount = randomLikes
            )
            repository.insertMeme(idea)
        }
    }

    fun deleteMeme(meme: MemeIdea) {
        viewModelScope.launch {
            repository.deleteMemeById(meme.id)
        }
    }

    fun toggleMemePosted(meme: MemeIdea) {
        viewModelScope.launch {
            repository.updateMeme(meme.copy(isPosted = !meme.isPosted))
        }
    }

    fun generateCaptions(prompt: String, mood: String) {
        viewModelScope.launch {
            _aiState.value = AiState.Loading
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                _aiState.value = AiState.Error("API Key is missing! Please configure it in the Secrets panel in AI Studio.")
                return@launch
            }

            val systemInstruction = "You are a witty, extremely funny social media copywriter for MeeMee Studio. You specialize in viral meme captions, trending internet slang, and relevant hashtags."
            val userPrompt = """
                Generate exactly 3 funny and highly shareable meme captions with hashtags for the following meme concept:
                Concept: $prompt
                Mood tone: $mood
                
                Please structure your response so that each of the 3 captions is on a new line starting with a bullet point '-' and nothing else.
            """.trimIndent()

            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = userPrompt)))),
                systemInstruction = Content(parts = listOf(Part(text = systemInstruction)))
            )

            try {
                val response = RetrofitClient.service.generateContent(apiKey, request)
                val rawText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (rawText != null) {
                    val captions = rawText.lines()
                        .map { it.trim() }
                        .filter { it.startsWith("-") || it.startsWith("*") || (it.isNotEmpty() && it[0].isDigit()) }
                        .map { line ->
                            line.replace(Regex("^[-*\\d.\\s]+"), "").trim()
                        }
                        .filter { it.isNotEmpty() }
                        .take(3)
                    
                    if (captions.isNotEmpty()) {
                        _aiState.value = AiState.Success(captions)
                    } else {
                        // Fallback in case formatting is different
                        _aiState.value = AiState.Success(listOf(rawText))
                    }
                } else {
                    _aiState.value = AiState.Error("Empty response from AI model")
                }
            } catch (e: Exception) {
                _aiState.value = AiState.Error("Failed to generate captions: ${e.localizedMessage}")
            }
        }
    }

    fun resetAiState() {
        _aiState.value = AiState.Idle
    }
}
