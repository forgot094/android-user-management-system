package com.example.myfirstapp


data class User(
    val account: String,
    var password: String,
    val role: String = "user"
)