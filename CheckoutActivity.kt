package com.example.projectapplication

import android.os.Bundle
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class CheckoutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        val tvOrderItems = findViewById<TextView>(R.id.tvOrderItems)
        val tvTotalAmount = findViewById<TextView>(R.id.tvTotalAmount)
        val btnConfirm = findViewById<MaterialButton>(R.id.btnConfirmOrder)
        val rgPayment = findViewById<RadioGroup>(R.id.rgPayment)
        val etLocation = findViewById<EditText>(R.id.etLocation)

        val currentOrders = OrderManager.getOrders()
        val total = OrderManager.getTotalPrice()

        if (currentOrders.isEmpty()) {
            tvOrderItems.text = "Your cart is empty!"
            btnConfirm.isEnabled = false
        } else {
            val orderSummary = currentOrders.joinToString("\n") { "• ${it.name} (₹${it.price})" }
            tvOrderItems.text = orderSummary
            tvTotalAmount.text = "₹$total"
        }

        btnConfirm.setOnClickListener {
            val selectedId = rgPayment.checkedRadioButtonId
            val location = etLocation.text.toString().trim()

            if (selectedId == -1) {
                showError("Selection Required", "Please choose a payment method to proceed.")
            } else if (location.isEmpty()) {
                showError("Location Required", "Please enter your delivery address.")
            } else {
                val selectedRadioButton = findViewById<RadioButton>(selectedId)
                val paymentMethod = selectedRadioButton.text.toString()
                showSuccessDialog(paymentMethod, location)
            }
        }
    }

    private fun showError(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showSuccessDialog(method: String, address: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Order Placed!")
        builder.setMessage("""
            Your delicious meal is being prepared.
            
            Delivery to: $address
            Payment Method: $method
            
            Thank you for choosing Foodie Hub!
        """.trimIndent())
        builder.setCancelable(false)
        builder.setPositiveButton("Awesome!") { _, _ ->
            OrderManager.clearOrders()
            finish() // Go back to dashboard
        }
        builder.show()
    }
}
