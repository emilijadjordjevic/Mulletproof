import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.start.shared.Resource
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.ReviewRequest
import com.example.start.shared.data_classes.dtos.meetings.MeetingDetailsDto
import com.example.start.shared.data_classes.dtos.meetings.MeetingParticipantDto // Dodaj ovaj DTO
import com.example.start.shared.data_classes.dtos.meetings.MeetingParticipantDto1
import kotlinx.coroutines.launch

class MeetingDetailsViewModel : ViewModel() {

    val meeting = MutableLiveData<MeetingDetailsDto?>()
    val participants = MutableLiveData<List<MeetingParticipantDto1>>() // Lista učesnika
    val rateResult = MutableLiveData<Resource<String>>() // Rezultat ocenjivanja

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

    // NOVO: Dobavljanje učesnika sastanka
    fun fetchMeetingParticipants(meetingId: String) {
        viewModelScope.launch {
            try {
                val resp = RetrofitInstance.api.getMeetingParticipants(meetingId)
                if (resp.isSuccessful) {
                    participants.value = resp.body() ?: emptyList()
                }
            } catch (e: Exception) {
                error.value = "Greška pri učitavanju učesnika"
            }
        }
    }

    fun rateUser(meetingId: String, targetUserId: String, rating: Int) {
        rateResult.value = Resource.Loading
        viewModelScope.launch {
            try {
                // Kreiramo objekat koji backend očekuje
                val request = ReviewRequest(
                    reviewedUserId = targetUserId,
                    rating = rating
                )

                val resp = RetrofitInstance.api.rateUser(meetingId, request)

                if (resp.isSuccessful) {
                    rateResult.value = Resource.Success("Uspešno ocenjeno!")
                } else {
                    rateResult.value = Resource.Error("Greška: ${resp.code()}")
                }
            } catch (e: Exception) {
                rateResult.value = Resource.Error("Mrežna greška")
            }
        }
    }
}