package com.ghifarie.cookingmama

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ghifarie.cookingmama.AuthRepository
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {

    private val repository = AuthRepository()

    // LiveData untuk memantau status (Loading, Sukses, atau Error)
    private val _registerState = MutableLiveData<Result<String>>()
    val registerState: LiveData<Result<String>> = _registerState

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun register(fullName: String, username: String, email: String, pass: String) {
        _isLoading.value = true // Mulai loading

        viewModelScope.launch {
            val result = repository.registerUser(fullName, username, email, pass)
            _registerState.value = result // Kirim hasil ke Activity
            _isLoading.value = false // Stop loading
        }
    }
}