package com.example.garage_tracker.model

data class Garage(
    val id: Long = System.currentTimeMillis(),
    var name: String,
    var address: String,
    var phoneNumber: String,
    var latitude: Double?,
    var longitude: Double?,
    var rating: Double,
    var description: String
) {
    fun isValid(): Boolean {
        val lat = latitude
        val lon = longitude

        return name.isNotBlank() &&
                address.isNotBlank() &&
                rating.isFinite() &&
                rating in 0.0..5.0 &&
                (lat == null || lat in -90.0..90.0) &&
                (lon == null || lon in -180.0..180.0) &&
                (lat == null) == (lon == null)
    }
}