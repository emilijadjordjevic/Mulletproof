package com.example.start.profile.repositories

import com.example.start.home.homepage.UserProfileDto1
import com.example.start.shared.api.ApiInterface
import com.example.start.shared.data_classes.dtos.CategoryDto
import com.example.start.shared.data_classes.dtos.EventDto
import com.example.start.shared.data_classes.dtos.OptionDto
import com.example.start.shared.data_classes.dtos.StudyProgramDto
import com.example.start.shared.data_classes.dtos.StudyYearDto
import com.example.start.shared.data_classes.dtos.UpdateGenderDto
import com.example.start.shared.data_classes.dtos.UpdateUserOptionsDto
import com.example.start.shared.data_classes.dtos.UpdateUserProfileDto
import com.example.start.shared.data_classes.dtos.UserProfileDto
import com.example.start.shared.data_classes.dtos.UserQuerySearchRequestDto
import com.example.start.shared.data_classes.dtos.UserSearchRequestDto
import com.example.start.shared.data_classes.dtos.search.ProgramYearResponse
import com.example.start.shared.data_classes.dtos.search.SearchOption
import com.example.start.shared.data_classes.enums.Gender
import com.example.start.shared.data_classes.responses.ApiResponse
import com.example.start.shared.data_classes.responses.MessageResponse
import com.example.start.shared.data_classes.responses.UploadPictureResponse
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Call
import retrofit2.Response
import java.io.File

class UserRepository(private val api: ApiInterface) {

    suspend fun getMe(): Response<UserProfileDto> = api.getMe()

    suspend fun getMe1(): Response<UserProfileDto1> = api.getMe1()

    suspend fun updateGender(id: String, gender: Gender): Response<ApiResponse> =
        api.updateGender(id, UpdateGenderDto(gender))

    suspend fun getStudyPrograms(facultyId: String): Response<List<StudyProgramDto>> =
        api.getStudyProgramsCall(facultyId)

    suspend fun getStudyYears(studyProgramId: String): Response<List<StudyYearDto>> =
        api.getStudyYears(studyProgramId)

    suspend fun updateMyProfile(dto: UpdateUserProfileDto): Response<ApiResponse> =
        api.updateMyProfile(dto)

    suspend fun uploadPicture(userId: String, imageFile: File): Response<UploadPictureResponse> {
        val requestFile = imageFile.asRequestBody("image/*".toMediaType())
        val part = MultipartBody.Part.createFormData("image", imageFile.name, requestFile)
        return api.uploadPicture(userId, part)
    }

    suspend fun uploadMyPicture(imageFile: File): Response<UploadPictureResponse> {
        val requestFile = imageFile.asRequestBody("image/*".toMediaType())
        val part = MultipartBody.Part.createFormData("image", imageFile.name, requestFile)
        return api.uploadMyPicture(part)
    }

    suspend fun getAllCategories(): List<CategoryDto> = api.getAllCategories()

    suspend fun getOptionsByCategory(categoryId: Int): List<OptionDto> =
        api.getOptionsByCategory(categoryId)

    suspend fun replaceMyOptions(optionIds: List<Int>): Response<MessageResponse> =
        api.replaceMyOptions(UpdateUserOptionsDto(optionIds))

    suspend fun getFilteredUsers(userId: String, city: String?, universityId: String?): Response<List<UserProfileDto1>> =
        api.getFilteredUsers(userId, city, universityId)

    suspend fun getUsersExceptMe(userId: String): Response<List<UserProfileDto1>> =
        api.getUsersExceptMe(userId)

    suspend fun getMyOptionIds(): Response<List<Int>> = api.getMyOptionIds()

    suspend fun searchUsers(userId: String, filters: UserSearchRequestDto): Response<List<UserProfileDto1>> =
        api.searchUsers(userId, filters)

    suspend fun searchUsersByQuery(body: UserQuerySearchRequestDto): Response<List<UserProfileDto>> =
        api.searchUsersByQuery(body)

    suspend fun getUniversities(): Response<List<SearchOption>> {
        return api.getUniversities()
    }

    suspend fun getFaculties(uniId: String): Response<List<SearchOption>> {
        return api.getFaculties(uniId)
    }

    suspend fun getPrograms(facId: String): Response<List<SearchOption>> {
        return api.getPrograms(facId)
    }

    suspend fun getYears(progId: String): Response<List<ProgramYearResponse>> {
        return api.getYears(progId)
    }

    suspend fun getCategoryOptions(categoryId: Int): Response<List<SearchOption>> {
        return api.getActivities()
    }

    suspend fun getAllFaculties():  Response<List<SearchOption>> {
        return api.getAllFaculties()
    }

    suspend fun getAllEvents():  Response<List<EventDto>> {
        return api.getAllEvents()
    }

    suspend fun getMyEvents(): Response<List<EventDto>> {
        return api.getMyEvents()
    }
}