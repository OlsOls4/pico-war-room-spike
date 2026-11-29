package com.pico.warroom

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * Loop 3 — holds the [RoomUiState] across config changes, so a rotation
 * keeps fixVerified + the scrub position. The state instance itself is
 * the Application's canonical one (see SpatialApplication), so the
 * ViewModel and the Application fallback can never disagree.
 *
 * An in-flight 4s verify animation does NOT survive a rotation: it
 * cancels and the user re-taps APPLY FIX (stated in RoomUiState).
 */
class WarRoomViewModel(val ui: RoomUiState) : ViewModel() {

    class Factory(private val ui: RoomUiState) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WarRoomViewModel(ui) as T
        }
    }
}
