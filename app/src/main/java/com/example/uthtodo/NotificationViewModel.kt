package com.example.uthtodo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthtodo.model.AppNotification
import com.example.uthtodo.model.MockNotifications
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class NotificationViewModel : ViewModel() {
    private val _notifications = MutableStateFlow(MockNotifications.getInitialNotifications())
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    val unreadCount: StateFlow<Int> = _notifications
        .map { list -> list.count { it.isUnread } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MockNotifications.getInitialNotifications().count { it.isUnread }
        )

    fun markAsRead(id: Int) {
        _notifications.update { list ->
            list.map { item ->
                if (item.id == id) item.copy(isUnread = false) else item
            }
        }
    }

    fun markAllAsRead() {
        _notifications.update { list ->
            list.map { it.copy(isUnread = false) }
        }
    }

    fun resetToMockData() {
        _notifications.value = MockNotifications.getInitialNotifications()
    }
}
