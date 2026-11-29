package com.example.btrack

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.DocumentSnapshot

import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView

class LiveTrackingActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private lateinit var tvBusLocation: TextView
    private lateinit var tvTrackingStatus: TextView
    private lateinit var tvSelectedBus: TextView
    private lateinit var btnToggleDemo: Button
    private lateinit var btnBackTracking: Button

    private var mapLibreMap: MapLibreMap? = null

    private var busMarker: Marker? = null
    private var campusMarker: Marker? = null

    private val db = FirebaseFirestore.getInstance()

    private var locationListener1: ListenerRegistration? = null
    private var locationListener2: ListenerRegistration? = null

    private var selectedRouteId: String? = null
    private var liveUpdatesEnabled = true
    private var routeQueryFoundBus: Boolean? = null
    private var alternateQueryFoundBus: Boolean? = null

    private val campusLocation =
        LatLng(28.272428, 77.0675693)

    private val styleUrl =
        "https://tiles.openfreemap.org/styles/liberty"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, true)

        window.statusBarColor =
            Color.parseColor("#FFF9F2")

        window.navigationBarColor =
            Color.parseColor("#FFF4EB")

        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        selectedRouteId =
            intent.getStringExtra("ROUTE_NUMBER")

        MapLibre.getInstance(this)

        setContentView(R.layout.activity_live_tracking)

        mapView = findViewById(R.id.mapView)
        tvBusLocation = findViewById(R.id.tvBusLocation)
        tvTrackingStatus = findViewById(R.id.tvTrackingStatus)
        tvSelectedBus = findViewById(R.id.tvSelectedBus)
        btnToggleDemo = findViewById(R.id.btnToggleDemo)
        btnBackTracking = findViewById(R.id.btnBackTracking)

        btnBackTracking.setOnClickListener {
            finish()
        }

        tvSelectedBus.text =
            "🚌 Live Bus - Route ${selectedRouteId ?: "Unknown"}"

        tvBusLocation.text =
            "Waiting for live bus location..."

        tvTrackingStatus.text =
            "● CONNECTING TO LIVE TRACKING"

        tvTrackingStatus.setTextColor(
            Color.parseColor("#C17A28")
        )

        btnToggleDemo.text =
            "Pause Live Updates"

        mapView.onCreate(savedInstanceState)

        btnToggleDemo.setOnClickListener {

            if (liveUpdatesEnabled) {
                stopLiveUpdates()
            } else {
                startLiveUpdates()
            }
        }

        mapView.getMapAsync { map ->

            mapLibreMap = map

            map.setStyle(styleUrl) {

                setupMap()

                if (liveUpdatesEnabled) {
                    startLiveUpdates()
                }
            }
        }
    }

    private fun setupMap() {

        val map = mapLibreMap ?: return

        map.cameraPosition =
            CameraPosition.Builder()
                .target(campusLocation)
                .zoom(11.0)
                .build()

        map.uiSettings.isZoomGesturesEnabled = true
        map.uiSettings.isScrollGesturesEnabled = true

        campusMarker = map.addMarker(
            MarkerOptions()
                .position(campusLocation)
                .title("K.R. Mangalam University")
                .snippet("Campus")
        )
    }

    private fun startLiveUpdates() {

        locationListener1?.remove()
        locationListener2?.remove()

        locationListener1 = null
        locationListener2 = null

        liveUpdatesEnabled = true

        btnToggleDemo.text =
            "Pause Live Updates"

        tvTrackingStatus.text =
            "● SEARCHING FOR LIVE BUS"

        tvTrackingStatus.setTextColor(
            Color.parseColor("#C17A28")
        )

        val routeId = selectedRouteId?.trim()

        if (routeId.isNullOrBlank()) {

            tvBusLocation.text =
                "Route not selected"

            tvTrackingStatus.text =
                "● ROUTE NOT SELECTED"

            tvTrackingStatus.setTextColor(Color.RED)

            return
        }

        routeQueryFoundBus = null
        alternateQueryFoundBus = null

        listenForRoute(routeId)

        val alternateRouteId =
            getAlternateRouteId(routeId)

        if (alternateRouteId != routeId) {
            listenForAlternateRoute(alternateRouteId)
        }
    }

    private fun getAlternateRouteId(routeId: String): String {
        // Return the version WITHOUT hyphen so DW-1 and DW1 are both queried.
        return routeId.replace("-", "").trim()
    }

    private fun listenForRoute(routeId: String) {
        locationListener1?.remove()
        locationListener1 = db.collection("live_bus_locations")
            .whereEqualTo("routeId", routeId)
            .whereEqualTo("isTracking", true)
            .addSnapshotListener { snapshots, error ->
                if (!liveUpdatesEnabled) return@addSnapshotListener
                if (error != null) {
                    showFirebaseError(error.message)
                    return@addSnapshotListener
                }
                routeQueryFoundBus = snapshots != null && !snapshots.isEmpty
                if (routeQueryFoundBus == true) processBusDocument(snapshots!!.documents.first())
            }
    }

    private fun listenForAlternateRoute(alternateRouteId: String) {
        locationListener2?.remove()
        locationListener2 = db.collection("live_bus_locations")
            .whereEqualTo("routeId", alternateRouteId)
            .whereEqualTo("isTracking", true)
            .addSnapshotListener { snapshots, error ->
                if (!liveUpdatesEnabled) return@addSnapshotListener
                if (error != null) {
                    showFirebaseError(error.message)
                    return@addSnapshotListener
                }
                alternateQueryFoundBus = snapshots != null && !snapshots.isEmpty
                if (alternateQueryFoundBus == true) processBusDocument(snapshots!!.documents.first())
                else if (routeQueryFoundBus == false) showNoActiveBus(selectedRouteId ?: alternateRouteId)
            }
    }

    private fun processBusDocument(
        document: DocumentSnapshot
    ) {

        if (!liveUpdatesEnabled) return

        val latitude =
            document.getDouble("latitude")

        val longitude =
            document.getDouble("longitude")

        val busId =
            document.getString("busId")
                ?: document.id

        val driverName =
            document.getString("driverName")
                ?: "Driver"

        val routeId =
            document.getString("routeId")
                ?: selectedRouteId
                ?: "Unknown"

        if (latitude == null ||
            longitude == null
        ) {

            tvBusLocation.text =
                "Live coordinates unavailable"

            tvTrackingStatus.text =
                "● COORDINATES MISSING"

            tvTrackingStatus.setTextColor(
                Color.RED
            )

            return
        }

        val position =
            LatLng(latitude, longitude)

        updateBusMarker(
            position,
            busId,
            driverName
        )

        tvSelectedBus.text =
            "🚌 $busId • Route $routeId"

        tvBusLocation.text =
            "Latitude: $latitude\n" +
                    "Longitude: $longitude\n" +
                    "Driver: $driverName"

        tvTrackingStatus.text =
            "● LIVE GPS CONNECTED"

        tvTrackingStatus.setTextColor(
            Color.parseColor("#24845A")
        )
    }

    private fun showNoActiveBus(
        routeId: String
    ) {

        removeBusMarker()

        tvTrackingStatus.text =
            "● BUS NOT CURRENTLY ACTIVE"

        tvTrackingStatus.setTextColor(
            Color.parseColor("#C17A28")
        )

        tvBusLocation.text =
            "No active bus for Route $routeId"
    }

    private fun showFirebaseError(
        message: String?
    ) {

        tvTrackingStatus.text =
            "● FIREBASE CONNECTION ERROR"

        tvTrackingStatus.setTextColor(
            Color.RED
        )

        tvBusLocation.text =
            "Firebase error: ${message ?: "Unknown error"}"
    }

    private fun updateBusMarker(
        position: LatLng,
        busId: String,
        driverName: String
    ) {

        val map =
            mapLibreMap ?: return

        busMarker?.let {
            map.removeMarker(it)
        }

        busMarker =
            map.addMarker(
                MarkerOptions()
                    .position(position)
                    .title(busId)
                    .snippet(
                        "Driver: $driverName • Live GPS"
                    )
            )

        map.animateCamera(
            CameraUpdateFactory.newLatLngZoom(
                position,
                15.0
            )
        )
    }

    private fun removeBusMarker() {

        val map =
            mapLibreMap ?: return

        busMarker?.let {
            map.removeMarker(it)
        }

        busMarker = null
    }

    private fun stopLiveUpdates() {

        locationListener1?.remove()
        locationListener2?.remove()

        locationListener1 = null
        locationListener2 = null

        liveUpdatesEnabled = false

        btnToggleDemo.text =
            "Resume Live Updates"

        tvTrackingStatus.text =
            "● LIVE UPDATES PAUSED"

        tvTrackingStatus.setTextColor(
            Color.parseColor("#C17A28")
        )
    }

    override fun onStart() {
        super.onStart()
        mapView.onStart()
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        mapView.onPause()
        super.onPause()
    }

    override fun onStop() {
        mapView.onStop()
        super.onStop()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapView.onLowMemory()
    }

    override fun onDestroy() {

        locationListener1?.remove()
        locationListener2?.remove()

        locationListener1 = null
        locationListener2 = null

        mapView.onDestroy()

        super.onDestroy()
    }

    override fun onSaveInstanceState(
        outState: Bundle
    ) {

        super.onSaveInstanceState(outState)

        mapView.onSaveInstanceState(outState)
    }
}
