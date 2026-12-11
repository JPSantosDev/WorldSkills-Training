package com.example.c12026_12_11

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.c12026_12_11.ui.enums.CurrentScreen
import com.example.c12026_12_11.ui.screens.HomeScreen
import com.example.c12026_12_11.ui.screens.PerfilScreen
import com.example.c12026_12_11.ui.screens.ResumoScreen
import com.example.c12026_12_11.ui.theme.C120261211Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            C120261211Theme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {

    var currentScreen by remember { mutableStateOf(CurrentScreen.RESUMO) }

    val context = LocalContext.current

    when(currentScreen){
        CurrentScreen.HOME -> HomeScreen()
        CurrentScreen.RESUMO -> ResumoScreen(
            onNavigate = {
                currentScreen = it
            }
        )
        CurrentScreen.PERFIL -> PerfilScreen()
    }

}