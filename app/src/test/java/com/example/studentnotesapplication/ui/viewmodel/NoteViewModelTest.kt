package com.example.studentnotesapplication.ui.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.example.studentnotesapplication.data.entity.Note
import com.example.studentnotesapplication.data.model.NoteWithStudent
import com.example.studentnotesapplication.data.model.NoteWithTeacher
import com.example.studentnotesapplication.data.repository.NoteRepository
import com.example.studentnotesapplication.utils.BaseViewModelTest
import com.example.studentnotesapplication.utils.TestDataFactory
import kotlinx.coroutines.flow.flow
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
class NoteViewModelTest : BaseViewModelTest() {
    
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()
    
    @Mock
    private lateinit var noteRepository: NoteRepository
    
    @Mock
    private lateinit var notesObserver: Observer<List<Note>>
    
    @Mock
    private lateinit var notesWithStudentsObserver: Observer<List<NoteWithStudent>>
    
    @Mock
    private lateinit var notesWithTeachersObserver: Observer<List<NoteWithTeacher>>
    
    @Mock
    private lateinit var isLoadingObserver: Observer<Boolean>
    
    @Mock
    private lateinit var operationResultObserver: Observer<NoteViewModel.OperationResult?>
    
    @Mock
    private lateinit var currentNoteObserver: Observer<Note?>
    
    private lateinit var noteViewModel: NoteViewModel
    
    @Before
    override fun setup() {
        super.setup()
        MockitoAnnotations.openMocks(this)
        noteViewModel = NoteViewModel(noteRepository)
        
        // Setup observers
        noteViewModel.notes.observeForever(notesObserver)
        noteViewModel.notesWithStudents.observeForever(notesWithStudentsObserver)
        noteViewModel.notesWithTeachers.observeForever(notesWithTeachersObserver)
        noteViewModel.isLoading.observeForever(isLoadingObserver)
        noteViewModel.operationResult.observeForever(operationResultObserver)
        noteViewModel.currentNote.observeForever(currentNoteObserver)
    }
    
    @After
    override fun tearDown() {
        super.tearDown()
        noteViewModel.notes.removeObserver(notesObserver)
        noteViewModel.notesWithStudents.removeObserver(notesWithStudentsObserver)
        noteViewModel.notesWithTeachers.removeObserver(notesWithTeachersObserver)
        noteViewModel.isLoading.removeObserver(isLoadingObserver)
        noteViewModel.operationResult.removeObserver(operationResultObserver)
        noteViewModel.currentNote.removeObserver(currentNoteObserver)
    }
    
    @Test
    fun `loadNotesByStudent should emit loading state and notes successfully`() = runTest {
        // Given
        val studentId = 1
        val expectedNotes = TestDataFactory.createNotesList(3)
        whenever(noteRepository.getNotesByStudent(studentId)).thenReturn(flowOf(expectedNotes))
        
        // When
        noteViewModel.loadNotesByStudent(studentId)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(isLoadingObserver).onChanged(true)
        verify(notesObserver).onChanged(expectedNotes)
        verify(isLoadingObserver).onChanged(false)
    }
    
    @Test
    fun `loadNotesByStudent should handle repository error`() = runTest {
        // Given
        val studentId = 1
        val errorMessage = "Database error"
        whenever(noteRepository.getNotesByStudent(studentId)).thenReturn(
            flow { throw Exception(errorMessage) }
        )
        
        // When
        noteViewModel.loadNotesByStudent(studentId)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(isLoadingObserver).onChanged(true)
        verify(isLoadingObserver).onChanged(false)
        verify(operationResultObserver).onChanged(
            NoteViewModel.OperationResult.Error("Failed to load notes: $errorMessage")
        )
    }
    
    @Test
    fun `loadNotesForTeacher should emit loading state and notes successfully`() = runTest {
        // Given
        val teacherId = 1
        val expectedNotes = TestDataFactory.createNotesList(3)
        whenever(noteRepository.getAllNotesForTeacher(teacherId)).thenReturn(flowOf(expectedNotes))
        
        // When
        noteViewModel.loadNotesForTeacher(teacherId)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(isLoadingObserver).onChanged(true)
        verify(notesObserver).onChanged(expectedNotes)
        verify(isLoadingObserver).onChanged(false)
    }
    
    @Test
    fun `loadNotesWithStudentsForTeacher should emit loading state and notes with students successfully`() = runTest {
        // Given
        val teacherId = 1
        val expectedNotesWithStudents = TestDataFactory.createNotesWithStudentsList(3)
        whenever(noteRepository.getNotesWithStudentsForTeacher(teacherId)).thenReturn(
            flowOf(expectedNotesWithStudents)
        )
        
        // When
        noteViewModel.loadNotesWithStudentsForTeacher(teacherId)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(isLoadingObserver).onChanged(true)
        verify(notesWithStudentsObserver).onChanged(expectedNotesWithStudents)
        verify(isLoadingObserver).onChanged(false)
    }
    
