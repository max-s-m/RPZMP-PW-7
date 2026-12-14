package com.example.pw7.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw7.model.SubstationUiState
import com.example.pw7.viewmodel.AdvancedSubstationViewModel

@Composable
fun MvvmLevel3(vm: AdvancedSubstationViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    var voltage by remember { mutableStateOf("110") }
    var current by remember { mutableStateOf("180") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.widthIn(max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Діагностика підстанції (MVVM)", style = MaterialTheme.typography.titleLarge)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = voltage,
                    onValueChange = { voltage = it },
                    label = { Text("Напруга (кВ)") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = current,
                    onValueChange = { current = it },
                    label = { Text("Струм (А)") },
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = { vm.runDiagnostics(voltage, current) },
                enabled = state !is SubstationUiState.Loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Виконати розрахунок")
            }

            when (val currentState = state) {
                is SubstationUiState.Idle -> {
                    Text("Натисніть кнопку для асинхронного опитування підстанції")
                }
                is SubstationUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }
                is SubstationUiState.Success -> {
                    MetricTile("Активна потужність", "${String.format("%.2f", currentState.activePowerMw)} МВт")
                    MetricTile("Втрати в трансформаторі", "${String.format("%.2f", currentState.lossesMw)} МВт")
                    MetricTile("Завантаження", "${currentState.loadPercent}%")
                }
                is SubstationUiState.Error -> {
                    Text(text = currentState.message, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}