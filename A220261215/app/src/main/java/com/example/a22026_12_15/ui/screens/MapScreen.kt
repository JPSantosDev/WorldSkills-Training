package com.example.a22026_12_15.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.core.content.ContextCompat
import com.example.a22026_12_15.ui.models.Escola
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import java.util.Locale
import androidx.core.net.toUri
import com.example.a22026_12_15.ui.repository.DataRepo
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlin.coroutines.cancellation.CancellationException


fun calcularDistancia(
    usuario: Location?,
    escola: Escola
): String {

    if (usuario == null) return "Indisponível"

    val resultado = FloatArray(1)

    Location.distanceBetween(
        usuario.latitude,
        usuario.longitude,
        escola.latitude,
        escola.longitude,
        resultado
    )

    val metros = resultado[0]

    val valor = if (metros > 1000) metros / 1000 else metros

    val unidade = if (metros > 1000) "Km" else "m"

    return "%.1f".format(Locale.US, valor)
        .removeSuffix(".0") + " $unidade"
}

@SuppressLint("MissingPermission")
@Composable
fun TelaMapa(
    voltar: () -> Unit,
    detalhes: (String) -> Unit,
    centro: LatLng = LatLng(
        -15.738387121157935,
        -47.92534498704637
    )
) {

    val context = LocalContext.current

    var escolas by remember {
        mutableStateOf<List<Escola>?>(null)
    }

    var localizacao by remember {
        mutableStateOf<Location?>(null)
    }

    var gpsPronto by remember { mutableStateOf(false) }

    var erro by remember { mutableStateOf(false) }

    val permissoes = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    var permissao by remember {
        mutableStateOf<Boolean?>(null)
    }

    // Solicitar permissão
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        permissao = when {
            resultado.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION,false) ->{
                true
            }

            resultado.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION,false) ->{
                true
            }

            else -> {
                false
            }
        }
    }

    // Buscar escolas da API
    LaunchedEffect(Unit) {
        try {
            escolas = DataRepo.loadEscolas(context).escolas
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            erro = true
        }
    }

    // Abrir solicitação de permissão
    LaunchedEffect(Unit) {

        if (permissao == null) {
            launcher.launch(permissoes)
        }

    }


    DisposableEffect(permissao) {

        val token = CancellationTokenSource()

        if (permissao == true) {

            LocationServices
                .getFusedLocationProviderClient(context)
                .getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    token.token
                )
                .addOnCompleteListener {
                    if (!token.token.isCancellationRequested) {
                        localizacao = if (it.isSuccessful) it.result else null
                        gpsPronto = true
                    }
                }

        } else if (permissao == false) {
            gpsPronto = true
        }

        onDispose {
            token.cancel()
        }
    }

    MapaConteudo(
        escolas = escolas,
        localizacao = localizacao,
        gpsPronto = gpsPronto,
        erro = erro,
        centro = centro,
        voltar = voltar,
        detalhes = detalhes
    )
}

@Composable
fun MapaConteudo(
    escolas: List<Escola>?,
    localizacao: Location?,
    gpsPronto: Boolean,
    erro: Boolean,
    centro: LatLng,
    voltar: () -> Unit,
    detalhes: (String) -> Unit
) {
    val context = LocalContext.current

    var mapaCarregado by remember { mutableStateOf(false) }

    var selecionada by remember {
        mutableStateOf<Escola?>(null)
    }

    // Template oficial da câmera
    val camera = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(centro, 10f)
    }


    Box(Modifier.fillMaxSize()) {

        // Criar mapa após receber os dados
        if (escolas != null && gpsPronto) {

            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = camera,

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

                // Marcadores vermelhos das escolas
                escolas.forEach { escola ->

                    key(escola.id) {
                        Marker(
                            state = rememberUpdatedMarkerState(
                                LatLng(
                                    escola.latitude,
                                    escola.longitude
                                )
                            ),
                            title = escola.nome,
                            onClick = {
                                selecionada = escola
                                true
                            }
                        )
                    }
                }

                // Marcador azul do usuário
                localizacao?.let {

                    Marker(
                        state = rememberUpdatedMarkerState(
                            LatLng(it.latitude, it.longitude)
                        ),
                        title = "Minha localização",
                        icon = BitmapDescriptorFactory.defaultMarker(
                            BitmapDescriptorFactory.HUE_BLUE
                        )
                    )
                }
            }
        }

        // Carregamento
        if (erro) {
            Text(
                text = "Erro ao carregar escolas",
                modifier = Modifier.align(Alignment.Center)
            )
        } else if (!mapaCarregado) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Botão voltar
        FilledIconButton(
            onClick = voltar,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Icon (
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Voltar"
            )
        }
    }

    // Modal da escola
    selecionada?.let { escola ->

        AlertDialog(
            onDismissRequest = { selecionada = null },

            title = {
                Text(escola.nome)
            },

            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        "Avaliação: " +
                                "%.2f".format(Locale.US, escola.avaliacao)
                    )

                    Text(
                        "Distância: ${calcularDistancia(localizacao, escola)}"
                    )

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            selecionada = null
                            detalhes(escola.id.toString())
                        }
                    ) {
                        Text("Detalhes da Escola")
                    }

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {

                            val uri = Uri.parse(
                                "google.navigation:q=${escola.latitude},${escola.longitude}"
                            )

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
                    onClick = { selecionada = null }
                ) {
                    Text("Fechar")
                }
            }
        )
    }
}