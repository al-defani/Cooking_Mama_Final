package com.ghifarie.cookingmama

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.ghifarie.cookingmama.databinding.ActivitySearchResultBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SearchResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchResultBinding
    private lateinit var recipeAdapter: RecipeAdapter
    private val recipeList = ArrayList<Recipe>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup Toolbar (Tombol Back)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }

        
    }

    private fun setupRecyclerView() {
        // Gunakan LinearLayoutManager agar list menurun ke bawah (seperti gambar)
        recipeAdapter = RecipeAdapter(recipeList)
        binding.rvSearchResults.layoutManager = LinearLayoutManager(this)
        binding.rvSearchResults.adapter = recipeAdapter
    }

    private fun searchRecipes(query: String) {
        binding.progressBar.visibility = View.VISIBLE
        ApiConfig.getApiService().searchRecipes(query).enqueue(object : Callback<RecipeResponse> {
            override fun onResponse(call: Call<RecipeResponse>, response: Response<RecipeResponse>) {
                binding.progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    val meals = response.body()?.meals
                    if (meals != null) {
                        recipeList.clear()
                        recipeList.addAll(meals)
                        recipeAdapter.notifyDataSetChanged()
                    } else {
                        Toast.makeText(this@SearchResultActivity, "Tidak ditemukan", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call<RecipeResponse>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@SearchResultActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}