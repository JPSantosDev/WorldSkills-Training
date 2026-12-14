package com.example.a12026_12_14.ui.screens

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.seconds


data class Carta2(
    val par: Int,
    val img: ImageBitmap
){
    var virada by mutableStateOf(true)
}

fun fmtTempo2(s: Int) = "%02d:%02d".format(s/60,s%60)

@RequiresApi(Build.VERSION_CODES.P)
fun carregarTemas2(context: Context, pasta: String) =
    context.assets.list(pasta)!!.sorted().map { s ->
        context.assets.open("$pasta/$s").use { inputStream ->
            BitmapFactory.decodeStream(inputStream).asImageBitmap()
        }
    }

fun montarCartas2(imgs: List<ImageBitmap>): List<Carta2> {
    return List(8){
        Carta2(it%4, imgs[it%4])
    }.shuffled()
}

@RequiresApi(Build.VERSION_CODES.O)
fun vibrar2(context: Context){
    context.getSystemService(Vibrator::class.java)?.vibrate(
        VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE)
    )
}



@RequiresApi(Build.VERSION_CODES.P)
@Composable
fun MemoCheckV2AuraProMax(
    onPontuacao: (Int) -> Unit,
    onVoltar: () -> Unit
) {

    val context = LocalContext.current

    var fase by remember { mutableIntStateOf(0) }
    var acertos by remember { mutableIntStateOf(0) }
    var erros by remember { mutableIntStateOf(0) }
    var segundos by remember { mutableIntStateOf(0) }

    var carregando by remember { mutableStateOf(false) }

    var resultado by remember { mutableStateOf("") }

    var anterior by remember { mutableStateOf<Carta2?>(null) }
    var segunda by remember { mutableStateOf<Carta2?>(null) }

    val temas = listOf("Carros","Animais da Amazônia")
    var tema by remember { mutableStateOf(temas[0]) }

    var cartas by remember { mutableStateOf(montarCartas2(carregarTemas2(context,"memocheck/tema1"))) }

    val scope = rememberCoroutineScope()


    val jogando = fase == -1
    val disponivel = fase == 0 && !carregando

    fun encerrar() {
        val pontos = acertos

        resultado = """
            Score final: $acertos
            Erros: $erros
            Tempo: ${fmtTempo2(segundos)}
            
        """.trimIndent()

        context.getSharedPreferences("pontuacoes", Context.MODE_PRIVATE)
            .edit {
                putInt("memocheck",pontos)
            }

        fase = 0
        acertos = 0
        erros = 0
        segundos = 0
        anterior = null
        segunda = null

        cartas.forEach {
            it.virada = true
        }

        onPontuacao(pontos)
    }

    fun selecionar(carta: Carta2) {
        if (fase != -1 || segunda != null || carta.virada) return

        carta.virada = true

        val primeira = anterior

        if (primeira == null){
            anterior = carta
        } else {

            if (primeira.par == carta.par){
                acertos++
                anterior = null

                if (acertos == 4) encerrar()

            } else {
                erros++
                segunda = carta
                vibrar2(context)
            }
        }
    }

    LaunchedEffect(segunda) {
        val carta = segunda
        val primeira = anterior

        if (carta != null && primeira != null){
            delay(1.seconds)
            if (fase == -1 && segunda === carta){
                primeira.virada = false
                carta.virada = false

                anterior = null
                segunda = null
            }
        }
    }

    LaunchedEffect(fase) {

        when{
            fase > 0 -> {
                delay(1.seconds)

                if (fase == 1){
                    cartas.forEach { it.virada = false }
                    fase = -1
                } else {
                    fase--
                }
            }

            fase == -1 ->{
                while (fase == -1){
                    delay(1.seconds)
                    if (fase == -1) segundos++
                }
            }

            else -> Unit
        }
    }

    val galeria = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(4)
    ) { uris->
        if (uris.size != 4){
            Toast.makeText(context,"Deve selecionar 4 imagens", Toast.LENGTH_SHORT).show()
        } else {
            carregando = true

            scope.launch {
                val imagens = withContext(Dispatchers.IO){
                    runCatching {
                        uris.map { uri ->
                            ImageDecoder.decodeBitmap(
                                ImageDecoder.createSource(context.contentResolver,uri)
                            ){d,_,_->
                                d.setTargetSampleSize(4)
                            }.asImageBitmap()
                        }
                    }.getOrNull()
                }
                if (imagens != null){
                    cartas = montarCartas2(imagens)
                    tema = "Personalizado"
                } else {
                    Toast.makeText(context,"Erro ao carregar imagens",Toast.LENGTH_SHORT).show()
                }

                carregando = false

            }
        }
    }

    BackHandler(onBack = onVoltar)

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = onVoltar
                    ) {
                        Icon(Icons.Default.ArrowBack,"Voltar")
                    }
                },
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("MemoCheck", fontSize = 20.sp)
                        Spacer(Modifier.weight(1f))
                        Text("Tempo: ${fmtTempo2(segundos)}")
                        Spacer(Modifier.weight(1f))

                        Text("Acertos: %02d".format(acertos))
                        Spacer(Modifier.width(8.dp))
                        Text("Erros: %02d".format(erros))
                    }
                }
            )
        }
    ) { pad->

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(8.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Column(
                Modifier.weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(2){ linha->
                    Row(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        repeat(4){ coluna->
                            val carta = cartas[linha * 4 + coluna]

                            key(carta) {
                                CardFlip(
                                    carta = carta,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    habilitada = jogando
                                ) {
                                    selecionar(carta)
                                }
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .width(190.dp)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = {
                        if (jogando) encerrar()
                        else fase = 3
                    },
                    enabled = disponivel || jogando
                ) {
                    Text(
                        when(fase){
                            0-> "START"
                            -1 -> "STOP"
                            else -> "$fase"
                        }
                    )
                }

                Column {
                    Text("Tema")


                }

            }
        }
    }
}


@Composable
fun CardFlip(
    carta: Carta2,
    modifier: Modifier,
    habilitada: Boolean,
    onClick: () -> Unit

){
    val angulo by animateFloatAsState(
        targetValue = if (carta.virada) 0f else 180f,
        animationSpec = tween(400)
    )

    Box(
        modifier = modifier
            .graphicsLayer{
                rotationY = angulo
                cameraDistance = density * 12f
            }
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Green)
            .clickable(enabled = habilitada, onClick = onClick),
        contentAlignment = Alignment.Center
    ){
        if (angulo < 90f){
            Image(
                bitmap = carta.img,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = "?",
                modifier = Modifier.graphicsLayer{
                    rotationY = 180f
                },
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}