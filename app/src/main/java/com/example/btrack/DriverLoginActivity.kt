package com.example.btrack

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DriverLoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_driver_login)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val emailInput = findViewById<EditText>(R.id.etDriverEmail)
        val passwordInput = findViewById<EditText>(R.id.etDriverPassword)
        val loginButton = findViewById<Button>(R.id.btnDriverLogin)

        loginButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()

            if (email.isBlank() || password.isBlank()) {
                Toast.makeText(this, "Enter email and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            loginButton.isEnabled = false

            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    verifyDriver()
                }
                .addOnFailureListener {
                    loginButton.isEnabled = true
                    Toast.makeText(
                        this,
                        "Login failed: ${it.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }

    private fun verifyDriver() {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            returnToLogin("Authentication session missing")
            return
        }

        db.collection("drivers")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->

                val authorized = doc.getBoolean("authorized") ?: false
                val busId = doc.getString("assignedBusId")
                val routeId = doc.getString("assignedRouteId")

                if (!doc.exists() || !authorized ||
                    busId.isNullOrBlank() || routeId.isNullOrBlank()
                ) {
                    returnToLogin("Driver is not authorized or assigned")
                    return@addOnSuccessListener
                }

                getSharedPreferences("BTRACK_SESSION", MODE_PRIVATE)
                    .edit()
                    .putString("role", "driver")
                    .apply()

                startActivity(
                    Intent(this, DriverDashboardActivity::class.java)
                )
                finish()
            }
            .addOnFailureListener {
                returnToLogin("Driver verification failed")
            }
    }

    private fun returnToLogin(message: String) {
        auth.signOut()

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()

        findViewById<Button>(R.id.btnDriverLogin)?.isEnabled = true
    }
}