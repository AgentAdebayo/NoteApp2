package com.example.studentnotesapplication.ui.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.example.studentnotesapplication.data.entity.Student
import com.example.studentnotesapplication.data.entity.Teacher
import com.example.studentnotesapplication.data.preferences.UserPreferences
import com.example.studentnotesapplication.data.repository.StudentRepository
import com.example.studentnotesapplication.data.repository.TeacherRepository
import com.example.studentnotesapplication.utils.BaseViewModelTest
import com.example.studentnotesapplication.utils.TestDataFactory
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.any
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull

@RunWith(MockitoJUnitRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest : BaseViewModelTest() {
    
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()
    
    @Mock
    private lateinit var studentRepository: StudentRepository
    
    @Mock
    private lateinit var teacherRepository: TeacherRepository
    
    @Mock
    private lateinit var userPreferences: UserPreferences
    
    @Mock
    private lateinit var authStateObserver: Observer<AuthViewModel.AuthState>
    
    @Mock
    private lateinit var isLoadingObserver: Observer<Boolean>
    
    private lateinit var authViewModel: AuthViewModel
    
    @Before
    override fun setup() {
        super.setup()
        MockitoAnnotations.openMocks(this)
        authViewModel = AuthViewModel(studentRepository, teacherRepository, userPreferences)
        
        // Setup observers
        authViewModel.authState.observeForever(authStateObserver)
        authViewModel.isLoading.observeForever(isLoadingObserver)
    }
    
    @After
    override fun tearDown() {
        super.tearDown()
        authViewModel.authState.removeObserver(authStateObserver)
        authViewModel.isLoading.removeObserver(isLoadingObserver)
    }
    
    @Test
    fun `login with blank email should emit error state`() = runTest {
        // Given
        val email = ""
        val password = "password123"
        val userType = "student"
        
        // When
        authViewModel.login(email, password, userType)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(authStateObserver).onChanged(
            AuthViewModel.AuthState.Error("Please fill in all fields")
        )
    }
    
    @Test
    fun `login with blank password should emit error state`() = runTest {
        // Given
        val email = "test@example.com"
        val password = ""
        val userType = "student"
        
        // When
        authViewModel.login(email, password, userType)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(authStateObserver).onChanged(
            AuthViewModel.AuthState.Error("Please fill in all fields")
        )
    }
    
    @Test
    fun `login with valid student credentials should emit success state`() = runTest {
        // Given
        val email = "student@test.com"
        val password = "password123"
        val userType = "student"
        val student = TestDataFactory.createStudent(email = email, password = password)
        
        whenever(studentRepository.authenticateStudent(email, password)).thenReturn(student)
        whenever(userPreferences.saveUserSession(student.id, userType, email)).thenReturn(Unit)
        
        // When
        authViewModel.login(email, password, userType)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(isLoadingObserver).onChanged(true)
        verify(studentRepository).authenticateStudent(email, password)
        verify(userPreferences).saveUserSession(student.id, userType, email)
        verify(authStateObserver).onChanged(
            AuthViewModel.AuthState.Success(userType, student.id)
        )
        verify(isLoadingObserver).onChanged(false)
    }
    
    @Test
    fun `login with valid teacher credentials should emit success state`() = runTest {
        // Given
        val email = "teacher@test.com"
        val password = "password123"
        val userType = "teacher"
        val teacher = TestDataFactory.createTeacher(email = email, password = password)
        
        whenever(teacherRepository.authenticateTeacher(email, password)).thenReturn(teacher)
        whenever(userPreferences.saveUserSession(teacher.id, userType, email)).thenReturn(Unit)
        
        // When
        authViewModel.login(email, password, userType)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(isLoadingObserver).onChanged(true)
        verify(teacherRepository).authenticateTeacher(email, password)
        verify(userPreferences).saveUserSession(teacher.id, userType, email)
        verify(authStateObserver).onChanged(
            AuthViewModel.AuthState.Success(userType, teacher.id)
        )
        verify(isLoadingObserver).onChanged(false)
    }
    
    @Test
    fun `login with invalid student credentials should emit error state`() = runTest {
        // Given
        val email = "student@test.com"
        val password = "wrongpassword"
        val userType = "student"
        
        whenever(studentRepository.authenticateStudent(email, password)).thenReturn(null)
        
        // When
        authViewModel.login(email, password, userType)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(isLoadingObserver).onChanged(true)
        verify(studentRepository).authenticateStudent(email, password)
        verify(authStateObserver).onChanged(
            AuthViewModel.AuthState.Error("Invalid credentials")
        )
        verify(isLoadingObserver).onChanged(false)
    }
    
    @Test
    fun `login with invalid teacher credentials should emit error state`() = runTest {
        // Given
        val email = "teacher@test.com"
        val password = "wrongpassword"
        val userType = "teacher"
        
        whenever(teacherRepository.authenticateTeacher(email, password)).thenReturn(null)
        
        // When
        authViewModel.login(email, password, userType)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(isLoadingObserver).onChanged(true)
        verify(teacherRepository).authenticateTeacher(email, password)
        verify(authStateObserver).onChanged(
            AuthViewModel.AuthState.Error("Invalid credentials")
        )
        verify(isLoadingObserver).onChanged(false)
    }
    
    @Test
    fun `login with unknown user type should emit error state`() = runTest {
        // Given
        val email = "user@test.com"
        val password = "password123"
        val userType = "unknown"
        
        // When
        authViewModel.login(email, password, userType)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(isLoadingObserver).onChanged(true)
        verify(authStateObserver).onChanged(
            AuthViewModel.AuthState.Error("Invalid credentials")
        )
        verify(isLoadingObserver).onChanged(false)
    }
    
    @Test
    fun `login with repository exception should emit error state`() = runTest {
        // Given
        val email = "student@test.com"
        val password = "password123"
        val userType = "student"
        val errorMessage = "Database connection failed"
        
        whenever(studentRepository.authenticateStudent(email, password))
            .thenAnswer { throw Exception(errorMessage) }
        
        // When
        authViewModel.login(email, password, userType)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(isLoadingObserver).onChanged(true)
        verify(isLoadingObserver).onChanged(false)
        verify(authStateObserver).onChanged(
            AuthViewModel.AuthState.Error("Login failed: $errorMessage")
        )
    }
    
    @Test
    fun `logout should clear user session and emit logged out state`() = runTest {
        // Given
        whenever(userPreferences.clearUserSession()).thenReturn(Unit)
        
        // When
        authViewModel.logout()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(userPreferences).clearUserSession()
        verify(authStateObserver).onChanged(AuthViewModel.AuthState.LoggedOut)
    }
    
    @Test
    fun `checkAuthStatus with logged in user should emit success state`() = runTest {
        // Given
        val userType = "student"
        val userId = 1
        val email = "student@test.com"
        
        whenever(userPreferences.isLoggedIn).thenReturn(flowOf(true))
        whenever(userPreferences.userType).thenReturn(flowOf(userType))
        whenever(userPreferences.userId).thenReturn(flowOf(userId))
        
        // When
        authViewModel.checkAuthStatus()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(authStateObserver).onChanged(
            AuthViewModel.AuthState.Success(userType, userId)
        )
    }
    
    @Test
    fun `checkAuthStatus with logged out user should emit logged out state`() = runTest {
        // Given
        whenever(userPreferences.isLoggedIn).thenReturn(flowOf(false))
        
        // When
        authViewModel.checkAuthStatus()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(authStateObserver).onChanged(AuthViewModel.AuthState.LoggedOut)
    }
    
    @Test
    fun `checkAuthStatus with null user type should emit logged out state`() = runTest {
        // Given
        whenever(userPreferences.isLoggedIn).thenReturn(flowOf(true))
        whenever(userPreferences.userType).thenReturn(flowOf(null))
        whenever(userPreferences.userId).thenReturn(flowOf(1)) // Add this to avoid null check
        
        // When
        authViewModel.checkAuthStatus()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(authStateObserver).onChanged(AuthViewModel.AuthState.LoggedOut)
    }
    
    @Test
    fun `checkAuthStatus with null user id should emit logged out state`() = runTest {
        // Given
        val userType = "student"
        
        whenever(userPreferences.isLoggedIn).thenReturn(flowOf(true))
        whenever(userPreferences.userType).thenReturn(flowOf(userType))
        whenever(userPreferences.userId).thenReturn(flowOf(null))
        
        // When
        authViewModel.checkAuthStatus()
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(authStateObserver).onChanged(AuthViewModel.AuthState.LoggedOut)
    }
    
    @Test
    fun `initial state should have correct default values`() {
        // Then
        assertNotNull(authViewModel.authState)
        assertNotNull(authViewModel.isLoading)
    }
    
    @Test
    fun `AuthState Success should have correct userType and userId`() {
        // Given
        val userType = "student"
        val userId = 1
        
        // When
        val authState = AuthViewModel.AuthState.Success(userType, userId)
        
        // Then
        assertEquals(userType, authState.userType)
        assertEquals(userId, authState.userId)
    }
    
    @Test
    fun `AuthState Error should have correct message`() {
        // Given
        val message = "Test error message"
        
        // When
        val authState = AuthViewModel.AuthState.Error(message)
        
        // Then
        assertEquals(message, authState.message)
    }
    
    @Test
    fun `AuthState LoggedOut should be singleton`() {
        // When
        val authState1 = AuthViewModel.AuthState.LoggedOut
        val authState2 = AuthViewModel.AuthState.LoggedOut
        
        // Then
        assertEquals(authState1, authState2)
    }
}
