package com.example.studentnotesapplication.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentnotesapplication.data.entity.Note
import com.example.studentnotesapplication.data.model.NoteWithStudent
import com.example.studentnotesapplication.data.model.NoteWithTeacher
import com.example.studentnotesapplication.data.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoteViewModel @Inject constructor(
    private val noteRepository: NoteRepository
) : ViewModel() {
    
    private val _notes = MutableLiveData<List<Note>>()
    val notes: LiveData<List<Note>> = _notes
    
    private val _notesWithStudents = MutableLiveData<List<NoteWithStudent>>()
    val notesWithStudents: LiveData<List<NoteWithStudent>> = _notesWithStudents
    
    private val _notesWithTeachers = MutableLiveData<List<NoteWithTeacher>>()
    val notesWithTeachers: LiveData<List<NoteWithTeacher>> = _notesWithTeachers
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _operationResult = MutableLiveData<OperationResult?>()
    val operationResult: LiveData<OperationResult?> = _operationResult
    
    private val _currentNote = MutableLiveData<Note?>()
    val currentNote: LiveData<Note?> = _currentNote
    
    fun loadNotesByStudent(studentId: Int) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                noteRepository.getNotesByStudent(studentId).collect { notesList ->
                    _notes.value = notesList
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _isLoading.value = false
                _operationResult.value = OperationResult.Error("Failed to load notes: ${e.message}")
            }
        }
    }
    
    fun loadNotesForTeacher(teacherId: Int) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                noteRepository.getAllNotesForTeacher(teacherId).collect { notesList ->
                    _notes.value = notesList
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _isLoading.value = false
                _operationResult.value = OperationResult.Error("Failed to load notes: ${e.message}")
            }
        }
    }
    
    fun loadNotesWithStudentsForTeacher(teacherId: Int) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                noteRepository.getNotesWithStudentsForTeacher(teacherId).collect { notesWithStudentsList ->
                    _notesWithStudents.value = notesWithStudentsList
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _isLoading.value = false
                _operationResult.value = OperationResult.Error("Failed to load notes: ${e.message}")
            }
        }
    }
    
    fun loadNotesWithTeachersForStudent(studentId: Int) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                noteRepository.getNotesWithTeachersForStudent(studentId).collect { notesWithTeachersList ->
                    _notesWithTeachers.value = notesWithTeachersList
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _isLoading.value = false
                _operationResult.value = OperationResult.Error("Failed to load notes: ${e.message}")
            }
        }
    }
    
    fun addNote(note: Note) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val noteId = noteRepository.insertNote(note)
                _operationResult.value = OperationResult.Success("Note added successfully")
                _isLoading.value = false
            } catch (e: Exception) {
                _isLoading.value = false
                _operationResult.value = OperationResult.Error("Failed to add note: ${e.message}")
            }
        }
    }
    
    fun getNoteById(noteId: Int) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val note = noteRepository.getNoteById(noteId)
                _currentNote.value = note
                _isLoading.value = false
            } catch (e: Exception) {
                _isLoading.value = false
                _operationResult.value = OperationResult.Error("Failed to load note: ${e.message}")
            }
        }
    }
    
    fun updateNoteMark(noteId: Int, mark: Int) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                noteRepository.updateNoteMark(noteId, mark)
                _operationResult.value = OperationResult.Success("Mark updated successfully")
                _isLoading.value = false
                // Refresh the current note to show updated mark
                getNoteById(noteId)
            } catch (e: Exception) {
                _isLoading.value = false
                _operationResult.value = OperationResult.Error("Failed to update mark: ${e.message}")
            }
        }
    }
    
    fun clearOperationResult() {
        _operationResult.value = null
    }
    
    sealed class OperationResult {
        data class Success(val message: String) : OperationResult()
        data class Error(val message: String) : OperationResult()
    }
}
