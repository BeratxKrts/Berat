package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppStatsEntity
import com.example.data.CalculationRecord
import com.example.data.CalculationRepository
import com.example.sound.FantaSoundPlayer
import com.example.ui.components.MascotState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat

data class CalculatorUiState(
    val expression: String = "",
    val resultText: String = "0",
    val mascotState: MascotState = MascotState.IDLE,
    val isSoundEnabled: Boolean = true,
    val fantaDrunkToday: Int = 0,
    val totalCalculations: Int = 0,
    val historyList: List<CalculationRecord> = emptyList(),
    val isHistoryOpen: Boolean = false,
    val errorMessage: String? = null,
    val lastDrinkTimestamp: Long = 0L
)

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CalculationRepository
    val soundPlayer: FantaSoundPlayer = FantaSoundPlayer(application)

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private var drinkingJob: Job? = null
    private var currentStatsEntity: AppStatsEntity? = null

    init {
        val database = AppDatabase.getDatabase(application)
        repository = CalculationRepository(database.calculationDao())

        // Collect History and Stats from Room
        viewModelScope.launch {
            repository.history.collectLatest { records ->
                _uiState.value = _uiState.value.copy(historyList = records)
            }
        }

        viewModelScope.launch {
            repository.stats.collectLatest { stats ->
                currentStatsEntity = stats
                val today = repository.getCurrentDateString()
                val isNewDay = stats?.lastDateString != today
                val fantaToday = if (isNewDay) 0 else (stats?.fantaDrunkToday ?: 0)
                val totalCalcs = stats?.totalCalculations ?: 0

                _uiState.value = _uiState.value.copy(
                    fantaDrunkToday = fantaToday,
                    totalCalculations = totalCalcs
                )
            }
        }
    }

    fun onDigitClick(digit: String) {
        soundPlayer.playClickSound()
        val currentExp = _uiState.value.expression
        val newExp = if (currentExp == "0") digit else currentExp + digit
        _uiState.value = _uiState.value.copy(
            expression = newExp,
            errorMessage = null,
            mascotState = MascotState.TYPING
        )
    }

    fun onOperatorClick(operator: String) {
        soundPlayer.playClickSound()
        val currentExp = _uiState.value.expression
        val displayOp = when (operator) {
            "*" -> "×"
            "/" -> "÷"
            else -> operator
        }

        if (currentExp.isEmpty()) {
            // Use current result if available
            val res = _uiState.value.resultText
            if (res.isNotEmpty() && res != "0" && !res.contains("bölünemez")) {
                _uiState.value = _uiState.value.copy(
                    expression = res + displayOp,
                    mascotState = MascotState.TYPING
                )
            } else if (displayOp == "-") {
                _uiState.value = _uiState.value.copy(expression = "-")
            }
            return
        }

        val lastChar = currentExp.last().toString()
        val newExp = if (isOperatorChar(lastChar)) {
            currentExp.dropLast(1) + displayOp
        } else {
            currentExp + displayOp
        }

        _uiState.value = _uiState.value.copy(
            expression = newExp,
            mascotState = MascotState.TYPING
        )
    }

    fun onDecimalClick() {
        soundPlayer.playClickSound()
        val currentExp = _uiState.value.expression
        if (currentExp.isEmpty() || isOperatorChar(currentExp.last().toString())) {
            _uiState.value = _uiState.value.copy(expression = currentExp + "0.")
            return
        }

        // Check if current active number segment already has a decimal
        val lastNumberSegment = currentExp.split("+", "-", "×", "÷", "%").last()
        if (!lastNumberSegment.contains(".")) {
            _uiState.value = _uiState.value.copy(expression = currentExp + ".")
        }
    }

    fun onPercentClick() {
        soundPlayer.playClickSound()
        val currentExp = _uiState.value.expression
        if (currentExp.isNotEmpty() && !isOperatorChar(currentExp.last().toString())) {
            _uiState.value = _uiState.value.copy(expression = "$currentExp%")
        }
    }

    fun onToggleSignClick() {
        soundPlayer.playClickSound()
        val currentExp = _uiState.value.expression
        if (currentExp.isEmpty()) return

        // Toggle sign on current last number token
        val lastOpIndex = currentExp.indexOfLast { isOperatorChar(it.toString()) && it != '-' }
        if (currentExp.startsWith("-") && lastOpIndex <= 0) {
            _uiState.value = _uiState.value.copy(expression = currentExp.substring(1))
        } else if (!currentExp.contains("-")) {
            _uiState.value = _uiState.value.copy(expression = "-$currentExp")
        }
    }

    fun onBackspaceClick() {
        soundPlayer.playClickSound()
        val currentExp = _uiState.value.expression
        if (currentExp.isNotEmpty()) {
            _uiState.value = _uiState.value.copy(
                expression = currentExp.dropLast(1),
                mascotState = MascotState.TYPING
            )
        }
    }

    fun onClearClick() {
        soundPlayer.playClickSound()
        _uiState.value = _uiState.value.copy(
            expression = "",
            resultText = "0",
            errorMessage = null,
            mascotState = MascotState.IDLE
        )
    }

    fun onEqualsClick() {
        val exp = _uiState.value.expression
        if (exp.isEmpty()) return

        val evaluatedResult = evaluateExpression(exp)

        if (evaluatedResult == "Sıfıra bölünemez!") {
            _uiState.value = _uiState.value.copy(
                resultText = evaluatedResult,
                errorMessage = evaluatedResult,
                mascotState = MascotState.IDLE
            )
            return
        }

        // Successful evaluation!
        soundPlayer.playSuccessSound()
        val formattedResult = formatNumberResult(evaluatedResult)

        _uiState.value = _uiState.value.copy(
            resultText = formattedResult,
            expression = "",
            errorMessage = null
        )

        // Save to Database & Trigger Fanta Drinking Animation
        viewModelScope.launch {
            repository.addCalculation(
                expression = exp,
                result = formattedResult,
                currentStats = currentStatsEntity
            )
            triggerFantaDrinkingSequence()
        }
    }

    fun onManualOfferFanta() {
        viewModelScope.launch {
            repository.manualFantaOffer(currentStatsEntity)
            triggerFantaDrinkingSequence()
        }
    }

    private fun triggerFantaDrinkingSequence() {
        drinkingJob?.cancel()
        drinkingJob = viewModelScope.launch {
            // 1. Play drinking sound and show mascot drinking phase
            soundPlayer.playDrinkingSound()
            _uiState.value = _uiState.value.copy(
                mascotState = MascotState.DRINKING,
                lastDrinkTimestamp = System.currentTimeMillis()
            )

            delay(2200)

            // 2. Play satisfied sound & show "Ahhh! 😋" satisfied phase
            soundPlayer.playSatisfiedAhhhSound()
            _uiState.value = _uiState.value.copy(mascotState = MascotState.SATISFIED)

            delay(1800)

            // 3. Return to Idle
            _uiState.value = _uiState.value.copy(mascotState = MascotState.IDLE)
        }
    }

    fun toggleSound() {
        val newState = !_uiState.value.isSoundEnabled
        soundPlayer.isSoundEnabled = newState
        _uiState.value = _uiState.value.copy(isSoundEnabled = newState)
    }

    fun toggleHistorySheet(open: Boolean) {
        _uiState.value = _uiState.value.copy(isHistoryOpen = open)
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun useHistoryRecord(record: CalculationRecord) {
        _uiState.value = _uiState.value.copy(
            expression = record.result,
            isHistoryOpen = false
        )
    }

    private fun isOperatorChar(str: String): Boolean {
        return str == "+" || str == "-" || str == "×" || str == "÷" || str == "*" || str == "/"
    }

    /**
     * Expression Evaluator handling precedence (+, -, ×, ÷, %)
     */
    private fun evaluateExpression(rawExp: String): String {
        try {
            var exp = rawExp.replace("×", "*").replace("÷", "/")

            // Tokenize expression
            val tokens = mutableListOf<String>()
            var currentToken = StringBuilder()

            var i = 0
            while (i < exp.length) {
                val c = exp[i]
                if (c == '+' || c == '*' || c == '/' || c == '%') {
                    if (currentToken.isNotEmpty()) {
                        tokens.add(currentToken.toString())
                        currentToken = StringBuilder()
                    }
                    tokens.add(c.toString())
                } else if (c == '-') {
                    // Check if unary minus (at start or after another operator)
                    if (currentToken.isEmpty() && (tokens.isEmpty() || isOperatorChar(tokens.last()))) {
                        currentToken.append(c)
                    } else {
                        if (currentToken.isNotEmpty()) {
                            tokens.add(currentToken.toString())
                            currentToken = StringBuilder()
                        }
                        tokens.add("-")
                    }
                } else {
                    currentToken.append(c)
                }
                i++
            }
            if (currentToken.isNotEmpty()) {
                tokens.add(currentToken.toString())
            }

            if (tokens.isEmpty()) return "0"

            // First pass: Handle percentages (%)
            val passPercentage = mutableListOf<String>()
            var idx = 0
            while (idx < tokens.size) {
                val token = tokens[idx]
                if (token == "%") {
                    if (passPercentage.isNotEmpty()) {
                        val prevVal = passPercentage.removeAt(passPercentage.size - 1).toDoubleOrNull() ?: 0.0
                        passPercentage.add((prevVal / 100.0).toString())
                    }
                } else {
                    passPercentage.add(token)
                }
                idx++
            }

            // Second pass: Multiply & Divide (*, /)
            val passMulDiv = mutableListOf<String>()
            var j = 0
            while (j < passPercentage.size) {
                val token = passPercentage[j]
                if (token == "*" || token == "/") {
                    if (passMulDiv.isEmpty() || j + 1 >= passPercentage.size) return "Hata"
                    val left = passMulDiv.removeAt(passMulDiv.size - 1).toDoubleOrNull() ?: 0.0
                    val right = passPercentage[j + 1].toDoubleOrNull() ?: 0.0

                    if (token == "/" && right == 0.0) {
                        return "Sıfıra bölünemez!"
                    }

                    val res = if (token == "*") left * right else left / right
                    passMulDiv.add(res.toString())
                    j++ // Skip right operand
                } else {
                    passMulDiv.add(token)
                }
                j++
            }

            // Third pass: Add & Subtract (+, -)
            if (passMulDiv.isEmpty()) return "0"
            var accumulator = passMulDiv[0].toDoubleOrNull() ?: 0.0

            var k = 1
            while (k < passMulDiv.size) {
                val op = passMulDiv[k]
                if (k + 1 < passMulDiv.size) {
                    val nextVal = passMulDiv[k + 1].toDoubleOrNull() ?: 0.0
                    if (op == "+") accumulator += nextVal
                    if (op == "-") accumulator -= nextVal
                    k++
                }
                k++
            }

            return accumulator.toString()
        } catch (_: Exception) {
            return "Hata"
        }
    }

    private fun formatNumberResult(rawStr: String): String {
        return try {
            val dVal = rawStr.toDouble()
            val bd = BigDecimal(dVal).setScale(8, RoundingMode.HALF_UP).stripTrailingZeros()
            val df = DecimalFormat("#,##0.########")
            df.format(bd)
        } catch (_: Exception) {
            rawStr
        }
    }
}
