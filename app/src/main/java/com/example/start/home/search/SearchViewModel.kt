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
import kotlinx.coroutines.withContext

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


    private var allEventsList: List<EventDto> = emptyList()

    // LIVE DATA ZA PRIKAZ - Ovo posmatra Fragment
    private val _searchEvents = MutableLiveData<List<EventDto>>()
    val searchEvents: LiveData<List<EventDto>> = _searchEvents

    private var currentQuery: String? = ""
    private var currentCity: String? = null
    private var currentStartDate: Long? = null
    private var currentEndDate: Long? = null

    private val _availableCities = MutableLiveData<List<String>>()
    val availableCities: LiveData<List<String>> = _availableCities

    // Čuvamo poziciju selektovanog grada
    var selectedCityPosition: Int = 0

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

//    private fun fetchUsersExceptMe(userId: String) {
//        viewModelScope.launch {
//            try {
//                val response = repo.getUsersExceptMe(userId)
//                if (response.isSuccessful) {
//                    _otherUsers.value = response.body() ?: emptyList()
//                } else {
//                    _error.value = "Error fetching users: ${response.code()}"
//                }
//            } catch (e: Exception) {
//                _error.value = e.message
//            }
//        }
//    }
    private fun fetchUsersExceptMe(userId: String) {
        viewModelScope.launch {
            try {
                val response = repo.getUsersExceptMe(userId)
                if (response.isSuccessful) {
                    val allUsers = response.body() ?: emptyList()

                    // FILTRIRANJE: Izbacujemo one sa null imenom ili prezimenom
                    val validUsers = allUsers.filter {
                        !it.firstName.isNullOrBlank() && !it.lastName.isNullOrBlank()
                    }

                    _otherUsers.value = validUsers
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

//    fun fetchEvents() {
//        viewModelScope.launch {
//            try {
//                val response = repo.getAllEvents()
//                if (response.isSuccessful) {
//                    val events = response.body() ?: emptyList()
//                    allEventsList = events // Ažuriramo master listu
//                    _searchEvents.value = events // Šaljemo sve na UI
//                } else {
//                    _error.value = "Greška pri učitavanju događaja: ${response.code()}"
//                }
//            } catch (e: Exception) {
//                _error.value = "Mrežna greška: ${e.message}"
//            }
//        }
//    }
    fun fetchEvents() {
        viewModelScope.launch {
        try {
            val response = repo.getAllEvents()
            if (response.isSuccessful) {
                allEventsList = response.body() ?: emptyList()

                // Izvuci jedinstvene gradove iz MASTER liste
                extractCities(allEventsList)

                // Primeni filtere (ako ih ima od ranije)
                performLocalEventSearch(currentQuery, currentCity, currentStartDate, currentEndDate)
            }
        } catch (e: Exception) { /* error */ }
        }
    }

    private fun extractCities(events: List<EventDto>) {
        val cities = mutableSetOf<String>()
        cities.add("Izaberi grad")
        events.forEach { event ->
            val city = event.location?.split(",")?.getOrNull(1)?.trim()
            if (!city.isNullOrEmpty()) cities.add(cyrillicToLatin(city))
        }
        _availableCities.value = cities.toList()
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

//    fun performLocalEventSearch(query: String?, city: String?, startDate: Long?, endDate: Long?) {
//        // Koristimo Default dispatcher za filtriranje (Background thread)
//        // tako da UI thread ostane slobodan za animacije i klikove
//        viewModelScope.launch(kotlinx.coroutines.Dispatchers.Default) {
//            val filtered = allEventsList.filter { event ->
//                // Tekstualna pretraga
//                val matchesQuery = query.isNullOrBlank() ||
//                        event.title.contains(query, ignoreCase = true)
//
//                // Grad
//                val rawCityFromEvent = event.location?.split(",")?.getOrNull(1)?.trim() ?: ""
//                val cityInLatin = cyrillicToLatin(rawCityFromEvent)
//                val matchesCity = city == null || city == "Izaberi grad" ||
//                        cityInLatin.equals(city, ignoreCase = true)
//
//                // Datum
//                val eventTimestamp = parseIsoToMillis(event.startTime)
//                val matchesStart = startDate == null || eventTimestamp >= startDate
//                val matchesEnd = endDate == null || eventTimestamp <= (endDate + 86400000L)
//
//                matchesQuery && matchesCity && matchesStart && matchesEnd
//            }
//
//            // Vraćamo rezultat na Main Thread da bismo ažurirali LiveData
//            withContext(kotlinx.coroutines.Dispatchers.Main) {
//                _searchEvents.value = filtered
//            }
//        }
//    }

    fun performLocalEventSearch(query: String?, city: String?, startDate: Long?, endDate: Long?) {
        // Sačuvaj trenutno stanje u ViewModelu
        this.currentQuery = query
        this.currentCity = city
        this.currentStartDate = startDate
        this.currentEndDate = endDate

        viewModelScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            val filtered = allEventsList.filter { event ->
                val matchesQuery = query.isNullOrBlank() || event.title.contains(query, ignoreCase = true)

                val rawCityFromEvent = event.location?.split(",")?.getOrNull(1)?.trim() ?: ""
                val cityInLatin = cyrillicToLatin(rawCityFromEvent)
                val matchesCity = city == null || city == "Izaberi grad" || cityInLatin.equals(city, ignoreCase = true)

                val eventTimestamp = parseIsoToMillis(event.startTime)
                val matchesStart = startDate == null || eventTimestamp >= startDate
                val matchesEnd = endDate == null || eventTimestamp <= (endDate + 86400000L)

                matchesQuery && matchesCity && matchesStart && matchesEnd
            }

            withContext(kotlinx.coroutines.Dispatchers.Main) {
                _searchEvents.value = filtered
            }
        }
    }

    // Getter za grad kako bi fragment mogao da ga povuče
    fun getCurrentCity(): String? = currentCity

    // Pomoćna funkcija za datum
    private fun parseIsoToMillis(isoString: String?): Long {
        if (isoString == null) return 0L
        return try {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US)
            sdf.parse(isoString)?.time ?: 0L
        } catch (e: Exception) { 0L }
    }

    // Tvoja funkcija za konverziju (prekopirana ovde da bi ViewModel bio nezavisan)
    private fun cyrillicToLatin(input: String): String {
        val cyrillic = charArrayOf('а','б','в','г','д','ђ','е','ж','з','и','ј','к','л','љ','м','н','њ','о','п','р','с','т','ћ','у','ф','х','ц','č','џ','ш','А','Б','В','Г','Д','Ђ','Е','Ž','З','И','Ј','К','Л','Љ','М','Н','Њ','О','П','Р','С','T','Ć','У','Ф','Х','Ц','Č','Џ','Š')
        val latin = arrayOf("a","b","v","g","d","đ","e","ž","z","i","j","k","l","lj","m","n","nj","o","p","r","s","t","ć","u","f","h","c","č","dž","š","A","B","V","G","D","Đ","E","Ž","Z","I","J","K","L","Lj","M","N","Nj","O","P","R","S","T","Ć","U","F","H","C","Č","Dž","Š")
        var output = input
        for (i in cyrillic.indices) output = output.replace(cyrillic[i].toString(), latin[i])
        return output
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
