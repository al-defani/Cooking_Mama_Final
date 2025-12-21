package com.ghifarie.cookingmama

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.ghifarie.cookingmama.databinding.ActivityEditProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private val auth = FirebaseAuth.getInstance()

    // ==========================================
    // KONFIGURASI CLOUDINARY
    // ==========================================
    private val CLOUD_NAME = "dq2patfsd" // Contoh: "dxyz123"
    private val UPLOAD_PRESET = "ProfileCookingMama"  // Contoh: "cooking_mama_preset"

    // Variabel gambar
    private var imageUri: Uri? = null

    // Launcher Galeri
    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            imageUri = uri
            binding.ivEditProfilePhoto.setImageURI(uri) // Preview gambar
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Inisialisasi Cloudinary (Cek agar tidak init 2 kali)
        initCloudinary()

        binding.toolbarEditProfile.setNavigationOnClickListener { onBackPressed() }

        // Load Data Awal
        loadCurrentData()

        // 2. Klik Foto -> Buka Galeri
        binding.ivEditProfilePhoto.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        // 3. Tombol Simpan
        binding.btnSaveProfile.setOnClickListener {
            val name = binding.etEditName.text.toString().trim()
            if (name.isEmpty()) {
                binding.etEditName.error = "Nama wajib diisi"
                return@setOnClickListener
            }

            // Proses Simpan
            saveData(name)
        }
    }

    private fun initCloudinary() {
        // Cloudinary hanya boleh di-init sekali dalam lifecycle aplikasi.
        // Kita pakai try-catch agar tidak crash jika activity dibuka ulang.
        try {
            val config = HashMap<String, String>()
            config["cloud_name"] = CLOUD_NAME
            MediaManager.init(this, config)
        } catch (e: Exception) {
            // Sudah ter-init sebelumnya, abaikan saja
        }
    }

    private fun loadCurrentData() {
        val user = auth.currentUser
        val sharedPref = getSharedPreferences("UserProfile", Context.MODE_PRIVATE)

        if (user != null) {
            binding.etEditName.setText(user.displayName)
            binding.etEditEmail.setText(user.email)

            if (user.photoUrl != null) {
                Glide.with(this).load(user.photoUrl).circleCrop().into(binding.ivEditProfilePhoto)
            }

            binding.etEditID.setText(sharedPref.getString("KEY_ID", ""))
            binding.etEditBio.setText(sharedPref.getString("KEY_BIO", ""))
        }
    }

    private fun saveData(name: String) {
        showLoading(true)

        if (imageUri != null) {
            // SKENARIO A: User ganti foto -> Upload ke Cloudinary dulu
            uploadToCloudinary(imageUri!!, name)
        } else {
            // SKENARIO B: User tidak ganti foto -> Langsung simpan data teks
            updateFirebaseProfile(name, null)
        }
    }

    // --- Fungsi Upload Cloudinary ---
    private fun uploadToCloudinary(uri: Uri, name: String) {
        MediaManager.get().upload(uri)
            .unsigned(UPLOAD_PRESET) // Wajib preset "Unsigned"
            .callback(object : UploadCallback {
                override fun onStart(requestId: String) {
                    // Upload dimulai
                }

                override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {
                    // Bisa update progress bar disini jika mau
                }

                override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                    // BERHASIL! Ambil URL gambar
                    val secureUrl = resultData["secure_url"].toString()

                    // Lanjut update profil Firebase dengan URL baru ini
                    updateFirebaseProfile(name, Uri.parse(secureUrl))
                }

                override fun onError(requestId: String, errorInfo: ErrorInfo) {
                    runOnUiThread {
                        showLoading(false)
                        Toast.makeText(this@EditProfileActivity, "Gagal Upload: ${errorInfo.description}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onReschedule(requestId: String, errorInfo: ErrorInfo) {
                    // Jika jaringan putus dan dicoba lagi nanti
                }
            })
            .dispatch()
    }

    // --- Fungsi Simpan ke Firebase & SharedPreferences ---
    private fun updateFirebaseProfile(name: String, photoUri: Uri?) {
        val user = auth.currentUser
        val newID = binding.etEditID.text.toString().trim()
        val newBio = binding.etEditBio.text.toString().trim()

        val profileUpdates = UserProfileChangeRequest.Builder()
            .setDisplayName(name)

        // Jika ada URL foto baru dari Cloudinary, pasang disini
        if (photoUri != null) {
            profileUpdates.setPhotoUri(photoUri)
        }

        user?.updateProfile(profileUpdates.build())
            ?.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Simpan ID & Bio ke Memory HP (SharedPref)
                    val sharedPref = getSharedPreferences("UserProfile", Context.MODE_PRIVATE)
                    val editor = sharedPref.edit()
                    editor.putString("KEY_ID", newID)
                    editor.putString("KEY_BIO", newBio)
                    editor.apply()

                    // Sukses Selesai
                    runOnUiThread {
                        showLoading(false)
                        Toast.makeText(this, "Profil Berhasil Diupdate!", Toast.LENGTH_SHORT).show()
                        finish() // Tutup activity
                    }
                } else {
                    runOnUiThread {
                        showLoading(false)
                        Toast.makeText(this, "Gagal update profil Firebase", Toast.LENGTH_SHORT).show()
                    }
                }
            }
    }

    private fun showLoading(isLoading: Boolean) {
        // Karena Cloudinary callback berjalan di background thread,
        // kita pastikan update UI berjalan di Main Thread
        runOnUiThread {
            if (isLoading) {
                binding.btnSaveProfile.text = "Mengupload..."
                binding.btnSaveProfile.isEnabled = false
            } else {
                binding.btnSaveProfile.text = "Simpan"
                binding.btnSaveProfile.isEnabled = true
            }
        }
    }
}