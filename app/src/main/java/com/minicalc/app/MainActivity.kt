
package com.minicalc.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MiniCalcApp()
        }
    }
}

private val Background = Color(0xFF101114)
private val NumberColor = Color(0xFF252830)
private val OperatorColor = Color(0xFF343A46)
private val AccentColor = Color(0xFF8B5CF6)
private val TextColor = Color.White

@Composable
fun MiniCalcApp() {
    var display by remember { mutableStateOf("0") }
    var firstNumber by remember { mutableStateOf<Double?>(null) }
    var operation by remember { mutableStateOf<String?>(null) }
    var startNewNumber by remember { mutableStateOf(false) }

    fun calculate() {
        val first = firstNumber ?: return
        val second = display.toDoubleOrNull() ?: return

        val result = when (operation) {
            "+" -> first + second
            "-" -> first - second
            "×" -> first * second
            "÷" -> if (second != 0.0) first / second else null
            else -> null
        }

        display = result?.let {
            if (it.isFinite()) {
                if (it % 1.0 == 0.0) it.toLong().toString()
                else it.toString()
            } else "Erreur"
        } ?: "Erreur"

        firstNumber = null
        operation = null
        startNewNumber = true
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "MiniCalc",
                    color = AccentColor,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    display,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 30.dp),
                    color = TextColor,
                    fontSize = 48.sp,
                    textAlign = TextAlign.End,
                    maxLines = 2
                )

                val rows = listOf(
                    listOf("C", "⌫", "%", "÷"),
                    listOf("7", "8", "9", "×"),
                    listOf("4", "5", "6", "-"),
                    listOf("1", "2", "3", "+"),
                    listOf("0", ".", "=", "")
                )

                rows.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.filter { it.isNotEmpty() }.forEach { key ->
                            val color = when (key) {
                                "=" -> AccentColor
                                "+", "-", "×", "÷", "%" -> OperatorColor
                                "C", "⌫" -> Color(0xFF493342)
                                else -> NumberColor
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(68.dp)
                                    .background(
                                        color,
                                        RoundedCornerShape(18.dp)
                                    )
                                    .clickable {
                                        when (key) {
                                            "C" -> {
                                                display = "0"
                                                firstNumber = null
                                                operation = null
                                                startNewNumber = false
                                            }

                                            "⌫" -> {
                                                if (display.length > 1) {
                                                    display = display.dropLast(1)
                                                } else {
                                                    display = "0"
                                                }
                                            }

                                            "+", "-", "×", "÷" -> {
                                                firstNumber = display.toDoubleOrNull()
                                                operation = key
                                                startNewNumber = true
                                            }

                                            "=" -> calculate()

                                            "%" -> {
                                                display = (
                                                    (display.toDoubleOrNull() ?: 0.0) / 100
                                                ).toString()
                                            }

                                            "." -> {
                                                if (startNewNumber) {
                                                    display = "0."
                                                    startNewNumber = false
                                                } else if (!display.contains(".")) {
                                                    display += "."
                                                }
                                            }

                                            else -> {
                                                if (startNewNumber || display == "0" || display == "Erreur") {
                                                    display = key
                                                    startNewNumber = false
                                                } else {
                                                    display += key
                                                }
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    key,
                                    color = TextColor,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Text(
                    "MiniCalc • Version 1.0",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}
