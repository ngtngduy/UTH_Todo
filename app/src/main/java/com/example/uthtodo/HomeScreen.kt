package com.example.uthtodo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.uthtodo.components.AppBottomBar
import com.example.uthtodo.components.CategoryPill
import com.example.uthtodo.components.CircularCheckbox
import com.example.uthtodo.model.DateHelper
import com.example.uthtodo.model.Task
import com.example.uthtodo.ui.theme.UthTheme
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    taskViewModel: TaskViewModel,
    userViewModel: UserViewModel,
    notificationViewModel: NotificationViewModel,
    onNavigateTab: (String) -> Unit,
    onNavigateToTaskList: (String?) -> Unit,
    onNavigateToTaskDetail: (Int) -> Unit,
    onNavigateToAddTask: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val colors = UthTheme.colors
    val todayTasks by taskViewModel.todayTasks.collectAsStateWithLifecycle()
    val todayDoneCount by taskViewModel.todayDoneCount.collectAsStateWithLifecycle()
    val todayTotalCount by taskViewModel.todayTotalCount.collectAsStateWithLifecycle()
    val remainingStudy by taskViewModel.remainingStudyCount.collectAsStateWithLifecycle()
    val remainingLife by taskViewModel.remainingLifeCount.collectAsStateWithLifecycle()
    val userState by userViewModel.uiState.collectAsStateWithLifecycle()
    val unreadCount by notificationViewModel.unreadCount.collectAsStateWithLifecycle()

    val dateHeader = remember { DateHelper.todayVietnameseHeader() }

    val progressFraction = if (todayTotalCount > 0) {
        todayDoneCount.toFloat() / todayTotalCount.toFloat()
    } else 0f
    val progressPercent = (progressFraction * 100f).roundToInt()

    val encouragementText = when {
        todayTotalCount > 0 && todayDoneCount == todayTotalCount -> "Xong hết rồi, nghỉ ngơi thôi!"
        progressPercent >= 50 -> "Đã hơn nửa chặng, cố lên!"
        else -> "Bắt đầu từ việc nhỏ nhất nhé."
    }

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            AppBottomBar(
                currentRoute = "home",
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Header: 48dp Avatar + Date & Greeting + 44dp Bell with unread dot
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(colors.avatarBg)
                                .clickable { onNavigateToProfile() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = userState.initials,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.avatarFg
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = dateHeader,
                                fontSize = 14.sp,
                                color = colors.textSecondary
                            )
                            Text(
                                text = userState.greetingText,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Bell button
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(colors.surface)
                            .clickable { onNavigateTab("notifications") },
                        contentAlignment = Alignment.Center
                    ) {
                        Box {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Thông báo",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            if (unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(colors.unreadDot)
                                        .align(Alignment.TopEnd)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Today's Progress Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.accent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tiến độ hôm nay",
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$todayDoneCount/$todayTotalCount việc",
                                color = Color.White,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = encouragementText,
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        // 72dp Progress Ring
                        Box(
                            modifier = Modifier.size(72.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(72.dp)) {
                                val stroke = 7.dp.toPx()
                                drawArc(
                                    color = Color.White.copy(alpha = 0.28f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = stroke)
                                )
                                drawArc(
                                    color = Color.White,
                                    startAngle = -90f,
                                    sweepAngle = 360f * progressFraction,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                text = "$progressPercent%",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 3. Category Grid (2 columns, gap 12dp)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CategorySummaryCard(
                        title = "Học tập",
                        remainingText = "$remainingStudy việc còn lại",
                        icon = Icons.Outlined.School,
                        iconBg = colors.studyBg,
                        iconFg = colors.studyFg,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToTaskList("Học tập") }
                    )

                    CategorySummaryCard(
                        title = "Cuộc sống",
                        remainingText = "$remainingLife việc còn lại",
                        icon = Icons.Outlined.Home,
                        iconBg = colors.lifeBg,
                        iconFg = colors.lifeFg,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToTaskList("Cuộc sống") }
                    )
                }
            }

            // 4. Section "Việc hôm nay" + "Xem tất cả"
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Việc hôm nay",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Xem tất cả",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.accentText,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onNavigateToTaskList("Tất cả") }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }

            // 5. Today's tasks or empty state
            if (todayTasks.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Text(
                            text = "Hôm nay chưa có việc nào. Bấm + để thêm nhé.",
                            fontSize = 14.sp,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(todayTasks, key = { it.id }) { task ->
                    HomeTaskRow(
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
        }
    }
}

@Composable
private fun CategorySummaryCard(
    title: String,
    remainingText: String,
    icon: ImageVector,
    iconBg: Color,
    iconFg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = UthTheme.colors
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconFg,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = remainingText,
                fontSize = 13.sp,
                color = colors.textSecondary
            )
        }
    }
}

@Composable
private fun HomeTaskRow(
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
                    color = if (task.done) colors.textMuted else colors.textPrimary,
                    textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CategoryPill(category = task.category)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = task.time,
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Chi tiết",
                tint = colors.chevron,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
