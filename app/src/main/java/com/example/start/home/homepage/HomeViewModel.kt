package com.example.start.home.homepage

import androidx.lifecycle.*
import com.example.start.profile.repositories.UserRepository
import com.example.start.shared.data_classes.dtos.UserProfileDto
import kotlinx.coroutines.launch

class HomeViewModel(private val repo: UserRepository) : ViewModel() {

    private val _currentUser = MutableLiveData<UserProfileDto?>()
    val currentUser: LiveData<UserProfileDto?> = _currentUser

    private val _filteredUsers = MutableLiveData<List<UserProfileDto>>()
    val filteredUsers: LiveData<List<UserProfileDto>> = _filteredUsers

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    // Fetch current user and automatically fetch filtered users
    fun fetchCurrentUser() {
        viewModelScope.launch {
            try {
                val response = repo.getMe()
                if (response.isSuccessful) {
                    val user = response.body()
                    _currentUser.value = user

                    // Fetch filtered users automatically
                    user?.let { fetchFilteredUsers(it) }
                } else {
                    _error.value = "Error: ${response.code()}"
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    private fun fetchFilteredUsers(user: UserProfileDto) {
        viewModelScope.launch {
            try {
                val response = repo.getFilteredUsers(user.id, user.city, user.universityId)
                if (response.isSuccessful) {
                    _filteredUsers.value = response.body() ?: emptyList()
                } else {
                    _error.value = "Error fetching users: ${response.code()}"
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    // Call this after profile update
    fun refreshUserAfterProfileUpdate() {
        fetchCurrentUser()
    }
}


