package com.example.a22026_12_15.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.location.Location
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.a22026_12_15.ui.models.Escola
import com.example.a22026_12_15.ui.repository.DataRepo
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import io.ktor.utils.io.CancellationException
import java.util.Locale
import androidx.core.net.toUri


fun calcularDistancia2(
    usuario: Location,
    escola: Escola
): String {
    val resultado = FloatArray(1)

    Location.distanceBetween(
        usuario.latitude,
        usuario.longitude,
        escola.latitude,
        escola.longitude,
        resultado
    )

    val metros = resultado[0]

    val valor = if (metros>1000) metros/1000 else metros
    val unidade = if (metros>1000) "Km" else "m"

    return "%.1f".format(Locale.US,valor)
        .removeSuffix(".0") + " $unidade"
}

@SuppressLint("MissingPermission")
@Composable
fun MapScreen(onBack: () -> Unit, onDetail: (Int) -> Unit) {

    val context = LocalContext.current
    var escolas by remember { mutableStateOf<List<Escola>>(emptyList()) }
    var gpsPronto by remember { mutableStateOf(false) }
    var localizacao by remember { mutableStateOf<Location?>(null) }
    var permissao by remember { mutableStateOf<Boolean?>(null) }
    var erro by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions->
        permissao = when {
            permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION,false) -> true
            permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION,false) -> true
            else -> false
        }
    }

    var mapaCarregado by remember { mutableStateOf(false)}

    val brasilia = LatLng(-15.738387121157935,-47.92534498704637)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(brasilia, 10f)
    }

    var selecionado by remember { mutableStateOf<Escola?>(null) }

    LaunchedEffect(Unit) {
        try{
            escolas = DataRepo.loadEscolas(context).escolas
        } catch (e: CancellationException){
            throw e
        } catch (e: Exception){
            erro = true
        }
    }

    LaunchedEffect(Unit) {
        launcher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    DisposableEffect(permissao) {

        val token = CancellationTokenSource()

        if (permissao == true) {
            LocationServices.getFusedLocationProviderClient(context)
                .getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    token.token
                )
                .addOnCompleteListener {
                    if (!token.token.isCancellationRequested){
                        localizacao = if (it.isSuccessful) it.result else null
                        gpsPronto = true
                    }
                }

        } else if (permissao == false){
            gpsPronto = true
        }

        onDispose {
            token.cancel()
        }

    }



    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .systemBarsPadding()
    ) {
        if (escolas.isNotEmpty() && gpsPronto && permissao != null){
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                onMapLoaded = {
                    mapaCarregado = true
                },
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = false,
                    compassEnabled = false,
                    indoorLevelPickerEnabled = false,
                    mapToolbarEnabled = false,
                    myLocationButtonEnabled = false
                )
            ) {
                escolas.forEach { escola ->
                    key(escola.id) {
                        Marker(
                            state = remember { MarkerState(position = LatLng(escola.latitude,escola.longitude)) },
                            title = escola.nome,
                            onClick = {
                                selecionado = escola
                                true
                            }
                        )
                    }
                }

                localizacao?.let {
                    Marker (
                        state = rememberUpdatedMarkerState(
                            LatLng(it.latitude,it.longitude)
                        ),
                        title = "Minha localização",
                        icon = BitmapDescriptorFactory.defaultMarker(
                            BitmapDescriptorFactory.HUE_BLUE
                        )
                    )
                }

            }
        }

        FilledIconButton(
            modifier = Modifier
                .align(
                    Alignment.TopStart
                ),
            onClick = {
                onBack()
            }
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack,contentDescription = null)
        }

        if (erro){
            Text("Erro ao carregar escolas",
                modifier = Modifier.align(Alignment.Center))
        }
        else if (!mapaCarregado){
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        }

        selecionado?.let { escola ->
            AlertDialog(
                onDismissRequest = { selecionado = null },

                title = {
                    Text(escola.nome)
                },

                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Text (
                            "Avaliação: " +
                                    "%.2f".format(Locale.US, escola.avaliacao)
                        )

                        Text(
                            "Distância: ${calcularDistancia(localizacao, escola)}"
                        )

                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                selecionado = null
                                onDetail(escola.id)
                            }
                        ) {
                            Text("Detalhes da Escola")
                        }

                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {

                                val uri =
                                    "google.navigation:q=${escola.latitude},${escola.longitude}".toUri()

                                val intent = Intent(Intent.ACTION_VIEW, uri)
                                    .setPackage("com.google.android.apps.maps")

                                try {
                                    context.startActivity(intent)
                                } catch (e: ActivityNotFoundException) {
                                    Toast.makeText(
                                        context,
                                        "Google Maps não instalado",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        ) {
                            Text("Ir Agora!")
                        }
                    }
                },

                confirmButton = {
                    TextButton(
                        onClick = { selecionado = null }
                    ) {
                        Text("Fechar")
                    }
                }
            )
        }
    }

}

