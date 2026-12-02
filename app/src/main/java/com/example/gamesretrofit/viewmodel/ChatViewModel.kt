package com.example.gamesretrofit.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamesretrofit.data.MessageDTO
import com.example.gamesretrofit.data.UserDTO
import com.example.gamesretrofit.repository.ChatRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel(
    private val repository: ChatRepository = ChatRepository()
) : ViewModel() {

    private val _currentUser = MutableStateFlow<UserDTO?>(null)
    val currentUser: StateFlow<UserDTO?> = _currentUser.asStateFlow()

    private val _messages = MutableStateFlow<List<MessageDTO>>(emptyList())
    val messages: StateFlow<List<MessageDTO>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _cooldownSeconds = MutableStateFlow(0)
    val cooldownSeconds: StateFlow<Int> = _cooldownSeconds.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun clearError() {
        _errorMessage.value = null
    }

    fun login(username: String, onSuccess: () -> Unit) {
        val clean = username.trim()
        if (clean.length < 2) {
            _errorMessage.value = "Ingresa un nombre de al menos 2 caracteres"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            repository.loginOrRegister(clean).fold(
                onSuccess = { user ->
                    _currentUser.value = user
                    _isLoading.value = false
                    onSuccess()
                },
                onFailure = { error ->
                    _isLoading.value = false
                    _errorMessage.value = error.message
                }
            )
        }
    }

    fun logout() {
        _currentUser.value = null
        _messages.value = emptyList()
        _cooldownSeconds.value = 0
    }

    fun loadMessages(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) _isLoading.value = true
            repository.getMessages().fold(
                onSuccess = { list ->
                    _messages.value = list
                    if (!silent) _isLoading.value = false
                },
                onFailure = { error ->
                    if (!silent) {
                        _isLoading.value = false
                        _errorMessage.value = error.message
                    }
                }
            )
        }
    }

    fun sendMessage(text: String, onSent: () -> Unit) {
        val user = _currentUser.value ?: return
        val cleanText = text.trim()
        if (cleanText.isEmpty() || _cooldownSeconds.value > 0) return

        viewModelScope.launch {
            startCooldown()
            repository.sendMessage(user.id, cleanText).fold(
                onSuccess = {
                    onSent()
                    loadMessages(silent = true)
                },
                onFailure = { error ->
                    _errorMessage.value = error.message
                }
            )
        }
    }

    private fun startCooldown() {
        viewModelScope.launch {
            for (sec in 3 downTo 1) {
                _cooldownSeconds.value = sec
                delay(1000L)
            }
            _cooldownSeconds.value = 0
        }
    }
}