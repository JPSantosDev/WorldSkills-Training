package com.example.a22026_12_10.ui.models

import kotlinx.serialization.Serializable

@Serializable
data class Comentario (
    val id: Int,
    val id_escola: String,
    val comentario:String,
    val resposta: String?,
    val autor_id:Int?,
    val autor_nome: String?,
    val data_hora: String?,
    val respostas: List<Comentario> = emptyList()
)

@Serializable
data class DetailEscola(
    val comentarios: List<Comentario>
)

