package com.example.projectapplication

object OrderManager {
    private val orders = mutableListOf<FoodItem>()

    fun addOrder(item: FoodItem) {
        orders.add(item)
    }

    fun getOrders(): List<FoodItem> {
        return orders
    }

    fun getTotalPrice(): Double {
        return orders.sumOf { it.price }
    }

    fun clearOrders() {
        orders.clear()
    }
}
