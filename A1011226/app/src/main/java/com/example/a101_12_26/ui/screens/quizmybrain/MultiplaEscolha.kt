package com.example.a101_12_26.ui.screens.quizmybrain

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a101_12_26.ui.models.Pergunta
import com.example.a101_12_26.ui.repository.DataRepository
import kotlinx.serialization.json.decodeFromJsonElement

@Composable
fun MultiplaEscolha(
    questao: Pergunta,
    mostrarResposta: Boolean,
    onAcertou:()-> Unit
){
    val alternativas = DataRepository.jsonInstance.decodeFromJsonElement<List<String>>(questao.alternativas)
    val respostaCorreta = DataRepository.jsonInstance.decodeFromJsonElement<Int>(questao.resposta)

    var selecionada by remember(questao.id) { mutableIntStateOf(-1) }
    var pontuacaoContabilizada by remember(questao.id){mutableStateOf(false)}

    LaunchedEffect(mostrarResposta) {
        if (mostrarResposta && selecionada == respostaCorreta && !pontuacaoContabilizada) {
            onAcertou()
            pontuacaoContabilizada = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(questao.enunciado)

        alternativas.forEachIndexed { index, string ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    enabled = !mostrarResposta,
                    selected = selecionada == index,
                    onClick = {
                        selecionada = index
                    },
                )
                Text(string)
            }
        }

        if (mostrarResposta){
            Text(
                "Resposta Correta: ${alternativas[respostaCorreta]}"
            )
        }
    }
}