package com.example.start.home.search

import androidx.lifecycle.*
import com.example.start.home.homepage.UserProfileDto1
import com.example.start.profile.repositories.UserRepository
import com.example.start.shared.data_classes.dtos.UserProfileDto
import com.example.start.shared.data_classes.dtos.UserQuerySearchRequestDto
import com.example.start.shared.data_classes.dtos.UserSearchRequestDto
import kotlinx.coroutines.launch

class SearchViewModel(private val repo: UserRepository) : ViewModel() {

    private val _currentUser = MutableLiveData<UserProfileDto1?>()
    val currentUser: LiveData<UserProfileDto1?> = _currentUser

    private val _otherUsers = MutableLiveData<List<UserProfileDto1>>()
    val otherUsers: LiveData<List<UserProfileDto1>> = _otherUsers

    private val _queryUsers = MutableLiveData<List<UserProfileDto>>(emptyList())
    val queryUsers: LiveData<List<UserProfileDto>> = _queryUsers
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun fetchCurrentUser() {
        viewModelScope.launch {
            try {
                val response = repo.getMe1()
                if (response.isSuccessful) {
                    val user = response.body()
                    _currentUser.value = user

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

    fun performSearch(currentUserId: String, filters: UserSearchRequestDto) {
        viewModelScope.launch {
            try {
                val response = repo.searchUsers(currentUserId, filters)
                if (response.isSuccessful) {
                    _otherUsers.value = response.body().orEmpty()
                } else _error.value = "Greška pri pretrazi: ${response.code()}"
            } catch (e: Exception) {
                _error.value = "Mrežna greška: ${e.message}"
            }
        }
    }

    fun performSearchByQuery(body: UserQuerySearchRequestDto) {
        viewModelScope.launch {
            try {
                val response = repo.searchUsersByQuery(body)
                if (response.isSuccessful) {
                    _queryUsers.value = response.body().orEmpty()
                } else _error.value = "Greška pri pretrazi: ${response.code()}"
            } catch (e: Exception) {
                _error.value = "Mrežna greška: ${e.message}"
            }
        }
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
