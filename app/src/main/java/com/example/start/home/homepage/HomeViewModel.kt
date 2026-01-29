package com.example.start.home.homepage

import android.util.Log
import androidx.lifecycle.*
import com.example.start.profile.repositories.UserRepository
import com.example.start.shared.data_classes.dtos.EventDto
import com.example.start.shared.data_classes.dtos.UserProfileDto
import kotlinx.coroutines.launch

class HomeViewModel(private val repo: UserRepository) : ViewModel() {
    private val _events = MutableLiveData<List<EventDto>>()
    val events: LiveData<List<EventDto>> = _events

    init {
        // Ovo se pokreće čim se ViewModel kreira

        fetchCurrentUser()

        fetchMyEvents()
    }
    private val _currentUser = MutableLiveData<UserProfileDto1?>()
    val currentUser: LiveData<UserProfileDto1?> = _currentUser

    private val _filteredUsers = MutableLiveData<List<UserProfileDto1>>()
    val filteredUsers: LiveData<List<UserProfileDto1>> = _filteredUsers

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    // Fetch current user and automatically fetch filtered users
    fun fetchCurrentUser() {
        viewModelScope.launch {
            try {
                val response = repo.getMe1()
                Log.d("greska", response.toString())
                if (response.isSuccessful) {
                    val user = response.body()
                    _currentUser.value = user
                    Log.d("greska", response.body().toString())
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

//    private fun fetchFilteredUsers(user: UserProfileDto1) {
//        viewModelScope.launch {
//            try {
//
//                val response = repo.getFilteredUsers(user.id!!, user.city, user.universityId)
//                Log.d("greska", response.body().toString())
//                if (response.isSuccessful) {
//                    _filteredUsers.value = response.body() ?: emptyList()
//                } else {
//                    _error.value = "Error fetching users: ${response.code()}"
//                }
//            } catch (e: Exception) {
//                _error.value = e.message
//            }
//        }
//    }
    private fun fetchFilteredUsers(user: UserProfileDto1) {
        viewModelScope.launch {
            try {
                val response = repo.getFilteredUsers(user.id!!, user.city, user.universityId)
                if (response.isSuccessful) {
                    val allUsers = response.body() ?: emptyList()

                    // FILTRIRANJE: Zadržavamo samo usere koji imaju i ime i prezime
                    val validUsers = allUsers.filter {
                        !it.firstName.isNullOrBlank() && !it.lastName.isNullOrBlank()
                    }

                    _filteredUsers.value = validUsers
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

//    fun fetchEvents() {
//        viewModelScope.launch {
//            try {
//                val response = repo.getAllEvents()
//                if (response.isSuccessful) {
//                    _events.value = response.body() ?: emptyList()
//                } else {
//                    _error.value = "Greška pri učitavanju događaja: ${response.code()}"
//                    Log.e("dogadjaji", response.toString())
//                }
//            } catch (e: Exception) {
//                _error.value = "Mrežna greška: ${e.message}"
//            }
//        }
//    }

    fun fetchMyEvents() {
        viewModelScope.launch {
            try {
                val response = repo.getMyEvents() // Pozivamo novu metodu
                if (response.isSuccessful) {
                    _events.value = response.body() ?: emptyList()
                } else {
                    _error.value = "Greška pri učitavanju mojih događaja: ${response.code()}"
                    Log.e("moji_dogadjaji", response.toString())
                }
            } catch (e: Exception) {
                _error.value = "Mrežna greška: ${e.message}"
            }
        }
    }
}


