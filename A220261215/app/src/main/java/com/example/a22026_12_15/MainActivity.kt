package com.example.a22026_12_15

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.a22026_12_15.ui.enums.CurrentScreen
import com.example.a22026_12_15.ui.screens.MapScreen
import com.example.a22026_12_15.ui.screens.MapaConteudo
import com.example.a22026_12_15.ui.theme.A220261215Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A220261215Theme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {

    val context = LocalContext.current

    var currentScreen by remember {
        mutableStateOf(CurrentScreen.MAPA)
    }

    var idEscola by remember {
        mutableStateOf<String?>(null)
    }

    val historico = remember {
        mutableStateListOf<Pair<CurrentScreen, String?>>()
    }

    fun abrirTela(tela: CurrentScreen, id: String? = null) {
        historico.add(currentScreen to idEscola)

        idEscola = id
        currentScreen = tela
    }


    fun voltar() {
        if (historico.isNotEmpty()) {
            val anterior = historico.removeAt(historico.lastIndex)

            currentScreen = anterior.first
            idEscola = anterior.second
        }
    }

    when (currentScreen) {
        CurrentScreen.INICIAL -> TODO()
        CurrentScreen.DETALHES -> TODO()
        CurrentScreen.MAPA -> {

            MapScreen(
                onBack = {
                    voltar()
                },
                onDetail = {
                    abrirTela(CurrentScreen.DETALHES,it.toString())
                }
            )

        }
    }
}