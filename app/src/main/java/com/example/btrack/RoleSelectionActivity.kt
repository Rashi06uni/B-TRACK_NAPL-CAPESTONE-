package com.example.btrack

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button

class RoleSelectionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_role_selection)

        val btnStudent = findViewById<Button>(R.id.btnStudent)
        val btnDriver = findViewById<Button>(R.id.btnDriver)

        btnStudent.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        btnDriver.setOnClickListener {
            startActivity(Intent(this, DriverLoginActivity::class.java))
        }
    }
}