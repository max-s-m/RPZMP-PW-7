package com.example.pw7.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw7.viewmodel.BasicSubstationViewModel

@Composable
fun MvvmLevel1(vm: BasicSubstationViewModel = viewModel()) {
    val stationName by vm.stationName.collectAsState()
    val busVoltage by vm.busVoltageKv.collectAsState()
    var showEditScreen by remember { mutableStateOf(false) }
    var inputVoltage by remember { mutableStateOf(busVoltage.toString()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!showEditScreen) {
            Text(text = stationName, style = MaterialTheme.typography.titleLarge)
            MetricTile(label = "Поточна напруга", value = "$busVoltage кВ")
            Button(onClick = { showEditScreen = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Змінити уставку")
            }
        } else {
            Text(text = "Редагування уставки", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = inputVoltage,
                onValueChange = { inputVoltage = it },
                label = { Text("Нова напруга (кВ)") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    vm.updateVoltage(inputVoltage)
                    showEditScreen = false
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Зберегти та повернутися")
            }
        }
    }
}