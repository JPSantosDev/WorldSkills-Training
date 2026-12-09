package com.example.a12026_12_08.ui.screens.quizscreens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a12026_12_08.ui.models.Pergunta
import com.example.a12026_12_08.ui.repository.DataRepository
import kotlinx.serialization.json.decodeFromJsonElement

@Composable
fun MultiplaEscolha(
    questao: Pergunta
){

    val alternativas = DataRepository.jsonInstance.decodeFromJsonElement<List<String>>(questao.alternativas)
    var alternativaSelecionada by remember { mutableIntStateOf(-1) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(questao.enunciado)

        Spacer(Modifier.height(20.dp))


        alternativas.forEachIndexed { index, string ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    onClick = {
                        alternativaSelecionada = index
                    },
                    selected = index==alternativaSelecionada
                )
                Text(string)
            }
        }

    }
}