package com.example.c12026_12_08.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.c12026_12_08.R
import com.example.c12026_12_08.ui.components.PinField
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

@Composable
fun LoginScreen(

    context: Context,
    onLogin: () -> Unit
) {

    var isError by remember() { mutableStateOf(false) }
    var pin by remember() { mutableStateOf("") }

    LaunchedEffect(isError) {
        if (isError){
            delay(2.seconds)
            isError = false
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null
        )

        Text("Aprender+")

        PinField(
            pin = pin,
            isError = isError,
            onPinChange = {
                pin = it
            }
        )

        Button(
            onClick = {
                if (pin == "3245"){
                    onLogin()
                } else if (pin.length < 4){
                    Toast.makeText(context,"Todos os campos são obrigatorios",Toast.LENGTH_SHORT).show()
                }
                else if (pin.length == 4) {
                    isError = true
                    pin = ""
                    Toast.makeText(context,"Pin Incorreto",Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            Text("Entrar")
        }
    }
}
