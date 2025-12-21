package com.ghifarie.cookingmama

import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await // Import ini yang memperbaiki error merah pada .await()

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance() // Ini memperbaiki error 'FirebaseFirestore'

    // Fungsi untuk Register + Simpan Data
    suspend fun registerUser(fullName: String, username: String, email: String, pass: String): Result<String> {
        return try {
            // 1. Buat user di Firebase Authentication
            val authResult = auth.createUserWithEmailAndPassword(email, pass).await()
            val userId = authResult.user?.uid ?: throw Exception("Gagal mendapatkan User ID")

            // 2. Siapkan data untuk disimpan
            // Pastikan Anda sudah membuat data class User (lihat langkah sebelumnya)
            val newUser = User(
                id = userId,
                fullName = fullName,
                username = username,
                email = email
            )

            // 3. Simpan ke Firestore
            db.collection("users").document(userId).set(newUser).await()

            Result.success("Registrasi Berhasil")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Fungsi Login (Tambahan jika diperlukan nanti)
    suspend fun loginUser(email: String, pass: String): Result<String> {
        return try {
            auth.signInWithEmailAndPassword(email, pass).await()
            Result.success("Login Berhasil")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}