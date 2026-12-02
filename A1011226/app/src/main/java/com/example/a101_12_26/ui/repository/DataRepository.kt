package com.example.a101_12_26.ui.repository

import android.content.Context
import com.example.a101_12_26.ui.models.BancoQuestoes
import com.example.a101_12_26.ui.models.Pergunta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

object DataRepository {
    val jsonInstance = Json {
        ignoreUnknownKeys = true
    }


    suspend fun loadJson(ctx: Context) = withContext(Dispatchers.IO) {
        val json = ctx.assets.open("bancoQuestoes.json").bufferedReader().use { it.readText() }
        jsonInstance.decodeFromString<BancoQuestoes>(json)
    }
}