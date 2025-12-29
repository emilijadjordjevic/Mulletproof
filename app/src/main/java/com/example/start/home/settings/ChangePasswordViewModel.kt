package com.example.start.home.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.ChangePasswordDto
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ChangePasswordViewModel : ViewModel() {

    private val _success = MutableStateFlow<Boolean?>(null)
    val success: StateFlow<Boolean?> = _success

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun changePassword(current: String, new: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.changeMyPassword(
                    ChangePasswordDto(
                        currentPassword = current,
                        newPassword = new
                    )
                )

                if (response.isSuccessful) {
                    _success.value = true
                } else {
                    _error.value = "Pogrešna trenutna lozinka"
                }
            } catch (e: Exception) {
                _error.value = "Greška na serveru"
            }
        }
    }
}