package com.ghifarie.cookingmama

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.ghifarie.cookingmama.databinding.ActivityAddEditRecipeBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class AddEditRecipeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditRecipeBinding
    private lateinit var dbRef: DatabaseReference

    private var recipeId: String? = null // Null = Tambah, Ada isi = Edit
    private var selectedUri: Uri? = null // Untuk simpan gambar baru yg dipilih dari galeri
    private var oldImageUrl: String = "" // Untuk simpan URL gambar lama (saat mode edit)

    // Launcher untuk ambil gambar dari galeri
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedUri = it
            // Tampilkan preview gambar di ImageView (Pastikan di XML ada ImageView dengan id ivRecipeImage)
            binding.ivRecipeImage.setImageURI(it)
            Toast.makeText(this, "Gambar dipilih!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditRecipeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup Firebase
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId == null) {
            Toast.makeText(this, "Silakan Login Terlebih Dahulu", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        dbRef = FirebaseDatabase.getInstance().getReference("users").child(userId).child("my_recipes")

        // Cek apakah ini Mode Edit?
        if (intent.hasExtra("EXTRA_DATA")) {
            val recipe = intent.getParcelableExtra<UserRecipe>("EXTRA_DATA")
            if (recipe != null) {
                recipeId = recipe.id

                // Isi form dengan data lama
                binding.etName.setText(recipe.name)
                binding.etDescription.setText(recipe.description)
                binding.etPortions.setText(recipe.portions)
                binding.etTime.setText(recipe.cookingTime)
                binding.etIngredients.setText(recipe.ingredients)
                binding.etInstructions.setText(recipe.instructions)

                // Simpan URL lama biar tidak hilang kalau user cuma edit teks
                oldImageUrl = recipe.imageUrl

                // TODO: Jika kamu punya library gambar (Glide/Picasso), bisa load gambar lama ke ImageView disini

                binding.btnSaveRecipe.text = "Update Resep"
            }
        }

        // Event Klik: Pilih Gambar (Misal user klik tombol atau klik area gambar)
        // Pastikan kamu punya tombol atau view untuk trigger ini di XML
        binding.btnUploadImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // Event Klik: Simpan
        binding.btnSaveRecipe.setOnClickListener {
            validateAndSave()
        }
    }

    private fun validateAndSave() {
        val name = binding.etName.text.toString().trim()
        val ingredients = binding.etIngredients.text.toString().trim()

        if (name.isEmpty() || ingredients.isEmpty()) {
            Toast.makeText(this, "Nama dan Bahan wajib diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        // Tampilkan loading agar user tidak klik 2 kali
        Toast.makeText(this, "Sedang memproses...", Toast.LENGTH_SHORT).show()

        // LOGIKA PENTING:
        if (selectedUri != null) {
            // A. User pilih gambar baru -> Upload dulu -> Baru simpan ke Firebase
            uploadToCloudinary(selectedUri!!) { newUrl ->
                saveToFirebase(newUrl)
            }
        } else {
            // B. User tidak pilih gambar baru -> Pakai URL lama (atau kosong) -> Langsung simpan
            saveToFirebase(oldImageUrl)
        }
    }

    // Fungsi Upload ke Cloudinary
    private fun uploadToCloudinary(uri: Uri, onSuccess: (String) -> Unit) {
        MediaManager.get().upload(uri)
            .unsigned("ResepImage")
            .callback(object : UploadCallback {
                override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                    val url = resultData["secure_url"].toString()
                    onSuccess(url) // Panggil fungsi simpan firebase dengan URL baru
                }
                override fun onError(requestId: String, error: ErrorInfo) {
                    Toast.makeText(applicationContext, "Gagal Upload Gambar: ${error.description}", Toast.LENGTH_SHORT).show()
                }
                override fun onStart(requestId: String) {}
                override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}
                override fun onReschedule(requestId: String, error: ErrorInfo) {}
            })
            .dispatch()
    }

    // Fungsi Simpan ke Firebase Realtime Database
    private fun saveToFirebase(finalImageUrl: String) {
        val name = binding.etName.text.toString().trim()
        val desc = binding.etDescription.text.toString().trim()
        val portion = binding.etPortions.text.toString().trim()
        val time = binding.etTime.text.toString().trim()
        val ingredients = binding.etIngredients.text.toString().trim()
        val instructions = binding.etInstructions.text.toString().trim()

        // Tentukan ID (Pakai yang lama jika Edit, Buat baru jika Tambah)
        val id = recipeId ?: dbRef.push().key ?: return

        val recipe = UserRecipe(
            id = id,
            name = name,
            description = desc,
            portions = portion,
            cookingTime = time,
            ingredients = ingredients,
            instructions = instructions,
            imageUrl = finalImageUrl // Masukkan URL gambar (baru/lama)
        )

        dbRef.child(id).setValue(recipe)
            .addOnSuccessListener {
                Toast.makeText(this, "Resep Berhasil Disimpan!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal menyimpan: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
}