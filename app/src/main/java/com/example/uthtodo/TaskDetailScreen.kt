package com.example.uthtodo

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.uthtodo.components.CategoryPill
import com.example.uthtodo.components.PriorityPill
import com.example.uthtodo.components.RoundedSquareCheckbox
import com.example.uthtodo.model.SubTask
import com.example.uthtodo.ui.theme.UthTheme

@Composable
fun TaskDetailScreen(
    taskId: Int,
    backLabel: String,
    taskViewModel: TaskViewModel,
    onEditClick: (Int) -> Unit,
    onBackClick: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val colors = UthTheme.colors
    val tasks by taskViewModel.tasks.collectAsStateWithLifecycle()
    val task = tasks.find { it.id == taskId }

    var inlineNewSubtask by remember { mutableStateOf("") }
    var editingSubTask by remember { mutableStateOf<SubTask?>(null) }
    var editingSubTaskTitle by remember { mutableStateOf("") }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (task == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Không tìm thấy công việc.", color = colors.textSecondary, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onBackClick,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                ) {
                    Text("Quay lại", color = Color.White)
                }
            }
        }
        return
    }

    val doneSubtasks = task.subtasks.count { it.done }
    val totalSubtasks = task.subtasks.size
    val subProgress by animateFloatAsState(
        targetValue = if (totalSubtasks > 0) doneSubtasks.toFloat() / totalSubtasks else 0f,
        animationSpec = tween(220),
        label = "subtaskProgress"
    )

    fun submitInlineSubtask() {
        if (inlineNewSubtask.isNotBlank()) {
            taskViewModel.addSubTask(task.id, inlineNewSubtask)
            inlineNewSubtask = ""
        }
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onBackClick() }
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Quay lại",
                        tint = colors.accentText,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = backLabel,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.accentText
                    )
                }

                TextButton(onClick = { onEditClick(task.id) }) {
                    Text(
                        text = "Sửa",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.accentText
                    )
                }
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                if (showDeleteConfirm) {
                    // Inline delete confirmation card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Xóa việc này? Không thể hoàn tác.",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showDeleteConfirm = false },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, colors.border),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = colors.surface,
                                        contentColor = colors.textPrimary
                                    )
                                ) {
                                    Text(
                                        text = "Hủy",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Button(
                                    onClick = {
                                        taskViewModel.deleteTask(task.id)
                                        onShowToast("Đã xóa công việc")
                                        onBackClick()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.destructive,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text(
                                        text = "Xóa",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = {
                                val nowDone = taskViewModel.toggleTaskDone(task.id)
                                if (nowDone) {
                                    onShowToast("Tuyệt, đã xong một việc!")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accent,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = if (task.done) "Đánh dấu chưa xong" else "Đánh dấu hoàn thành",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        TextButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                        ) {
                            Text(
                                text = "Xóa công việc",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.destructive
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Metadata Chips: Category + Priority + optional "Đã xong"
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryPill(category = task.category)
                PriorityPill(priority = task.priority)
                if (task.done) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(colors.successBg)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Đã xong",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.successFg
                        )
                    }
                }
            }

            // 2. Large Title
            Text(
                text = task.title,
                fontSize = 26.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                color = if (task.done) colors.textMuted else colors.textPrimary,
                textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None
            )

            // 3. Info Card: Hạn chót & Nhắc nhở
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = "Hạn chót",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Hạn chót",
                            fontSize = 15.sp,
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = task.formattedDateTime,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                    }

                    HorizontalDivider(color = colors.divider)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Nhắc nhở",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Nhắc nhở",
                            fontSize = 15.sp,
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = task.reminderDisplayText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                    }
                }
            }

            // 4. Ghi chú block (hidden completely if note is blank)
            if (task.note.isNotBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Ghi chú",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textSecondary
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Text(
                            text = task.note,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            // 5. Việc nhỏ (Subtasks)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Việc nhỏ",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textSecondary
                    )
                    Text(
                        text = "$doneSubtasks/$totalSubtasks",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textSecondary
                    )
                }

                // 6dp horizontal progress bar
                if (totalSubtasks > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(colors.subtleBg)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(subProgress)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(3.dp))
                                .background(colors.accent)
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp)) {
                        if (task.subtasks.isEmpty()) {
                            Text(
                                text = "Chưa có việc nhỏ nào. Chia nhỏ để dễ bắt đầu hơn.",
                                fontSize = 14.sp,
                                color = colors.textSecondary,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                            HorizontalDivider(color = colors.divider)
                        } else {
                            task.subtasks.forEach { subTask ->
                                SubTaskRow(
                                    subTask = subTask,
                                    onToggle = { taskViewModel.toggleSubTaskDone(task.id, subTask.id) },
                                    onEdit = {
                                        editingSubTask = subTask
                                        editingSubTaskTitle = subTask.title
                                    },
                                    onDelete = { taskViewModel.deleteSubTask(task.id, subTask.id) }
                                )
                                HorizontalDivider(color = colors.divider)
                            }
                        }

                        // Inline add subtask row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Thêm việc nhỏ",
                                tint = colors.accentText,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (inlineNewSubtask.isEmpty()) {
                                    Text(
                                        text = "Thêm việc nhỏ",
                                        fontSize = 15.sp,
                                        color = colors.textMuted
                                    )
                                }
                                BasicTextField(
                                    value = inlineNewSubtask,
                                    onValueChange = { inlineNewSubtask = it },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = colors.textPrimary,
                                        fontSize = 15.sp
                                    ),
                                    cursorBrush = SolidColor(colors.accent),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { submitInlineSubtask() }),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            val canAdd = inlineNewSubtask.isNotBlank()
                            Text(
                                text = "Thêm",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (canAdd) colors.accentText else colors.textMuted,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(enabled = canAdd) { submitInlineSubtask() }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Dialog to edit subtask title
    val activeEdit = editingSubTask
    if (activeEdit != null) {
        AlertDialog(
            onDismissRequest = { editingSubTask = null },
            containerColor = colors.surface,
            title = {
                Text(
                    text = "Sửa việc nhỏ",
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                OutlinedTextField(
                    value = editingSubTaskTitle,
                    onValueChange = { editingSubTaskTitle = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (editingSubTaskTitle.isNotBlank()) {
                            taskViewModel.editSubTask(task.id, activeEdit.id, editingSubTaskTitle)
                            editingSubTask = null
                        }
                    }
                ) {
                    Text("Lưu", color = colors.accentText, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSubTask = null }) {
                    Text("Hủy", color = colors.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun SubTaskRow(
    subTask: SubTask,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = UthTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RoundedSquareCheckbox(
            checked = subTask.done,
            onCheckedChange = onToggle
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = subTask.title,
            fontSize = 15.sp,
            color = if (subTask.done) colors.textMuted else colors.textPrimary,
            textDecoration = if (subTask.done) TextDecoration.LineThrough else TextDecoration.None,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onEdit,
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = "Sửa việc nhỏ",
                tint = colors.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Delete,
                contentDescription = "Xóa việc nhỏ",
                tint = colors.destructive,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
