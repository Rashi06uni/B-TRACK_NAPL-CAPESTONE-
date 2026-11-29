
package com.example.btrack

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)

        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvRegister = findViewById<TextView>(R.id.tvRegister)
        val tvForgotPassword = findViewById<TextView>(R.id.tvForgotPassword)

        tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        tvForgotPassword.setOnClickListener {

            val email = etEmail.text.toString().trim()

            if (email.isEmpty()) {
                etEmail.error = "Enter your email first"
                etEmail.requestFocus()
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Enter a valid email address"
                etEmail.requestFocus()
            } else {

                auth.sendPasswordResetEmail(email)
                    .addOnSuccessListener {

                        Toast.makeText(
                            this,
                            "Password reset email sent!",
                            Toast.LENGTH_LONG
                        ).show()

                    }
                    .addOnFailureListener { exception ->

                        Toast.makeText(
                            this,
                            exception.message ?: "Failed to send reset email",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
        }

        btnLogin.setOnClickListener {

            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()

            when {

                email.isEmpty() -> {
                    etEmail.error = "Please enter your email"
                    etEmail.requestFocus()
                }

                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    etEmail.error = "Enter a valid email address"
                    etEmail.requestFocus()
                }

                password.isEmpty() -> {
                    etPassword.error = "Please enter your password"
                    etPassword.requestFocus()
                }

                else -> {

                    btnLogin.isEnabled = false
                    btnLogin.text = "LOGGING IN..."

                    auth.signInWithEmailAndPassword(email, password)
                        .addOnSuccessListener {

                            // Save login role
                            getSharedPreferences(
                                "BTRACK_SESSION",
                                MODE_PRIVATE
                            ).edit()
                                .putString("role", "student")
                                .apply()

                            Toast.makeText(
                                this,
                                "Welcome to B-TRACK!",
                                Toast.LENGTH_SHORT
                            ).show()

                            openHome()
                        }
                        .addOnFailureListener { exception ->

                            btnLogin.isEnabled = true
                            btnLogin.text = "LOGIN"

                            Toast.makeText(
                                this,
                                exception.message ?: "Login failed",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                }
            }
        }
    }

    private fun openHome() {

        val intent = Intent(this, HomeActivity::class.java)

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}
