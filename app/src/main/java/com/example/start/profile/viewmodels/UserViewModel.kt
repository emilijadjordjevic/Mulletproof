package com.example.start.profile.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.start.shared.Resource
import com.example.start.profile.repositories.UserRepository
import com.example.start.shared.data_classes.dtos.StudyProgramDto
import com.example.start.shared.data_classes.dtos.StudyYearDto
import com.example.start.shared.data_classes.dtos.UpdateUserProfileDto
import com.example.start.shared.data_classes.dtos.UserProfileDto
import com.example.start.shared.data_classes.enums.Gender
import com.example.start.shared.data_classes.responses.ApiResponse
import com.example.start.shared.data_classes.responses.UploadPictureResponse
import kotlinx.coroutines.launch
import retrofit2.Response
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
        safeCall(
            call = { repository.getMe() },
            onSuccess = { _userProfile.postValue(Resource.Success(it)) },
            onError = { _userProfile.postValue(Resource.Error(it)) }
        )
    }

    fun loadStudyPrograms(facultyId: String) = viewModelScope.launch {
        _programs.postValue(Resource.Loading)
        safeCall(
            call = { repository.getStudyPrograms(facultyId) },
            onSuccess = { _programs.postValue(Resource.Success(it)) },
            onError = { _programs.postValue(Resource.Error(it)) }
        )
    }

    fun loadStudyYears(programId: String) = viewModelScope.launch {
        _years.postValue(Resource.Loading)
        safeCall(
            call = { repository.getStudyYears(programId) },
            onSuccess = { _years.postValue(Resource.Success(it)) },
            onError = { _years.postValue(Resource.Error(it)) }
        )
    }

    fun updateGender(userId: String, gender: Gender) = viewModelScope.launch {
        _updateResult.postValue(Resource.Loading)
        safeCallMessage(
            call = { repository.updateGender(userId, gender) },
            successFallback = "Gender updated successfully"
        )
    }

    fun updateMyProfile(dto: UpdateUserProfileDto) = viewModelScope.launch {
        _updateResult.postValue(Resource.Loading)
        safeCallMessage(
            call = { repository.updateMyProfile(dto) },
            successFallback = "Profile updated successfully"
        )
    }

    fun uploadPicture(userId: String, imageFile: File) = viewModelScope.launch {
        _updateResult.postValue(Resource.Loading)
        safeCallMessage(
            call = { repository.uploadPicture(userId, imageFile) },
            successFallback = "Picture uploaded successfully"
        )
    }

    private suspend fun <T> safeCall(
        call: suspend () -> Response<T>,
        onSuccess: (T) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val res = call()
            val body = res.body()
            if (res.isSuccessful && body != null) onSuccess(body)
            else onError("Error: ${res.code()} - ${res.message()}")
        } catch (e: Exception) {
            onError("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    private suspend fun <T> safeCallMessage(
        call: suspend () -> Response<T>,
        successFallback: String
    ) {
        try {
            val res = call()
            if (res.isSuccessful) {
                val msg = when (val body = res.body()) {
                    is ApiResponse -> body.message
                    is UploadPictureResponse -> body.message
                    else -> null
                }
                _updateResult.postValue(Resource.Success(msg ?: successFallback))
                getMe()
            } else {
                _updateResult.postValue(Resource.Error("Error: ${res.code()} - ${res.message()}"))
            }
        } catch (e: Exception) {
            _updateResult.postValue(Resource.Error("Network error: ${e.localizedMessage ?: e.message}"))
        }
    }
}