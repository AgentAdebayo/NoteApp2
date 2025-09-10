package com.example.studentnotesapplication.data.util

import com.example.studentnotesapplication.data.entity.Student
import com.example.studentnotesapplication.data.entity.Teacher
import com.example.studentnotesapplication.data.repository.StudentRepository
import com.example.studentnotesapplication.data.repository.TeacherRepository
import com.example.studentnotesapplication.data.repository.ApiRepository
import com.example.studentnotesapplication.data.preferences.UserPreferences
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseInitializer @Inject constructor(
    private val studentRepository: StudentRepository,
    private val teacherRepository: TeacherRepository,
    private val apiRepository: ApiRepository,
    private val userPreferences: UserPreferences
) {
    
    suspend fun initializeDatabase() {
        // Check if database is already initialized
        val existingTeachers = teacherRepository.getAllTeachers().first()
        val existingStudents = studentRepository.getAllStudents().first()
        
        if (existingTeachers.isNotEmpty() && existingStudents.isNotEmpty()) {
            println("DatabaseInitializer: Database already initialized with ${existingTeachers.size} teachers and ${existingStudents.size} students. Skipping initialization.")
            return
        }
        
        println("DatabaseInitializer: Database not initialized. Starting initialization...")
        
        // Fetch teachers from API and store in database
        try {
            println("DatabaseInitializer: Attempting to fetch teachers from API...")
            val result = apiRepository.getTeachers(1)
            
            result.fold(
                onSuccess = { teachersFromApi ->
                    println("DatabaseInitializer: Successfully fetched ${teachersFromApi.size} teachers from API")
                    println("DatabaseInitializer: Processing teachers for database insertion...")
                    
                    teachersFromApi.forEachIndexed { index, apiTeacher ->
                        println("DatabaseInitializer: Processing teacher ${index + 1}:")
                        println("  - API Data: ID=${apiTeacher.id}, Email=${apiTeacher.email}, Name=${apiTeacher.firstName} ${apiTeacher.lastName}")
                        
                        // Check if teacher already exists by email
                        val existingTeacher = teacherRepository.getTeacherByEmail(apiTeacher.email)
                        if (existingTeacher != null) {
                            println("  - Teacher with email ${apiTeacher.email} already exists. Skipping insertion.")
                            return@forEachIndexed
                        }
                        
                        val teacher = Teacher(
                            email = apiTeacher.email,
                            firstName = apiTeacher.firstName,
                            lastName = apiTeacher.lastName,
                            password = generateDefaultPassword(apiTeacher.firstName, apiTeacher.lastName),
                            avatar = apiTeacher.avatar
                        )
                        
                        val insertedId = teacherRepository.insertTeacher(teacher)
                        println("  - Inserted into database with ID: $insertedId")
                        println("  - Generated password: ${teacher.password}")
                    }
                    
                    println("DatabaseInitializer: Successfully inserted ${teachersFromApi.size} teachers into database")
                },
                onFailure = { exception ->
                    println("DatabaseInitializer: API failed with exception: ${exception.message}")
                    // If API fails, add fallback teacher
                    val fallbackTeacher = Teacher(
                        email = "teacher@school.com",
                        firstName = "John",
                        lastName = "Doe",
                        password = "password123"
                    )
                    teacherRepository.insertTeacher(fallbackTeacher)
                }
            )
        } catch (e: Exception) {
            println("DatabaseInitializer: Exception during API call: ${e.message}")
            // If API fails, add fallback teacher
            val fallbackTeacher = Teacher(
                email = "teacher@school.com",
                firstName = "John",
                lastName = "Doe",
                password = "password123"
            )
            teacherRepository.insertTeacher(fallbackTeacher)
        }
        
        // 10 dummy students
        val students = listOf(
            Student(rollNumber = "ST001", email = "alice.johnson@school.com", firstName = "Alice", lastName = "Johnson", password = "password123"),
            Student(rollNumber = "ST002", email = "bob.williams@school.com", firstName = "Bob", lastName = "Williams", password = "password123"),
            Student(rollNumber = "ST003", email = "charlie.brown@school.com", firstName = "Charlie", lastName = "Brown", password = "password123"),
            Student(rollNumber = "ST004", email = "diana.davis@school.com", firstName = "Diana", lastName = "Davis", password = "password123"),
            Student(rollNumber = "ST005", email = "eve.miller@school.com", firstName = "Eve", lastName = "Miller", password = "password123"),
            Student(rollNumber = "ST006", email = "frank.wilson@school.com", firstName = "Frank", lastName = "Wilson", password = "password123"),
            Student(rollNumber = "ST007", email = "grace.moore@school.com", firstName = "Grace", lastName = "Moore", password = "password123"),
            Student(rollNumber = "ST008", email = "henry.taylor@school.com", firstName = "Henry", lastName = "Taylor", password = "password123"),
            Student(rollNumber = "ST009", email = "iris.anderson@school.com", firstName = "Iris", lastName = "Anderson", password = "password123"),
            Student(rollNumber = "ST010", email = "jack.thomas@school.com", firstName = "Jack", lastName = "Thomas", password = "password123")
        )
        
        students.forEach { student ->
            // Check if student already exists by email
            val existingStudent = studentRepository.getStudentByEmail(student.email)
            if (existingStudent != null) {
                println("DatabaseInitializer: Student with email ${student.email} already exists. Skipping insertion.")
                return@forEach
            }
            
            val insertedId = studentRepository.insertStudent(student)
            println("DatabaseInitializer: Inserted student ${student.firstName} ${student.lastName} with ID: $insertedId")
        }
    }
    
    
    
    private fun generateDefaultPassword(firstName: String, lastName: String): String {
        // Generate a simple password based on teacher's name
        return "${firstName.lowercase()}123"
    }
}
