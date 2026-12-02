package com.example.a101_12_26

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
import com.example.a101_12_26.ui.enums.CurrentScreen
import com.example.a101_12_26.ui.models.Pergunta
import com.example.a101_12_26.ui.repository.DataRepository
import com.example.a101_12_26.ui.screens.GeniusPlay
import com.example.a101_12_26.ui.screens.HomeScreen
import com.example.a101_12_26.ui.screens.QuizMyBrain
import com.example.a101_12_26.ui.theme.A1011226Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A1011226Theme {
                GeniusPlay(
                    onVoltar = {  }
                )
            }
        }
    }
}



@Composable
fun AppRoot(){

    val ctx = LocalContext.current.applicationContext
    val questoes = remember { mutableStateListOf<Pergunta>() }
    var currentScreen by remember { mutableStateOf(CurrentScreen.QUIZ) }

    LaunchedEffect(Unit) {
        questoes.addAll(DataRepository.loadJson(ctx).perguntas)
    }

    when(currentScreen) {

        CurrentScreen.QUIZ -> QuizMyBrain (
            onBack = {},
            questoes = questoes
        )

        CurrentScreen.MULTIPLA -> {}

        CurrentScreen.MEMOCHECK -> {}

        CurrentScreen.HOME -> HomeScreen()
    }
}