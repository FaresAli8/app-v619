package com.example.calculator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import net.objecthunter.exp4j.ExpressionBuilder

class CalculatorViewModel : ViewModel() {
    var expression by mutableStateOf("")
    var result by mutableStateOf("")
    val history = mutableStateListOf<String>()

    fun onAction(action: CalculatorAction) {
        when (action) {
            is CalculatorAction.Number -> expression += action.number
            is CalculatorAction.Operation -> expression += action.symbol
            is CalculatorAction.Clear -> {
                expression = ""
                result = ""
            }
            is CalculatorAction.Delete -> {
                if (expression.isNotEmpty()) {
                    expression = expression.dropLast(1)
                }
            }
            is CalculatorAction.Calculate -> calculate()
            is CalculatorAction.HistoryClear -> history.clear()
        }
    }

    private fun calculate() {
        try {
            val evalExpression = expression
                .replace("×", "*")
                .replace("÷", "/")
                .replace("√", "sqrt")
            
            val builder = ExpressionBuilder(evalExpression).build()
            val evalResult = builder.evaluate()
            
            val formattedResult = if (evalResult % 1 == 0.0) {
                evalResult.toLong().toString()
            } else {
                evalResult.toString()
            }
            
            history.add(0, "$expression = $formattedResult")
            result = formattedResult
            expression = formattedResult
        } catch (e: Exception) {
            result = "Error"
        }
    }
}

sealed class CalculatorAction {
    data class Number(val number: Int) : CalculatorAction()
    data class Operation(val symbol: String) : CalculatorAction()
    object Clear : CalculatorAction()
    object Delete : CalculatorAction()
    object Calculate : CalculatorAction()
    object HistoryClear : CalculatorAction()
}