package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkButtonBg
import com.example.ui.theme.DarkOperatorBg
import com.example.ui.theme.DarkSpecialBg
import com.example.ui.theme.FantaOrange
import com.example.ui.theme.FantaOrangeDark
import com.example.ui.theme.FantaYellow

enum class KeypadType {
    DIGIT,
    OPERATOR,
    SPECIAL,
    EQUALS
}

@Composable
fun CalculatorKeypad(
    onDigitClick: (String) -> Unit,
    onOperatorClick: (String) -> Unit,
    onDecimalClick: () -> Unit,
    onPercentClick: () -> Unit,
    onToggleSignClick: () -> Unit,
    onBackspaceClick: () -> Unit,
    onClearClick: () -> Unit,
    onEqualsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: C, ⌫, %, ÷
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalcButton("C", KeypadType.SPECIAL, testTag = "btn_clear", modifier = Modifier.weight(1f)) { onClearClick() }
            CalcButton("⌫", KeypadType.SPECIAL, testTag = "btn_backspace", modifier = Modifier.weight(1f)) { onBackspaceClick() }
            CalcButton("%", KeypadType.SPECIAL, testTag = "btn_percent", modifier = Modifier.weight(1f)) { onPercentClick() }
            CalcButton("÷", KeypadType.OPERATOR, testTag = "btn_divide", modifier = Modifier.weight(1f)) { onOperatorClick("/") }
        }

        // Row 2: 7, 8, 9, ×
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalcButton("7", KeypadType.DIGIT, testTag = "btn_7", modifier = Modifier.weight(1f)) { onDigitClick("7") }
            CalcButton("8", KeypadType.DIGIT, testTag = "btn_8", modifier = Modifier.weight(1f)) { onDigitClick("8") }
            CalcButton("9", KeypadType.DIGIT, testTag = "btn_9", modifier = Modifier.weight(1f)) { onDigitClick("9") }
            CalcButton("×", KeypadType.OPERATOR, testTag = "btn_multiply", modifier = Modifier.weight(1f)) { onOperatorClick("*") }
        }

        // Row 3: 4, 5, 6, -
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalcButton("4", KeypadType.DIGIT, testTag = "btn_4", modifier = Modifier.weight(1f)) { onDigitClick("4") }
            CalcButton("5", KeypadType.DIGIT, testTag = "btn_5", modifier = Modifier.weight(1f)) { onDigitClick("5") }
            CalcButton("6", KeypadType.DIGIT, testTag = "btn_6", modifier = Modifier.weight(1f)) { onDigitClick("6") }
            CalcButton("-", KeypadType.OPERATOR, testTag = "btn_minus", modifier = Modifier.weight(1f)) { onOperatorClick("-") }
        }

        // Row 4: 1, 2, 3, +
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalcButton("1", KeypadType.DIGIT, testTag = "btn_1", modifier = Modifier.weight(1f)) { onDigitClick("1") }
            CalcButton("2", KeypadType.DIGIT, testTag = "btn_2", modifier = Modifier.weight(1f)) { onDigitClick("2") }
            CalcButton("3", KeypadType.DIGIT, testTag = "btn_3", modifier = Modifier.weight(1f)) { onDigitClick("3") }
            CalcButton("+", KeypadType.OPERATOR, testTag = "btn_plus", modifier = Modifier.weight(1f)) { onOperatorClick("+") }
        }

        // Row 5: +/-, 0, ., =
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalcButton("+/-", KeypadType.DIGIT, testTag = "btn_toggle_sign", modifier = Modifier.weight(1f)) { onToggleSignClick() }
            CalcButton("0", KeypadType.DIGIT, testTag = "btn_0", modifier = Modifier.weight(1f)) { onDigitClick("0") }
            CalcButton(".", KeypadType.DIGIT, testTag = "btn_decimal", modifier = Modifier.weight(1f)) { onDecimalClick() }
            CalcButton("=", KeypadType.EQUALS, testTag = "btn_equals", modifier = Modifier.weight(1f)) { onEqualsClick() }
        }
    }
}

@Composable
fun CalcButton(
    text: String,
    type: KeypadType,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        animationSpec = tween(durationMillis = 100),
        label = "button_scale"
    )

    val (bgColor, textColor) = when (type) {
        KeypadType.OPERATOR -> Pair(DarkOperatorBg, Color.White)
        KeypadType.SPECIAL -> Pair(DarkSpecialBg, FantaYellow)
        KeypadType.EQUALS -> Pair(FantaOrange, Color.White)
        KeypadType.DIGIT -> Pair(DarkButtonBg, Color.White)
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = if (type == KeypadType.EQUALS) 6.dp else 2.dp),
        modifier = modifier
            .height(64.dp)
            .scale(scale)
            .testTag(testTag)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .background(
                    if (type == KeypadType.EQUALS) {
                        Brush.horizontalGradient(listOf(FantaOrange, FantaOrangeDark))
                    } else {
                        Brush.linearGradient(listOf(bgColor, bgColor.copy(alpha = 0.85f)))
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = textColor,
                fontSize = if (text.length > 2) 18.sp else 24.sp,
                fontWeight = if (type == KeypadType.EQUALS || type == KeypadType.OPERATOR) FontWeight.Bold else FontWeight.SemiBold
            )
        }
    }
}
