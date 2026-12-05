package com.example.garage_tracker

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.garage_tracker.model.Garage
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var list: RecyclerView
    private lateinit var searchInput: EditText
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView

    private var allGarages: List<Garage> = emptyList()
    private lateinit var garageAdapter: GarageAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        GarageStore.initialize(this)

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
                    startActivity(Intent(this, AddGarageActivity::class.java))
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }

                R.id.nav_map -> {
                    startActivity(Intent(this, MapActivity::class.java))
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

        findViewById<Button>(R.id.addButton).setOnClickListener {
            startActivity(Intent(this, AddGarageActivity::class.java))
        }

        findViewById<Button>(R.id.mapButton).setOnClickListener {
            startActivity(Intent(this, MapActivity::class.java))
        }

        refreshList()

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
                val query = s.toString().trim()

                val filtered = allGarages.filter { garage ->
                    garage.name.contains(query, ignoreCase = true) ||
                            garage.address.contains(query, ignoreCase = true)
                }

                garageAdapter.updateList(filtered)
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    override fun onResume() {
        super.onResume()

        if (::list.isInitialized) {
            refreshList()
        }
    }

    private fun refreshList() {
        allGarages = GarageStore.getAll()

        garageAdapter = GarageAdapter(
            garages = allGarages.toMutableList(),

            onClick = { garage ->
                val intent = Intent(this, AddGarageActivity::class.java)
                intent.putExtra("garage_id", garage.id)
                startActivity(intent)
            },

            onLongClick = { garage ->
                AlertDialog.Builder(this)
                    .setTitle("Delete garage?")
                    .setMessage("Remove ${garage.name}?")
                    .setPositiveButton("Delete") { _, _ ->
                        GarageStore.delete(garage.id)
                        refreshList()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        )

        list.adapter = garageAdapter

        val query = searchInput.text.toString().trim()

        val filtered = allGarages.filter { garage ->
            garage.name.contains(query, ignoreCase = true) ||
                    garage.address.contains(query, ignoreCase = true)
        }

        garageAdapter.updateList(filtered)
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