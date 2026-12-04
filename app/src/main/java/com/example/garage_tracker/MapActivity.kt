package com.example.garage_tracker

import org.osmdroid.util.BoundingBox
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView
import android.view.ViewGroup
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import android.widget.Button
import android.widget.FrameLayout
import android.view.Gravity
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.CopyrightOverlay
import java.util.Locale
import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

class MapActivity : AppCompatActivity() {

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

        mapView.overlays.removeAll { it is Marker && it.title == "Your Current Location" }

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
        val ireland = GeoPoint(53.4, -7.9)

        mapView.controller.setZoom(6.5)
        mapView.controller.setCenter(ireland)

    // Root navigation drawer
            val drawerLayout = DrawerLayout(this)

    // Main content
            val contentLayout = android.widget.LinearLayout(this).apply {
                orientation = android.widget.LinearLayout.VERTICAL
            }

    // Toolbar
            val toolbar = MaterialToolbar(this).apply {
                title = "Garage Tracker"
                setTitleTextColor(android.graphics.Color.WHITE)
                setBackgroundColor(android.graphics.Color.rgb(23, 26, 33))
                setNavigationIcon(R.drawable.ic_menu)
                setNavigationIconTint(android.graphics.Color.WHITE)
            }

            toolbar.setNavigationOnClickListener {
                drawerLayout.openDrawer(GravityCompat.START)
            }

            contentLayout.addView(
                toolbar,
                android.widget.LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )

    // Map container
            val mapContainer = FrameLayout(this)

            mapContainer.addView(
                mapView,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            )

    // Reset button
            val resetButton = Button(this).apply {
                text = "Reset View"
                isAllCaps = false

                setOnClickListener {
                    val ireland = GeoPoint(53.4, -7.9)
                    mapView.controller.setZoom(8.0)
                    mapView.controller.setCenter(ireland)
                }
            }

            val buttonParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.TOP or Gravity.END
                setMargins(16, 16, 16, 16)
            }

            mapContainer.addView(resetButton, buttonParams)

            contentLayout.addView(
                mapContainer,
                android.widget.LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    0,
                    1f
                )
            )

    // Add main content to drawer
            drawerLayout.addView(
                contentLayout,
                DrawerLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )

    // Navigation menu
            val navigationView = NavigationView(this).apply {
                setBackgroundColor(android.graphics.Color.rgb(32, 36, 45))
                inflateMenu(R.menu.drawer_menu)
                itemTextColor = android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.WHITE
                )
                itemIconTintList = android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.WHITE
                )
            }

            val drawerParams = DrawerLayout.LayoutParams(
                (280 * resources.displayMetrics.density).toInt(),
                ViewGroup.LayoutParams.MATCH_PARENT
            ).apply {
                gravity = Gravity.START
            }

            drawerLayout.addView(navigationView, drawerParams)

    // Handle menu selections
            navigationView.setNavigationItemSelectedListener { item ->

                when (item.itemId) {

                    R.id.nav_home -> {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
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

            setContentView(drawerLayout)
            checkLocationPermission()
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
