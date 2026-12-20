package com.example.a12026_12_18

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.a12026_12_18.ui.enums.CurrentScreen
import com.example.a12026_12_18.ui.models.Pergunta
import com.example.a12026_12_18.ui.repository.DataRepo
import com.example.a12026_12_18.ui.screens.GeniusPlayScreen
import com.example.a12026_12_18.ui.screens.HomeScreen
import com.example.a12026_12_18.ui.screens.MemoCheckScreen
import com.example.a12026_12_18.ui.screens.QuizMyBrainScreen
import com.example.a12026_12_18.ui.theme.A120261218Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A120261218Theme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {

    val context = LocalContext.current

    var currentScreen by rememberSaveable() { mutableStateOf(CurrentScreen.QUIZMYBRAIN) }

    var screenAnterior by rememberSaveable() { mutableStateOf<CurrentScreen>(CurrentScreen.HOME) }

    var questoes by rememberSaveable() { mutableStateOf<List<Pergunta>>(emptyList()) }

    LaunchedEffect(Unit) {
        questoes = DataRepo.loadJson(context).perguntas

    }

    when(currentScreen) {

        CurrentScreen.HOME -> {
            HomeScreen()
        }

        CurrentScreen.QUIZMYBRAIN -> {
            QuizMyBrainScreen(
                questoes = questoes,
                onBack = {
                    currentScreen = screenAnterior
                }
            )
        }

        CurrentScreen.GENIUSPLAY -> {
            GeniusPlayScreen()
        }

        CurrentScreen.MEMOCHECK -> {
            MemoCheckScreen()
        }
    }
}