package com.example.a22026_12_10.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.a22026_12_10.ui.components.SchoolCard
import com.example.a22026_12_10.ui.models.School

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchoolListScreen(
    schools: List<School>,
    onSchoolDetail: (Int) -> Unit
){
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Lista de Escolas")
                }
            )
        }
    ) { pad->

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(pad),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),

            ) {
                items(schools.sortedBy { it.nome }, key = {it.id}){ school->
                    SchoolCard(
                        school,
                        onSchoolDetail = {
                            onSchoolDetail(school.id)
                        }
                    )
                }
            }
        }
    }
}