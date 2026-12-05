package com.example.uthtodo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.uthtodo.components.AppBottomBar
import com.example.uthtodo.components.CategoryPill
import com.example.uthtodo.components.CircularCheckbox
import com.example.uthtodo.components.PriorityPill
import com.example.uthtodo.model.Task
import com.example.uthtodo.ui.theme.UthTheme

@Composable
fun TaskListScreen(
    taskViewModel: TaskViewModel,
    notificationViewModel: NotificationViewModel,
    onNavigateTab: (String) -> Unit,
    onNavigateToTaskDetail: (Int) -> Unit,
    onNavigateToAddTask: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val colors = UthTheme.colors
    val filteredTasks by taskViewModel.filteredTasks.collectAsStateWithLifecycle()
    val uncompletedCount by taskViewModel.uncompletedCount.collectAsStateWithLifecycle()
    val searchQuery by taskViewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by taskViewModel.selectedCategory.collectAsStateWithLifecycle()
    val unreadCount by notificationViewModel.unreadCount.collectAsStateWithLifecycle()

    val pendingTasks = filteredTasks.filter { !it.done }
    val completedTasks = filteredTasks.filter { it.done }

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            AppBottomBar(
                currentRoute = "taskList",
                unreadNotificationsCount = unreadCount,
                onNavigate = onNavigateTab,
                onAddClick = onNavigateToAddTask
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Header: "Danh sách" + total pending count (ignoring filters)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Danh sách",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "$uncompletedCount việc chưa xong",
                        fontSize = 14.sp,
                        color = colors.textSecondary
                    )
                }
            }

            // 2. Search input (44dp height, 12dp radius)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.subtleBg)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Tìm kiếm",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Tìm công việc",
                                fontSize = 15.sp,
                                color = colors.textSecondary
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { taskViewModel.setSearchQuery(it) },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = colors.textPrimary,
                                fontSize = 15.sp
                            ),
                            cursorBrush = SolidColor(colors.accent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Xóa tìm kiếm",
                            tint = colors.textSecondary,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { taskViewModel.setSearchQuery("") }
                        )
                    }
                }
            }

            // 3. Filter chips: Tất cả, Học tập, Cuộc sống
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
                ) {
                    listOf("Tất cả", "Học tập", "Cuộc sống").forEach { category ->
                        val isSelected = selectedCategory == category
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (isSelected) colors.chipSelectedBg else colors.surface)
                                .then(
                                    if (!isSelected) {
                                        Modifier.border(
                                            BorderStroke(1.dp, colors.border),
                                            RoundedCornerShape(18.dp)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { taskViewModel.setSelectedCategory(category) }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = category,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) colors.chipSelectedFg else colors.textPrimary
                            )
                        }
                    }
                }
            }

            // Empty state
            if (pendingTasks.isEmpty() && completedTasks.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Text(
                            text = "Không tìm thấy công việc nào.",
                            fontSize = 14.sp,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            }

            // 4. Section "CẦN LÀM"
            if (pendingTasks.isNotEmpty()) {
                item {
                    Text(
                        text = "CẦN LÀM",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary,
                        letterSpacing = 0.4.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(pendingTasks, key = { it.id }) { task ->
                    PendingTaskRow(
                        task = task,
                        onToggleDone = {
                            val nowDone = taskViewModel.toggleTaskDone(task.id)
                            if (nowDone) {
                                onShowToast("Tuyệt, đã xong một việc!")
                            }
                        },
                        onClick = { onNavigateToTaskDetail(task.id) }
                    )
                }
            }

            // 5. Section "ĐÃ XONG"
            if (completedTasks.isNotEmpty()) {
                item {
                    Text(
                        text = "ĐÃ XONG",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary,
                        letterSpacing = 0.4.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                items(completedTasks, key = { it.id }) { task ->
                    CompletedTaskRow(
                        task = task,
                        onToggleDone = { taskViewModel.toggleTaskDone(task.id) },
                        onClick = { onNavigateToTaskDetail(task.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PendingTaskRow(
    task: Task,
    onToggleDone: () -> Unit,
    onClick: () -> Unit
) {
    val colors = UthTheme.colors
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularCheckbox(
                checked = task.done,
                onCheckedChange = onToggleDone
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CategoryPill(category = task.category)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = task.formattedDateTime,
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                }
            }

            if (task.isHighPriority && !task.done) {
                Spacer(modifier = Modifier.width(8.dp))
                PriorityPill(priority = "high", compact = true)
            }
        }
    }
}

@Composable
private fun CompletedTaskRow(
    task: Task,
    onToggleDone: () -> Unit,
    onClick: () -> Unit
) {
    val colors = UthTheme.colors
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularCheckbox(
                checked = true,
                onCheckedChange = onToggleDone
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = task.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textMuted,
                textDecoration = TextDecoration.LineThrough,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
