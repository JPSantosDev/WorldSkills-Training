package com.example.a12026_12_08

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.a12026_12_08.ui.enums.CurrentScreen
import com.example.a12026_12_08.ui.models.Pergunta
import com.example.a12026_12_08.ui.repository.DataRepository
import com.example.a12026_12_08.ui.screens.QuizMyBrainScreen
import com.example.a12026_12_08.ui.theme.A120261208Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A120261208Theme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot(){

    val context = LocalContext.current

    val questoes = remember { mutableStateListOf<Pergunta>() }
    var currentScreen by remember { mutableStateOf(CurrentScreen.QUIZMYBRAIN) }


    LaunchedEffect(Unit) {
        questoes.addAll(DataRepository.loadJson(context))
    }

    when(currentScreen){
        CurrentScreen.QUIZMYBRAIN -> {
            QuizMyBrainScreen(
                questoes = questoes
            )

        }
    }
}