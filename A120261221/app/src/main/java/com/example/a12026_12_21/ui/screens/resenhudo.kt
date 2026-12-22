package com.example.a12026_12_21.ui.screens

import android.content.pm.ActivityInfo
import android.content.res.Resources
import android.media.MediaPlayer
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.a12026_12_21.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.seconds


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun resenhudo(){


    val activity = LocalActivity.current
    val context = LocalContext.current


    var segundos by remember { mutableIntStateOf(0) }
    var pontos by remember { mutableIntStateOf(0) }
    var partida by remember { mutableIntStateOf(0) }
    var posicao by remember { mutableIntStateOf(0) }
    var corSelecionada by remember { mutableIntStateOf(-1) }
    val nivel = pontos/2 + 1
    var rodada by remember { mutableIntStateOf(0) }

    var sequencia by remember {
        mutableStateOf<List<Int>>(emptyList())
    }

    var resultado by remember {
        mutableStateOf<String?>(null)
    }

    var jogando by remember { mutableStateOf(false) }

    var reproduzindo by remember { mutableStateOf(false) }

    val cores = listOf(
        Color.Yellow,
        Color.Blue,
        Color.Red,
        Color(0xFFFF9800),
        Color.Green
    )

    val idiomas = listOf(
        "Português",
        "Inglês",
        "Espanhol"
    )

    var idiomaSelecionado by rememberSaveable {
        mutableStateOf(
            when (Resources.getSystem().configuration.locales[0].language) {
                "en" -> idiomas[1]
                "es" -> idiomas[2]
                else -> idiomas[0]
            }
        )
    }

    var expandido by remember { mutableStateOf(false) }

    val segmento = GenericShape { size, _ ->

        moveTo(size.width * 0.25f, size.height * 0.14f)

        lineTo(size.width * 0.75f, size.height * 0.14f)

        lineTo(size.width * 0.64f, size.height * 0.30f)

        lineTo(size.width * 0.36f, size.height * 0.30f)

        close()
    }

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

    LaunchedEffect(jogando,partida) {
        while (jogando){
            delay(1.seconds)
            segundos++
        }
    }

    DisposableEffect(activity) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    LaunchedEffect(jogando,partida,rodada) {
        if (jogando) {
            reproduzindo = true
            posicao = 0
            sequencia = List(nivel) {
                cores.indices.random()
            }
            val idioma = idiomas.indexOf(idiomaSelecionado)

            for (cor in sequencia) {

                val player = MediaPlayer.create(
                    context,
                    audios[idioma][cor]
                )

                if (player == null){
                    resultado = "Erro ao reproduzir audio"
                    jogando = false
                    reproduzindo = false
                    return@LaunchedEffect
                }

                val sucesso = try {
                    suspendCancellableCoroutine { cont->
                        player.setOnCompletionListener {
                            if (cont.isActive) cont.resume(true)
                        }

                        player.setOnErrorListener { player, i, i1 ->
                            if (cont.isActive) cont.resume(false)
                            true
                        }

                        player.start()
                    }

                } finally {
                    player.release()
                }

                if (!sucesso){
                    resultado = "Erro ao reproduzir áudio"
                    jogando = false
                    reproduzindo = false
                    return@LaunchedEffect
                }

                delay(300)

            }
            reproduzindo = false
        }
    }

    var somClique by remember {
        mutableStateOf<MediaPlayer?>(null)
    }

    DisposableEffect(context) {
        val player = MediaPlayer.create(
            context,
            R.raw.click
        )

        somClique = player

        onDispose {
            player?.release()
        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Genius Play")
                            Spacer(Modifier.weight(1f))

                            Box() {
                                ExposedDropdownMenuBox(expanded = expandido, onExpandedChange = { if (!jogando) expandido = it }) {
                                    TextField (
                                        onValueChange = {},
                                        value = idiomaSelecionado,
                                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                                        readOnly = true,
                                        label = { Text("Idioma") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
                                        colors = ExposedDropdownMenuDefaults.textFieldColors(),
                                    )
                                    ExposedDropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
                                        idiomas.forEachIndexed { index, string ->
                                            DropdownMenuItem(
                                                text = { Text(string, style = MaterialTheme.typography.bodyLarge) },
                                                onClick = {
                                                    idiomaSelecionado = idiomas[index]
                                                    expandido = false
                                                },
                                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                navigationIcon = {
                    Icon(Icons.Default.ArrowBack,contentDescription = null)
                }
            )
        },
        bottomBar = {
            BottomAppBar() {
                Text("Score: $pontos")

                Spacer(Modifier.weight(1f))

                ElevatedButton(
                    onClick = {
                        posicao = 0
                        pontos = 0
                        jogando = true
                        sequencia = emptyList()
                        corSelecionada = -1
                        segundos = 0
                        rodada = 0
                        reproduzindo = true
                        partida++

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

            Row(Modifier.fillMaxWidth().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text("Nível $nivel")
                Spacer(Modifier.weight(1f))
                Text(fmtTempo(segundos))
            }

            Box(
                modifier = Modifier.size(300.dp),
                contentAlignment = Alignment.Center
            ) {
                cores.forEachIndexed { index, cor ->

                    val interacao = remember { MutableInteractionSource() }

                    val pressionado by interacao.collectIsPressedAsState()

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .graphicsLayer {
                                rotationZ = 36f+ index * 72f
                                shape = segmento
                                clip = true
                            }
                            .background(
                                if (pressionado) lerp(cor,Color.White,0.5f)
                                else cor
                            )
                            .clickable(
                                enabled = jogando && !reproduzindo,
                                interactionSource = interacao,
                            ) {

                                somClique?.apply {
                                    seekTo(0)
                                    start()
                                }

                                if (jogando && !reproduzindo &&
                                    posicao in sequencia.indices
                                ) {
                                    corSelecionada = index

                                    if (index == sequencia[posicao]) {

                                        posicao++

                                        if (posicao == sequencia.size) {
                                            pontos++
                                            reproduzindo = true
                                            rodada++
                                        }

                                    } else {

                                        resultado = "Score: $pontos\nTempo: ${fmtTempo(segundos)}"

                                        jogando = false
                                        reproduzindo = false
                                        pontos = 0
                                        segundos = 0
                                        posicao = 0
                                        corSelecionada = -1
                                    }
                                }
                            }
                    )
                }

                ElevatedButton(
                    onClick = {
                        if (jogando) {
                            jogando = false
                            reproduzindo = false
                            pontos = 0
                            segundos = 0
                            posicao = 0
                            corSelecionada = -1
                        } else {
                            reproduzindo = true
                            partida++
                            jogando = true
                        }
                    }
                ) {
                    Text(if (jogando) "Stop" else "Start")
                }
            }
        }
    }

    if (resultado != null) {
        AlertDialog(
            onDismissRequest = { resultado = null },
            title = { Text("Fim de jogo") },
            text = { Text(resultado ?: "") },
            confirmButton = {
                ElevatedButton(
                    onClick = { resultado = null }
                ) {
                    Text("OK")
                }
            }
        )
    }
}