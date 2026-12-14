package com.example.pw7.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw7.viewmodel.MediumSubstationViewModel

@Composable
fun MvvmLevel2(vm: MediumSubstationViewModel = viewModel()) {
    val loadText by vm.loadInput.collectAsState()
    val reservePower by vm.reservePowerMw.collectAsState()
    val warning by vm.warningMessage.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Середній MVVM: похідні величини", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = loadText,
            onValueChange = { vm.onLoadChanged(it) },
            label = { Text("Поточне навантаження (МВт)") },
            isError = warning != null,
            supportingText = { if (warning != null) Text(warning!!) },
            modifier = Modifier.fillMaxWidth()
        )

        MetricTile(label = "Номінал підстанції", value = "50.0 МВт")
        MetricTile(label = "Доступний резерв", value = "${String.format("%.1f", reservePower)} МВт")
    }
}