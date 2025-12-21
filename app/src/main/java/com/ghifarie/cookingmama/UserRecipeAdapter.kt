package com.ghifarie.cookingmama

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ghifarie.cookingmama.databinding.ItemUserRecipeBinding

class UserRecipeAdapter(
    private val recipeList: ArrayList<UserRecipe>,
    private val onItemClick: (UserRecipe) -> Unit // Fungsi ketika item diklik
) : RecyclerView.Adapter<UserRecipeAdapter.UserRecipeViewHolder>() {

    class UserRecipeViewHolder(val binding: ItemUserRecipeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserRecipeViewHolder {
        val binding = ItemUserRecipeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserRecipeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserRecipeViewHolder, position: Int) {
        val recipe = recipeList[position]
        holder.binding.apply {
            tvRecipeName.text = recipe.name
            tvRecipeDesc.text = recipe.description
            tvTime.text = recipe.cookingTime
            tvRating.text = recipe.rating

            // --- PERBAIKAN LOGIKA GAMBAR DISINI ---

            // Cek apakah ada URL gambar di database?
            if (!recipe.imageUrl.isNullOrEmpty()) {
                // Jika ada URL, load dari internet
                Glide.with(holder.itemView.context)
                    .load(recipe.imageUrl) // Ambil URL dari database
                    .placeholder(R.drawable.food_image) // Tampilkan ini selagi loading
                    .error(R.drawable.food_image) // Tampilkan ini jika gagal download
                    .centerCrop() // Agar gambar rapi memenuhi kotak
                    .into(ivRecipeThumb)
            } else {
                // Jika URL kosong, pakai gambar default
                Glide.with(holder.itemView.context)
                    .load(R.drawable.food_image)
                    .into(ivRecipeThumb)
            }

            // Klik item
            root.setOnClickListener { onItemClick(recipe) }
        }
    }

    override fun getItemCount() = recipeList.size
}