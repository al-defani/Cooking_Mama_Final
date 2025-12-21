package com.ghifarie.cookingmama

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class UserRecipe(
    var id: String = "",
    var name: String = "",
    var description: String = "",
    var portions: String = "",
    var cookingTime: String = "",
    var ingredients: String = "", // Kita simpan sebagai teks panjang (dipisah baris baru)
    var instructions: String = "", // Kita simpan sebagai teks panjang
    val imageUrl: String = "", // Ini nanti diisi URL dari Cloudinary
    var rating: String = "5.0" // Default rating
) : Parcelable