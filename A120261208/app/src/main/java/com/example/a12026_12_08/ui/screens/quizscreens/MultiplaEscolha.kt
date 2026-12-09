package com.example.a12026_12_08.ui.screens.quizscreens

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.a12026_12_08.ui.models.Pergunta
import com.example.a12026_12_08.ui.repository.DataRepository
import kotlinx.serialization.json.decodeFromJsonElement

@Composable
fun MultiplaEscolha(
    questao: Pergunta,
    onAlternativaClick: (Int) -> Unit,
    alternativaSeleionada: Int,
    mostrarResposta: Boolean,
    resposta: Int,
){

    val context = LocalContext.current
    val activity = context as? Activity

    val alternativas = DataRepository.jsonInstance.decodeFromJsonElement<List<String>>(questao.alternativas)



    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(questao.enunciado)

        Spacer(Modifier.height(20.dp))


        alternativas.forEachIndexed { index, string ->


            val cor = when {

                mostrarResposta&&resposta==index -> MaterialTheme.colorScheme.tertiaryContainer

                index == alternativaSeleionada -> MaterialTheme.colorScheme.primaryContainer

                else -> MaterialTheme.colorScheme.surfaceVariant
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cor),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    enabled = !mostrarResposta,
                    onClick = {
                        onAlternativaClick(index)
                    },
                    selected = index == alternativaSeleionada
                )
                Text("${'a'+index}) $string")
            }
        }
    }
}