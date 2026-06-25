package com.example.projectapplication

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projectapplication.databinding.ActivityLoginBinding
import com.google.firebase.firestore.FirebaseFirestore

import android.util.Log

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var dbHelper: DatabaseHelper
    private val firestore by lazy { FirebaseFirestore.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Log.d("LoginActivity", "Activity Created")
        // Toast.makeText(this, "LoginActivity Started", Toast.LENGTH_SHORT).show()

        dbHelper = DatabaseHelper(this)

        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            Log.d("LoginActivity", "Login clicked: $username")
            // Toast.makeText(applicationContext, "Login Button Pressed", Toast.LENGTH_SHORT).show()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this@LoginActivity, "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else {
                Log.d("LoginActivity", "Checking local DB...")
                if (dbHelper.checkUser(username, password)) {
                    Log.d("LoginActivity", "Local login success")
                    loginSuccess(username)
                } else {
                    Log.d("LoginActivity", "Local login failed, checking Firebase...")
                    checkFirebaseLogin(username, password)
                }
            }
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun checkFirebaseLogin(username: String, password: String) {
        Log.d("LoginActivity", "Firestore request for: $username")
        firestore.collection("users").document(username)
            .get()
            .addOnSuccessListener { document ->
                Log.d("LoginActivity", "Firestore success. Exists: ${document.exists()}")
                if (document.exists()) {
                    val dbPassword = document.getString("password")
                    if (dbPassword == password) {
                        loginSuccess(username)
                    } else {
                        Toast.makeText(this@LoginActivity, "Invalid credentials", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@LoginActivity, "User not found", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Log.e("LoginActivity", "Firestore Error", e)
                Toast.makeText(this@LoginActivity, "Firebase Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun loginSuccess(username: String) {
        val sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            putString("USERNAME", username)
            apply()
        }
        Toast.makeText(this@LoginActivity, "Login Successful", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }
}
