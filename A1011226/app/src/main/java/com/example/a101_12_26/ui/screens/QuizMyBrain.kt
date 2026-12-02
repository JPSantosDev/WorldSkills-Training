package com.example.a101_12_26.ui.screens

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
import com.example.a101_12_26.ui.models.Pergunta
import com.example.a101_12_26.ui.screens.quizmybrain.MultiplaEscolha
import com.example.a101_12_26.ui.screens.quizmybrain.Relacional
import com.example.a101_12_26.ui.screens.quizmybrain.VerdadeiroFalso

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizMyBrain(
    questoes: List<Pergunta>,
    onBack: () -> Unit
) {

    var mostrarResposta by remember { mutableStateOf(false) }

    var score by remember { mutableIntStateOf(0) }

    var indiceQuestao by remember { mutableIntStateOf(0) }

    if (questoes.isEmpty())
        return

    val questaoAtual = questoes[indiceQuestao]

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(

                title = {
                    Text("Quiz My Brain")
                },

                navigationIcon = {
                    IconButton(
                        onClick = {
                            onBack()
                        }
                    ) {
                        Icon(Icons.Default.ArrowBackIosNew,contentDescription = null)
                    }
                }
            )
        },

        bottomBar = {
            BottomAppBar() {
                Button(
                    onClick = {
                        onBack()
                    }
                ) {
                    Text("Encerrar")
                }
                Spacer(Modifier.weight(1f))

                Button(
                    onClick = {

                        if (!mostrarResposta){
                            mostrarResposta = true
                        } else {
                            if (indiceQuestao < questoes.lastIndex){

                                indiceQuestao++
                                mostrarResposta = false
                            }

                            else {
                                onBack()
                            }
                        }
                    }
                ) {
                    Text("Próximo")
                }
            }
        }
    ) {pad->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(pad)
        ) {

            when(questaoAtual.tipo){

                "ME" -> {
                    MultiplaEscolha(
                        questao = questaoAtual,
                        mostrarResposta = mostrarResposta,
                        onAcertou = {
                            score+=questaoAtual.peso
                        },
                    )
                }
                "VF"->{
                    VerdadeiroFalso()
                }
                "REL"-> {
                    Relacional()
                }
            }
        }
    }
}