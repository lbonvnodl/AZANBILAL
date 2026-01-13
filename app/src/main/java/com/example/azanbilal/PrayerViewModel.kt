package com.example.azanbilal

import android.annotation.SuppressLint
import android.app.Application
import android.media.MediaPlayer
import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.Prayer
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PrayerState(
    val fajr: String = "",
    val sunrise: String = "",
    val dhuhr: String = "",
    val asr: String = "",
    val maghrib: String = "",
    val isha: String = "",
    val nextPrayerName: String = "",
    val timeLeft: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

class PrayerViewModel(application: Application) : AndroidViewModel(application) {
    private val _prayerState = mutableStateOf(PrayerState())
    val prayerState: State<PrayerState> = _prayerState

    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(application)
    private var mediaPlayer: MediaPlayer? = null
    private var lastCoordinates: Coordinates? = null

    init {
        // بدء موقت لتحديث العد التنازلي كل دقيقة
        startTimer()
    }

    private fun startTimer() {
        viewModelScope.launch {
            while (true) {
                lastCoordinates?.let {
                    updateNextPrayer(it)
                }
                delay(60000) // تحديث كل دقيقة
            }
        }
    }

    fun playAzan(audioResId: Int) {
        stopAzan()
        try {
            mediaPlayer = MediaPlayer.create(getApplication(), audioResId)
            mediaPlayer?.start()
            mediaPlayer?.setOnCompletionListener { stopAzan() }
        } catch (e: Exception) {
            Log.e("AZAN_DEBUG", "Error: ${e.message}")
        }
    }

    fun stopAzan() {
        mediaPlayer?.let {
            if (it.isPlaying) it.stop()
            it.release()
        }
        mediaPlayer = null
    }

    @SuppressLint("MissingPermission")
    fun fetchLocationAndPrayers() {
        _prayerState.value = _prayerState.value.copy(isLoading = true, error = null)
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    val coords = Coordinates(location.latitude, location.longitude)
                    lastCoordinates = coords
                    calculatePrayers(coords)
                } else {
                    _prayerState.value = _prayerState.value.copy(isLoading = false, error = "يرجى تفعيل الموقع")
                }
            }
    }

    private fun calculatePrayers(coords: Coordinates) {
        val dateComponents = DateComponents.from(Date())
        val params = CalculationMethod.UMM_AL_QURA.parameters
        params.madhab = Madhab.SHAFI

        val prayerTimes = PrayerTimes(coords, dateComponents, params)
        val formatter = SimpleDateFormat("hh:mm a", Locale.getDefault())

        _prayerState.value = _prayerState.value.copy(
            fajr = formatter.format(prayerTimes.fajr),
            sunrise = formatter.format(prayerTimes.sunrise),
            dhuhr = formatter.format(prayerTimes.dhuhr),
            asr = formatter.format(prayerTimes.asr),
            maghrib = formatter.format(prayerTimes.maghrib),
            isha = formatter.format(prayerTimes.isha),
            isLoading = false
        )
        updateNextPrayer(coords)
    }

    private fun updateNextPrayer(coords: Coordinates) {
        val dateComponents = DateComponents.from(Date())
        val params = CalculationMethod.UMM_AL_QURA.parameters
        params.madhab = Madhab.SHAFI
        val prayerTimes = PrayerTimes(coords, dateComponents, params)

        val next = prayerTimes.nextPrayer()
        val nextTime = prayerTimes.timeForPrayer(next) ?: return
        
        val diff = nextTime.time - System.currentTimeMillis()
        val hours = (diff / (1000 * 60 * 60)).toInt()
        val minutes = ((diff / (1000 * 60)) % 60).toInt()

        val name = when(next) {
            Prayer.FAJR -> "الفجر"
            Prayer.SUNRISE -> "الشروق"
            Prayer.DHUHR -> "الظهر"
            Prayer.ASR -> "العصر"
            Prayer.MAGHRIB -> "المغرب"
            Prayer.ISHA -> "العشاء"
            else -> ""
        }

        _prayerState.value = _prayerState.value.copy(
            nextPrayerName = name,
            timeLeft = String.format("%02d:%02d", hours, minutes)
        )
    }
}
