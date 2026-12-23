package com.example.c12026_12_22

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.c12026_12_22.ui.screens.ResumoScreen
import com.example.c12026_12_22.ui.screens.SplashScreen
import com.example.c12026_12_22.ui.theme.C120261222Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var screen by remember { mutableStateOf("splash") }
            C120261222Theme {

                when(screen){
                    "resumo" -> ResumoScreen()
                    "splash" -> SplashScreen { screen = "resumo" }
                }
            }
        }
    }
}
