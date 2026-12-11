package com.example.d12026_12_09.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.d12026_12_09.ui.models.Professor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherDialog(
    professores: List<Professor>,
    onDismiss: () -> Unit,
    addedProfessores: MutableList<Professor>

    ){

    AlertDialog(
        onDismissRequest = {
            onDismiss()
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                }
            ) {
                Text("X")
            }

        },
        text = {
            Column(Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LazyColumn(
                    Modifier.fillMaxWidth()
                ) {
                    items(professores, key = {it.id}){ professor->

                        Column(
                            modifier = Modifier.clickable(){
                               if (professor in addedProfessores){
                                   addedProfessores.remove(professor)
                               } else
                                   addedProfessores.add(professor)
                            }
                        ) {
                            Text(professor.nome)
                            Icon(
                                if (professor in addedProfessores) Icons.Default.Remove else Icons.Default.Add,
                                contentDescription = null
                            )
                        }

                    }
                }

            }
        },
        title = {
            Row(Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Professores")
            }
        }




    )
}