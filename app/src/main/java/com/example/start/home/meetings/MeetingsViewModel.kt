import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.meetings.MeetingListItemDto
import kotlinx.coroutines.launch

class MeetingsViewModel : ViewModel() {
    val meetings = MutableLiveData<List<MeetingListItemDto>>()
    val isLoading = MutableLiveData(false)

    fun fetchMeetings() {
        isLoading.value = true
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.getMyMeetings()
                if (response.isSuccessful) {
                    meetings.value = response.body().orEmpty()
                } else {
                    meetings.value = emptyList()
                }
            } catch (e: Exception) {
                meetings.value = emptyList()
            } finally {
                isLoading.value = false
            }
        }
    }
}