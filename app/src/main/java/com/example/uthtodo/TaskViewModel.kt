package com.example.uthtodo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthtodo.model.DateHelper
import com.example.uthtodo.model.MockData
import com.example.uthtodo.model.SubTask
import com.example.uthtodo.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlin.math.roundToInt

class TaskViewModel : ViewModel() {

    private val _tasks = MutableStateFlow(sortTasks(MockData.getInitialTasks()))
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Tất cả")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // HomeScreen: today's tasks sorted by time asc
    val todayTasks: StateFlow<List<Task>> = _tasks.map { list ->
        list.filter { DateHelper.isToday(it.date) }
            .sortedBy { it.time }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val todayDoneCount: StateFlow<Int> = _tasks.map { list ->
        list.count { DateHelper.isToday(it.date) && it.done }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val todayTotalCount: StateFlow<Int> = _tasks.map { list ->
        list.count { DateHelper.isToday(it.date) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    // Remaining pending tasks across ALL dates per category
    val remainingStudyCount: StateFlow<Int> = _tasks.map { list ->
        list.count { it.category == "study" && !it.done }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val remainingLifeCount: StateFlow<Int> = _tasks.map { list ->
        list.count { it.category == "life" && !it.done }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    // Total pending tasks ignoring filters (TaskList header)
    val uncompletedCount: StateFlow<Int> = _tasks.map { list ->
        list.count { !it.done }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    // Profile stats
    val totalDoneCount: StateFlow<Int> = _tasks.map { list ->
        list.count { it.done }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val totalPendingCount: StateFlow<Int> = _tasks.map { list ->
        list.count { !it.done }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val completionRate: StateFlow<Int> = _tasks.map { list ->
        if (list.isNotEmpty()) {
            (list.count { it.done } * 100.0 / list.size).roundToInt()
        } else 0
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    // Filtered list for TaskListScreen (filter by title case-insensitive + category)
    val filteredTasks: StateFlow<List<Task>> =
        combine(_tasks, _searchQuery, _selectedCategory) { list, query, category ->
            val q = query.trim()
            list.filter { task ->
                val matchQuery = q.isEmpty() || task.title.contains(q, ignoreCase = true)
                val matchCategory = when (category) {
                    "Học tập" -> task.category == "study"
                    "Cuộc sống" -> task.category == "life"
                    else -> true
                }
                matchQuery && matchCategory
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private fun sortTasks(list: List<Task>): List<Task> {
        return list.sortedWith(compareBy<Task>({ it.date }, { it.time }, { it.id }))
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    /**
     * Toggles task done status and returns the new `done` state.
     */
    fun toggleTaskDone(taskId: Int): Boolean {
        var newDone = false
        _tasks.update { list ->
            list.map { task ->
                if (task.id == taskId) {
                    newDone = !task.done
                    task.copy(done = newDone)
                } else {
                    task
                }
            }
        }
        return newDone
    }

    fun deleteTask(taskId: Int) {
        _tasks.update { list ->
            list.filterNot { it.id == taskId }
        }
    }

    fun toggleSubTaskDone(taskId: Int, subTaskId: Int) {
        _tasks.update { list ->
            list.map { task ->
                if (task.id == taskId) {
                    val updated = task.subtasks.map { sub ->
                        if (sub.id == subTaskId) sub.copy(done = !sub.done) else sub
                    }
                    task.copy(subtasks = updated)
                } else {
                    task
                }
            }
        }
    }

    fun addSubTask(taskId: Int, title: String) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        _tasks.update { list ->
            list.map { task ->
                if (task.id == taskId) {
                    val newId = (task.subtasks.maxOfOrNull { it.id } ?: 0) + 1
                    task.copy(subtasks = task.subtasks + SubTask(id = newId, title = trimmed, done = false))
                } else {
                    task
                }
            }
        }
    }

    fun editSubTask(taskId: Int, subTaskId: Int, newTitle: String) {
        val trimmed = newTitle.trim()
        if (trimmed.isEmpty()) return
        _tasks.update { list ->
            list.map { task ->
                if (task.id == taskId) {
                    val updated = task.subtasks.map { sub ->
                        if (sub.id == subTaskId) sub.copy(title = trimmed) else sub
                    }
                    task.copy(subtasks = updated)
                } else {
                    task
                }
            }
        }
    }

    fun deleteSubTask(taskId: Int, subTaskId: Int) {
        _tasks.update { list ->
            list.map { task ->
                if (task.id == taskId) {
                    task.copy(subtasks = task.subtasks.filterNot { it.id == subTaskId })
                } else {
                    task
                }
            }
        }
    }

    fun addNewTask(
        title: String,
        note: String,
        category: String,
        date: String,
        time: String,
        priority: String,
        remind: Boolean
    ): Int? {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return null
        val newId = (_tasks.value.maxOfOrNull { it.id } ?: 0) + 1
        val newTask = Task(
            id = newId,
            title = trimmed,
            note = note.trim(),
            category = category,
            date = date,
            time = time,
            priority = priority,
            remind = remind,
            done = false,
            subtasks = emptyList()
        )
        _tasks.update { sortTasks(it + newTask) }
        return newId
    }

    fun updateTask(
        taskId: Int,
        title: String,
        note: String,
        category: String,
        date: String,
        time: String,
        priority: String,
        remind: Boolean
    ) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        _tasks.update { list ->
            sortTasks(
                list.map { task ->
                    if (task.id == taskId) {
                        task.copy(
                            title = trimmed,
                            note = note.trim(),
                            category = category,
                            date = date,
                            time = time,
                            priority = priority,
                            remind = remind
                        )
                    } else {
                        task
                    }
                }
            )
        }
    }

    fun getTask(taskId: Int): Task? {
        return _tasks.value.find { it.id == taskId }
    }

    fun resetToMockData() {
        _tasks.value = sortTasks(MockData.getInitialTasks())
        _searchQuery.value = ""
        _selectedCategory.value = "Tất cả"
    }
}
