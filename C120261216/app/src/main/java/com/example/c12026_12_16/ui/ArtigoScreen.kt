package com.example.c12026_12_16.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.Space
import android.widget.VideoView
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.c12026_12_16.R
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtigoScreen(onBack: () -> Unit, alterarFonte: (Float) -> Unit) {

    val context = LocalContext.current
    val activity = LocalActivity.current

    var mostrarFonte by remember { mutableStateOf(false) }

    val json = remember {
        JSONObject (
            context.assets.open("artigo_2_detalhado.json")
                .bufferedReader()
                .use { it.readText() }
        )
    }

    var reproduzindo by remember { mutableStateOf(false) }

    var brilho by remember { mutableFloatStateOf(-1f) }

    var video by rememberSaveable() { mutableStateOf<VideoView?>(null) }


    if (activity != null) {
        val controller = WindowCompat.getInsetsController(activity.window,activity.window.decorView)

        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    LaunchedEffect(brilho) {
        activity?.window?.let { window ->
            val atributos = window.attributes
            atributos.screenBrightness = brilho
            window.attributes = atributos
        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = {

                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack
                    ) {
                        Icon(Icons.Default.ArrowBack,contentDescription = null)
                    }
                },
                actions = {
                    Icon(Icons.Default.Share,contentDescription = null)
                    Icon(Icons.Default.QrCode,contentDescription = null)
                }
            )
        },
        bottomBar = {
            BottomAppBar {
                Column(Modifier.fillMaxWidth()) {

                    Row(Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically) {

                        IconButton(
                            modifier = Modifier.padding(8.dp),
                            onClick = {
                                mostrarFonte = true
                            }
                        ) {
                            Icon(Icons.Default.FormatSize,contentDescription = null)
                        }
                        IconButton(
                            modifier = Modifier.padding(8.dp),
                            onClick = {}
                        ) {
                            Icon(Icons.Default.Settings,contentDescription = null)
                        }

                        Spacer(Modifier.weight(1f))

                        Button(
                            onClick = {
                                video?.let {
                                    if (reproduzindo){
                                        it.pause()
                                    } else {
                                        it.start()
                                    }
                                    reproduzindo = !reproduzindo
                                }
                            }
                        ) {
                            Icon(Icons.Default.Headphones,contentDescription = null, modifier = Modifier.padding(8.dp))
                            Text(text = if (!reproduzindo) "Ouvir Artigo" else "Pausar Artigo")
                        }
                    }

                    Row(
                        Modifier.fillMaxSize(),
                    ) {
                        Icon(Icons.Default.DarkMode,contentDescription = null)

                        Slider(
                            modifier = Modifier.weight(1f).padding(8.dp),
                            value = brilho,
                            onValueChange = {
                                brilho = it
                            },
                            valueRange = 0f..1f
                        )

                        Icon(Icons.Default.LightMode,contentDescription = null)

                    }
                }
            }
        }
    ) { pad->
        Column(Modifier
            .fillMaxSize()
            .padding(pad)
            .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(json.getString("titulo"))
            Text(json.getString("descricao"))

            AndroidView(
                modifier = Modifier.height(200.dp),
                factory = { context->
                    VideoView(context).apply {
                        video = this

                        setVideoURI(
                            "android.resource://${context.packageName}/${R.raw.video_fisica}".toUri()
                        )

                        setOnPreparedListener {
                            it.seekTo(1)
                        }

                        setOnCompletionListener {
                            reproduzindo = false
                        }

                        setOnClickListener {
                            if (reproduzindo){
                                video?.pause()
                            } else {
                                video?.start()
                            }

                            reproduzindo = !reproduzindo
                        }

                        setOnTouchListener { view, event ->

                            if (event.action == MotionEvent.ACTION_UP){
                                view.performClick()
                            }
                            true
                        }
                    }
                },
                onRelease = {
                    it.stopPlayback()
                }
            )

            Text(json.getString("data"))
            Text(json.getString("conteudo"))
        }
    }
}