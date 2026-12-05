package com.example.uthtodo.model

enum class NotificationType {
    UPCOMING,
    OVERDUE,
    ACHIEVEMENT,
    REMINDER
}

data class AppNotification(
    val id: Int,
    val type: NotificationType,
    val title: String,
    val message: String,
    val time: String,
    val isUnread: Boolean
)

object MockNotifications {
    fun getInitialNotifications(): List<AppNotification> = listOf(
        AppNotification(
            id = 1,
            type = NotificationType.UPCOMING,
            title = "Sắp đến hạn",
            message = "Ôn chương 3 – Cấu trúc dữ liệu lúc 14:00.",
            time = "13:45",
            isUnread = true
        ),
        AppNotification(
            id = 2,
            type = NotificationType.OVERDUE,
            title = "Đã quá hạn",
            message = "Bài đọc tham khảo môn Mạng máy tính chưa xong.",
            time = "10:10",
            isUnread = true
        ),
        AppNotification(
            id = 3,
            type = NotificationType.ACHIEVEMENT,
            title = "Làm tốt lắm!",
            message = "Bạn đã xong 2 việc trong sáng nay.",
            time = "11:30",
            isUnread = false
        ),
        AppNotification(
            id = 4,
            type = NotificationType.REMINDER,
            title = "Nhắc việc",
            message = "Họp nhóm đồ án trong tuần này.",
            time = "Hôm qua",
            isUnread = false
        )
    )
}
