package com.example.myfirstapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.myfirstapp.ui.theme.MyFirstAppTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyFirstAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    var screen by remember { mutableStateOf("login") }
                    var currentAccount by remember { mutableStateOf("") }
                    var currentRole by remember { mutableStateOf("user") }

                    if (screen == "login") {
                        LoginScreen(
                            onSwitchToRegister = { screen = "register" },
                            onLoginSuccess = { account, role ->
                                currentAccount = account
                                currentRole = role
                                screen = if (role == "admin") "admin" else "home"
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }else if (screen == "admin") {
                        AdminScreen(
                            account = currentAccount,
                            onLogout = {
                                screen = "login"
                                currentAccount = ""
                                currentRole = "user"
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }else if (screen == "home") {
                        HomeScreen(
                            account = currentAccount,
                            role = currentRole,
                            onLogout = {
                                screen = "login"
                                currentAccount = ""
                                currentRole = "user"
                            },
                            modifier =  Modifier.padding(innerPadding)
                        )
                    } else {
                        RegisterScreen(
                            onSwitchToLogin = { screen = "login" },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "你好，$name！",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyFirstAppTheme {
        Greeting("forgot123")
    }
}