package com.example.a12026_12_14

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.a12026_12_14.ui.enums.CurrentScreen
import com.example.a12026_12_14.ui.screens.MemoCheckScreen
import com.example.a12026_12_14.ui.screens.MemoCheckV2AuraProMax
import com.example.a12026_12_14.ui.theme.A120261214Theme

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A120261214Theme {
                AppRoot()
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.P)
@Composable
fun AppRoot(){
    var currentScreen by remember { mutableStateOf(CurrentScreen.MEMOCHECK) }

    val context = LocalContext.current

    when(currentScreen){
        CurrentScreen.MEMOCHECK -> {
            MemoCheckV2AuraProMax(
                onPontuacao = {

                },
                onVoltar = {

                },
            )
        }
    }

}
