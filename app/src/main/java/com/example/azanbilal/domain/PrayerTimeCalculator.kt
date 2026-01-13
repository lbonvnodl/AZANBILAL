package com.example.azanbilal.domain

import com.example.azanbilal.data.model.PrayerTime
import java.time.LocalTime

class PrayerTimeCalculator {

    fun getNextPrayer(prayers: List<PrayerTime>, currentTime: LocalTime): PrayerTime? {
        if (prayers.isEmpty()) return null

        // البحث عن أول صلاة وقتها بعد الوقت الحالي
        val nextPrayer = prayers.firstOrNull { it.time.isAfter(currentTime) }

        // إذا لم يجد صلاة في المتبقي من اليوم، تكون الصلاة القادمة هي أول صلاة في اليوم التالي (الفجر)
        return nextPrayer ?: prayers.firstOrNull()
    }
}
