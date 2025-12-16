package com.example.start

import UserRepository
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.io.File

class UserViewModel(private val repository: UserRepository) : ViewModel() {

    private val _userProfile = MutableLiveData<Resource<UserProfileDto>>()
    val userProfile: LiveData<Resource<UserProfileDto>> = _userProfile

    private val _updateResult = MutableLiveData<Resource<String>>()
    val updateResult: LiveData<Resource<String>> = _updateResult

    private val _programs = MutableLiveData<Resource<List<StudyProgramDto>>>()
    val programs: LiveData<Resource<List<StudyProgramDto>>> = _programs

    private val _years = MutableLiveData<Resource<List<StudyYearDto>>>()
    val years: LiveData<Resource<List<StudyYearDto>>> = _years

    fun getMe() = viewModelScope.launch {
        _userProfile.postValue(Resource.Loading)
        try {
            val response = repository.getMe()
            val body = response.body()

            if (response.isSuccessful && body != null) {
                _userProfile.postValue(Resource.Success(body))
            } else {
                _userProfile.postValue(
                    Resource.Error("Error: ${response.code()} - ${response.message()}")
                )
            }
        } catch (e: Exception) {
            _userProfile.postValue(Resource.Error("Network error: ${e.localizedMessage ?: e.message}"))
        }
    }

    fun updateGender(userId: String, gender: Gender) = viewModelScope.launch {
        _updateResult.postValue(Resource.Loading)
        try {
            val response = repository.updateGender(userId, gender)
            val body = response.body()

            if (response.isSuccessful) {
                _updateResult.postValue(Resource.Success(body?.message ?: "Gender updated successfully"))
                getMe()
            } else {
                _updateResult.postValue(
                    Resource.Error("Error: ${response.code()} - ${response.message()}")
                )
            }
        } catch (e: Exception) {
            _updateResult.postValue(Resource.Error("Network error: ${e.localizedMessage ?: e.message}"))
        }
    }

    fun loadStudyPrograms(facultyId: String) = viewModelScope.launch {
        _programs.postValue(Resource.Loading)
        try {
            val res = repository.getStudyPrograms(facultyId)
            val body = res.body()
            if (res.isSuccessful && body != null) {
                _programs.postValue(Resource.Success(body))
            } else {
                _programs.postValue(Resource.Error("Programs error: ${res.code()} ${res.message()}"))
            }
        } catch (e: Exception) {
            _programs.postValue(Resource.Error("Programs network error: ${e.message}"))
        }
    }

    fun loadStudyYears(programId: String) = viewModelScope.launch {
        _years.postValue(Resource.Loading)
        try {
            val res = repository.getStudyYears(programId)
            val body = res.body()
            if (res.isSuccessful && body != null) {
                _years.postValue(Resource.Success(body))
            } else {
                _years.postValue(Resource.Error("Years error: ${res.code()} ${res.message()}"))
            }
        } catch (e: Exception) {
            _years.postValue(Resource.Error("Years network error: ${e.message}"))
        }
    }

    fun uploadPicture(userId: String, imageFile: File) = viewModelScope.launch {
        _updateResult.postValue(Resource.Loading)
        try {
            val response = repository.uploadPicture(userId, imageFile)
            val body = response.body()

            if (response.isSuccessful) {
                _updateResult.postValue(Resource.Success(body?.message ?: "Picture uploaded successfully"))
                getMe()
            } else {
                _updateResult.postValue(
                    Resource.Error("Error: ${response.code()} - ${response.message()}")
                )
            }
        } catch (e: Exception) {
            _updateResult.postValue(Resource.Error("Network error: ${e.localizedMessage ?: e.message}"))
        }
    }

    fun updateMyProfile(dto: UpdateUserProfileDto) = viewModelScope.launch {
        _updateResult.postValue(Resource.Loading)
        try {
            val res = repository.updateMyProfile(dto)
            val body = res.body()
            if (res.isSuccessful) {
                _updateResult.postValue(Resource.Success(body?.message ?: "Profile updated successfully"))
                getMe()
            } else {
                _updateResult.postValue(Resource.Error("Update error: ${res.code()} - ${res.message()}"))
            }
        } catch (e: Exception) {
            _updateResult.postValue(Resource.Error("Network error: ${e.localizedMessage ?: e.message}"))
        }
    }
}