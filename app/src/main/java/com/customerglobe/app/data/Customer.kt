package com.customerglobe.app.data

import kotlinx.serialization.Serializable

@Serializable
data class Customer(
    val id: String,
    val name: String,
    val company: String,
    val phone: String,
    val email: String,
    val address: String,
    val notes: String = "",
    val city: String,
    val country: String,
    val countryCode: String,
    val cityId: String,
    val lat: Double,
    val lng: Double
)

data class CityGroup(
    val cityId: String,
    val city: String,
    val country: String,
    val countryCode: String,
    val lat: Double,
    val lng: Double,
    val customers: List<Customer>
)
