package com.example.start.home.settings

import androidx.lifecycle.*
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.UserProfileDto
import kotlinx.coroutines.launch

class UserProfileViewModel : ViewModel() {

    private val _profile = MutableLiveData<UserProfileDto>()
    val profile: LiveData<UserProfileDto> = _profile

    fun loadProfile(forceRefresh: Boolean = false) {
        // Ako već imamo profil, ne šalji mrežni zahtev ponovo
        if (!forceRefresh && _profile.value != null) return
//        if (_profile.value != null) return

        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.getMe()
                if (response.isSuccessful) {
                    response.body()?.let {
                        _profile.postValue(it)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