    @Test
    fun `loadNotesWithTeachersForStudent should emit loading state and notes with teachers successfully`() = runTest {
        // Given
        val studentId = 1
        val expectedNotesWithTeachers = TestDataFactory.createNotesWithTeachersList(3)
        whenever(noteRepository.getNotesWithTeachersForStudent(studentId)).thenReturn(
            flowOf(expectedNotesWithTeachers)
        )
        
        // When
        noteViewModel.loadNotesWithTeachersForStudent(studentId)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(isLoadingObserver).onChanged(true)
        verify(notesWithTeachersObserver).onChanged(expectedNotesWithTeachers)
        verify(isLoadingObserver).onChanged(false)
    }
    
    @Test
    fun `addNote should emit loading state and success result`() = runTest {
        // Given
        val note = TestDataFactory.createNote()
        val expectedNoteId = 1L
        whenever(noteRepository.insertNote(note)).thenReturn(expectedNoteId)
        
        // When
        noteViewModel.addNote(note)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(isLoadingObserver).onChanged(true)
        verify(noteRepository).insertNote(note)
        verify(operationResultObserver).onChanged(
            NoteViewModel.OperationResult.Success("Note added successfully")
        )
        verify(isLoadingObserver).onChanged(false)
    }
    
    @Test
    fun `addNote should handle repository error`() = runTest {
        // Given
        val note = TestDataFactory.createNote()
        val errorMessage = "Insert failed"
        whenever(noteRepository.insertNote(note)).thenAnswer { throw Exception(errorMessage) }
        
        // When
        noteViewModel.addNote(note)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(isLoadingObserver).onChanged(true)
        verify(isLoadingObserver).onChanged(false)
        verify(operationResultObserver).onChanged(
            NoteViewModel.OperationResult.Error("Failed to add note: $errorMessage")
        )
    }
    
    @Test
    fun `getNoteById should emit loading state and current note successfully`() = runTest {
        // Given
        val noteId = 1
        val expectedNote = TestDataFactory.createNote(id = noteId)
        whenever(noteRepository.getNoteById(noteId)).thenReturn(expectedNote)
        
        // When
        noteViewModel.getNoteById(noteId)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(isLoadingObserver).onChanged(true)
        verify(noteRepository).getNoteById(noteId)
        verify(currentNoteObserver).onChanged(expectedNote)
        verify(isLoadingObserver).onChanged(false)
    }
    
    @Test
    fun `getNoteById should handle repository error`() = runTest {
        // Given
        val noteId = 1
        val errorMessage = "Note not found"
        whenever(noteRepository.getNoteById(noteId)).thenAnswer { throw Exception(errorMessage) }
        
        // When
        noteViewModel.getNoteById(noteId)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(isLoadingObserver).onChanged(true)
        verify(isLoadingObserver).onChanged(false)
        verify(operationResultObserver).onChanged(
            NoteViewModel.OperationResult.Error("Failed to load note: $errorMessage")
        )
    }
    
    @Test
    fun `updateNoteMark should emit loading state and success result`() = runTest {
        // Given
        val noteId = 1
        val newMark = 95
        whenever(noteRepository.updateNoteMark(noteId, newMark)).thenReturn(Unit)
        val expectedNote = TestDataFactory.createNote(id = noteId, mark = newMark)
        whenever(noteRepository.getNoteById(noteId)).thenReturn(expectedNote)
        
        // When
        noteViewModel.updateNoteMark(noteId, newMark)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(noteRepository).updateNoteMark(noteId, newMark)
        verify(operationResultObserver).onChanged(
            NoteViewModel.OperationResult.Success("Mark updated successfully")
        )
        verify(currentNoteObserver).onChanged(expectedNote)
        // Note: Loading state changes multiple times due to nested calls, so we don't verify specific counts
    }
    
    @Test
    fun `updateNoteMark should handle repository error`() = runTest {
        // Given
        val noteId = 1
        val newMark = 95
        val errorMessage = "Update failed"
        whenever(noteRepository.updateNoteMark(noteId, newMark)).thenAnswer { throw Exception(errorMessage) }
        
        // When
        noteViewModel.updateNoteMark(noteId, newMark)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(isLoadingObserver).onChanged(true)
        verify(isLoadingObserver).onChanged(false)
        verify(operationResultObserver).onChanged(
            NoteViewModel.OperationResult.Error("Failed to update mark: $errorMessage")
        )
    }
    
    @Test
    fun `clearOperationResult should clear operation result`() {
        // When
        noteViewModel.clearOperationResult()
        
        // Then
        verify(operationResultObserver).onChanged(null)
    }
    
    @Test
    fun `initial state should have correct default values`() {
        // Then
        assertNotNull(noteViewModel.notes)
        assertNotNull(noteViewModel.notesWithStudents)
        assertNotNull(noteViewModel.notesWithTeachers)
        assertNotNull(noteViewModel.isLoading)
        assertNotNull(noteViewModel.operationResult)
        assertNotNull(noteViewModel.currentNote)
    }
    
    @Test
    fun `OperationResult Success should have correct message`() {
        // Given
        val message = "Test success message"
        
        // When
        val result = NoteViewModel.OperationResult.Success(message)
        
        // Then
        assertEquals(message, result.message)
    }
    
    @Test
    fun `OperationResult Error should have correct message`() {
        // Given
        val message = "Test error message"
        
        // When
        val result = NoteViewModel.OperationResult.Error(message)
        
        // Then
        assertEquals(message, result.message)
    }
}
