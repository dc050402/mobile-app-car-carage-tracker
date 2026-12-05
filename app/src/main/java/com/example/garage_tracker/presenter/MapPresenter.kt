
package com.example.garage_tracker.presenter

import android.content.Context
import com.example.garage_tracker.model.Garage
import com.example.garage_tracker.model.GarageStore
import com.example.garage_tracker.view.GarageMapView

class MapPresenter(
    private val view: GarageMapView,
    context: Context
) {

    init {
        GarageStore.initialize(context.applicationContext)
    }

    fun loadGarages() {
        view.displayGarages(GarageStore.getAll())
    }
}
