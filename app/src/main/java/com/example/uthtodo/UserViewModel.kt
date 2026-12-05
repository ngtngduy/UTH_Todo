package com.example.uthtodo

import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserUiState(
    val name: String = "Khách",
    val email: String = "Chưa liên kết tài khoản",
    val isGoogleLinked: Boolean = false
) {
    val isGuest: Boolean
        get() = !isGoogleLinked

    /**
     * Initials of the last 2 words in the name (e.g. "Minh Anh" -> "MA"),
     * or "K" for guest.
     */
    val initials: String
        get() {
            if (isGuest || name.isBlank() || name == "Khách") return "K"
            val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            return when {
                parts.size >= 2 -> {
                    val secondLast = parts[parts.size - 2].first().uppercaseChar()
                    val last = parts.last().first().uppercaseChar()
                    "$secondLast$last"
                }
                parts.size == 1 -> parts[0].take(1).uppercase()
                else -> "K"
            }
        }

    val greetingText: String
        get() = if (isGuest) "Chào bạn!" else "Chào $name!"
}

class UserViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(UserUiState())
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()

    init {
        refreshFromFirebase()
    }

    fun refreshFromFirebase() {
        val user = runCatching { Firebase.auth.currentUser }.getOrNull()
        if (user != null && !user.isAnonymous) {
            val displayName = user.displayName.takeUnless { it.isNullOrBlank() } ?: "Người dùng"
            val email = user.email.takeUnless { it.isNullOrBlank() } ?: ""
            _uiState.value = UserUiState(
                name = displayName,
                email = email,
                isGoogleLinked = true
            )
        } else {
            _uiState.value = UserUiState()
        }
    }

    fun setGuestMode() {
        _uiState.value = UserUiState()
    }

    fun setSignedInUser(name: String, email: String) {
        _uiState.value = UserUiState(
            name = name.ifBlank { "Người dùng" },
            email = email,
            isGoogleLinked = true
        )
    }

    fun signOut() {
        runCatching { Firebase.auth.signOut() }
        _uiState.value = UserUiState()
    }
}
