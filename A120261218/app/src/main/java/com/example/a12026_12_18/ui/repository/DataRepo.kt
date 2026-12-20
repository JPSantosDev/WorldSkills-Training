package com.example.a12026_12_18.ui.repository

import android.content.Context
import com.example.a12026_12_18.ui.models.JsonData
import com.example.a12026_12_18.ui.models.Pergunta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

object DataRepo {


    val jsonInstance = Json {
        ignoreUnknownKeys = true
    }




    suspend fun loadJson(context: Context) = withContext(Dispatchers.IO) {
       val json = context.assets.open("bancoQuestoes.json").bufferedReader().use {
            it.readText()
        }
        jsonInstance.decodeFromString<JsonData>(json)
    }

}