
package com.example.garage_tracker

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.garage_tracker.model.Garage
import com.example.garage_tracker.presenter.GaragePresenter
import com.example.garage_tracker.view.GarageView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView

class MainActivity : AppCompatActivity(), GarageView {

    private lateinit var list: RecyclerView
    private lateinit var searchInput: EditText
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView

    private lateinit var presenter: GaragePresenter
    private lateinit var garageAdapter: GarageAdapter

    private var allGarages: List<Garage> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        presenter = GaragePresenter(this, applicationContext)

        // Set up navigation drawer
        drawerLayout = findViewById(R.id.drawerLayout)
        navigationView = findViewById(R.id.navigationView)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)

        toolbar.setNavigationOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        navigationView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {

                R.id.nav_home -> {
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }

                R.id.nav_add_garage -> {
                    startActivity(
                        Intent(this, AddGarageActivity::class.java)
                    )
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
                    showAboutDialog()
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }

                else -> false
            }
        }

        // Set up garage list
        searchInput = findViewById(R.id.searchInput)
        list = findViewById(R.id.garageList)
        list.layoutManager = LinearLayoutManager(this)

        findViewById<android.widget.Button>(R.id.addButton)
            .setOnClickListener {
                startActivity(
                    Intent(this, AddGarageActivity::class.java)
                )
            }

        findViewById<android.widget.Button>(R.id.mapButton)
            .setOnClickListener {
                startActivity(
                    Intent(this, MapActivity::class.java)
                )
            }

        // Set up adapter
        garageAdapter = GarageAdapter(
            onClick = { garage ->
                val intent = Intent(
                    this,
                    AddGarageActivity::class.java
                )
                intent.putExtra("garage_id", garage.id)
                startActivity(intent)
            },
            onLongClick = { garage ->
                AlertDialog.Builder(this)
                    .setTitle("Delete garage?")
                    .setMessage("Remove ${garage.name}?")
                    .setPositiveButton("Delete") { _, _ ->
                        presenter.deleteGarage(garage.id)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        )

        list.adapter = garageAdapter

        // Search garages
        searchInput.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                filterGarages(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // Load garages through the Presenter
        presenter.loadGarages()
    }

    override fun onResume() {
        super.onResume()

        if (::list.isInitialized && ::presenter.isInitialized) {
            presenter.loadGarages()
        }
    }

    // GarageView implementation
    override fun displayGarages(garages: List<Garage>) {
        allGarages = garages
        filterGarages(searchInput.text.toString())
    }

    override fun showMessage(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun filterGarages(query: String) {
        if (!::garageAdapter.isInitialized) return

        val filtered = allGarages.filter { garage ->
            garage.name.contains(query.trim(), ignoreCase = true) ||
                    garage.address.contains(query.trim(), ignoreCase = true)
        }

        garageAdapter.submitList(filtered)
    }

    private fun showAboutDialog() {
        AlertDialog.Builder(this)
            .setTitle("About Garage Tracker")
            .setMessage(
                "Garage Tracker helps you save, manage and find garages. " +
                        "You can store garage details, search your saved garages " +
                        "and view their locations on the map."
            )
            .setPositiveButton("OK", null)
            .show()
    }
}
