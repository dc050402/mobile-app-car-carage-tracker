
package com.example.garage_tracker.view

import com.example.garage_tracker.model.Garage

interface GarageMapView {
    fun displayGarages(garages: List<Garage>)
    fun showMessage(message: String)
}
