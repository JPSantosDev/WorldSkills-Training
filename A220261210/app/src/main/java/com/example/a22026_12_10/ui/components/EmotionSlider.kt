package com.example.a22026_12_10.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SentimentDissatisfied
import androidx.compose.material.icons.filled.SentimentNeutral
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.SentimentVeryDissatisfied
import androidx.compose.material.icons.filled.SentimentVerySatisfied
import androidx.compose.material.icons.outlined.SentimentDissatisfied
import androidx.compose.material.icons.outlined.SentimentNeutral
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material.icons.outlined.SentimentVeryDissatisfied
import androidx.compose.material.icons.outlined.SentimentVerySatisfied
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.a22026_12_10.R
import kotlin.math.roundToInt

@Composable
fun EmotionSlider(
    avaliacao: Double,
    modifier: Modifier = Modifier
) {
    val avaliacaoNormalizada = avaliacao.coerceIn(0.0, 5.0).toFloat()
    var larguraBarraPx by remember { mutableFloatStateOf(0f) }

    val rostos = listOf(
        R.drawable.humor1,
        R.drawable.humor2,
        R.drawable.humor3,
        R.drawable.humor4,
        R.drawable.humor5,
    )

    val cores = listOf(
        Color(0xFFE53935), // vermelho
        Color(0xFFFB8C00), // laranja
        Color(0xFFFDD835), // amarelo
        Color(0xFF8BC34A), // verde claro
        Color(0xFF43A047)  // verde escuro
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            rostos.forEach { rosto ->
                Image(
                    painter = painterResource(rosto),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp)
                .onGloballyPositioned { larguraBarraPx = it.size.width.toFloat() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(50))
            ) {
                cores.forEach { cor ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(cor)
                    )
                }
            }

            val posicaoIndicadorPx =
                if (larguraBarraPx == 0f) 0f
                else (avaliacaoNormalizada / 5f) * larguraBarraPx

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (posicaoIndicadorPx - 8.dp.toPx()).roundToInt(),
                            y = 0
                        )
                    }
                    .size(16.dp)
                    .align(Alignment.CenterStart)
                    .background(Color.Gray, CircleShape)
                    .border(2.dp, Color.White, CircleShape)
            )
        }
    }
}