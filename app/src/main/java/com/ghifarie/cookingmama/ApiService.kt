package com.ghifarie.cookingmama

import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    // Mengambil daftar resep berdasarkan pencarian (misal: "Chicken", "Beef")
    // Jika kosong, biasanya API ini minta 1 huruf. Kita set default search nanti.
    @GET("search.php")
    fun searchRecipes(@Query("s") query: String): Call<RecipeResponse>
}

// Singleton untuk konfigurasi Retrofit
object ApiConfig {
    private const val BASE_URL = "https://www.themealdb.com/api/json/v1/1/"

    fun getApiService(): ApiService {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return retrofit.create(ApiService::class.java)
    }
}