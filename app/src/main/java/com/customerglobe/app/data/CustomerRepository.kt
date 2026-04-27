package com.customerglobe.app.data

object CustomerRepository {

    private val all: List<Customer> = SampleData.customers

    fun all(): List<Customer> = all

    fun byId(id: String): Customer? = all.firstOrNull { it.id == id }

    fun byCityId(cityId: String): List<Customer> =
        all.filter { it.cityId == cityId }

    fun cityGroups(): List<CityGroup> = all
        .groupBy { it.cityId }
        .map { (cityId, customers) ->
            val sample = customers.first()
            CityGroup(
                cityId = cityId,
                city = sample.city,
                country = sample.country,
                countryCode = sample.countryCode,
                lat = sample.lat,
                lng = sample.lng,
                customers = customers
            )
        }
}
