package com.ghifarie.cookingmama

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.ghifarie.cookingmama.databinding.ActivityDetailRecipeBinding // Reuse layout detail yang lama
// Atau buat layout baru jika ingin tombol Edit/Hapus terlihat jelas
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class DetailUserRecipeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailRecipeBinding // Kita pakai layout detail yang sudah ada
    private var currentRecipe: UserRecipe? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailRecipeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        currentRecipe = intent.getParcelableExtra("EXTRA_DATA")

        // Tampilkan Data
        currentRecipe?.let {
            binding.tvDetailName.text = it.name
            binding.tvInstructions.text = it.instructions
            // Tampilkan Bahan (karena di model UserRecipe bahan itu String panjang, bukan terpisah)
            // Anda mungkin butuh TextView tambahan di layout untuk menaruh 'it.ingredients'
        }

        // LOGIC KHUSUS: Ubah fungsi tombol Favorite menjadi tombol Edit/Hapus
        // Karena ini resep sendiri, kita ubah icon Love jadi icon "Sampah" (Hapus)
        binding.btnFavorite.setImageResource(android.R.drawable.ic_menu_delete)
        binding.btnFavorite.setOnClickListener {
            confirmDelete()
        }

        // Tombol Share kita ubah jadi tombol Edit
        binding.btnShare.setImageResource(android.R.drawable.ic_menu_edit)
        binding.btnShare.setOnClickListener {
            val intent = Intent(this, AddEditRecipeActivity::class.java)
            intent.putExtra("EXTRA_DATA", currentRecipe)
            startActivity(intent)
            finish() // Tutup detail agar nanti pas balik datanya terefresh
        }
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle("Hapus Resep")
            .setMessage("Yakin ingin menghapus resep ini?")
            .setPositiveButton("Hapus") { _, _ ->
                deleteRecipe()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteRecipe() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        val recipeId = currentRecipe?.id
        if (userId != null && recipeId != null) {
            FirebaseDatabase.getInstance().getReference("users")
                .child(userId).child("my_recipes").child(recipeId)
                .removeValue()
                .addOnSuccessListener {
                    Toast.makeText(this, "Resep dihapus", Toast.LENGTH_SHORT).show()
                    finish()
                }
        }
    }
}