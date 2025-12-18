package com.example.start.home.search

import androidx.lifecycle.*
import com.example.start.profile.repositories.UserRepository
import com.example.start.shared.data_classes.dtos.UserProfileDto
import kotlinx.coroutines.launch

class SearchViewModel(private val repo: UserRepository) : ViewModel() {

    private val _currentUser = MutableLiveData<UserProfileDto?>()
    val currentUser: LiveData<UserProfileDto?> = _currentUser

    private val _otherUsers = MutableLiveData<List<UserProfileDto>>()
    val otherUsers: LiveData<List<UserProfileDto>> = _otherUsers

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun fetchCurrentUser() {
        viewModelScope.launch {
            try {
                val response = repo.getMe()
                if (response.isSuccessful) {
                    val user = response.body()
                    _currentUser.value = user

                    // fetch users excluding me
                    user?.let { fetchUsersExceptMe(it.id) }
                } else {
                    _error.value = "Error: ${response.code()}"
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    private fun fetchUsersExceptMe(userId: String) {
        viewModelScope.launch {
            try {
                val response = repo.getUsersExceptMe(userId)
                if (response.isSuccessful) {
                    _otherUsers.value = response.body() ?: emptyList()
                } else {
                    _error.value = "Error fetching users: ${response.code()}"
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun refreshAfterProfileUpdate() {
        fetchCurrentUser()
    }
}

class SearchViewModelFactory(private val repo: UserRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SearchViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SearchViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
