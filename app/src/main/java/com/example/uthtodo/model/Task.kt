package com.example.uthtodo.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class SubTask(
    val id: Int,
    val title: String,
    val done: Boolean = false
)

data class Task(
    val id: Int,
    val title: String,
    val note: String = "",
    val category: String, // "study" or "life"
    val date: String = DateHelper.todayIso(), // "yyyy-MM-dd"
    val time: String = "19:00", // "HH:mm"
    val priority: String = "medium", // "low", "medium", "high"
    val remind: Boolean = true,
    val done: Boolean = false,
    val subtasks: List<SubTask> = emptyList()
) {
    val categoryDisplayName: String
        get() = if (category == "study") "Học tập" else "Cuộc sống"

    val isHighPriority: Boolean
        get() = priority.equals("high", ignoreCase = true)

    val formattedDateLabel: String
        get() = DateHelper.formatDateLabel(date)

    val formattedDateTime: String
        get() = "$formattedDateLabel, $time"

    val reminderDisplayText: String
        get() = if (remind) "Trước 15 phút" else "Tắt"
}

object DateHelper {
    private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayIso(): String {
        return isoFormat.format(Calendar.getInstance().time)
    }

    fun tomorrowIso(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, 1)
        return isoFormat.format(cal.time)
    }

    /**
     * Returns Sunday of the current week (or +2 days if today is Saturday/Sunday
     * so "Tuần này" stays distinct from "Hôm nay" and "Ngày mai").
     */
    fun thisWeekIso(): String {
        val cal = Calendar.getInstance()
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val daysToSunday = when (dow) {
            Calendar.SUNDAY -> 2
            Calendar.SATURDAY -> 2
            else -> Calendar.SATURDAY - dow + 1
        }
        cal.add(Calendar.DAY_OF_YEAR, daysToSunday)
        return isoFormat.format(cal.time)
    }

    fun formatDateLabel(isoDate: String): String {
        return when (isoDate) {
            todayIso() -> "Hôm nay"
            tomorrowIso() -> "Ngày mai"
            thisWeekIso() -> "Tuần này"
            "Hôm nay", "Ngày mai", "Tuần này" -> isoDate
            else -> {
                val parsed = runCatching { isoFormat.parse(isoDate) }.getOrNull()
                if (parsed != null) {
                    SimpleDateFormat("dd/MM", Locale.US).format(parsed)
                } else {
                    isoDate
                }
            }
        }
    }

    fun isToday(isoDate: String): Boolean {
        return isoDate == todayIso() || isoDate == "Hôm nay"
    }

    /**
     * Device date formatted as "Thứ Ba, 20 tháng 10" or "Chủ Nhật, 6 tháng 12".
     */
    fun todayVietnameseHeader(): String {
        val cal = Calendar.getInstance()
        val dayName = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Thứ Hai"
            Calendar.TUESDAY -> "Thứ Ba"
            Calendar.WEDNESDAY -> "Thứ Tư"
            Calendar.THURSDAY -> "Thứ Năm"
            Calendar.FRIDAY -> "Thứ Sáu"
            Calendar.SATURDAY -> "Thứ Bảy"
            else -> "Chủ Nhật"
        }
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = cal.get(Calendar.MONTH) + 1
        return "$dayName, $day tháng $month"
    }

    /**
     * 0 = T2, 1 = T3, ..., 6 = CN
     */
    fun todayWeekDayIndex(): Int {
        return when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }
    }
}

object MockData {
    fun getInitialTasks(): List<Task> {
        val today = DateHelper.todayIso()
        val tomorrow = DateHelper.tomorrowIso()
        val thisWeek = DateHelper.thisWeekIso()

        return listOf(
            Task(
                id = 4,
                title = "Tập thể dục 30 phút",
                note = "",
                category = "life",
                date = today,
                time = "06:30",
                priority = "medium",
                remind = true,
                done = true,
                subtasks = emptyList()
            ),
            Task(
                id = 1,
                title = "Nộp bài tập Lập trình di động",
                note = "Nộp file .zip lên hệ thống của trường. Nhớ kèm ảnh chụp màn hình app.",
                category = "study",
                date = today,
                time = "09:00",
                priority = "high",
                remind = true,
                done = true,
                subtasks = listOf(
                    SubTask(1, "Hoàn thiện màn hình đăng nhập", true),
                    SubTask(2, "Chụp ảnh màn hình app", true),
                    SubTask(3, "Nén file và nộp bài", true)
                )
            ),
            Task(
                id = 2,
                title = "Ôn chương 3 – Cấu trúc dữ liệu",
                note = "Tập trung phần cây nhị phân và bảng băm.",
                category = "study",
                date = today,
                time = "14:00",
                priority = "medium",
                remind = true,
                done = false,
                subtasks = listOf(
                    SubTask(1, "Đọc lại slide bài giảng", true),
                    SubTask(2, "Làm 10 bài tập cuối chương", false)
                )
            ),
            Task(
                id = 3,
                title = "Đi chợ mua đồ cho tuần",
                note = "",
                category = "life",
                date = today,
                time = "17:30",
                priority = "low",
                remind = false,
                done = false,
                subtasks = emptyList()
            ),
            Task(
                id = 6,
                title = "Gọi điện về nhà",
                note = "",
                category = "life",
                date = tomorrow,
                time = "21:00",
                priority = "low",
                remind = true,
                done = false,
                subtasks = emptyList()
            ),
            Task(
                id = 5,
                title = "Họp nhóm đồ án",
                note = "Chuẩn bị phần demo giao diện.",
                category = "study",
                date = thisWeek,
                time = "20:00",
                priority = "high",
                remind = true,
                done = false,
                subtasks = emptyList()
            )
        )
    }
}
