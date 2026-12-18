package com.example.myfirstapp

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// 整个 App 只有这一个 Retrofit 实例，所有请求都从这里出去
object Network {

    // 模拟器访问电脑上的服务，必须用 10.0.2.2，不能用 127.0.0.1
    private const val BASE_URL = "http://10.0.2.2:3000/"

    // by lazy：第一次用到时才创建，之后一直复用同一个
    val api: ApiService by lazy {
        Retrofit.Builder()//创建网络请求实例
            .baseUrl(BASE_URL)                                  // 服务器地址
            .addConverterFactory(GsonConverterFactory.create())  // 用 Gson 把 JSON 转成对象
            .build()
            .create(ApiService::class.java)                     // 按接口声明生成实现
    }
}
