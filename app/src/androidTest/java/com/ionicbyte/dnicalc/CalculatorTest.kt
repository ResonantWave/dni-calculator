package com.ionicbyte.dnicalc

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class CalculatorTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()
    private fun tap(text: String) = ui.onNodeWithText(text).performScrollTo().performClick()
    private fun input(text: String) = ui.onNodeWithTag("input").performTextReplacement(text)

    @Test fun calculateAndReset() {
        input("00000000")
        tap("Calcular letra")
        ui.onNodeWithText("00000000T").assertExists()
        tap("Nuevo cálculo")
        ui.onNodeWithText("00000000T").assertDoesNotExist()
        tap("NIE")
        input("x1234567")
        tap("Calcular letra")
        ui.onNodeWithText("X1234567L").assertExists()
    }

    @Test fun recheckOnEdit() {
        ui.onNodeWithText("Validar").performClick()
        input("12.345.678-z")
        ui.onNodeWithText("Control correcto").assertExists()
        input("12345677Z")
        ui.onNodeWithText("Control incorrecto").assertExists()
        input("12345677")
        ui.onNodeWithText("Control incorrecto").assertDoesNotExist()
        input("B12345674")
        ui.onNodeWithText("Control correcto").assertExists()
        ui.onNodeWithText("Guía").performClick()
        ui.onNodeWithText("Privacidad").performScrollTo().assertIsDisplayed()
    }
}
