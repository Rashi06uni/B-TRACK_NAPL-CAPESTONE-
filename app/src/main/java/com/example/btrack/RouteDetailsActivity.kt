
package com.example.btrack

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RouteDetailsActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var btnFavorite: Button

    private var routeId = ""
    private var routeName = ""
    private var isFavorite = false
    private var favoriteLoading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_route_details)

        routeId = intent.getStringExtra("ROUTE_NUMBER") ?: ""

        val tvRouteNumber = findViewById<TextView>(R.id.tvRouteNumber)
        val tvRouteTitle = findViewById<TextView>(R.id.tvRouteTitle)
        val tvStartingTime = findViewById<TextView>(R.id.tvStartingTime)
        val tvFirstPickup = findViewById<TextView>(R.id.tvFirstPickup)
        val tvFirstPickupTime = findViewById<TextView>(R.id.tvFirstPickupTime)

        val btnViewStops = findViewById<Button>(R.id.btnViewStops)
        val btnTrackBus = findViewById<Button>(R.id.btnTrackBus)

        btnFavorite = findViewById(R.id.btnFavorite)

        routeName = "KRMU Bus Route $routeId"

        tvRouteNumber.text = "ROUTE $routeId"
        tvRouteTitle.text = routeName
        tvStartingTime.text = "Loading..."
        tvFirstPickup.text = "Loading..."
        tvFirstPickupTime.text = ""

        loadRouteDetails(
            tvRouteNumber,
            tvRouteTitle,
            tvStartingTime,
            tvFirstPickup,
            tvFirstPickupTime
        )

        loadFavoriteStatus()

        btnFavorite.setOnClickListener {
            toggleFavorite()
        }

        btnViewStops.setOnClickListener {
            val intent = Intent(this, BusStopsActivity::class.java)
            intent.putExtra("ROUTE_NUMBER", routeId)
            startActivity(intent)
        }

        btnTrackBus.setOnClickListener {
            val intent = Intent(this, LiveTrackingActivity::class.java)
            intent.putExtra("ROUTE_NUMBER", routeId)
            startActivity(intent)
        }
    }

    private fun loadRouteDetails(
        tvRouteNumber: TextView,
        tvRouteTitle: TextView,
        tvStartingTime: TextView,
        tvFirstPickup: TextView,
        tvFirstPickupTime: TextView
    ) {

        db.collection("routes")
            .document(routeId)
            .get()
            .addOnSuccessListener { document ->

                if (!document.exists()) {
                    Toast.makeText(
                        this,
                        "Route details not found",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                    return@addOnSuccessListener
                }

                val fetchedRouteId =
                    document.getString("routeId") ?: routeId

                routeName =
                    document.getString("routeName")
                        ?: "KRMU Bus Route $fetchedRouteId"

                val startingTime =
                    document.getString("startingTime")

                val stopsData =
                    document.get("stops") as? List<Map<String, Any?>>
                        ?: emptyList()

                val firstStop = stopsData.firstOrNull()

                val firstStopName =
                    firstStop?.get("stopName") as? String
                        ?: "Not available"

                val firstStopTime =
                    firstStop?.get("pickupTime") as? String

                tvRouteNumber.text = "ROUTE $fetchedRouteId"
                tvRouteTitle.text = routeName

                tvStartingTime.text =
                    startingTime ?: "Not available in roster"

                tvFirstPickup.text = firstStopName

                tvFirstPickupTime.text =
                    firstStopTime?.let {
                        "Pickup Time: $it"
                    } ?: "Pickup time not available"

            }
            .addOnFailureListener { exception ->

                Toast.makeText(
                    this,
                    "Failed to load route: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()

                tvStartingTime.text = "Unable to load"
                tvFirstPickup.text = "Unable to load"
                tvFirstPickupTime.text = ""
            }
    }

    private fun getFavoritesCollection() =
        auth.currentUser?.uid?.let { uid ->
            db.collection("users")
                .document(uid)
                .collection("favorites")
        }

    private fun loadFavoriteStatus() {

        val favorites = getFavoritesCollection()

        if (favorites == null) {
            btnFavorite.text = "❤️ Login to Save Favorite"
            btnFavorite.isEnabled = false
            return
        }

        favorites.document(routeId)
            .get()
            .addOnSuccessListener { document ->

                isFavorite = document.exists()
                updateFavoriteButton()
            }
            .addOnFailureListener {

                btnFavorite.text = "❤️ Add to Favorites"
            }
    }

    private fun toggleFavorite() {

        if (favoriteLoading) return

        val favorites = getFavoritesCollection()

        if (favorites == null) {

            Toast.makeText(
                this,
                "Please login as a student first",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        favoriteLoading = true
        btnFavorite.isEnabled = false

        val favoriteDocument = favorites.document(routeId)

        if (isFavorite) {

            favoriteDocument.delete()
                .addOnSuccessListener {

                    isFavorite = false
                    favoriteLoading = false

                    updateFavoriteButton()

                    Toast.makeText(
                        this,
                        "Removed from Favorites",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .addOnFailureListener { exception ->

                    favoriteLoading = false
                    btnFavorite.isEnabled = true

                    Toast.makeText(
                        this,
                        "Failed to remove: ${exception.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }

        } else {

            val favoriteData = hashMapOf(
                "routeId" to routeId,
                "routeName" to routeName,
                "savedAt" to System.currentTimeMillis()
            )

            favoriteDocument.set(favoriteData)
                .addOnSuccessListener {

                    isFavorite = true
                    favoriteLoading = false

                    updateFavoriteButton()

                    Toast.makeText(
                        this,
                        "Route added to Favorites ❤️",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .addOnFailureListener { exception ->

                    favoriteLoading = false
                    btnFavorite.isEnabled = true

                    Toast.makeText(
                        this,
                        "Failed to save: ${exception.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }

    private fun updateFavoriteButton() {

        btnFavorite.isEnabled = true

        if (isFavorite) {
            btnFavorite.text = "❤️ Remove from Favorites"
        } else {
            btnFavorite.text = "❤️ Add to Favorites"
        }
    }
}
