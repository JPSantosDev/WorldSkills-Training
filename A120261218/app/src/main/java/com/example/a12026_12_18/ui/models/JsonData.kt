package com.example.a12026_12_18.ui.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class JsonData(
    val perguntas:List<Pergunta>
)

@Serializable
data class Pergunta(
    val id: Int,
    val peso:Int,
    val tipo: String,
    val enunciado: String,
    val alternativas: JsonElement,
    val resposta: JsonElement
)
