package com.ghifarie.cookingmama

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ghifarie.cookingmama.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Init Firebase Auth
        auth = FirebaseAuth.getInstance()

        // 1. Tombol Login
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmailLogin.text.toString().trim()
            val password = binding.etPasswordLogin.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email dan Password wajib diisi", Toast.LENGTH_SHORT).show()
            } else {
                loginWithFirebase(email, password)
            }
        }

        // 2. Link ke Register
        binding.tvRegisterNow.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
            finish()
        }

        // 3. Link Lupa Password (FITUR BARU)
        binding.tvForgotPassword.setOnClickListener {
            val email = binding.etEmailLogin.text.toString().trim()

            if (email.isEmpty()) {
                binding.etEmailLogin.error = "Masukkan email Anda di sini dulu!"
                binding.etEmailLogin.requestFocus()
                Toast.makeText(this, "Mohon isi email untuk reset password", Toast.LENGTH_SHORT).show()
            } else {
                resetPassword(email)
            }
        }
    }

    // --- Fungsi Login ---
    private fun loginWithFirebase(email: String, password: String) {
        binding.btnLogin.isEnabled = false
        binding.btnLogin.text = "Loading..."

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { authResult ->
                val user = authResult.user
                val name = user?.displayName ?: "Koki"

                Toast.makeText(this, "Login Berhasil, Halo $name!", Toast.LENGTH_SHORT).show()

                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { exception ->
                binding.btnLogin.isEnabled = true
                binding.btnLogin.text = "Login"
                Toast.makeText(this, "Gagal: ${exception.message}", Toast.LENGTH_LONG).show()
            }
    }

    // --- Fungsi Reset Password (BARU) ---
    private fun resetPassword(email: String) {
        // Tampilkan loading kecil (opsional) atau Toast
        Toast.makeText(this, "Mengirim link reset...", Toast.LENGTH_SHORT).show()

        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener {
                // Jika sukses terkirim
                Toast.makeText(this, "Link reset password telah dikirim ke email $email", Toast.LENGTH_LONG).show()
            }
            .addOnFailureListener { e ->
                // Jika gagal (misal email tidak terdaftar atau format salah)
                Toast.makeText(this, "Gagal kirim link: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}