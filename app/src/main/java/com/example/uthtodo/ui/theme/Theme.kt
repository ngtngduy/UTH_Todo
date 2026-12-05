package com.example.uthtodo.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val LocalUthColors = staticCompositionLocalOf { uthLightColors(AppAccent.BLUE) }

object UthTheme {
    val colors: UthColors
        @Composable
        get() = LocalUthColors.current
}

@Composable
fun UTHTodoTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    accent: AppAccent = AppAccent.BLUE,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> systemDark
    }

    val uthColors = if (darkTheme) uthDarkColors(accent) else uthLightColors(accent)

    val materialColorScheme = if (darkTheme) {
        darkColorScheme(
            primary = uthColors.accent,
            onPrimary = Color.White,
            background = uthColors.background,
            onBackground = uthColors.textPrimary,
            surface = uthColors.surface,
            onSurface = uthColors.textPrimary,
            surfaceVariant = uthColors.subtleBg,
            onSurfaceVariant = uthColors.textSecondary,
            outline = uthColors.border,
            error = uthColors.destructive
        )
    } else {
        lightColorScheme(
            primary = uthColors.accent,
            onPrimary = Color.White,
            background = uthColors.background,
            onBackground = uthColors.textPrimary,
            surface = uthColors.surface,
            onSurface = uthColors.textPrimary,
            surfaceVariant = uthColors.subtleBg,
            onSurfaceVariant = uthColors.textSecondary,
            outline = uthColors.border,
            error = uthColors.destructive
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalUthColors provides uthColors) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = Typography,
            content = content
        )
    }
}
