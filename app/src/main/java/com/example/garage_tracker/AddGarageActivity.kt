
package com.example.garage_tracker

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.example.garage_tracker.model.Garage
import com.example.garage_tracker.presenter.GaragePresenter
import com.example.garage_tracker.view.GarageView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView

class AddGarageActivity : AppCompatActivity(), GarageView {

    private var selectedLatitude: Double? = null
    private var selectedLongitude: Double? = null

    private lateinit var locationStatus: TextView
    private lateinit var saveButton: Button
    private lateinit var presenter: GaragePresenter

    private var existingGarage: Garage? = null

    private val locationPickerLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK) {
                val data = result.data

                if (data != null &&
                    data.hasExtra("latitude") &&
                    data.hasExtra("longitude")
                ) {
                    selectedLatitude =
                        data.getDoubleExtra("latitude", 0.0)

                    selectedLongitude =
                        data.getDoubleExtra("longitude", 0.0)

                    updateLocationStatus()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_garage)

        presenter = GaragePresenter(this, applicationContext)

        val drawerLayout =
            findViewById<DrawerLayout>(R.id.drawerLayout)

        val navigationView =
            findViewById<NavigationView>(R.id.navigationView)

        val toolbar =
            findViewById<MaterialToolbar>(R.id.toolbar)

        toolbar.setNavigationOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        navigationView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {

                R.id.nav_home -> {
                    startActivity(
                        Intent(this, MainActivity::class.java)
                    )
                    finish()
                    true
                }

                R.id.nav_add_garage -> {
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }

                R.id.nav_map -> {
                    startActivity(
                        Intent(this, MapActivity::class.java)
                    )
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }

                R.id.nav_about -> {
                    AlertDialog.Builder(this)
                        .setTitle("About Garage Tracker")
                        .setMessage(
                            "Garage Tracker helps you save, manage and locate garages."
                        )
                        .setPositiveButton("OK", null)
                        .show()

                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }

                else -> false
            }
        }

        val nameInput =
            findViewById<EditText>(R.id.nameInput)

        val addressInput =
            findViewById<EditText>(R.id.addressInput)

        val phoneInput =
            findViewById<EditText>(R.id.phoneInput)

        val ratingInput =
            findViewById<EditText>(R.id.ratingInput)

        val descriptionInput =
            findViewById<EditText>(R.id.descriptionInput)

        saveButton = findViewById(R.id.saveButton)

        locationStatus =
            findViewById(R.id.locationStatus)

        val pickLocationButton =
            findViewById<Button>(R.id.pickLocationButton)

        val editId = intent.getLongExtra("garage_id", -1L)

        existingGarage =
            if (editId != -1L) presenter.getGarage(editId) else null

        existingGarage?.let { garage ->

            nameInput.setText(garage.name)
            addressInput.setText(garage.address)
            phoneInput.setText(garage.phoneNumber)
            ratingInput.setText(garage.rating.toString())
            descriptionInput.setText(garage.description)

            selectedLatitude = garage.latitude
            selectedLongitude = garage.longitude

            saveButton.text = "Update Garage"
        }

        updateLocationStatus()

        pickLocationButton.setOnClickListener {

            val intent = Intent(
                this,
                LocationPickerActivity::class.java
            )

            locationPickerLauncher.launch(intent)
        }

        saveButton.setOnClickListener {

            val garage = Garage(
                id = existingGarage?.id ?: System.currentTimeMillis(),
                name = nameInput.text.toString().trim(),
                address = addressInput.text.toString().trim(),
                phoneNumber = phoneInput.text.toString().trim(),
                latitude = selectedLatitude,
                longitude = selectedLongitude,
                rating = ratingInput.text.toString()
                    .toDoubleOrNull() ?: -1.0,
                description = descriptionInput.text.toString().trim()
            )

            val saved = if (existingGarage != null) {
                presenter.updateGarage(garage)
            } else {
                presenter.addGarage(garage)
            }

            if (saved) {
                showMessage(
                    if (existingGarage != null) {
                        "Garage updated"
                    } else {
                        "Garage saved"
                    }
                )

                finish()
            }
        }
    }

    private fun updateLocationStatus() {
        locationStatus.text =
            if (selectedLatitude != null &&
                selectedLongitude != null
            ) {
                String.format(
                    java.util.Locale.US,
                    "Location selected: %.5f, %.5f",
                    selectedLatitude,
                    selectedLongitude
                )
            } else {
                "No garage location selected"
            }
    }

    // GarageView implementation

    override fun displayGarages(garages: List<Garage>) {
        // This screen does not display the garage list.
    }

    override fun showMessage(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}
