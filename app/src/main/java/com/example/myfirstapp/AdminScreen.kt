package com.example.myfirstapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun AdminScreen(
    account: String,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var users by remember { mutableStateOf<List<UserItem>>(emptyList()) }
    var message by remember { mutableStateOf("") }
    // 提示分成功与失败两种颜色，成功用主题色，失败用错误色
    var messageIsError by remember { mutableStateOf(true) }
    var pendingDelete by remember { mutableStateOf<UserItem?>(null) }
    var passwordTarget by remember { mutableStateOf<UserItem?>(null) }
    var newPassword by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var newAccount by remember { mutableStateOf("") }
    var newPwd by remember { mutableStateOf("") }
    var newIsAdmin by remember { mutableStateOf(false) }
    var refreshKey by remember { mutableStateOf(0) }
    // 列表正在从数据库取数据时显示"加载中"，避免打开后台先看到一片空白
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    fun showMsg(text: String, isError: Boolean) {
        message = text
        messageIsError = isError
    }

    LaunchedEffect(refreshKey) {
        loading = true
        try {
            // 只刷新列表，不清空提示，否则刚弹出的"新增成功"会被立刻抹掉
            users = Network.api.getUsers()
        } catch (e: Exception) {
            showMsg("加载失败：${e.message}", true)
        } finally {
            loading = false
        }
    }

    // 按角色分成两组，对应"用户账号管理"与"管理员账号管理"两项要求
    val admins = users.filter { it.role == "admin" }
    val normalUsers = users.filter { it.role != "admin" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "管理后台",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(text = "当前管理员：$account")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Button(onClick = {
                newAccount = ""
                newPwd = ""
                newIsAdmin = false
                showAddDialog = true
            }) {
                Text("新增账号")
            }
        }
        if (message.isNotEmpty()) {
            Text(
                text = message,
                color = if (messageIsError) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
        }
        if (loading) {
            Text(
                text = "正在加载账号列表…",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                item {
                    Text(
                        text = "管理员账号（${admins.size}）",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                //保护管理员
                items(admins) { user ->
                    AccountRow(
                        user = user,
                        currentAccount = account,
                        onDelete = { pendingDelete = user },
                        onChangePassword = {
                            passwordTarget = user
                            newPassword = ""
                        },
                        onBlockedDelete = { showMsg("不能删除当前登录的管理员账号", true) }
                    )
                }
                if (admins.isEmpty()) {
                    item {
                        Text(
                            text = "暂无管理员账号，可点右上角「新增账号」添加",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
                item {
                    Text(
                        text = "用户账号（${normalUsers.size}）",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                    )
                }
                items(normalUsers) { user ->
                    AccountRow(
                        user = user,
                        currentAccount = account,
                        onDelete = { pendingDelete = user },
                        onChangePassword = {
                            passwordTarget = user
                            newPassword = ""
                        },
                        onBlockedDelete = { showMsg("不能删除当前登录的管理员账号", true) }
                    )
                }
                if (normalUsers.isEmpty()) {
                    item {
                        Text(
                            text = "暂无用户账号，可点右上角「新增账号」添加",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("退出登录")
        }
    }

    // 新增账号弹窗
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("新增账号") },
            text = {
                Column {
                    OutlinedTextField(
                        value = newAccount,
                        onValueChange = { newAccount = it },
                        label = { Text("账号") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newPwd,
                        onValueChange = { newPwd = it },
                        label = { Text("密码") },
                        singleLine = true
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        Text(text = "设为管理员", modifier = Modifier.weight(1f))
                        Switch(
                            checked = newIsAdmin,
                            onCheckedChange = { newIsAdmin = it }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val accountError = Validation.checkAccount(newAccount)
                    val passwordError = Validation.checkPassword(newPwd)
                    if (accountError != null) {
                        showMsg(accountError, true)
                    } else if (passwordError != null) {
                        showMsg(passwordError, true)
                    } else {
                        val role = if (newIsAdmin) "admin" else "user"
                        showAddDialog = false
                        scope.launch {
                            try {
                                val result = Network.api.createUser(
                                    CreateUserBody(newAccount, newPwd, role)
                                )
                                if (result.success) {
                                    refreshKey = refreshKey + 1
                                }
                                showMsg(result.message, !result.success)
                            } catch (e: Exception) {
                                showMsg("连接服务器失败：${e.message}", true)
                            }
                        }
                    }
                }) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    // 删除二次确认
    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("确认删除") },
            text = { Text("确定要删除账号「${target.account}」吗？删除后无法恢复。") },
            confirmButton = {
                TextButton(onClick = {
                    pendingDelete = null
                    scope.launch {
                        try {
                            val result = Network.api.deleteUser(target.id)
                            if (result.success) {
                                refreshKey = refreshKey + 1
                            }
                            showMsg(result.message, !result.success)
                        } catch (e: Exception) {
                            showMsg("连接服务器失败：${e.message}", true)
                        }
                    }
                }) {
                    Text("删除")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("取消")
                }
            }
        )
    }

    // 修改密码
    passwordTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { passwordTarget = null },
            title = { Text("修改密码") },
            text = {
                Column {
                    Text("账号：${target.account}")
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("新密码") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val checkError = Validation.checkPassword(newPassword)
                    if (checkError != null) {
                        showMsg(checkError, true)
                    } else {
                        // 先把要提交的密码存下来，因为 launch 是异步的，
                        // 下面清空状态会先执行，协程再读 newPassword 就是空的了
                        val pwd = newPassword
                        passwordTarget = null
                        newPassword = ""
                        scope.launch {
                            try {
                                val result = Network.api.updatePassword(target.id, PasswordBody(pwd))
                                showMsg(result.message, !result.success)
                            } catch (e: Exception) {
                                showMsg("连接服务器失败：${e.message}", true)
                            }
                        }
                    }
                }) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { passwordTarget = null; newPassword = "" }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun AccountRow(
    user: UserItem,
    currentAccount: String,
    onDelete: () -> Unit,
    onChangePassword: () -> Unit,
    onBlockedDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = user.account, modifier = Modifier.weight(1f))
        Text(text = user.role, modifier = Modifier.weight(1f))
        TextButton(onClick = onChangePassword) {
            Text("改密码")
        }
        TextButton(onClick = {
            if (user.account == currentAccount) onBlockedDelete() else onDelete()
        }) {
            Text("删除")
        }
    }
    HorizontalDivider()
}
