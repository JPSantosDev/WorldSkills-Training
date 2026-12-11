package com.example.d12026_12_09

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.d12026_12_09.ui.enums.CurrentScreen
import com.example.d12026_12_09.ui.models.Categoria
import com.example.d12026_12_09.ui.models.Curso
import com.example.d12026_12_09.ui.models.Professor
import com.example.d12026_12_09.ui.repository.DataRepository
import com.example.d12026_12_09.ui.screens.CadastroCursoScreen
import com.example.d12026_12_09.ui.theme.D120261209Theme

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            D120261209Theme {
                AppRoot()
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppRoot(){

    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf(CurrentScreen.CADASTRO_CURSO) }

    val categorias = remember { mutableStateListOf<Categoria>() }
    val cursos = remember { mutableStateListOf<Curso>() }
    val professores = remember { mutableStateListOf<Professor>() }


    LaunchedEffect(Unit) {
        categorias.addAll(DataRepository.loadJson(context).categorias)
        cursos.addAll(DataRepository.loadJson(context).cursos)
        professores.addAll(DataRepository.loadJson(context).professores_id)
    }

    when(currentScreen) {

        CurrentScreen.CADASTRO_CURSO -> {
            CadastroCursoScreen (
                onHome = {},
                context = context,
                categorias = categorias,
                professores = professores
            )
        }
    }
}
