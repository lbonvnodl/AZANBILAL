package com.example.azanbilal.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import com.example.azanbilal.data.location.LocationResult
import com.example.azanbilal.data.location.LocationService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.util.*
import kotlin.time.toKotlinDuration

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val locationService = LocationService(application)
    private var timerJob: Job? = null
    private var currentCoordinates: Coordinates? = null

    private val _homeUiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val homeUiState: StateFlow<HomeUiState> = _homeUiState.asStateFlow()

    init {
        startLocationAndPrayers()
    }

    fun startLocationAndPrayers() {
        _homeUiState.value = HomeUiState.Loading
        viewModelScope.launch {
            when (val result = locationService.getCurrentLocation()) {
                is LocationResult.Success -> {
                    val coords = Coordinates(result.latitude, result.longitude)
                    currentCoordinates = coords
                    loadPrayers(coords)
                }
                is LocationResult.Error -> {
                    // تحسين الاستقرار: استخدام إحداثيات مكة المكرمة كحل افتراضي عند فشل الـ GPS
                    val fallbackCoords = Coordinates(21.4225, 39.8262)
                    currentCoordinates = fallbackCoords
                    loadPrayers(fallbackCoords)
                }
            }
        }
    }

    private fun loadPrayers(coordinates: Coordinates) {
        viewModelScope.launch {
            try {
                calculatePrayerTimes(coordinates)
                startTicker(coordinates)
            } catch (e: Exception) {
                _homeUiState.value = HomeUiState.Error("خطأ في معالجة البيانات")
            }
        }
    }

    private fun startTicker(coordinates: Coordinates) {
        // تأمين العداد: لا يبدأ Timer جديد إذا كان هناك واحد يعمل بالفعل
        if (timerJob?.isActive == true) return
        
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                calculatePrayerTimes(coordinates)
            }
        }
    }

    private fun calculatePrayerTimes(coordinates: Coordinates) {
        val dateComponents = DateComponents.from(Date())
        val params = CalculationMethod.UMM_AL_QURA.parameters
        params.madhab = Madhab.SHAFI
        val prayerTimes = PrayerTimes(coordinates, dateComponents, params)

        val now = LocalTime.now()
        val currentPrayers = listOf(
            "الفجر" to prayerTimes.fajr,
            "الشروق" to prayerTimes.sunrise,
            "الظهر" to prayerTimes.dhuhr,
            "العصر" to prayerTimes.asr,
            "المغرب" to prayerTimes.maghrib,
            "العشاء" to prayerTimes.isha
        )

        val nextPrayer = prayerTimes.nextPrayer()
        val nextDate = prayerTimes.timeForPrayer(nextPrayer) ?: prayerTimes.fajr
        
        val diff = Duration.between(now, dateToLocalTime(nextDate))
        val timeLeft = if (diff.isNegative) diff.plusDays(1) else diff

        val prayerTimeFormat = SimpleDateFormat("hh:mm", Locale("ar"))
        
        val uiModels = currentPrayers.map { (name, date) ->
            PrayerUiModel(
                name = name,
                time = prayerTimeFormat.format(date),
                isNext = name == getArabicName(nextPrayer)
            )
        }

        val sdfDate = SimpleDateFormat("dd MMMM", Locale("ar"))
        val sdfDay = SimpleDateFormat("EEEE", Locale("ar"))

        _homeUiState.value = HomeUiState.Ready(
            city = if (coordinates.latitude == 21.4225) "مكة المكرمة" else "الموقع الحالي",
            country = "المملكة العربية السعودية",
            gregorianDate = sdfDate.format(Date()),
            hijriDate = "22 ذوالقعدة",
            dayName = sdfDay.format(Date()),
            nextPrayerName = getArabicName(nextPrayer),
            timeLeft = timeLeft.toKotlinDuration(),
            prayers = uiModels
        )
    }

    private fun dateToLocalTime(date: Date): LocalTime {
        return Instant.ofEpochMilli(date.time).atZone(ZoneId.systemDefault()).toLocalTime()
    }

    private fun getArabicName(prayer: com.batoulapps.adhan.Prayer): String = when (prayer) {
        com.batoulapps.adhan.Prayer.FAJR -> "الفجر"
        com.batoulapps.adhan.Prayer.SUNRISE -> "الشروق"
        com.batoulapps.adhan.Prayer.DHUHR -> "الظهر"
        com.batoulapps.adhan.Prayer.ASR -> "العصر"
        com.batoulapps.adhan.Prayer.MAGHRIB -> "المغرب"
        com.batoulapps.adhan.Prayer.ISHA -> "العشاء"
        else -> "الفجر"
    }

    override fun onCleared() {
        super.onCleared()
        // إيقاف كافة العمليات المؤقتة عند تدمير الـ ViewModel لمنع تسرب الذاكرة
        timerJob?.cancel()
        timerJob = null
    }
}
