
package com.example.btrack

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

class BusStopsActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bus_stops)

        val routeId = intent.getStringExtra("ROUTE_NUMBER") ?: ""

        val tvStopsRouteTitle =
            findViewById<TextView>(R.id.tvStopsRouteTitle)

        val tvStopsCount =
            findViewById<TextView>(R.id.tvStopsCount)

        val stopsContainer =
            findViewById<LinearLayout>(R.id.stopsContainer)

        tvStopsRouteTitle.text = "KRMU Bus Route $routeId"
        tvStopsCount.text = "Loading pickup stops..."

        stopsContainer.removeAllViews()

        // Fetch selected route from Firestore
        db.collection("routes")
            .document(routeId)
            .get()
            .addOnSuccessListener { document ->

                if (!document.exists()) {

                    Toast.makeText(
                        this,
                        "Route not found",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                    return@addOnSuccessListener
                }

                // Retrieve stops from Firestore
                val stopsData =
                    document.get("stops") as? List<Map<String, Any?>>
                        ?: emptyList()

                // Convert Firestore data to BusStop objects
                val stops = stopsData.mapNotNull { stopMap ->

                    val stopNumber =
                        (stopMap["stopNumber"] as? Number)?.toInt()
                            ?: return@mapNotNull null

                    val stopName =
                        stopMap["stopName"] as? String
                            ?: return@mapNotNull null

                    val pickupTime =
                        stopMap["pickupTime"] as? String

                    BusStop(
                        stopNumber = stopNumber,
                        stopName = stopName,
                        pickupTime = pickupTime,
                        coordinate = null
                    )
                }.sortedBy { it.stopNumber }

                // Update screen information
                tvStopsRouteTitle.text =
                    "KRMU Bus Route $routeId"

                tvStopsCount.text =
                    "${stops.size} pickup stops listed in the roster"

                if (stops.isEmpty()) {

                    showMessage(
                        stopsContainer,
                        "No pickup stops found for this route."
                    )

                } else {

                    // Display all pickup stops
                    stops.forEach { stop ->
                        addStopCard(stopsContainer, stop)
                    }
                }
            }
            .addOnFailureListener { exception ->

                tvStopsCount.text = "Unable to load pickup stops"

                showMessage(
                    stopsContainer,
                    "Failed to load stops: ${exception.message}"
                )
            }
    }

    // Create and display a pickup stop card
    private fun addStopCard(
        stopsContainer: LinearLayout,
        stop: BusStop
    ) {

        val card = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(18),
                dp(15),
                dp(18),
                dp(15)
            )

            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(14).toFloat()
                setStroke(dp(1), Color.rgb(230, 230, 230))
            }

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(12)
            }
        }

        // Stop name and number
        val stopTitle = TextView(this).apply {

            text = "${stop.stopNumber}. ${stop.stopName}"
            textSize = 16f
            setTextColor(Color.rgb(36, 54, 75))
            setTypeface(null, Typeface.BOLD)
        }

        // Pickup time
        val pickupTime = TextView(this).apply {

            text = stop.pickupTime?.let {
                "Pickup Time: $it"
            } ?: "Pickup time not available"

            textSize = 14f
            setTextColor(Color.rgb(102, 152, 204))
            setPadding(0, dp(7), 0, 0)
        }

        card.addView(stopTitle)
        card.addView(pickupTime)

        stopsContainer.addView(card)
    }

    // Display message
    private fun showMessage(
        container: LinearLayout,
        message: String
    ) {

        val textView = TextView(this).apply {

            text = message
            textSize = 15f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER

            setPadding(
                dp(16),
                dp(20),
                dp(16),
                dp(20)
            )
        }

        container.addView(textView)
    }

    // Convert dp to pixels
    private fun dp(value: Int): Int {

        return (value * resources.displayMetrics.density).toInt()
    }
}
