package com.example.projectapplication

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projectapplication.databinding.ActivityRegisterBinding
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var dbHelper: DatabaseHelper
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        binding.btnRegister.setOnClickListener {
            val fullName = binding.etFullName.text.toString().trim()
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val confirmPass = binding.etConfirmPassword.text.toString().trim()

            if (fullName.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else if (password != confirmPass) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            } else if (dbHelper.isUsernameExists(username)) {
                Toast.makeText(this, "Username already exists in local DB", Toast.LENGTH_SHORT).show()
            } else {
                val user = User(fullName = fullName, username = username, password = password)
                
                // Store in local SQLite
                dbHelper.addUser(user)

                // Store in Firebase Firestore
                val userMap = hashMapOf(
                    "fullName" to fullName,
                    "username" to username,
                    "password" to password // Note: In a real app, never store plain text passwords
                )

                firestore.collection("users").document(username)
                    .set(userMap)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Registration Successful (Firebase & Local)", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Firebase Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }
}
