package com.example.uthtodo

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uthtodo.components.GoogleGBadge
import com.example.uthtodo.components.UthTodoLogo
import com.example.uthtodo.ui.theme.UthTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    userViewModel: UserViewModel,
    onShowToast: (String) -> Unit,
    onLoginSuccess: () -> Unit
) {
    val colors = UthTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val webClientId = stringResource(R.string.default_web_client_id)

    var isConnectingGoogle by remember { mutableStateOf(false) }
    var isConnectingGuest by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.authBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp, vertical = 24.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = colors.accent.copy(alpha = 0.35f),
                    spotColor = colors.accent.copy(alpha = 0.35f)
                )
            ) {
                UthTodoLogo(
                    size = 88.dp,
                    cornerRadius = 22.dp
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Chào mừng đến với\nUTH Todo",
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                lineHeight = 38.sp,
                color = colors.textPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Đăng nhập để lưu công việc và đồng bộ trên mọi thiết bị của bạn.",
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = colors.textSecondary
            )
        }

        // Google Sign-In button
        OutlinedButton(
            onClick = {
                if (isConnectingGoogle || isConnectingGuest) return@OutlinedButton
                isConnectingGoogle = true
                scope.launch {
                    try {
                        val token = getGoogleToken(context, webClientId)
                        val credential = GoogleAuthProvider.getCredential(token, null)
                        Firebase.auth.signInWithCredential(credential)
                            .addOnCompleteListener { task ->
                                isConnectingGoogle = false
                                if (task.isSuccessful) {
                                    val user = Firebase.auth.currentUser
                                    val email = user?.email.orEmpty()
                                    userViewModel.refreshFromFirebase()
                                    onShowToast(
                                        if (email.isNotBlank()) "Đã đăng nhập: $email"
                                        else "Đăng nhập thành công"
                                    )
                                    onLoginSuccess()
                                } else {
                                    Log.e("AUTH", "Lỗi Firebase: ${task.exception?.message}")
                                    onShowToast("Đăng nhập Google thất bại")
                                }
                            }
                    } catch (e: Exception) {
                        isConnectingGoogle = false
                        Log.e("AUTH", "Lỗi Google: ${e.message}")
                        onShowToast("Không thể kết nối Google")
                    }
                }
            },
            enabled = !isConnectingGoogle && !isConnectingGuest,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, colors.border),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = colors.surface,
                contentColor = colors.textPrimary
            )
        ) {
            if (isConnectingGoogle) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = colors.accentText
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Đang kết nối…",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textSecondary
                )
            } else {
                GoogleGBadge()
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Tiếp tục với Google",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = colors.divider)
            Text(
                text = "hoặc",
                fontSize = 13.sp,
                color = colors.textSecondary,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = colors.divider)
        }

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            TextButton(
                onClick = {
                    if (isConnectingGoogle || isConnectingGuest) return@TextButton
                    isConnectingGuest = true
                    runCatching {
                        Firebase.auth.signInAnonymously()
                            .addOnCompleteListener {
                                isConnectingGuest = false
                                userViewModel.setGuestMode()
                                onLoginSuccess()
                            }
                    }.onFailure {
                        isConnectingGuest = false
                        userViewModel.setGuestMode()
                        onLoginSuccess()
                    }
                },
                modifier = Modifier.height(48.dp)
            ) {
                Text(
                    text = "Dùng thử không cần tài khoản",
                    fontSize = 16.sp,
                    color = colors.accentText,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Khi tiếp tục, bạn đồng ý với Điều khoản sử dụng và Chính sách quyền riêng tư của UTH Todo.",
            color = colors.textSecondary,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
