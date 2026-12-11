package com.example.a22026_12_10.ui.repository

import com.example.a22026_12_10.ui.models.DetailEscola
import com.example.a22026_12_10.ui.models.School
import com.example.a22026_12_10.ui.models.SchoolListResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import io.ktor.util.collections.getValue
import io.ktor.util.reflect.TypeInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.json.JSONObject
import java.io.File
import kotlin.reflect.KClass

object DataRepository {

    val jsonInstance = Json {
        ignoreUnknownKeys = true
    }

    val client = HttpClient(CIO){
        install(ContentNegotiation){
            json(jsonInstance)
        }
    }


    suspend fun generateToken() = withContext(Dispatchers.IO){
        val response = client.post {
            setBody(
                mapOf(
                    "email" to "fred@fred.com",
                    "password" to "123"
                )
            )
            url("https://workspace.dinizeotecnologia.com.br/worldskills/jwt/generate_token")
            contentType(ContentType.Application.Json)
        }
        JSONObject(response.body<String>()).getString("token")
    }

    suspend fun getSchoolList() = withContext(Dispatchers.IO){
        val response = client.get {
            url("https://workspace.dinizeotecnologia.com.br/worldskills/A2/school_list")
            contentType(ContentType.Application.Json)

        }

        val resposta = response.body<SchoolListResponse>()
        resposta
    }

    suspend fun getMotd() = withContext(Dispatchers.IO){
        val response = client.get {
            url("https://workspace.dinizeotecnologia.com.br/worldskills/A2/motd")
            contentType(ContentType.Application.Json)
        }
        JSONObject(response.body<String>()).getString("MOTD")
    }

    suspend fun getComments() = withContext(Dispatchers.IO){
        val response = client.get {
            url("https://workspace.dinizeotecnologia.com.br/worldskills/A2/comments")
        }
        response.body<DetailEscola>().comentarios
    }

    suspend fun postComment(id_escola: Int, comentario: String,resposta: Int?,autor: String) = withContext(Dispatchers.IO){
        client.post {
            url("https://workspace.dinizeotecnologia.com.br/worldskills/A2/comments")
            contentType(ContentType.Application.Json)
            setBody(
                JSONObject(
                    mapOf(
                        "id_escola" to id_escola,
                        "comentario" to comentario,
                        "resposta" to (resposta ?: JSONObject.NULL),
                        "autor" to autor
                    )
                ).toString()
            )
        }.status.isSuccess()
    }
}