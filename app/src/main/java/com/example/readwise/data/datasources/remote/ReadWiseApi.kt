package com.example.readwise.data.datasources.remote

import com.example.readwise.data.repositories.model.AuthResponse
import com.example.readwise.data.repositories.model.LoginRequest
import com.example.readwise.data.repositories.model.RegisterRequest
import com.example.readwise.data.repositories.model.StatsResponse
import com.example.readwise.data.repositories.model.BooksResponse
import com.example.readwise.data.repositories.model.AddBookRequest
import com.example.readwise.data.repositories.model.AddBookResponse
import com.example.readwise.data.repositories.model.UpdateBookRequest
import com.example.readwise.data.repositories.model.UpdateBookResponse
import com.example.readwise.data.repositories.model.BookDetailResponse
import com.example.readwise.data.repositories.model.DiscoveryResponse
import com.example.readwise.data.repositories.model.UpdateProfileRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Multipart
import retrofit2.http.Part
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.http.DELETE
import retrofit2.http.Query

interface ReadWiseApi {
    
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse
    
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse
    
    @GET("api/auth/verify")
    suspend fun verifyToken(@Header("Authorization") token: String): AuthResponse
    
    @PUT("api/auth/update-profile")
    suspend fun updateProfile(
        @Header("Authorization") token: String,
        @Body request: UpdateProfileRequest
    ): AuthResponse
    
    @Multipart
    @POST("api/auth/upload-profile-image")
    suspend fun uploadProfileImage(
        @Header("Authorization") token: String,
        @Part image: MultipartBody.Part
    ): AuthResponse
    
    // Stats endpoints
    @GET("api/stats/user/{userId}")
    suspend fun getUserStats(
        @Path("userId") userId: Int,
        @Header("Authorization") token: String
    ): StatsResponse
    
    @GET("api/stats/activity/{userId}")
    suspend fun getReadingActivity(
        @Path("userId") userId: Int,
        @Header("Authorization") token: String
    ): StatsResponse
    
    @GET("api/stats/genres/{userId}")
    suspend fun getGenreDistribution(
        @Path("userId") userId: Int,
        @Header("Authorization") token: String
    ): StatsResponse
    
    @GET("api/stats/streak/{userId}")
    suspend fun getReadingStreak(
        @Path("userId") userId: Int,
        @Header("Authorization") token: String
    ): StatsResponse
    
    // Books endpoints
    @GET("api/books/user/{userId}")
    suspend fun getUserBooks(
        @Path("userId") userId: Int,
        @Header("Authorization") token: String
    ): BooksResponse
    
    @GET("api/books/user/{userId}/reading")
    suspend fun getCurrentlyReading(
        @Path("userId") userId: Int,
        @Header("Authorization") token: String
    ): BooksResponse
    
    @POST("api/books/user/{userId}/add")
    suspend fun addBook(
        @Path("userId") userId: Int,
        @Header("Authorization") token: String,
        @Body request: AddBookRequest
    ): AddBookResponse
    
    @PUT("api/books/user/{userId}/book/{bookId}")
    suspend fun updateBook(
        @Path("userId") userId: Int,
        @Path("bookId") bookId: Int,
        @Header("Authorization") token: String,
        @Body request: UpdateBookRequest
    ): UpdateBookResponse
    
    @GET("api/books/user/{userId}/book/{bookId}")
    suspend fun getBookDetails(
        @Path("userId") userId: Int,
        @Path("bookId") bookId: Int,
        @Header("Authorization") token: String
    ): BookDetailResponse
    
    @GET("api/books/recommendations")
    suspend fun getRecommendations(
        @Header("Authorization") token: String
    ): DiscoveryResponse
    
    @GET("api/books/trending")
    suspend fun getTrending(
        @Header("Authorization") token: String
    ): DiscoveryResponse
    
    @GET("api/books/search")
    suspend fun searchBooks(
        @Query("query") query: String,
        @Header("Authorization") token: String
    ): DiscoveryResponse
    @DELETE("api/books/user/{userId}/book/{bookId}")
    suspend fun deleteUserBook(
        @Path("userId") userId: Int,
        @Path("bookId") bookId: String,
        @Header("Authorization") token: String
    ): retrofit2.Response<ResponseBody>
}
