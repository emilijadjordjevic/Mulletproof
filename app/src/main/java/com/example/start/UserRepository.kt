package com.example.start

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Response
import java.io.File

class UserRepository(private val api: ApiInterface) {

    suspend fun getMe(): Response<UserProfileDto> = api.getMe()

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
}