
package com.example.btrack

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class StudentProfileActivity : AppCompatActivity() {

    private val profilePrefs by lazy {
        getSharedPreferences("BTRACK_PROFILE", MODE_PRIVATE)
    }

    private lateinit var ivProfilePicture: ImageView
    private lateinit var etStudentName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etStudentId: EditText
    private lateinit var etPhone: EditText
    private lateinit var etUniversity: EditText
    private lateinit var etCourse: EditText

    private lateinit var tvStudentName: TextView

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private var selectedImageUri: Uri? = null

    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->

            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )

                    selectedImageUri = uri
                    ivProfilePicture.setImageURI(uri)

                    saveProfilePicture(uri.toString())

                    Toast.makeText(
                        this,
                        "Profile picture updated",
                        Toast.LENGTH_SHORT
                    ).show()

                } catch (e: Exception) {
                    Toast.makeText(
                        this,
                        "Unable to load this picture",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_profile)

        // Back button
        findViewById<TextView>(R.id.tvBack).setOnClickListener {
            finish()
        }

        // Connect views
        ivProfilePicture = findViewById(R.id.ivProfilePicture)
        tvStudentName = findViewById(R.id.tvStudentName)

        etStudentName = findViewById(R.id.etStudentName)
        etEmail = findViewById(R.id.etEmail)
        etStudentId = findViewById(R.id.etStudentId)
        etPhone = findViewById(R.id.etPhone)
        etUniversity = findViewById(R.id.etUniversity)
        etCourse = findViewById(R.id.etCourse)

        // Load profile
        loadProfile()

        // Select profile picture
        ivProfilePicture.setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        // Save profile
        findViewById<Button>(R.id.btnSaveProfile).setOnClickListener {
            saveProfile()
        }
    }

    private fun loadProfile() {

        // First load locally saved data
        etStudentName.setText(
            profilePrefs.getString("student_name", "")
        )

        etEmail.setText(
            profilePrefs.getString("email", auth.currentUser?.email ?: "")
        )

        etStudentId.setText(
            profilePrefs.getString("student_id", "")
        )

        etPhone.setText(
            profilePrefs.getString("phone", "")
        )

        etUniversity.setText(
            profilePrefs.getString(
                "university",
                "K.R. Mangalam University"
            )
        )

        etCourse.setText(
            profilePrefs.getString("course", "")
        )

        // Load saved picture
        val savedImage = profilePrefs.getString("profile_image", null)

        if (!savedImage.isNullOrEmpty()) {
            try {
                selectedImageUri = Uri.parse(savedImage)
                ivProfilePicture.setImageURI(selectedImageUri)
            } catch (e: Exception) {
                selectedImageUri = null
            }
        }

        tvStudentName.text =
            etStudentName.text.toString().ifBlank { "Student Name" }

        // Fetch profile from Firestore
        val currentUser = auth.currentUser

        if (currentUser != null) {

            db.collection("users")
                .document(currentUser.uid)
                .get()
                .addOnSuccessListener { document ->

                    if (document.exists()) {

                        val name = document.getString("name")
                            ?: document.getString("student_name")

                        val email = document.getString("email")
                            ?: currentUser.email

                        if (!name.isNullOrEmpty()) {
                            etStudentName.setText(name)
                        }

                        if (!email.isNullOrEmpty()) {
                            etEmail.setText(email)
                        }

                        document.getString("student_id")?.let {
                            etStudentId.setText(it)
                        }

                        document.getString("phone")?.let {
                            etPhone.setText(it)
                        }

                        document.getString("university")?.let {
                            etUniversity.setText(it)
                        }

                        document.getString("course")?.let {
                            etCourse.setText(it)
                        }

                        tvStudentName.text =
                            etStudentName.text.toString().ifBlank {
                                "Student Name"
                            }
                    }
                }
                .addOnFailureListener { exception ->

                    Toast.makeText(
                        this,
                        "Unable to load profile: ${exception.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }

    private fun saveProfile() {

        val name = etStudentName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val studentId = etStudentId.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val university = etUniversity.text.toString().trim()
        val course = etCourse.text.toString().trim()

        if (name.isEmpty()) {
            etStudentName.error = "Please enter your name"
            etStudentName.requestFocus()
            return
        }

        if (email.isNotEmpty() &&
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
        ) {
            etEmail.error = "Please enter a valid email address"
            etEmail.requestFocus()
            return
        }

        val currentUser = auth.currentUser

        if (currentUser == null) {
            Toast.makeText(
                this,
                "Please login again",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        // Save locally as backup
        profilePrefs.edit()
            .putString("student_name", name)
            .putString("email", email)
            .putString("student_id", studentId)
            .putString("phone", phone)
            .putString("university", university)
            .putString("course", course)
            .apply()

        // Save to Firestore
        val profileData = hashMapOf(
            "uid" to currentUser.uid,
            "name" to name,
            "email" to email,
            "student_id" to studentId,
            "phone" to phone,
            "university" to university,
            "course" to course
        )

        db.collection("users")
            .document(currentUser.uid)
            .set(profileData, com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener {

                tvStudentName.text = name

                Toast.makeText(
                    this,
                    "Profile saved successfully!",
                    Toast.LENGTH_LONG
                ).show()
            }
            .addOnFailureListener { exception ->

                Toast.makeText(
                    this,
                    "Firestore save failed: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun saveProfilePicture(imageUri: String) {

        profilePrefs.edit()
            .putString("profile_image", imageUri)
            .apply()
    }
}
