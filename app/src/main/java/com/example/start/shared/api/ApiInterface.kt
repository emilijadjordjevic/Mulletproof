package com.example.start.shared.api

import com.example.start.shared.data_classes.dtos.CreateEventRequest
import com.example.start.shared.data_classes.dtos.LocationRequest
import com.example.start.shared.data_classes.dtos.NearbyUser
import com.example.start.PasswordResetRequest
import com.example.start.shared.data_classes.dtos.ResetPasswordRequest
import com.example.start.StatusResponse
import com.example.start.UpdateStatusRequest
import com.example.start.shared.data_classes.dtos.ValidationResponse
import com.example.start.shared.data_classes.responses.ApiResponse
import com.example.start.shared.data_classes.dtos.CompleteProfileDto
import com.example.start.shared.data_classes.dtos.EmailRequest
import com.example.start.shared.data_classes.dtos.GenderRequest
import com.example.start.shared.data_classes.responses.JwtResponse
import com.example.start.shared.data_classes.dtos.OptionDto
import com.example.start.shared.data_classes.dtos.StudyProgramDto
import com.example.start.shared.data_classes.dtos.StudyYearDto
import com.example.start.shared.data_classes.dtos.UniversityFacultyDto
import com.example.start.shared.data_classes.dtos.UpdateGenderDto
import com.example.start.shared.data_classes.dtos.UpdateUserProfileDto
import com.example.start.shared.data_classes.responses.UploadImageResponse
import com.example.start.shared.data_classes.responses.UploadPictureResponse
import com.example.start.shared.data_classes.dtos.UserProfileDto
import com.example.start.shared.data_classes.responses.VerifyResponse
import com.example.start.auth.login.LoginDto
import com.example.start.home.homepage.UserProfileDto1
import com.example.start.shared.data_classes.dtos.BlokiraniKorisnikResponse
import com.example.start.shared.data_classes.dtos.ChangePasswordDto
import com.example.start.shared.data_classes.dtos.CategoryDto
import com.example.start.shared.data_classes.dtos.ChatInviteDto
import com.example.start.shared.data_classes.dtos.ChatMemberInfoDto
import com.example.start.shared.data_classes.dtos.ChatMessageDto
import com.example.start.shared.data_classes.dtos.EventDto
import com.example.start.shared.data_classes.dtos.InviteToChatRequest
import com.example.start.shared.data_classes.dtos.Meeting
import com.example.start.shared.data_classes.dtos.MeetingsCountResponse
import com.example.start.shared.data_classes.dtos.ReportRequest
import com.example.start.shared.data_classes.dtos.ReviewRequest
import com.example.start.shared.data_classes.dtos.ReviewsResponse
import com.example.start.shared.data_classes.dtos.SendMessageBody
import com.example.start.shared.data_classes.dtos.SetPresenceRequest
import com.example.start.shared.data_classes.dtos.UnreadCountResponse
import com.example.start.shared.data_classes.dtos.UpdateUserOptionsDto
import com.example.start.shared.data_classes.dtos.UserQuerySearchRequestDto
import com.example.start.shared.data_classes.dtos.User
import com.example.start.shared.data_classes.dtos.UserSearchRequestDto
import com.example.start.shared.data_classes.dtos.joinRequests.PendingJoinRequestDto
import com.example.start.shared.data_classes.dtos.meetings.CreateMeetingRequest
import com.example.start.shared.data_classes.dtos.meetings.MeetingDetailsDto
import com.example.start.shared.data_classes.dtos.meetings.MeetingListItemDto
import com.example.start.shared.data_classes.dtos.meetings.MeetingParticipantDto
import com.example.start.shared.data_classes.dtos.meetings.MeetingParticipantDto1
import com.example.start.shared.data_classes.dtos.meetings.PublicMeetingListItemDto
import com.example.start.shared.data_classes.dtos.meetings.UpdateMeetingRequest
import com.example.start.shared.data_classes.dtos.notifications.NotificationDto
import com.example.start.shared.data_classes.dtos.search.ProgramYearResponse
import com.example.start.shared.data_classes.dtos.search.SearchOption
import com.example.start.shared.data_classes.responses.MessageResponse
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query


