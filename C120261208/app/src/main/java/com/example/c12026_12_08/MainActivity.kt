package com.example.c12026_12_08

import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.c12026_12_08.ui.enums.CurrentScreen
import com.example.c12026_12_08.ui.preferences.AppPreferences
import com.example.c12026_12_08.ui.screens.LoginScreen
import com.example.c12026_12_08.ui.screens.SplashScreen
import com.example.c12026_12_08.ui.theme.C120261208Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            C120261208Theme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot(){

    val context = LocalContext.current
    val activity = context as? Activity

    val scope = rememberCoroutineScope()

    var currentScreen by rememberSaveable() { mutableStateOf(CurrentScreen.SPLASH) }
    val preferences by remember { mutableStateOf(AppPreferences(context)) }


    if (activity!= null){

        LaunchedEffect(Unit) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }

    }

    when(currentScreen) {

        CurrentScreen.SPLASH -> {
            SplashScreen(
                preferences = preferences,
                onSplashEnd = {
                    currentScreen = CurrentScreen.LOGIN
                }
            )
        }

        CurrentScreen.LOGIN -> {
            LoginScreen(
                context = context,
                onLogin = {
                    currentScreen = CurrentScreen.HOME
                }
            )
        }

        CurrentScreen.HOME -> TODO()
        CurrentScreen.PERFIL -> TODO()

    }
}