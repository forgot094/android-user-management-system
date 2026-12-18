package com.example.myfirstapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myfirstapp.ui.theme.MyFirstAppTheme
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onSwitchToRegister: () -> Unit,
    onLoginSuccess: (account: String, role: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "用户登录",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = username,
            onValueChange = { username = it},
            label = { Text("账号")},
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it},
            label = { Text("密码")},
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation()

        )
        Button(
            onClick = {
                if (username.isBlank() || password.isBlank()) {
                    message = "账号或密码不能为空"
                } else {
                    // 发请求是耗时操作，不能在主线程做，必须放进协程
                    scope.launch {
                        loading = true
                        message = ""
                        try {
                            // 真正调后端：POST /login，body 里带账号密码
                            val result = Network.api.login(AuthBody(username, password))
                            if (result.success) {
                                // 后端说登录成功，把数据库里的账号和角色回传给 MainActivity
                                onLoginSuccess(result.account, result.role)
                            } else {
                                message = result.message
                            }
                        } catch (e: Exception) {
                            // 连不上服务端（模拟器没联网、服务没开、端口不通都走这里）
                            message = "连接服务器失败：${e.message}"
                        } finally {
                            loading = false
                        }
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (loading) "登录中…" else "登录")
        }
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error
        )
                TextButton(onClick = onSwitchToRegister) {
                    Text("去注册")
                }
    }
}



    @Preview(showBackground = true)
    @Composable
    fun LoginScreenPreview() {
        MyFirstAppTheme() {
            LoginScreen(
                onSwitchToRegister = {},
                onLoginSuccess = { _, _ -> },
                modifier = Modifier
            )
        }
    }