interface ApiInterface {
    @Headers("Content-Type: application/json")
    @POST("api/auth/start-registration")
    fun startRegistration(

        @Body emailRequest: EmailRequest

    ): Call<VerifyResponse>


    @POST("api/auth/set-password")
    fun setPassword(@Body req: LoginDto): Call<JwtResponse>


    @POST("api/auth/complete-profile")
    fun completeProfile(@Body dto: CompleteProfileDto): Call<VerifyResponse>

    @GET("api/faculty/by-email")
    fun getUniversityAndFaculty(@Query("email") email: String): Call<UniversityFacultyDto>

    @GET("/api/faculty/{facultyId}/programs")
    fun getStudyPrograms(
        @Path("facultyId") facultyId: String
    ): Call<List<StudyProgramDto>>

    @GET("notifications/unread-count")
    suspend fun getUnreadCount(): Response<UnreadCountResponse>

    @GET("/api/faculty/programs/{studyProgramId}/years")
    fun getStudyYearsByProgram(
        @Path("studyProgramId") studyProgramId: String
    ): Call<List<StudyYearDto>>

    @Multipart
    @POST("/api/users/{userId}/upload-picture")
    fun uploadProfileImage(
        @Path("userId") userId: String,
        @Part file: MultipartBody.Part
    ): Call<UploadImageResponse>

    @PATCH("/api/users/{id}/gender")
    fun setGender(
        @Path("id") userId: String,
        @Body request: GenderRequest
    ): Call<VerifyResponse>


    @POST("api/auth/login")
    fun login(@Body req: LoginDto): Call<JwtResponse>

    @GET("api/users/me")
    suspend fun getMe(): Response<UserProfileDto>

    @GET("api/users/me")
    suspend fun getMe1(): Response<UserProfileDto1>

    @GET("api/users/{id}")
    suspend fun getUserById1(@Path("id") id: String): Response<UserProfileDto>

    @GET("api/users/{id}")
    fun getUserById(@Path("id") userId: String): Call<UserProfileDto>

    @PATCH("api/users/{id}/gender")
    suspend fun updateGender(
        @Path("id") id: String,
        @Body dto: UpdateGenderDto
    ): Response<ApiResponse>

    @PATCH("api/users/me/profile")
    suspend fun updateMyProfile(
        @Body dto: UpdateUserProfileDto
    ): Response<ApiResponse>

    @PATCH("api/users/{id}/profile")
    suspend fun updateProfile(
        @Path("id") id: String,
        @Body dto: UpdateUserProfileDto
    ): Response<ApiResponse>

    @GET("api/faculty/{facultyId}/programs")
    suspend fun getStudyProgramsCall(
        @Path("facultyId") facultyId: String
    ): Response<List<StudyProgramDto>>

    @GET("api/faculty/programs/{studyProgramId}/years")
    suspend fun getStudyYears(
        @Path("studyProgramId") studyProgramId: String
    ): Response<List<StudyYearDto>>

    @Multipart
    @POST("api/users/{userId}/upload-picture")
    suspend fun uploadPicture(
        @Path("userId") userId: String,
        @Part image: MultipartBody.Part
    ): Response<UploadPictureResponse>

    @Multipart
    @POST("api/users/me/upload-picture")
    suspend fun uploadMyPicture(
        @Part image: MultipartBody.Part
    ): Response<UploadPictureResponse>


    @GET("api/category/{categoryId}/options")
    suspend fun getOptionsByCategory(
        @Path("categoryId") categoryId: Int
    ): List<OptionDto>

    @GET("api/category")
    suspend fun getAllCategories(): List<CategoryDto>

