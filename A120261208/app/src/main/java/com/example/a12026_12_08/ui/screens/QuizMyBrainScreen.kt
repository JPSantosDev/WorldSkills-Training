package com.example.a12026_12_08.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.a12026_12_08.ui.models.Pergunta
import com.example.a12026_12_08.ui.screens.quizscreens.MultiplaEscolha

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizMyBrainScreen(
    questoes: List<Pergunta>
){

    var mostrarResposta by remember { mutableStateOf(false) }

    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }


    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("Quiz My Brain")
                },
                navigationIcon = {
                    IconButton(
                        onClick = {

                        }
                    ) {
                        Icon(Icons.Default.ArrowBackIosNew,contentDescription = null)
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar {
                Button(
                    onClick = {

                    }
                ) {
                    Text("Encerrar")
                }

                Spacer(Modifier.weight(1f))

                Button(
                    onClick = {

                    }
                ) {
                    Text("Próximo")
                }
            }
        }
    ) { pad->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(pad)
        ) {

            val questao = questoes.getOrNull(index)

            when(questao?.tipo){

                "ME"-> {
                    MultiplaEscolha(
                        questao = questao
                    )
                }
                "REL" -> {

                }
                "VF" -> {

                }
            }
        }
    }
}