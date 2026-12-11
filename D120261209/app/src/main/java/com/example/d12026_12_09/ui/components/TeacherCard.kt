package com.example.d12026_12_09.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.d12026_12_09.ui.models.Professor

@Composable
fun TeacherCard(
    professor: Professor,
    onRemove: (Professor) -> Unit
) {

    var showTrash by remember { mutableStateOf(false) }

        Row(
            Modifier
                .fillMaxWidth()
                .border(1.dp,Color.White)
                .pointerInput(key1 = professor.id){
                    detectTapGestures(
                        onLongPress = {
                            showTrash = true
                        }
                    )
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(professor.nome)
            if (showTrash){
                IconButton(
                    onClick = {
                        onRemove(professor)
                    }
                ) {
                    Icon(Icons.Default.Delete,contentDescription = null)

            }
        }
    }
}