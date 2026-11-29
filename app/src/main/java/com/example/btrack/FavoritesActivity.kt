
package com.example.btrack

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class FavoritesActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var favoritesContainer: LinearLayout
    private lateinit var tvEmptyFavorites: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorites)

        val tvBack = findViewById<TextView>(R.id.tvBack)

        favoritesContainer =
            findViewById(R.id.favoritesContainer)

        tvEmptyFavorites =
            findViewById(R.id.tvEmptyFavorites)

        tvBack.setOnClickListener {
            finish()
        }

        loadFavorites()
    }

    override fun onResume() {
        super.onResume()

        if (::favoritesContainer.isInitialized) {
            loadFavorites()
        }
    }

    private fun loadFavorites() {

        val user = auth.currentUser

        if (user == null) {

            showEmptyMessage("Please login to see your favorites")
            return
        }

        favoritesContainer.removeAllViews()

        db.collection("users")
            .document(user.uid)
            .collection("favorites")
            .get()
            .addOnSuccessListener { result ->

                favoritesContainer.removeAllViews()

                if (result.isEmpty) {

                    showEmptyMessage(
                        "No favorite routes yet ❤️\nAdd routes from Route Details."
                    )

                    return@addOnSuccessListener
                }

                tvEmptyFavorites.visibility = android.view.View.GONE

                for (document in result) {

                    val routeId =
                        document.getString("routeId")
                            ?: document.id

                    val routeName =
                        document.getString("routeName")
                            ?: "KRMU Bus Route $routeId"

                    createFavoriteCard(routeId, routeName)
                }
            }
            .addOnFailureListener { exception ->

                showEmptyMessage(
                    "Unable to load favorites\n${exception.message}"
                )
            }
    }

    private fun createFavoriteCard(
        routeId: String,
        routeName: String
    ) {

        val card = LinearLayout(this)

        card.orientation = LinearLayout.VERTICAL
        card.setPadding(24, 22, 24, 22)

        card.setBackgroundColor(Color.parseColor("#E7F0F8"))

        val cardParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        cardParams.setMargins(0, 0, 0, 20)

        card.layoutParams = cardParams

        val tvRoute = TextView(this)

        tvRoute.text = "🚌 ROUTE $routeId"
        tvRoute.textSize = 20f
        tvRoute.setTextColor(Color.parseColor("#24364B"))
        tvRoute.setTypeface(null, android.graphics.Typeface.BOLD)

        card.addView(tvRoute)

        val tvName = TextView(this)

        tvName.text = routeName
        tvName.textSize = 16f
        tvName.setTextColor(Color.parseColor("#24364B"))

        val nameParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        nameParams.setMargins(0, 10, 0, 15)

        tvName.layoutParams = nameParams

        card.addView(tvName)

        val btnOpen = Button(this)

        btnOpen.text = "View Route Details"
        btnOpen.setTextColor(Color.WHITE)
        btnOpen.backgroundTintList =
            android.content.res.ColorStateList.valueOf(
                Color.parseColor("#24364B")
            )

        card.addView(btnOpen)

        btnOpen.setOnClickListener {
            openRouteDetails(routeId)
        }

        card.setOnClickListener {
            openRouteDetails(routeId)
        }

        favoritesContainer.addView(card)
    }

    private fun showEmptyMessage(message: String) {

        favoritesContainer.removeAllViews()

        tvEmptyFavorites.visibility = android.view.View.VISIBLE
        tvEmptyFavorites.text = message
    }

    private fun openRouteDetails(routeId: String) {

        val intent = Intent(
            this,
            RouteDetailsActivity::class.java
        )

        intent.putExtra("ROUTE_NUMBER", routeId)

        startActivity(intent)
    }
}
