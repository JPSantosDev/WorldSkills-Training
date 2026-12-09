package com.example.a12026_12_08.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.activity.compose.LocalActivity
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.a12026_12_08.ui.models.Pergunta
import com.example.a12026_12_08.ui.repository.DataRepository
import com.example.a12026_12_08.ui.screens.quizscreens.MultiplaEscolha
import com.example.a12026_12_08.ui.screens.quizscreens.VerdadeiroFalso
import kotlinx.serialization.json.decodeFromJsonElement

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizMyBrainScreen(
    questoes: List<Pergunta>
){

    val activity = LocalActivity.current

    var mostrarResposta by rememberSaveable() { mutableStateOf(false) }

    var alternativaSelecionada by rememberSaveable() { mutableIntStateOf(-1) }

    var index by rememberSaveable() { mutableIntStateOf(0) }
    var score by rememberSaveable() { mutableStateOf(0) }

    var encerrado by rememberSaveable() { mutableStateOf(false) }


    val questao = questoes.getOrNull(index)

    val resposta = when(questao?.tipo){
        "ME","VF"-> DataRepository.jsonInstance.decodeFromJsonElement<Int>(questao.resposta)
        else -> -1
    }

    LaunchedEffect(activity,questao?.tipo) {
        activity?.requestedOrientation = when(questao?.tipo){
            "REl" -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            else -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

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
                        encerrado = true
                    }
                ) {
                    Text("Encerrar")
                }

                Spacer(Modifier.weight(1f))

                Button(

                    enabled = !encerrado && questao != null,
                    onClick = {

                        if (!mostrarResposta) {

                            if (resposta == alternativaSelecionada){
                                score += questao?.peso ?: 0
                            }

                            mostrarResposta = true

                        } else {

                            if (index < questoes.size -1){
                                index++
                                mostrarResposta = false
                                alternativaSelecionada = -1

                            } else {
                                encerrado = true
                            }
                        }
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


            when(questao?.tipo){



                "ME"-> {
                    MultiplaEscolha(
                        questao = questao,
                        mostrarResposta = mostrarResposta,
                        onAlternativaClick = { alternativaSelecionada = it },
                        alternativaSeleionada = alternativaSelecionada,
                        resposta = DataRepository.jsonInstance.decodeFromJsonElement<Int>(questao.resposta)
                    )
                }

                "REL" -> {

                }

                "VF" -> {

                    VerdadeiroFalso(
                        questao = questao,
                        mostrarResposta = mostrarResposta,
                        alternativaSelecionada = alternativaSelecionada,
                        onSelect = { alternativaSelecionada = it },
                        resposta = DataRepository.jsonInstance.decodeFromJsonElement<Int>(questao.resposta)
                    )
                }
            }

            if (encerrado){
                Text("Você acertou $score de ${questoes.size} questões")
            }
        }
    }
}