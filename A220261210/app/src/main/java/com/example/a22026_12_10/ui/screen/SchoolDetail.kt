package com.example.a22026_12_10.ui.screen

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a22026_12_10.ui.components.EmotionSlider
import com.example.a22026_12_10.ui.models.Comentario
import com.example.a22026_12_10.ui.models.School
import com.example.a22026_12_10.ui.repository.DataRepository
import com.example.a22026_12_10.ui.theme.Typography
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlin.io.encoding.Base64

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchoolDetail(
    id: Int,
    schools: List<School>,
    onBack: () -> Unit,
) {
    val escolaAtual = schools.find { it.id == id }

    if (escolaAtual == null) {
        Button(onClick = onBack) {
            Text("Escola não encontrada. Voltar")
        }
        return
    }


    val bitmap = remember(escolaAtual.image) {
        try {
            val bytes = Base64.decode(
                escolaAtual.image.substringAfter(","),
            )

            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    var comentarios by remember { mutableStateOf<List<Comentario>>( emptyList()) }


    LaunchedEffect(id) {
        comentarios = DataRepository.getComments().filter {
            it.id_escola == id.toString()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(escolaAtual.nome)
                }
            )
        }
    ) { pad->

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(pad),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            bitmap?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = null
                )
            }

            EmotionSlider(
                avaliacao = escolaAtual.avaliacao,
                modifier = Modifier.width(500.dp)
            )

            Text("Comentários (${comentarios.size})", style = Typography.titleLarge)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                comentarios.forEach { comentario ->

                    Card(modifier = Modifier.fillMaxWidth()) {

                        Column(Modifier.padding(12.dp)) {

                            Text(
                                comentario.autor_nome ?: "Anônimo",
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                comentario.data_hora ?: "",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(comentario.comentario)

                            comentario.respostas.forEach { resposta ->

                                Column(
                                    modifier = Modifier
                                        .padding(start = 24.dp, top = 8.dp)
                                        .fillMaxWidth()
                                        .background(
                                            MaterialTheme.colorScheme.surface,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        resposta.autor_nome ?: "Anônimo",
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        resposta.data_hora ?: "",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )

                                    Text(resposta.comentario)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}