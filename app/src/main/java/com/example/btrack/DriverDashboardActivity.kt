package com.example.btrack

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DriverDashboardActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var tvDriverWelcome: TextView
    private lateinit var tvAssignedBus: TextView
    private lateinit var tvAssignedRoute: TextView
    private lateinit var tvTripStatus: TextView
    private lateinit var tvGpsCoordinates: TextView

    private lateinit var btnStartTrip: Button
    private lateinit var btnStopTrip: Button
    private lateinit var btnDriverLogout: Button

    private var busId = ""
    private var routeId = ""
    private var driverName = ""
    private var driverUid = ""
    private var receiverRegistered = false

    private val LOCATION_PERMISSION_REQUEST = 2001

    private val gpsReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: android.content.Context?, intent: Intent?) {
            if (intent == null) return
            when (intent.action) {
                GpsTrackingService.ACTION_LOCATION -> {
                    val lat = intent.getDoubleExtra("latitude", 0.0)
                    val lon = intent.getDoubleExtra("longitude", 0.0)
                    val accuracy = intent.getFloatExtra("accuracy", 0f)
                    tvGpsCoordinates.text = "GPS: $lat, $lon (±${accuracy.toInt()}m)"
                    tvTripStatus.text = "Trip Status: GPS Active"
                }
                GpsTrackingService.ACTION_STATUS -> {
                    val status = intent.getStringExtra(GpsTrackingService.EXTRA_STATUS_TEXT) ?: "GPS status update"
                    tvGpsCoordinates.text = status
                    if (status.startsWith("Error") || status.startsWith("GPS error") ||
                        status.startsWith("GPS permission") || status.startsWith("GPS: Location unavailable")) {
                        tvTripStatus.text = "Trip Status: GPS issue"
                    } else if (status.contains("Active") || status.contains("Requesting location") ||
                        status.contains("Waiting for location")) {
                        tvTripStatus.text = "Trip Status: $status"
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_driver_dashboard)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        bindViews()
        driverUid = auth.currentUser?.uid ?: ""

        if (driverUid.isBlank()) {
            logoutAndGoLogin()
            return
        }

        btnStartTrip.isEnabled = false
        btnStopTrip.isEnabled = false
        loadDriverProfile()

        btnStartTrip.setOnClickListener { checkLocationPermissionAndStart() }
        btnStopTrip.setOnClickListener { stopTrip() }
        btnDriverLogout.setOnClickListener { logoutDriver() }
    }

    private fun bindViews() {
        tvDriverWelcome = findViewById(R.id.tvDriverWelcome)
        tvAssignedBus = findViewById(R.id.tvAssignedBus)
        tvAssignedRoute = findViewById(R.id.tvAssignedRoute)
        tvTripStatus = findViewById(R.id.tvTripStatus)
        tvGpsCoordinates = findViewById(R.id.tvGpsCoordinates)
        btnStartTrip = findViewById(R.id.btnStartTrip)
        btnStopTrip = findViewById(R.id.btnStopTrip)
        btnDriverLogout = findViewById(R.id.btnDriverLogout)
    }

    private fun registerGpsReceiver() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(GpsTrackingService.ACTION_LOCATION)
            addAction(GpsTrackingService.ACTION_STATUS)
        }
        ContextCompat.registerReceiver(this, gpsReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        receiverRegistered = true
    }

    override fun onStart() {
        super.onStart()
        registerGpsReceiver()
    }

    override fun onStop() {
        if (receiverRegistered) {
            unregisterReceiver(gpsReceiver)
            receiverRegistered = false
        }
        super.onStop()
    }

    private fun loadDriverProfile() {
        db.collection("drivers").document(driverUid).get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    logoutAndGoLogin()
                    return@addOnSuccessListener
                }
                val authorized = doc.getBoolean("authorized") ?: false
                busId = doc.getString("assignedBusId") ?: ""
                routeId = doc.getString("assignedRouteId") ?: ""
                driverName = doc.getString("name") ?: "Driver"

                if (!authorized || busId.isBlank() || routeId.isBlank()) {
                    logoutAndGoLogin()
                    return@addOnSuccessListener
                }

                tvDriverWelcome.text = "Welcome, $driverName"
                tvAssignedBus.text = "Assigned Bus: $busId"
                tvAssignedRoute.text = "Assigned Route: $routeId"
                tvTripStatus.text = "Trip Status: Not Started"
                tvGpsCoordinates.text = "GPS: Waiting for trip"
                btnStartTrip.isEnabled = true
                btnStopTrip.isEnabled = false
            }
            .addOnFailureListener {
                Toast.makeText(this, "Could not load driver profile", Toast.LENGTH_LONG).show()
            }
    }

    private fun checkLocationPermissionAndStart() {
        val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fine != PackageManager.PERMISSION_GRANTED && coarse != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                LOCATION_PERMISSION_REQUEST
            )
            return
        }
        startTrip()
    }

    private fun startTrip() {
        if (busId.isBlank() || routeId.isBlank() || driverUid.isBlank()) {
            Toast.makeText(this, "Driver assignment missing", Toast.LENGTH_LONG).show()
            return
        }

        val serviceIntent = Intent(this, GpsTrackingService::class.java).apply {
            action = GpsTrackingService.ACTION_START
            putExtra(GpsTrackingService.EXTRA_BUS_ID, busId)
            putExtra(GpsTrackingService.EXTRA_ROUTE_ID, routeId)
            putExtra(GpsTrackingService.EXTRA_DRIVER_ID, driverUid)
            putExtra(GpsTrackingService.EXTRA_DRIVER_NAME, driverName)
        }
        ContextCompat.startForegroundService(this, serviceIntent)
        tvTripStatus.text = "Trip Status: GPS Starting..."
        tvGpsCoordinates.text = "GPS: Requesting location..."
        btnStartTrip.isEnabled = false
        btnStopTrip.isEnabled = true
        Toast.makeText(this, "GPS tracking started", Toast.LENGTH_SHORT).show()
    }

    private fun stopTrip() {
        val stopIntent = Intent(this, GpsTrackingService::class.java).apply {
            action = GpsTrackingService.ACTION_STOP
        }
        startService(stopIntent)
        tvTripStatus.text = "Trip Status: Stopped"
        tvGpsCoordinates.text = "GPS: Tracking stopped"
        btnStartTrip.isEnabled = true
        btnStopTrip.isEnabled = false
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.isNotEmpty() && grantResults.any { it == PackageManager.PERMISSION_GRANTED }) {
                startTrip()
            } else {
                Toast.makeText(this, "Location permission is required", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun logoutDriver() {
        stopTrip()
        getSharedPreferences("BTRACK_SESSION", MODE_PRIVATE).edit().clear().apply()
        auth.signOut()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    private fun logoutAndGoLogin() {
        auth.signOut()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}

