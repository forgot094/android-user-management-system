package com.example.myfirstapp

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// 请求体：注册和登录都只需要账号密码两个字段
data class AuthBody(val account: String, val password: String)

// 通用响应：注册接口返回 success + message
data class CommonResult(val success: Boolean = false, val message: String = "")

// 登录响应：多返回了 account 和 role
data class LoginResult(
    val success: Boolean = false,
    val account: String = "",
    val role: String = "user",
    val message: String = ""
)

// 列表项：对应 /users 返回数组里的每个对象
data class UserItem(val id: Int = 0, val account: String = "", val role: String = "user")

// 修改密码的请求体：只需要新密码一个字段
data class PasswordBody(val password: String)

// 管理员新增账号的请求体：账号、密码、角色
data class CreateUserBody(val account: String, val password: String, val role: String = "user")

// 接口声明：只写"地址 + 方法 + 参数 + 返回类型"，不写实现
interface ApiService {

    @GET("users")
    suspend fun getUsers(): List<UserItem>

    // 管理员新增账号（可指定角色），与用户自助注册的 /register 是两回事
    @POST("users")
    suspend fun createUser(@Body body: CreateUserBody): CommonResult

    @POST("register")
    suspend fun register(@Body body: AuthBody): CommonResult

    @POST("login")
    suspend fun login(@Body body: AuthBody): LoginResult

    // {id} 会替换成实际的数字，比如 deleteUser(3) → DELETE /users/3
    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") id: Int): CommonResult

    // PUT 是"修改"语义，改密码走 PUT /users/3/password
    @PUT("users/{id}/password")
    suspend fun updatePassword(@Path("id") id: Int, @Body body: PasswordBody): CommonResult
}
