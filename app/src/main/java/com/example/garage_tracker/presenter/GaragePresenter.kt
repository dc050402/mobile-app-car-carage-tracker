
package com.example.garage_tracker.presenter

import com.example.garage_tracker.model.Garage
import com.example.garage_tracker.model.GarageStore
import com.example.garage_tracker.view.GarageView

class GaragePresenter(private val view: GarageView) {

    fun loadGarages() {
        view.displayGarages(GarageStore.getAll())
    }

    fun getGarage(id: Long): Garage? {
        return GarageStore.getById(id)
    }

    fun addGarage(garage: Garage): Boolean {
        if (!garage.isValid()) {
            view.showMessage("Please check the garage details.")
            return false
        }

        GarageStore.add(garage)
        loadGarages()
        return true
    }

    fun updateGarage(garage: Garage): Boolean {
        if (!garage.isValid()) {
            view.showMessage("Please check the garage details.")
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
}
