
package com.example.btrack

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())

    private val navigateRunnable = Runnable {
        val user = FirebaseAuth.getInstance().currentUser

        val prefs = getSharedPreferences("BTRACK_SESSION", MODE_PRIVATE)
        val role = prefs.getString("role", null)

        val destination = when {
            user == null -> RoleSelectionActivity::class.java

            role == "student" -> HomeActivity::class.java

            role == "driver" -> DriverDashboardActivity::class.java

            else -> RoleSelectionActivity::class.java
        }

        val intent = Intent(this, destination)

        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        handler.postDelayed(navigateRunnable, 1500)
    }

    override fun onDestroy() {
        handler.removeCallbacks(navigateRunnable)
        super.onDestroy()
    }
}
