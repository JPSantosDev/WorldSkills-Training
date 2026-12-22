package com.example.a12026_12_21.ui.screens

import android.content.pm.ActivityInfo
import android.content.res.Resources
import android.media.MediaPlayer
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PaintingStyle.Companion.Stroke
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.example.a12026_12_21.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.collections.get
import kotlin.collections.getValue
import kotlin.coroutines.resume
import kotlin.div
import kotlin.getValue
import kotlin.inc
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Duration.Companion.milliseconds
import kotlin.times


fun fmtTempo(s: Int) = "%02d:%02d".format(s / 60, s % 60)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeniusScreen() {

    val context = LocalContext.current
    val activity = LocalActivity.current

    var segundos by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var posicao by remember { mutableIntStateOf(0) }
    var partida by remember { mutableIntStateOf(0) }
    var rodada by remember { mutableIntStateOf(0) }
    val nivel = score/2 +1

    var sequencia by remember { mutableStateOf<List<Int>>(emptyList()) }

    var expanded by remember { mutableStateOf(false) }
    var jogando by remember { mutableStateOf(false) }
    var reproduzindoAudio by remember { mutableStateOf(false) }



    val idiomas = listOf(
        "Português",
        "Inglês",
        "Espanhol"
    )

    val cores = listOf(
        Color.Yellow,
        Color.Blue,
        Color.Red,
        Color(0xFFFF9800),
        Color.Green
    )

    val segmento = GenericShape { size, _ ->

        moveTo(size.width * 0.25f, size.height * 0.14f)

        lineTo(size.width * 0.75f, size.height * 0.14f)

        lineTo(size.width * 0.65f, size.height * 0.30f)

        lineTo(size.width * 0.38f, size.height * 0.30f)

        close()

    }

    var somClique by remember { mutableStateOf<MediaPlayer?>(null) }

    val audios = listOf(
        listOf(
            R.raw.amarelo, R.raw.azul, R.raw.vermelho,
            R.raw.laranja, R.raw.verde
        ),
        listOf(
            R.raw.yellow, R.raw.blue, R.raw.red,
            R.raw.orange, R.raw.green
        ),
        listOf(
            R.raw.amarillo, R.raw.es_azul, R.raw.rojo,
            R.raw.naranja, R.raw.es_verde
        )
    )

    var idiomaSelecionado by rememberSaveable() {
        mutableStateOf(
            when(Resources.getSystem().configuration.locales[0].language){
                "es" -> idiomas[2]
                "en" -> idiomas[1]
                else -> idiomas[0]
            }
        )
    }


    LaunchedEffect(jogando) {
        while (jogando){
            delay(1.seconds)
            segundos++
        }
    }

    DisposableEffect(context) {
        val player = MediaPlayer.create(
            context,
            R.raw.click
        )

        somClique = player

        onDispose {
            player.release()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column(
                        Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ArrowBack,contentDescription = null)
                            Text("Genius Play", modifier = Modifier.padding(start = 8.dp))
                            Spacer(modifier = Modifier.weight(1f))
                            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                                TextField(
                                    modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                                    readOnly = true,
                                    label = { Text("Idioma") },
                                    onValueChange = {},
                                    value = idiomaSelecionado,
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                    colors = ExposedDropdownMenuDefaults.textFieldColors(),
                                )
                                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    idiomas.forEachIndexed { index, string ->
                                        DropdownMenuItem(
                                            text = { Text(string, style = MaterialTheme.typography.bodyLarge) },
                                            onClick = {
                                                idiomaSelecionado = idiomas[index]
                                                expanded = false
                                            },
                                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                                        )
                                    }
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth()) {
                            Text("Nível: $nivel")
                            Spacer(Modifier.weight(1f))
                            Text(fmtTempo(segundos))
                        }
                    }
                },
            )
        },

        bottomBar = {
            BottomAppBar(){
                Text("Score: $score")
                Spacer(Modifier.weight(1f))
                ElevatedButton(
                    onClick = {
                        score = 0
                        segundos = 0
                        jogando = true
                    }
                ) {
                    Text("Restart")
                }
            }
        }
    ) { pad->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier.size(300.dp),
                contentAlignment = Alignment.Center
            ){

                cores.forEachIndexed { index, color ->

                    val interacao = remember { MutableInteractionSource() }

                    val pressionado by interacao.collectIsPressedAsState()

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .matchParentSize()
                            .graphicsLayer {
                                rotationZ = 36f + index * 72f
                                shape = segmento
                                clip = true
                            }
                            .background(
                                color = if (pressionado) lerp(color,Color.White,0.5f) else color
                            )
                            .clickable(
                                enabled = jogando && !reproduzindoAudio,
                                interactionSource = interacao
                            ){
                                somClique?.apply {
                                    seekTo(0)
                                    start()
                                }

                                if (jogando && !reproduzindoAudio){

                                }
                            }

                    ){

                    }
                    Button(
                        onClick = {
                            if (jogando){
                                reproduzindoAudio = false
                                jogando = false

                            } else{
                                reproduzindoAudio = true
                                partida++
                                jogando = true

                            }

                        }
                    ) { Text(text = if (jogando) "Stop" else "Start")}

                }
            }

        }
    }
}