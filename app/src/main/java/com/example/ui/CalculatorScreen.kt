package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CalculatorKeypad
import com.example.ui.components.FantaBotMascot
import com.example.ui.components.HistoryBottomSheet
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.FantaOrange
import com.example.ui.theme.FantaYellow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(viewModel: CalculatorViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocalDrink,
                            contentDescription = null,
                            tint = FantaOrange,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Fanta Hesap Makinesi",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    // Mute / Unmute Button
                    IconButton(
                        onClick = { viewModel.toggleSound() },
                        modifier = Modifier.testTag("sound_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (uiState.isSoundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = "Ses Aç/Kapat",
                            tint = if (uiState.isSoundEnabled) FantaYellow else Color.Gray
                        )
                    }

                    // History Button
                    IconButton(
                        onClick = { viewModel.toggleHistorySheet(true) },
                        modifier = Modifier.testTag("history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Geçmiş",
                            tint = FantaOrange
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            // 1. Mascot View (FantaBot with animated drinking sequence)
            FantaBotMascot(
                mascotState = uiState.mascotState,
                fantaCountToday = uiState.fantaDrunkToday,
                onOfferFanta = { viewModel.onManualOfferFanta() }
            )

            // 2. Calculator Display Screen
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    // Expression Preview (Scrollable horizontally)
                    val scrollState = rememberScrollState()
                    Text(
                        text = uiState.expression.ifEmpty { " " },
                        color = Color.LightGray,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(scrollState)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Result Display Text
                    Text(
                        text = uiState.resultText,
                        color = if (uiState.errorMessage != null) Color(0xFFFF5252) else FantaOrange,
                        fontSize = when {
                            uiState.resultText.length > 12 -> 26.sp
                            uiState.resultText.length > 8 -> 32.sp
                            else -> 40.sp
                        },
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("result_text")
                    )
                }
            }

            // 3. Calculator Keypad Buttons Matrix
            CalculatorKeypad(
                onDigitClick = { viewModel.onDigitClick(it) },
                onOperatorClick = { viewModel.onOperatorClick(it) },
                onDecimalClick = { viewModel.onDecimalClick() },
                onPercentClick = { viewModel.onPercentClick() },
                onToggleSignClick = { viewModel.onToggleSignClick() },
                onBackspaceClick = { viewModel.onBackspaceClick() },
                onClearClick = { viewModel.onClearClick() },
                onEqualsClick = { viewModel.onEqualsClick() },
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // 4. History Bottom Sheet Modal
        if (uiState.isHistoryOpen) {
            HistoryBottomSheet(
                sheetState = sheetState,
                historyList = uiState.historyList,
                totalCalculations = uiState.totalCalculations,
                fantaDrunkToday = uiState.fantaDrunkToday,
                onRecordClick = { record -> viewModel.useHistoryRecord(record) },
                onClearHistory = { viewModel.clearHistory() },
                onDismiss = { viewModel.toggleHistorySheet(false) }
            )
        }
    }
}
