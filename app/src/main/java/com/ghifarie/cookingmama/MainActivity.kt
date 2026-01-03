package com.ghifarie.cookingmama

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.ghifarie.cookingmama.databinding.ActivityMainBinding
import com.cloudinary.android.MediaManager
import java.util.HashMap

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // --- 1. SETUP CLOUDINARY (Hanya sekali di sini) ---
        initCloudinary()

        // --- 2. SETUP NAVIGASI ---

        // Tampilkan HomeFragment saat aplikasi pertama dibuka
        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }

        // Atur Navigasi Bawah
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when(item.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeFragment())
                    true
                }
                R.id.nav_market -> { // ID baru untuk menu Maps
                    loadFragment(MarketFragment())
                    true
                }
                R.id.nav_resepku -> {
                    loadFragment(ResepKuFragment())
                    true
                }
                R.id.nav_profile -> {
                    loadFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

    // Fungsi inisialisasi Cloudinary agar rapi
    private fun initCloudinary() {
        val config = HashMap<String, String>()
        config["cloud_name"] = "dq2patfsd" // Cloud name kamu
        config["secure"] = "true"

        try {
            MediaManager.init(this, config)
        } catch (e: Exception) {
            // Aman: MediaManager sudah diinisialisasi sebelumnya
        }
    }

    // Fungsi sakti untuk menukar Fragment
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}