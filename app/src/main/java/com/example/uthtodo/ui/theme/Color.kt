package com.example.uthtodo.ui.theme

import androidx.compose.ui.graphics.Color

enum class AppThemeMode(val id: String, val label: String) {
    LIGHT("light", "Sáng"),
    DARK("dark", "Tối"),
    SYSTEM("system", "Tự động");

    companion object {
        fun fromId(id: String?): AppThemeMode = entries.find { it.id == id } ?: LIGHT
    }
}

enum class AppAccent(
    val id: String,
    val label: String,
    val primary: Color,
    val darkAccentText: Color
) {
    BLUE("blue", "Xanh dương", Color(0xFF2F5BEA), Color(0xFF8FA8FF)),
    GREEN("green", "Xanh lá", Color(0xFF0F8A5F), Color(0xFF4ADE80)),
    ORANGE("orange", "Cam", Color(0xFFC2410C), Color(0xFFFB923C)),
    PURPLE("purple", "Tím", Color(0xFF7C3AED), Color(0xFFC4B5FD));

    companion object {
        fun fromId(id: String?): AppAccent = entries.find { it.id == id } ?: BLUE
    }
}

data class UthColors(
    val isDark: Boolean,
    val accent: Color,
    val accentText: Color,
    val accentSoftBg: Color,
    val background: Color,
    val authBackground: Color,
    val surface: Color,
    val subtleBg: Color,
    val divider: Color,
    val border: Color,
    val uncheckedBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val chevron: Color,
    val studyBg: Color,
    val studyFg: Color,
    val lifeBg: Color,
    val lifeFg: Color,
    val highPriorityBg: Color,
    val highPriorityFg: Color,
    val destructive: Color,
    val successBg: Color,
    val successFg: Color,
    val switchOnTrack: Color,
    val switchOffTrack: Color,
    val unreadDot: Color,
    val unreadRowBg: Color,
    val navBorder: Color,
    val avatarBg: Color,
    val avatarFg: Color,
    val chipSelectedBg: Color,
    val chipSelectedFg: Color,
    val toastBg: Color
)

fun uthLightColors(accent: AppAccent): UthColors = UthColors(
    isDark = false,
    accent = accent.primary,
    accentText = accent.primary,
    accentSoftBg = accent.primary.copy(alpha = 0.08f),
    background = Color(0xFFF5F5F7),
    authBackground = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    subtleBg = Color(0xFFE9E9EE),
    divider = Color(0xFFEDEDF0),
    border = Color(0xFFD8D8DE),
    uncheckedBorder = Color(0xFFC7C7CC),
    textPrimary = Color(0xFF1C1C1E),
    textSecondary = Color(0xFF6B6B70),
    textMuted = Color(0xFF8A8A8E),
    chevron = Color(0xFFAEAEB2),
    studyBg = Color(0xFFE6EDFF),
    studyFg = Color(0xFF1F4FD1),
    lifeBg = Color(0xFFFFEBD9),
    lifeFg = Color(0xFFA24A08),
    highPriorityBg = Color(0xFFFDE7E7),
    highPriorityFg = Color(0xFFB42318),
    destructive = Color(0xFFC4321F),
    successBg = Color(0xFFDDF5EA),
    successFg = Color(0xFF0F7A4F),
    switchOnTrack = Color(0xFF34C759),
    switchOffTrack = Color(0xFFD1D1D6),
    unreadDot = Color(0xFFE5484D),
    unreadRowBg = Color(0xFFF5F8FF),
    navBorder = Color(0xFFE5E5EA),
    avatarBg = Color(0xFFE6EDFF),
    avatarFg = Color(0xFF1F4FD1),
    chipSelectedBg = Color(0xFF1C1C1E),
    chipSelectedFg = Color(0xFFFFFFFF),
    toastBg = Color(0xEB1C1C1E)
)

fun uthDarkColors(accent: AppAccent): UthColors = UthColors(
    isDark = true,
    accent = accent.primary,
    accentText = accent.darkAccentText,
    accentSoftBg = accent.primary.copy(alpha = 0.20f),
    background = Color(0xFF000000),
    authBackground = Color(0xFF000000),
    surface = Color(0xFF1C1C1E),
    subtleBg = Color(0xFF2C2C2E),
    divider = Color(0xFF2C2C2E),
    border = Color(0xFF2C2C2E),
    uncheckedBorder = Color(0xFF5A5A5F),
    textPrimary = Color(0xFFF2F2F7),
    textSecondary = Color(0xFFA1A1A8),
    textMuted = Color(0xFF8E8E93),
    chevron = Color(0xFF636366),
    studyBg = Color(0xFF1E2A4D),
    studyFg = Color(0xFF9DB5FF),
    lifeBg = Color(0xFF3D2614),
    lifeFg = Color(0xFFFFB27A),
    highPriorityBg = Color(0xFF3D1C1C),
    highPriorityFg = Color(0xFFFF8A8A),
    destructive = Color(0xFFFF6B5B),
    successBg = Color(0xFF133325),
    successFg = Color(0xFF4ADE80),
    switchOnTrack = Color(0xFF34C759),
    switchOffTrack = Color(0xFF39393D),
    unreadDot = Color(0xFFE5484D),
    unreadRowBg = Color(0xFF162038),
    navBorder = Color(0xFF2C2C2E),
    avatarBg = Color(0xFF1E2A4D),
    avatarFg = Color(0xFF9DB5FF),
    chipSelectedBg = Color(0xFFF2F2F7),
    chipSelectedFg = Color(0xFF1C1C1E),
    toastBg = Color(0xF02C2C2E)
)
