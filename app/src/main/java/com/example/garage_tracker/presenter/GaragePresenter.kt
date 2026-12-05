package com.example.garage_tracker.presenter

import com.example.garage_tracker.model.Garage
import com.example.garage_tracker.model.GarageStore

class GaragePresenter {

    fun getGarages(): List<Garage> {
        return GarageStore.getAll()
    }

    fun getGarage(id: Long): Garage? {
        return GarageStore.getById(id)
    }

    fun addGarage(garage: Garage): Boolean {
        if (!garage.isValid()) {
            return false
        }

        GarageStore.add(garage)
        return true
    }

    fun updateGarage(garage: Garage): Boolean {
        if (!garage.isValid()) {
            return false
        }

        GarageStore.update(garage)
        return true
    }

    fun deleteGarage(id: Long) {
        GarageStore.delete(id)
    }
}
