package com.example.start.home.search

import android.util.Log
import androidx.lifecycle.*
import com.example.start.home.homepage.UserProfileDto1
import com.example.start.profile.repositories.UserRepository
import com.example.start.shared.data_classes.dtos.EventDto
import com.example.start.shared.data_classes.dtos.UserProfileDto
import com.example.start.shared.data_classes.dtos.UserQuerySearchRequestDto
import com.example.start.shared.data_classes.dtos.UserSearchRequestDto
import com.example.start.shared.data_classes.dtos.search.ProgramYearResponse
import com.example.start.shared.data_classes.dtos.search.SearchOption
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

    val activities = MutableLiveData<List<SearchOption>>()
    val universities = MutableLiveData<List<SearchOption>>()
    val faculties = MutableLiveData<List<SearchOption>>()
    val programs = MutableLiveData<List<SearchOption>>()
    val years = MutableLiveData<List<SearchOption>>()

    private val _searchEvents = MutableLiveData<List<EventDto>>()
    val searchEvents: LiveData<List<EventDto>> = _searchEvents

    var currentSearchText: String = ""

    fun fetchCurrentUser(shouldFetchOthers: Boolean = true) {
        viewModelScope.launch {
            try {
                val response = repo.getMe1()
                if (response.isSuccessful) {
                    val user = response.body()
                    _currentUser.value = user

                    if (shouldFetchOthers) {
                        user?.let { fetchUsersExceptMe(it.id!!) }
                    }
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
                    Log.d("SEARCH_DEBUG", "User: ${response.body()}")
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

//    fun loadInitialData() {
//        viewModelScope.launch {
//            try {
//                Log.d("ViewModel", "Započinjem učitavanje...")
//
//
//                val actRes = repo.getCategoryOptions(1)
//                if (actRes.isSuccessful) activities.value = actRes.body()
//
//                val uniRes = repo.getUniversities()
//                if (uniRes.isSuccessful) universities.value = uniRes.body()
//
//                Log.d("ViewModel", "Univerziteti odgovor: ${uniRes.body()}")
//            } catch (e: Exception) {
//                _error.value = "Greška pri učitavanju početnih podataka"
//            }
//        }
//    }

    fun loadInitialData() {
        viewModelScope.launch {
            try {
                val actRes = repo.getCategoryOptions(1)
                if (actRes.isSuccessful) activities.value = actRes.body()

                val uniRes = repo.getUniversities()
                if (uniRes.isSuccessful) universities.value = uniRes.body()

                // NOVO: Učitaj sve fakultete inicijalno
                loadAllFaculties()

            } catch (e: Exception) {
                _error.value = "Greška pri učitavanju početnih podataka"
            }
        }
    }


    fun loadFaculties(uniId: String) {
        viewModelScope.launch {
            val res = repo.getFaculties(uniId)
            if (res.isSuccessful) faculties.value = res.body()
        }
    }

    fun loadAllFaculties() {
        viewModelScope.launch {
            try {
                val res = repo.getAllFaculties()
                if (res.isSuccessful) {
                    faculties.value = res.body()
                } else {
                    _error.value = "Greška pri učitavanju svih fakulteta"
                }
            } catch (e: Exception) {
                _error.value = "Mrežna greška: ${e.message}"
            }
        }
    }

    fun loadPrograms(facId: String) {
        viewModelScope.launch {
            val res = repo.getPrograms(facId)
            if (res.isSuccessful) programs.value = res.body()
        }
    }

    fun loadYears(progId: String) {
        viewModelScope.launch {
            // Primer u Fragmentu/ViewModelu gde dobijaš podatke
            val response = repo.getYears(progId)
            if (response.isSuccessful) {
                val yearsAsOptions = response.body()?.map { year ->
                    SearchOption(
                        id = year.id,
                        name = year.code // Ovde mapiraš 'code' na 'name'
                    )
                } ?: emptyList()

                years.value = yearsAsOptions
            }
        }
    }

    fun fetchEvents() {
        viewModelScope.launch {
            try {
                val response = repo.getAllEvents()
                if (response.isSuccessful) {
                    _searchEvents.value = response.body() ?: emptyList()
                } else {
                    _error.value = "Greška pri učitavanju događaja: ${response.code()}"
                    Log.e("dogadjaji", response.toString())
                }
            } catch (e: Exception) {
                _error.value = "Mrežna greška: ${e.message}"
            }
        }
    }

    // todo
//    fun performEventSearch(city: String?, startDate: Long?, endDate: Long?) {
//        viewModelScope.launch {
//            try {
//                val startStr = startDate?.let { java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(it) }
//                val endStr = endDate?.let { java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(it) }
//
//                val response = repo.searchEvents(city, startStr, endStr)
//                if (response.isSuccessful) {
//                    _searchEvents.value = response.body().orEmpty()
//                }
//            } catch (e: Exception) {
//                _error.value = "Greška pri pretrazi događaja"
//            }
//        }
//    }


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
