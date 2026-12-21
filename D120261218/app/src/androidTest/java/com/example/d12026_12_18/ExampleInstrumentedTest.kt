package com.example.d12026_12_18

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*
import org.junit.Rule

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    fun tag(nome: String) = composeTestRule.onNodeWithTag(nome)

    fun esperar(){
        Thread.sleep(5000)
    }

    @Test
    fun TestD1() {

        tag("btnModalCurso").performClick()
        esperar()
        tag("Biologia").performClick()
        esperar()
        tag("Matemática").performClick()
        esperar()
        tag("btnFecharModalCurso").performClick()
        esperar()

        tag("btnModalProf").performClick()
        esperar()
        tag("Caio Martins").performClick()
        esperar()
        tag("Ana Silva").performClick()
        esperar()

    }
}