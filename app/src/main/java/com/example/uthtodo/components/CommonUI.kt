package com.example.uthtodo.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uthtodo.ui.theme.UthTheme

/**
 * Exact vector recreation of the UTH Todo app logo (viewBox 0 0 100 100):
 * Rounded square with checked circle + top line and unchecked circle + bottom line.
 */
@Composable
fun UthTodoLogo(
    size: Dp,
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    inverted: Boolean = false
) {
    val colors = UthTheme.colors
    val containerColor = if (inverted) Color.White else colors.accent
    val fgColor = if (inverted) colors.accent else Color.White
    val checkColor = if (inverted) Color.White else colors.accent

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            fun sx(v: Float) = v / 100f * w
            fun sy(v: Float) = v / 100f * h

            // Top checked circle (31, 37, r=9.5)
            drawCircle(
                color = fgColor,
                radius = sx(9.5f),
                center = Offset(sx(31f), sy(37f))
            )
            // Checkmark inside top circle
            val checkPath = Path().apply {
                moveTo(sx(26.8f), sy(37.2f))
                lineTo(sx(29.8f), sy(40.2f))
                lineTo(sx(35.6f), sy(34.0f))
            }
            drawPath(
                path = checkPath,
                color = checkColor,
                style = Stroke(
                    width = sx(3.2f),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
            // Top horizontal pill line (x=47, y=33.5, w=27, h=7)
            drawRoundRect(
                color = fgColor,
                topLeft = Offset(sx(47f), sy(33.5f)),
                size = Size(sx(27f), sy(7f)),
                cornerRadius = CornerRadius(sx(3.5f), sy(3.5f))
            )

            // Bottom unchecked circle (31, 63, r=7.8, stroke)
            drawCircle(
                color = fgColor.copy(alpha = 0.58f),
                radius = sx(7.8f),
                center = Offset(sx(31f), sy(63f)),
                style = Stroke(width = sx(3.2f))
            )
            // Bottom horizontal pill line (x=47, y=59.5, w=18, h=7)
            drawRoundRect(
                color = fgColor.copy(alpha = 0.48f),
                topLeft = Offset(sx(47f), sy(59.5f)),
                size = Size(sx(18f), sy(7f)),
                cornerRadius = CornerRadius(sx(3.5f), sy(3.5f))
            )
        }
    }
}

@Composable
fun GoogleGBadge(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    val colors = UthTheme.colors
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(1.dp, colors.border, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "G",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textSecondary
        )
    }
}

@Composable
fun CategoryPill(
    category: String,
    modifier: Modifier = Modifier
) {
    val colors = UthTheme.colors
    val isStudy = category == "study"
    val bgColor = if (isStudy) colors.studyBg else colors.lifeBg
    val textColor = if (isStudy) colors.studyFg else colors.lifeFg
    val textLabel = if (isStudy) "Học tập" else "Cuộc sống"

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = textLabel,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}

@Composable
fun PriorityPill(
    priority: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val colors = UthTheme.colors
    val isHigh = priority.equals("high", ignoreCase = true)
    val bgColor = if (isHigh) colors.highPriorityBg else colors.subtleBg
    val textColor = if (isHigh) colors.highPriorityFg else colors.textSecondary
    val label = if (compact) {
        "Gấp"
    } else {
        when (priority.lowercase()) {
            "high" -> "Ưu tiên cao"
            "low" -> "Ưu tiên thấp"
            else -> "Ưu tiên vừa"
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = if (compact) 3.dp else 4.dp)
    ) {
        Text(
            text = label,
            fontSize = if (compact) 11.sp else 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}

@Composable
fun CircularCheckbox(
    checked: Boolean,
    onCheckedChange: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 26.dp
) {
    val colors = UthTheme.colors
    val bg by animateColorAsState(
        targetValue = if (checked) colors.accent else Color.Transparent,
        animationSpec = tween(150),
        label = "circleCheckBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) colors.accent else colors.uncheckedBorder,
        animationSpec = tween(150),
        label = "circleCheckBorder"
    )

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .border(BorderStroke(1.8.dp, borderColor), CircleShape)
            .clickable { onCheckedChange() },
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Hoàn thành",
                tint = Color.White,
                modifier = Modifier.size(size * 0.62f)
            )
        }
    }
}

