package com.example.pw7.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pw7.model.SubstationAnalyzer
import com.example.pw7.model.SubstationUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class BasicSubstationViewModel : ViewModel() {
    private val _stationName = MutableStateFlow("Підстанція ТП-17")
    val stationName: StateFlow<String> = _stationName.asStateFlow()

    private val _busVoltageKv = MutableStateFlow(110)
    val busVoltageKv: StateFlow<Int> = _busVoltageKv.asStateFlow()

    fun updateVoltage(newVoltageText: String) {
        val parsed = newVoltageText.toIntOrNull()
        if (parsed != null && parsed in 1..500) {
            _busVoltageKv.value = parsed
        }
    }
}


class MediumSubstationViewModel : ViewModel() {
    private val _loadInput = MutableStateFlow("25")
    val loadInput: StateFlow<String> = _loadInput.asStateFlow()

    private val _reservePowerMw = MutableStateFlow(25.0)
    val reservePowerMw: StateFlow<Double> = _reservePowerMw.asStateFlow()

    private val _warningMessage = MutableStateFlow<String?>(null)
    val warningMessage: StateFlow<String?> = _warningMessage.asStateFlow()

    fun onLoadChanged(value: String) {
        _loadInput.value = value
        val numeric = value.toDoubleOrNull()
        when {
            numeric == null || numeric < 0 -> {
                _warningMessage.value = "Введіть коректне число МВт"
                _reservePowerMw.value = 0.0
            }
            numeric > 50.0 -> {
                _warningMessage.value = "Перевантаження! Максимум 50 МВт"
                _reservePowerMw.value = 0.0
            }
            else -> {
                _warningMessage.value = null
                _reservePowerMw.value = 50.0 - numeric
            }
        }
    }
}


class AdvancedSubstationViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<SubstationUiState>(SubstationUiState.Idle)
    val uiState: StateFlow<SubstationUiState> = _uiState.asStateFlow()

    fun runDiagnostics(voltageText: String, currentText: String) {
        val voltage = voltageText.toDoubleOrNull()
        val current = currentText.toDoubleOrNull()

        if (voltage == null || current == null || voltage <= 0 || current <= 0) {
            _uiState.value = SubstationUiState.Error("Некоректні значення напруги або струму")
            return
        }

        viewModelScope.launch {
            _uiState.value = SubstationUiState.Loading
            delay(700) // Асинхронне моделювання опитування датчиків підстанції
            _uiState.value = SubstationAnalyzer.analyzeLoad(voltage, current)
        }
    }
}