    @PUT("api/users/me/options")
    suspend fun replaceMyOptions(@Body dto: UpdateUserOptionsDto): Response<MessageResponse>
    @GET("api/users/exclude/{id}")
    suspend fun getUsersExceptMe(
        @Path("id") userId: String
    ): Response<List<UserProfileDto1>>

    @GET("api/users/filter")
    suspend fun getFilteredUsers(
        @Query("excludedUserId") excludedUserId: String,
        @Query("city") city: String?,
        @Query("universityId") universityId: String?
    ): Response<List<UserProfileDto1>>

    @GET("api/users/me/options")
    suspend fun getMyOptionIds(): Response<List<Int>>
    @POST("api/users/me/change-password")
    suspend fun changeMyPassword(
        @Body dto: ChangePasswordDto
    ): Response<VerifyResponse>


    // Blokiranje korisnika
    @POST("api/relationships/{userId}/block/{targetUserId}")
    suspend fun blockUser(
        @Path("userId") userId: String,
        @Path("targetUserId") targetUserId: String
    ): Response<Unit>

    // Slanje zahteva za sastanak (friend request na backendu)
    @POST("api/relationships/{senderId}/friend-request/{receiverId}")
    suspend fun sendMeetingRequest(
        @Path("senderId") senderId: String,
        @Path("receiverId") receiverId: String
    ): Response<Unit>

    // sastanci trenutnog korisnika

    //    @GET("api/meetings/user/{userId}")
    //    suspend fun getUserMeetings(
    //        @Path("userId") userId: String
    //    ): Response<List<Meeting>>
    // ili

    @GET("api/meetings/my/upcoming")
    suspend fun getMyUpcomingMeetings(): Response<List<MeetingListItemDto>>

    @GET("api/meetings/my/past")
    suspend fun getMyPastMeetings(): Response<List<MeetingListItemDto>>

    @GET("api/meetings/my")
    suspend fun getMyMeetings(): Response<List<MeetingListItemDto>>

    @DELETE("api/meetings/{id}")
    suspend fun deleteMeeting(@Path("id") id: String): Response<Unit>

    @POST("api/notifications/register-fcm-token")
    suspend fun registerFcmToken(
        @Body body: Map<String, String>
    ): Response<Unit>

    @DELETE("api/notifications/unregister-fcm-token")
    suspend fun unregisterFcmToken(): Response<Unit>

    @GET("api/meetings/{id}")
    suspend fun getMeetingDetails(@Path("id") id: String): Response<MeetingDetailsDto>

    @GET("api/notifications/my")
    suspend fun getMyNotifications(
        @Query("page") page: Int,
        @Query("batchSize") batchSize: Int
    ): retrofit2.Response<List<NotificationDto>>

