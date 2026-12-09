package com.example.c12026_12_08.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.c12026_12_08.R
import com.example.c12026_12_08.ui.models.AppState
import com.example.c12026_12_08.ui.preferences.AppPreferences
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlin.time.Duration.Companion.seconds

@Composable
fun SplashScreen(
    preferences: AppPreferences,
    onSplashEnd: () -> Unit
){


    LaunchedEffect(Unit) {

        val splashSeen = preferences.state.first().splashSeen

        if (splashSeen){
            delay(1.seconds)
        } else {
            delay(10.seconds)
            preferences.splashSeen(true)
        }
        onSplashEnd()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null
        )
        CircularProgressIndicator()
    }

}