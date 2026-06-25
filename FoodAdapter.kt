package com.example.projectapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.google.android.material.button.MaterialButton

class FoodAdapter(private val foodList: List<FoodItem>) : RecyclerView.Adapter<FoodAdapter.FoodViewHolder>() {

    class FoodViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvFoodName)
        val desc: TextView = view.findViewById(R.id.tvFoodDesc)
        val price: TextView = view.findViewById(R.id.tvFoodPrice)
        val image: ImageView = view.findViewById(R.id.ivFood)
        val btnAdd: MaterialButton = view.findViewById(R.id.btnAdd)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_food, parent, false)
        return FoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        val food = foodList[position]
        holder.name.text = food.name
        holder.desc.text = food.description
        holder.price.text = "₹${food.price}"
        
        holder.image.load(food.imageUrl) {
            crossfade(true)
            placeholder(android.R.drawable.ic_menu_report_image)
            error(android.R.drawable.stat_notify_error)
            transformations(RoundedCornersTransformation(16f))
        }

        holder.btnAdd.setOnClickListener {
            OrderManager.addOrder(food)
            val info = "${food.name} added to your orders!"
            Toast.makeText(holder.itemView.context, info, Toast.LENGTH_SHORT).show()
        }
    }

    override fun getItemCount() = foodList.size
}
