package com.example.studentnotesapplication.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentnotesapplication.data.entity.Teacher
import com.example.studentnotesapplication.data.repository.TeacherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TeacherListViewModel @Inject constructor(
    private val teacherRepository: TeacherRepository
) : ViewModel() {
    
    private val _teachers = MutableLiveData<List<Teacher>>()
    val teachers: LiveData<List<Teacher>> = _teachers
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    fun loadTeachers() {
        _isLoading.value = true
        _error.value = null
        
        viewModelScope.launch {
            try {
                val teachersList = teacherRepository.getAllTeachers().first()
                _teachers.value = teachersList
                _isLoading.value = false
            } catch (e: Exception) {
                _error.value = "Failed to load teachers: ${e.message}"
                _isLoading.value = false
            }
        }
    }
    
    fun clearError() {
        _error.value = null
    }
}
