package com.ghifarie.cookingmama

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ghifarie.cookingmama.databinding.ItemRecipeBinding

class RecipeAdapter(private val recipeList: List<Recipe>) :
    RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder>() {

    class RecipeViewHolder(val binding: ItemRecipeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): RecipeViewHolder {
        val binding = ItemRecipeBinding.inflate(LayoutInflater.from(viewGroup.context), viewGroup, false)
        return RecipeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val recipe = recipeList[position]
        holder.binding.tvRecipeName.text = recipe.name
        holder.binding.tvRating.text = recipe.rating

        Glide.with(holder.itemView.context)
            .load(recipe.imageUrl)
            .placeholder(R.drawable.food_image)
            .into(holder.binding.ivRecipeImage)

        // --- TAMBAHAN: KLIK LISTENER ---
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, DetailRecipeActivity::class.java)
            // Mengirim object recipe lengkap
            intent.putExtra("EXTRA_RECIPE", recipe)
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount() = recipeList.size
}