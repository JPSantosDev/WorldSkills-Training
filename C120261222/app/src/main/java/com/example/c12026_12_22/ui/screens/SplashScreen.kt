package com.example.c12026_12_22.ui.screens

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LogoDev
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.c12026_12_22.ui.models.AppState
import com.example.c12026_12_22.ui.preferences.AppPreferences
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlin.time.Duration.Companion.seconds

@Composable
fun SplashScreen(
    onSplashEnd: () -> Unit
){
    val context = LocalContext.current
    val preferences = remember { AppPreferences(context) }

    val rotacao by rememberInfiniteTransition(label = "").animateFloat(
        initialValue = 180f,
        targetValue = 540f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3400

                180f at 350
                270f at 850
                270f at 1150
                360f at 1700
                360f at 2100
                450f at 2550
                450f at 2900
            }
        ),
        label = ""
    )




    LaunchedEffect(Unit) {

        val state = preferences.state.first()

        if (state.splashSeen){
            delay(3.seconds)
            onSplashEnd()
        } else {
            delay(10.seconds)
            preferences.seeSplash(true)
        }
        onSplashEnd()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .drawBehind {
                rotate(rotacao) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(
                                Color(0xFF5A00FB),
                                Color(0xFF3C00A7),
                                Color(0xFF1E0053),
                                Color(0xFF101010)
                            )
                        ),
                        radius = size.maxDimension
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Default.LogoDev,
            contentDescription = null,
            modifier = Modifier.size(100.dp)
        )
    }
}