package com.example.myapplicationassessment.network

import com.example.myapplicationassessment.model.*
import retrofit2.Response
import retrofit2.http.*

interface UniversityApiService {

    @GET("v1/users/students")
    suspend fun fetchStudents(): Response<List<StudentDto>>

    @GET("v1/users/teachers")
    suspend fun fetchTeachers(): Response<List<TeacherDto>>

    @GET("v1/users/administrators")
    suspend fun fetchAdministrators(): Response<List<AdministratorDto>>

    @POST("v1/users/register/student")
    suspend fun registerStudent(@Body user: StudentDto): Response<StudentDto>

    @POST("v1/users/register/teacher")
    suspend fun registerTeacher(@Body user: TeacherDto): Response<TeacherDto>

    @POST("v1/users/register/admin")
    suspend fun registerAdministrator(@Body user: AdministratorDto): Response<AdministratorDto>

    @POST("v1/users/register")
    suspend fun registerUser(@Body user: StudentDto): Response<StudentDto>

    @DELETE("v1/users/{userId}")
    suspend fun deleteUser(@Path("userId") userId: String): Response<Unit>

    @POST("v1/users/{userId}/password")
    suspend fun updateUserPassword(@Path("userId") userId: String, @Body passwordMap: Map<String, String>): Response<Unit>

    @GET("v1/notifications/deleted-map")
    suspend fun fetchUserDeletedNotifications(): Response<Map<String, List<String>>>

    @POST("v1/notifications/deleted-map")
    suspend fun saveUserDeletedNotifications(@Body deletedMap: Map<String, List<String>>): Response<Unit>

    @GET("v1/sessions")
    suspend fun fetchSessions(): Response<List<TutorialLecture>>

    @POST("v1/sessions")
    suspend fun saveSessions(@Body sessions: List<TutorialLecture>): Response<Unit>

    @GET("v1/meetings")
    suspend fun fetchMeetings(): Response<List<Meeting>>

    @POST("v1/meetings")
    suspend fun saveMeetings(@Body meetings: List<Meeting>): Response<Unit>

    @GET("v1/notifications")
    suspend fun fetchNotifications(): Response<List<Notification>>

    @POST("v1/notifications")
    suspend fun saveNotifications(@Body notifications: List<Notification>): Response<Unit>

    @GET("v1/deployments")
    suspend fun fetchDeployments(): Response<List<String>>

    @POST("v1/deployments")
    suspend fun saveDeployments(@Body deployments: List<String>): Response<Unit>
}
