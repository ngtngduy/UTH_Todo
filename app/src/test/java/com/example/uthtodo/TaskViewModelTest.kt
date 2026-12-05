package com.example.uthtodo

import com.example.uthtodo.model.DateHelper
import com.example.uthtodo.model.MockData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskViewModelTest {

    @Test
    fun initialTasks_matchPrototypeCounts() {
        val tasks = MockData.getInitialTasks()
        assertEquals(6, tasks.size)

        val todayTasks = tasks.filter { DateHelper.isToday(it.date) }
        assertEquals(4, todayTasks.size)
        assertEquals(2, todayTasks.count { it.done })
        assertEquals(2, tasks.count { it.category == "study" && !it.done })
        assertEquals(2, tasks.count { it.category == "life" && !it.done })
        assertEquals(4, tasks.count { !it.done })
    }

    @Test
    fun taskCrudAndSubtasks_workCorrectly() {
        val vm = TaskViewModel()

        // Add task
        val newId = vm.addNewTask(
            title = "Ôn chương 4 – Giải thuật",
            note = "Đọc thêm phần quy hoạch động",
            category = "study",
            date = DateHelper.todayIso(),
            time = "19:00",
            priority = "high",
            remind = true
        )
        assertNotNull(newId)
        val created = vm.getTask(newId!!)
        assertNotNull(created)
        assertEquals("Ôn chương 4 – Giải thuật", created!!.title)
        assertFalse(created.done)

        // Update task
        vm.updateTask(
            taskId = newId,
            title = "Ôn chương 4 – Giải thuật nâng cao",
            note = "",
            category = "life",
            date = DateHelper.tomorrowIso(),
            time = "20:30",
            priority = "low",
            remind = false
        )
        val updated = vm.getTask(newId)!!
        assertEquals("Ôn chương 4 – Giải thuật nâng cao", updated.title)
        assertEquals("life", updated.category)
        assertFalse(updated.remind)

        // Subtasks: add, edit, toggle, delete
        vm.addSubTask(newId, "Đọc slide")
        val subId = vm.getTask(newId)!!.subtasks.first().id
        vm.editSubTask(newId, subId, "Đọc slide & ghi chú")
        assertEquals("Đọc slide & ghi chú", vm.getTask(newId)!!.subtasks.first().title)

        vm.toggleSubTaskDone(newId, subId)
        assertTrue(vm.getTask(newId)!!.subtasks.first().done)

        vm.deleteSubTask(newId, subId)
        assertTrue(vm.getTask(newId)!!.subtasks.isEmpty())

        // Toggle task done
        val nowDone = vm.toggleTaskDone(newId)
        assertTrue(nowDone)
        assertTrue(vm.getTask(newId)!!.done)

        // Delete task
        vm.deleteTask(newId)
        assertNull(vm.getTask(newId))
    }

    @Test
    fun userInitials_followLastTwoWordsRule() {
        val guest = UserUiState()
        assertEquals("K", guest.initials)
        assertEquals("Chào bạn!", guest.greetingText)

        val minhAnh = UserUiState(name = "Minh Anh", email = "minhanh@example.com", isGoogleLinked = true)
        assertEquals("MA", minhAnh.initials)
        assertEquals("Chào Minh Anh!", minhAnh.greetingText)

        val threeWordName = UserUiState(name = "Nguyễn Minh Anh", email = "ma@uth.edu.vn", isGoogleLinked = true)
        assertEquals("MA", threeWordName.initials)
    }

    @Test
    fun notifications_markReadAndMarkAllRead() {
        val vm = NotificationViewModel()
        assertEquals(2, vm.notifications.value.count { it.isUnread })

        vm.markAsRead(1)
        assertEquals(1, vm.notifications.value.count { it.isUnread })

        vm.markAllAsRead()
        assertEquals(0, vm.notifications.value.count { it.isUnread })
    }
}
