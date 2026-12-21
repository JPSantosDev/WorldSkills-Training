package com.example.d12026_12_18

import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.d12026_12_18.ui.theme.D120261218Theme

data class Materia(
    val id: Int,
    val nome: String
)

data class Professor(
    val id: Int,
    val nome: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            D120261218Theme {


                var modalCursos by remember { mutableStateOf(false) }
                var modalProfessor by remember { mutableStateOf(false) }
                val cursos = remember {
                    listOf(
                        Materia(1,"Português",),
                        Materia(2,"Matemática",),
                        Materia(3,"Biologia",)
                    )
                }

                val professores = remember {
                    listOf(
                        Professor(1,"Caio Martins"),
                        Professor(2,"Ana Silva")
                    )
                }

                val cursosSelecionados = remember { mutableStateListOf<Materia>()}
                val professoresSelecionados = remember { mutableStateListOf<Professor>()}


                Scaffold() { pad->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(pad),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        Row() {

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp,Color.Black),
                                contentAlignment = Alignment.Center
                                ){

                                Column() {

                                    professoresSelecionados.forEach { curso->
                                        Text(curso.nome)
                                    }
                                }
                            }

                            Spacer(Modifier.width(8.dp))

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp,Color.Black),
                                contentAlignment = Alignment.Center
                            ){
                                Column() {
                                    cursosSelecionados.forEach { curso->
                                        Text(curso.nome)
                                    }

                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        Row() {
                            Button (
                                modifier = Modifier.testTag("btnModalCurso"),
                                onClick = {
                                    modalCursos = true
                                }
                            ) {
                                Text("Modal Curso")
                            }

                            Spacer(Modifier.width(8.dp))

                            Button (
                                modifier = Modifier.testTag("btnModalProf"),
                                onClick = {
                                    modalProfessor = true
                                }
                            ) {
                                Text("Modal Professor")
                            }
                        }

                        Button (
                            modifier = Modifier.testTag("btnGerarRet"),
                            onClick = {
                                if (cursosSelecionados.isEmpty()){
                                    Toast.makeText(this@MainActivity,"Selecione pelo menos um curso",Toast.LENGTH_LONG).show()
                                }

                            }
                        ) {
                            Text("Gerar Relatório")
                        }

                        if(modalCursos) {
                            AlertDialog(
                                onDismissRequest = {
                                    modalCursos = false
                                },
                                title = {
                                    Text("Cursos")
                                },
                                text = {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(cursos, key = {it.id }){curso->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                            ) {
                                                Text(curso.nome)

                                                Text(
                                                    modifier = Modifier.clickable(){
                                                        if (cursosSelecionados.contains(curso)){
                                                            cursosSelecionados.remove(curso)
                                                        } else {
                                                            cursosSelecionados.add(curso)
                                                        }

                                                    }.testTag(curso.nome),
                                                    text = if (cursosSelecionados.contains(curso)) "-" else "+")

                                            }
                                        }
                                    }

                                },
                                confirmButton = {
                                    Button(
                                        modifier = Modifier.testTag("btnFecharModalCurso"),
                                        onClick = {
                                            modalCursos = false
                                        }
                                    ) {
                                        Text("Fechar")
                                    }
                                },

                                )
                        }

                        if (modalProfessor){
                            AlertDialog(
                                onDismissRequest = {
                                    modalProfessor = false
                                },
                                title = {
                                    Text("Professores")
                                },
                                text = {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(professores, key = {it.id}){ professor->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                            ) {
                                                Text(professor.nome)

                                                Text(
                                                    modifier = Modifier.clickable(){
                                                        if (professoresSelecionados.contains(professor)){
                                                            professoresSelecionados.remove(professor)
                                                        } else {
                                                            professoresSelecionados.add(professor)
                                                        }

                                                    }.testTag(professor.nome),
                                                    text = if (professoresSelecionados.contains(professor)) "-" else "+")
                                            }
                                        }
                                    }
                                },
                                confirmButton = {
                                    Button(
                                        modifier = Modifier.testTag("btnFecharModalProfessor"),
                                        onClick = {
                                            modalProfessor = false
                                        }
                                    ) {
                                        Text("Fechar")
                                    }
                                },

                                )
                        }
                    }
                }
            }
        }
    }
}
