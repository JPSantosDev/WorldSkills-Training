package com.example.a22026_12_10.ui.models

import kotlinx.serialization.Serializable
import java.io.File


@Serializable
data class School(
    val id: Int,
    val nome: String,
    val avaliacao: Double,
    val image: String,
    val latitude: Double,
    val longitude: Double

)
@Serializable
data class SchoolListResponse(
    val total: Int,
    val escolas: List<School>
)
