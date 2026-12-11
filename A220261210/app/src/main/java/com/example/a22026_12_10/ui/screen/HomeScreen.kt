package com.example.a22026_12_10.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.a22026_12_10.R
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onListSchool: () -> Unit,
    onMap: () -> Unit,
    onLogout: () -> Unit,
    motd: String
) {


    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerState) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Row() {
                        Icon(
                            painter = painterResource(R.drawable.ic_launcher_foreground),
                            contentDescription = null
                        )
                        Text("Aprender+")
                    }
                    HorizontalDivider()

                    Spacer(Modifier.height(12.dp))

                    NavigationDrawerItem(
                        label = {Text("Lista de Escolas")},
                        selected = false,
                        onClick = onListSchool
                    )
                    NavigationDrawerItem(
                        label = {Text("Mapa")},
                        selected = false,
                        onClick = onMap
                    )

                    NavigationDrawerItem(
                        label = {Text("Logout")},
                        selected = false,
                        onClick = onLogout
                    )
                }
            }
        },
    ){
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Bem Vindo, Júlia")
            Text(motd)
        }

    }

}