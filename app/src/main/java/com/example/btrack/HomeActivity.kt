
package com.example.btrack

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class HomeActivity : AppCompatActivity() {

    private lateinit var tvWelcome: TextView

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, true)

        window.statusBarColor = Color.parseColor("#FFF4EB")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        setContentView(R.layout.activity_home)

        tvWelcome = findViewById(R.id.tvWelcome)

        // Explore Bus Routes
        findViewById<TextView>(R.id.btnExploreRoutes)
            .setOnClickListener {
                startActivity(
                    Intent(this, BusRoutesActivity::class.java)
                )
            }

        // Track selected bus route
        findViewById<TextView>(R.id.btnTrackBus)
            .setOnClickListener {

                val routePrefs = getSharedPreferences(
                    "BTRACK_SELECTED_ROUTE",
                    MODE_PRIVATE
                )

                val selectedRouteId = routePrefs.getString(
                    "selected_route_id",
                    null
                )

                if (selectedRouteId.isNullOrEmpty()) {

                    Toast.makeText(
                        this,
                        "Please select your bus route first!",
                        Toast.LENGTH_SHORT
                    ).show()

                    startActivity(
                        Intent(this, BusRoutesActivity::class.java)
                    )

                } else {

                    val trackingIntent = Intent(
                        this,
                        LiveTrackingActivity::class.java
                    )

                    trackingIntent.putExtra(
                        "ROUTE_NUMBER",
                        selectedRouteId
                    )

                    startActivity(trackingIntent)
                }
            }

        // My Favorites
        findViewById<TextView>(R.id.btnFavorites)
            .setOnClickListener {
                startActivity(
                    Intent(this, FavoritesActivity::class.java)
                )
            }

        // Student Profile
        findViewById<TextView>(R.id.tvProfile)
            .setOnClickListener {
                startActivity(
                    Intent(this, StudentProfileActivity::class.java)
                )
            }

        // Notifications
        findViewById<TextView>(R.id.tvNotification)
            .setOnClickListener {
                startActivity(
                    Intent(this, NotificationsActivity::class.java)
                )
            }

        // Settings
        findViewById<TextView>(R.id.btnSettings)
            .setOnClickListener {
                startActivity(
                    Intent(this, SettingsActivity::class.java)
                )
            }
    }

    override fun onResume() {
        super.onResume()
        loadStudentName()
    }

    private fun loadStudentName() {

        // Show locally saved name first
        val profilePrefs = getSharedPreferences(
            "BTRACK_PROFILE",
            MODE_PRIVATE
        )

        val savedName = profilePrefs.getString(
            "student_name",
            ""
        )?.trim()

        tvWelcome.text = if (savedName.isNullOrEmpty()) {
            "Hello, Student! 👋"
        } else {
            "Hello, $savedName! 👋"
        }

        // Fetch latest name from Firestore
        val currentUser = auth.currentUser

        if (currentUser == null) {
            return
        }

        db.collection("users")
            .document(currentUser.uid)
            .get()
            .addOnSuccessListener { document ->

                if (document.exists()) {

                    val cloudName = document.getString("name")

                    if (!cloudName.isNullOrBlank()) {

                        tvWelcome.text = "Hello, $cloudName! 👋"

                        // Update local cache
                        profilePrefs.edit()
                            .putString("student_name", cloudName)
                            .apply()
                    }
                }
            }
            .addOnFailureListener {
                // Local name remains available if Firebase fails
            }
    }
}
