package com.ghifarie.cookingmama

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.ghifarie.cookingmama.databinding.ActivityDetailRecipeBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class DetailRecipeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailRecipeBinding
    private var currentRecipe: Recipe? = null
    private var isFavorite = false // Status apakah sudah di-like

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailRecipeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Ambil Data dari Intent
        // "EXTRA_RECIPE" adalah kunci yang dikirim dari Adapter
        currentRecipe = intent.getParcelableExtra("EXTRA_RECIPE")

        // 2. Tampilkan Data ke Layar
        currentRecipe?.let { recipe ->
            binding.tvDetailName.text = recipe.name
            binding.tvInstructions.text = recipe.instructions

            Glide.with(this)
                .load(recipe.imageUrl)
                .placeholder(R.drawable.food_image)
                .into(binding.ivDetailImage)
        }

        // 3. Tombol Back
        binding.btnBackDetail.setOnClickListener { finish() }

        // 4. Tombol Share (Bagikan)
        binding.btnShare.setOnClickListener {
            val shareText = "Coba resep ini: ${currentRecipe?.name}\n\n${currentRecipe?.instructions}"
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, shareText)
                type = "text/plain"
            }
            startActivity(Intent.createChooser(sendIntent, "Bagikan Resep ke:"))
        }

        // 5. Tombol Favorite (Simpan ke Firebase)
        binding.btnFavorite.setOnClickListener {
            addToFavorites()
        }

        // 6. Tombol Kirim Review
        binding.btnSendReview.setOnClickListener {
            sendReview()
        }
    }

    private fun addToFavorites() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            Toast.makeText(this, "Anda harus login dulu!", Toast.LENGTH_SHORT).show()
            return
        }

        currentRecipe?.let { recipe ->
            val database = FirebaseDatabase.getInstance()
            val myRef = database.getReference("users").child(user.uid).child("favorites")

            // Simpan ke Firebase
            myRef.child(recipe.id).setValue(recipe)
                .addOnSuccessListener {
                    Toast.makeText(this, "Berhasil disimpan ke ResepKu!", Toast.LENGTH_SHORT).show()
                    binding.btnFavorite.setImageResource(android.R.drawable.star_big_on) // Ubah icon jadi nyala
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Gagal menyimpan", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun sendReview() {
        val reviewText = binding.etReview.text.toString()
        if (reviewText.isEmpty()) {
            Toast.makeText(this, "Tulis ulasan dulu!", Toast.LENGTH_SHORT).show()
            return
        }

        val user = FirebaseAuth.getInstance().currentUser
        val recipeId = currentRecipe?.id ?: return

        // Struktur: reviews -> [ID_RESEP] -> [ID_RANDOM] -> {text, user}
        val database = FirebaseDatabase.getInstance()
        val reviewRef = database.getReference("reviews").child(recipeId).push()

        val reviewData = mapOf(
            "userId" to (user?.uid ?: "anonymous"),
            "text" to reviewText,
            "timestamp" to System.currentTimeMillis()
        )

        reviewRef.setValue(reviewData)
            .addOnSuccessListener {
                Toast.makeText(this, "Ulasan terkirim!", Toast.LENGTH_SHORT).show()
                binding.etReview.text.clear()
            }
    }
}