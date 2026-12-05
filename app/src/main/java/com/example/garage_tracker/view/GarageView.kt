
package com.example.garage_tracker.view

import com.example.garage_tracker.model.Garage

interface GarageView {

    fun displayGarages(garages: List<Garage>)

    fun showMessage(message: String)

}
