package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.PassengerEntity
import com.example.data.TripEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab { HOME, TRIPS, PASSENGERS, DECK, TOOLS }

data class TatkalUiState(
    val currentTab: AppTab = AppTab.HOME,
    val language: AppLanguage = AppLanguage.HI,
    val nowIstEpochMs: Long = System.currentTimeMillis(),
    val selectedSlotIsAc: Boolean = true,
    val trips: List<TripEntity> = emptyList(),
    val passengers: List<PassengerEntity> = emptyList(),
    val activeTripId: Long = 0L,
    val checkedPreFlightKeys: Set<String> = emptySet(),
    val checkedDeckKeys: Set<String> = emptySet()
) {
    val activeTrip: TripEntity?
        get() = trips.firstOrNull { it.id == activeTripId } ?: trips.firstOrNull()

    val activeTripPassengers: List<PassengerEntity>
        get() {
            val trip = activeTrip ?: return emptyList()
            val ids = trip.passengerIds()
            return ids.mapNotNull { id -> passengers.firstOrNull { it.id == id } }
        }
}

/**
 * Purely in-memory ViewModel.
 * No Android Context, no database files, no SharedPreferences, no alarms,
 * no notifications, no clipboard, no network, and no device permissions.
 */
class TatkalViewModel : ViewModel() {
    private var nextTripId = 1L
    private var nextPassengerId = 1L

    private val _uiState = MutableStateFlow(TatkalUiState())
    val uiState: StateFlow<TatkalUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                _uiState.update { it.copy(nowIstEpochMs = System.currentTimeMillis()) }
                delay(if (_uiState.value.currentTab == AppTab.DECK) 120L else 500L)
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun toggleLanguage() {
        _uiState.update {
            it.copy(language = if (it.language == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN)
        }
    }

    fun selectSlot(isAc: Boolean) {
        _uiState.update { it.copy(selectedSlotIsAc = isAc) }
    }

    fun setActiveTrip(tripId: Long) {
        _uiState.update { state ->
            val trip = state.trips.firstOrNull { it.id == tripId }
            val nextAc = if (trip != null && trip.quota.isTatkal) trip.railClass.isAc else state.selectedSlotIsAc
            state.copy(
                activeTripId = tripId,
                selectedSlotIsAc = nextAc,
                checkedDeckKeys = emptySet()
            )
        }
    }

    fun saveTrip(trip: TripEntity, makeActive: Boolean = false) {
        _uiState.update { state ->
            val saved = if (trip.id == 0L) trip.copy(id = nextTripId++) else trip
            val updatedList = if (trip.id == 0L) {
                state.trips + saved
            } else {
                state.trips.map { if (it.id == saved.id) saved else it }
            }
            val shouldActivate = makeActive || state.activeTripId == 0L || state.trips.isEmpty()
            state.copy(
                trips = updatedList.sortedWith(compareBy({ it.journeyDateIso }, { -it.createdAt })),
                activeTripId = if (shouldActivate) saved.id else state.activeTripId,
                selectedSlotIsAc = if (shouldActivate && saved.quota.isTatkal) saved.railClass.isAc else state.selectedSlotIsAc
            )
        }
    }

    fun duplicateTrip(trip: TripEntity) {
        _uiState.update { state ->
            val copy = trip.copy(
                id = nextTripId++,
                title = "${trip.title} (Copy)",
                createdAt = System.currentTimeMillis()
            )
            state.copy(
                trips = (state.trips + copy).sortedWith(compareBy({ it.journeyDateIso }, { -it.createdAt }))
            )
        }
    }

    fun deleteTrip(trip: TripEntity) {
        _uiState.update { state ->
            val remaining = state.trips.filterNot { it.id == trip.id }
            state.copy(
                trips = remaining,
                activeTripId = if (state.activeTripId == trip.id) remaining.firstOrNull()?.id ?: 0L else state.activeTripId
            )
        }
    }

    fun savePassenger(passenger: PassengerEntity) {
        _uiState.update { state ->
            val saved = if (passenger.id == 0L) passenger.copy(id = nextPassengerId++) else passenger
            val updatedList = if (passenger.id == 0L) {
                listOf(saved) + state.passengers
            } else {
                state.passengers.map { if (it.id == saved.id) saved else it }
            }
            state.copy(passengers = updatedList)
        }
    }

    fun deletePassenger(passenger: PassengerEntity) {
        _uiState.update { state ->
            state.copy(passengers = state.passengers.filterNot { it.id == passenger.id })
        }
    }

    fun toggleChecklist(key: String) {
        _uiState.update { state ->
            val next = state.checkedPreFlightKeys.toMutableSet().apply {
                if (!add(key)) remove(key)
            }
            state.copy(checkedPreFlightKeys = next)
        }
    }

    fun toggleDeckChecked(key: String) {
        _uiState.update { state ->
            val next = state.checkedDeckKeys.toMutableSet().apply {
                if (!add(key)) remove(key)
            }
            state.copy(checkedDeckKeys = next)
        }
    }

    fun resetDeckChecked() {
        _uiState.update { it.copy(checkedDeckKeys = emptySet()) }
    }

    fun clearAllSessionData() {
        nextTripId = 1L
        nextPassengerId = 1L
        _uiState.update {
            TatkalUiState(
                currentTab = it.currentTab,
                language = it.language,
                nowIstEpochMs = System.currentTimeMillis(),
                selectedSlotIsAc = it.selectedSlotIsAc
            )
        }
    }
}
