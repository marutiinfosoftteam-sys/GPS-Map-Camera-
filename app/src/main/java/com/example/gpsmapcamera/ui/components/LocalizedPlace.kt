package com.example.gpsmapcamera.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.gpsmapcamera.AppContainer
import com.example.gpsmapcamera.data.model.LocationData
import com.example.gpsmapcamera.ui.localization.LocalUiLanguage

/**
 * A saved address with its city, state and country (they come from the map) in the app language,
 * once they have been looked up; the address text the user wrote is never changed.
 */
@Composable
fun localizedSavedPlace(container: AppContainer, saved: LocationData?): LocationData? {
    val repo = container.locationAndSensors
    val language = LocalUiLanguage.current
    val key = saved?.takeIf { it.hasCoordinates }?.let { repo.placeKey(it.latitude, it.longitude, language) }
    val places by repo.localizedPlaces.collectAsState()
    LaunchedEffect(key) {
        if (key != null && saved != null) repo.requestLocalizedPlace(saved.latitude, saved.longitude, language)
    }
    val place = key?.let { places[it] } ?: return saved
    return saved?.copy(
        city = place.city.ifBlank { saved.city },
        state = place.state.ifBlank { saved.state },
        country = place.country.ifBlank { saved.country }
    )
}
