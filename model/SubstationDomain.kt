package com.example.pw7.model


sealed interface SubstationUiState {
    data object Idle : SubstationUiState
    data object Loading : SubstationUiState
    data class Success(
        val activePowerMw: Double,
        val lossesMw: Double,
        val loadPercent: Int
    ) : SubstationUiState
    data class Error(val message: String) : SubstationUiState
}


object SubstationAnalyzer {
    fun analyzeLoad(voltageKv: Double, currentA: Double): SubstationUiState.Success {
        val activePowerMw = (1.732 * voltageKv * currentA * 0.92) / 1000.0
        val lossesMw = activePowerMw * 0.035
        val loadPercent = ((activePowerMw / 50.0) * 100).toInt().coerceIn(0, 100)
        return SubstationUiState.Success(
            activePowerMw = activePowerMw,
            lossesMw = lossesMw,
            loadPercent = loadPercent
        )
    }
}