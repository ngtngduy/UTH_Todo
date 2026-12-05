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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.uthtodo.components.AppBottomBar
import com.example.uthtodo.components.IosSwitch
import com.example.uthtodo.ui.theme.AppAccent
import com.example.uthtodo.ui.theme.AppThemeMode
import com.example.uthtodo.ui.theme.UthTheme

@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel,
    userViewModel: UserViewModel,
    notificationViewModel: NotificationViewModel,
    onNavigateTab: (String) -> Unit,
    onNavigateToAddTask: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val colors = UthTheme.colors
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val userState by userViewModel.uiState.collectAsStateWithLifecycle()
    val unreadCount by notificationViewModel.unreadCount.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            AppBottomBar(
                currentRoute = "settings",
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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Header: "Cài đặt" + 44dp Avatar button -> Hồ sơ
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Cài đặt",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(colors.avatarBg)
                            .clickable { onNavigateToProfile() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userState.initials,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.avatarFg
                        )
                    }
                }
            }

            // 2. Section GIAO DIỆN
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel("GIAO DIỆN")

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // 3 Theme mini-preview cards: Sáng, Tối, Tự động
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ThemePreviewOption(
                                    mode = AppThemeMode.LIGHT,
                                    isSelected = settingsState.themeMode == AppThemeMode.LIGHT,
                                    onClick = { settingsViewModel.setThemeMode(AppThemeMode.LIGHT) },
                                    modifier = Modifier.weight(1f)
                                )
                                ThemePreviewOption(
                                    mode = AppThemeMode.DARK,
                                    isSelected = settingsState.themeMode == AppThemeMode.DARK,
                                    onClick = { settingsViewModel.setThemeMode(AppThemeMode.DARK) },
                                    modifier = Modifier.weight(1f)
                                )
                                ThemePreviewOption(
                                    mode = AppThemeMode.SYSTEM,
                                    isSelected = settingsState.themeMode == AppThemeMode.SYSTEM,
                                    onClick = { settingsViewModel.setThemeMode(AppThemeMode.SYSTEM) },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            HorizontalDivider(
                                color = colors.divider,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )

                            // Màu chủ đạo (4 swatches)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Màu chủ đạo",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textPrimary
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AppAccent.entries.forEach { accentOption ->
                                        val isSelected = settingsState.accent == accentOption
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .then(
                                                    if (isSelected) {
                                                        Modifier.border(
                                                            BorderStroke(2.dp, accentOption.primary),
                                                            CircleShape
                                                        )
                                                    } else {
                                                        Modifier
                                                    }
                                                )
                                                .clickable { settingsViewModel.setAccent(accentOption) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(if (isSelected) 24.dp else 26.dp)
                                                    .clip(CircleShape)
                                                    .background(accentOption.primary)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Section THÔNG BÁO
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel("THÔNG BÁO")

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            SettingsToggleRow(
                                title = "Nhắc việc",
                                subtitle = "Báo trước hạn chót 15 phút",
                                checked = settingsState.remindEnabled,
                                onCheckedChange = { settingsViewModel.setRemindEnabled(it) }
                            )
                            HorizontalDivider(color = colors.divider)
                            SettingsToggleRow(
                                title = "Âm thanh",
                                subtitle = "Phát âm khi có thông báo",
                                checked = settingsState.soundEnabled,
                                onCheckedChange = { settingsViewModel.setSoundEnabled(it) }
                            )
                            HorizontalDivider(color = colors.divider)
                            SettingsToggleRow(
                                title = "Tổng kết cuối ngày",
                                subtitle = "Gửi lúc 21:00 mỗi tối",
                                checked = settingsState.dailySummaryEnabled,
                                onCheckedChange = { settingsViewModel.setDailySummaryEnabled(it) }
                            )
                        }
                    }
                }
            }

            // 4. Section CHUNG
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel("CHUNG")

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            SettingsInfoRow(title = "Ngôn ngữ", value = "Tiếng Việt")
                            HorizontalDivider(color = colors.divider)
                            SettingsInfoRow(title = "Giới thiệu UTH Todo", value = "Phiên bản 1.0")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    val colors = UthTheme.colors
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = colors.textSecondary,
        letterSpacing = 0.4.sp
    )
}

@Composable
private fun ThemePreviewOption(
    mode: AppThemeMode,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = UthTheme.colors
    val shape = RoundedCornerShape(14.dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(shape)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .clip(shape)
                .border(
                    BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) colors.accentText else colors.border
                    ),
                    shape
                )
        ) {
            when (mode) {
                AppThemeMode.LIGHT -> MiniScreenPreview(isDark = false)
                AppThemeMode.DARK -> MiniScreenPreview(isDark = true)
                AppThemeMode.SYSTEM -> {
                    Row(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            MiniScreenPreview(isDark = false, isHalf = true)
                        }
                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            MiniScreenPreview(isDark = true, isHalf = true)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = mode.label,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (isSelected) colors.accentText else colors.textSecondary
        )
    }
}

@Composable
private fun MiniScreenPreview(
    isDark: Boolean,
    isHalf: Boolean = false
) {
    val bg = if (isDark) Color(0xFF000000) else Color(0xFFF5F5F7)
    val headerBar = if (isDark) Color(0xFF3A3A3C) else Color(0xFFC7C7CC)
    val cardBg = if (isDark) Color(0xFF242426) else Color(0xFFFFFFFF)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(horizontal = if (isHalf) 5.dp else 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(if (isHalf) 0.85f else 0.45f)
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(headerBar)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(cardBg)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(cardBg)
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = UthTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = colors.textSecondary
            )
        }
        IosSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun SettingsInfoRow(
    title: String,
    value: String
) {
    val colors = UthTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textPrimary
        )
        Text(
            text = value,
            fontSize = 15.sp,
            color = colors.textSecondary
        )
    }
}
