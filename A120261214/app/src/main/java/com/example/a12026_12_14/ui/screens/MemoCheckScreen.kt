package com.example.a12026_12_14.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.jvm.java
import kotlin.time.Duration.Companion.seconds
import androidx.core.content.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.launch


data class Carta(
    val par: Int,
    val img: ImageBitmap
){
    var virada by mutableStateOf(true)
}

fun carregarTemas(context: Context,pasta: String) =
    context.assets.list(pasta)!!.sorted().map { nome->
        context.assets.open("$pasta/$nome").use { stream ->
            BitmapFactory.decodeStream(stream).asImageBitmap()
        }
    }

private fun montarCartas(imgs: List<ImageBitmap>): List<Carta> {
    require(imgs.size == 4)

    return List(8) {
        Carta(it % 4, imgs[it % 4])
    }.shuffled()
}


@RequiresApi(Build.VERSION_CODES.O)
fun vibrar(context: Context) {
    context.getSystemService(Vibrator::class.java)?.vibrate(
        VibrationEffect.createOneShot(200,
            VibrationEffect.DEFAULT_AMPLITUDE)
    )
}

fun fmtTempo(s: Int) = "%02d:%02d".format(s/60,s%60)

@RequiresApi(Build.VERSION_CODES.P)
@Composable
fun MemoCheckScreen(
    onVoltar: () -> Unit,
    context: Context,
    onPontuacao: (Int) -> Unit = {}
) {
    val scope = rememberCoroutineScope()

    var fase by remember { mutableIntStateOf(0) }
    var acertos by remember { mutableIntStateOf(0) }
    var erros by remember { mutableIntStateOf(0) }
    var segundos by remember { mutableIntStateOf(0) }

    var anterior by remember { mutableStateOf<Carta?>(null) }
    var segunda by remember { mutableStateOf<Carta?>(null) }

    var resultado by remember { mutableStateOf<String?>(null) }
    var temaAberto by remember { mutableStateOf(false) }
    var carregando by remember { mutableStateOf(false) }

    val temas = listOf("Animais da Amazonia", "Carros")
    var tema by remember { mutableStateOf(temas[0]) }

    var cartas by remember {
        mutableStateOf(
            montarCartas(carregarTemas(context, "memocheck/tema1"))
        )
    }

    val jogando = fase == -1
    val disponivel = fase == 0 && !carregando

    // Encerramento da partida
    fun encerrar() {
        val pontos = acertos

        resultado = """
            Score final: $acertos
            Erros: $erros
            Tempo: ${fmtTempo(segundos)}
        """.trimIndent()

        context.getSharedPreferences("pontuacoes", Context.MODE_PRIVATE)
            .edit {
                putInt("memocheck", pontos)
            }

        fase = 0
        acertos = 0
        erros = 0
        segundos = 0
        anterior = null
        segunda = null

        cartas.forEach { it.virada = true }

        onPontuacao(pontos)
    }

    // Verifica as duas cartas selecionadas
    fun selecionar(carta: Carta) {

        if (fase != -1 || segunda != null || carta.virada) return

        carta.virada = true

        val primeira = anterior

        if (primeira == null) {
            anterior = carta
        } else {
            if (primeira.par == carta.par) {
                acertos++
                anterior = null

                if (acertos == 4) encerrar()

            } else {
                erros++
                segunda = carta
                vibrar(context)
            }
        }
    }

    // Esconde as cartas diferentes após 1 segundo
    LaunchedEffect(segunda) {
        val carta = segunda
        val primeira = anterior

        if (carta != null && primeira != null) {
            delay(1.seconds)

            if (fase == -1 && segunda === carta) {
                primeira.virada = false
                carta.virada = false

                anterior = null
                segunda = null
            }
        }
    }

    // Contagem regressiva e cronômetro
    LaunchedEffect(fase) {
        when {
            fase > 0 -> {
                delay(1.seconds)

                if (fase == 1) {
                    cartas.forEach { it.virada = false }
                    fase = -1
                } else {
                    fase--
                }
            }

            fase == -1 -> {
                while (fase == -1) {
                    delay(1.seconds)
                    if (fase == -1) segundos++
                }
            }

            else -> Unit
        }
    }

    // Galeria: seleção de quatro imagens
    val galeria = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(4)
    ) { uris ->

        if (uris.size != 4) {
            Toast.makeText(
                context,
                "Deve selecionar 4 imagens",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            carregando = true

            scope.launch {
                val imagens = withContext(Dispatchers.IO) {
                    runCatching {
                        uris.map { uri ->
                            ImageDecoder.decodeBitmap(
                                ImageDecoder.createSource(
                                    context.contentResolver, uri
                                )
                            ) { decoder, _, _ ->
                                decoder.setTargetSampleSize(4)
                            }.asImageBitmap()
                        }
                    }.getOrNull()
                }

                if (imagens != null) {
                    cartas = montarCartas(imagens)
                    tema = "Personalizado"
                } else {
                    Toast.makeText(
                        context,
                        "Erro ao carregar imagens",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                carregando = false
            }
        }
    }

    // Embaralha ao chacoalhar o celular
    DetectarShake(context) {
        if (resultado == null) {
            cartas = cartas.shuffled()
        }
    }

    BackHandler(onBack = onVoltar)

    // Interface
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(Icons.Default.ArrowBack, "Voltar")
                    }
                },
                title = {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("MemoCheck", fontSize = 20.sp)

                        Spacer(Modifier.weight(1f))

                        Text("Tempo: ${fmtTempo(segundos)}")

                        Spacer(Modifier.weight(1f))

                        Text("Acertos: %02d".format(acertos))
                        Spacer(Modifier.width(8.dp))
                        Text("Erros: %02d".format(erros))
                    }
                }
            )
        }
    ) { padding ->

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Tabuleiro: 2 linhas e 4 colunas
            Column(
                Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(2) { linha ->
                    Row(
                        Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        repeat(4) { coluna ->

                            val carta = cartas[linha * 4 + coluna]

                            key(carta) {
                                CardFlip(
                                    carta = carta,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    habilitada = jogando &&
                                            segunda == null &&
                                            !carta.virada
                                ) {
                                    selecionar(carta)
                                }
                            }
                        }
                    }
                }
            }

            // Coluna lateral de controles
            Column(
                Modifier.width(190.dp).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {

                Button(
                    onClick = {
                        if (jogando) encerrar()
                        else fase = 3
                    },
                    enabled = disponivel || jogando
                ) {
                    Text(
                        when (fase) {
                            0 -> "START"
                            -1 -> "STOP"
                            else -> "$fase"
                        }
                    )
                }

                Column {
                    Text("Tema")

                    Box {
                        OutlinedButton(
                            onClick = { temaAberto = true },
                            enabled = disponivel,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(tema, Modifier.weight(1f))
                            Icon(Icons.Default.ArrowDropDown, null)
                        }

                        DropdownMenu(
                            expanded = temaAberto,
                            onDismissRequest = { temaAberto = false }
                        ) {
                            temas.forEachIndexed { indice, nome ->
                                DropdownMenuItem(
                                    onClick = {
                                        tema = nome
                                        temaAberto = false

                                        cartas = montarCartas(
                                            carregarTemas(
                                                context,
                                                "memocheck/tema${indice + 1}"
                                            )
                                        )
                                    },
                                    text = {Text(nome)}
                                )
                            }
                        }
                    }
                }

                IconButton(
                    enabled = disponivel,
                    onClick = {
                        galeria.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    }
                ) {
                    Icon(Icons.Default.Settings, "Configurações")
                }
            }
        }
    }

    // Mensagem final
    resultado?.let { mensagem ->
        AlertDialog(
            onDismissRequest = { resultado = null },
            title = { Text("Fim de jogo") },
            text = { Text(mensagem) },
            confirmButton = {
                TextButton(onClick = { resultado = null }) {
                    Text("OK")
                }
            }
        )
    }
}


