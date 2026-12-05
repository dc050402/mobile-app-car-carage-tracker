package com.example.garage_tracker

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.navigation.NavigationView
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker
import java.util.Locale

class MapActivity : AppCompatActivity() {

    private lateinit var mapView: MapView

    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val fineLocationGranted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true

            val coarseLocationGranted =
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (fineLocationGranted || coarseLocationGranted) {
                getCurrentLocation()
            } else {
                Toast.makeText(
                    this,
                    "Location permission denied. Your location cannot be displayed.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Load the screen from XML.
        setContentView(R.layout.activity_map)

        GarageStore.initialize(this)

        // Configure OpenStreetMap.
        Configuration.getInstance().apply {
            userAgentValue =
                "GarageTracker/1.0 (+https://github.com/dc050402/mobile-app-car-carage-tracker)"

            additionalHttpRequestProperties["X-Requested-With"] =
                "ie.github.dc050402.garagetracker"

            tileDownloadThreads = 2
        }

        // Connect the XML views.
        val drawerLayout = findViewById<DrawerLayout>(R.id.drawerLayout)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        val navigationView = findViewById<NavigationView>(R.id.navigationView)
        mapView = findViewById(R.id.mapView)
        val resetButton = findViewById<MaterialButton>(R.id.resetButton)

        // Configure the OpenStreetMap view.
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapView.overlays.add(CopyrightOverlay(this))

        // Default map position.
        val ireland = GeoPoint(53.4, -7.9)
        mapView.controller.setZoom(6.5)
        mapView.controller.setCenter(ireland)

        // Open the navigation drawer from the toolbar.
        toolbar.setNavigationOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        // Reset the map to the Ireland view.
        resetButton.setOnClickListener {
            mapView.controller.setZoom(8.0)
            mapView.controller.setCenter(ireland)
        }

        // Handle navigation drawer selections.
        navigationView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_add_garage -> {
                    startActivity(Intent(this, AddGarageActivity::class.java))
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }

                R.id.nav_map -> {
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }

                R.id.nav_about -> {
                    AlertDialog.Builder(this)
                        .setTitle("About Garage Tracker")
                        .setMessage(
                            "Garage Tracker helps you save, manage and find garages. " +
                                    "You can store garage details and view their locations on the map."
                        )
                        .setPositiveButton("OK", null)
                        .show()

                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }

                else -> false
            }
        }

        // Load the user's location and saved garage markers.
        checkLocationPermission()
        addGarageMarkers()
    }

    private fun getCurrentLocation() {
        val fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(this)

        val fineGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted && !coarseGranted) {
            return
        }

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            null
        ).addOnSuccessListener { location ->
            if (location != null) {
                displayCurrentLocation(location)
            } else {
                Toast.makeText(
                    this,
                    "Unable to retrieve your location. Check that location services are enabled.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }.addOnFailureListener {
            Toast.makeText(
                this,
                "Could not retrieve your current location.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun displayCurrentLocation(location: Location) {
        val userPosition = GeoPoint(
            location.latitude,
            location.longitude
        )

        val userMarker = Marker(mapView)
        userMarker.position = userPosition
        userMarker.title = "Your Current Location"
        userMarker.setAnchor(
            Marker.ANCHOR_CENTER,
            Marker.ANCHOR_BOTTOM
        )

        mapView.overlays.removeAll {
            it is Marker && it.title == "Your Current Location"
        }

        mapView.overlays.add(userMarker)
        mapView.controller.animateTo(userPosition)
        mapView.controller.setZoom(16.0)
        mapView.invalidate()
    }

    private fun checkLocationPermission() {
        val fineGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            getCurrentLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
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

        // Automatically position the map around saved garages.
        mapView.post {
            when (garagePoints.size) {
                0 -> {
                    // Keep the default map location.
                }

                1 -> {
                    mapView.controller.setZoom(12.0)
                    mapView.controller.setCenter(garagePoints[0])
                }

                else -> {
                    val boundingBox = BoundingBox.fromGeoPoints(garagePoints)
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
