package com.example.myfirstapp

// 校验规则集中放一处，前端先拦一遍，后端同样规则再拦一遍（双保险）
object Validation {

    // ^ 开头 $ 结尾，[A-Za-z] 第一个必须是字母，后面 2-15 位允许字母数字下划线
    private val accountRegex = Regex("^[A-Za-z][A-Za-z0-9_]{2,15}$")

    // 返回 null 表示通过，返回字符串表示错误原因
    fun checkAccount(account: String): String? {
        if (account.isBlank()) return "账号不能为空"
        if (!accountRegex.matches(account)) return "账号需为3-16位，字母开头，只能含字母、数字、下划线"
        return null
    }

    fun checkPassword(password: String): String? {
        if (password.isBlank()) return "密码不能为空"
        if (password.length < 6 || password.length > 32) return "密码长度需为6-32位"
        return null
    }

    fun checkConfirm(password: String, confirm: String): String? {
        if (confirm.isBlank()) return "请再次输入密码"
        if (password != confirm) return "两次输入的密码不一致"
        return null
    }
}
