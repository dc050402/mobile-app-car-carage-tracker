
package com.example.garage_tracker

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.CopyrightOverlay

class MapActivity : AppCompatActivity() {

    private lateinit var mapView: MapView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Identify the app to OpenStreetMap
        Configuration.getInstance().apply {
            userAgentValue =
                "GarageTracker/1.0 (+https://github.com/dc050402/mobile-app-car-carage-tracker)"

            additionalHttpRequestProperties["X-Requested-With"] =
                "ie.github.dc050402.garagetracker"

            tileDownloadThreads = 2
        }

        mapView = MapView(this)

        // Use the official HTTPS OpenStreetMap tile source
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        // Display OpenStreetMap attribution
        mapView.overlays.add(CopyrightOverlay(this))

        // Starting map position
        val startLocation = GeoPoint(53.5074, -6.4019)

        mapView.controller.setZoom(7.0)
        mapView.controller.setCenter(startLocation)

        setContentView(mapView)

        addGarageMarkers()
    }

    private fun addGarageMarkers() {
        val garages = GarageStore.getAll()

        for (garage in garages) {
            val latitude = garage.latitude
            val longitude = garage.longitude

            if (latitude != null && longitude != null) {
                val marker = Marker(mapView)

                marker.position = GeoPoint(latitude, longitude)
                marker.title = garage.name
                marker.snippet = garage.address

                mapView.overlays.add(marker)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::mapView.isInitialized) {
            mapView.onResume()
        }
    }

    override fun onPause() {
        super.onPause()
        if (::mapView.isInitialized) {
            mapView.onPause()
        }
    }
}
