package com.example.a12026_12_18.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.OrientationEventListener
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.AlertDialog
import androidx.compose.material.BottomAppBar
import androidx.compose.material.Button
import androidx.compose.material.IconButton
import androidx.compose.material.RadioButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.a12026_12_18.ui.models.Pergunta
import com.example.a12026_12_18.ui.repository.DataRepo
import kotlinx.serialization.json.decodeFromJsonElement

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizMyBrainScreen(
    questoes: List<Pergunta>,
    onBack: () -> Unit
) {

    val context = LocalContext.current
    val activity = context as? Activity


    var index by rememberSaveable() { mutableIntStateOf(0) }

    var loading by rememberSaveable() { mutableStateOf(false) }

    val questao = questoes.getOrNull(index)

    if (questao == null){
        loading = true
    } else {
        loading = false
    }

    if (loading) return


    var score by rememberSaveable() { mutableIntStateOf(0)}
    var mostrarResposta by rememberSaveable() { mutableStateOf(false)}

    var encerrado by rememberSaveable() { mutableStateOf(false)}

    var requestedOrientation by remember() {mutableStateOf(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)}


    var selectedAlternativa by rememberSaveable() { mutableStateOf(-1)}


    LaunchedEffect(requestedOrientation) {
        activity?.requestedOrientation = requestedOrientation
    }


    val resposta = when(questao?.tipo) {

        "ME", "VF" -> DataRepo.jsonInstance.decodeFromJsonElement<Int>(questao.resposta)
        else -> DataRepo.jsonInstance.decodeFromJsonElement<List<List<Int>>>(questao!!.resposta)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("Quiz My Brain")
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack
                    ) {
                        Icon(Icons.Default.ArrowBack,contentDescription = null)
                    }
                }
            )
        },

        bottomBar = {
            BottomAppBar() {
                ElevatedButton(
                    enabled = !encerrado && questao != null,
                    onClick = {
                        if(
                            !encerrado &&
                            !mostrarResposta &&
                            selectedAlternativa != -1 &&
                            resposta == selectedAlternativa
                        ){
                            score+=questao.peso
                        }
                        encerrado = true
                    }
                ) {
                    Text("Encerrar")
                }

                Spacer(Modifier.weight(1f))

                ElevatedButton(
                    enabled = !encerrado,
                    onClick = {
                        if (!mostrarResposta) {
                            if (resposta == selectedAlternativa){
                                score += questao.peso
                            }
                            mostrarResposta = true
                        } else {
                            if (index < questoes.lastIndex) {
                                selectedAlternativa = -1
                                mostrarResposta = false
                                index++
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
                .fillMaxSize()
                .padding(pad),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            when(questao?.tipo) {

                "VF"-> {

                    requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

                    var alternativas = DataRepo.jsonInstance.decodeFromJsonElement<List<String>>(questao.alternativas)

                    DisposableEffect(index) {

                        val listener = object : OrientationEventListener(context){
                            var ladoAnterior = -1

                            override fun onOrientationChanged(orientation: Int) {
                                val lado = when(orientation){
                                    in 45..135 -> 1
                                    in 225..315 -> 0
                                    else -> -1
                                }

                                if (lado != ladoAnterior && lado != -1){
                                    selectedAlternativa = lado
                                }
                                ladoAnterior = lado
                            }
                        }

                        listener.enable()

                        onDispose {
                            listener.disable()
                        }
                    }

                    val transicao = rememberInfiniteTransition()

                    val rotacao by transicao.animateFloat(
                        initialValue = -45f,
                        targetValue = 45f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1000),
                            repeatMode = RepeatMode.Reverse
                        )
                    )

                    Icon(
                        imageVector = Icons.Default.PhoneAndroid,
                        contentDescription = "Gire o dispositivo",
                        modifier = Modifier
                            .size(100.dp)
                            .graphicsLayer {
                                rotationZ = rotacao
                            }
                    )


                    Column() {
                        Text(questao.enunciado)
                    }

                    Row() {

                        alternativas.forEachIndexed { i, string ->

                            val cor = when {
                                mostrarResposta && i == resposta -> Color.Green
                                selectedAlternativa == i -> Color.Cyan
                                else -> Color.Gray
                            }
                            Text(
                                text = string,
                                color = cor,
                                modifier = Modifier.clickable(){
                                    selectedAlternativa = i
                                }
                            )
                        }

                    }

                }

                "ME"-> {
                    requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

                    val alternativas = DataRepo.jsonInstance.decodeFromJsonElement<List<String>>(questao.alternativas)


                    Text(questao?.enunciado ?: "")

                    alternativas.forEachIndexed { index, string ->

                        val cor = when {
                            mostrarResposta && index == resposta -> Color.Green
                            selectedAlternativa == index -> Color.Cyan
                            else -> Color.Transparent
                        }

                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(cor)
                                .clickable(){selectedAlternativa = index},
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${'a'+index})")

                            RadioButton(
                                enabled = !mostrarResposta,
                                selected = index == selectedAlternativa,
                                onClick = {

                                }
                            )
                            Text(string)
                        }
                    }
                }

                "REL" -> {
                    requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                    val alternativasREL = DataRepo.jsonInstance
                        .decodeFromJsonElement<List<List<String>>>(questao.alternativas)

                }
            }
        }
    }

    if (encerrado){
        AlertDialog(
            onDismissRequest = onBack,
            title = {
                Text("Quiz My Brain")
            },
            text = {
                Text("Score: $score")
            },
            confirmButton = {
                ElevatedButton(onClick = onBack) {
                    Text("OK")
                }
            }
        )
    }
}