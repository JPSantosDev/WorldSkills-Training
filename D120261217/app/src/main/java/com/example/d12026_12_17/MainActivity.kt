package com.example.d12026_12_17

import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.d12026_12_17.ui.theme.D120261217Theme
import java.util.regex.Pattern

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            D120261217Theme {

                var nome by remember { mutableStateOf("") }
                var email by remember { mutableStateOf("") }

                Scaffold() { pad->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(pad)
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
                    }
                }
            }
        }
    }
}


@Composable
fun AppRoot(){

}