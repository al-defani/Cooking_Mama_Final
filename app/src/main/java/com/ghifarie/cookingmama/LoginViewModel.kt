package com.ghifarie.cookingmama

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ghifarie.cookingmama.AuthRepository
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val repository = AuthRepository()

    // LiveData untuk hasil Login (Sukses/Gagal)
    private val _loginState = MutableLiveData<Result<String>>()
    val loginState: LiveData<Result<String>> = _loginState

    // LiveData untuk Loading
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun login(email: String, pass: String) {
        _isLoading.value = true

        viewModelScope.launch {
            // Memanggil fungsi loginUser yang ada di AuthRepository
            // Pastikan Anda sudah menambahkan fungsi loginUser di Repository (lihat catatan di bawah)
            val result = repository.loginUser(email, pass)
            _loginState.value = result
            _isLoading.value = false
        }
    }
}