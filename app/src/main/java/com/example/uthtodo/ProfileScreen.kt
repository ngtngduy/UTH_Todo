package com.example.uthtodo

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.uthtodo.components.GoogleGBadge
import com.example.uthtodo.model.DateHelper
import com.example.uthtodo.ui.theme.UthTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    taskViewModel: TaskViewModel,
    userViewModel: UserViewModel,
    backLabel: String = "Cài đặt",
    onLogoutClick: () -> Unit,
    onBackClick: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val colors = UthTheme.colors
    val context = LocalContext.current
    val webClientId = stringResource(R.string.default_web_client_id)
    val scope = rememberCoroutineScope()

    val userState by userViewModel.uiState.collectAsStateWithLifecycle()
    val totalDone by taskViewModel.totalDoneCount.collectAsStateWithLifecycle()
    val totalPending by taskViewModel.totalPendingCount.collectAsStateWithLifecycle()
    val completionRate by taskViewModel.completionRate.collectAsStateWithLifecycle()

    var isLinkingGoogle by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onBackClick() }
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = backLabel,
                        tint = colors.accentText,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = backLabel,
                        fontSize = 16.sp,
                        color = colors.accentText,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = "Hồ sơ",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = colors.textPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            userViewModel.signOut()
                            onShowToast("Đã đăng xuất")
                            onLogoutClick()
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Đăng xuất",
                            tint = colors.destructive,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Đăng xuất",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = colors.destructive
                        )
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
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // 1. 88dp Circular Avatar
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(colors.avatarBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = userState.initials,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.avatarFg
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Account name & subtitle
            Text(
                text = userState.name,
                color = colors.textPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = userState.email,
                color = colors.textSecondary,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Google Linked Badge OR Link Google Button
            if (userState.isGoogleLinked) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.successBg)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = colors.successFg,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Đã liên kết tài khoản Google",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.successFg
                        )
                    }
                }
            } else {
                OutlinedButton(
                    onClick = {
                        if (isLinkingGoogle) return@OutlinedButton
                        isLinkingGoogle = true
                        scope.launch {
                            try {
                                val token = getGoogleToken(context, webClientId)
                                val credential = GoogleAuthProvider.getCredential(token, null)
                                val auth = runCatching { Firebase.auth }.getOrNull()
                                val user = auth?.currentUser

                                if (user != null && user.isAnonymous) {
                                    user.linkWithCredential(credential)
                                        .addOnCompleteListener { task ->
                                            isLinkingGoogle = false
                                            if (task.isSuccessful) {
                                                userViewModel.refreshFromFirebase()
                                                val email = task.result.user?.email.orEmpty()
                                                onShowToast(
                                                    if (email.isNotBlank()) "Đã đăng nhập: $email"
                                                    else "Đã liên kết tài khoản Google"
                                                )
                                            } else {
                                                val ex = task.exception
                                                if (ex is FirebaseAuthUserCollisionException) {
                                                    auth.signInWithCredential(credential)
                                                        .addOnCompleteListener { signInTask ->
                                                            if (signInTask.isSuccessful) {
                                                                userViewModel.refreshFromFirebase()
                                                                val email = signInTask.result.user?.email.orEmpty()
                                                                onShowToast(
                                                                    if (email.isNotBlank()) "Đã đăng nhập: $email"
                                                                    else "Đã chuyển sang tài khoản Google"
                                                                )
                                                            } else {
                                                                onShowToast("Đăng nhập Google thất bại")
                                                            }
                                                        }
                                                } else {
                                                    onShowToast("Liên kết Google thất bại")
                                                }
                                            }
                                        }
                                } else if (auth != null) {
                                    auth.signInWithCredential(credential)
                                        .addOnCompleteListener { task ->
                                            isLinkingGoogle = false
                                            if (task.isSuccessful) {
                                                userViewModel.refreshFromFirebase()
                                                val email = task.result.user?.email.orEmpty()
                                                onShowToast(
                                                    if (email.isNotBlank()) "Đã đăng nhập: $email"
                                                    else "Đăng nhập Google thành công"
                                                )
                                            } else {
                                                onShowToast("Đăng nhập Google thất bại")
                                            }
                                        }
                                } else {
                                    isLinkingGoogle = false
                                    onShowToast("Không thể kết nối Google")
                                }
                            } catch (e: Exception) {
                                isLinkingGoogle = false
                                Log.e("AUTH", "Lỗi Google Sign-In: ${e.message}", e)
                                onShowToast("Không thể kết nối Google")
                            }
                        }
                    },
                    enabled = !isLinkingGoogle,
                    modifier = Modifier.height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.surface,
                        contentColor = colors.textPrimary
                    )
                ) {
                    GoogleGBadge(size = 20.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isLinkingGoogle) "Đang kết nối…" else "Liên kết Google",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 4. 3-Column Stats Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileStatCard(
                    modifier = Modifier.weight(1f),
                    number = totalDone.toString(),
                    label = "Việc đã xong"
                )
                ProfileStatCard(
                    modifier = Modifier.weight(1f),
                    number = totalPending.toString(),
                    label = "Đang chờ"
                )
                ProfileStatCard(
                    modifier = Modifier.weight(1f),
                    number = "$completionRate%",
                    label = "Hoàn thành"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Weekly Bar Chart Card ("Tuần này" / "Việc xong mỗi ngày")
            val todayIdx = remember { DateHelper.todayWeekDayIndex() }
            val days = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tuần này",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Việc xong mỗi ngày",
                            fontSize = 13.sp,
                            color = colors.textSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        days.forEachIndexed { index, dayLabel ->
                            val isToday = index == todayIdx
                            val isPast = index < todayIdx
                            val barHeight = when {
                                isToday -> (24 + (totalDone.coerceAtMost(5) * 10)).dp
                                isPast -> listOf(44.dp, 32.dp, 54.dp, 38.dp, 48.dp, 28.dp)[index % 6]
                                else -> 6.dp
                            }
                            val barColor = when {
                                isToday -> colors.accent
                                isPast -> colors.accent.copy(alpha = 0.40f)
                                else -> colors.subtleBg
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .height(barHeight)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(barColor)
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = dayLabel,
                                    fontSize = 12.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isToday) colors.textPrimary else colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ProfileStatCard(
    modifier: Modifier = Modifier,
    number: String,
    label: String
) {
    val colors = UthTheme.colors
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = number,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                color = colors.textSecondary,
                maxLines = 1
            )
        }
    }
}
