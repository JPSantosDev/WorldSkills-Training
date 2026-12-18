package com.example.d12026_12_17

import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.d12026_12_17.ui.theme.D120261217Theme
import java.util.regex.Pattern


data class Materia(
    val id: Int,
    val nome: String
)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            D120261217Theme {

                var nome by remember { mutableStateOf("") }
                var email by remember { mutableStateOf("") }
                var modalCursos by remember { mutableStateOf(false) }
                var cursos = remember {
                    listOf(
                        Materia(1,"Português",),
                        Materia(2,"Matemática",),
                        Materia(3,"Biologia",)
                    )
                }

                val cursosSelecionados = remember { mutableStateListOf<Materia>()}


                Scaffold() { pad->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(pad),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Button(
                            modifier = Modifier.testTag("btnSalvarCurso"),
                            onClick = {
                                Toast.makeText(this@MainActivity,"Curso salvo com sucesso!", Toast.LENGTH_LONG).show()
                            }
                        ) {
                            Text("Salvar Curso")
                        }

                        Spacer(Modifier.height(8.dp))

                        OutlinedTextField(
                            value = nome,
                            onValueChange = {
                                nome = it
                            }
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                            }
                        )

                        Button(
                            modifier = Modifier.testTag("btnSalvarProfessor"),
                            onClick = {
                                if (nome.isEmpty()){
                                    Toast.makeText(this@MainActivity,"Nome é obrigatorio", Toast.LENGTH_LONG).show()
                                } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                                    Toast.makeText(this@MainActivity,"Email Inválido", Toast.LENGTH_LONG).show()
                                }
                                else {
                                    Toast.makeText(this@MainActivity,"Professor salvo com sucesso", Toast.LENGTH_LONG).show()
                                }
                            }
                        ) {
                            Text("Salvar Professor")
                        }

                        Button (
                            modifier = Modifier.testTag("btnModal"),
                            onClick = {
                                modalCursos = true
                            }
                        ) {
                            Text("Mostrar Modal")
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

                        if(modalCursos){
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

                                                    },
                                                   text = if (cursosSelecionados.contains(curso)) "-" else "+")

                                            }
                                        }
                                    }

                                },
                                confirmButton = {
                                    Button(
                                        onClick = {
                                            modalCursos = false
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


@Composable
fun AppRoot(){

}