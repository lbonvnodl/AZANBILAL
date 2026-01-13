package com.example.azanbilal.data.model

import androidx.annotation.StringRes
import com.example.azanbilal.R

enum class AdhanSource {
    HARAM, MADINA, AQSA
}

enum class AdhanType {
    FULL, TAKBIR
}

@StringRes
fun AdhanSource.title(): Int = when (this) {
    AdhanSource.HARAM -> R.string.azan_haram
    AdhanSource.MADINA -> R.string.azan_madina
    AdhanSource.AQSA -> R.string.azan_aqsa
}

@StringRes
fun AdhanType.title(): Int = when (this) {
    AdhanType.FULL -> R.string.azan_full
    AdhanType.TAKBIR -> R.string.azan_takbir
}

data class AdhanSettings(
    val source: AdhanSource = AdhanSource.HARAM,
    val type: AdhanType = AdhanType.FULL
)
