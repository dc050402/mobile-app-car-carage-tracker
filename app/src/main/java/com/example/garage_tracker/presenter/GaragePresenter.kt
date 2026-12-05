
package com.example.garage_tracker.presenter

import android.content.Context
import com.example.garage_tracker.model.Garage
import com.example.garage_tracker.model.GarageStore
import com.example.garage_tracker.view.GarageView

class GaragePresenter(
    private val view: GarageView,
    context: Context
) {

    init {
        GarageStore.initialize(context.applicationContext)
    }

    fun loadGarages() {
        view.displayGarages(GarageStore.getAll())
    }

    fun getGarage(id: Long): Garage? {
        return GarageStore.getById(id)
    }

    fun addGarage(garage: Garage): Boolean {
        val error = getValidationError(garage)

        if (error != null) {
            view.showMessage(error)
            return false
        }

        GarageStore.add(garage)
        loadGarages()
        return true
    }

    fun updateGarage(garage: Garage): Boolean {
        val error = getValidationError(garage)

        if (error != null) {
            view.showMessage(error)
            return false
        }

        GarageStore.update(garage)
        loadGarages()
        return true
    }

    fun deleteGarage(id: Long) {
        GarageStore.delete(id)
        loadGarages()
    }

    private fun getValidationError(garage: Garage): String? {
        val latitude = garage.latitude
        val longitude = garage.longitude
        val phone = garage.phoneNumber.trim()
        val phoneDigits = phone.count { it.isDigit() }

        return when {
            garage.name.isBlank() ->
                "Please enter a garage name."

            garage.address.isBlank() ->
                "Please enter a garage address."

            phone.isNotEmpty() && phoneDigits < 7 ->
                "Please enter a valid phone number with at least 7 digits."

            phoneDigits > 15 ->
                "Phone number cannot contain more than 15 digits."

            !garage.rating.isFinite() || garage.rating !in 0.0..5.0 ->
                "Rating must be between 0 and 5."

            (latitude == null) != (longitude == null) ->
                "Please select a complete garage location."

            latitude != null && latitude !in -90.0..90.0 ->
                "Invalid latitude."

            longitude != null && longitude !in -180.0..180.0 ->
                "Invalid longitude."

            else -> null
        }
    }
}
