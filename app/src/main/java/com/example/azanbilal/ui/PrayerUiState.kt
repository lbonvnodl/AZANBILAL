package com.example.azanbilal.ui

import com.example.azanbilal.data.model.PrayerTime
import java.time.Duration

data class PrayerUiState(
    val nextPrayer: PrayerTime? = null,
    val timeLeft: Duration? = null,
    val allPrayers: List<PrayerTime> = emptyList()
)
