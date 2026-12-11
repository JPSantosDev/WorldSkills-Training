package com.example.a22026_12_10.ui.components

import android.widget.RatingBar
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.a22026_12_10.ui.models.School

@Composable
fun SchoolCard(
    school: School,
    onSchoolDetail: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.onSurface)
            .pointerInput(key1 = {school.id}) {
                detectTapGestures(
                    onTap = {
                        onSchoolDetail()
                    }
                )
            },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(school.nome)
        Estrelas(school.avaliacao)
    }
}

@Composable
fun Estrelas(avaliacao: Double){
    AndroidView(
        factory = {
            RatingBar(it,null,android.R.attr.ratingBarStyleSmall).apply {
                numStars = 5
                stepSize = 0.1f
                setIsIndicator(true)
            }
        },
        update = {
            it.rating = avaliacao.toFloat()
        }
    )
}