package com.example.a12026_12_08.ui.screens.quizscreens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.OrientationEventListener
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.a12026_12_08.ui.models.Pergunta

@Composable
fun VerdadeiroFalso(
    questao: Pergunta,
    alternativaSelecionada: Int,
    onSelect: (Int) -> Unit,
    mostrarResposta: Boolean,
    resposta: Int

    ) {

    val context = LocalContext.current

    val activity = context as? Activity




    DisposableEffect(context) {

        if (activity != null){
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }


        val listener = object : OrientationEventListener(context) {

            var ladoAnterior = -1

            override fun onOrientationChanged(orientation: Int) {

                val lado = when (orientation) {
                    in 45..135 -> 1
                    in 225..315 -> 0
                    else -> -1
                }

                if (lado != ladoAnterior && lado != -1 && !mostrarResposta) {
                    onSelect(lado)
                }
                ladoAnterior = lado
            }
        }

        listener.enable()

        onDispose {
            listener.disable()
        }
    }

    val alternativas = listOf(
        "Verdadeiro", "Falso"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(questao.enunciado)

        Spacer(Modifier.height(30.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            alternativas.forEachIndexed { index, string ->

                val cor = when {
                    mostrarResposta && index == resposta -> Color.Green
                    index == alternativaSelecionada -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(100.dp)
                        .background(cor)
                        .clickable {
                            onSelect(index)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(string)
                }
            }
        }
    }
}
