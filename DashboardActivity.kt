package com.example.projectapplication

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projectapplication.databinding.ActivityDashboardBinding
import com.google.firebase.firestore.FirebaseFirestore

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private var allFoodItems = mutableListOf<FoodItem>()
    private lateinit var foodAdapter: FoodAdapter
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        val username = sharedPref.getString("USERNAME", "Foodie") ?: "Foodie"

        binding.tvWelcome.text = "Hey $username!"

        foodAdapter = FoodAdapter(allFoodItems)
        binding.rvFood.layoutManager = LinearLayoutManager(this)
        binding.rvFood.adapter = foodAdapter

        fetchFoodFromFirestore()
        setupSearch()

        binding.btnLogout.setOnClickListener {
            logout()
        }

        binding.btnOrders.setOnClickListener {
            val currentOrders = OrderManager.getOrders()
            if (currentOrders.isEmpty()) {
                androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Your Orders")
                    .setMessage("You haven't ordered anything yet!")
                    .setPositiveButton("OK", null)
                    .show()
            } else {
                val orderSummary = currentOrders.joinToString("\n") { "• ${it.name} - ₹${it.price}" }
                val total = OrderManager.getTotalPrice()
                
                androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Current Orders")
                    .setMessage("Items:\n$orderSummary\n\nTotal: ₹$total")
                    .setPositiveButton("Proceed to Checkout") { _, _ ->
                        startActivity(Intent(this, CheckoutActivity::class.java))
                    }
                    .setNegativeButton("Close", null)
                    .show()
            }
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterFood(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterFood(query: String) {
        val filteredList = if (query.isEmpty()) {
            allFoodItems
        } else {
            allFoodItems.filter { 
                it.name.contains(query, ignoreCase = true) || 
                it.category.contains(query, ignoreCase = true) 
            }
        }
        foodAdapter = FoodAdapter(filteredList)
        binding.rvFood.adapter = foodAdapter
    }

    private fun fetchFoodFromFirestore() {
        db.collection("menu")
            .get()
            .addOnSuccessListener { result ->
                allFoodItems.clear()
                for (document in result) {
                    val item = FoodItem(
                        id = document.id,
                        name = document.getString("name") ?: "",
                        description = document.getString("description") ?: "",
                        price = document.getDouble("price") ?: 0.0,
                        imageUrl = document.getString("imageUrl") ?: "",
                        category = document.getString("category") ?: ""
                    )
                    allFoodItems.add(item)
                }
                foodAdapter.notifyDataSetChanged()
                
                if (allFoodItems.isEmpty()) {
                    // If DB is empty, seed it with initial data for the user
                    seedInitialData()
                }
            }
            .addOnFailureListener { e ->
                Log.e("DashboardActivity", "Error fetching menu", e)
                Toast.makeText(this, "Failed to load menu from API", Toast.LENGTH_SHORT).show()
            }
    }

    private fun seedInitialData() {
        val initialItems = listOf(
            FoodItem("1", "Cheese Burger", "Juicy beef patty with extra cheese", 149.0, "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?q=80&w=500", "Fast Food"),
            FoodItem("2", "Margherita Pizza", "Fresh basil, tomato sauce and mozzarella", 299.0, "https://images.unsplash.com/photo-1604382354936-07c5d9983bd3?q=80&w=500", "Italian"),
            FoodItem("3", "Chicken Biryani", "Fragrant rice with spiced chicken", 250.0, "https://images.unsplash.com/photo-1563379091339-03b21bc4a4f8?q=80&w=500", "Indian"),
            FoodItem("4", "Sushi Platter", "Assorted fresh sushi rolls", 599.0, "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?q=80&w=500", "Japanese"),
            FoodItem("5", "Taco Supreme", "Crunchy tacos with beef and salsa", 120.0, "https://images.unsplash.com/photo-1552332386-f8dd00dc2f85?q=80&w=500", "Mexican"),
            FoodItem("6", "Pasta Carbonara", "Creamy pasta with bacon and egg", 350.0, "https://images.unsplash.com/photo-1612874742237-6526221588e3?q=80&w=500", "Italian")
        )

        for (item in initialItems) {
            db.collection("menu").document(item.id).set(item)
        }
        // Refresh after seeding
        fetchFoodFromFirestore()
    }

    private fun logout() {
        val sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        sharedPref.edit().clear().apply()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
