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
fun RegisterScreen(
    onSwitchToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var message by remember { mutableStateOf("") }
    // 成功提示与失败提示用不同颜色
    var messageIsError by remember { mutableStateOf(true) }
    var account by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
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
            text = "用户注册",
            style = MaterialTheme.typography.headlineMedium
        )
        OutlinedTextField(
            value = account,
            onValueChange = { account = it },
            label = { Text("账号") },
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
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it},
            label = { Text("确认密码")},
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            visualTransformation =  PasswordVisualTransformation()
        )
        Button(
            onClick = {
                // 本地先校验一遍，规则和 Validation 里完全一致
                val accountError = Validation.checkAccount(account)
                val passwordError = Validation.checkPassword(password)
                val confirmError = Validation.checkConfirm(password, confirmPassword)
                if (accountError != null) {
                    message = accountError; messageIsError = true
                } else if (passwordError != null) {
                    message = passwordError; messageIsError = true
                } else if (confirmError != null) {
                    message = confirmError; messageIsError = true
                } else {
                    // 查重不用本地做了，后端会查数据库，重复就返回"该账号已被注册"
                    scope.launch {
                        loading = true
                        message = ""
                        try {
                            val result = Network.api.register(AuthBody(account, password))
                            message = result.message
                            messageIsError = !result.success
                            if (result.success) {
                                account = ""
                                password = ""
                                confirmPassword = ""
                            }
                        } catch (e: Exception) {
                            message = "连接服务器失败：${e.message}"
                            messageIsError = true
                        } finally {
                            loading = false
                        }
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (loading) "注册中…" else "注册")
        }
        Text(
            text = message,
            color = if (messageIsError) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.primary
            }
        )
        TextButton(onClick = onSwitchToLogin) {
            Text("去登录")
        }
    }
}


@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    MyFirstAppTheme() {
            RegisterScreen(
                onSwitchToLogin = {},
                modifier = Modifier
            )
    }
}
