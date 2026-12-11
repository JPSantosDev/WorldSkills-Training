package com.example.a22026_12_10

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.a22026_12_10.ui.enums.CurrentScreen
import com.example.a22026_12_10.ui.models.School
import com.example.a22026_12_10.ui.repository.DataRepository
import com.example.a22026_12_10.ui.screen.HomeScreen
import com.example.a22026_12_10.ui.screen.SchoolDetail
import com.example.a22026_12_10.ui.screen.SchoolListScreen
import com.example.a22026_12_10.ui.theme.A220261210Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A220261210Theme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {
    var currentScreen by remember { mutableStateOf(CurrentScreen.SCHOOL_LIST) }
    var clickedSchool by remember { mutableIntStateOf(-1) }
    val schools = remember { mutableStateListOf<School>() }
    var motd by remember { mutableStateOf("") }
    var autorLogado by remember { mutableStateOf("") }
    var idUsuarioLogado by remember { mutableStateOf("") }

    var latitude by remember { mutableStateOf(0.0) }
    var longitude by remember { mutableStateOf(0.0) }

    LaunchedEffect(Unit) {
        schools.addAll(
            DataRepository.getSchoolList().escolas
        )
        motd = DataRepository.getMotd()
    }

    when(currentScreen) {

        CurrentScreen.HOME -> {
            HomeScreen(
                onListSchool = { currentScreen = CurrentScreen.SCHOOL_LIST },
                onMap = { currentScreen = CurrentScreen.MAP },
                onLogout = { currentScreen = CurrentScreen.LOGIN },
                motd = motd
            )
        }

        CurrentScreen.SCHOOL_LIST -> {
            SchoolListScreen(
                schools = schools,
                onSchoolDetail = {
                    clickedSchool = it
                    currentScreen = CurrentScreen.SCHOOL_DETAIL
                },
            )
        }

        CurrentScreen.LOGIN -> {

        }
        CurrentScreen.MAP -> {

        }

        CurrentScreen.SCHOOL_DETAIL -> {
            SchoolDetail(
                id = clickedSchool,
                schools = schools,
                onBack = {
                    currentScreen = CurrentScreen.SCHOOL_LIST
                },
            )
        }
    }
}

