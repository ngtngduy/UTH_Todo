package com.example.uthtodo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uthtodo.components.IosSwitch
import com.example.uthtodo.model.DateHelper
import com.example.uthtodo.ui.theme.UthTheme
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    taskViewModel: TaskViewModel,
    taskId: Int? = null,
    onBackClick: () -> Unit,
    onTaskCreated: (Int) -> Unit,
    onShowToast: (String) -> Unit
) {
    val colors = UthTheme.colors
    val existingTask = remember(taskId) { taskId?.let { taskViewModel.getTask(it) } }
    val isEditMode = existingTask != null

    val todayIso = remember { DateHelper.todayIso() }
    val tomorrowIso = remember { DateHelper.tomorrowIso() }
    val thisWeekIso = remember { DateHelper.thisWeekIso() }

    var title by remember { mutableStateOf(existingTask?.title ?: "") }
    var note by remember { mutableStateOf(existingTask?.note ?: "") }
    var selectedCategory by remember { mutableStateOf(existingTask?.category ?: "study") }
    var selectedDate by remember {
        mutableStateOf(
            when (existingTask?.date) {
                null, "Hôm nay", todayIso -> todayIso
                "Ngày mai", tomorrowIso -> tomorrowIso
                "Tuần này", thisWeekIso -> thisWeekIso
                else -> existingTask.date
            }
        )
    }
    var time by remember { mutableStateOf(existingTask?.time ?: "19:00") }
    var enableReminder by remember { mutableStateOf(existingTask?.remind ?: true) }
    var selectedPriority by remember { mutableStateOf(existingTask?.priority ?: "medium") }
    var showTimePicker by remember { mutableStateOf(false) }

    val isFormValid = title.isNotBlank()

    fun saveTask() {
        if (!isFormValid) return
        if (existingTask != null) {
            taskViewModel.updateTask(
                taskId = existingTask.id,
                title = title,
                note = note,
                category = selectedCategory,
                date = selectedDate,
                time = time,
                priority = selectedPriority,
                remind = enableReminder
            )
            onShowToast("Đã lưu thay đổi")
            onBackClick()
        } else {
            val newId = taskViewModel.addNewTask(
                title = title,
                note = note,
                category = selectedCategory,
                date = selectedDate,
                time = time,
                priority = selectedPriority,
                remind = enableReminder
            )
            if (newId != null) {
                onShowToast("Đã thêm công việc")
                onTaskCreated(newId)
            }
        }
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBackClick) {
                    Text(
                        text = "Hủy",
                        color = colors.accentText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = if (isEditMode) "Sửa công việc" else "Việc mới",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )

                TextButton(
                    onClick = { saveTask() },
                    enabled = isFormValid
                ) {
                    Text(
                        text = "Lưu",
                        color = if (isFormValid) colors.accentText else colors.textMuted,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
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
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Button(
                    onClick = { saveTask() },
                    enabled = isFormValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = Color.White,
                        disabledContainerColor = colors.subtleBg,
                        disabledContentColor = colors.textMuted
                    )
                ) {
                    Text(
                        text = if (isEditMode) "Lưu thay đổi" else "Lưu công việc",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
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
            // 1. Card: Tên công việc & Ghi chú
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Tên công việc",
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (title.isEmpty()) {
                            Text(
                                text = "Ví dụ: Ôn chương 4 – Giải thuật",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textMuted
                            )
                        }
                        BasicTextField(
                            value = title,
                            onValueChange = { title = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = colors.textPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            cursorBrush = SolidColor(colors.accent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    HorizontalDivider(
                        color = colors.divider,
                        modifier = Modifier.padding(vertical = 14.dp)
                    )

                    Text(
                        text = "Ghi chú",
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (note.isEmpty()) {
                            Text(
                                text = "Thêm ghi chú (không bắt buộc)",
                                fontSize = 15.sp,
                                color = colors.textMuted
                            )
                        }
                        BasicTextField(
                            value = note,
                            onValueChange = { note = it },
                            textStyle = TextStyle(
                                color = colors.textPrimary,
                                fontSize = 15.sp,
                                lineHeight = 22.sp
                            ),
                            cursorBrush = SolidColor(colors.accent),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // 2. Nhóm (Học tập / Cuộc sống)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Nhóm",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val isStudy = selectedCategory == "study"
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isStudy) colors.studyBg else colors.surface)
                            .border(
                                BorderStroke(
                                    width = if (isStudy) 2.dp else 1.dp,
                                    color = if (isStudy) colors.studyFg else colors.border
                                ),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { selectedCategory = "study" },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Học tập",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isStudy) colors.studyFg else colors.textPrimary
                        )
                    }

                    val isLife = selectedCategory == "life"
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isLife) colors.lifeBg else colors.surface)
                            .border(
                                BorderStroke(
                                    width = if (isLife) 2.dp else 1.dp,
                                    color = if (isLife) colors.lifeFg else colors.border
                                ),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { selectedCategory = "life" },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Cuộc sống",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isLife) colors.lifeFg else colors.textPrimary
                        )
                    }
                }
            }

            // 3. Ngày (Hôm nay / Ngày mai / Tuần này)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Ngày",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val dateOptions = listOf(
                        "Hôm nay" to todayIso,
                        "Ngày mai" to tomorrowIso,
                        "Tuần này" to thisWeekIso
                    )
                    dateOptions.forEach { (label, isoValue) ->
                        val isSelected = selectedDate == isoValue
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) colors.accentSoftBg else colors.surface)
                                .border(
                                    BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) colors.accent else colors.border
                                    ),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedDate = isoValue },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) colors.accentText else colors.textPrimary
                            )
                        }
                    }
                }
            }

            // 4. Card: Giờ & Nhắc tôi
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    // Giờ row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.AccessTime,
                                contentDescription = "Giờ",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Giờ",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textPrimary
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.subtleBg)
                                .clickable { showTimePicker = true }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = time,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Outlined.AccessTime,
                                contentDescription = "Chọn giờ",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = colors.divider)

                    // Nhắc tôi row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Nhắc nhở",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Nhắc tôi",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (enableReminder) "Trước 15 phút" else "Tắt",
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                        }

                        IosSwitch(
                            checked = enableReminder,
                            onCheckedChange = { enableReminder = it }
                        )
                    }
                }
            }

            // 5. Mức ưu tiên segmented bar
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Mức ưu tiên",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textSecondary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.subtleBg)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val options = listOf(
                        "low" to "Thấp",
                        "medium" to "Vừa",
                        "high" to "Cao"
                    )
                    options.forEach { (key, label) ->
                        val isSelected = selectedPriority == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .then(
                                    if (isSelected) Modifier.shadow(2.dp, RoundedCornerShape(9.dp))
                                    else Modifier
                                )
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (isSelected) colors.surface else Color.Transparent)
                                .clickable { selectedPriority = key },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) colors.textPrimary else colors.textSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showTimePicker) {
        val parts = time.split(":")
        val initHour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 19
        val initMin = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        val pickerState = rememberTimePickerState(
            initialHour = initHour,
            initialMinute = initMin,
            is24Hour = true
        )

        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = colors.surface,
            title = {
                Text(
                    text = "Chọn giờ",
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = pickerState)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        time = String.format(
                            Locale.US,
                            "%02d:%02d",
                            pickerState.hour,
                            pickerState.minute
                        )
                        showTimePicker = false
                    }
                ) {
                    Text("Chọn", color = colors.accentText, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Hủy", color = colors.textSecondary)
                }
            }
        )
    }
}
