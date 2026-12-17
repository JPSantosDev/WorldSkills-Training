package com.example.c12026_12_16

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import com.example.c12026_12_16.ui.ArtigoScreen
import com.example.c12026_12_16.ui.theme.C120261216Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            C120261216Theme {

                ArtigoScreen(
                    onBack = { },
                    alterarFonte = {  }
                )

            }
        }
    }
}

@Composable
fun AppRoot(){
    
    
    
}