    @POST("api/notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: String): Response<Unit>


    @POST("api/meetings/invites/{inviteId}/accept")
    suspend fun acceptMeetingInvite(@Path("inviteId") inviteId: String): Response<Unit>

    @POST("api/meetings/invites/{inviteId}/decline")
    suspend fun declineMeetingInvite(@Path("inviteId") inviteId: String): Response<Unit>
    @POST("api/meetings")
    suspend fun createMeeting(@Body req: CreateMeetingRequest): Response<String> // vraća Guid kao string

    // edit sastanka
//    @PUT("api/meetings/{id}")
//    suspend fun updateMeeting(
//        @Path("id") id: String,
//        @Body body: UpdateMeetingRequest
//    ): Response<Unit>

    @PUT("api/meetings/{id}")
    suspend fun updateMeeting(
        @Path("id") id: String,
        @Body body: UpdateMeetingRequest
    ): Response<Unit>

//    @PUT("api/meetings/{id}")
//    suspend fun updateMeeting(
//        @Path("id") meetingId: String,
//        @Body meetingData: Meeting
//    ): Response<MessageResponse>

    @Multipart
    @PUT("api/meetings/{id}/image")
    suspend fun uploadMeetingImage(
        @Path("id") meetingId: String,
        @Part image: MultipartBody.Part
    ): Response<Unit>

    @GET("api/meetings/public")
    suspend fun getPublicMeetings(): Response<List<PublicMeetingListItemDto>>

//    @GET("api/meetings/my/past")
//    suspend fun getMyPastMeetings(): Response<List<MeetingListItemDto>>

    @Headers("Content-Type: application/json")
    @POST("api/meetings/{meetingId}/join-requests")
    suspend fun requestJoin(
        @Path("meetingId") meetingId: String,
        @Body message: String
    ): Response<String>

    @GET("api/meetings/{meetingId}/join-requests/pending")
    suspend fun getPendingJoinRequests(@Path("meetingId") meetingId: String): Response<List<PendingJoinRequestDto>>

    @POST("api/meetings/join-requests/{requestId}/approve")
    suspend fun approveJoinRequest(@Path("requestId") requestId: String): Response<Unit>

    @POST("api/meetings/join-requests/{requestId}/decline")
    suspend fun declineJoinRequest(@Path("requestId") requestId: String): Response<Unit>

    // brisanje usera
    @DELETE("api/users/{id}")
    fun deleteUser(@Path("id") userId: String): Call<Void>

    @DELETE("api/users/me")
    fun deleteAccount(): Call<Void>
    // user filter
    @POST("api/users/search")
    suspend fun searchUsers(
        @Query("currentUserId") userId: String,
        @Body filters: UserSearchRequestDto
    ): Response<List<UserProfileDto1>>

    @POST("api/users/search-query")
    suspend fun searchUsersByQuery(
        @Body body: UserQuerySearchRequestDto
    ): Response<List<UserProfileDto>>

    @GET("api/chats/{chatId}/messages")
    suspend fun getMessages(
        @Path("chatId") chatId: String,
        @Query("page") page: Int = 1,
        @Query("batchSize") batchSize: Int = 50
    ): List<ChatMessageDto>

    @POST("api/chats/{chatId}/messages")
    suspend fun sendMessage(
        @Path("chatId") chatId: String,
        @Body body: SendMessageBody
    ): ChatMessageDto

    @POST("api/invites/chats/{chatId}/invite")
    suspend fun inviteToChat(
        @Path("chatId") chatId: String,
        @Body body: InviteToChatRequest
    ): ChatInviteDto

    @GET("api/chats/{chatId}/members")
    suspend fun getChatMembers(@Path("chatId") chatId: String): Response<List<ChatMemberInfoDto>>

    @DELETE("api/chats/{chatId}/messages/{messageId}")
    suspend fun deleteMessage(
        @Path("chatId") chatId: String,
        @Path("messageId") messageId: String
    ): Response<Unit>

    @GET("api/users/{id}")
    suspend fun getUserByIdProfile(@Path("id") id: String): Response<UserProfileDto1>

    @GET("api/users/{id}")
    suspend fun getUserByIdDto1(@Path("id") id: String): Response<UserProfileDto1>
    @GET("api/users/search/universities")
    suspend fun getUniversities(): Response<List<SearchOption>>

    @GET("api/users/search/universities/{universityId}/faculties")
    suspend fun getFaculties(@Path("universityId") universityId: String): Response<List<SearchOption>>

    @GET("api/users/search/faculties/{facultyId}/programs")
    suspend fun getPrograms(@Path("facultyId") facultyId: String): Response<List<SearchOption>>

    @GET("api/users/search/programs/{programId}/years")
    suspend fun getYears(@Path("programId") programId: String): Response<List<ProgramYearResponse>>

    @GET("api/users/search/activities")
    suspend fun getActivities(): Response<List<SearchOption>>

    @GET("api/users/me/recommendations")
    suspend fun getMyRecommendations(): Response<List<UserProfileDto>>

    @DELETE("api/relationships/{userId}/block/{targetUserId}")
    suspend fun unblockUser(
        @Path("userId") userId: String,
        @Path("targetUserId") targetUserId: String
    ): Response<Unit>

    @PUT("api/users/me/presence")
    suspend fun setMyPresence(@Body req: SetPresenceRequest): Response<Unit>

    @GET("api/relationships/{userId}/blocked")
    suspend fun getBlockedUsers(
        @Path("userId") userId: String
    ) : Response<List<BlokiraniKorisnikResponse>>


    //status
    @GET("/api/users/{userId}/status")
    fun getUserStatus(
        @Path("userId") userId: String
    ): Call<StatusResponse>

    @PUT("/api/users/me/status")
    fun updateMyStatus(
        @Body request: UpdateStatusRequest
    ): Call<Void>

    @POST("/api/events")
    suspend fun createEvent(
        @Query("userId") userId: String,
        @Body request: CreateEventRequest
    ): Response<String>

    @Multipart
    @PUT("/api/events/{id}/image")
    suspend fun uploadEventImage(
        @Path("id") eventId: String,
        @Part image: MultipartBody.Part
    ): Response<Unit>

    @GET("api/users/{userId}/options")
    suspend fun getUserOptionIds(
        @Path("userId") userId: String
    ): Response<List<OptionDto>>

    @POST("api/users/{userId}/report")
    suspend fun reportUser(
        @Path("userId") userId: String,
        @Body request: ReportRequest
    ): Response<Unit>

    @GET("api/users/search/faculties")
    suspend fun getAllFaculties(): Response<List<SearchOption>>

    @GET("/api/events")
    suspend fun getAllEvents(): Response<List<EventDto>>

    @GET("/api/events/my")
    suspend fun getMyEvents(): Response<List<EventDto>>

    @GET("api/users/{userId}/reviews")
    suspend fun getUserReviews(@Path("userId") userId: String): Response<ReviewsResponse>

    @GET("api/users/{userId}/meetings")
    suspend fun getUserMeetingsCount(@Path("userId") userId: String): Response<MeetingsCountResponse>


    @Multipart
    @POST("/api/profile-images/validate")
    fun validateImage(@Part file: MultipartBody.Part): Call<ValidationResponse>

    @POST("api/auth/password-reset/request")
    fun requestPasswordReset(@Body request: PasswordResetRequest): Call<Void>
    @POST("/api/auth/password-reset/confirm")
    fun confirmPasswordReset(
        @Body request: ResetPasswordRequest
    ): Call<Void>


    @GET("api/meetings/{id}/users")
    suspend fun getMeetingParticipants(@Path("id") meetingId: String): Response<List<MeetingParticipantDto1>>

    @POST("api/meetings/{meetingId}/reviews")
    suspend fun rateUser(
        @Path("meetingId") meetingId: String,
        @Body request: ReviewRequest
    ): Response<Unit>

    @GET("/api/users/nearby")
    suspend fun getNearbyUsers(
        @Query("radiusMeters") radius: Int,
        @Query("limit") limit: Int
    ): Response<List<NearbyUser>>

    @PUT("/api/users/me/location")
    suspend fun updateMyLocation(
        @Body locationData: LocationRequest
    ): Response<Unit>

    @GET("api/events/{id}")
    fun getEventById(@Path("id") id: String): Call<EventDto>

    @POST("api/events/{id}/attend")
    fun joinEvent(
        @Path("id") eventId: String
    ): Call<Unit>

    @DELETE("api/events/{id}/leave")
    fun leaveEvent(
        @Path("id") eventId: String
    ): Call<Unit>

    @DELETE("api/users/{id}")
    fun deleteUserById(@Path("id") userId: String): Call<Void>

    @POST("api/meetings/{id}/leave")
    suspend fun leaveMeeting(@Path("id") id: String): Response<Unit>
}

