package com.ghifarie.cookingmama

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.ghifarie.cookingmama.databinding.ActivityCategoryBinding

class CategoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCategoryBinding
    private val categoryList = ArrayList<Category>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Tombol Back
        binding.btnBack.setOnClickListener {
            finish() // Kembali ke halaman sebelumnya
        }

        // 2. Setup RecyclerView Grid 3 Kolom
        binding.rvAllCategories.layoutManager = GridLayoutManager(this, 3)
        val adapter = CategoryAdapter(categoryList)
        binding.rvAllCategories.adapter = adapter

        // 3. Load Data Sesuai Gambar
        loadCategoryData()
    }

    private fun loadCategoryData() {

        categoryList.add(Category("Makanan\nBerat", R.drawable.makanan_berat))
        categoryList.add(Category("Makanan\nSehat", R.drawable.makanan_sehat))
        categoryList.add(Category("Minuman", R.drawable.minuman))

        categoryList.add(Category("Dessert", R.drawable.dessert))
        categoryList.add(Category("Makanan\nRingan", R.drawable.makanan_ringan))
        categoryList.add(Category("FastFood", R.drawable.fastfood))

        categoryList.add(Category("Mie &\nPasta", R.drawable.pasta))
        categoryList.add(Category("Nasi &\nRice Bowl", R.drawable.ricebowl))
        categoryList.add(Category("Makanan\nTradisional", R.drawable.tradisional_food))

        categoryList.add(Category("Sarapan", R.drawable.sarapan))
        categoryList.add(Category("Seafood", R.drawable.seafood))
        categoryList.add(Category("Street\nFood", R.drawable.street_food))
    }
}