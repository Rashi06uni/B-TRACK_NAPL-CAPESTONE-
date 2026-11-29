package com.example.btrack

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class DriverModeActivity : AppCompatActivity() {

    private lateinit var tvDriverStatus: TextView
    private lateinit var tvCoordinates: TextView
    private lateinit var spBus: Spinner
    private lateinit var spRoute: Spinner

    private val buses = listOf(
        "BUS_W1",
        "BUS_W2",
        "BUS_W3",
        "BUS_W4",
        "BUS_W5"
    )

    private val routes = listOf(
        "W-1",
        "W-2",
        "W-3",
        "W-4",
        "W-5"
    )

    private val gpsReceiver = object : BroadcastReceiver() {

        override fun onReceive(
            context: Context,
            intent: Intent
        ) {

            if (intent.action == GpsTrackingService.ACTION_LOCATION) {

                val latitude =
                    intent.getDoubleExtra("latitude", 0.0)

                val longitude =
                    intent.getDoubleExtra("longitude", 0.0)

                val accuracy =
                    intent.getFloatExtra("accuracy", 0f)

                val speed =
                    intent.getFloatExtra("speed", 0f)

                tvCoordinates.text =
                    "Latitude: $latitude\n" +
                            "Longitude: $longitude\n" +
                            "Accuracy: ${accuracy} m\n" +
                            "Speed: ${"%.2f".format(speed)} m/s"

                tvDriverStatus.text =
                    "GPS Status: LIVE LOCATION RECEIVED"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_driver_mode)

        tvDriverStatus = findViewById(R.id.tvDriverStatus)
        tvCoordinates = findViewById(R.id.tvCoordinates)

        spBus = findViewById(R.id.spBus)
        spRoute = findViewById(R.id.spRoute)

        val btnStartTrip =
            findViewById<Button>(R.id.btnStartTrip)

        val btnStopTrip =
            findViewById<Button>(R.id.btnStopTrip)

        setupSpinners()

        registerGpsReceiver()

        btnStartTrip.setOnClickListener {

            requestGpsPermissions()
        }

        btnStopTrip.setOnClickListener {

            stopTracking()

            tvDriverStatus.text =
                "GPS Status: TRIP STOPPED"

            tvCoordinates.text =
                "Latitude: --\nLongitude: --\nAccuracy: --\nSpeed: --"
        }
    }

    private fun setupSpinners() {

        val busAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            buses
        )

        busAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spBus.adapter = busAdapter

        val routeAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            routes
        )

        routeAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spRoute.adapter = routeAdapter
    }

    private fun registerGpsReceiver() {

        val filter =
            IntentFilter(GpsTrackingService.ACTION_LOCATION)

        if (Build.VERSION.SDK_INT >= 33) {

            registerReceiver(
                gpsReceiver,
                filter,
                RECEIVER_NOT_EXPORTED
            )

        } else {

            registerReceiver(gpsReceiver, filter)
        }
    }

    private fun requestGpsPermissions() {

        val permissions = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (Build.VERSION.SDK_INT >= 33) {
            permissions.add(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }

        val missingPermissions = permissions.filter {

            ContextCompat.checkSelfPermission(
                this,
                it
            ) != PackageManager.PERMISSION_GRANTED
        }

        if (missingPermissions.isNotEmpty()) {

            requestPermissions(
                missingPermissions.toTypedArray(),
                101
            )

        } else {

            startTracking()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {

        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == 101) {

            val fineLocationGranted =
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

            val coarseLocationGranted =
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

            if (fineLocationGranted || coarseLocationGranted) {

                startTracking()

            } else {

                tvDriverStatus.text =
                    "GPS permission denied"
            }
        }
    }

    private fun startTracking() {

        val busId = spBus.selectedItem.toString()
        val routeId = spRoute.selectedItem.toString()

        val intent = Intent(
            this,
            GpsTrackingService::class.java
        )

        intent.action = GpsTrackingService.ACTION_START

        intent.putExtra(
            GpsTrackingService.EXTRA_BUS_ID,
            busId
        )

        intent.putExtra(
            GpsTrackingService.EXTRA_ROUTE_ID,
            routeId
        )

        try {

            ContextCompat.startForegroundService(
                this,
                intent
            )

            tvDriverStatus.text =
                "GPS Status: STARTING..."

        } catch (e: Exception) {

            tvDriverStatus.text =
                "Unable to start GPS: ${e.message}"
        }
    }

    private fun stopTracking() {

        val intent = Intent(
            this,
            GpsTrackingService::class.java
        )

        intent.action = GpsTrackingService.ACTION_STOP

        startService(intent)
    }

    override fun onDestroy() {

        try {
            unregisterReceiver(gpsReceiver)
        } catch (_: Exception) {
        }

        super.onDestroy()
    }
}