package com.ghifarie.cookingmama

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.MotionEvent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ghifarie.cookingmama.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth

    private var isPasswordVisible = false // STATUS PASSWORD

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // =============================
        // 👁️ TOGGLE SHOW / HIDE PASSWORD
        // =============================
        binding.etPasswordLogin.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                val drawableEnd = 2
                val drawable = binding.etPasswordLogin.compoundDrawables[drawableEnd]

                if (drawable != null &&
                    event.rawX >= (binding.etPasswordLogin.right - drawable.bounds.width())
                ) {
                    togglePassword()
                    return@setOnTouchListener true
                }
            }
            false
        }

        // =============================
        // TOMBOL LOGIN
        // =============================
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmailLogin.text.toString().trim()
            val password = binding.etPasswordLogin.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email dan Password wajib diisi", Toast.LENGTH_SHORT).show()
            } else {
                loginWithFirebase(email, password)
            }
        }

        // =============================
        // KE REGISTER
        // =============================
        binding.tvRegisterNow.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
            finish()
        }

        // =============================
        // LUPA PASSWORD
        // =============================
        binding.tvForgotPassword.setOnClickListener {
            val email = binding.etEmailLogin.text.toString().trim()
            if (email.isEmpty()) {
                binding.etEmailLogin.error = "Masukkan email dulu"
            } else {
                resetPassword(email)
            }
        }
    }

    // 👁️ LOGIKA TOGGLE PASSWORD
    private fun togglePassword() {
        if (isPasswordVisible) {
            binding.etPasswordLogin.inputType =
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            binding.etPasswordLogin.setCompoundDrawablesWithIntrinsicBounds(
                0, 0, R.drawable.ic_eye_closed, 0
            )
        } else {
            binding.etPasswordLogin.inputType =
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            binding.etPasswordLogin.setCompoundDrawablesWithIntrinsicBounds(
                0, 0, R.drawable.ic_eye_open, 0
            )
        }

        binding.etPasswordLogin.setSelection(binding.etPasswordLogin.text.length)
        isPasswordVisible = !isPasswordVisible
    }

    // =============================
    // LOGIN FIREBASE
    // =============================
    private fun loginWithFirebase(email: String, password: String) {
        binding.btnLogin.isEnabled = false
        binding.btnLogin.text = "Loading..."

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
            .addOnFailureListener {
                binding.btnLogin.isEnabled = true
                binding.btnLogin.text = "Login"
                Toast.makeText(this, it.message, Toast.LENGTH_LONG).show()
            }
    }

    // =============================
    // RESET PASSWORD
    // =============================
    private fun resetPassword(email: String) {
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener {
                Toast.makeText(this, "Link reset dikirim ke email", Toast.LENGTH_LONG).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, it.message, Toast.LENGTH_LONG).show()
            }
    }
}
