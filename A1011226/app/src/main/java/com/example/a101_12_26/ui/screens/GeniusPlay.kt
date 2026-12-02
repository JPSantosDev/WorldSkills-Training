package com.example.a101_12_26.ui.screens

import android.content.Context
import android.media.MediaPlayer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException


fun fmtTempo(s: Int): String {
    return "%02d:%02d".format(s/60,s%60)
}

fun carregarAudios(context: Context,idioma: String):List<String> {
    return context.assets.list("genius/$idioma")?.sorted() ?: emptyList()
}

fun gerarSequencia(nivel: Int): List<Int> {
    val sequencia = mutableListOf<Int>()

    for (i in 0 until nivel ){
        sequencia.add((0..4).random())
    }
    return sequencia
}

val cores = listOf(
    Color.Blue,
    Color.Green,
    Color.Cyan,
    Color.Red,
    Color.Yellow
)
val audiosPorIdioma = mapOf(
    "en" to listOf(
        "blue.mp3",
        "green.mp3",
        "orange.mp3",
        "red.mp3",
        "yellow.mp3"
    ),
    "es" to listOf(
        "azul.mp3",
        "verde.mp3",
        "naraja.mp3",
        "rojo.mp3",
        "amarillo.mp3"
    ),
    "pt" to listOf(
        "azul.mp3",
        "verde.mp3",
        "laranja.mp3",
        "vermelho.mp3",
        "amarelo.mp3"
    )
)

private suspend fun reproduzirAudio(
    context: Context,
    idioma: String,
    indice: Int
) {
    val nomeArquivo = audiosPorIdioma[idioma]?.getOrNull(indice) ?: return

    val caminho = "genius/$idioma/$nomeArquivo"

    val afd = context.assets.openFd(caminho)

    suspendCancellableCoroutine { continuation ->

        val player = MediaPlayer()

        try {

            player.setDataSource(
                afd.fileDescriptor,
                afd.startOffset,
                afd.length
            )

            afd.close()

            player.setOnPreparedListener {
                it.start()
            }

            player.setOnCompletionListener {
                it.release()

                if (continuation.isActive){
                    continuation.resume(Unit)
                }

            }

            player.setOnErrorListener { player, i, i1 ->

                player.release()

                if (continuation.isActive){
                    continuation.resumeWithException(
                        Exception("Erro ao reproduzir audio")
                    )
                }

                true
            }

            continuation.invokeOnCancellation {
                player.release()
            }

            player.prepareAsync()

        } catch (e: Exception){
            afd.close()
            player.release()

            if (continuation.isActive){
                continuation.resumeWithException(e)
            }
        }
    }



}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeniusPlay(onVoltar: () -> Unit) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var nivel by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var idioma by remember { mutableStateOf("pt") }

    var sequencia by remember {
        mutableStateOf<List<Int>>(emptyList())
    }

    var respostaUsuario by remember {
        mutableStateOf<List<Int>>(emptyList())
    }

    var jogando by remember { mutableStateOf(false) }

    var reproduzindoAudio by remember {
        mutableStateOf(false)
    }
    var menuExpandido by remember { mutableStateOf(false) }

    val idiomas = listOf(
        "pt" to "Português",
        "en" to "Inglês",
        "es" to "Espanhol"
    )

    fun iniciarRodada(){
        sequencia = gerarSequencia(nivel)
        respostaUsuario = emptyList()
        reproduzindoAudio = true

        scope.launch {
            try {
                delay(500)

                for (cor in sequencia){
                    reproduzirAudio(context, idioma,cor)
                    delay(300)
                }
                reproduzindoAudio = false
            } catch (e: Exception){
                reproduzindoAudio = false
            }
        }

    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Genius Play")

                        Spacer(Modifier.weight(1f))

                        ExposedDropdownMenuBox(
                            expanded = menuExpandido,
                            onExpandedChange = {
                                if (!jogando)
                                    menuExpandido = !menuExpandido
                            }
                        ) {
                            OutlinedTextField(
                                value = idiomas.first{it.first == idioma}.second,
                                onValueChange = {},
                                readOnly = true,
                                label = {Text("Idioma")},
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(
                                        expanded = menuExpandido
                                    )
                                },
                                modifier = Modifier
                                    .menuAnchor()
                                ,
                                enabled = !jogando
                            )

                            ExposedDropdownMenu(
                                expanded = menuExpandido,
                                onDismissRequest = {
                                    menuExpandido = false
                                }
                            ) {
                                idiomas.forEach { item->
                                    DropdownMenuItem(
                                        text = {
                                            Text(item.second)
                                        },
                                        onClick = {
                                            idioma = item.first
                                            menuExpandido = false
                                        }
                                    )
                                }

                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            onVoltar()
                        }
                    ) {
                        Icon(Icons.Default.ArrowBackIosNew,contentDescription = null)
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar() {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Button(
                        onClick = { iniciarRodada() },
                        modifier = Modifier.weight(1f),
                        enabled = !reproduzindoAudio
                    ) {
                        Text("Iniciar")
                    }

                    OutlinedButton(
                        onClick = {
                            nivel = 1
                            score = 0
                            sequencia = emptyList()
                            respostaUsuario = emptyList()
                            jogando = false
                            reproduzindoAudio = false
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reiniciar")
                    }
                }
            }
        }
    ) {pad ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Informações da partida
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Nível", fontSize = 16.sp)
                    Text(
                        "$nivel",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Pontuação", fontSize = 16.sp)
                    Text(
                        "$score",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Tempo", fontSize = 16.sp)
                    Text(
                        "00:00",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            Text(
                text = when {
                    reproduzindoAudio -> "Memorize a sequência!"
                    jogando -> "Repita a sequência!"
                    else -> "Pressione iniciar para jogar"
                },
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(Modifier.height(24.dp))

            // Botões coloridos
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                for (linha in 0 until 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        for (coluna in 0 until 2) {

                            val indice = linha * 2 + coluna

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(120.dp)
                                    .background(
                                        color = cores[indice],
                                        shape = RoundedCornerShape(16.dp)
                                    )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.48f)
                        .height(120.dp)
                        .background(
                            color = cores[4],
                            shape = RoundedCornerShape(16.dp)
                        )
                )
            }

            Spacer(Modifier.height(32.dp))

            // Controles

        }
    }
}