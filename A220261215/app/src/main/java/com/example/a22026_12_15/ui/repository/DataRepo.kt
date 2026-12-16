package com.example.a22026_12_15.ui.repository

import android.content.Context
import com.example.a22026_12_15.ui.models.SchoolResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.url
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

object DataRepo {

    val jsonInstance = Json {
        ignoreUnknownKeys = true
    }

    val client = HttpClient(CIO){
        install(ContentNegotiation){
            json(jsonInstance)
        }
    }



    suspend fun loadEscolas(context: Context) = withContext(Dispatchers.IO){
        val response = client.get {
            url("https://workspace.dinizeotecnologia.com.br/worldskills/A2/school_list")
        }
        response.body<SchoolResponse>()
    }
}