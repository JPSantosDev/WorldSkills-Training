package com.example.d12026_12_09.ui.screens

import android.app.DatePickerDialog
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.example.d12026_12_09.ui.components.TeacherCard
import com.example.d12026_12_09.ui.components.TeacherDialog
import com.example.d12026_12_09.ui.models.Categoria
import com.example.d12026_12_09.ui.models.Professor
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CadastroCursoScreen(
    onHome: () -> Unit,
    context: Context,
    categorias: MutableList<Categoria>,
    professores: List<Professor>

) {

    var nomeCompleto by remember { mutableStateOf("") }
    var nomeBreve by remember { mutableStateOf("") }
    var sumario by remember { mutableStateOf("")}
    var categoriaExpanded by remember { mutableStateOf(false)}
    var formatoExpanded by remember { mutableStateOf(false)}
    var categoriaSelected by remember { mutableStateOf("") }
    var formatoSelected by remember { mutableStateOf("") }
    var visivel by remember { mutableStateOf(false) }
    var mostrarTeacher by remember { mutableStateOf(false) }
    var addedProfessores = remember { mutableStateListOf<Professor>() }

    var dataInicio by remember { mutableStateOf("") }
    var dataFim by remember { mutableStateOf("")}


    var mensagem by remember { mutableStateOf("")}

    val formatos = listOf(
        "Atividade Única",
        "Formato Social",
        "Formato tópicos",
        "Formato semanal",
    )





    val formato = DateTimeFormatter.ofPattern("dd/MM/uuuu")
        .withResolverStyle(ResolverStyle.STRICT)

    val inicio = runCatching {
        LocalDate.parse(dataInicio,formato)
    }.getOrNull()

    val fim = runCatching {
        LocalDate.parse(dataFim,formato)
    }.getOrNull()


    when {

        inicio == null -> {
            mensagem = "Data inicial inválida"
        }

        inicio < LocalDate.now() -> {
            mensagem = "Data inicial não pode ser antes da dia atual"
        }

        fim == null -> {
            mensagem = "Data final inválida"
        }

        fim < inicio -> {
            mensagem = "Data fim não pode ser anterior a data inicio"
        }

    }

    val erro = when {

        nomeCompleto.isBlank() -> {
            "Nome completo é obrigatorio"
        }

        nomeCompleto.trim().length !in 10..50 -> {
            "Nome completo deve ter entre 10 e 50 caracteres"
        }

        !nomeCompleto.trim().contains(" ") -> {
            "Informe nome e sobrenome"
        }

        nomeBreve.length < 15 -> {
            "Nome breve deve ter até 15 caracteres"
        }

        sumario.length > 200 -> {
            "Sumário deve ter até 200 caracteres"
        }

        else -> null

    }


    fun abrirCalendario(alterarData:(String) -> Unit) {
        val hoje = LocalDate.now()

        DatePickerDialog(
            context,
            {_,ano,mes,dia->
                alterarData(
                    LocalDate.of(
                        ano,
                        mes,
                        dia
                    ).format(formato)
                )
            },
            hoje.year,
            hoje.monthValue-1,
            hoje.dayOfMonth
        ).show()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("Cursos - Novo")
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            onHome()
                        }
                    ) {
                        Icon(Icons.Default.Home,contentDescription = null)
                    }
                }
            )
        }
    ) { pad->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(pad),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                label = {Text("Nome Completo")},
                value = nomeCompleto,
                onValueChange = {
                    nomeCompleto = it
                }
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                label = {Text("Nome Breve")},
                value = nomeBreve,
                onValueChange = {
                    nomeBreve = it
                }
            )


            Row(

            ) {
                ExposedDropdownMenuBox(
                    expanded = categoriaExpanded,
                    onExpandedChange = {categoriaExpanded = it}
                ) {
                    OutlinedTextField(
                        value = categoriaSelected,
                        onValueChange = {},
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                        readOnly = true,
                        singleLine = true,
                        label = { Text("Categoria") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoriaExpanded) },
                        colors = ExposedDropdownMenuDefaults.textFieldColors(),
                    )

                    ExposedDropdownMenu(expanded = categoriaExpanded, onDismissRequest = { categoriaExpanded = false }) {
                        categorias.forEach { option->
                            DropdownMenuItem(
                                text = { Text(option.nome, style = MaterialTheme.typography.bodyLarge) },
                                onClick = {
                                    categoriaSelected = option.nome

                                    categoriaExpanded = false
                                },
                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                            )
                        }
                    }
                }

                Column (
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Visível")
                    Switch(
                        checked = visivel,
                        onCheckedChange = {
                            visivel = it
                        }
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dataInicioValue"),
                    value = dataInicio,
                    onValueChange = {
                        dataInicio = it
                    },
                    label = {Text("Data Início")},
                    readOnly = true,
                    singleLine = true,
                    trailingIcon = {
                        IconButton(
                            modifier = Modifier.testTag("btnDateInicio"),
                            onClick = {
                                abrirCalendario { dataInicio = it }
                            }
                        ) {
                            Icon(Icons.Default.DateRange,null)
                        }
                    }
                )

                OutlinedTextField (
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dataFimValue"),
                    value = dataFim,
                    onValueChange = {
                        dataFim = it
                    },
                    label = {Text("Data Fim")},
                    readOnly = true,
                    singleLine = true,
                    trailingIcon = {
                        IconButton(
                            modifier = Modifier.testTag("btdDateFim"),
                            onClick = {
                                abrirCalendario { dataFim = it }
                            }
                        ) {
                            Icon(Icons.Default.DateRange,null)
                        }
                    }
                )
            }

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = sumario,
                onValueChange = {sumario = it},
                label = {Text("Sumário do Curso")}
            )

            ExposedDropdownMenuBox(
                modifier = Modifier.fillMaxWidth(),
                expanded = formatoExpanded,
                onExpandedChange = {formatoExpanded = it}
            ) {
                OutlinedTextField(
                    value = formatoSelected,
                    onValueChange = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    readOnly = true,
                    singleLine = true,
                    label = { Text("Formato") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = formatoExpanded) },
                    colors = ExposedDropdownMenuDefaults.textFieldColors(),
                )

                ExposedDropdownMenu(expanded = formatoExpanded, onDismissRequest = { formatoExpanded = false }) {
                    formatos.forEach { option->
                        DropdownMenuItem(
                            text = { Text(option, style = MaterialTheme.typography.bodyLarge) },
                            onClick = {
                                categoriaSelected = option

                                categoriaExpanded = false
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                        )
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Professores")

                IconButton(
                    onClick = {
                        mostrarTeacher = true
                    }
                ) {
                    Icon(Icons.Default.Add,contentDescription = null)
                }
            }
            LazyColumn(
                Modifier.fillMaxWidth()
            ) {
                items(addedProfessores, key = {it.id}){ professor->
                    TeacherCard(
                        professor = professor,
                        onRemove = { addedProfessores.remove(it) },
                    )
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {

                    }

                ) {
                    Text("Salvar")
                }

                Button(
                    onClick = {
                        if (erro != null){
                            Toast.makeText(context,erro,Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("X")
                }
            }

            if (mostrarTeacher){
                TeacherDialog(
                    professores = professores,
                    addedProfessores = addedProfessores,
                    onDismiss = {
                        mostrarTeacher = false
                    }
                )
            }
        }
    }
}