package com.darkgptxt.app.data

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ChatMessage(val text: String, val fromUser: Boolean)

class ChatViewModel : ViewModel() {
    val messages = mutableStateListOf(
        ChatMessage("Welcome to DARK GPT XT. What would you like to work on?", false)
    )
    var loading by mutableStateOf(false)
        private set

    fun send(prompt: String) {
        messages.add(ChatMessage(prompt, true))
        loading = true
        viewModelScope.launch {
            try {
                val answer = withContext(Dispatchers.IO) { ApiClient.chat(prompt) }
                messages.add(ChatMessage(answer, false))
            } catch (e: Exception) {
                messages.add(ChatMessage("Connection error: ${e.message ?: "Please try again."}", false))
            } finally { loading = false }
        }
    }
}
