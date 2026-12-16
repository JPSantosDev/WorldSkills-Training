package com.example.a22026_12_15.ui.models

import kotlinx.serialization.Serializable

@Serializable
data class Escola(
    val id: Int,
    val nome: String,
    val latitude: Double,
    val longitude: Double,
    val avaliacao: Double
)


@Serializable
data class SchoolResponse(
    val total: Int,
    val escolas: List<Escola>
)