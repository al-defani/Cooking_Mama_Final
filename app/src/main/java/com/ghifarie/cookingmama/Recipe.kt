package com.ghifarie.cookingmama

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class RecipeResponse(
    @SerializedName("meals")
    val meals: List<Recipe>?
) : Parcelable

@Parcelize
data class Recipe(
    @SerializedName("idMeal")
    val id: String = "",

    @SerializedName("strMeal")
    val name: String = "",

    @SerializedName("strCategory")
    val category: String = "",

    @SerializedName("strArea")
    val area: String = "",

    @SerializedName("strInstructions")
    val instructions: String = "",

    @SerializedName("strMealThumb")
    val imageUrl: String = "",

    var rating: String = "4.5"
) : Parcelable