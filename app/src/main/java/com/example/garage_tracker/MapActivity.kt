
package com.example.garage_tracker

import org.osmdroid.util.BoundingBox
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.CopyrightOverlay
import java.util.Locale

class MapActivity : AppCompatActivity() {

    private lateinit var mapView: MapView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        GarageStore.initialize(this)

        // Configure OpenStreetMap
        Configuration.getInstance().apply {
            userAgentValue =
                "GarageTracker/1.0 (+https://github.com/dc050402/mobile-app-car-carage-tracker)"

            additionalHttpRequestProperties["X-Requested-With"] =
                "ie.github.dc050402.garagetracker"

            tileDownloadThreads = 2
        }

        mapView = MapView(this)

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
        val garagePoints = mutableListOf<GeoPoint>()

        for (garage in garages) {

            val latitude = garage.latitude
            val longitude = garage.longitude

            if (latitude != null && longitude != null) {

                val point = GeoPoint(latitude, longitude)
                garagePoints.add(point)

                val marker = Marker(mapView)

                marker.position = point
                marker.title = garage.name
                marker.snippet = garage.address

                marker.setOnMarkerClickListener { _, _ ->

                    showNavigationDialog(
                        garage.name,
                        garage.address,
                        garage.phoneNumber,
                        garage.rating,
                        garage.description,
                        latitude,
                        longitude
                    )

                    true
                }

                mapView.overlays.add(marker)
            }
        }

        mapView.invalidate()

        // Automatically position the map around saved garages
        mapView.post {

            when (garagePoints.size) {

                0 -> {
                    // Keep the default map location
                }

                1 -> {
                    mapView.controller.setZoom(12.0)
                    mapView.controller.setCenter(garagePoints[0])
                }

                else -> {
                    val boundingBox =
                        BoundingBox.fromGeoPoints(garagePoints)

                    mapView.zoomToBoundingBox(
                        boundingBox,
                        true,
                        100
                    )
                }
            }
        }
    }

    private fun showNavigationDialog(
        garageName: String,
        garageAddress: String,
        phoneNumber: String,
        rating: Double,
        description: String,
        latitude: Double,
        longitude: Double
    ) {

        val phone = if (phoneNumber.isBlank()) {
            "Not provided"
        } else {
            phoneNumber
        }

        val garageDescription = if (description.isBlank()) {
            "No description provided"
        } else {
            description
        }

        val message = """
        Address: $garageAddress

        Phone: $phone

        Rating: ${String.format(Locale.US, "%.1f", rating)}/5
        
        Description:
        $garageDescription
    """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle(garageName)
            .setMessage(message)
            .setPositiveButton("Navigate") { _, _ ->
                openGoogleMaps(latitude, longitude)
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun openGoogleMaps(
        latitude: Double,
        longitude: Double
    ) {

        val coordinates = String.format(
            Locale.US,
            "%.6f,%.6f",
            latitude,
            longitude
        )

        val navigationUri = Uri.parse(
            "https://www.google.com/maps/dir/?api=1" +
                    "&destination=$coordinates" +
                    "&travelmode=driving"
        )

        val intent = Intent(
            Intent.ACTION_VIEW,
            navigationUri
        )

        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Unable to open navigation",
                Toast.LENGTH_SHORT
            ).show()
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