@Composable
fun RoundedSquareCheckbox(
    checked: Boolean,
    onCheckedChange: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp
) {
    val colors = UthTheme.colors
    val shape = RoundedCornerShape(6.dp)
    val bg by animateColorAsState(
        targetValue = if (checked) colors.accent else Color.Transparent,
        animationSpec = tween(150),
        label = "sqCheckBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) colors.accent else colors.uncheckedBorder,
        animationSpec = tween(150),
        label = "sqCheckBorder"
    )

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(bg)
            .border(BorderStroke(1.6.dp, borderColor), shape)
            .clickable { onCheckedChange() },
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Hoàn thành",
                tint = Color.White,
                modifier = Modifier.size(size * 0.68f)
            )
        }
    }
}

@Composable
fun IosSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = UthTheme.colors
    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.switchOnTrack else colors.switchOffTrack,
        animationSpec = tween(180),
        label = "iosSwitchTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = tween(180),
        label = "iosSwitchThumb"
    )
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .width(51.dp)
            .height(31.dp)
            .clip(CircleShape)
            .background(trackColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(27.dp)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Composable
fun AppBottomBar(
    currentRoute: String,
    unreadNotificationsCount: Int = 0,
    onNavigate: (String) -> Unit,
    onAddClick: () -> Unit
) {
    val colors = UthTheme.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(
            color = colors.navBorder,
            thickness = 1.dp,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                icon = Icons.Outlined.Home,
                label = "Trang chủ",
                isSelected = currentRoute == "home",
                onClick = { onNavigate("home") },
                modifier = Modifier.weight(1f)
            )
            BottomNavItem(
                icon = Icons.AutoMirrored.Outlined.FormatListBulleted,
                label = "Danh sách",
                isSelected = currentRoute == "taskList",
                onClick = { onNavigate("taskList") },
                modifier = Modifier.weight(1f)
            )

            // Spacer slot for elevated center FAB
            Spacer(modifier = Modifier.width(68.dp))

            BottomNavItem(
                icon = Icons.Outlined.Notifications,
                label = "Thông báo",
                isSelected = currentRoute == "notifications",
                showBadge = unreadNotificationsCount > 0,
                onClick = { onNavigate("notifications") },
                modifier = Modifier.weight(1f)
            )
            BottomNavItem(
                icon = Icons.Outlined.Tune,
                label = "Cài đặt",
                isSelected = currentRoute == "settings",
                onClick = { onNavigate("settings") },
                modifier = Modifier.weight(1f)
            )
        }

        // Elevated center "+" FAB (56dp, protruding above the bar)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-16).dp)
                .size(56.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = colors.accent.copy(alpha = 0.45f),
                    spotColor = colors.accent.copy(alpha = 0.45f)
                )
                .clip(CircleShape)
                .background(colors.accent)
                .clickable { onAddClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Thêm việc mới",
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showBadge: Boolean = false
) {
    val colors = UthTheme.colors
    val tint = if (isSelected) colors.accentText else colors.textSecondary
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() }
            .padding(vertical = 6.dp)
    ) {
        Box {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(23.dp)
            )
            if (showBadge) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(colors.unreadDot)
                        .align(Alignment.TopEnd)
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = tint,
            maxLines = 1
        )
    }
}

@Composable
fun UthToastOverlay(
    message: String?,
    modifier: Modifier = Modifier
) {
    val colors = UthTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 12.dp, start = 24.dp, end = 24.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = message != null,
            enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { -it },
            exit = fadeOut(tween(180)) + slideOutVertically(tween(200)) { -it }
        ) {
            if (message != null) {
                Box(
                    modifier = Modifier
                        .shadow(8.dp, RoundedCornerShape(999.dp))
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.toastBg)
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = message,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
