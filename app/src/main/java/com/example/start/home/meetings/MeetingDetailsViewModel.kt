import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.meetings.MeetingDetailsDto
import kotlinx.coroutines.launch

class MeetingDetailsViewModel : ViewModel() {

    val meeting = MutableLiveData<MeetingDetailsDto?>()
    val isLoading = MutableLiveData(false)
    val error = MutableLiveData<String?>(null)

    private var currentId: String? = null
    private var dirty: Boolean = false

    fun markDirty() { dirty = true }

    fun fetchMeetingDetails(id: String, force: Boolean = false) {
        if (!force && !dirty && currentId == id && meeting.value != null) return

        isLoading.value = true
        error.value = null

        viewModelScope.launch {
            try {
                val resp = RetrofitInstance.api.getMeetingDetails(id)
                if (resp.isSuccessful) {
                    meeting.value = resp.body()
                    currentId = id
                    dirty = false
                } else {
                    error.value = "Greška: ${resp.code()}"
                }
            } catch (e: Exception) {
                error.value = "Mrežna greška"
            } finally {
                isLoading.value = false
            }
        }
    }
}