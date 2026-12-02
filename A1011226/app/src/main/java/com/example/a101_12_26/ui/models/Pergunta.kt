package com.example.a101_12_26.ui.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement


@Serializable
data class BancoQuestoes(
    val perguntas: List<Pergunta>
)
@Serializable
data class Pergunta (
    val id: Int,
    val peso: Int,
    val tipo: String,
    val enunciado: String,
    val alternativas: JsonElement,
    val resposta: JsonElement
)