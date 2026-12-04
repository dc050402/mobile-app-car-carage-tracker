
package com.example.garage_tracker

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.events.MapEventsReceiver

class LocationPickerActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private lateinit var statusText: TextView
    private var selectedPoint: GeoPoint? = null
    private var selectedMarker: Marker? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().apply {
            userAgentValue =
                "GarageTracker/1.0 (+https://github.com/dc050402/mobile-app-car-carage-tracker)"
            additionalHttpRequestProperties["X-Requested-With"] =
                "ie.github.dc050402.garagetracker"
            tileDownloadThreads = 2
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(23, 26, 33))
        }

        statusText = TextView(this).apply {
            text = "Tap the map to choose the garage location"
            setTextColor(Color.WHITE)
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(16, 16, 16, 16)
        }

        mapView = MapView(this).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
        }

        val mapParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        )

        val resetButton = Button(this).apply {
            text = "Reset Map"
            isAllCaps = false

            setOnClickListener {
                val ireland = GeoPoint(53.4, -7.9)

                mapView.controller.setZoom(8.0)
                mapView.controller.setCenter(ireland)
            }
        }

        val confirmButton = Button(this).apply {
            text = "Confirm Location"
            isAllCaps = false
            setOnClickListener {
                val point = selectedPoint

                if (point == null) {
                    Toast.makeText(
                        this@LocationPickerActivity,
                        "Please tap the map to select a location",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    val result = Intent().apply {
                        putExtra("latitude", point.latitude)
                        putExtra("longitude", point.longitude)
                    }

                    setResult(Activity.RESULT_OK, result)
                    finish()
                }
            }
        }

        layout.addView(statusText)
        layout.addView(mapView, mapParams)
        layout.addView(resetButton)
        layout.addView(confirmButton)

        setContentView(layout)

        mapView.overlays.add(CopyrightOverlay(this))

        val ireland = GeoPoint(53.4, -7.9)

        mapView.controller.setZoom(9.0)
        mapView.controller.setCenter(ireland)

        val mapEventsReceiver = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                selectLocation(p)
                return true
            }

            override fun longPressHelper(p: GeoPoint): Boolean {
                selectLocation(p)
                return true
            }
        }

        mapView.overlays.add(
            0,
            MapEventsOverlay(mapEventsReceiver)
        )
    }

    private fun selectLocation(point: GeoPoint) {
        selectedPoint = point

        selectedMarker?.let {
            mapView.overlays.remove(it)
        }

        selectedMarker = Marker(mapView).apply {
            position = point
            title = "Selected garage location"
            setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )
        }

        mapView.overlays.add(selectedMarker)

        statusText.text = String.format(
            java.util.Locale.US,
            "Selected: %.5f, %.5f",
            point.latitude,
            point.longitude
        )

        mapView.invalidate()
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
