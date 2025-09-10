package com.example.studentnotesapplication.data.api

import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Headers

interface ApiService {
    
    @Headers("x-api-key: reqres-free-v1")
    @GET("users")
    suspend fun getTeachers(
        @Query("page") page: Int = 1
    ): ApiResponse
}
