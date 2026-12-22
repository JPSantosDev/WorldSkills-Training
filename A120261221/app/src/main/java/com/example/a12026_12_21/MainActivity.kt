package com.example.a12026_12_21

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
import com.example.a12026_12_21.ui.enums.CurrentScreen
import com.example.a12026_12_21.ui.screens.GeniusScreen
import com.example.a12026_12_21.ui.screens.resenhudo
import com.example.a12026_12_21.ui.theme.A120261221Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A120261221Theme {
                GeniusScreen()
            }
        }
    }
}


@Composable
fun AppRoot(){
    var currentScreen by remember { mutableStateOf(CurrentScreen.GENIUS) }


    when(currentScreen){
        CurrentScreen.GENIUS -> {
            GeniusScreen()
        }

    }
}

