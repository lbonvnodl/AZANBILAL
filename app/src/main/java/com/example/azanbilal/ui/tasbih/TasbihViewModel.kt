package com.example.azanbilal.ui.tasbih

import com.example.azanbilal.data.tasbih.Dhikr
import com.example.azanbilal.data.tasbih.TasbihDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class TasbihUiState(
    val selectedDhikr: Dhikr = Dhikr.SUBHANALLAH,
    val count: Int = 0,
    val counts: Map<Dhikr, Int> = emptyMap()
)

class TasbihViewModel(
    private val dataStore: TasbihDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(TasbihUiState())
    val uiState: StateFlow<TasbihUiState> = _uiState

    init {
        val countsMapFlow = combine(
            dataStore.getCountFlow(Dhikr.SUBHANALLAH),
            dataStore.getCountFlow(Dhikr.ALHAMDULILLAH),
            dataStore.getCountFlow(Dhikr.ALLAHUAKBAR),
            dataStore.getCountFlow(Dhikr.ASTAGHFIRULLAH),
            dataStore.getCountFlow(Dhikr.SALAT_ALA_NABI)
        ) { subhan, hamd, takbir, istighfar, salat ->
            mapOf(
                Dhikr.SUBHANALLAH to subhan,
                Dhikr.ALHAMDULILLAH to hamd,
                Dhikr.ALLAHUAKBAR to takbir,
                Dhikr.ASTAGHFIRULLAH to istighfar,
                Dhikr.SALAT_ALA_NABI to salat
            )
        }

        viewModelScope.launch {
            combine(dataStore.selectedDhikrFlow, countsMapFlow) { selected, counts ->
                val current = counts[selected] ?: 0
                TasbihUiState(
                    selectedDhikr = selected,
                    count = current,
                    counts = counts
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun onSelectDhikr(dhikr: Dhikr) {
        viewModelScope.launch { dataStore.selectDhikr(dhikr) }
    }

    fun onIncrement() {
        viewModelScope.launch { dataStore.increment(_uiState.value.selectedDhikr) }
    }

    fun onResetCurrent() {
        viewModelScope.launch { dataStore.reset(_uiState.value.selectedDhikr) }
    }

    fun onResetAll() {
        viewModelScope.launch { dataStore.resetAll() }
    }
}
