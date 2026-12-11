package com.example.c12026_12_11.ui.screens

import android.Manifest
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.CountDownTimer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.c12026_12_11.ui.enums.CurrentScreen
import java.io.File
import java.util.Date

@Composable
fun ResumoScreen(onNavigate: (CurrentScreen) -> Unit) {


    Scaffold(
        bottomBar = {
            NavigationBar() {
                CurrentScreen.entries.forEachIndexed { index, screen ->
                    NavigationBarItem(
                        selected = screen == CurrentScreen.entries[index],
                        onClick = {
                            onNavigate(screen)
                        },
                        icon = { Icon( Icons.Default.Note,contentDescription = null)}
                    )
                }

            }

        }
    ) { pad->
        Column(modifier = Modifier
            .fillMaxWidth()
            .padding(pad),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            val context = LocalContext.current
            val pasta = context.getDir("resumos",0)

            var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
            var player by remember { mutableStateOf<MediaPlayer?>(null) }
            var arquivo by remember { mutableStateOf<File?>(null) }
            var arquivoTocando by remember { mutableStateOf<File?>(null) }
            var timer by remember { mutableStateOf<CountDownTimer?>(null) }
            var progresso by remember { mutableStateOf(0f) }

            val audios = remember {
                mutableStateListOf<File>().apply {
                    addAll(pasta.listFiles().orEmpty().sortedByDescending { it.name })
                }
            }

            fun finalizar(){
                val atual = recorder ?: return
                timer?.cancel()

                if (runCatching { atual.stop() }.isSuccess){
                    arquivo?.let { audios.add(0,it)}
                } else {
                    arquivo?.delete()
                }

                atual.release()
                recorder = null
                progresso = 0f
            }

            fun gravar() {
                val novoArquivo = File(pasta, "${System.currentTimeMillis()}.m4a")
                val novoRecorder = MediaRecorder()

                try {
                    novoRecorder.apply {
                        setAudioSource(MediaRecorder.AudioSource.MIC)
                        setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                        setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                        setOutputFile(novoArquivo.absolutePath)
                        prepare()
                        start()
                    }
                } catch (e: Exception){
                    novoRecorder.release()
                    novoArquivo.delete()
                    return
                }
                recorder = novoRecorder
                arquivo = novoArquivo

                timer = object : CountDownTimer(60000,1000){
                    override fun onTick(millisUntilFinished: Long) {
                        progresso = 1f-millisUntilFinished/60000f
                    }

                    override fun onFinish() {
                        finalizar()
                    }
                }.start()
            }
            fun parar(){
                player?.release()
                player = null
                arquivoTocando = null
            }

            val permission = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { permitida->
                if (permitida && recorder == null) gravar()
            }

            DisposableEffect(Unit) {
                onDispose {
                    finalizar()
                    parar()
                }
            }

            Box(
                modifier = Modifier.padding(16.dp)

            ){
                if (audios.isEmpty()){
                    Text("Grave seus audios e salve aqui",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(audios, key = {it.name}){ audio->
                        Card(
                            Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        if (arquivoTocando == audio){
                                            parar()

                                        } else if (arquivoTocando == null){
                                            MediaPlayer.create(
                                                context,
                                                Uri.fromFile(audio)
                                            )?.let {
                                                player = it
                                                arquivoTocando = audio
                                                it.setOnCompletionListener { parar() }
                                                it.start()
                                            }
                                        }
                                    } ) {
                                    Icon(
                                        imageVector = if (arquivoTocando == audio) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = null
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                ) {
                                    Text("Resumo")
                                    Text(Date(audio.lastModified()).toString())
                                }

                                IconButton(
                                    onClick = {
                                        if (arquivoTocando == audio) parar()
                                        if (audio.delete()) audios.remove(audio)
                                    }
                                ) {
                                    Icon(Icons.Default.Delete,contentDescription = null)
                                }

                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    LinearProgressIndicator(
                        progress = {progresso},
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(12.dp))

                    FloatingActionButton(
                        containerColor = Color.DarkGray,
                        onClick = {
                            if (arquivoTocando != null){
                            } else if (recorder != null){
                                finalizar()
                            } else {
                                permission.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = null,
                            tint = if (recorder != null) Color.Red else Color.White
                        )

                    }
                }
            }
        }
    }
}
