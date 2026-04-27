package com.customerglobe.app.web

import android.webkit.JavascriptInterface
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class CityClickedEvent(
    val cityId: String,
    val city: String,
    val country: String
)

@Serializable
data class CountryClickedEvent(
    val name: String,
    val iso: String
)

class GlobeBridge(
    private val onCityClicked: (CityClickedEvent) -> Unit,
    private val onCountryClicked: (CountryClickedEvent) -> Unit,
    private val onGlobeReady: () -> Unit
) {
    private val json = Json { ignoreUnknownKeys = true }

    @JavascriptInterface
    fun onCityClicked(payload: String) {
        runCatching { json.decodeFromString<CityClickedEvent>(payload) }
            .onSuccess(onCityClicked)
    }

    @JavascriptInterface
    fun onCountryClicked(payload: String) {
        runCatching { json.decodeFromString<CountryClickedEvent>(payload) }
            .onSuccess(onCountryClicked)
    }

    @JavascriptInterface
    fun onGlobeReady(@Suppress("UNUSED_PARAMETER") payload: String) {
        onGlobeReady()
    }

    companion object {
        const val NAME = "AndroidBridge"
    }
}
