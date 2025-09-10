package com.example.studentnotesapplication.data.repository

import com.example.studentnotesapplication.data.api.ApiService
import com.example.studentnotesapplication.data.api.TeacherApiModel
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiRepository @Inject constructor(
    private val apiService: ApiService
) {
    
    suspend fun getTeachers(page: Int = 1): Result<List<TeacherApiModel>> {
        return try {
            println("ApiRepository: Making API call to get teachers, page: $page")
            println("ApiRepository: API URL: https://reqres.in/api/users?page=$page")
            println("ApiRepository: Using API key: reqres-free-v1")
            val response = apiService.getTeachers(page)
            println("ApiRepository: API call successful!")
            println("ApiRepository: Full API Response:")
            println("  - Page: ${response.page}")
            println("  - Per Page: ${response.perPage}")
            println("  - Total: ${response.total}")
            println("  - Total Pages: ${response.totalPages}")
            println("  - Teachers Count: ${response.data.size}")
            
            response.data.forEachIndexed { index, teacher ->
                println("  Teacher ${index + 1}:")
                println("    - ID: ${teacher.id}")
                println("    - Email: ${teacher.email}")
                println("    - Name: ${teacher.firstName} ${teacher.lastName}")
                println("    - Avatar: ${teacher.avatar}")
            }
            
            Result.success(response.data)
        } catch (e: Exception) {
            println("ApiRepository: API call failed with exception: ${e.message}")
            println("ApiRepository: Exception type: ${e.javaClass.simpleName}")
            e.printStackTrace()
            Result.failure(e)
        }
    }
}
