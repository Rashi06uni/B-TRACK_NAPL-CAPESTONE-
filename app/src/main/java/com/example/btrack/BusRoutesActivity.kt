
package com.example.btrack

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class BusRoutesActivity : AppCompatActivity() {

    private lateinit var routesContainer: LinearLayout
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bus_routes)

        routesContainer =
            findViewById(R.id.routesContainer)

        loadRoutesFromFirestore()
    }

    // Load bus routes from Firestore
    private fun loadRoutesFromFirestore() {

        routesContainer.removeAllViews()

        val loadingText = TextView(this).apply {
            text = "Loading bus routes..."
            textSize = 16f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(0, dp(20), 0, dp(20))
        }

        routesContainer.addView(loadingText)

        db.collection("routes")
            .get()
            .addOnSuccessListener { result ->

                routesContainer.removeAllViews()

                val routes = result.documents.mapNotNull { document ->

                    try {

                        val data = document.data ?: return@mapNotNull null

                        val routeId =
                            data["routeId"] as? String
                                ?: document.id

                        val routeName =
                            data["routeName"] as? String
                                ?: "KRMU Bus Route $routeId"

                        val startingPoint =
                            data["startingPoint"] as? String
                                ?: "To be updated"

                        val startingTime =
                            data["startingTime"] as? String

                        val campusArrivalTime =
                            data["campusArrivalTime"] as? String

                        val rosterEffectiveDate =
                            data["rosterEffectiveDate"] as? String
                                ?: "01 January 2025"

                        val stopsData =
                            data["stops"] as? List<Map<String, Any?>>
                                ?: emptyList()

                        val stops = stopsData.map { stopMap ->

                            val stopNumber =
                                (stopMap["stopNumber"] as? Number)?.toInt()
                                    ?: 0

                            val stopName =
                                stopMap["stopName"] as? String
                                    ?: "Unknown stop"

                            val pickupTime =
                                stopMap["pickupTime"] as? String

                            val latitude =
                                (stopMap["latitude"] as? Number)?.toDouble()

                            val longitude =
                                (stopMap["longitude"] as? Number)?.toDouble()

                            val coordinate =
                                if (latitude != null && longitude != null) {
                                    StopCoordinate(latitude, longitude)
                                } else {
                                    null
                                }

                            BusStop(
                                stopNumber = stopNumber,
                                stopName = stopName,
                                pickupTime = pickupTime,
                                coordinate = coordinate
                            )
                        }

                        BusRoute(
                            routeId = routeId,
                            routeName = routeName,
                            startingPoint = startingPoint,
                            startingTime = startingTime,
                            campusArrivalTime = campusArrivalTime,
                            stops = stops,
                            rosterEffectiveDate = rosterEffectiveDate,
                            demoPath = emptyList()
                        )

                    } catch (e: Exception) {

                        null
                    }
                }.sortedBy { it.routeId }

                if (routes.isEmpty()) {

                    showMessage("No bus routes found.")

                } else {

                    routes.forEach { route ->
                        addRouteCard(route)
                    }
                }
            }
            .addOnFailureListener { exception ->

                routesContainer.removeAllViews()

                showMessage(
                    "Unable to load routes.\n${exception.message}"
                )
            }
    }

    // Create and display a route card
    private fun addRouteCard(route: BusRoute) {

        val card = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(18),
                dp(18),
                dp(18),
                dp(18)
            )

            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(16).toFloat()
            }

            elevation = dp(3).toFloat()
            isClickable = true
            isFocusable = true
        }

        // Route number
        val routeNumber = TextView(this).apply {

            text = "ROUTE ${route.routeId}"
            textSize = 13f
            setTextColor(Color.rgb(102, 152, 204))
            setTypeface(null, Typeface.BOLD)
        }

        // Route title
        val routeTitle = TextView(this).apply {

            text = route.routeName
            textSize = 19f
            setTextColor(Color.rgb(36, 54, 75))
            setTypeface(null, Typeface.BOLD)

            setPadding(
                0,
                dp(7),
                0,
                dp(8)
            )
        }

        // First stop
        val firstStop = route.stops.firstOrNull()

        val firstPickupText = if (firstStop != null) {

            "First pickup: ${firstStop.stopName} • ${firstStop.pickupTime ?: "Time unavailable"}"

        } else {

            "First pickup: Not available"
        }

        // Route information
        val routeInfo = TextView(this).apply {

            val stopCount = route.stops.size

            val stopLabel = if (stopCount == 1) {
                "stop"
            } else {
                "stops"
            }

            text = "$stopCount $stopLabel\n$firstPickupText"

            textSize = 14f
            setTextColor(Color.DKGRAY)
            setLineSpacing(dp(4).toFloat(), 1f)
        }

        // View route text
        val viewRoute = TextView(this).apply {

            text = "VIEW ROUTE STOPS  →"
            textSize = 13f
            setTextColor(Color.rgb(240, 140, 33))
            setTypeface(null, Typeface.BOLD)

            setPadding(
                0,
                dp(14),
                0,
                0
            )
        }

        // Add views to card
        card.addView(routeNumber)
        card.addView(routeTitle)
        card.addView(routeInfo)
        card.addView(viewRoute)

        // Card margins
        val cardParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(16)
        }

        routesContainer.addView(card, cardParams)

        // Open route details
        card.setOnClickListener {

            saveSelectedRoute(route.routeId)
            openRouteDetails(route.routeId)
        }
    }

    // Show message
    private fun showMessage(message: String) {

        val textView = TextView(this).apply {

            text = message
            textSize = 16f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER

            setPadding(
                dp(16),
                dp(20),
                dp(16),
                dp(20)
            )
        }

        routesContainer.addView(textView)
    }

    // Save selected route
    private fun saveSelectedRoute(routeId: String) {

        getSharedPreferences(
            "BTRACK_SELECTED_ROUTE",
            MODE_PRIVATE
        ).edit()
            .putString("selected_route_id", routeId)
            .apply()
    }

    // Open selected route details
    private fun openRouteDetails(routeId: String) {

        val intent = Intent(
            this,
            RouteDetailsActivity::class.java
        )

        intent.putExtra("ROUTE_NUMBER", routeId)

        startActivity(intent)
    }

    // Convert dp to pixels
    private fun dp(value: Int): Int {

        return (value * resources.displayMetrics.density).toInt()
    }
}