@Composable
private fun CardFlip(
    carta: Carta,
    modifier: Modifier,
    habilitada: Boolean,
    onClick: () -> Unit
) {
    val angulo by animateFloatAsState(
        targetValue = if (carta.virada) 0f else 180f,
        animationSpec = tween(400)
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationY = angulo
                cameraDistance = density * 12f
            }
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF5A00FB))
            .clickable(enabled = habilitada, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (angulo < 90f) {
            Image(
                bitmap = carta.img,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = "?",
                modifier = Modifier.graphicsLayer {
                    rotationY = 180f
                },
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}


@Composable
private fun DetectarShake(
    context: Context,
    onShake: () -> Unit
) {
    val acao by rememberUpdatedState(onShake)
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    DisposableEffect(context, lifecycle) {

        val manager = context.getSystemService(SensorManager::class.java)
        val sensor = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        var ultimoShake = 0L

        val listener = object : SensorEventListener {

            override fun onSensorChanged(event: SensorEvent) {
                val (x, y, z) = event.values
                val agora = SystemClock.elapsedRealtime()

                if (x*x + y*y + z*z > 400f &&
                    agora - ultimoShake > 800
                ) {
                    ultimoShake = agora
                    acao()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        val observer = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_RESUME -> {
                    sensor?.let {
                        manager.registerListener(
                            listener, it, SensorManager.SENSOR_DELAY_UI
                        )
                    }
                }

                Lifecycle.Event.ON_PAUSE -> {
                    manager.unregisterListener(listener)
                }

                else -> Unit
            }
        }

        lifecycle.addObserver(observer)

        onDispose {
            manager.unregisterListener(listener)
            lifecycle.removeObserver(observer)
        }
    }
}

