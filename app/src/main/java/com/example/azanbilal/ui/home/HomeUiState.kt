package com.example.azanbilal.ui.home

import kotlin.time.Duration

data class PrayerUiModel(
    val name: String,
    val time: String,
    val isNext: Boolean
)

sealed class HomeUiState {
    object Loading : HomeUiState()

    data class Ready(
        val city: String = "مكة المكرمة",
        val country: String = "المملكة العربية السعودية",
        val gregorianDate: String = "",
        val hijriDate: String = "",
        val dayName: String = "",
        val nextPrayerName: String = "",
        val timeLeft: Duration,
        val prayers: List<PrayerUiModel>
    ) : HomeUiState()

    data class Error(val message: String) : HomeUiState()
}
