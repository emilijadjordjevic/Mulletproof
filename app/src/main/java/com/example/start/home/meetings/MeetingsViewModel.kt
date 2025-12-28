package com.example.start.home.meetings

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.Meeting
import kotlinx.coroutines.launch

class MeetingsViewModel : ViewModel() {
    val meetings = MutableLiveData<List<Meeting>>()
    val isLoading = MutableLiveData<Boolean>()

    fun fetchMeetings(userId: String) {
        isLoading.value = true
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.getMyMeetings()
                if (response.isSuccessful) {
                    meetings.value = response.body() ?: emptyList()
                }
            } catch (e: Exception) {
                // Handle error
            } finally {
                isLoading.value = false
            }
        }
    }
}