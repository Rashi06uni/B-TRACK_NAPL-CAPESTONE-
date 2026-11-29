package com.example.btrack

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class GpsTrackingService : Service() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var db: FirebaseFirestore
    private var locationCallback: LocationCallback? = null

    private var busId = ""
    private var routeId = ""
    private var driverId = ""
    private var driverName = ""

    companion object {
        const val ACTION_START = "BTRACK_START_GPS"
        const val ACTION_STOP = "BTRACK_STOP_GPS"
        const val ACTION_LOCATION = "BTRACK_LOCATION_UPDATE"
        const val ACTION_STATUS = "BTRACK_GPS_STATUS"

        const val EXTRA_BUS_ID = "busId"
        const val EXTRA_ROUTE_ID = "routeId"
        const val EXTRA_DRIVER_ID = "driverId"
        const val EXTRA_DRIVER_NAME = "driverName"
        const val EXTRA_STATUS_TEXT = "statusText"

        private const val CHANNEL_ID = "btrack_location_channel"
        private const val NOTIFICATION_ID = 1001
    }

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        db = FirebaseFirestore.getInstance()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                busId = intent.getStringExtra(EXTRA_BUS_ID) ?: ""
                routeId = intent.getStringExtra(EXTRA_ROUTE_ID) ?: ""
                driverId = intent.getStringExtra(EXTRA_DRIVER_ID) ?: ""
                driverName = intent.getStringExtra(EXTRA_DRIVER_NAME) ?: ""

                if (busId.isBlank() || routeId.isBlank() || driverId.isBlank()) {
                    sendStatus("Error: driver/bus assignment details missing")
                    stopSelf()
                    return START_NOT_STICKY
                }

                if (FirebaseAuth.getInstance().currentUser?.uid != driverId) {
                    sendStatus("Error: driver authentication mismatch")
                    stopSelf()
                    return START_NOT_STICKY
                }

                startForeground(NOTIFICATION_ID, createNotification())
                sendStatus("Checking driver assignment...")
                verifyAssignmentAndStart()
            }

            ACTION_STOP -> {
                stopLocationUpdates()
                markTripStopped()
                sendStatus("GPS: Tracking stopped")
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun verifyAssignmentAndStart() {
        db.collection("drivers").document(driverId).get()
            .addOnSuccessListener { doc ->
                val authorized = doc.getBoolean("authorized") ?: false
                val assignedBus = doc.getString("assignedBusId")
                val assignedRoute = doc.getString("assignedRouteId")

                if (!doc.exists() || !authorized || assignedBus != busId || assignedRoute != routeId) {
                    sendStatus("Error: driver assignment verification failed")
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                    return@addOnSuccessListener
                }
                startLocationUpdates()
            }
            .addOnFailureListener { e ->
                sendStatus("Error verifying assignment: ${e.localizedMessage ?: "Firestore error"}")
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
    }

    private fun startLocationUpdates() {
        val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)

        if (fine != PackageManager.PERMISSION_GRANTED && coarse != PackageManager.PERMISSION_GRANTED) {
            sendStatus("Error: location permission not granted")
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return
        }

        sendStatus("GPS: Requesting location...")
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L)
            .setMinUpdateIntervalMillis(3000L)
            .setWaitForAccurateLocation(false)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                if (result.locations.isEmpty()) {
                    sendStatus("GPS: Waiting for location fix...")
                    return
                }
                for (location in result.locations) {
                    val status = "GPS: ${location.latitude}, ${location.longitude} (±${location.accuracy.toInt()}m)"
                    sendStatus(status)
                    publishLocation(location.latitude, location.longitude, location.accuracy, location.speed)

                    val broadcast = Intent(ACTION_LOCATION).setPackage(packageName)
                    broadcast.putExtra("latitude", location.latitude)
                    broadcast.putExtra("longitude", location.longitude)
                    broadcast.putExtra("accuracy", location.accuracy)
                    broadcast.putExtra("speed", location.speed)
                    sendBroadcast(broadcast)
                }
            }

            override fun onLocationAvailability(availability: LocationAvailability) {
                if (!availability.isLocationAvailable) {
                    sendStatus("GPS: Location unavailable. Check phone Location/GPS.")
                }
            }
        }

        try {
            fusedLocationClient.requestLocationUpdates(request, locationCallback!!, Looper.getMainLooper())
                .addOnFailureListener { e ->
                    sendStatus("GPS error: ${e.localizedMessage ?: "Unable to request location"}")
                }
        } catch (e: SecurityException) {
            sendStatus("GPS permission error: ${e.localizedMessage ?: "Permission denied"}")
            stopSelf()
        }
    }

    private fun sendStatus(text: String) {
        val intent = Intent(ACTION_STATUS).setPackage(packageName)
        intent.putExtra(EXTRA_STATUS_TEXT, text)
        sendBroadcast(intent)
    }

    private fun publishLocation(latitude: Double, longitude: Double, accuracy: Float, speed: Float) {
        val data = hashMapOf<String, Any>(
            "busId" to busId,
            "routeId" to routeId,
            "driverId" to driverId,
            "driverName" to driverName,
            "latitude" to latitude,
            "longitude" to longitude,
            "accuracy" to accuracy,
            "speed" to speed,
            "isTracking" to true,
            "lastUpdated" to FieldValue.serverTimestamp()
        )

        db.collection("live_bus_locations").document(busId).set(data)
            .addOnFailureListener { e ->
                sendStatus("GPS received, but Firebase write failed: ${e.localizedMessage ?: "write error"}")
            }
    }

    private fun markTripStopped() {
        if (busId.isBlank()) return
        db.collection("live_bus_locations").document(busId)
            .update("isTracking", false, "lastUpdated", FieldValue.serverTimestamp())
    }

    private fun stopLocationUpdates() {
        locationCallback?.let { fusedLocationClient.removeLocationUpdates(it) }
        locationCallback = null
    }

    private fun createNotification(): Notification {
        val intent = Intent(this, DriverDashboardActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("B-TRACK GPS Active")
            .setContentText("$busId • $routeId • Live tracking")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Bus GPS Tracking", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        stopLocationUpdates()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

