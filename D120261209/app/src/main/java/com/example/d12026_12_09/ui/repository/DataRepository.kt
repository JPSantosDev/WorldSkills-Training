package com.example.d12026_12_09.ui.repository

import android.content.Context
import com.example.d12026_12_09.ui.models.JsonModels
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

object DataRepository {


    val jsonInstance = Json {
        ignoreUnknownKeys = true
    }


    suspend fun loadJson(context: Context) = withContext(Dispatchers.IO) {

        val json = context.assets.open("dados.json").bufferedReader().use {
            it.readText()
        }

        jsonInstance.decodeFromString<JsonModels>(json)

    }

}