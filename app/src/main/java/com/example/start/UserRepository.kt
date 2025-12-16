import com.example.start.ApiInterface
import com.example.start.ApiResponse
import com.example.start.Gender
import com.example.start.StudyProgramDto
import com.example.start.StudyYearDto
import com.example.start.UpdateGenderDto
import com.example.start.UpdateUserProfileDto
import com.example.start.UploadPictureResponse
import com.example.start.UserProfileDto
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Response
import java.io.File

class UserRepository(private val api: ApiInterface) {

    suspend fun getMe(): Response<UserProfileDto> {
        return api.getMe()
    }

    suspend fun getUserById(id: String): Response<UserProfileDto> {
        return api.getUserById(id)
    }

    suspend fun updateGender(id: String, gender: Gender): Response<ApiResponse> {
        return api.updateGender(id, UpdateGenderDto(gender))
    }

    suspend fun getStudyPrograms(facultyId: String): Response<List<StudyProgramDto>> {
        return api.getStudyPrograms(facultyId)
    }

    suspend fun getStudyYears(programId: String): Response<List<StudyYearDto>> {
        return api.getStudyYears(programId)
    }

    suspend fun updateMyProfile(dto: UpdateUserProfileDto): Response<ApiResponse> =
        api.updateMyProfile(dto)

    suspend fun updateProfile(id: String, dto: UpdateUserProfileDto): Response<ApiResponse> =
        api.updateProfile(id, dto)

    suspend fun uploadPicture(userId: String, imageFile: File): Response<UploadPictureResponse> {
        val requestFile = imageFile.asRequestBody("image/*".toMediaTypeOrNull())
        val body = MultipartBody.Part.createFormData("image", imageFile.name, requestFile)
        return api.uploadPicture(userId, body)
    }
}
