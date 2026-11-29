
package com.example.btrack

import android.content.Intent
import android.os.Bundle
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        // Back to Home
        val tvBack = findViewById<TextView>(R.id.tvBack)

        tvBack.setOnClickListener {
            finish()
        }

        // Open Student Profile
        val tvProfileSettings =
            findViewById<TextView>(R.id.tvProfileSettings)

        tvProfileSettings.setOnClickListener {
            startActivity(
                Intent(this, StudentProfileActivity::class.java)
            )
        }

        // Notification Preference
        val switchNotifications =
            findViewById<Switch>(R.id.switchNotifications)

        switchNotifications.setOnCheckedChangeListener { _, isChecked ->

            val message = if (isChecked) {
                "Notifications preference enabled"
            } else {
                "Notifications preference disabled"
            }

            Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
            ).show()
        }

        // Logout
        val tvLogout = findViewById<TextView>(R.id.tvLogout)

        tvLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes") { _, _ ->

                    // Sign out from Firebase
                    FirebaseAuth.getInstance().signOut()

                    // Navigate to Login and clear previous screens
                    val intent = Intent(this, LoginActivity::class.java)

                    intent.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TASK

                    startActivity(intent)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}
