package com.example.c12026_12_22.ui.screens

import android.Manifest.permission
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.io.File
import java.util.jar.Manifest

@Composable
fun ResumoScreen(){

    val context = LocalContext.current

    var reproduzindo by remember() { mutableStateOf(false) }


    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }


    val diretorio = remember {
        File(context.filesDir,"audios").apply { mkdirs() }
    }

    var arquivoAtual by remember { mutableStateOf<File?>(null) }
    var audioAtual by remember { mutableStateOf<File?>(null) }

    var audios by remember {
        mutableStateOf(diretorio.listFiles()?.toList().orEmpty())
    }


    fun gravar(){

        val arquivo = File(
            diretorio,
            "audio_${System.currentTimeMillis()}.m4a"
        )

        arquivoAtual = arquivo

        recorder = MediaRecorder()

        recorder?.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(arquivo.absolutePath)
            setMaxDuration(60000)
            setOnInfoListener { _, i, i1 ->
                if (i == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED){
                    recorder?.release()
                    recorder = null
                    arquivoAtual = null


                    audios = diretorio.listFiles()?.toList().orEmpty()
                }
            }
            prepare()
            start()
        }
    }

    fun pararGravacao(){
        try {
            recorder?.stop()
        } catch (e: Exception){
            arquivoAtual?.delete()
        }
        finally {
            recorder?.release()
            recorder = null
        }

        audios = diretorio.listFiles()?.toList().orEmpty()
    }

    fun reproduzir(arquivo: File){

        if (audioAtual != arquivo){
            player?.release()
            player = MediaPlayer.create(
                context,
                Uri.fromFile(arquivo)
            )

            player?.apply {
                audioAtual = arquivo
                start()
                setOnCompletionListener {
                    audioAtual = null
                }
            }

        } else {
            if (player?.isPlaying == true){
                player?.pause()
            } else player?.start()
        }



    }

    val permissao = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedida->
        if (concedida) gravar()
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (recorder != null) {
                        pararGravacao()
                    } else {
                        if (ContextCompat.checkSelfPermission(context, permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED){
                            gravar()
                        } else {
                            permissao.launch(permission.RECORD_AUDIO)
                        }
                    }
                },

                ) {
                Icon(
                    Icons.Filled.Mic,
                    contentDescription = null,
                    tint = if (recorder != null) Color.Red else Color.Black)
            }
        }
    ) {pad->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
        ) {
            LazyColumn() {
                items(audios, key = {it.name}) { audio->
                    Row() {
                        Button(
                            enabled = recorder == null,
                            onClick = {
                                reproduzir(audio)
                            }
                        ){
                            Text(audio.name)
                        }
                        Icon(
                            Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = if (audioAtual == audio && player?.isPlaying == true) Color.Red else Color.White)
                    }

                }
            }
        }
    }
}